package android.graphics;
import java.awt.Color;
public class Paint {
 public static final int ANTI_ALIAS_FLAG=1;
 public enum Style { FILL, STROKE, FILL_AND_STROKE }
 public enum Align { LEFT, CENTER, RIGHT }
 public enum Cap { BUTT, ROUND, SQUARE }
 public enum Join { MITER, ROUND, BEVEL }
 public int color=0xFFFFFFFF; public Style style=Style.FILL; public float width=1f; public Shader shader; public boolean bold;
 public Paint(){} public Paint(int f){}
 public void setColor(int c){color=c;} public void setAlpha(int a){color=(color&0xFFFFFF)|(a<<24);}
 public void setStyle(Style s){style=s;} public void setStrokeWidth(float w){width=w;}
 public void setAntiAlias(boolean b){} public void setTextSize(float s){}
 public void setTextAlign(Align a){} public void setFakeBoldText(boolean b){bold=b;}
 public Shader setShader(Shader s){Shader old=shader; shader=s; return old;} public void setShadowLayer(float r,float dx,float dy,int c){}
 public void setStrokeCap(Cap c){} public void setStrokeJoin(Join j){}
 public float measureText(String s){return s.length()*10f;}
}
