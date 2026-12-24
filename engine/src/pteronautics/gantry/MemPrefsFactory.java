package pteronautics.gantry;
import java.util.prefs.*;
public class MemPrefsFactory implements PreferencesFactory { public Preferences userRoot(){return MemPrefs.U;} public Preferences systemRoot(){return MemPrefs.R;} }
