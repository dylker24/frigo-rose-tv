package tv.frigorose.app;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** Frigo Rosé TV : télécharge la dernière version de l'appli, la garde sur la télé et l'ouvre
 *  comme un fichier local (comme sur le PC : aucune restriction pour parler à Tunarr en http). */
public class MainActivity extends Activity {
    private static final String ONLINE = "https://dylker24.github.io/frigo-rose-tv/";
    private static final String OFFLINE = "file:///android_asset/index.html";
    private WebView web;
    private boolean usedFallback = false;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        setContentView(web);
        hideBars();

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        s.setAllowFileAccess(true);
        s.setAllowFileAccessFromFileURLs(true);
        s.setAllowUniversalAccessFromFileURLs(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setUserAgentString(s.getUserAgentString() + " FrigoRoseTV/3" + (isTv() ? "" : " FrigoRoseTablet"));

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public Bitmap getDefaultVideoPoster() { return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888); }
            // Tablette : choisir une photo de profil dans la galerie
            @Override
            public boolean onShowFileChooser(WebView v, android.webkit.ValueCallback<android.net.Uri[]> cb, FileChooserParams params) {
                if (fileCb != null) fileCb.onReceiveValue(null);
                fileCb = cb;
                try { startActivityForResult(params.createIntent(), 42); choosing = true; }
                catch (Exception e) { fileCb = null; return false; }
                return true;
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError err) {
                if (req.isForMainFrame()) fallback(v);
            }
            @SuppressWarnings("deprecation")
            @Override
            public void onReceivedError(WebView v, int code, String desc, String url) {
                if (url != null && url.startsWith(ONLINE)) fallback(v);
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) { return false; }
        });
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void exit() { runOnUiThread(() -> quit()); }
            /** Numéro de l'appli installée : on le monte quand il faut réinstaller (grosse mise à jour). */
            @JavascriptInterface
            public int nativeVersion() { return 2; }

            /** Grosse mise à jour : télécharge la nouvelle appli et ouvre l'installeur. Renvoie "ok", "perm" ou "err". */
            @JavascriptInterface
            public String installUpdate() {
                try {
                    if (android.os.Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
                        android.content.Intent s = new android.content.Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, android.net.Uri.parse("package:" + getPackageName()));
                        s.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(s); return "perm";
                    }
                    byte[] b = download("https://dylker24.github.io/frigo-rose-tv/tv.apk?v=" + System.currentTimeMillis());
                    if (b == null || b.length < 500000) return "err";
                    File f = new File(getCacheDir(), "update.apk");
                    FileOutputStream o = new FileOutputStream(f); o.write(b); o.close();
                    android.content.Intent it = new android.content.Intent(android.content.Intent.ACTION_VIEW);
                    android.net.Uri u = android.os.Build.VERSION.SDK_INT >= 24 ? android.net.Uri.parse("content://tv.frigorose.app.apk/update.apk") : android.net.Uri.fromFile(f);
                    if (android.os.Build.VERSION.SDK_INT < 24) f.setReadable(true, false);
                    it.setDataAndType(u, "application/vnd.android.package-archive");
                    it.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(it); return "ok";
                } catch (Exception e) { return "err"; }
            }

            @JavascriptInterface
            public void restart() { runOnUiThread(() -> { try { web.loadUrl("about:blank"); } catch (Exception e) { } recreate(); }); }
        }, "FRTV");
        web.setFocusable(true);
        web.setFocusableInTouchMode(true);
        web.requestFocus();
        final File local = new File(getFilesDir(), "index.html");
        new Thread(() -> {
            byte[] fresh = download(ONLINE + "?v=" + System.currentTimeMillis());
            try {
                if (fresh != null && fresh.length > 20000) {
                    FileOutputStream o = new FileOutputStream(local); o.write(fresh); o.close();
                } else if (!local.exists()) {
                    InputStream in = getAssets().open("index.html"); byte[] b = readAll(in);
                    FileOutputStream o = new FileOutputStream(local); o.write(b); o.close();
                }
            } catch (Exception e) { }
            runOnUiThread(() -> { if (!quitting) web.loadUrl(local.exists() ? "file://" + local.getAbsolutePath() : OFFLINE); });
        }).start();
    }

    private static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream(); byte[] buf = new byte[16384]; int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close(); return out.toByteArray();
    }

    private static byte[] download(String u) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
            c.setConnectTimeout(5000); c.setReadTimeout(6000); c.setUseCaches(false);
            if (c.getResponseCode() != 200) return null;
            return readAll(c.getInputStream());
        } catch (Exception e) { return null; }
    }

    private void fallback(WebView v) {
        if (usedFallback) return;
        usedFallback = true;
        v.loadUrl(OFFLINE);
    }

    private void hideBars() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideBars();
    }

    /** Touches de la télécommande que la page ne reçoit pas toute seule. */
    private String keyFor(int code) {
        switch (code) {
            case KeyEvent.KEYCODE_BACK: return "Escape";
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE: case KeyEvent.KEYCODE_MEDIA_PLAY: case KeyEvent.KEYCODE_MEDIA_PAUSE: return "MediaPlayPause";
            case KeyEvent.KEYCODE_MEDIA_REWIND: return "MediaRewind";
            case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD: return "MediaFastForward";
            case KeyEvent.KEYCODE_CHANNEL_UP: return "ChannelUp";
            case KeyEvent.KEYCODE_CHANNEL_DOWN: return "ChannelDown";
            case KeyEvent.KEYCODE_GUIDE: return "Guide";
            case KeyEvent.KEYCODE_INFO: return "Info";
            case KeyEvent.KEYCODE_MENU: return "Info";
            default: return null;
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        String k = keyFor(e.getKeyCode());
        if (k != null) {
            if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0) {
                web.evaluateJavascript("document.dispatchEvent(new KeyboardEvent('keydown',{key:'" + k + "',bubbles:true,cancelable:true}))", null);
            }
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    /** Quitter pour de vrai : on coupe la vidéo (Tunarr arrête la conversion) et on ferme l'appli. */
    private boolean quitting = false;
    private android.webkit.ValueCallback<android.net.Uri[]> fileCb = null;
    private boolean choosing = false;

    private boolean isTv() {
        android.app.UiModeManager m = (android.app.UiModeManager) getSystemService(UI_MODE_SERVICE);
        return (m != null && m.getCurrentModeType() == android.content.res.Configuration.UI_MODE_TYPE_TELEVISION)
            || getPackageManager().hasSystemFeature("android.software.leanback");
    }

    @Override
    protected void onActivityResult(int req, int res, android.content.Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 42) {
            choosing = false;
            if (fileCb != null) { fileCb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data)); fileCb = null; }
        }
    }
    private void quit() {
        if (quitting) return;
        quitting = true;
        try { web.loadUrl("about:blank"); web.destroy(); } catch (Exception e) { }
        finishAndRemoveTask();
        // et on coupe vraiment le programme, pour qu'il ne reste pas en veille
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> android.os.Process.killProcess(android.os.Process.myPid()), 400);
    }

    /** Bouton Accueil de la télécommande : on quitte pour de vrai. */
    @Override
    protected void onUserLeaveHint() { super.onUserLeaveHint(); if (!choosing) quit(); }

    @Override
    protected void onStop() { super.onStop(); if (!isChangingConfigurations() && !choosing) quit(); }

    @Override
    protected void onPause() { super.onPause(); if (web != null && !quitting) { web.evaluateJavascript("try{document.querySelector('video').pause()}catch(e){}", null); web.onPause(); } }

    @Override
    protected void onResume() { super.onResume(); hideBars(); if (web != null && !quitting) { web.onResume(); web.evaluateJavascript("try{window.frtvResume&&frtvResume()}catch(e){}", null); } }
}
