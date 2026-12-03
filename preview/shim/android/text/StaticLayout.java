package android.text;
import android.graphics.Canvas;
import java.awt.*;
import java.awt.font.TextLayout;
import java.awt.font.FontRenderContext;
import java.io.File;
public class StaticLayout extends Layout {
 final TextLayout layout; final int width; final TextPaint paint;
 public StaticLayout(CharSequence src, TextPaint p, int w, Layout.Alignment a, float sm, float sa, boolean pad){
  paint=p; width=w;
  Font font = font(p);
  layout = new TextLayout(src.toString(), font, new FontRenderContext(null,true,true));
 }
 static Font font(TextPaint p){
  try { Font f=Font.createFont(Font.TRUETYPE_FONT,new File("/system/fonts/NotoNaskhArabic-Regular.ttf"));
        return f.deriveFont(p.bold?Font.BOLD:Font.PLAIN,p.size); }
  catch(Throwable t){ return new Font(Font.SANS_SERIF,p.bold?Font.BOLD:Font.PLAIN,(int)p.size); }
 }
 public int getHeight(){ return (int)Math.ceil(layout.getBounds().getHeight()); }
 @Override public void draw(Canvas c){
  Graphics2D g=c.g;
  g.setColor(new Color(paint.color,true));
  float x = (width - (float)layout.getAdvance())/2f;
  float y = (float)(layout.getBounds().getHeight()*0.82);
  layout.draw(g,x,y);
 }
}
