package android.graphics;
import java.awt.geom.GeneralPath;
public class Path {
 public final GeneralPath gp = new GeneralPath();
 public void moveTo(float x,float y){gp.moveTo(x,y);}
 public void lineTo(float x,float y){gp.lineTo(x,y);}
 public void quadTo(float x1,float y1,float x2,float y2){gp.quadTo(x1,y1,x2,y2);}
 public void close(){gp.closePath();} public void reset(){gp.reset();}
}
