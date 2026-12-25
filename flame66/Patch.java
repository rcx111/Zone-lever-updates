import java.lang.classfile.*;
import java.lang.constant.*;
import java.nio.file.*;
class Patch {
 public static void main(String[] args) throws Exception {
  Path path=Path.of("dev/zonelever/MotionVisuals.class");
  ClassFile cf=ClassFile.of();
  var model=cf.parse(Files.readAllBytes(path));
  var target=cf.parse(Files.readAllBytes(Path.of("dev/zonelever/UnifiedFlame.class")));
  var fn=target.methods().stream().filter(m->m.methodName().equalsString("blaze")).findFirst().orElseThrow();
  var signature=fn.methodTypeSymbol();
  int[] count={0};
  byte[] output=cf.transformClass(model,(builder,element)->{
   if(element instanceof MethodModel m && m.methodName().equalsString("blaze")
      && m.methodTypeSymbol().equals(signature) && m.flags().has(java.lang.reflect.AccessFlag.STATIC)) {
    count[0]++;
    builder.withMethodBody("blaze",signature,m.flags().flagsMask(),code->code
     .aload(0).aload(1).fload(2).fload(3).fload(4).fload(5).iload(6).dload(7).iload(9)
     .invokestatic(ClassDesc.of("dev.zonelever.UnifiedFlame"),"blaze",signature).return_());
   } else builder.with(element);
  });
  if(count[0]!=1)throw new Error("Unexpected Aura method");
  Files.write(path,output);
 }
}