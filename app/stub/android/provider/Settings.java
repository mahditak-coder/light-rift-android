package android.provider;
import android.content.ContentResolver;
public class Settings {
    public static final class Global {
        public static float getFloat(ContentResolver cr, String name, float def) { return def; }
    }
}
