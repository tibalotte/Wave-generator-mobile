package com.tibalotte.wavegen;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * Application Android : l'interface est la page index.html (copiée dans les
 * assets à la compilation), le son est produit par {@link AudioEngine}. La page
 * détecte l'objet JavaScript « AndroidAudio » et lui envoie ses réglages au
 * lieu d'utiliser Web Audio.
 *
 * Pendant la lecture :
 * - service de premier plan ({@link PlaybackService}) : le son continue écran éteint ;
 * - écran éteint ou app en arrière-plan : l'app appelle la page 20 fois/s pour
 *   que la Variation continue (le navigateur n'anime plus une page cachée) ;
 * - toute interruption (appel, autre app qui prend le son, casque ou Bluetooth
 *   débranché, changement de sortie) coupe le son immédiatement et met la page
 *   en Stop : pas de reprise brusque de l'intensité.
 */
public class MainActivity extends Activity {

    static final String ACTION_STOP = "com.tibalotte.wavegen.STOP";

    private WebView web;
    private AudioEngine engine;
    private Dnd dnd;
    private AudioManager am;
    private AudioFocusRequest focusRequest;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private volatile boolean playing = false;
    private boolean visible = false, noisyRegistered = false, devicesWatched = false;

    /** Pont appelé par la page (fil JavaScript du WebView). */
    public final class Bridge {
        @JavascriptInterface public void post(String json) { engine.post(json); }
        @JavascriptInterface public double time() { return engine.time(); }
        @JavascriptInterface public String phases() { return engine.phases(); }
        @JavascriptInterface public String scope() { return engine.scope(); }
        @JavascriptInterface public int underruns() { return engine.underruns(); }
        @JavascriptInterface public int sampleRate() { return engine.sampleRate; }
        @JavascriptInterface public int bufferFrames() { return engine.bufferFrames(); }
        // Ne pas déranger
        @JavascriptInterface public String dndStatus() { return dnd.status(); }
        @JavascriptInterface public boolean setDnd(boolean on) {
            try {
                if (on) return dnd.enable();
                dnd.restore();
                return true;
            } catch (RuntimeException e) { return false; }   // autorisation retirée entre-temps
        }
        @JavascriptInterface public void requestDndAccess() {
            runOnUiThread(() -> {
                try { startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)); }
                catch (RuntimeException e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            });
        }
        // Lecture / Stop de la page
        @JavascriptInterface public void setPlaying(boolean on) { runOnUiThread(() -> onPlayingChanged(on)); }
    }

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Écran allumé tant que l'app est affichée ; on peut l'éteindre (bouton
        // marche) pendant la lecture, le son et la Variation continuent.
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        // Les boutons de volume règlent le volume « média » (celui du son produit).
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        am = (AudioManager) getSystemService(AUDIO_SERVICE);

        // Si l'app a été tuée pendant une séance, rétablir le Ne pas déranger d'origine
        dnd = new Dnd(this);
        dnd.restore();

        engine = new AudioEngine();
        engine.start();

        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(7, 23, 29));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // réglages et presets (localStorage)
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        // la page reste active même cachée (écran éteint) pour la Variation
        if (Build.VERSION.SDK_INT >= 26) web.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient());   // liens internes (sélecteur de version) : restent dans l'app
        web.addJavascriptInterface(new Bridge(), "AndroidAudio");
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    /** Bouton Stop de la notification. */
    private void handleIntent(Intent i) {
        if (i != null && ACTION_STOP.equals(i.getAction())) {
            engine.mute();
            js("window.stopFromApp && window.stopFromApp()");
        }
    }

    // ------------------------------------------------------------ lecture

    private void onPlayingChanged(boolean on) {
        if (on == playing) return;
        playing = on;
        if (on) {
            if (Build.VERSION.SDK_INT >= 33
                    && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
            requestFocus();
            watchOutputs(true);
            PlaybackService.start(this);
            if (!visible) startBackgroundTicks();
        } else {
            stopBackgroundTicks();
            PlaybackService.stop(this);
            watchOutputs(false);
            abandonFocus();
        }
    }

    /** Coupe le son tout de suite, puis met la page en Stop avec la raison affichée. */
    private void interrupt(String reason) {
        if (!playing) return;
        engine.mute();
        js("window.onAudioInterrupted && window.onAudioInterrupted('" + reason + "')");
    }

    // --- focus audio : un appel ou une autre app qui prend le son = interruption
    private final AudioManager.OnAudioFocusChangeListener focusListener = change -> {
        if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            ui.post(() -> interrupt("appel ou autre application audio"));
        }
    };

    private void requestFocus() {
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
        if (Build.VERSION.SDK_INT >= 26) {
            focusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(attrs)
                    .setOnAudioFocusChangeListener(focusListener, ui)
                    .build();
            am.requestAudioFocus(focusRequest);
        } else {
            am.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        }
    }

    private void abandonFocus() {
        if (Build.VERSION.SDK_INT >= 26) { if (focusRequest != null) am.abandonAudioFocusRequest(focusRequest); }
        else am.abandonAudioFocus(focusListener);
    }

    // --- sortie audio débranchée ou changée (jack, Bluetooth, USB) = interruption
    private final BroadcastReceiver noisy = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { interrupt("sortie audio débranchée"); }
    };
    private final AudioDeviceCallback devices = new AudioDeviceCallback() {
        @Override public void onAudioDevicesAdded(AudioDeviceInfo[] added) {
            for (AudioDeviceInfo d : added) if (d.isSink() && isExternal(d)) { interrupt("nouvelle sortie audio connectée"); return; }
        }
        @Override public void onAudioDevicesRemoved(AudioDeviceInfo[] removed) {
            for (AudioDeviceInfo d : removed) if (d.isSink() && isExternal(d)) { interrupt("sortie audio déconnectée"); return; }
        }
    };

    private static boolean isExternal(AudioDeviceInfo d) {
        int t = d.getType();
        return t != AudioDeviceInfo.TYPE_BUILTIN_SPEAKER && t != AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
                && t != AudioDeviceInfo.TYPE_TELEPHONY;
    }

    private void watchOutputs(boolean on) {
        if (on) {
            if (!noisyRegistered) {
                IntentFilter f = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
                if (Build.VERSION.SDK_INT >= 33) registerReceiver(noisy, f, Context.RECEIVER_NOT_EXPORTED);
                else registerReceiver(noisy, f);
                noisyRegistered = true;
            }
            if (!devicesWatched) {
                // le rappel annonce d'abord les sorties déjà présentes : on l'ignore 1 s
                armDevices = false;
                am.registerAudioDeviceCallback(armedDevices, ui);
                ui.postDelayed(() -> armDevices = true, 1000);
                devicesWatched = true;
            }
        } else {
            if (noisyRegistered) { try { unregisterReceiver(noisy); } catch (RuntimeException ignored) { } noisyRegistered = false; }
            if (devicesWatched) { am.unregisterAudioDeviceCallback(armedDevices); devicesWatched = false; }
        }
    }

    private volatile boolean armDevices = false;
    private final AudioDeviceCallback armedDevices = new AudioDeviceCallback() {
        @Override public void onAudioDevicesAdded(AudioDeviceInfo[] a) { if (armDevices) devices.onAudioDevicesAdded(a); }
        @Override public void onAudioDevicesRemoved(AudioDeviceInfo[] r) { if (armDevices) devices.onAudioDevicesRemoved(r); }
    };

    // --- écran éteint : la page n'est plus animée par le navigateur, l'app l'appelle
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            js("window.__bgTick && window.__bgTick()");
            ui.postDelayed(this, 50);
        }
    };
    private void startBackgroundTicks() { ui.removeCallbacks(tick); ui.post(tick); }
    private void stopBackgroundTicks() { ui.removeCallbacks(tick); }

    @Override
    protected void onStart() {
        super.onStart();
        visible = true;
        stopBackgroundTicks();
    }

    @Override
    protected void onStop() {
        visible = false;
        if (playing) startBackgroundTicks();
        super.onStop();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // retour des réglages Android : la page relit l'autorisation
        js("window.onAndroidResume && window.onAndroidResume()");
    }

    private void js(String code) {
        runOnUiThread(() -> { if (web != null) web.evaluateJavascript(code, null); });
    }

    @Override
    protected void onDestroy() {
        stopBackgroundTicks();
        watchOutputs(false);
        abandonFocus();
        PlaybackService.stop(this);
        if (dnd != null) dnd.restore();
        if (web != null) web.destroy();
        if (engine != null) engine.stop();
        super.onDestroy();
    }
}
