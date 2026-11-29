package com.tibalotte.wavegen;

import android.annotation.SuppressLint;
import android.app.Activity;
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

    /** Pont appelé par la page (fil JavaScript du WebView). */
    public final class Bridge {
        @JavascriptInterface public void post(String json) { engine.post(json); }
        @JavascriptInterface public double time() { return engine.time(); }
        @JavascriptInterface public String phases() { return engine.phases(); }
        @JavascriptInterface public String scope() { return engine.scope(); }
        @JavascriptInterface public int underruns() { return engine.underruns(); }
        @JavascriptInterface public int sampleRate() { return engine.sampleRate; }
        @JavascriptInterface public int bufferFrames() { return engine.bufferFrames(); }
    }

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Écran allumé pendant toute la séance : la Variation est calculée par la page.
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        // Les boutons de volume règlent le volume « média » (celui du son produit).
        setVolumeControlStream(AudioManager.STREAM_MUSIC);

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
    protected void onDestroy() {
        if (web != null) web.destroy();
        if (engine != null) engine.stop();
        super.onDestroy();
    }
}
