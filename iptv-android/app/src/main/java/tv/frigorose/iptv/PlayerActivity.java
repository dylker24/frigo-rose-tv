package tv.frigorose.iptv;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.OptIn;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector;
import androidx.media3.extractor.DefaultExtractorsFactory;
import androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory;
import androidx.media3.ui.PlayerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Le lecteur : chaînes en direct (zapping ⬆ ⬇), films et séries (épisode suivant tout seul). */
@OptIn(markerClass = UnstableApi.class)
public class PlayerActivity extends Activity {
    private ExoPlayer player;
    private PlayerView view;
    private LinearLayout info;
    private TextView infoTitle, infoSub, errText;
    private ProgressBar spin;
    private boolean live;
    private final List<String[]> items = new ArrayList<>();  // url, titre, sous-titre
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final Runnable hideInfo = () -> { if (info != null) info.setVisibility(View.GONE); };
    private int retries = 0;
    // surveillance : si l'image ne bouge plus alors qu'on est en lecture, on reconnecte tout seul
    private long lastPos = -1, stuckSince = 0, goodSince = 0;
    private final Runnable watch = new Runnable() {
        @Override public void run() {
            if (player == null) return;
            long now = System.currentTimeMillis();
            boolean playing = player.getPlayWhenReady() && player.getPlaybackState() != Player.STATE_ENDED && player.getPlaybackState() != Player.STATE_IDLE;
            long pos = player.getCurrentPosition();
            if (!playing || pos != lastPos) { stuckSince = now; lastPos = pos; }
            if (player.isPlaying()) { if (goodSince == 0) goodSince = now; if (now - goodSince > 30000) retries = 0; } else goodSince = 0;
            if (playing && now - stuckSince > (live ? 9000 : 12000)) { stuckSince = now; reconnect(); }
            ui.postDelayed(this, 1500);
        }
    };
    private void reconnect() {
        if (player == null) return;
        errText.setVisibility(View.GONE);
        int i = player.getCurrentMediaItemIndex();
        if (live) player.seekToDefaultPosition(i);
        else player.seekTo(i, Math.max(0, player.getCurrentPosition() - 2000));
        player.prepare(); player.play();
    }
    private boolean done = false;
    private long sleepMs = 0;
    static String PENDING = null;
    private String dataRaw = null;
    // « Passer l'intro » : fin du générique par série (en ms), marquée depuis le bouton Intro du lecteur
    private final List<String> sids = new ArrayList<>();
    private final List<Long> intros = new ArrayList<>();
    private final List<String> logos = new ArrayList<>();
    // ---------- direct : pause / différé / depuis le début (replay du fournisseur) ----------
    private final List<String> cids = new ArrayList<>();
    // ---------- qualité automatique (direct) : FHD → HD → SD si ça charge, puis on remonte ----------
    private final List<List<String>> altUrls = new ArrayList<>();
    private final List<Integer> altCur = new ArrayList<>();
    private boolean autoQ = true;
    private long bufSince = 0, readySince = 0, downAt = 0;
    private void setAlt(int i, int a, String why) {
        List<String> al = altUrls.get(i); if (a < 0 || a >= al.size()) return;
        altCur.set(i, a);
        String[] u = al.get(a).split("\u0001", 2);
        MediaItem m = new MediaItem.Builder().setUri(Uri.parse(u[0])).setMediaMetadata(new MediaMetadata.Builder().setTitle(items.get(i)[1]).setSubtitle(items.get(i)[2]).build())
                .setLiveConfiguration(new MediaItem.LiveConfiguration.Builder().setTargetOffsetMs(8000).build()).build();
        player.replaceMediaItem(i, m); player.seekToDefaultPosition(i); player.prepare(); player.play();
        android.widget.Toast.makeText(this, "Qualité " + (u.length > 1 ? u[1] : "") + why, android.widget.Toast.LENGTH_SHORT).show();
    }
    private final Runnable qTick = new Runnable() {
        @Override public void run() {
            if (player == null || asleep) return;
            ui.postDelayed(this, 1000);
            if (!live || !autoQ || shifted()) return;
            int i = player.getCurrentMediaItemIndex(); if (i < 0 || i >= altUrls.size()) return;
            List<String> al = altUrls.get(i); if (al.size() < 2) return;
            long now = System.currentTimeMillis(); int st = player.getPlaybackState(); int a = altCur.get(i);
            if (st == Player.STATE_BUFFERING && player.getPlayWhenReady()) { if (bufSince == 0) bufSince = now; readySince = 0; }
            else if (st == Player.STATE_READY) { bufSince = 0; if (readySince == 0) readySince = now; }
            // ça charge depuis plus de 4 s : un cran plus bas
            if (bufSince > 0 && now - bufSince > 4000 && a < al.size() - 1) { bufSince = 0; downAt = now; setAlt(i, a + 1, " (connexion juste)"); return; }
            // stable depuis 2 min (et pas de baisse il y a moins de 10 min) : on retente un cran plus haut
            if (a > 0 && readySince > 0 && now - readySince > 120000 && now - downAt > 600000) { readySince = 0; setAlt(i, a - 1, " (la connexion va mieux)"); }
        }
    };
    // ---------- état de la connexion (affiché quand on met en pause) ----------
    private androidx.media3.exoplayer.upstream.DefaultBandwidthMeter bwm;
    private LinearLayout netPanel; private TextView[] nWifi, nNet, nFlux; private TextView nAll;
    private long pingMs = -1; private long peakBps = 0; private boolean pinging = false;
    private TextView[] netLine(LinearLayout box, String label) {
        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setPadding(0, dp(3), 0, dp(3));
        TextView dot = new TextView(this); dot.setText("●"); dot.setTextSize(13); dot.setPadding(0, dp(2), dp(10), 0);
        TextView k = new TextView(this); k.setText(label); k.setTextColor(Color.WHITE); k.setTextSize(16); k.setTypeface(Typeface.DEFAULT_BOLD); k.setMinWidth(dp(96));
        TextView v = new TextView(this); v.setTextColor(Color.parseColor("#EEFFFFFF")); v.setTextSize(15);
        row.addView(dot); row.addView(k); row.addView(v, new LinearLayout.LayoutParams(0, -2, 1f));
        box.addView(row);
        return new TextView[]{dot, k, v};
    }
    private void netSet(TextView[] l, int lvl, String txt) { l[0].setTextColor(lvl == 2 ? Color.parseColor("#4ADE80") : lvl == 1 ? Color.parseColor("#FBBF24") : Color.parseColor("#F87171")); l[2].setText(txt); }
    private static String mbps(long bps) { return String.format(java.util.Locale.FRANCE, "%.1f Mb/s", bps / 1e6); }
    private final Runnable netTick = new Runnable() {
        @Override public void run() {
            if (player == null || netPanel.getVisibility() != View.VISIBLE) return;
            int score = 2;
            // réseau local : Wi-Fi (signal, vitesse) ou câble
            try {
                android.net.ConnectivityManager cm = (android.net.ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
                android.net.NetworkCapabilities nc = android.os.Build.VERSION.SDK_INT >= 23 ? cm.getNetworkCapabilities(cm.getActiveNetwork()) : null;
                if (nc != null && nc.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET)) { nWifi[1].setText("Réseau"); netSet(nWifi, 2, "Câble Ethernet"); }
                else {
                    android.net.wifi.WifiManager wm = (android.net.wifi.WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
                    android.net.wifi.WifiInfo wi = wm.getConnectionInfo();
                    int rssi = wi.getRssi(), sp = wi.getLinkSpeed();
                    int lv = rssi >= -60 ? 2 : rssi >= -72 ? 1 : 0;
                    netSet(nWifi, lv, (lv == 2 ? "Excellent signal" : lv == 1 ? "Signal moyen" : "Signal faible") + (sp > 0 ? " · " + sp + " Mb/s" : ""));
                    score = Math.min(score, lv);
                }
            } catch (Throwable e) { netSet(nWifi, 1, "Inconnu"); }
            // internet : temps de réponse du serveur de la vidéo
            if (!pinging) {
                pinging = true;
                final String u = items.get(Math.max(0, Math.min(items.size() - 1, player.getCurrentMediaItemIndex())))[0];
                new Thread(() -> {
                    long ms = -1;
                    try { Uri uu = Uri.parse(u); java.net.Socket so = new java.net.Socket(); long t0 = System.nanoTime(); so.connect(new java.net.InetSocketAddress(uu.getHost(), uu.getPort() > 0 ? uu.getPort() : ("https".equals(uu.getScheme()) ? 443 : 80)), 4000); ms = (System.nanoTime() - t0) / 1000000; so.close(); } catch (Exception e) { }
                    pingMs = ms; pinging = false;
                }).start();
            }
            if (pingMs < 0) netSet(nNet, 1, "Je mesure…"); else { int lv = pingMs < 80 ? 2 : pingMs < 250 ? 1 : 0; netSet(nNet, lv, "Répond en " + pingMs + " ms"); score = Math.min(score, lv); }
            // flux : débit demandé par la vidéo, débit mesuré, avance en mémoire
            long need = 0;
            androidx.media3.common.Format vf = player.getVideoFormat(), af = player.getAudioFormat();
            if (vf != null && vf.bitrate > 0) need += vf.bitrate; if (af != null && af.bitrate > 0) need += af.bitrate;
            long est = bwm != null ? bwm.getBitrateEstimate() : 0; if (est > peakBps) peakBps = est;
            long ahead = player.getTotalBufferedDuration() / 1000;
            int lvF = ahead >= 15 ? 2 : ahead >= 5 ? 1 : 0;
            if (need > 0 && est > 0 && est < need * 1.2) lvF = Math.min(lvF, 0);
            netSet(nFlux, lvF, (need > 0 ? "besoin " + mbps(need) + " · " : "") + (peakBps > 0 ? "pointes à " + mbps(peakBps) + " · " : "") + ahead + " s d'avance");
            score = Math.min(score, lvF);
            nAll.setTextColor(score == 2 ? Color.parseColor("#4ADE80") : score == 1 ? Color.parseColor("#FBBF24") : Color.parseColor("#F87171"));
            nAll.setText(score == 2 ? "●  Tout va bien" : score == 1 ? "●  Connexion un peu juste" : "●  Ça risque de couper");
            ui.postDelayed(this, 2000);
        }
    };
    // ---------- rappels « Me prévenir » pendant qu'on regarde ----------
    private final List<JSONObject> rems = new ArrayList<>();
    private TextView remBanner; private String remCid = null;
    private final Runnable remTick = new Runnable() {
        @Override public void run() {
            long now = System.currentTimeMillis();
            for (JSONObject r : rems) {
                if (r.optBoolean("shown")) continue;
                long at = r.optLong("at");
                if (at - now < 60000 && now - at < 15 * 60000) {
                    try { r.put("shown", true); } catch (Exception e) { }
                    remCid = r.optString("cid");
                    boolean can = live && cids.indexOf(remCid) >= 0;
                    remBanner.setText("🔔  « " + r.optString("t") + " » commence sur " + r.optString("chn") + (can ? "\nOK pour y aller" : ""));
                    remBanner.setVisibility(View.VISIBLE);
                    ui.postDelayed(() -> { remBanner.setVisibility(View.GONE); remCid = null; }, 25000);
                    break;
                }
            }
            ui.postDelayed(this, 15000);
        }
    };
    private final List<Boolean> arcs = new ArrayList<>();
    private String xtBase = "", xtUser = "", xtPass = "";
    private final java.util.Map<Integer, MediaItem> liveOrig = new java.util.HashMap<>();
    private long pausedAt = 0;
    private boolean canShift(int i) { return !xtBase.isEmpty() && i >= 0 && i < arcs.size() && arcs.get(i) && !cids.get(i).isEmpty(); }
    private boolean shifted() { return player != null && liveOrig.containsKey(player.getCurrentMediaItemIndex()); }
    private static String enc(String v) { try { return java.net.URLEncoder.encode(v, "UTF-8"); } catch (Exception e) { return v; } }
    // programme en cours (guide du fournisseur) : début à l'heure du serveur, début en temps universel, fin, titre
    private JSONObject nowProg(String cid) {
        try {
            java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(xtBase + "/player_api.php?username=" + enc(xtUser) + "&password=" + enc(xtPass) + "&action=get_short_epg&stream_id=" + cid + "&limit=2").openConnection();
            c.setConnectTimeout(6000); c.setReadTimeout(8000); c.setRequestProperty("User-Agent", "VLC/3.0.20 LibVLC/3.0.20");
            java.io.InputStream in = c.getInputStream(); java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream(); byte[] buf = new byte[8192]; int r; while ((r = in.read(buf)) > 0) bo.write(buf, 0, r); in.close();
            org.json.JSONArray a = new JSONObject(bo.toString("UTF-8")).optJSONArray("epg_listings");
            long now = System.currentTimeMillis() / 1000;
            for (int j = 0; a != null && j < a.length(); j++) {
                JSONObject e = a.getJSONObject(j);
                long st = e.optLong("start_timestamp"), en = e.optLong("stop_timestamp");
                if (st <= now && en > now) {
                    String t = e.optString("title");
                    try { t = new String(android.util.Base64.decode(t, android.util.Base64.DEFAULT), "UTF-8"); } catch (Exception x) { }
                    e.put("t", t); return e;
                }
            }
        } catch (Exception e) { }
        return null;
    }
    private long serverOffset = Long.MIN_VALUE; // heure du serveur - temps universel, en ms
    private String serverTime(long utcMs) {
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyy-MM-dd:HH-mm", java.util.Locale.US);
        f.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        return f.format(new java.util.Date(utcMs + (serverOffset == Long.MIN_VALUE ? 0 : serverOffset)));
    }
    private void learnOffset(JSONObject e) {
        try {
            java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US);
            f.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            long naive = f.parse(e.optString("start")).getTime();
            serverOffset = naive - e.optLong("start_timestamp") * 1000;
        } catch (Exception x) { }
    }
    // rejoue la chaîne i en différé, à partir de l'heure startUtc (ms), et place la lecture à offMs
    private Object[] lastShift = null; private boolean shiftAlt = false;
    private void playShift(int i, long startUtcMs, long offMs, String label) { shiftAlt = false; playShift(i, startUtcMs, offMs, label, 0L); }
    private void playShift(int i, long startUtcMs, long offMs, String label, long durMin) {
        long floor = startUtcMs - (startUtcMs % 60000);
        long mins = durMin > 0 ? durMin : Math.max(30, (System.currentTimeMillis() - floor) / 60000 + 120);
        lastShift = new Object[]{i, startUtcMs, offMs, label, mins};
        // deux façons d'écrire l'adresse du replay selon les fournisseurs
        String url = shiftAlt
                ? xtBase + "/streaming/timeshift.php?username=" + enc(xtUser) + "&password=" + enc(xtPass) + "&stream=" + cids.get(i) + "&start=" + serverTime(floor) + "&duration=" + mins
                : xtBase + "/timeshift/" + enc(xtUser) + "/" + enc(xtPass) + "/" + mins + "/" + serverTime(floor) + "/" + cids.get(i) + ".ts";
        if (!liveOrig.containsKey(i)) liveOrig.put(i, player.getMediaItemAt(i));
        MediaItem m = new MediaItem.Builder().setUri(Uri.parse(url)).setMediaMetadata(new MediaMetadata.Builder().setTitle(items.get(i)[1]).setSubtitle(label).build()).build();
        player.replaceMediaItem(i, m);
        player.seekTo(i, Math.max(0, offMs + (startUtcMs - floor)));
        player.prepare(); player.play();
        if (hintText != null) hintText.setText("EN DIFFÉRÉ     ◀ ▶  10 s     ▼  Options (revenir au direct)");
        android.widget.Toast.makeText(this, label, android.widget.Toast.LENGTH_SHORT).show();
    }
    private void backToLive() {
        if (player == null) return;
        int i = player.getCurrentMediaItemIndex();
        MediaItem o = liveOrig.remove(i);
        if (o != null) { player.replaceMediaItem(i, o); player.seekToDefaultPosition(i); player.prepare(); player.play(); }
        if (hintText != null) hintText.setText("▲ ▼  chaînes     OK  pause     ◀  depuis le début     ▼  Options");
        android.widget.Toast.makeText(this, "Retour au direct", android.widget.Toast.LENGTH_SHORT).show();
    }
    private void restoreAll() { for (java.util.Map.Entry<Integer, MediaItem> en : liveOrig.entrySet()) player.replaceMediaItem(en.getKey(), en.getValue()); liveOrig.clear(); }
    private void fromStart() {
        final int i = player.getCurrentMediaItemIndex();
        if (!canShift(i)) { android.widget.Toast.makeText(this, "Pas de replay pour cette chaîne chez ton fournisseur", android.widget.Toast.LENGTH_LONG).show(); return; }
        new Thread(() -> {
            JSONObject e = nowProg(cids.get(i));
            ui.post(() -> {
                if (e == null) { android.widget.Toast.makeText(this, "Programme introuvable dans le guide", android.widget.Toast.LENGTH_LONG).show(); return; }
                learnOffset(e);
                long st = e.optLong("start_timestamp"), en = e.optLong("stop_timestamp");
                playShift(i, st * 1000, 0, "Depuis le début : " + e.optString("t"), 0L);
            });
        }).start();
    }
    // reprise après une pause sur le direct : si la chaîne a le replay, on repart de l'endroit exact de la pause
    private static boolean notRemote(KeyEvent e) {
        android.view.InputDevice d = e.getDevice();
        if (d == null || d.isVirtual()) return true;
        String n = String.valueOf(d.getName()).toLowerCase(java.util.Locale.ROOT);
        return n.contains("cec") || n.contains("hdmi");
    }
    private void resumeLive() {
        final int i = player.getCurrentMediaItemIndex();
        final long at = pausedAt; pausedAt = 0;
        // pause de plus de 30 min (télé en veille, nuit…) : on revient simplement au direct
        if (at > 0 && System.currentTimeMillis() - at > 30 * 60000) { player.seekToDefaultPosition(i); player.prepare(); player.play(); return; }
        if (at == 0 || shifted() || !canShift(i) || System.currentTimeMillis() - at < 15000) { player.play(); return; }
        new Thread(() -> {
            JSONObject e = serverOffset == Long.MIN_VALUE ? nowProg(cids.get(i)) : null;
            ui.post(() -> { if (e != null) learnOffset(e); playShift(i, at, 0, "En différé de " + fmt(System.currentTimeMillis() - at)); });
        }).start();
    }
    private final java.util.Map<String, android.graphics.Bitmap> logoBmp = new java.util.HashMap<>();
    private android.widget.ImageView logoView;
    private final JSONObject marked = new JSONObject();
    private boolean autoSkip = false;
    private android.widget.Button skipBtn;
    private int skippedIdx = -1;
    private long introEnd() {
        if (player == null) return 0;
        int i = player.getCurrentMediaItemIndex();
        return i >= 0 && i < intros.size() ? intros.get(i) : 0;
    }
    private boolean skipVisible() { return skipBtn != null && skipBtn.getVisibility() == View.VISIBLE; }
    private void doSkip() { long ib = introEnd(); if (ib > 0 && player != null) player.seekTo(ib); skipBtn.setVisibility(View.GONE); }
    private final Runnable introTick = new Runnable() {
        @Override public void run() {
            if (player == null || asleep) return;
            long ib = introEnd(), pos = player.getCurrentPosition();
            boolean in = ib > 0 && pos > 1000 && pos < ib - 2000;
            int i = player.getCurrentMediaItemIndex();
            if (in && autoSkip && skippedIdx != i) { skippedIdx = i; player.seekTo(ib); android.widget.Toast.makeText(PlayerActivity.this, "Intro passée", android.widget.Toast.LENGTH_SHORT).show(); in = false; }
            if (skipBtn != null) {
                boolean was = skipVisible();
                skipBtn.setVisibility(in ? View.VISIBLE : View.GONE);
                if (in && !was && !view.isControllerFullyVisible()) skipBtn.requestFocus();
            }
            ui.postDelayed(this, 500);
        }
    };
    private void markIntro() {
        if (player == null) return;
        int i = player.getCurrentMediaItemIndex();
        if (i < 0 || i >= sids.size() || sids.get(i).isEmpty()) { android.widget.Toast.makeText(this, "Seulement pour les séries", android.widget.Toast.LENGTH_SHORT).show(); return; }
        String sid = sids.get(i); long pos = player.getCurrentPosition();
        long v = pos < 10000 ? 0 : pos;
        for (int j = 0; j < sids.size(); j++) if (sid.equals(sids.get(j))) intros.set(j, v);
        try { marked.put(sid, v); } catch (Exception e) { }
        long s2 = pos / 1000;
        android.widget.Toast.makeText(this, v == 0 ? "Intro effacée pour cette série" : "Fin de l'intro enregistrée à " + (s2 / 60) + ":" + String.format(java.util.Locale.FRANCE, "%02d", s2 % 60) + " : « Passer l'intro » apparaîtra sur tous les épisodes", android.widget.Toast.LENGTH_LONG).show();
    }
    private boolean asleep = false;
    private float vol = 1f;
    // minuterie du Dodo : le son baisse sur la dernière minute, puis écran noir (la télé peut se mettre en veille)
    private final Runnable fade = new Runnable() {
        @Override public void run() {
            if (player == null) return;
            vol -= 1f / 60f;
            if (vol > 0) { player.setVolume(vol); ui.postDelayed(this, 1000); return; }
            goodNight();
        }
    };
    private void goodNight() {
        asleep = true;
        try { player.pause(); player.stop(); } catch (Exception e) { }
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        WindowManager.LayoutParams lp = getWindow().getAttributes(); lp.screenBrightness = 0.01f; getWindow().setAttributes(lp);
        view.setVisibility(View.GONE); info.setVisibility(View.GONE); spin.setVisibility(View.GONE);
        errText.setBackgroundColor(Color.BLACK); errText.setTextColor(Color.parseColor("#33FFFFFF"));
        errText.setText("Bonne nuit 🌙"); errText.setVisibility(View.VISIBLE);
        ui.removeCallbacks(watch);
    }

