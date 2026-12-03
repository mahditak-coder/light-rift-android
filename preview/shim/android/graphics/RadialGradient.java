package android.graphics;
import java.awt.*;
public class RadialGradient extends Shader {
 public RadialGradient(float cx,float cy,float r,int c0,int c1,TileMode t){
  float rr=Math.max(0.1f,r);
  paint = new java.awt.RadialGradientPaint(cx,cy,rr,
    new float[]{0f,1f}, new Color[]{new Color(c0,true),new Color(c1,true)});
 }
}
