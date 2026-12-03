package android.text; import android.graphics.Paint;
public class TextPaint extends Paint { public float size=12f; public TextPaint(int f){super(f);} @Override public void setTextSize(float s){size=s;} }
