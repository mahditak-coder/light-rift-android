package com.lightrift.game.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.MotionEvent;
import android.view.View;

import com.lightrift.game.core.BeamTracer;
import com.lightrift.game.core.Direction;
import com.lightrift.game.core.Level;
import com.lightrift.game.core.Levels;
import com.lightrift.game.core.ProgressStore;
import com.lightrift.game.core.Session;
import com.lightrift.game.audio.SoundManager;

import java.util.ArrayList;
import java.util.List;

/** تمام صفحات بازی با یک رابط Canvas اختصاصی و راستچین. */
public final class GameView extends View {
    public static final int HOME = 0, MAP = 1, PLAY = 2, HELP = 3, SETTINGS = 4,
            PAUSE = 5, SUCCESS = 6, CONFIRM = 7, FINAL_BEAM = 8, WORLD = 9;

    private static final long BEAM_TRAVEL_MS = 820;   // مسیر نهایی: ۰٫۸۲ ثانیه
    private static final long BEAM_HOLD_MS = 180;    // مکث کوتاه روی کریستال روشن

    static final int BG_TOP = 0xFF070B1C, BG_BOT = 0xFF151038;
    static final int TEAL = 0xFF3AE0C4, AZURE = 0xFF56A9FF, VIOLET = 0xFFA478FF,
            GOLD = 0xFFFFD98A, TEXT = 0xFFF1F6FF, MUTED = 0xFF9CACC9;
    static final int PANEL = 0xF0172444, EDGE = 0x66A9D8FF;
    static final int STONE = 0xFF263A5D, STONE_HI = 0xFF3E5C90;
    static final int CRYSTAL_OFF = 0xFF54668F, CRYSTAL_ON = 0xFFFFE6A0;

    private static final class Region {
        final int id; final float x, y, w, h;
        Region(int id, float x, float y, float w, float h) {
            this.id = id; this.x = x; this.y = y; this.w = w; this.h = h;
        }
        boolean hit(float px, float py) { return px >= x && px <= x + w && py >= y && py <= y + h; }
    }
    private static final class Dot {
        float x, y, r, phase, speed;
        Dot(float x, float y, float r, float phase, float speed) {
            this.x = x; this.y = y; this.r = r; this.phase = phase; this.speed = speed;
        }
    }

    private final Context ctx;
    private final ProgressStore store;
    private final SoundManager sound;
    private final float d;
    private final List<Region> regions = new ArrayList<Region>();
    private final Dot[] dots = new Dot[64];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();

    private int state = HOME;
    private int selected = 1;
    private int chapter = 1;
    private Session session;
    private int pressed = -1;
    private int downMirror = -1, dragging = -1;
    private int dragFromC = -1, dragFromR = -1;
    private float downX, downY;
    private boolean touchMoved;
    private long now;
    private float successAnim;
    private long hintUntil;
    private int hintsLeft = 3;
    private String hintText = "";
    private boolean showResetConfirm;
    private boolean running = true;

    // انیمیشن لحظهٔ پیروزی
    private long finalStart;
    private long finalDuration = BEAM_TRAVEL_MS;
    private boolean finalDone;
    private boolean winRecorded;
    private final Runnable ticker = new Runnable() {
        public void run() {
            if (!running) return;
            now = System.currentTimeMillis();
            animate();
            invalidate();
            postDelayed(this, 16);
        }
    };

    private float bx, by, cs; // مختصات تخته و اندازهٔ سلول (dp)

    public GameView(Context ctx) {
        super(ctx);
        this.ctx = ctx;
        d = ctx.getResources().getDisplayMetrics().density;
        store = new ProgressStore(ctx);
        sound = new SoundManager(store);
        java.util.Random rnd = new java.util.Random(7341);
        for (int i = 0; i < dots.length; i++) {
            dots[i] = new Dot(rnd.nextFloat(), rnd.nextFloat(), 0.6f + rnd.nextFloat() * 1.7f,
                    rnd.nextFloat() * 6.28f, 0.06f + rnd.nextFloat() * 0.14f);
        }
        setKeepScreenOn(true);
        post(ticker);
    }

    private void animate() {
        if (session != null && state != FINAL_BEAM) {
            for (int i = 0; i < session.visualAngle.length; i++) {
                float target = session.slash[i] ? 0f : 1f;
                session.visualAngle[i] += (target - session.visualAngle[i]) * 0.19f;
                session.glow[i] += (crystalGlowTarget(i) - session.glow[i]) * 0.12f;
            }
        }
        if (state == FINAL_BEAM) {
            long elapsed = now - finalStart;
            if (!finalDone && elapsed >= finalDuration) {
                finalDone = true;
                for (int i = 0; i < session.glow.length; i++) {
                    if (crystalGlowTarget(i) > 0f) session.glow[i] = 0.65f;
                }
                sound.playCrystal(store);
                sound.vibrate(store, 35);
            }
            if (finalDone && elapsed >= finalDuration + BEAM_HOLD_MS) finishFinalBeam();
        }
        if (state == SUCCESS && successAnim < 1f) successAnim = Math.min(1f, successAnim + 0.025f);
    }

    private float crystalGlowTarget(int pieceId) {
        if (session == null) return 0f;
        for (int j = 0; j < session.level.crystals.size(); j++) {
            Level.Piece p = session.level.crystals.get(j);
            if (p.id == pieceId && session.trace.crystalActive[j]) return 1f;
        }
        return 0f;
    }

    /** Reduce Motion یا خاموش بودن انیمیشنها: مسیر نهایی بهصورت ثابت نمایش مییابد. */
    private boolean reducedMotion() {
        if (!store.animations) return true;
        try {
            return android.provider.Settings.Global.getFloat(
                    ctx.getContentResolver(), "animator_duration_scale", 1f) == 0f;
        } catch (Throwable t) {
            return false;
        }
    }

    // ---------- رسم ----------
    @Override protected void onDraw(Canvas c) {
        float vw = getWidth() / d, vh = getHeight() / d;
        regions.clear();
        background(c, vw, vh);
        switch (state) {
            case HOME: home(c, vw, vh); break;
            case WORLD: world(c, vw, vh); break;
            case MAP: map(c, vw, vh); break;
            case PLAY: puzzle(c, vw, vh); break;
            case FINAL_BEAM:
                puzzle(c, vw, vh);
                regions.clear();
                button(c, 126, S("رد کردن","Skip"), vw - 78, vh - 44, 118, 40, 1);
                break;
            case HELP: help(c, vw, vh); break;
            case SETTINGS: settings(c, vw, vh); break;
            case SUCCESS: puzzle(c, vw, vh); regions.clear(); success(c, vw, vh); break;
            case PAUSE: puzzle(c, vw, vh); regions.clear(); pausePanel(c, vw, vh); break;
            case CONFIRM:
                if (showResetConfirm) map(c, vw, vh); else home(c, vw, vh);
                regions.clear(); confirm(c, vw, vh);
                break;
        }
    }

