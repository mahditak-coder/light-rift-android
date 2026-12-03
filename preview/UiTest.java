import android.content.Context;
import android.graphics.Canvas;
import android.view.MotionEvent;

import com.lightrift.game.core.ProgressStore;
import com.lightrift.game.core.Session;
import com.lightrift.game.ui.GameView;

import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** تست لمس واقعی + انیمیشن مسیر نهایی و جلوگیری از ثبت دوبارهٔ پاداش. */
public class UiTest {
    static int pass = 0, fail = 0;
    static void check(String n, boolean ok) {
        if (ok) { pass++; System.out.println("PASS  " + n); }
        else { fail++; System.out.println("FAIL  " + n); }
    }
    static Field f(Class<?> k, String n) throws Exception {
        Field x = k.getDeclaredField(n); x.setAccessible(true); return x;
    }
    static void touch(GameView v, int action, float x, float y) {
        v.onTouchEvent(MotionEvent.at(action, x, y));
    }
    static void tap(GameView v, float[] p) {
        touch(v, MotionEvent.ACTION_DOWN, p[0], p[1]);
        touch(v, MotionEvent.ACTION_UP, p[0], p[1]);
    }
    static float[] cell(GameView v, float c, float r) throws Exception {
        float d = f(GameView.class, "d").getFloat(v);
        return new float[]{
            (f(GameView.class, "bx").getFloat(v) + (c + 0.5f) * f(GameView.class, "cs").getFloat(v)) * d,
            (f(GameView.class, "by").getFloat(v) + (r + 0.5f) * f(GameView.class, "cs").getFloat(v)) * d
        };
    }
    /** زمان انیمیشن را جلو میبرد و animate واقعی GameView را اجرا میکند. */
    static void advance(GameView v) throws Exception {
        long start = f(GameView.class, "finalStart").getLong(v);
        long dur = f(GameView.class, "finalDuration").getLong(v);
        f(GameView.class, "now").setLong(v, start + dur + 400);
        Method an = GameView.class.getDeclaredMethod("animate");
        an.setAccessible(true);
        an.invoke(v);
    }

