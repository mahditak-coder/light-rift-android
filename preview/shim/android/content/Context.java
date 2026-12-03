package android.content;
import android.content.res.Resources;
public class Context {
 public static final int MODE_PRIVATE=0;
 public Resources resources = new Resources();
 public SharedPreferences prefs = new PreviewPrefs();
 public SharedPreferences getSharedPreferences(String n,int m){ return prefs; }
 public Object getSystemService(String n){ return null; }
 public Resources getResources(){ return resources; }
 public ContentResolver getContentResolver(){ return new ContentResolver(); }
}
