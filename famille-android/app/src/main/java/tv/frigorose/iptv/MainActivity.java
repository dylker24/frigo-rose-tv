package tv.frigorose.iptv;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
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

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Famille TV : l'interface est une page (mise à jour toute seule depuis internet, copie gardée sur l'appareil),
 *  ouverte comme un fichier local pour pouvoir parler à n'importe quel serveur IPTV. La vidéo passe par un vrai lecteur Android. */
public class MainActivity extends Activity {
    private static final String ONLINE = "https://dylker24.github.io/frigo-rose-tv/famille/";
    private static final String OFFLINE = "file:///android_asset/index.html";
    private static final int PLAY = 7;
    private WebView web;
    private boolean usedFallback = false;
    private boolean quitting = false;
    private boolean inPlayer = false;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((th, ex) -> {
            try { java.io.StringWriter sw = new java.io.StringWriter(); ex.printStackTrace(new java.io.PrintWriter(sw)); getSharedPreferences("frs", MODE_PRIVATE).edit().putString("crash", "appli : " + sw.toString().substring(0, Math.min(1500, sw.toString().length()))).commit(); } catch (Throwable t) { }
            if (prev != null) prev.uncaughtException(th, ex);
        });
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#07070A"));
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
        web.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        if (android.os.Build.VERSION.SDK_INT >= 23) s.setOffscreenPreRaster(true);
        s.setUserAgentString(s.getUserAgentString() + " FrigoRoseIPTV/2 FamilleTV/1" + (isTv() ? "" : " FrigoRoseTablet"));

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public Bitmap getDefaultVideoPoster() { return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888); }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError err) {
                if (req.isForMainFrame()) fallback(v);
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) { return false; }
        });
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void typing(boolean on) { typing = on; }

            // ----- téléchargements (films et épisodes gardés sur la box) -----
            @JavascriptInterface
            public String download(String json) {
                try {
                    JSONObject o = new JSONObject(json);
                    String key = o.getString("key"), url = o.getString("url");
                    android.app.DownloadManager dm = (android.app.DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                    String ext = url.replaceAll("[?#].*$", ""); ext = ext.contains(".") ? ext.substring(ext.lastIndexOf('.') + 1) : "mp4";
                    if (ext.length() > 4 || ext.contains("/")) ext = "mp4";
                    String fn = key.replaceAll("[^A-Za-z0-9_-]", "_") + "." + ext;
                    File dir = getExternalFilesDir(android.os.Environment.DIRECTORY_MOVIES);
                    if (dir == null) return "Pas de stockage disponible";
                    File f = new File(dir, fn); if (f.exists()) f.delete();
                    android.app.DownloadManager.Request r = new android.app.DownloadManager.Request(android.net.Uri.parse(url));
                    r.addRequestHeader("User-Agent", "VLC/3.0.20 LibVLC/3.0.20");
                    r.setTitle(o.optString("title", "Famille TV"));
                    r.setDescription("Téléchargement pour regarder sans internet");
                    r.setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE);
                    r.setDestinationUri(android.net.Uri.fromFile(f));
                    long id = dm.enqueue(r);
                    o.put("dm", id); o.put("file", f.getAbsolutePath()); o.put("t", System.currentTimeMillis());
                    android.content.SharedPreferences sp = getSharedPreferences("dl", MODE_PRIVATE);
                    sp.edit().putString(key, o.toString()).apply();
                    return "";
                } catch (Exception e) { return "Téléchargement impossible : " + e.getMessage(); }
            }

            @JavascriptInterface
            public String downloads() {
                org.json.JSONArray out = new org.json.JSONArray();
                try {
                    android.app.DownloadManager dm = (android.app.DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                    for (Object v : getSharedPreferences("dl", MODE_PRIVATE).getAll().values()) {
                        JSONObject o = new JSONObject(String.valueOf(v));
                        File f = new File(o.optString("file"));
                        android.database.Cursor c = dm.query(new android.app.DownloadManager.Query().setFilterById(o.optLong("dm")));
                        String st = f.exists() ? "done" : "gone"; long got = f.exists() ? f.length() : 0, tot = got;
                        if (c != null && c.moveToFirst()) {
                            int s2 = c.getInt(c.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_STATUS));
                            got = c.getLong(c.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                            tot = c.getLong(c.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                            st = s2 == android.app.DownloadManager.STATUS_SUCCESSFUL ? "done" : s2 == android.app.DownloadManager.STATUS_FAILED ? "fail" : s2 == android.app.DownloadManager.STATUS_PAUSED ? "pause" : "run";
                        }
                        if (c != null) c.close();
                        o.put("st", st); o.put("got", got); o.put("tot", tot);
                        out.put(o);
                    }
                } catch (Exception e) { }
                return out.toString();
            }

            @JavascriptInterface
            public void deleteDownload(String key) {
                try {
                    android.content.SharedPreferences sp = getSharedPreferences("dl", MODE_PRIVATE);
                    String v = sp.getString(key, null); if (v == null) return;
                    JSONObject o = new JSONObject(v);
                    ((android.app.DownloadManager) getSystemService(DOWNLOAD_SERVICE)).remove(o.optLong("dm"));
                    new File(o.optString("file")).delete();
                    sp.edit().remove(key).apply();
                } catch (Exception e) { }
            }

            @JavascriptInterface
            public String lastCrash() {
                android.content.SharedPreferences sp = getSharedPreferences("frs", MODE_PRIVATE);
                String c = sp.getString("crash", ""); sp.edit().remove("crash").apply(); return c;
            }

            @JavascriptInterface
            public String freeSpace() {
                try { File d = getExternalFilesDir(null); android.os.StatFs s3 = new android.os.StatFs(d.getAbsolutePath()); return String.valueOf(s3.getAvailableBytes()); } catch (Exception e) { return "0"; }
            }

            @JavascriptInterface
            public void exit() { runOnUiThread(() -> quit()); }
            @JavascriptInterface
            public void restart() { runOnUiThread(() -> recreate()); }   // onglet « Mise à jour » : recharge la dernière version

            /** Ouvre une autre appli de la télé (ex. france.tv) : par son nom de paquet, sinon par son nom affiché. */
            @JavascriptInterface
            public String openApp(String which) {
                try {
                    android.content.pm.PackageManager pm = getPackageManager();
                    String[] pk = "francetv".equals(which)
                        ? new String[]{"fr.francetv.pluzz", "fr.francetv.apps.androidtv", "fr.francetv.androidtv", "fr.francetv.pluzz.tv", "fr.francetv.firetv"}
                        : new String[]{which};
                    for (String p : pk) {
                        Intent it = null;
                        try { it = pm.getLeanbackLaunchIntentForPackage(p); } catch (Exception e) { }
                        if (it == null) try { it = pm.getLaunchIntentForPackage(p); } catch (Exception e) { }
                        if (it != null) { it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(it); return "ok"; }
                    }
                    if ("francetv".equals(which)) {
                        for (String cat : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
                            Intent q = new Intent(Intent.ACTION_MAIN); q.addCategory(cat);
                            for (android.content.pm.ResolveInfo ri : pm.queryIntentActivities(q, 0)) {
                                String label = String.valueOf(ri.loadLabel(pm)).toLowerCase();
                                String pkg = ri.activityInfo.packageName.toLowerCase();
                                if (pkg.contains("francetv") || (label.contains("france") && label.contains("tv"))) {
                                    Intent it = new Intent(Intent.ACTION_MAIN); it.addCategory(cat);
                                    it.setClassName(ri.activityInfo.packageName, ri.activityInfo.name);
                                    it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(it); return "ok";
                                }
                            }
                        }
                        try { Intent st = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("amzn://apps/android?s=france.tv")); st.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(st); return "store"; } catch (Exception e) { }
                        try { Intent st = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("market://search?q=france.tv")); st.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(st); return "store"; } catch (Exception e) { }
                    }
                } catch (Exception e) { }
                return "none";
            }

            @JavascriptInterface
            public void play(String json) {
                runOnUiThread(() -> {
                    try {
                        // la liste peut être énorme (des milliers de chaînes) : elle ne passe pas par l'Intent (limite d'Android ~1 Mo)
                        PlayerActivity.PENDING = json;
                        Intent i = new Intent(MainActivity.this, PlayerActivity.class);
                        inPlayer = true;
                        startActivityForResult(i, PLAY);
                    } catch (Exception e) { inPlayer = false; }
                });
            }
        }, "FRIPTV");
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
            c.setConnectTimeout(5000); c.setReadTimeout(8000); c.setUseCaches(false);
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
            case KeyEvent.KEYCODE_CHANNEL_UP: return "ChannelUp";
            case KeyEvent.KEYCODE_CHANNEL_DOWN: return "ChannelDown";
            case KeyEvent.KEYCODE_MENU: return "Info";
            default: return null;
        }
    }

    private volatile boolean typing = false;

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int c = e.getKeyCode();
        // bouton OK (centre) : envoyé nous-mêmes à la page, appui et relâchement, sauf dans un champ texte
        if (!typing && (c == KeyEvent.KEYCODE_DPAD_CENTER || c == KeyEvent.KEYCODE_ENTER || c == KeyEvent.KEYCODE_NUMPAD_ENTER || c == KeyEvent.KEYCODE_BUTTON_A)) {
            String type = e.getAction() == KeyEvent.ACTION_DOWN ? "keydown" : e.getAction() == KeyEvent.ACTION_UP ? "keyup" : null;
            if (type != null) web.evaluateJavascript("(document.activeElement||document).dispatchEvent(new KeyboardEvent('" + type + "',{key:'Enter',repeat:" + (e.getRepeatCount() > 0) + ",bubbles:true,cancelable:true}))", null);
            return true;
        }
        String k = keyFor(c);
        if (k != null) {
            if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0) {
                web.evaluateJavascript("document.dispatchEvent(new KeyboardEvent('keydown',{key:'" + k + "',bubbles:true,cancelable:true}))", null);
            }
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    private boolean isTv() {
        android.app.UiModeManager m = (android.app.UiModeManager) getSystemService(UI_MODE_SERVICE);
        return (m != null && m.getCurrentModeType() == android.content.res.Configuration.UI_MODE_TYPE_TELEVISION)
            || getPackageManager().hasSystemFeature("android.software.leanback");
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == PLAY) {
            inPlayer = false;
            String r = data != null && data.getStringExtra("result") != null ? data.getStringExtra("result") : "{}";
            if (web != null && !quitting) web.evaluateJavascript("try{window.iptvClosed&&iptvClosed(" + JSONObject.quote(r) + ")}catch(e){}", null);
        }
    }

    private void quit() {
        if (quitting) return;
        quitting = true;
        try { web.loadUrl("about:blank"); web.destroy(); } catch (Exception e) { }
        finishAndRemoveTask();
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> android.os.Process.killProcess(android.os.Process.myPid()), 400);
    }

    /** Bouton Accueil de la télécommande : on quitte pour de vrai (sauf quand on part regarder une vidéo). */
    @Override
    protected void onUserLeaveHint() { super.onUserLeaveHint(); if (!inPlayer) quit(); }

    @Override
    protected void onStop() { super.onStop(); if (!isChangingConfigurations() && !inPlayer) quit(); }

    @Override
    protected void onPause() { super.onPause(); if (web != null && !quitting) web.onPause(); }

    @Override
    protected void onResume() { super.onResume(); hideBars(); if (web != null && !quitting) web.onResume(); }
}