    private void background(Canvas c, float vw, float vh) {
        c.drawColor(BG_TOP);
        fill.setShader(new LinearGradient(0, 0, 0, vh * d, BG_TOP, BG_BOT, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, vw * d, vh * d, fill);
        fill.setShader(null);
        float cx = vw * 0.5f * d, cy = vh * 0.36f * d;
        for (int i = 5; i >= 1; i--) {
            fill.setColor(alpha(VIOLET, 8 + i * 2));
            c.drawCircle(cx, cy, (60 + i * 58) * d, fill);
        }
        for (Dot dot : dots) {
            float y = ((dot.y + (float) (now * 0.000001) * dot.speed) % 1f) * vh;
            float a = 50 + 90 * (0.5f + 0.5f * (float) Math.sin(now * 0.001 + dot.phase));
            fill.setColor(alpha(0xFFDFF3FF, (int) a));
            c.drawCircle((dot.x * vw) * d, y * d, dot.r * d, fill);
        }
    }

    private void home(Canvas c, float vw, float vh) {
        float mid = vw / 2;
        float logoY = vh * 0.29f;
        // هاله و شکاف نور
        fill.setShader(new RadialGradient(mid * d, logoY * d, 92 * d,
                alpha(TEAL, 95), alpha(TEAL, 0), Shader.TileMode.CLAMP));
        c.drawCircle(mid * d, logoY * d, 92 * d, fill);
        fill.setShader(null);
        paint.setColor(alpha(GOLD, 210));
        paint.setStrokeWidth(3.2f * d);
        paint.setShadowLayer(18 * d, 0, 0, alpha(GOLD, 170));
        path.reset();
        path.moveTo((mid - 30) * d, (logoY + 40) * d);
        path.quadTo((mid - 52) * d, logoY * d, (mid - 4) * d, (logoY - 44) * d);
        c.drawPath(path, paint);
        path.reset();
        path.moveTo((mid + 30) * d, (logoY + 40) * d);
        path.quadTo((mid + 52) * d, logoY * d, (mid + 4) * d, (logoY - 44) * d);
        c.drawPath(path, paint);
        paint.setShadowLayer(0, 0, 0, 0);
        crystal(c, mid, logoY, 16, 1f, GOLD);

        rtl(c, "شکاف نور", mid, logoY + 52, vw - 40, 38, TEXT, true);
        rtl(c, "پرتو را هدایت کن، کریستالها را بیدار کن", mid, logoY + 100, vw - 60, 13, MUTED, false);

        float top = logoY + 150;
        button(c, 100, store.unlocked > 1 ? S("ادامه بازی","Continue") : S("آغاز بازی","Start"), mid, top, vw - 76, 52, 0);
        button(c, 101, S("نقشهٔ مراحل","World Map"), mid, top + 66, vw - 76, 50, 1);
        button(c, 102, S("راهنما","Help"), mid - 80, top + 128, (vw - 88) / 2, 46, 1);
        button(c, 103, S("تنظیمات","Settings"), mid + 80, top + 128, (vw - 88) / 2, 46, 1);
        rtl(c, "ستارهها: " + fa(store.totalStars()) + " از " + fa(Levels.count() * 3),
                mid, vh - 52, vw - 40, 12, alpha(GOLD, 220), false);
        smallLink(c, 104, S("بازنشانی پیشرفت","Reset progress"), mid, vh - 26);
    }

    private static final String[] CHAPTER_NAMES = {
            "بیداری نور", "هزارتوی آینهها", "راز رنگها", "قلب تپنده", "شکاف نهایی"
    };

    private void world(Canvas c, float vw, float vh) {
        header(c, S("جهان شکاف نور","World of Light Rift"), vw);
        float top = 78, bottom = vh - 72;
        float areaH = bottom - top;
        float cellH = areaH / 5;
        for (int i = 0; i < 5; i++) {
            int ch = i + 1;
            float cy = top + (i + 0.5f) * cellH;
            float w = vw - 40;
            float h = cellH - 10;
            boolean open = store.chapterUnlocked(ch);
            rect.set(20 * d, (cy - h / 2) * d, (20 + w) * d, (cy + h / 2) * d);
            regions.add(new Region(400 + i, 20, cy - h / 2, w, h));
            paint.setColor(alpha(open ? PANEL : 0xFF1B2540, pressed == 400 + i ? 250 : 225));
            c.drawRoundRect(rect, 14 * d, 14 * d, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(alpha(ch == chapter && open ? GOLD : EDGE, ch == chapter && open ? 230 : 90));
            paint.setStrokeWidth((ch == chapter ? 2.5f : 1.2f) * d);
            c.drawRoundRect(rect, 14 * d, 14 * d, paint);
            paint.setStyle(Paint.Style.FILL);
            rtl(c, CHAPTER_NAMES[i], vw / 2 - 40, cy - h / 2 + 8, w - 100, 14,
                    open ? TEXT : MUTED, true);
            String status = open ? "مرحلهٔ " + fa(store.chapterCompleted(ch)) + " از ۲۰   ·   "
                    + fa(store.chapterStars(ch)) + " ستاره" : "قفلشده";
            rtl(c, status, vw / 2 - 40, cy + h / 2 - 22, w - 100, 10, open ? TEAL : MUTED, false);
            if (!open) star(c, vw - 48, cy, 8, alpha(0xFFFFFFFF, 50));
        }
        button(c, 110, S("بازگشت","Back"), vw / 2, vh - 28, 140, 38, 1);
    }

    private void map(Canvas c, float vw, float vh) {
        header(c, S("فصل ","Chapter ") + fa(chapter) + " — " + CHAPTER_NAMES[chapter - 1], vw);
        int count = 20;
        int base = (chapter - 1) * 20;
        float top = 78, bottom = vh - 74;
        float areaH = bottom - top;
        boolean grid = true;
        int cols = grid ? 4 : 1;
        int rows = grid ? (count + cols - 1) / cols : count;
        float cellW = grid ? (vw - 20) / cols : vw;
        float cellH = areaH / rows;
        float rad = grid ? Math.min(Math.min(cellW * 0.30f, cellH * 0.30f), 25f)
                : Math.min(34, vw * 0.085f);

        float[] px = new float[count], py = new float[count];
        for (int i = 0; i < count; i++) {
            if (grid) {
                int row = i / cols;
                int col = i % cols;
                if (row % 2 == 1) col = cols - 1 - col;
                px[i] = 10 + (col + 0.5f) * cellW;
                py[i] = top + (row + 0.5f) * cellH;
            } else {
                px[i] = vw / 2 + (i % 2 == 0 ? -1 : 1) * vw * 0.19f;
                py[i] = top + (i + 0.5f) * areaH / count;
            }
        }
        path.reset();
        for (int i = 0; i < count; i++) {
            if (i == 0) path.moveTo(px[i] * d, py[i] * d);
            else path.lineTo(px[i] * d, py[i] * d);
        }
        paint.setColor(alpha(TEAL, 70));
        paint.setStrokeWidth(2 * d);
        c.drawPath(path, paint);

        for (int i = 0; i < count; i++) {
            int n = base + i + 1;
            Level lv = Levels.get(n - 1);
            float x = px[i], y = py[i];
            boolean open = n <= store.unlocked;
            boolean current = n == store.unlocked;
            regions.add(new Region(200 + (n - 1), x - rad, y - rad * 1.15f, rad * 2, rad * 2.3f));
            boolean press = pressed == 200 + (n - 1);
            fill.setShader(new RadialGradient(x * d, y * d, rad * d * 1.2f,
                    alpha(open ? TEAL : STONE, open ? 120 : 60), alpha(TEAL, 0), Shader.TileMode.CLAMP));
            c.drawCircle(x * d, y * d, rad * d * 1.2f, fill);
            fill.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(open ? alpha(TEAL, 220) : alpha(0xFF344765, 220));
            c.drawCircle(x * d, y * d, rad * d, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(current ? alpha(GOLD, 245) : (open ? alpha(GOLD, 200) : alpha(0xFF5A6C8E, 150)));
            paint.setStrokeWidth(current ? 3.2f * d : 2f * d);
            c.drawCircle(x * d, y * d, rad * d, paint);
            paint.setStyle(Paint.Style.FILL);
            rtl(c, open ? fa(n) : "قفل", x, y - rad * 0.45f, rad * 2,
                    grid ? rad * 0.95f : 22, open ? BG_TOP : MUTED, true);
            int st = store.stars(n);
            float sr = grid ? 3.2f : 5.5f, gap = grid ? 8f : 16f;
            for (int s = 0; s < 3; s++) {
                star(c, x - gap + s * gap, y + rad * 0.52f, sr,
                        s < st ? GOLD : alpha(0xFFFFFFFF, 40));
            }
            if (!grid || lv.title.length() <= 12) {
                rtl(c, lv.title, x, y + rad * 0.8f, cellW * 0.94f,
                        grid ? 8.5f : 11.5f, open ? TEXT : MUTED, false);
            }
        }
        button(c, 110, S("بازگشت","Back"), vw / 2, vh - 30, 150, 40, 1);
    }

    private void puzzle(Canvas c, float vw, float vh) {
        if (session == null) { state = MAP; return; }
        Level lv = session.level;
        header(c, "مرحلهٔ " + fa(lv.number) + " - " + lv.title, vw);

        float top = 88, bottomH = 104;
        float areaX = 14, areaW = vw - 28, areaH = vh - top - bottomH;
        cs = Math.min(areaW / lv.cols, areaH / lv.rows);
        bx = (vw - cs * lv.cols) / 2;
        by = top + (areaH - cs * lv.rows) / 2;

        rect.set(bx * d, by * d, (bx + cs * lv.cols) * d, (by + cs * lv.rows) * d);
        paint.setColor(alpha(0xFF0D1832, 200));
        paint.setShadowLayer(24 * d, 0, 6 * d, alpha(TEAL, 60));
        c.drawRoundRect(rect, 16 * d, 16 * d, paint);
        paint.setShadowLayer(0, 0, 0, 0);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(alpha(EDGE, 140));
        paint.setStrokeWidth(1.5f * d);
        c.drawRoundRect(rect, 16 * d, 16 * d, paint);
        paint.setStyle(Paint.Style.FILL);

        // شبکهٔ ظریف
        paint.setColor(alpha(0xFFFFFFFF, 12));
        for (int x = 1; x < lv.cols; x++) {
            float px = (bx + x * cs) * d;
            c.drawLine(px, (by + 8) * d, px, (by + cs * lv.rows - 8) * d, paint);
        }
        for (int y = 1; y < lv.rows; y++) {
            float py = (by + y * cs) * d;
            c.drawLine((bx + 8) * d, py, (bx + cs * lv.cols - 8) * d, py, paint);
        }

        for (int x = 0; x < lv.cols; x++) for (int y = 0; y < lv.rows; y++) {
            if (lv.walls[x][y]) wall(c, bx + (x + 0.5f) * cs, by + (y + 0.5f) * cs, cs * 0.86f);
        }
        for (Level.Source src : lv.sources) source(c, src.c, src.r, src.dir);
        for (Level.Piece p : lv.pieces) {
            if (p.kind == Level.KIND_CRYSTAL) {
                int ci = lv.crystals.indexOf(p);
                float g = session.glow[p.id];
                int tint = pieceColor(p.color);
                crystal(c, bx + (p.homeC + 0.5f) * cs, by + (p.homeR + 0.5f) * cs,
                        cs * 0.30f, g, g > 0.4f ? tint : alpha(tint, 130));
                if (session.trace.crystalActive[ci] && (state != FINAL_BEAM || finalDone))
                    sparkles(c, p.homeC, p.homeR);
            } else if (p.kind == Level.KIND_SPLITTER) {
                optic(c, p.homeC, p.homeR, session.visualAngle[p.id], true);
            } else if (p.kind == Level.KIND_GATE) {
                gate(c, p.homeC, p.homeR, session.slash[p.id]);
            } else if (p.kind == Level.KIND_FILTER) {
                filter(c, p.homeC, p.homeR, p.color);
            } else {
                int mi = lv.mirrorIndex(p);
                optic(c, session.mirrorC[mi], session.mirrorR[mi], session.visualAngle[p.id], false);
            }
        }
        beams(c);

        // نوار بالا
        rtl(c, "حرکتها: " + fa(session.moves), vw * 0.28f, 62, vw * 0.40f, 11.5f, TEAL, true);
        rtl(c, "هدف: " + fa(lv.crystals.size()) + " کریستال، " + fa(session.trace.activeCount) + " فعال",
                vw * 0.72f, 62, vw * 0.46f, 11.5f, alpha(GOLD, 230), false);

        // نوار پایین
        float by2 = vh - 44;
        if (state != FINAL_BEAM) {
            button(c, 111, S("راهنما","Hint") + " " + fa(hintsLeft), vw * 0.17f, by2, vw * 0.28f, 40, 1);
            button(c, 112, S("شروع مجدد","Restart"), vw * 0.5f, by2, vw * 0.28f, 40, 1);
            button(c, 113, S("توقف","Pause"), vw * 0.83f, by2, vw * 0.28f, 40, 1);
        }
        if (now < hintUntil) {
            rect.set(12 * d, (vh - 104) * d, (vw - 12) * d, (vh - 70) * d);
            paint.setColor(alpha(PANEL, 230));
            c.drawRoundRect(rect, 10 * d, 10 * d, paint);
            rtl(c, hintText.isEmpty() ? lv.hint : hintText, vw / 2, vh - 99, vw - 36, 11.5f, TEXT, false);
        }
    }

    private void beams(Canvas c) {
        if (state == FINAL_BEAM) { finalBeams(c); return; }
        List<BeamTracer.Segment> segs = session.trace.segments;
        for (int i = 0; i < segs.size(); i++) {
            BeamTracer.Segment s = segs.get(i);
            float x1 = (bx + (s.x1 + 0.5f) * cs) * d, y1 = (by + (s.y1 + 0.5f) * cs) * d;
            float x2 = (bx + (s.x2 + 0.5f) * cs) * d, y2 = (by + (s.y2 + 0.5f) * cs) * d;
            int col = pieceColor(s.color);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(alpha(col, 34)); paint.setStrokeWidth(cs * 0.30f * d);
            c.drawLine(x1, y1, x2, y2, paint);
            paint.setColor(alpha(col, 95)); paint.setStrokeWidth(cs * 0.12f * d);
            c.drawLine(x1, y1, x2, y2, paint);
            paint.setColor(alpha(0xFFFFFFFF, 235)); paint.setStrokeWidth(Math.max(1.4f, cs * 0.035f) * d);
            c.drawLine(x1, y1, x2, y2, paint);
            for (int k = 0; k < 2; k++) {
                float t = ((now * 0.00028f + i * 0.13f + k * 0.5f) % 1f);
                float px = x1 + (x2 - x1) * t, py = y1 + (y2 - y1) * t;
                fill.setShader(new RadialGradient(px, py, cs * 0.20f * d,
                        alpha(0xFFFFFFFF, 210), alpha(col, 0), Shader.TileMode.CLAMP));
                c.drawCircle(px, py, cs * 0.20f * d, fill);
                fill.setShader(null);
                fill.setColor(alpha(0xFFFFFFFF, 230));
                c.drawCircle(px, py, cs * 0.045f * d, fill);
            }
        }
    }

    /**
     * انیمیشن نهایی: پرتو دقیقاً از روی پارهخطهای محاسبهشدهٔ BeamTracer حرکت میکند.
     * فاصلهٔ هر پارهخط از منبع با Dijkstra روی گراف پارهخطها بهدست میآید تا
     * تقسیم پرتو و شاخهها همزمان و هماهور پیش بروند.
     */
    private void finalBeams(Canvas c) {
        List<BeamTracer.Segment> segs = session.trace.segments;
        if (segs.isEmpty()) return;
        java.util.HashMap<String, Integer> index = new java.util.HashMap<String, Integer>();
        java.util.ArrayList<float[]> nodes = new java.util.ArrayList<float[]>();
        java.util.ArrayList<int[]> edges = new java.util.ArrayList<int[]>();
        java.util.ArrayList<Float> lengths = new java.util.ArrayList<Float>();
        for (BeamTracer.Segment s : segs) {
            int a = nodeIndex(index, nodes, s.x1, s.y1);
            int b = nodeIndex(index, nodes, s.x2, s.y2);
            edges.add(new int[] { a, b });
            lengths.add(s.length());
        }
        int n = nodes.size();
        float[] dist = new float[n];
        java.util.Arrays.fill(dist, Float.MAX_VALUE);
        int src = nodeIndex(index, nodes, (float) session.level.sourceC, (float) session.level.sourceR);
        dist[src] = 0f;
        boolean[] used = new boolean[n];
        for (int k = 0; k < n; k++) {
            int u = -1;
            for (int i = 0; i < n; i++) if (!used[i] && (u < 0 || dist[i] < dist[u])) u = i;
            if (u < 0 || dist[u] == Float.MAX_VALUE) break;
            used[u] = true;
            for (int e = 0; e < edges.size(); e++) {
                int[] edge = edges.get(e);
                int v = edge[0] == u ? edge[1] : (edge[1] == u ? edge[0] : -1);
                if (v < 0) continue;
                float d = dist[u] + lengths.get(e);
                if (d < dist[v]) dist[v] = d;
            }
        }
        float total = 0f;
        for (float d : dist) if (d != Float.MAX_VALUE && d > total) total = d;
        if (total <= 0f) total = 1f;

        long elapsed = now - finalStart;
        float front = reducedMotion() || finalDuration <= 0
                ? total
                : Math.min(1f, Math.max(0f, (float) elapsed / (float) finalDuration)) * total;

        for (int i = 0; i < segs.size(); i++) {
            int[] edge = edges.get(i);
            float lo = Math.min(dist[edge[0]], dist[edge[1]]);
            float hi = Math.max(dist[edge[0]], dist[edge[1]]);
            if (lo == Float.MAX_VALUE || front <= lo) continue;
            float t = Math.min(1f, (front - lo) / Math.max(0.0001f, hi - lo));
            float[] from = dist[edge[0]] <= dist[edge[1]] ? nodes.get(edge[0]) : nodes.get(edge[1]);
            float[] to = dist[edge[0]] <= dist[edge[1]] ? nodes.get(edge[1]) : nodes.get(edge[0]);
            float x1 = (bx + (from[0] + 0.5f) * cs) * d, y1 = (by + (from[1] + 0.5f) * cs) * d;
            float x2 = (bx + (from[0] + (to[0] - from[0]) * t + 0.5f) * cs) * d;
            float y2 = (by + (from[1] + (to[1] - from[1]) * t + 0.5f) * cs) * d;
            drawBeamSegment(c, x1, y1, x2, y2, segs.get(i).color, t < 0.999f);
        }
    }

    private static int nodeIndex(java.util.HashMap<String, Integer> index,
                                 java.util.ArrayList<float[]> nodes, float x, float y) {
        String key = (Math.round(x * 1000f) / 1000f) + "," + (Math.round(y * 1000f) / 1000f);
        Integer got = index.get(key);
        if (got != null) return got.intValue();
        int id = nodes.size();
        index.put(key, Integer.valueOf(id));
        nodes.add(new float[] { x, y });
        return id;
    }

    private void drawBeamSegment(Canvas c, float x1, float y1, float x2, float y2, int colorId, boolean head) {
        int col = pieceColor(colorId);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(alpha(col, 40)); paint.setStrokeWidth(cs * 0.32f * d);
        c.drawLine(x1, y1, x2, y2, paint);
        paint.setColor(alpha(col, 115)); paint.setStrokeWidth(cs * 0.13f * d);
        c.drawLine(x1, y1, x2, y2, paint);
        paint.setColor(alpha(0xFFFFFFFF, 245)); paint.setStrokeWidth(Math.max(1.5f, cs * 0.04f) * d);
        c.drawLine(x1, y1, x2, y2, paint);
        if (head) {
            fill.setShader(new RadialGradient(x2, y2, cs * 0.26f * d,
                    alpha(0xFFFFFFFF, 240), alpha(col, 0), Shader.TileMode.CLAMP));
            c.drawCircle(x2, y2, cs * 0.26f * d, fill);
            fill.setShader(null);
        }
    }

    private static int pieceColor(int c) {
        if (c == 1) return GOLD;
        if (c == 2) return VIOLET;
        if (c == 3) return AZURE;
        return TEAL;
    }

    private void filter(Canvas c, int cg, int rg, int colorId) {
        float x = (bx + (cg + 0.5f) * cs) * d, y = (by + (rg + 0.5f) * cs) * d;
        float rad = cs * 0.32f * d;
        int col = pieceColor(colorId);
        fill.setShader(new RadialGradient(x, y, rad * 1.5f, alpha(col, 120), alpha(col, 0), Shader.TileMode.CLAMP));
        c.drawCircle(x, y, rad * 1.5f, fill);
        fill.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(alpha(col, 235));
        paint.setStrokeWidth(3f * d);
        paint.setShadowLayer(12 * d, 0, 0, alpha(col, 170));
        c.drawCircle(x, y, rad, paint);
        paint.setShadowLayer(0, 0, 0, 0);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(alpha(col, 90));
        c.drawCircle(x, y, rad * 0.62f, paint);
    }

    private void gate(Canvas c, int cg, int rg, boolean open) {
        float x = (bx + (cg + 0.5f) * cs) * d, y = (by + (rg + 0.5f) * cs) * d;
        float w = cs * 0.72f * d, h = cs * 0.86f * d;
        rect.set(x - w / 2, y - h / 2, x + w / 2, y + h / 2);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(alpha(open ? TEAL : VIOLET, open ? 150 : 235));
        paint.setStrokeWidth(2.4f * d);
        paint.setShadowLayer(open ? 8 * d : 14 * d, 0, 0, alpha(open ? TEAL : VIOLET, open ? 90 : 170));
        c.drawRoundRect(rect, w * 0.28f, w * 0.28f, paint);
        paint.setShadowLayer(0, 0, 0, 0);
        if (!open) {
            paint.setColor(alpha(VIOLET, 115));
            paint.setStrokeWidth(cs * 0.09f * d);
            for (int i = -1; i <= 1; i++) {
                float bx1 = x + i * w * 0.22f;
                c.drawLine(bx1, y - h * 0.36f, bx1, y + h * 0.36f, paint);
            }
        } else {
            paint.setColor(alpha(TEAL, 150));
            paint.setStrokeWidth(1.4f * d);
            c.drawLine(x - w * 0.24f, y, x + w * 0.24f, y, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void wall(Canvas c, float gx, float gy, float size) {
        float x = gx * d, y = gy * d, s = size * d;
        rect.set(x - s / 2, y - s / 2, x + s / 2, y + s / 2);
        paint.setColor(STONE);
        c.drawRoundRect(rect, s * 0.18f, s * 0.18f, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(alpha(STONE_HI, 200));
        paint.setStrokeWidth(1.6f * d);
        c.drawRoundRect(rect, s * 0.18f, s * 0.18f, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(alpha(0xFFFFFFFF, 22));
        c.drawLine(x - s * 0.28f, y - s * 0.22f, x + s * 0.28f, y - s * 0.22f, paint);
    }

    private void source(Canvas c, int cg, int rg, int dir) {
        float x = (bx + (cg + 0.5f) * cs) * d, y = (by + (rg + 0.5f) * cs) * d;
        float rad = cs * 0.30f * d;
        fill.setShader(new RadialGradient(x, y, rad * 1.9f, alpha(GOLD, 170), alpha(GOLD, 0), Shader.TileMode.CLAMP));
        c.drawCircle(x, y, rad * 1.9f, fill);
        fill.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(alpha(GOLD, 220));
        paint.setStrokeWidth(2f * d);
        c.drawCircle(x, y, rad, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(alpha(0xFFFFFFFF, 230));
        c.drawCircle(x, y, rad * 0.36f, paint);
        paint.setColor(alpha(GOLD, 190));
        float a = (float) (now * 0.0006);
        for (int i = 0; i < 8; i++) {
            float ang = a + i * (float) Math.PI / 4;
            c.drawLine(x + (float) Math.cos(ang) * rad * 1.15f, y + (float) Math.sin(ang) * rad * 1.15f,
                    x + (float) Math.cos(ang) * rad * 1.42f, y + (float) Math.sin(ang) * rad * 1.42f, paint);
        }
    }

    private void optic(Canvas c, int cg, int rg, float angle, boolean splitter) {
        float x = (bx + (cg + 0.5f) * cs) * d, y = (by + (rg + 0.5f) * cs) * d;
        float len = cs * 0.62f * d, thick = cs * 0.13f * d;
        c.save();
        c.translate(x, y);
        c.rotate(-45f + 90f * angle);
        paint.setShadowLayer(10 * d, 0, 0, alpha(splitter ? VIOLET : AZURE, 180));
        rect.set(-len / 2, -thick / 2, len / 2, thick / 2);
        paint.setColor(splitter ? alpha(VIOLET, 170) : alpha(0xFFCDEBFF, 245));
        c.drawRoundRect(rect, thick / 2, thick / 2, paint);
        paint.setShadowLayer(0, 0, 0, 0);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(alpha(0xFFFFFFFF, 200));
        paint.setStrokeWidth(1.3f * d);
        c.drawRoundRect(rect, thick / 2, thick / 2, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(alpha(0xFFFFFFFF, splitter ? 120 : 220));
        c.drawLine(-len * 0.34f, -thick * 0.22f, len * 0.34f, -thick * 0.22f, paint);
        if (splitter) {
            paint.setColor(alpha(VIOLET, 230));
            c.drawCircle(0, 0, thick * 0.5f, paint);
        }
        c.restore();
    }

    private void crystal(Canvas c, float gx, float gy, float size, float glow, int color) {
        float x = gx * d, y = gy * d, s = size * d;
        if (glow > 0.02f) {
            fill.setShader(new RadialGradient(x, y, s * (1.8f + glow),
                    alpha(color, (int) (150 * glow)), alpha(color, 0), Shader.TileMode.CLAMP));
            c.drawCircle(x, y, s * (1.8f + glow), fill);
            fill.setShader(null);
        }
        path.reset();
        path.moveTo(x, y - s * 1.2f);
        path.lineTo(x + s * 0.85f, y);
        path.lineTo(x, y + s * 1.2f);
        path.lineTo(x - s * 0.85f, y);
        path.close();
        paint.setColor(glow > 0.4f ? color : alpha(color, 210));
        if (glow > 0.4f) paint.setShadowLayer(16 * d, 0, 0, alpha(color, 200));
        c.drawPath(path, paint);
        paint.setShadowLayer(0, 0, 0, 0);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(alpha(0xFFFFFFFF, 190));
        paint.setStrokeWidth(1.4f * d);
        c.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(alpha(0xFFFFFFFF, 150 + (int) (90 * glow)));
        c.drawLine(x, y - s * 1.2f, x, y + s * 1.2f, paint);
    }

    private void sparkles(Canvas c, int cg, int rg) {
        float x = (bx + (cg + 0.5f) * cs) * d, y = (by + (rg + 0.5f) * cs) * d;
        for (int i = 0; i < 4; i++) {
            float a = (float) (now * 0.0022 + i * 1.57);
            float rr = cs * (0.34f + 0.06f * (float) Math.sin(a * 2));
            fill.setColor(alpha(GOLD, 140 + (int) (70 * Math.sin(a))));
            c.drawCircle(x + (float) Math.cos(a) * rr * d, y + (float) Math.sin(a) * rr * d,
                    1.7f * d, fill);
        }
    }

    private void header(Canvas c, String title, float vw) {
        backButton(c, 34, 32);
        rtl(c, title, vw / 2, 18, vw - 100, 17, TEXT, true);
        paint.setColor(alpha(EDGE, 90));
        paint.setStrokeWidth(1f * d);
        c.drawLine(60 * d, 58 * d, (vw - 60) * d, 58 * d, paint);
    }

    private void backButton(Canvas c, float cx, float cy) {
        regions.add(new Region(110, cx - 23, cy - 21, 46, 42));
        rect.set((cx - 23) * d, (cy - 21) * d, (cx + 23) * d, (cy + 21) * d);
        paint.setColor(alpha(PANEL, pressed == 110 ? 250 : 220));
        c.drawRoundRect(rect, 11 * d, 11 * d, paint);
        paint.setColor(alpha(EDGE, 120));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.2f * d);
        c.drawRoundRect(rect, 11 * d, 11 * d, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(TEXT);
        paint.setStrokeWidth(2.2f * d);
        c.drawLine((cx - 9) * d, cy * d, (cx + 10) * d, cy * d, paint);
        c.drawLine((cx + 3) * d, (cy - 7) * d, (cx + 10) * d, cy * d, paint);
        c.drawLine((cx + 3) * d, (cy + 7) * d, (cx + 10) * d, cy * d, paint);
    }

    private void help(Canvas c, float vw, float vh) {
        header(c, S("راهنما","Help"), vw);
        float w = vw - 48;
        card(c, vw / 2, 108, w, 74, "۱  لمس آینه",
                "آینهها را لمس کن تا بچرخند و مسیر نور عوض شود.");
        card(c, vw / 2, 194, w, 74, "۲  هدایت پرتو",
                "نور از آینه بازتاب مییابد و کریستالها را بیدار میکند.");
        card(c, vw / 2, 280, w, 74, "۳  آینهٔ متحرک",
                "آینهٔ متحرک را با انگشت بکش و در جای درست بگذار.");
        card(c, vw / 2, 366, w, 74, "۴  شکافندهٔ نور",
                "شکافنده پرتو را تقسیم میکند تا چند هدف همزمان روشن شوند.");
        card(c, vw / 2, 452, w, 74, "۵  دروازهٔ نور",
                "دروازهٔ بسته مانع نور است؛ آن را لمس کن تا باز شود.");
        rtl(c, "هر مرحله را با کمترین حرکت حل کن تا سه ستاره بگیری.",
                vw / 2, vh - 110, w, 12, MUTED, false);
        button(c, 110, S("بازگشت","Back"), vw / 2, vh - 48, 160, 44, 1);
    }

    private void settings(Canvas c, float vw, float vh) {
        header(c, S("تنظیمات","Settings"), vw);
        float w = vw - 48;
        toggle(c, S("صدا و بازخورد","Sound"), 130, w, store.sound, 130);
        toggle(c, S("موسیقی آرامشبخش","Music"), 210, w, store.music, 131);
        toggle(c, S("لرزش دستگاه","Vibration"), 290, w, store.vibrate, 132);
        toggle(c, S("انیمیشن نور","Beam animation"), 370, w, store.animations, 133);
        toggle(c, S("زبان: فارسی / English","Language: FA / EN"), 450, w, store.language == 1, 134);
        rtl(c, "تکمیلشده: " + fa(store.completedCount()) + " / " + fa(Levels.count())
                        + "       ستارهها: " + fa(store.totalStars()),
                vw / 2, 510, w, 11f, TEXT, false);
        rtl(c, "حرکتها: " + fa(store.totalMoves) + "       راهنماها: " + fa(store.totalHints),
                vw / 2, 530, w, 11f, TEXT, false);
        rtl(c, "دستاوردها: " + fa(countAchievements()) + "       صداها محلی و آفلایناند.",
                vw / 2, 550, w, 11f, MUTED, false);
        button(c, 110, S("بازگشت","Back"), vw / 2, vh - 48, 160, 44, 1);
    }

    private void card(Canvas c, float cx, float cy, float w, float h, String title, String body) {
        rect.set((cx - w / 2) * d, (cy - h / 2) * d, (cx + w / 2) * d, (cy + h / 2) * d);
        paint.setColor(alpha(PANEL, 220));
        c.drawRoundRect(rect, 12 * d, 12 * d, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(alpha(EDGE, 90));
        paint.setStrokeWidth(1f * d);
        c.drawRoundRect(rect, 12 * d, 12 * d, paint);
        paint.setStyle(Paint.Style.FILL);
        rtl(c, title, cx, cy - h / 2 + 9, w - 30, 14, GOLD, true);
        rtl(c, body, cx, cy - h / 2 + 32, w - 30, 11.5f, TEXT, false);
    }

    private void toggle(Canvas c, String label, float cy, float w, boolean on, int id) {
        rect.set((getWidth() / d - w) / 2 * d, (cy - 27) * d,
                (getWidth() / d + w) / 2 * d, (cy + 27) * d);
        paint.setColor(alpha(PANEL, 220));
        c.drawRoundRect(rect, 12 * d, 12 * d, paint);
        rtl(c, label, getWidth() / d / 2 - 44, cy - 8, w - 110, 14, TEXT, false);
        float sw = 52, sh = 28, sx = getWidth() / d / 2 + w / 2 - 66;
        regions.add(new Region(id, sx, cy - sh / 2, sw, sh));
        rect.set(sx * d, (cy - sh / 2) * d, (sx + sw) * d, (cy + sh / 2) * d);
        paint.setColor(on ? alpha(TEAL, 210) : alpha(0xFF405068, 200));
        c.drawRoundRect(rect, sh / 2 * d, sh / 2 * d, paint);
        fill.setColor(alpha(0xFFFFFFFF, on ? 240 : 150));
        c.drawCircle((on ? sx + sw - sh / 2 : sx + sh / 2) * d, cy * d, sh * 0.38f * d, fill);
    }

    private void pausePanel(Canvas c, float vw, float vh) {
        dim(c, vw, vh);
        panel(c, vw / 2, vh / 2, vw - 72, 270);
        rtl(c, "بازی متوقف شد", vw / 2, vh / 2 - 100, vw - 100, 21, GOLD, true);
        button(c, 120, "ادامهٔ بازی", vw / 2, vh / 2 - 34, vw - 130, 48, 0);
        button(c, 121, "شروع مجدد", vw / 2, vh / 2 + 28, vw - 130, 46, 1);
        button(c, 122, "نقشهٔ مراحل", vw / 2, vh / 2 + 86, vw - 130, 46, 1);
    }

    private void success(Canvas c, float vw, float vh) {
        float a = Math.min(1f, successAnim);
        paint.setColor(alpha(0xFF040814, (int) (200 * a)));
        c.drawRect(0, 0, vw * d, vh * d, paint);
        float cy = vh / 2;
        panel(c, vw / 2, cy, vw - 56, 360);
        int num = session.level.number;
        boolean finale = num == 20 || num == 40 || num == 60 || num == 80 || num == Levels.count();
        String title = num == Levels.count() ? "پایان بازی" : (finale ? "پایان فصل" : "مرحله تکمیل شد");
        rtl(c, S(title, title.equals("مرحله تکمیل شد") ? "Stage Complete" : (title.equals("پایان بازی") ? "The End" : "Chapter Complete")), vw / 2, cy - 132, vw - 90, 21, TEAL, true);
        rtl(c, num == Levels.count() ? "شکاف نور کاملاً بیدار شد. شما فصلهای پنجگانه را پشت سر گذاشتید."
                      : (finale ? "کریستالها دوباره میدرخشند. فصل بعد در انتظار شماست."
                                : "کریستالها دوباره میدرخشند."),
                vw / 2, cy - 100, vw - 90, 12, TEXT, false);
        for (int i = 0; i < 3; i++) {
            float grow = Math.max(0f, Math.min(1f, a * 1.6f - i * 0.22f));
            star(c, vw / 2 - 46 + i * 46, cy - 50, 19 * grow, i < session.stars() ? GOLD : alpha(0xFFFFFFFF, 45));
        }
        rtl(c, "حرکتها: " + fa(session.moves) + "       بهترین: " + fa(store.best(session.level.number)),
                vw / 2, cy - 8, vw - 90, 13, MUTED, false);
        if (!finale) button(c, 123, S("مرحلهٔ بعد","Next Stage"), vw / 2, cy + 38, vw - 120, 48, 0);
        button(c, 124, S("دوباره تلاش","Retry"), vw / 2, cy + (finale ? 34 : 96), vw - 120, 44, 1);
        button(c, 125, S("نقشهٔ مراحل","Level Map"), vw / 2, cy + (finale ? 88 : 150), vw - 120, 44, 1);
    }

    private void dim(Canvas c, float vw, float vh) {
        paint.setColor(alpha(0xFF040814, 190));
        c.drawRect(0, 0, vw * d, vh * d, paint);
    }
    private void panel(Canvas c, float cx, float cy, float w, float h) {
        rect.set((cx - w / 2) * d, (cy - h / 2) * d, (cx + w / 2) * d, (cy + h / 2) * d);
        paint.setColor(alpha(PANEL, 248));
        paint.setShadowLayer(26 * d, 0, 0, alpha(VIOLET, 90));
        c.drawRoundRect(rect, 20 * d, 20 * d, paint);
        paint.setShadowLayer(0, 0, 0, 0);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(alpha(EDGE, 130));
        paint.setStrokeWidth(1.5f * d);
        c.drawRoundRect(rect, 20 * d, 20 * d, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void confirm(Canvas c, float vw, float vh) {
        dim(c, vw, vh);
        panel(c, vw / 2, vh / 2, vw - 64, 226);
        rtl(c, "بازنشانی پیشرفت؟", vw / 2, vh / 2 - 82, vw - 100, 19, GOLD, true);
        rtl(c, "همهٔ ستارهها و مراحل بازشده پاک میشوند.", vw / 2, vh / 2 - 48, vw - 100, 12, TEXT, false);
        button(c, 141, "بله، بازنشانی کن", vw / 2, vh / 2 + 4, vw - 120, 44, 0);
        button(c, 142, "انصراف", vw / 2, vh / 2 + 62, vw - 120, 42, 1);
    }

    private void button(Canvas c, int id, String label, float cx, float cy, float w, float h, int style) {
        float x = cx - w / 2, y = cy - h / 2;
        regions.add(new Region(id, x, y, w, h));
        boolean pr = pressed == id;
        rect.set(x * d, y * d, (x + w) * d, (y + h) * d);
        paint.setColor(style == 0 ? alpha(TEAL, pr ? 245 : 215) : alpha(0xFF24375C, pr ? 245 : 210));
        paint.setShadowLayer((pr ? 6 : 12) * d, 0, 0, alpha(style == 0 ? TEAL : VIOLET, pr ? 160 : 80));
        c.drawRoundRect(rect, h / 2 * d, h / 2 * d, paint);
        paint.setShadowLayer(0, 0, 0, 0);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(alpha(style == 0 ? 0xFFFFFFFF : EDGE, style == 0 ? 120 : 100));
        paint.setStrokeWidth(1.2f * d);
        c.drawRoundRect(rect, h / 2 * d, h / 2 * d, paint);
        paint.setStyle(Paint.Style.FILL);
        rtl(c, label, cx, cy - (h > 46 ? 10 : 9), w - 16, h > 46 ? 16 : 14,
                style == 0 ? 0xFF06202A : TEXT, true);
    }

    private void smallLink(Canvas c, int id, String label, float cx, float cy) {
        float w = 170;
        regions.add(new Region(id, cx - w / 2, cy - 12, w, 24));
        rtl(c, label, cx, cy - 9, w, 11, alpha(MUTED, pressed == id ? 255 : 170), false);
    }

    private void star(Canvas c, float cx, float cy, float r, int color) {
        if (r <= 0.5f) return;
        path.reset();
        for (int i = 0; i < 10; i++) {
            float rad = (i % 2 == 0 ? r : r * 0.44f) * d;
            float a = (float) (-Math.PI / 2 + i * Math.PI / 5);
            float x = cx * d + (float) Math.cos(a) * rad;
            float y = cy * d + (float) Math.sin(a) * rad;
            if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
        }
        path.close();
        paint.setColor(color);
        c.drawPath(path, paint);
    }

    private void rtl(Canvas c, String s, float cx, float top, float boxW, float size, int color, boolean bold) {
        textPaint.setColor(color);
        textPaint.setTextSize(size * d);
        textPaint.setFakeBoldText(bold);
        int wpx = Math.max(10, (int) (boxW * d));
        StaticLayout sl = new StaticLayout(s, textPaint, wpx, Layout.Alignment.ALIGN_CENTER, 1f, 0f, false);
        c.save();
        c.translate(cx * d - wpx / 2f, top * d);
        ((Layout) sl).draw(c);
        c.restore();
    }

    private int countAchievements() {
        int n = 0;
        for (int i = 1; i <= 25; i++) if (store.achievement(i)) n++;
        return n;
    }

    private String S(String fa, String en) { return store.language == 1 ? en : fa; }

    private static String fa(int n) {
        char[] digits = { '۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹' };
        String s = String.valueOf(n);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            out.append(ch >= '0' && ch <= '9' ? digits[ch - '0'] : ch);
        }
        return out.toString();
    }

    private static int alpha(int argb, int a) {
        if (a < 0) a = 0;
        if (a > 255) a = 255;
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    // ---------- لمس و کنترل ----------
    @Override public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX() / d, y = e.getY() / d;
        int action = e.getAction();
        if (state == FINAL_BEAM) {
            // در حین نمایش مسیر نهایی لمسهای اضافی نباید وضعیت بازی را تغییر دهند
            if (action == MotionEvent.ACTION_DOWN) {
                pressed = -1;
                for (int i = regions.size() - 1; i >= 0; i--) {
                    if (regions.get(i).hit(x, y)) { pressed = regions.get(i).id; break; }
                }
            } else if (action == MotionEvent.ACTION_UP) {
                int p = pressed;
                pressed = -1;
                if (p == 126) finishFinalBeam();
            }
            return true;
        }
        if (action == MotionEvent.ACTION_DOWN) {
            pressed = -1;
            for (int i = regions.size() - 1; i >= 0; i--) {
                Region r = regions.get(i);
                if (r.hit(x, y)) { pressed = r.id; touchMoved = false; downX = x; downY = y; return true; }
            }
            if (state == PLAY && session != null) {
                int[] g = gridAt(x, y);
                if (g != null) {
                    int pid = session.pieceIdAt(g[0], g[1]);
                    int mi = session.mirrorIndexForPiece(pid);
                    if (mi >= 0 && session.level.mirrors.get(mi).movable) {
                        dragging = mi;
                        downMirror = mi;
                        dragFromC = session.mirrorC[mi];
                        dragFromR = session.mirrorR[mi];
                    } else if (pid >= 0 && session.level.pieces.get(pid).kind != Level.KIND_CRYSTAL) {
                        downMirror = pid;
                    } else downMirror = -1;
                    touchMoved = false;
                    downX = x; downY = y;
                }
            }
            return true;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            if (Math.abs(x - downX) + Math.abs(y - downY) > 5) touchMoved = true;
            if (dragging >= 0 && touchMoved) {
                int[] g = gridAt(x, y);
                if (g != null) session.previewMove(dragging, g[0], g[1]);
            }
            return true;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            int p = pressed;
            pressed = -1;
            if (p >= 0) { if (action == MotionEvent.ACTION_UP) click(p); return true; }
            if (state == PLAY && session != null) {
                if (dragging >= 0) {
                    if (touchMoved) {
                        if (session.mirrorC[dragging] != dragFromC || session.mirrorR[dragging] != dragFromR) {
                            session.commitMove();
                            sound.playMove(store);
                            checkWin();
                        }
                    } else {
                        // لمس سادهٔ آینهٔ متحرک نیز آن را میچرخاند
                        session.rotate(session.level.mirrors.get(dragging).id);
                        sound.playRotate(store);
                        checkWin();
                    }
                    dragging = -1;
                } else if (downMirror >= 0 && !touchMoved) {
                    session.rotate(downMirror);
                    sound.playRotate(store);
                    checkWin();
                }
            }
            downMirror = -1;
            return true;
        }
        return super.onTouchEvent(e);
    }

    private int[] gridAt(float x, float y) {
        if (session == null) return null;
        int c = (int) ((x - bx) / cs - 0.5f + 0.5f);
        int r = (int) ((y - by) / cs - 0.5f + 0.5f);
        if (c < 0 || r < 0 || c >= session.level.cols || r >= session.level.rows) return null;
        return new int[] { c, r };
    }

    private void click(int id) {
        if (id == 100 || id == 101) { state = (id == 100 ? PLAY : WORLD); if (id == 100) openLevel(store.unlocked); sound.playTap(store); return; }
        if (id >= 400 && id < 405) {
            int ch = id - 400 + 1;
            if (store.chapterUnlocked(ch)) { chapter = ch; state = MAP; sound.playTap(store); }
            return;
        }
        if (id == 102) { state = HELP; sound.playTap(store); return; }
        if (id == 103) { state = SETTINGS; sound.playTap(store); return; }
        if (id == 104) { showResetConfirm = true; state = CONFIRM; sound.playTap(store); return; }
        if (id == 110) {
            if (state == MAP) state = WORLD;
            else if (state == WORLD || state == HELP || state == SETTINGS) state = HOME;
            else if (state == PLAY) state = PAUSE;
            else state = HOME;
            sound.playTap(store);
            return;
        }
        if (id >= 200 && id < 300) { int n = id - 200 + 1; if (n <= store.unlocked) { chapter = (n - 1) / 20 + 1; openLevel(n); state = PLAY; sound.playTap(store); } return; }
        if (id == 111) {
            if (hintsLeft > 0 && session != null) {
                hintsLeft--; session.useHint(); store.addHint();
                int level = 3 - hintsLeft;
                hintText = level == 1 ? session.level.hint
                        : (level == 2 ? "به قطعاتی که زاویه یا وضعیتشان درست نیست نگاه کن."
                                      : session.level.verifiedSolution);
                hintUntil = now + 6500; sound.playTap(store);
            }
            return;
        }
        if (id == 112) { if (session != null) { session.reset(); successAnim = 0; winRecorded = false; finalDone = false; hintUntil = 0; hintsLeft = 3; hintText = ""; sound.playTap(store); } return; }
        if (id == 113) { state = PAUSE; sound.playTap(store); return; }
        if (id == 120) { state = PLAY; return; }
        if (id == 121) { if (session != null) session.reset(); winRecorded = false; finalDone = false; state = PLAY; return; }
        if (id == 122) { state = MAP; return; }
        if (id == 123) { openLevel(Math.min(Levels.count(), selected + 1)); state = PLAY; return; }
        if (id == 124) { if (session != null) session.reset(); successAnim = 0; winRecorded = false; finalDone = false; state = PLAY; return; }
        if (id == 125) { state = MAP; return; }
        if (id == 130) { store.setSound(!store.sound); sound.playTap(store); return; }
        if (id == 131) { store.setMusic(!store.music); sound.updateMusic(store); return; }
        if (id == 132) { store.setVibrate(!store.vibrate); if (store.vibrate) sound.vibrate(store, 30); return; }
        if (id == 133) { store.setAnimations(!store.animations); sound.playTap(store); return; }
        if (id == 134) { store.setLanguage(store.language == 1 ? 0 : 1); sound.playTap(store); return; }
        if (id == 126) { finishFinalBeam(); return; }
        if (id == 141) { store.resetProgress(); showResetConfirm = false; state = HOME; sound.playTap(store); return; }
        if (id == 142) { showResetConfirm = false; state = store.unlocked > 1 ? MAP : HOME; return; }
    }

    private void openLevel(int n) {
        selected = Math.max(1, Math.min(Levels.count(), n));
        session = new Session(Levels.get(selected - 1));
        successAnim = 0;
        winRecorded = false;
        finalDone = false;
        hintUntil = 0;
        hintsLeft = 3;
        hintText = "";
        state = PLAY;
    }

    private void checkWin() {
        if (state != PLAY || session == null || !session.won) return;
        // پرتو نهایی ابتدا بهصورت انیمیشن نمایش داده میشود؛ ثبت پاداش در finishFinalBeam
        winRecorded = false;
        finalDone = false;
        finalStart = now;
        finalDuration = reducedMotion() ? 0 : BEAM_TRAVEL_MS;
        for (int i = 0; i < session.glow.length; i++) {
            if (crystalGlowTarget(i) > 0f) session.glow[i] = 0f;
        }
        state = FINAL_BEAM;
    }

    /** پایان نمایش مسیر نهایی: پاداش دقیقاً یک بار ثبت میشود. */
    private void finishFinalBeam() {
        if (state != FINAL_BEAM || session == null) return;
        for (int i = 0; i < session.glow.length; i++) {
            if (crystalGlowTarget(i) > 0f) session.glow[i] = 1f;
        }
        finalDone = true;
        if (!winRecorded) {
            winRecorded = true;
            store.recordWin(session.level.number, session.moves, session.stars());
            sound.playWin(store);
            sound.vibrate(store, 90);
        }
        successAnim = 0;
        state = SUCCESS;
    }

    public boolean onBack() {
        if (state == FINAL_BEAM) { finishFinalBeam(); return true; }
        if (state == PLAY) { state = PAUSE; return true; }
        if (state == SUCCESS) { state = MAP; return true; }
        if (state == PAUSE) { state = PLAY; return true; }
        if (state == CONFIRM) { showResetConfirm = false; state = HOME; return true; }
        if (state == MAP) { state = WORLD; return true; }
        if (state != HOME) { state = HOME; return true; }
        return false;
    }

    public void pauseAudio() { sound.pauseMusic(); }
    public void resumeAudio() { sound.updateMusic(store); sound.resumeMusic(); }

    @Override protected void onDetachedFromWindow() {
        running = false;
        sound.release();
        super.onDetachedFromWindow();
    }
}
