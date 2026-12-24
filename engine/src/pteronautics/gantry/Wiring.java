package pteronautics.gantry;
import com.google.inject.*; import com.google.inject.spi.*;
import info.openrocket.core.database.*; import info.openrocket.core.database.motor.*; import info.openrocket.core.formatting.*; import info.openrocket.core.l10n.Translator;
import info.openrocket.core.preferences.ApplicationPreferences; import info.openrocket.core.startup.providers.*;
import java.io.*; import java.lang.annotation.Annotation; import java.lang.reflect.*; import java.util.*;
/** Hands OpenRocket the services it asks for. It stands in for Guice's own injector, which relies on Java internals that the browser's runtime doesn't have. */
final class Wiring implements Injector {
  private final Map<Class<?>,Object> one=new HashMap<>(); private final List<Class<?>> plugins=new ArrayList<>();
  Wiring() throws Exception {
    one.put(ApplicationPreferences.class,new CoreApplicationPreferencesProvider().get()); one.put(Translator.class,new TranslatorProvider().get());
    var motors=new ThrustCurveMotorSetDatabase(); one.put(ThrustCurveMotorSetDatabase.class,motors); one.put(MotorDatabase.class,motors);
    var parts=new ComponentPresetDatabase(); one.put(ComponentPresetDatabase.class,parts); one.put(ComponentPresetDao.class,parts); one.put(Injector.class,this);
    try(var r=new BufferedReader(new InputStreamReader(Wiring.class.getResourceAsStream("/plugins.txt"),"UTF-8"))){ for(String s;(s=r.readLine())!=null;) if(!s.isBlank()){ Class<?> c=Class.forName(s.strip()); if(!c.isInterface()) plugins.add(c); } }
  }
  /** The parts of OpenRocket that look services up while they are being built need the injector in place first. */
  void finish(){ one.put(RocketDescriptor.class,make(RocketDescriptorImpl.class)); }
  private Object find(Type t){
    if(t instanceof ParameterizedType p&&p.getRawType()==Set.class){ Class<?> k=(Class<?>)p.getActualTypeArguments()[0]; Set<Object> s=new LinkedHashSet<>(); for(Class<?> c:plugins) if(k.isAssignableFrom(c)) s.add(one.computeIfAbsent(c,this::make)); return s; }
    Class<?> c=(Class<?>)(t instanceof ParameterizedType p?p.getRawType():t); Object o=one.get(c); return o!=null?o:make(c); }
  private Object make(Class<?> c){ try{
      Constructor<?> k=null; for(Constructor<?> x:c.getDeclaredConstructors()) if(x.isAnnotationPresent(Inject.class)||k==null&&x.getParameterCount()==0) k=x;
      if(k==null) throw new IllegalStateException("Nothing provides "+c.getName()); k.setAccessible(true); Type[] g=k.getGenericParameterTypes(); Object[] a=new Object[g.length]; for(int i=0;i<a.length;i++) a[i]=find(g[i]); Object o=k.newInstance(a); injectMembers(o); return o;
    }catch(ReflectiveOperationException e){ throw new IllegalStateException("Could not make "+c.getName(),e); } }
  @Override public void injectMembers(Object o){ for(Class<?> c=o.getClass();c!=Object.class;c=c.getSuperclass()) for(Field f:c.getDeclaredFields()) if(f.isAnnotationPresent(Inject.class)) try{ f.setAccessible(true); f.set(o,find(f.getGenericType())); }catch(IllegalAccessException e){ throw new IllegalStateException(e); } }
  @SuppressWarnings("unchecked") @Override public <T> T getInstance(Key<T> k){ return (T)find(k.getTypeLiteral().getType()); }
  @SuppressWarnings("unchecked") @Override public <T> T getInstance(Class<T> c){ Object o=one.get(c); return (T)(o!=null?o:make(c)); }
  @Override public <T> Provider<T> getProvider(Key<T> k){ return ()->getInstance(k); }
  @Override public <T> Provider<T> getProvider(Class<T> c){ return ()->getInstance(c); }
  private static UnsupportedOperationException no(){ return new UnsupportedOperationException("Not used by OpenRocket's core"); }
  @Override public <T> MembersInjector<T> getMembersInjector(TypeLiteral<T> t){ throw no(); }
  @Override public <T> MembersInjector<T> getMembersInjector(Class<T> t){ throw no(); }
  @Override public Map<Key<?>,Binding<?>> getBindings(){ throw no(); }
  @Override public Map<Key<?>,Binding<?>> getAllBindings(){ throw no(); }
  @Override public <T> Binding<T> getBinding(Key<T> k){ throw no(); }
  @Override public <T> Binding<T> getBinding(Class<T> c){ throw no(); }
  @Override public <T> Binding<T> getExistingBinding(Key<T> k){ throw no(); }
  @Override public <T> List<Binding<T>> findBindingsByType(TypeLiteral<T> t){ throw no(); }
  @Override public Injector getParent(){ return null; }
  @Override public Injector createChildInjector(Iterable<? extends com.google.inject.Module> m){ throw no(); }
  @Override public Injector createChildInjector(com.google.inject.Module... m){ throw no(); }
  @Override public Map<Class<? extends Annotation>,Scope> getScopeBindings(){ throw no(); }
  @Override public Set<TypeConverterBinding> getTypeConverterBindings(){ throw no(); }
  @Override public List<Element> getElements(){ throw no(); }
  @Override public Map<TypeLiteral<?>,List<InjectionPoint>> getAllMembersInjectorInjectionPoints(){ throw no(); }
}
