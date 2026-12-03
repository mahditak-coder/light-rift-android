package android.view;
import android.content.Context;
import android.graphics.Canvas;
public class View {
 public View(Context c) {}
 protected void onDraw(Canvas c) {}
 public boolean onTouchEvent(MotionEvent e) { return false; }
 public void invalidate() {}
 public boolean post(Runnable r) { return false; }
 public boolean postDelayed(Runnable r, long ms) { return false; }
 public void removeCallbacks(Runnable r) {}
 public int getWidth() { return 0; }
 public int getHeight() { return 0; }
 public void setKeepScreenOn(boolean v) {}
 protected void onDetachedFromWindow() {}
}
