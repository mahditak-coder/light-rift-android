package android.graphics;
import java.awt.*;
public class LinearGradient extends Shader {
 public LinearGradient(float x0,float y0,float x1,float y1,int c0,int c1,TileMode t){
  paint = new java.awt.LinearGradientPaint(new java.awt.geom.Point2D.Float(x0,y0),
    new java.awt.geom.Point2D.Float(x1,y1), new float[]{0f,1f}, new Color[]{new Color(c0,true),new Color(c1,true)});
 }
}
