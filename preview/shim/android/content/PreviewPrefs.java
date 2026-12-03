package android.content;
import java.util.*;
public class PreviewPrefs implements SharedPreferences {
 final Map<String,Object> m = new HashMap<String,Object>();
 public String getString(String k,String d){ Object v=m.get(k); return v==null?d:(String)v; }
 public int getInt(String k,int d){ Object v=m.get(k); return v==null?d:(Integer)v; }
 public boolean getBoolean(String k,boolean d){ Object v=m.get(k); return v==null?d:(Boolean)v; }
 public Editor edit(){ return new E(); }
 class E implements Editor {
  public Editor putString(String k,String v){ m.put(k,v); return this; }
  public Editor putInt(String k,int v){ m.put(k,v); return this; }
  public Editor putBoolean(String k,boolean v){ m.put(k,v); return this; }
  public boolean commit(){ return true; }
  public void apply(){}
 }
}
