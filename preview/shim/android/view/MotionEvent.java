package android.view;
public class MotionEvent {
 public static final int ACTION_DOWN=0,ACTION_UP=1,ACTION_MOVE=2,ACTION_CANCEL=3;
 public int action; public float px, py;
 public static MotionEvent at(int a,float x,float y){ MotionEvent e=new MotionEvent(); e.action=a; e.px=x; e.py=y; return e; }
 public int getAction(){return action;} public float getX(){return px;} public float getY(){return py;}
}
