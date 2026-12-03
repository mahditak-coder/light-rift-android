package android.graphics;
public class Paint {
 public static final int ANTI_ALIAS_FLAG = 1;
 public enum Style { FILL, STROKE, FILL_AND_STROKE }
 public enum Align { LEFT, CENTER, RIGHT }
 public enum Cap { BUTT, ROUND, SQUARE }
 public enum Join { MITER, ROUND, BEVEL }
 public Paint() {}
 public Paint(int flags) {}
 public void setColor(int c) {}
 public void setAlpha(int a) {}
 public void setStyle(Style s) {}
 public void setStrokeWidth(float w) {}
 public void setAntiAlias(boolean b) {}
 public void setTextSize(float s) {}
 public void setTextAlign(Align a) {}
 public void setFakeBoldText(boolean b) {}
 public Shader setShader(Shader s) { return s; }
 public void setShadowLayer(float r, float dx, float dy, int c) {}
 public void setStrokeCap(Cap c) {}
 public void setStrokeJoin(Join j) {}
 public float measureText(String s) { return 0; }
}
