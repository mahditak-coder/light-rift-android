package android.graphics;
import java.awt.*;
import java.awt.geom.*;
import java.util.Stack;
public class Canvas {
 public final Graphics2D g; public final int cw,ch;
 private final Stack<AffineTransform> stack = new Stack<AffineTransform>();
 public Canvas(Graphics2D g,int w,int h){ this.g=g; this.cw=w; this.ch=h; g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON); }
 private java.awt.Paint ap(Paint p){ return p.shader!=null ? p.shader.paint : new Color(p.color,true); }
 private void setup(Paint p){ g.setPaint(ap(p)); }
 public void drawColor(int c){ g.setColor(new Color(c,true)); g.fillRect(0,0,cw,ch); }
 public void drawRect(float l,float t,float r,float b,Paint p){ setup(p); Shape s=new Rectangle2D.Float(l,t,r-l,b-t);
  if(p.style==Paint.Style.FILL||p.style==Paint.Style.FILL_AND_STROKE) g.fill(s); else g.draw(s); }
 public void drawRoundRect(RectF r,float rx,float ry,Paint p){ setup(p); Shape s=new RoundRectangle2D.Float(r.left,r.top,r.right-r.left,r.bottom-r.top,rx,ry);
  if(p.style==Paint.Style.FILL||p.style==Paint.Style.FILL_AND_STROKE) g.fill(s); else g.draw(s); }
 public void drawCircle(float cx,float cy,float rad,Paint p){ setup(p); Ellipse2D e=new Ellipse2D.Float(cx-rad,cy-rad,rad*2,rad*2);
  if(p.style==Paint.Style.FILL) g.fill(e); else g.draw(e); }
 public void drawLine(float x1,float y1,float x2,float y2,Paint p){ setup(p); g.setStroke(new BasicStroke(p.width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND)); g.draw(new Line2D.Float(x1,y1,x2,y2)); }
 public void drawPath(Path path,Paint p){ setup(p);
  if(p.style==Paint.Style.STROKE){ g.setStroke(new BasicStroke(p.width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND)); g.draw(path.gp); }
  else g.fill(path.gp); }
 public void drawText(String s,float x,float y,Paint p){ setup(p); g.drawString(s,x,y); }
 public int save(){ stack.push(g.getTransform()); return stack.size(); }
 public void restore(){ if(!stack.isEmpty()) g.setTransform(stack.pop()); }
 public void translate(float x,float y){ g.translate(x,y); }
 public void rotate(float a){ g.rotate(Math.toRadians(a)); }
 public void scale(float x,float y){ g.scale(x,y); }
}