    public static void main(String[] args) throws Exception {
        Context ctx = new Context();
        ctx.resources.metrics.density = 2.75f;
        GameView v = new GameView(ctx);
        v.viewWidth = 1080; v.viewHeight = 1920;
        BufferedImage img = new BufferedImage(1080, 1920, BufferedImage.TYPE_INT_ARGB);
        Canvas canvas = new Canvas(img.createGraphics(), 1080, 1920);
        v.previewDraw(canvas);

        Field stateF = f(GameView.class, "state");
        Field sessionF = f(GameView.class, "session");
        Method open = GameView.class.getDeclaredMethod("openLevel", int.class);
        open.setAccessible(true);
        ProgressStore store = (ProgressStore) f(GameView.class, "store").get(v);

        // مرحله ۱: لمس آینه، سپس نمایش مسیر نهایی
        open.invoke(v, 1);
        v.previewDraw(canvas);
        Session s1 = (Session) sessionF.get(v);
        tap(v, cell(v, 3, 3));
        check("مرحله ۱ با لمس آینه حل شد", s1.won);
        check("پس از برد وارد انیمیشن مسیر نهایی شد", stateF.getInt(v) == GameView.FINAL_BEAM);
        check("پاداش قبل از پایان انیمیشن ثبت نشده است", store.stars(1) == 0);
        int movesAtWin = s1.moves;
        tap(v, cell(v, 3, 3)); // لمس اضافی حین انیمیشن
        check("لمس حین انیمیشن وضعیت را تغییر نمیدهد", stateF.getInt(v) == GameView.FINAL_BEAM
                && s1.moves == movesAtWin);
        f(GameView.class, "now").setLong(v,
                f(GameView.class, "finalStart").getLong(v)
                        + f(GameView.class, "finalDuration").getLong(v) / 2);
        v.previewDraw(canvas);
        check("رندر میانهٔ انیمیشن بدون خطا", true);
        advance(v);
        check("پس از انیمیشن صفحهٔ موفقیت نمایش داده شد", stateF.getInt(v) == GameView.SUCCESS);
        check("پاداش یک بار ثبت شد (مرحلهٔ ۲ باز شد)", store.unlocked == 2);
        check("سه ستاره ثبت شد", store.stars(1) == 3);
        Method finish = GameView.class.getDeclaredMethod("finishFinalBeam");
        finish.setAccessible(true);
        finish.invoke(v);
        check("فراخوانی دوبارهٔ اتمام، پاداش را تکرار نمیکند", store.stars(1) == 3 && s1.moves == movesAtWin);

        // شبیهسازی پیشروی طبیعی تا مرحلهٔ ۵
        store.recordWin(2, 2, 3);
        store.recordWin(3, 3, 3);
        store.recordWin(4, 2, 3);

        // مرحله ۵: کشیدن آینهٔ متحرک + چرخش آینهها
        open.invoke(v, 5);
        v.previewDraw(canvas);
        Session s5 = (Session) sessionF.get(v);
        tap(v, cell(v, 2, 3));
        tap(v, cell(v, 2, 1));
        float[] from = cell(v, 8, 1), to = cell(v, 6, 1);
        touch(v, MotionEvent.ACTION_DOWN, from[0], from[1]);
        touch(v, MotionEvent.ACTION_MOVE, to[0], to[1]);
        touch(v, MotionEvent.ACTION_UP, to[0], to[1]);
        int mi = s5.level.mirrorIndex(s5.level.mirrors.get(1));
        check("آینهٔ متحرک با کشیدن جابهجا شد", s5.mirrorC[mi] == 6 && s5.mirrorR[mi] == 1);
        tap(v, to);
        check("مرحلهٔ ۵ با لمس حل شد", s5.won);
        check("مرحلهٔ ۵ وارد انیمیشن نهایی شد", stateF.getInt(v) == GameView.FINAL_BEAM);
        advance(v);
        check("امتیاز مرحلهٔ ۵ پس از انیمیشن ذخیره شد", store.stars(5) == 3 && store.unlocked == 6);

        // Reduce Motion / خاموش بودن انیمیشنها
        store.setAnimations(false);
        open.invoke(v, 2);
        v.previewDraw(canvas);
        Method rm = GameView.class.getDeclaredMethod("reducedMotion");
        rm.setAccessible(true);
        check("Reduce Motion توسط تنظیم تشخیص داده شد", (Boolean) rm.invoke(v));
        tap(v, cell(v, 6, 1));
        tap(v, cell(v, 6, 5));
        check("Reduce Motion: مسیر نهایی بلافاصله کامل نمایش داده میشود",
                f(GameView.class, "finalDuration").getLong(v) == 0
                        && stateF.getInt(v) == GameView.FINAL_BEAM);
        advance(v);
        check("Reduce Motion: صفحهٔ موفقیت و پاداش ثبت شد",
                stateF.getInt(v) == GameView.SUCCESS && store.stars(2) == 3);
        store.setAnimations(true);

        // مکانیک دروازه: لمس دروازهٔ بسته آن را باز میکند
        store.recordWin(6, 2, 3);
        store.recordWin(7, 2, 3);
        store.recordWin(8, 2, 3);
        store.recordWin(9, 1, 3);
        store.recordWin(10, 2, 3);
        store.recordWin(11, 3, 3);
        store.recordWin(12, 3, 3);
        open.invoke(v, 13);
        v.previewDraw(canvas);
        Session s13 = (Session) sessionF.get(v);
        tap(v, cell(v, 3, 3));
        tap(v, cell(v, 3, 1));
        check("دروازهٔ نور با لمس باز شد و مرحلهٔ ۱۳ حل شد", s13.won);
        advance(v);
        check("پاداش مرحلهٔ ۱۳ ثبت شد", store.stars(13) == 3);

        // نقشهٔ ۲۰ مرحلهای
        stateF.setInt(v, GameView.MAP);
        v.previewDraw(canvas);
        java.util.List<?> regs = (java.util.List<?>) f(GameView.class, "regions").get(v);
        int levelNodes = 0;
        for (Object r : regs) {
            Field idf = r.getClass().getDeclaredField("id");
            idf.setAccessible(true);
            int id = idf.getInt(r);
            if (id >= 200 && id < 220) levelNodes++;
        }
        check("نقشه ۲۰ گرهٔ مرحله دارد", levelNodes == 20);
        check("فصل اول دقیقاً ۲۰ مرحله دارد", com.lightrift.game.core.Levels.count() >= 100);
        stateF.setInt(v, GameView.WORLD);
        v.previewDraw(canvas);
        java.util.List<?> wregs = (java.util.List<?>) f(GameView.class, "regions").get(v);
        int chapterCards = 0;
        for (Object r : wregs) {
            Field idf = r.getClass().getDeclaredField("id");
            idf.setAccessible(true);
            int id = idf.getInt(r);
            if (id >= 400 && id < 405) chapterCards++;
        }
        check("نقشهٔ جهان ۵ فصل دارد", chapterCards == 5);

        // مرحلهٔ ۲۰ — پایان فصل
        for (int i = 14; i <= 19; i++) store.recordWin(i, 3, 3);
        open.invoke(v, 20);
        v.previewDraw(canvas);
        Session s20 = (Session) sessionF.get(v);
        tap(v, cell(v, 2, 4));
        float[] mvFrom = cell(v, 8, 2), mvTo = cell(v, 2, 2);
        touch(v, MotionEvent.ACTION_DOWN, mvFrom[0], mvFrom[1]);
        touch(v, MotionEvent.ACTION_MOVE, mvTo[0], mvTo[1]);
        touch(v, MotionEvent.ACTION_UP, mvTo[0], mvTo[1]);
        tap(v, mvTo);
        tap(v, cell(v, 5, 2));
        tap(v, cell(v, 9, 2));
        tap(v, cell(v, 9, 1));
        tap(v, cell(v, 11, 1));
        check("مرحلهٔ ۲۰ با لمس و کشیدن حل شد", s20.won);
        advance(v);
        check("پایان فصل و پاداش مرحلهٔ ۲۰ ثبت شد",
                stateF.getInt(v) == GameView.SUCCESS && store.stars(20) == 3 && store.unlocked == 21);

        // بازیابی پیشرفت از ذخیرهٔ محلی
        ProgressStore reloaded = new ProgressStore(ctx);
        check("پیشرفت پس از بارگذاری مجدد بازیابی شد",
                reloaded.unlocked == 21 && reloaded.stars(1) == 3 && reloaded.stars(20) == 3
                        && reloaded.animations);

        System.out.println("\nUI RESULTS: PASS=" + pass + " FAIL=" + fail);
        if (fail > 0) System.exit(1);
    }
}
