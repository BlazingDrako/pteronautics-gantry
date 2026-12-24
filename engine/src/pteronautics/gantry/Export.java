package pteronautics.gantry;
import info.openrocket.core.database.motor.*; import info.openrocket.core.motor.ThrustCurveMotor; import io.github.classgraph.*; import java.io.*; import java.nio.file.*; import java.util.*;
/** Build step: writes OpenRocket's motor database as a serialized list (SQLite needs native code) and the names of its plugins. */
public class Export { public static void main(String[] a) throws Exception { List<ThrustCurveMotor> l=new ArrayList<>(ThrustCurveMotorSQLiteDatabase.readDatabase(new File(a[0])));
  try(var o=new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(a[1])))){ o.writeObject(l); }
  try(ScanResult r=new ClassGraph().enableClassInfo().enableAnnotationInfo().scan()){ List<String> n=r.getClassesWithAnnotation("info.openrocket.core.plugin.Plugin").getNames(); Files.write(Path.of(a[2]),n); System.out.println(l.size()+" thrust curves, "+n.size()+" plugins"); } } }
