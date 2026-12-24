package pteronautics.gantry;
import java.util.*; import java.util.prefs.*;
/** Keeps engine preferences in memory so nothing is stored on the visitor's computer. */
public class MemPrefs extends AbstractPreferences {
  static final MemPrefs U=new MemPrefs(null,""), R=new MemPrefs(null,"");
  final Map<String,String> m=new HashMap<>(); final Map<String,MemPrefs> kids=new HashMap<>();
  public MemPrefs(){super(null,"");} MemPrefs(MemPrefs p,String n){super(p,n);}
  protected void putSpi(String k,String v){m.put(k,v);} protected String getSpi(String k){return m.get(k);}
  protected void removeSpi(String k){m.remove(k);} protected void removeNodeSpi(){} 
  protected String[] keysSpi(){return m.keySet().toArray(new String[0]);}
  protected String[] childrenNamesSpi(){return kids.keySet().toArray(new String[0]);}
  protected AbstractPreferences childSpi(String n){return kids.computeIfAbsent(n,x->new MemPrefs(this,x));}
  protected void syncSpi(){} protected void flushSpi(){}
}
