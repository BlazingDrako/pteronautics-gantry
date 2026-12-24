import com.google.gson.*; import pteronautics.gantry.Engine;
/** Writes tests/expected.json: the flight results of all 14 examples on desktop Java, for tests/index.html to compare the browser with. */
public class Expected { public static void main(String[] a) throws Exception { if(!Engine.start().equals("ready")) throw new Error(); JsonArray l=new JsonArray();
  for(int i=0;i<14;i++){ JsonObject d=JsonParser.parseString(Engine.call("do","op=open&i="+i).substring(1)).getAsJsonObject(),o=new JsonObject(); for(String k:new String[]{"length","mass","cg","cp","cal","sum"}) o.add(k,d.get(k)); o.addProperty("parts",d.getAsJsonArray("comps").size()); l.add(o); }
  java.nio.file.Files.writeString(java.nio.file.Path.of(a[0]),new GsonBuilder().serializeNulls().setPrettyPrinting().create().toJson(l)+"\n"); System.exit(0); } }
