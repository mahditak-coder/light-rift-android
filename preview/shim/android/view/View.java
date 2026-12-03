package android.view;
import android.content.Context;
import android.graphics.Canvas;
public class View {
 public int viewWidth, viewHeight;
 public View(Context c){}
 protected void onDraw(Canvas c){} public boolean onTouchEvent(MotionEvent e){return false;}
 public void invalidate(){} public boolean post(Runnable r){return false;}
 public boolean postDelayed(Runnable r,long m){return false;}
 public int getWidth(){return viewWidth;} public int getHeight(){return viewHeight;}
 public void setKeepScreenOn(boolean b){} protected void onDetachedFromWindow(){}
 public final void previewDraw(Canvas c){ onDraw(c); }
}
