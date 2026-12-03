import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

import com.lightrift.game.core.ProgressStore;
import com.lightrift.game.ui.GameView;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** اجرای headless همان کد واقعی GameView برای ثبت شواهد بصری صفحات. */
public class PreviewMain {
    static Field f(Class<?> k, String n) throws Exception {
        Field x = k.getDeclaredField(n);
        x.setAccessible(true);
        return x;
    }

    static void shot(GameView v, String name, int width, int height) throws Exception {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Canvas c = new Canvas(img.createGraphics(), width, height);
        v.previewDraw(c);
        File out = new File("output/screens", name);
        out.getParentFile().mkdirs();
        ImageIO.write(img, "png", out);
        System.out.println("SHOT " + out + " " + out.length() + " bytes");
    }

    public static void main(String[] args) throws Exception {
        Context ctx = new Context();
        ctx.resources.metrics.density = 2.75f;
        GameView v = new GameView(ctx);
        v.viewWidth = 1080;
        v.viewHeight = 1920;

        ProgressStore store = (ProgressStore) f(GameView.class, "store").get(v);
        for (int i = 1; i <= 5; i++) store.recordWin(i, i, 3);

        Field state = f(GameView.class, "state");
        Method open = GameView.class.getDeclaredMethod("openLevel", int.class);
        open.setAccessible(true);

        state.setInt(v, GameView.HOME);
        shot(v, "01-home.png", 1080, 1920);

        state.setInt(v, GameView.WORLD);
        shot(v, "14-world.png", 1080, 1920);
        state.setInt(v, GameView.MAP);
        shot(v, "02-map.png", 1080, 1920);
        open.invoke(v, 45);
        shot(v, "15-color.png", 1080, 1920);

        open.invoke(v, 1);
        shot(v, "03-level1.png", 1080, 1920);

        open.invoke(v, 4);
        shot(v, "04-level4.png", 1080, 1920);

        open.invoke(v, 5);
        shot(v, "05-level5.png", 1080, 1920);

        Field sa = f(GameView.class, "successAnim");
        Object sess = f(GameView.class, "session").get(v);
        f(sess.getClass(), "won").setBoolean(sess, true);
        state.setInt(v, GameView.SUCCESS);
        sa.setFloat(v, 1f);
        shot(v, "06-success.png", 1080, 1920);

        // نمونهٔ میانهٔ انیمیشن مسیر نهایی (با همان کد GameView)
        open.invoke(v, 1);
        float d = f(GameView.class, "d").getFloat(v);
        float cell = f(GameView.class, "cs").getFloat(v);
        float mx = (f(GameView.class, "bx").getFloat(v) + 3.5f * cell) * d;
        float my = (f(GameView.class, "by").getFloat(v) + 3.5f * cell) * d;
        android.view.MotionEvent down = android.view.MotionEvent.at(android.view.MotionEvent.ACTION_DOWN, mx, my);
        android.view.MotionEvent up = android.view.MotionEvent.at(android.view.MotionEvent.ACTION_UP, mx, my);
        v.onTouchEvent(down);
        v.onTouchEvent(up);
        f(GameView.class, "finalStart").setLong(v, 0L);
        f(GameView.class, "now").setLong(v, 410L);
        shot(v, "11-final-beam.png", 1080, 1920);

        open.invoke(v, 13);
        shot(v, "12-gate.png", 1080, 1920);

        open.invoke(v, 20);
        f(GameView.class, "state").setInt(v, GameView.SUCCESS);
        f(GameView.class, "successAnim").setFloat(v, 1f);
        Object s20 = f(GameView.class, "session").get(v);
        f(s20.getClass(), "won").setBoolean(s20, true);
        shot(v, "13-finale.png", 1080, 1920);

        state.setInt(v, GameView.HELP);
        shot(v, "07-help.png", 1080, 1920);

        state.setInt(v, GameView.SETTINGS);
        shot(v, "08-settings.png", 1080, 1920);

        // بررسی صفحهٔ کوچک (360x640 dp) بدون همپوشانی
        Context smallCtx = new Context();
        smallCtx.resources.metrics.density = 2.0f;
        GameView small = new GameView(smallCtx);
        small.viewWidth = 720;
        small.viewHeight = 1280;
        Field ss = f(GameView.class, "state");
        ss.setInt(small, GameView.HOME);
        shot(small, "09-small-home.png", 720, 1280);
        Method so = GameView.class.getDeclaredMethod("openLevel", int.class);
        so.setAccessible(true);
        so.invoke(small, 3);
        shot(small, "10-small-level3.png", 720, 1280);
    }
}