    private int dp(float v) { return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()); }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((th, ex) -> {
            try { java.io.StringWriter sw = new java.io.StringWriter(); ex.printStackTrace(new java.io.PrintWriter(sw)); getSharedPreferences("frs", MODE_PRIVATE).edit().putString("crash", "lecteur : " + sw.toString().substring(0, Math.min(1500, sw.toString().length()))).commit(); } catch (Throwable t) { }
            if (prev != null) prev.uncaughtException(th, ex);
        });
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        int index = 0; long start = 0;
        try {
            String raw = PENDING != null ? PENDING : getIntent().getStringExtra("data");
            if (state == null) PENDING = null;
            if (raw == null) raw = state != null ? state.getString("data") : null;
            dataRaw = raw;
            JSONObject d = new JSONObject(raw);
            live = d.optBoolean("live");
            index = d.optInt("index");
            start = d.optLong("start");
            sleepMs = d.optLong("sleep");
            autoSkip = d.optBoolean("autoskip");
            autoQ = d.optBoolean("autoq", true);
            org.json.JSONArray ra = d.optJSONArray("rem");
            for (int j = 0; ra != null && j < ra.length(); j++) rems.add(ra.getJSONObject(j));
            JSONObject xt = d.optJSONObject("xt");
            if (xt != null) { xtBase = xt.optString("base"); xtUser = xt.optString("user"); xtPass = xt.optString("pass"); }
            JSONArray l = d.getJSONArray("list");
            for (int i = 0; i < l.length(); i++) {
                JSONObject o = l.getJSONObject(i);
                items.add(new String[]{o.optString("url"), o.optString("title"), o.optString("sub")});
                sids.add(o.optString("sid")); intros.add(o.optLong("ib")); logos.add(o.optString("logo"));
                cids.add(o.optString("cid")); arcs.add(o.optInt("arc") > 0);
                List<String> al = new ArrayList<>(); org.json.JSONArray aa = o.optJSONArray("alts");
                for (int z = 0; aa != null && z < aa.length(); z++) al.add(aa.getJSONArray(z).getString(0) + "\u0001" + aa.getJSONArray(z).getString(1));
                altUrls.add(al); altCur.add(0);
            }
        } catch (Exception e) { finishWith(0, 0, 0); return; }
        if (items.isEmpty()) { finishWith(0, 0, 0); return; }

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        view = (PlayerView) getLayoutInflater().inflate(R.layout.frs_player, root, false);
        view.setKeepContentOnPlayerReset(false);
        view.setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER);
        view.setUseController(true);
        view.setControllerShowTimeoutMs(live ? 5000 : 3500);
        view.setShowNextButton(items.size() > 1);
        view.setShowPreviousButton(items.size() > 1);
        view.setShowFastForwardButton(!live);
        view.setShowRewindButton(!live);
        view.setControllerAutoShow(false);
        view.setControllerVisibilityListener((PlayerView.ControllerVisibilityListener) v -> { if (v == View.VISIBLE) showInfo(); });
        root.addView(view, new FrameLayout.LayoutParams(-1, -1));

        spin = new ProgressBar(this);
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(dp(56), dp(56), Gravity.CENTER);
        root.addView(spin, sp);

        // bandeau de la chaîne / du titre
        info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#EB111116")); bg.setCornerRadius(dp(14)); bg.setStroke(dp(1), Color.parseColor("#2A2A34"));
        info.setBackground(bg);
        info.setPadding(dp(20), dp(14), dp(24), dp(14));
        infoTitle = new TextView(this); infoTitle.setTextColor(Color.WHITE); infoTitle.setTextSize(20); infoTitle.setTypeface(Typeface.DEFAULT_BOLD);
        infoSub = new TextView(this); infoSub.setTextColor(Color.parseColor("#A3A3B2")); infoSub.setTextSize(14);
        logoView = new android.widget.ImageView(this);
        logoView.setAdjustViewBounds(true); logoView.setMaxHeight(dp(110)); logoView.setMaxWidth(dp(360));
        logoView.setScaleType(android.widget.ImageView.ScaleType.FIT_START);
        logoView.setVisibility(View.GONE);
        info.addView(logoView); info.addView(infoTitle); info.addView(infoSub);
        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
        ip.setMargins(dp(40), 0, dp(40), dp(36));
        root.addView(info, ip);

        errText = new TextView(this);
        errText.setTextColor(Color.WHITE); errText.setTextSize(18); errText.setGravity(Gravity.CENTER);
        errText.setBackgroundColor(Color.parseColor("#B3000000")); errText.setPadding(dp(30), dp(30), dp(30), dp(30));
        errText.setVisibility(View.GONE);
        root.addView(errText, new FrameLayout.LayoutParams(-1, -1));

        skipBtn = new android.widget.Button(this);
        skipBtn.setText("Passer l'intro  ⏭");
        skipBtn.setAllCaps(false);
        skipBtn.setTextSize(17); skipBtn.setTypeface(Typeface.DEFAULT_BOLD);
        skipBtn.setTextColor(Color.BLACK);
        GradientDrawable sb = new GradientDrawable(); sb.setColor(Color.parseColor("#EBFFFFFF")); sb.setCornerRadius(dp(12));
        GradientDrawable sbOn = new GradientDrawable(); sbOn.setColor(Color.WHITE); sbOn.setCornerRadius(dp(12)); sbOn.setStroke(dp(3), Color.parseColor("#7B5CFF"));
        android.graphics.drawable.StateListDrawable sl = new android.graphics.drawable.StateListDrawable();
        sl.addState(new int[]{android.R.attr.state_focused}, sbOn); sl.addState(new int[]{}, sb);
        skipBtn.setBackground(sl);
        skipBtn.setPadding(dp(26), dp(10), dp(26), dp(10));
        skipBtn.setFocusable(true);
        skipBtn.setVisibility(View.GONE);
        skipBtn.setOnClickListener(v -> doSkip());
        FrameLayout.LayoutParams kp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
        kp.setMargins(dp(40), 0, dp(48), dp(96));
        root.addView(skipBtn, kp);

        remBanner = new TextView(this);
        remBanner.setTextColor(Color.WHITE); remBanner.setTextSize(17); remBanner.setTypeface(Typeface.DEFAULT_BOLD);
        remBanner.setPadding(dp(22), dp(14), dp(22), dp(14));
        remBanner.setBackgroundResource(R.drawable.frs_glass);
        remBanner.setVisibility(View.GONE);
        FrameLayout.LayoutParams rp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
        rp.setMargins(0, dp(36), dp(44), 0);
        root.addView(remBanner, rp);

        netPanel = new LinearLayout(this); netPanel.setOrientation(LinearLayout.VERTICAL);
        netPanel.setBackgroundResource(R.drawable.frs_glass);
        netPanel.setPadding(dp(22), dp(14), dp(26), dp(14));
        netPanel.setVisibility(View.GONE);
        nWifi = netLine(netPanel, "Wi-Fi"); nNet = netLine(netPanel, "Internet"); nFlux = netLine(netPanel, "Flux");
        View sep = new View(this); sep.setBackgroundColor(Color.parseColor("#55FFFFFF"));
        LinearLayout.LayoutParams sp2 = new LinearLayout.LayoutParams(-1, dp(1)); sp2.setMargins(0, dp(10), 0, dp(10)); netPanel.addView(sep, sp2);
        nAll = new TextView(this); nAll.setTextSize(16); nAll.setTypeface(Typeface.DEFAULT_BOLD); netPanel.addView(nAll);
        FrameLayout.LayoutParams np = new FrameLayout.LayoutParams(dp(470), -2, Gravity.TOP | Gravity.START);
        np.setMargins(dp(44), dp(36), 0, 0);
        root.addView(netPanel, np);
        setContentView(root);

        DefaultTrackSelector ts = new DefaultTrackSelector(this);
        subsOn = getSharedPreferences("frs", MODE_PRIVATE).getBoolean("subs", false);
        // sous-titres coupés par défaut ; le bouton CC (ou la touche sous-titres) les remet
        ts.setParameters(ts.buildUponParameters().setPreferredAudioLanguages("fr", "fra", "fre").setPreferredTextLanguage("fr")
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !subsOn)
                .setForceHighestSupportedBitrate(true));
        DefaultHttpDataSource.Factory http = new DefaultHttpDataSource.Factory()
                .setUserAgent("VLC/3.0.20 LibVLC/3.0.20")
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(15000).setReadTimeoutMs(20000);
        DefaultExtractorsFactory ex = new DefaultExtractorsFactory()
                .setTsExtractorFlags(DefaultTsPayloadReaderFactory.FLAG_ALLOW_NON_IDR_KEYFRAMES | DefaultTsPayloadReaderFactory.FLAG_DETECT_ACCESS_UNITS);
        DefaultRenderersFactory rf = new DefaultRenderersFactory(this).setEnableDecoderFallback(true)
                .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER);
        DefaultLoadControl lc = new DefaultLoadControl.Builder()
                // films / séries : on garde jusqu'à 3 min d'avance (et 30 s en arrière) pour ne jamais baisser en qualité
                .setBufferDurationsMs(live ? 20000 : 60000, live ? 60000 : 180000, 2500, 5000)
                .setBackBuffer(live ? 0 : 30000, true)
                .setTargetBufferBytes(live ? C.LENGTH_UNSET : 200 * 1024 * 1024)
                .setPrioritizeTimeOverSizeThresholds(true).build();
        bwm = androidx.media3.exoplayer.upstream.DefaultBandwidthMeter.getSingletonInstance(this);
        player = new ExoPlayer.Builder(this, rf)
                .setBandwidthMeter(bwm)
                .setLoadControl(lc)
                .setSeekBackIncrementMs(10000)
                .setSeekForwardIncrementMs(10000)
                .setTrackSelector(ts)
                .setMediaSourceFactory(new DefaultMediaSourceFactory(new androidx.media3.datasource.DefaultDataSource.Factory(this, http), ex))
                .build();
        view.setPlayer(player);
        leftText = view.findViewById(R.id.frs_left);
        hintText = view.findViewById(R.id.frs_hint);
        if (hintText != null && live) hintText.setText("▲ ▼  chaînes     OK  pause     ◀  depuis le début     ▼  Options");
        ui.post(leftTick);

        List<MediaItem> mi = new ArrayList<>();
        for (String[] it : items) {
            MediaItem.Builder b = new MediaItem.Builder().setUri(Uri.parse(it[0]))
                    .setMediaMetadata(new MediaMetadata.Builder().setTitle(it[1]).setSubtitle(it[2]).build());
            String low = it[0].toLowerCase();
            int q = low.indexOf('?'); if (q > 0) low = low.substring(0, q);
            if (low.endsWith(".m3u8")) b.setMimeType(MimeTypes.APPLICATION_M3U8);
            if (live) b.setLiveConfiguration(new MediaItem.LiveConfiguration.Builder().setTargetOffsetMs(8000).build());
            mi.add(b.build());
        }
        // en direct, si le serveur coupe le flux, on relance la même chaîne (au lieu de rester figé)
        player.setRepeatMode(live ? Player.REPEAT_MODE_ONE : Player.REPEAT_MODE_OFF);
        player.setMediaItems(mi, Math.max(0, Math.min(index, mi.size() - 1)), live ? C.TIME_UNSET : start);
        player.addListener(new Player.Listener() {
            @Override
            public void onIsPlayingChanged(boolean playing) {
                if (playing || asleep || errText.getVisibility() == View.VISIBLE) { netPanel.setVisibility(View.GONE); ui.removeCallbacks(netTick); }
                else if (player.getPlaybackState() == Player.STATE_READY) { netPanel.setVisibility(View.VISIBLE); ui.removeCallbacks(netTick); ui.post(netTick); }
            }
            @Override
            public void onPlayWhenReadyChanged(boolean pwr, int reason) {
                // sur le direct, une pause qui ne vient pas de nous (son, système…) est annulée
                if (live && !pwr && !asleep && reason != Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST) ui.postDelayed(() -> { if (player != null && !player.getPlayWhenReady() && !asleep) player.play(); }, 500);
            }
            @Override
            public void onPlaybackStateChanged(int st) {
                spin.setVisibility(st == Player.STATE_BUFFERING ? View.VISIBLE : View.GONE);
                if (st == Player.STATE_READY) { retries = 0; errText.setVisibility(View.GONE); }
                if (st == Player.STATE_ENDED && !live) { if (sleepMs > 0 && !asleep) { ui.removeCallbacks(fade); goodNight(); } else if (!asleep) finishWith(player.getCurrentMediaItemIndex(), 0, 0); }
            }
            @Override
            public void onMediaItemTransition(MediaItem m, int reason) {
                retries = 0; errText.setVisibility(View.GONE);
                showInfo();
            }
            @Override
            public void onPlayerError(PlaybackException e) {
                spin.setVisibility(View.GONE);
                if (e.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW && player != null) {
                    // après une longue pause sur une chaîne : on revient au direct
                    player.seekToDefaultPosition(); player.prepare(); player.play(); return;
                }
                if (shifted() && !shiftAlt && lastShift != null) {
                    shiftAlt = true;
                    playShift((Integer) lastShift[0], (Long) lastShift[1], (Long) lastShift[2], (String) lastShift[3], (Long) lastShift[4]);
                    return;
                }
                if (retries < 6) {
                    retries++;
                    ui.postDelayed(() -> reconnect(), Math.min(1000L * retries, 4000L));
                    return;
                }
                errText.setText((live ? "Cette chaîne ne passe pas pour le moment.\nEssaie une autre chaîne avec ⬆ ⬇" : "Cette vidéo ne se lance pas.\nAppuie sur OK pour réessayer, Retour pour quitter")
                        + "\n\n" + e.getErrorCodeName());
                errText.setVisibility(View.VISIBLE);
            }
        });
        player.prepare();
        player.play();
        showInfo();
        ui.postDelayed(watch, 3000);
        if (sleepMs > 0) ui.postDelayed(fade, Math.max(1000, sleepMs - 60000));
        ui.postDelayed(introTick, 1000);
        if (live) ui.postDelayed(qTick, 3000);
        if (!rems.isEmpty()) ui.postDelayed(remTick, 3000);
    }

    private void showInfo() {
        if (player == null) return;
        int i = player.getCurrentMediaItemIndex();
        if (i < 0 || i >= items.size()) return;
        infoTitle.setText(items.get(i)[1]);
        final String lg = i < logos.size() ? logos.get(i) : "";
        if (lg != null && !lg.isEmpty()) {
            android.graphics.Bitmap bm = logoBmp.get(lg);
            if (bm != null) { logoView.setImageBitmap(bm); logoView.setVisibility(View.VISIBLE); infoTitle.setVisibility(View.GONE); info.setBackground(null); }
            else new Thread(() -> { try { java.io.InputStream in = new java.net.URL(lg).openStream(); android.graphics.Bitmap b = android.graphics.BitmapFactory.decodeStream(in); in.close(); if (b != null) { logoBmp.put(lg, b); ui.post(this::showInfo); } } catch (Exception ex) { } }).start();
        } else { logoView.setVisibility(View.GONE); infoTitle.setVisibility(View.VISIBLE); }
        String sub = items.get(i)[2];
        infoSub.setText(sub);
        infoSub.setVisibility(sub == null || sub.isEmpty() ? View.GONE : View.VISIBLE);
        info.setVisibility(View.VISIBLE);
        ui.removeCallbacks(hideInfo);
        ui.postDelayed(hideInfo, live ? 4000 : 3000);
    }

    private boolean subsOn = false;
    private View cc;
    private TextView leftText, hintText;
    private float speed = 1f;
    // temps restant, à droite de la barre
    private final Runnable leftTick = new Runnable() {
        @Override public void run() {
            if (player == null) return;
            long d = player.getDuration(), p2 = player.getCurrentPosition();
            if (leftText != null) leftText.setText(shifted() ? "EN DIFFÉRÉ" : live || d == C.TIME_UNSET || d <= 0 ? "EN DIRECT" : "-" + fmt(d - p2));
            ui.postDelayed(this, 500);
        }
    };
    private static String fmt(long ms) {
        long s2 = Math.max(0, ms / 1000), h = s2 / 3600, m = (s2 / 60) % 60, sec = s2 % 60;
        return h > 0 ? h + ":" + String.format(java.util.Locale.FRANCE, "%02d:%02d", m, sec) : m + ":" + String.format(java.util.Locale.FRANCE, "%02d", sec);
    }
    // ---------- panneau Options (▼) : audio, sous-titres, vitesse, intro ----------
    private android.widget.ScrollView opts;
    private boolean optsOpen() { return opts != null && opts.getVisibility() == View.VISIBLE; }
    private void closeOpts() { if (opts != null) opts.setVisibility(View.GONE); }
    private TextView optRow(LinearLayout box, String txt, boolean check, View.OnClickListener ok) {
        TextView t = new TextView(this);
        t.setText((check ? "✓   " : "      ") + txt);
        t.setTextColor(Color.WHITE); t.setTextSize(18); t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(dp(20), dp(12), dp(20), dp(12));
        t.setFocusable(true); t.setClickable(true);
        GradientDrawable on = new GradientDrawable(); on.setColor(Color.parseColor("#F2FFFFFF")); on.setCornerRadius(dp(18));
        android.graphics.drawable.StateListDrawable sl = new android.graphics.drawable.StateListDrawable();
        sl.addState(new int[]{android.R.attr.state_focused}, on); sl.addState(new int[]{}, new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        t.setBackground(sl);
        t.setOnFocusChangeListener((v, f) -> t.setTextColor(f ? Color.parseColor("#111111") : Color.WHITE));
        t.setOnClickListener(ok);
        box.addView(t, new LinearLayout.LayoutParams(-1, -2));
        return t;
    }
    private void optHead(LinearLayout box, String txt) {
        TextView h = new TextView(this); h.setText(txt); h.setTextColor(Color.parseColor("#E6FFFFFF")); h.setTextSize(15); h.setTypeface(Typeface.DEFAULT_BOLD);
        h.setPadding(dp(20), dp(16), dp(20), dp(6));
        box.addView(h);
    }
    private String langName(String l) {
        if (l == null || l.isEmpty() || "und".equals(l)) return "";
        try { String n = new java.util.Locale(l).getDisplayLanguage(java.util.Locale.FRANCE); return n.isEmpty() ? l : n.substring(0, 1).toUpperCase(java.util.Locale.FRANCE) + n.substring(1); } catch (Exception e) { return l; }
    }
    private void openOpts() {
        if (player == null) return;
        view.hideController();
        FrameLayout root = (FrameLayout) view.getParent();
        if (opts == null) {
            opts = new android.widget.ScrollView(this);
            opts.setBackgroundResource(R.drawable.frs_glass);
            opts.setPadding(dp(16), dp(14), dp(16), dp(14));
            opts.setClipToPadding(false);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(520), -1, Gravity.CENTER);
            lp.setMargins(0, dp(40), 0, dp(40));
            root.addView(opts, lp);
        }
        opts.removeAllViews();
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        opts.addView(box);
        TextView first = null;
        androidx.media3.common.Tracks tr = player.getCurrentTracks();
        // audio
        java.util.List<androidx.media3.common.Tracks.Group> au = new ArrayList<>(), tx = new ArrayList<>();
        for (androidx.media3.common.Tracks.Group g : tr.getGroups()) { if (g.getType() == C.TRACK_TYPE_AUDIO) au.add(g); else if (g.getType() == C.TRACK_TYPE_TEXT) tx.add(g); }
        if (!au.isEmpty()) {
            optHead(box, "Audio");
            int n = 1;
            for (androidx.media3.common.Tracks.Group g : au) for (int j = 0; j < g.length; j++) {
                androidx.media3.common.Format f = g.getTrackFormat(j);
                String nm = f.label != null ? f.label : langName(f.language);
                if (nm.isEmpty()) nm = "Piste " + n;
                if (f.channelCount >= 6) nm += " · 5.1";
                n++;
                final androidx.media3.common.Tracks.Group gg = g; final int jj = j;
                TextView t = optRow(box, nm, g.isTrackSelected(j), v -> { player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon().setOverrideForType(new androidx.media3.common.TrackSelectionOverride(gg.getMediaTrackGroup(), jj)).build()); closeOpts(); });
                if (first == null) first = t;
            }
        }
        // sous-titres
        optHead(box, "Sous-titres");
        TextView off = optRow(box, "Désactivés", !subsOn, v -> { if (subsOn) toggleSubs(); closeOpts(); });
        if (first == null) first = off;
        for (androidx.media3.common.Tracks.Group g : tx) for (int j = 0; j < g.length; j++) {
            androidx.media3.common.Format f = g.getTrackFormat(j);
            String nm = f.label != null ? f.label : langName(f.language);
            if (nm.isEmpty()) nm = "Sous-titres " + (j + 1);
            if ((f.selectionFlags & C.SELECTION_FLAG_FORCED) != 0) nm += " (forcés)";
            final androidx.media3.common.Tracks.Group gg = g; final int jj = j;
            optRow(box, nm, subsOn && g.isTrackSelected(j), v -> {
                subsOn = true; getSharedPreferences("frs", MODE_PRIVATE).edit().putBoolean("subs", true).apply();
                player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false).setOverrideForType(new androidx.media3.common.TrackSelectionOverride(gg.getMediaTrackGroup(), jj)).build());
                closeOpts();
            });
        }
        if (live) {
            int ci = player.getCurrentMediaItemIndex();
            optHead(box, "Direct");
            if (shifted()) optRow(box, "Revenir au direct", false, v -> { closeOpts(); backToLive(); });
            if (canShift(ci)) optRow(box, "Regarder depuis le début de l'émission", false, v -> { closeOpts(); fromStart(); });
            else optRow(box, "Pas de replay pour cette chaîne", false, v -> closeOpts());
        }
        if (!live) {
            optHead(box, "Vitesse");
            float[] sp = {0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f};
            for (float v0 : sp) { final float vv = v0; optRow(box, (v0 == 1f ? "Normale" : String.valueOf(v0).replace(".0", "").replace(".", ",") + "×"), Math.abs(speed - v0) < .01f, v -> { speed = vv; player.setPlaybackSpeed(vv); closeOpts(); }); }
            int i = player.getCurrentMediaItemIndex();
            if (i >= 0 && i < sids.size() && !sids.get(i).isEmpty()) {
                optHead(box, "Série");
                optRow(box, "Fin de l'intro ici (" + fmt(player.getCurrentPosition()) + ")", false, v -> { markIntro(); closeOpts(); });
            }
        }
        opts.setVisibility(View.VISIBLE);
        opts.scrollTo(0, 0);
        if (first != null) first.requestFocus();
    }

    private void toggleSubs() {
        if (player == null) return;
        subsOn = !subsOn;
        player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !subsOn).build());
        getSharedPreferences("frs", MODE_PRIVATE).edit().putBoolean("subs", subsOn).apply();
        if (cc != null) cc.setAlpha(subsOn ? 1f : .45f);
        android.widget.Toast.makeText(this, subsOn ? "Sous-titres activés" : "Sous-titres désactivés", android.widget.Toast.LENGTH_SHORT).show();
    }

    private void zap(int d) {
        if (player == null) return;
        int n = items.size(), i = (player.getCurrentMediaItemIndex() + d + n) % n;
        if (!liveOrig.isEmpty()) restoreAll();
        pausedAt = 0;
        if (hintText != null) hintText.setText("▲ ▼  chaînes     OK  pause     ◀  depuis le début     ▼  Options");
        player.seekToDefaultPosition(i);
        player.prepare();
        player.play();
    }

    private void seek(long ms) {
        if (player == null) return;
        long dur = player.getDuration(), p = player.getCurrentPosition() + ms;
        if (dur != C.TIME_UNSET && p > dur - 1000) p = dur - 1000;
        player.seekTo(Math.max(0, p));
        view.showController();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        if (player == null) return super.dispatchKeyEvent(e);
        int k = e.getKeyCode();
        // la télé (HDMI-CEC) envoie parfois « pause » toute seule, par exemple quand elle se met en veille :
        // sur le direct, on ignore ces pauses qui ne viennent pas de la télécommande
        if (live && (k == KeyEvent.KEYCODE_MEDIA_PAUSE || k == KeyEvent.KEYCODE_MEDIA_STOP || (k == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE && notRemote(e)))) return true;
        if (asleep) { if (e.getAction() == KeyEvent.ACTION_UP) finishWith(player.getCurrentMediaItemIndex(), player.getCurrentPosition(), player.getDuration()); return true; }
        if (k == KeyEvent.KEYCODE_BACK) {
            if (e.getAction() == KeyEvent.ACTION_UP) {
                if (optsOpen()) closeOpts();
                else if (view.isControllerFullyVisible()) view.hideController();
                else finishWith(player.getCurrentMediaItemIndex(), player.getCurrentPosition(), player.getDuration());
            }
            return true;
        }
        if (optsOpen()) return super.dispatchKeyEvent(e);
        if (e.getAction() != KeyEvent.ACTION_DOWN) return super.dispatchKeyEvent(e);
        if (k == KeyEvent.KEYCODE_CAPTIONS) { toggleSubs(); return true; }
        if (k == KeyEvent.KEYCODE_MENU || (k == KeyEvent.KEYCODE_DPAD_DOWN && view.isControllerFullyVisible())) { openOpts(); return true; }
        boolean err = errText.getVisibility() == View.VISIBLE;
        if (remCid != null && remBanner.getVisibility() == View.VISIBLE && (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER)) {
            if (e.getAction() == KeyEvent.ACTION_DOWN) { int ix = cids.indexOf(remCid); if (live && ix >= 0) { if (!liveOrig.isEmpty()) restoreAll(); player.seekToDefaultPosition(ix); player.prepare(); player.play(); } remBanner.setVisibility(View.GONE); remCid = null; }
            return true;
        }
        if (!live && skipVisible() && !view.isControllerFullyVisible() && (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER)) { doSkip(); return true; }
        if (live) {
            switch (k) {
                case KeyEvent.KEYCODE_CHANNEL_UP: zap(-1); return true;
                case KeyEvent.KEYCODE_CHANNEL_DOWN: zap(1); return true;
                case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE: case KeyEvent.KEYCODE_MEDIA_PLAY: case KeyEvent.KEYCODE_MEDIA_PAUSE:
                    if (player.getPlayWhenReady()) { player.pause(); if (!shifted()) pausedAt = System.currentTimeMillis(); } else if (shifted()) player.play(); else resumeLive();
                    view.showController(); return true;
                case KeyEvent.KEYCODE_MEDIA_REWIND: if (shifted()) seek(-10000); else fromStart(); return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_DOWN && view.isControllerFullyVisible()) { openOpts(); return true; }
            if (!shifted() && k == KeyEvent.KEYCODE_DPAD_LEFT && e.getRepeatCount() == 0) { fromStart(); return true; }
            if (shifted() && (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT)) { boolean held = e.getRepeatCount() > 0; seek((k == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1) * (held ? 60000 : 10000)); return true; }
            if (view.isControllerFullyVisible() && (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER) && !err) {
                if (player.getPlayWhenReady()) { player.pause(); if (!shifted()) pausedAt = System.currentTimeMillis(); } else if (shifted()) player.play(); else resumeLive();
                view.showController(); return true;
            }
            if (err && (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER)) { retries = 0; errText.setVisibility(View.GONE); player.prepare(); player.play(); return true; }
            if (!view.isControllerFullyVisible()) {
                // barre cachée : ⬆ ⬇ changent de chaîne, OK affiche les commandes (pause, chaîne suivante…)
                switch (k) {
                    case KeyEvent.KEYCODE_DPAD_UP: zap(-1); return true;
                    case KeyEvent.KEYCODE_DPAD_DOWN: zap(1); return true;
                    case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_ENTER:
                        if (!player.getPlayWhenReady() && !err) { if (shifted()) player.play(); else resumeLive(); }
                        view.showController(); return true;
                    case KeyEvent.KEYCODE_INFO: case KeyEvent.KEYCODE_MENU:
                        view.showController(); return true;
                    case KeyEvent.KEYCODE_DPAD_LEFT: case KeyEvent.KEYCODE_DPAD_RIGHT:
                        showInfo(); return true;
                }
            }
            return super.dispatchKeyEvent(e);
        }
        // films et séries
        if (err && (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER)) { retries = 0; errText.setVisibility(View.GONE); player.prepare(); player.play(); return true; }
        switch (k) {
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE: case KeyEvent.KEYCODE_MEDIA_PLAY: case KeyEvent.KEYCODE_MEDIA_PAUSE:
                if (player.isPlaying()) player.pause(); else player.play();
                view.showController(); return true;
            case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD: seek(10000); return true;
            case KeyEvent.KEYCODE_MEDIA_REWIND: seek(-10000); return true;
            case KeyEvent.KEYCODE_CHANNEL_DOWN: case KeyEvent.KEYCODE_MEDIA_NEXT: if (player.hasNextMediaItem()) player.seekToNextMediaItem(); return true;
            case KeyEvent.KEYCODE_CHANNEL_UP: case KeyEvent.KEYCODE_MEDIA_PREVIOUS: if (player.hasPreviousMediaItem()) player.seekToPreviousMediaItem(); return true;
        }
        {
            // ⬅ ➡ : 10 s (1 min en restant appuyé), OK : pause, ⬇ : Options
            boolean held = e.getRepeatCount() > 0;
            switch (k) {
                case KeyEvent.KEYCODE_DPAD_LEFT: seek(held ? -60000 : -10000); view.showController(); return true;
                case KeyEvent.KEYCODE_DPAD_RIGHT: seek(held ? 60000 : 10000); view.showController(); return true;
                case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_ENTER:
                    if (player.isPlaying()) player.pause(); else player.play();
                    view.showController(); return true;
                case KeyEvent.KEYCODE_DPAD_UP: case KeyEvent.KEYCODE_DPAD_DOWN:
                    view.showController(); return true;
            }
        }
        return super.dispatchKeyEvent(e);
    }

    private void finishWith(int index, long pos, long dur) {
        if (done) return;
        done = true;
        try {
            JSONObject r = new JSONObject();
            r.put("index", index); r.put("pos", Math.max(0, pos)); r.put("dur", dur == C.TIME_UNSET ? 0 : Math.max(0, dur));
            if (marked.length() > 0) r.put("intro", marked);
            setResult(RESULT_OK, new Intent().putExtra("result", r.toString()));
        } catch (Exception e) { setResult(RESULT_OK); }
        release();
        finish();
    }

    private void release() {
        ui.removeCallbacks(watch);
        ui.removeCallbacksAndMessages(null);
        if (player != null) { try { player.release(); } catch (Exception e) { } player = null; }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (!done && player != null && !isChangingConfigurations()) finishWith(player.getCurrentMediaItemIndex(), player.getCurrentPosition(), player.getDuration());
    }

    @Override
    protected void onDestroy() { release(); super.onDestroy(); }
}
