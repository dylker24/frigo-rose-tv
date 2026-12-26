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
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.extractor.DefaultExtractorsFactory;
import androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory;
import androidx.media3.ui.PlayerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Famille TV : le lecteur le plus simple possible.
 *  Direct : ▲ ▼ pour changer de chaîne, OK pour revoir le nom, Retour pour revenir.
 *  Vidéo  : OK pause / lecture, ◀ ▶ reculer / avancer, Retour pour revenir. Rien d'autre à l'écran. */
@OptIn(markerClass = UnstableApi.class)
public class PlayerActivity extends Activity {
    public static String PENDING = null;

    private final Handler ui = new Handler(Looper.getMainLooper());
    private ExoPlayer player;
    private final List<String[]> items = new ArrayList<>();
    private boolean live;
    private int index;
    private int retries = 0;
    private TextView title, sub, err, pauseTxt, hint;
    private int restartIdx = -1;
    private LinearLayout banner;
    private ProgressBar spin, bar;

    private long lastPos = -1, stuckSince = 0;
    private final Runnable watch = new Runnable() {
        @Override public void run() {
            if (player != null) {
                long p = player.getCurrentPosition(), now = System.currentTimeMillis();
                boolean want = player.getPlayWhenReady() && player.getPlaybackState() != Player.STATE_ENDED;
                if (!want || p != lastPos) { lastPos = p; stuckSince = now; }
                else if (now - stuckSince > (live ? 9000 : 12000)) { stuckSince = now; reconnect(); }
                if (!live && banner.getVisibility() == View.VISIBLE) updateBar();
            }
            ui.postDelayed(this, 1000);
        }
    };
    private final Runnable hide = () -> { if (player == null || player.getPlayWhenReady()) banner.setVisibility(View.GONE); };

