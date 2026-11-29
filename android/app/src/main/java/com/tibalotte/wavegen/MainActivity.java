package com.tibalotte.wavegen;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.provider.Settings;
import android.graphics.Color;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;

/**
 * Application Android : l'interface est la page index.html (copiée dans les
 * assets à la compilation), le son est produit par {@link AudioEngine}. La page
 * détecte l'objet JavaScript « AndroidAudio » et lui envoie ses réglages au
 * lieu d'utiliser Web Audio.
 */
public class MainActivity extends Activity {

    private WebView web;
    private AudioEngine engine;
    private Dnd dnd;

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
    }

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Écran allumé pendant toute la séance : la Variation est calculée par la page.
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        // Les boutons de volume règlent le volume « média » (celui du son produit).
        setVolumeControlStream(AudioManager.STREAM_MUSIC);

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
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "AndroidAudio");
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // retour des réglages Android : la page relit l'autorisation
        if (web != null) web.evaluateJavascript("window.onAndroidResume && window.onAndroidResume()", null);
    }

    @Override
    protected void onDestroy() {
        if (dnd != null) dnd.restore();
        if (web != null) web.destroy();
        if (engine != null) engine.stop();
        super.onDestroy();
    }
}
