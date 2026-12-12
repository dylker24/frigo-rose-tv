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
    // « Passer l'intro » : fin du générique par série (en ms), marquée depuis le bouton Intro du lecteur
    private final List<String> sids = new ArrayList<>();
    private final List<Long> intros = new ArrayList<>();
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
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        int index = 0; long start = 0;
        try {
            JSONObject d = new JSONObject(getIntent().getStringExtra("data"));
            live = d.optBoolean("live");
            index = d.optInt("index");
            start = d.optLong("start");
            sleepMs = d.optLong("sleep");
            autoSkip = d.optBoolean("autoskip");
            JSONArray l = d.getJSONArray("list");
            for (int i = 0; i < l.length(); i++) {
                JSONObject o = l.getJSONObject(i);
                items.add(new String[]{o.optString("url"), o.optString("title"), o.optString("sub")});
                sids.add(o.optString("sid")); intros.add(o.optLong("ib"));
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
        info.addView(infoTitle); info.addView(infoSub);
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
        player = new ExoPlayer.Builder(this, rf)
                .setLoadControl(lc)
                .setSeekBackIncrementMs(10000)
                .setSeekForwardIncrementMs(10000)
                .setTrackSelector(ts)
                .setMediaSourceFactory(new DefaultMediaSourceFactory(http, ex))
                .build();
        view.setPlayer(player);
        cc = view.findViewById(R.id.frs_cc);
        if (cc != null) { cc.setOnClickListener(v -> toggleSubs()); cc.setAlpha(subsOn ? 1f : .45f); }
        View ibtn = view.findViewById(R.id.frs_intro);
        if (ibtn != null) { boolean anySeries = false; for (String x : sids) if (!x.isEmpty()) anySeries = true; ibtn.setVisibility(anySeries ? View.VISIBLE : View.GONE); ibtn.setOnClickListener(v -> markIntro()); }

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
    }

    private void showInfo() {
        if (player == null) return;
        int i = player.getCurrentMediaItemIndex();
        if (i < 0 || i >= items.size()) return;
        infoTitle.setText(items.get(i)[1]);
        String sub = items.get(i)[2];
        infoSub.setText(sub);
        infoSub.setVisibility(sub == null || sub.isEmpty() ? View.GONE : View.VISIBLE);
        info.setVisibility(View.VISIBLE);
        ui.removeCallbacks(hideInfo);
        ui.postDelayed(hideInfo, live ? 4000 : 3000);
    }

    private boolean subsOn = false;
    private View cc;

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
        if (asleep) { if (e.getAction() == KeyEvent.ACTION_UP) finishWith(player.getCurrentMediaItemIndex(), player.getCurrentPosition(), player.getDuration()); return true; }
        if (k == KeyEvent.KEYCODE_BACK) {
            if (e.getAction() == KeyEvent.ACTION_UP) {
                if (view.isControllerFullyVisible()) view.hideController();
                else finishWith(player.getCurrentMediaItemIndex(), player.getCurrentPosition(), player.getDuration());
            }
            return true;
        }
        if (e.getAction() != KeyEvent.ACTION_DOWN) return super.dispatchKeyEvent(e);
        if (k == KeyEvent.KEYCODE_CAPTIONS) { toggleSubs(); return true; }
        boolean err = errText.getVisibility() == View.VISIBLE;
        if (!live && skipVisible() && !view.isControllerFullyVisible() && (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER)) { doSkip(); return true; }
        if (live) {
            switch (k) {
                case KeyEvent.KEYCODE_CHANNEL_UP: zap(-1); return true;
                case KeyEvent.KEYCODE_CHANNEL_DOWN: zap(1); return true;
                case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE: case KeyEvent.KEYCODE_MEDIA_PLAY: case KeyEvent.KEYCODE_MEDIA_PAUSE:
                    if (player.isPlaying()) player.pause(); else player.play();
                    view.showController(); return true;
            }
            if (err && (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER)) { retries = 0; errText.setVisibility(View.GONE); player.prepare(); player.play(); return true; }
            if (!view.isControllerFullyVisible()) {
                // barre cachée : ⬆ ⬇ changent de chaîne, OK affiche les commandes (pause, chaîne suivante…)
                switch (k) {
                    case KeyEvent.KEYCODE_DPAD_UP: zap(-1); return true;
                    case KeyEvent.KEYCODE_DPAD_DOWN: zap(1); return true;
                    case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_ENTER: case KeyEvent.KEYCODE_INFO: case KeyEvent.KEYCODE_MENU:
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
        if (!view.isControllerFullyVisible()) {
            // barre cachée : ⬅ ➡ avancent ou reculent directement, OK met en pause
            switch (k) {
                case KeyEvent.KEYCODE_DPAD_LEFT: seek(-10000); return true;
                case KeyEvent.KEYCODE_DPAD_RIGHT: seek(10000); return true;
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
