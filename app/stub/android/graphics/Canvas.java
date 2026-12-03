package android.graphics;
public class Canvas {
 public void drawColor(int c) {}
 public void drawRect(float l, float t, float r, float b, Paint p) {}
 public void drawRoundRect(RectF r, float rx, float ry, Paint p) {}
 public void drawCircle(float cx, float cy, float radius, Paint p) {}
 public void drawLine(float x1, float y1, float x2, float y2, Paint p) {}
 public void drawPath(Path path, Paint p) {}
 public void drawText(String s, float x, float y, Paint p) {}
 public int save() { return 1; }
 public void restore() {}
 public void translate(float x, float y) {}
 public void rotate(float degrees) {}
 public void scale(float x, float y) {}
}
