package dev.zonelever;
import net.minecraft.world.phys.Vec3;
class EffectMesh {
 int count,max;
 Vec3 first,left;
 Vec3[] top=new Vec3[40];
 static int tint(int rgb,double a){assert a>=0&&a<=1;return (int)(a*255)<<24|rgb;}
 void quad4(Vec3 a,Vec3 b,Vec3 c,Vec3 d,int x,int y,int z,int w){
  int i=count%40;
  assert Double.isFinite(b.x+b.y+b.z)&&b.y>a.y;
  if(i==0)first=b;else assert b==left;
  if(i==39)assert c==first;
  if(count>=40)assert a==top[i];
  top[i]=b;left=c;max=Math.max(max,y>>>24);count++;
 }
 public static void main(String[] args){
  for(int k=0;k<360;k++){
   double a=Math.toRadians(k);
   EffectMesh m=new EffectMesh();
   UnifiedFlame.blaze(m,new Vec3(4*Math.sin(a),-1,4*Math.cos(a)),k,0,0,k%3==0?0:1,k%2==0,k*.033,0xff6600);
   assert m.count==1280&&m.max>130;
   for(Vec3 p:m.top)assert p.x==m.top[0].x&&p.y==m.top[0].y&&p.z==m.top[0].z;
  }
 }
}