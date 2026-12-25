package dev.zonelever;
import net.minecraft.world.phys.Vec3;

final class UnifiedFlame {
    private static double smooth(double a,double b,double x) {
        double u=Math.clamp((x-a)/(b-a),0,1);
        return u*u*(3-2*u);
    }
    private static int mix(int a,int b,double t) {
        int result=0;
        for(int shift=0;shift<=16;shift+=8) {
            int x=(a>>shift)&255, y=(b>>shift)&255;
            result|=((int)Math.round(x+t*(y-x)))<<shift;
        }
        return result;
    }
    static void blaze(EffectMesh mesh, Vec3 feet, float bodyYaw, float headYaw,
                      float phase, float speed, boolean crouch, double time, int color) {
        final int sides=40, rows=32;
        Vec3[] v=new Vec3[2*sides];
        int[] rgba=new int[2*sides];
        double yaw=Math.toRadians(bodyYaw);
        double lean=.58*Math.clamp(speed,0,1);
        double dx=Math.sin(yaw)*lean, dz=-Math.cos(yaw)*lean;
        double length=(crouch?1.5:1.8)+.60+.095*Math.sin(time*6.2)+.045*Math.sin(time*11.4);
        int ruby=mix(0xF02205,color,.18), orange=mix(0xFF7806,color,.35);
        int gold=0xFFCD35, white=0xFFF4B4;
        for(int row=0;row<=rows;row++) {
            int base=(row&1)*sides;
            double u=row/(double)rows;
            double crown=smooth(.54,1,u), flow=11*u-6.7*time;
            double sway=.018*u+.125*crown, bend=u*u*(.30+.70*crown);
            double cx=feet.x+dx*bend+sway*Math.sin(flow+.5*Math.cos(3*time));
            double cz=feet.z+dz*bend+sway*Math.cos(.82*flow);
            double y=feet.y+.025+u*length;
            double radius=(.39+.17*smooth(0,.22,u)+.068*Math.sin(Math.PI*u)
                          +.026*Math.sin(flow))*(1-Math.pow(u,4.2));
            double flutter=.15+.85*Math.sin(Math.PI*u);
            double twist=.62*Math.sin(flow*.64)+u*1.8;
            double inv=1/Math.max(.01,Math.hypot(cx,cz));
            for(int i=0;i<sides;i++) {
                double angle=i*Math.TAU/sides, x=Math.cos(angle),z=Math.sin(angle);
                double wave=.55*Math.sin(3*angle+twist+flow*.74)
                    +.30*Math.sin(5*angle-flow+twist)+.15*Math.cos(8*angle+flow*1.25);
                double r=radius*(1+.19*flutter*wave);
                v[base+i]=new Vec3(cx+r*x,y,cz+r*z);
                double facing=-(x*cx+z*cz)*inv;
                double rim=1-smooth(.06,.72,Math.abs(facing));
                double streak=.5+.5*Math.sin(4*angle+flow+1.7*wave+twist);
                double heat=Math.clamp(.77-.62*u+.27*wave+.26*streak+.08*rim,0,1);
                int rgb=heat<.40?mix(ruby,orange,heat/.40):
                    heat<.76?mix(orange,gold,(heat-.40)/.36):mix(gold,white,(heat-.76)/.24);
                double window=smooth(.18,.85,facing)*smooth(.08,.43,u)*(1-smooth(.72,.88,u));
                double opacity=(.33+.36*rim+.20*streak+.10*wave)*(1-.87*window)
                        *smooth(0,.085,u)*(1-smooth(.85,1,u));
                rgba[base+i]=EffectMesh.tint(rgb,opacity);
            }
            if(row==0)continue;
            int p=sides-base;
            for(int i=0;i<sides;i++) {
                int j=(i+1)%sides;
                mesh.quad4(v[p+i],v[base+i],v[base+j],v[p+j],
                           rgba[p+i],rgba[base+i],rgba[base+j],rgba[p+j]);
            }
        }
    }
}