    private float sp(float v) { return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics()); }
    private int dp(float v) { return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        long start = 0;
        try {
            JSONObject d = new JSONObject(PENDING != null ? PENDING : "{}");
            live = d.optBoolean("live");
            index = d.optInt("index");
            start = d.optLong("start");
            JSONArray l = d.optJSONArray("list");
            for (int i = 0; l != null && i < l.length(); i++) {
                JSONObject o = l.getJSONObject(i);
                items.add(new String[]{o.optString("url"), o.optString("title"), o.optString("sub"), o.optBoolean("so") ? "1" : ""});
            }
        } catch (Exception e) { }
        if (items.isEmpty()) { finish(); return; }
        index = Math.max(0, Math.min(index, items.size() - 1));

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        PlayerView view = new PlayerView(this);
        view.setUseController(false);
        view.setKeepContentOnPlayerReset(true);
        view.setShutterBackgroundColor(Color.BLACK);
        root.addView(view, new FrameLayout.LayoutParams(-1, -1));

        spin = new ProgressBar(this);
        FrameLayout.LayoutParams sl = new FrameLayout.LayoutParams(dp(70), dp(70), Gravity.CENTER);
        root.addView(spin, sl);

        // bandeau du bas : grand nom de la chaîne + programme (ou barre de progression pour une vidéo)
        banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.VERTICAL);
        banner.setPadding(dp(28), dp(18), dp(28), dp(20));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xE6000000); bg.setCornerRadius(dp(16));
        banner.setBackground(bg);
        title = new TextView(this); title.setTextColor(Color.WHITE); title.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(34)); title.setTypeface(Typeface.DEFAULT_BOLD); title.setSingleLine(true);
        sub = new TextView(this); sub.setTextColor(0xFFDDDDDD); sub.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(24)); sub.setSingleLine(true);
        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); bar.setMax(1000);
        hint = new TextView(this); hint.setTextColor(0xFFFFB547); hint.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(20)); hint.setText("◀  Revoir depuis le début"); hint.setTypeface(Typeface.DEFAULT_BOLD);
        banner.addView(title); banner.addView(sub); banner.addView(hint);
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-1, dp(10)); bl.topMargin = dp(12);
        banner.addView(bar, bl);
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        bp.setMargins(dp(40), 0, dp(40), dp(36));
        root.addView(banner, bp);

        pauseTxt = new TextView(this); pauseTxt.setText("❚❚  Pause"); pauseTxt.setTextColor(Color.WHITE); pauseTxt.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(44)); pauseTxt.setTypeface(Typeface.DEFAULT_BOLD);
        pauseTxt.setVisibility(View.GONE); pauseTxt.setShadowLayer(dp(8), 0, 0, Color.BLACK);
        root.addView(pauseTxt, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));

        err = new TextView(this); err.setTextColor(Color.WHITE); err.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(30)); err.setGravity(Gravity.CENTER);
        err.setBackgroundColor(0xCC000000); err.setPadding(dp(30), dp(30), dp(30), dp(30)); err.setVisibility(View.GONE);
        root.addView(err, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        setContentView(root);

        DefaultHttpDataSource.Factory http = new DefaultHttpDataSource.Factory()
                .setUserAgent("VLC/3.0.20 LibVLC/3.0.20").setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(15000).setReadTimeoutMs(20000);
        DefaultExtractorsFactory ex = new DefaultExtractorsFactory()
                .setTsExtractorFlags(DefaultTsPayloadReaderFactory.FLAG_ALLOW_NON_IDR_KEYFRAMES | DefaultTsPayloadReaderFactory.FLAG_DETECT_ACCESS_UNITS);
        DefaultRenderersFactory rf = new DefaultRenderersFactory(this).setEnableDecoderFallback(true)
                .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER);
        DefaultLoadControl lc = new DefaultLoadControl.Builder()
                .setBufferDurationsMs(live ? 15000 : 30000, live ? 45000 : 90000, 2000, 4000)
                .setBackBuffer(live ? 0 : 20000, true)
                .setPrioritizeTimeOverSizeThresholds(true).build();
        player = new ExoPlayer.Builder(this, rf).setLoadControl(lc)
                .setMediaSourceFactory(new DefaultMediaSourceFactory(new androidx.media3.datasource.DefaultDataSource.Factory(this, http), ex))
                .build();
        view.setPlayer(player);

        List<MediaItem> mi = new ArrayList<>();
        for (String[] it : items) {
            MediaItem.Builder mb = new MediaItem.Builder().setUri(Uri.parse(it[0]));
            String low = it[0].toLowerCase(); int q = low.indexOf('?'); if (q > 0) low = low.substring(0, q);
            if (low.endsWith(".m3u8")) mb.setMimeType(MimeTypes.APPLICATION_M3U8);
            if (live) mb.setLiveConfiguration(new MediaItem.LiveConfiguration.Builder().setTargetOffsetMs(8000).build());
            mi.add(mb.build());
        }
        player.setRepeatMode(live ? Player.REPEAT_MODE_ONE : Player.REPEAT_MODE_OFF);
        player.setMediaItems(mi, index, live ? C.TIME_UNSET : Math.max(0, start));
        player.addListener(new Player.Listener() {
            @Override public void onPlaybackStateChanged(int st) {
                spin.setVisibility(st == Player.STATE_BUFFERING ? View.VISIBLE : View.GONE);
                if (st == Player.STATE_READY) { retries = 0; err.setVisibility(View.GONE); }
                if (st == Player.STATE_ENDED && !live) finish();
            }
            @Override public void onMediaItemTransition(MediaItem m, int reason) { retries = 0; err.setVisibility(View.GONE); index = player.getCurrentMediaItemIndex(); showBanner(); }
            @Override public void onPlayWhenReadyChanged(boolean pwr, int reason) {
                if (live && !pwr && reason != Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST) ui.postDelayed(() -> { if (player != null) player.play(); }, 500);
            }
            @Override public void onPlayerError(PlaybackException e) {
                spin.setVisibility(View.GONE);
                if (e.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) { player.seekToDefaultPosition(); player.prepare(); player.play(); return; }
                if (retries < 6) { retries++; ui.postDelayed(() -> reconnect(), Math.min(1000L * retries, 4000L)); return; }
                err.setText(live ? "Cette chaîne ne passe pas pour le moment.\nChange de chaîne avec ▲ ▼" : "Cette vidéo ne se lance pas.\nAppuie sur Retour");
                err.setVisibility(View.VISIBLE);
            }
        });
        player.prepare();
        player.play();
        showBanner();
        ui.postDelayed(watch, 2000);
    }

    private void reconnect() {
        if (player == null) return;
        long pos = player.getCurrentPosition();
        if (live) player.seekToDefaultPosition(); else player.seekTo(pos);
        player.prepare(); player.play();
    }

    private static String t(long ms) { long s = Math.max(0, ms / 1000); long h = s / 3600, m = (s % 3600) / 60, x = s % 60;
        return (h > 0 ? h + ":" + (m < 10 ? "0" : "") : "") + m + ":" + (x < 10 ? "0" : "") + x; }

    private void updateBar() {
        long d = player.getDuration(), p = player.getCurrentPosition();
        if (d > 0 && d != C.TIME_UNSET) { bar.setProgress((int) (1000 * p / d)); sub.setText(t(p) + " / " + t(d)); }
    }

    private void showBanner() {
        String[] it = items.get(index);
        title.setText(it[1]);
        if (live) { sub.setText(it[2] == null || it[2].isEmpty() ? "En direct" : it[2]); sub.setVisibility(View.VISIBLE); bar.setVisibility(View.GONE); hint.setVisibility("1".equals(it[3]) ? View.VISIBLE : View.GONE); }
        else { bar.setVisibility(View.VISIBLE); sub.setText(""); hint.setVisibility(View.GONE); updateBar(); }
        banner.setVisibility(View.VISIBLE);
        ui.removeCallbacks(hide);
        ui.postDelayed(hide, 4500);
    }

    private void zap(int dir) {
        if (items.size() < 2) { showBanner(); return; }
        int n = (index + dir + items.size()) % items.size();
        index = n; retries = 0;
        player.seekToDefaultPosition(n); player.prepare(); player.play();
        showBanner();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getAction() != KeyEvent.ACTION_DOWN) return super.dispatchKeyEvent(e);
        int c = e.getKeyCode();
        if (c == KeyEvent.KEYCODE_BACK || c == KeyEvent.KEYCODE_ESCAPE) { finish(); return true; }
        if (player == null) return true;
        if (live) {
            if (c == KeyEvent.KEYCODE_DPAD_UP || c == KeyEvent.KEYCODE_CHANNEL_UP) { if (e.getRepeatCount() % 3 == 0) zap(-1); return true; }
            if (c == KeyEvent.KEYCODE_DPAD_DOWN || c == KeyEvent.KEYCODE_CHANNEL_DOWN) { if (e.getRepeatCount() % 3 == 0) zap(1); return true; }
            if ((c == KeyEvent.KEYCODE_DPAD_LEFT || c == KeyEvent.KEYCODE_MEDIA_REWIND) && "1".equals(items.get(index)[3])) { restartIdx = index; finish(); return true; }
            if (c == KeyEvent.KEYCODE_DPAD_CENTER || c == KeyEvent.KEYCODE_ENTER || c == KeyEvent.KEYCODE_DPAD_LEFT || c == KeyEvent.KEYCODE_DPAD_RIGHT
                    || c == KeyEvent.KEYCODE_MENU || c == KeyEvent.KEYCODE_INFO) { showBanner(); return true; }
            return true;
        }
        if (c == KeyEvent.KEYCODE_DPAD_CENTER || c == KeyEvent.KEYCODE_ENTER || c == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
                || c == KeyEvent.KEYCODE_MEDIA_PLAY || c == KeyEvent.KEYCODE_MEDIA_PAUSE) {
            if (e.getRepeatCount() > 0) return true;
            boolean pause = player.getPlayWhenReady();
            if (pause) player.pause(); else player.play();
            pauseTxt.setVisibility(pause ? View.VISIBLE : View.GONE);
            showBanner();
            if (pause) ui.removeCallbacks(hide);
            return true;
        }
        if (c == KeyEvent.KEYCODE_DPAD_LEFT || c == KeyEvent.KEYCODE_MEDIA_REWIND) { player.seekTo(Math.max(0, player.getCurrentPosition() - 10000)); showBanner(); return true; }
        if (c == KeyEvent.KEYCODE_DPAD_RIGHT || c == KeyEvent.KEYCODE_MEDIA_FAST_FORWARD) { player.seekTo(player.getCurrentPosition() + 30000); showBanner(); return true; }
        if (c == KeyEvent.KEYCODE_DPAD_UP || c == KeyEvent.KEYCODE_DPAD_DOWN) { showBanner(); return true; }
        return true;
    }

    @Override
    public void finish() {
        try { setResult(RESULT_OK, new Intent().putExtra("result", new JSONObject().put("i", index).put("restart", restartIdx).toString())); } catch (Exception e) { setResult(RESULT_OK); }
        super.finish();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (!isFinishing()) finish();
    }

    @Override
    protected void onDestroy() {
        ui.removeCallbacksAndMessages(null);
        if (player != null) { player.release(); player = null; }
        PENDING = null;
        super.onDestroy();
    }
}
