package ru.veylance.client.gui;

import java.util.Random;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.veylance.client.gui.TargetEffectRenderer.Mesh;
import ru.veylance.client.gui.TargetEffectRenderer.Params;

/** Native mesh adapter for Recoin EspN's attached petals and flowers. */
final class ImportedFlowerParticles {
    private final Particle[] particles = new Particle[47];
    private long lastFrame;
    private float elapsed;
    private final boolean rose;

    ImportedFlowerParticles(boolean rose) {
        this.rose=rose;
        Random random=new Random();
        for(int index=0;index<particles.length;index++) {
            Particle p=new Particle();
            p.flower=index>=42;
            p.angle=random.nextFloat()*(float)(Math.PI*2);
            p.height=index/47F+random.nextFloat()*.05F;
            p.orbitSpeed=(1+random.nextFloat()*.9F)*(p.flower?.6F:1);
            p.fallSpeed=.07F+random.nextFloat()*.06F;
            p.radius=p.flower?1.25F+random.nextFloat()*.15F:.95F+random.nextFloat()*.3F;
            p.phase=random.nextFloat()*(float)(Math.PI*2);
            p.size=p.flower?.24F+random.nextFloat()*.06F:.11F+random.nextFloat()*.06F;
            p.yaw=random.nextFloat()*360;
            p.pitch=random.nextFloat()*360;
            p.yawSpeed=(random.nextFloat()-.5F)*(p.flower?90:420);
            p.pitchSpeed=(random.nextFloat()-.5F)*(p.flower?60:360);
            p.tint=random.nextFloat();
            particles[index]=p;
        }
    }

    record Frame(Mesh petals,Mesh flowers,Mesh glow) {}

    Frame extract(Params target) {
        long now=System.nanoTime();
        float dt=lastFrame==0?.016F:Math.clamp((now-lastFrame)/1e9F,.001F,.05F);
        if(lastFrame!=0 && now-lastFrame>500_000_000L) {
            for(Particle p:particles)p.appear=0;
        }
        lastFrame=now;
        elapsed+=dt;
        Mesh petals=new Mesh(),flowers=new Mesh(),glow=new Mesh();
        for(Particle p:particles) {
            p.angle+=p.orbitSpeed*dt;
            p.height-=p.fallSpeed*dt;
            if(p.height<0) { p.height++;p.appear=0; }
            p.appear=Math.min(1,p.appear+dt*1.8F);
            float fade=Math.clamp(Math.min(p.height/.08F,(1-p.height)/.08F),0,1);
            float radius=target.markerWidth()*.62F*p.radius*(1+.1F*(float)Math.sin(elapsed*1.7F+p.phase));
            Vector3f center=new Vector3f(target.markerX()+(float)Math.cos(p.angle)*radius,
                target.markerY()+.1F+p.height*target.markerHeight()*1.05F+(float)Math.sin(elapsed*2.3F+p.phase)*.05F,
                target.markerZ()+(float)Math.sin(p.angle)*radius);
            p.yaw+=p.yawSpeed*dt;p.pitch+=p.pitchSpeed*dt;
            Quaternionf rotation=new Quaternionf().rotateY((float)Math.toRadians(p.yaw))
                .rotateX((float)Math.toRadians(p.pitch)).rotateZ((float)Math.sin(elapsed*2+p.phase)*.6F);
            float size=p.size*target.scale();
            Vector3f right,up;
            // Keep the detailed flower face readable; petals still tumble independently.
            if(p.flower) {
                float roll=(float)Math.toRadians(p.yaw*.18F);
                float tilt=.8F+.2F*(float)Math.cos(Math.toRadians(p.pitch));
                right=new Vector3f(target.right()).mul((float)Math.cos(roll))
                    .add(new Vector3f(target.up()).mul((float)Math.sin(roll))).mul(size*.5F);
                up=new Vector3f(target.up()).mul((float)Math.cos(roll))
                    .sub(new Vector3f(target.right()).mul((float)Math.sin(roll))).mul(size*.5F*tilt);
            } else {
                right=new Vector3f(size*.5F,0,0).rotate(rotation);
                up=new Vector3f(0,size*.55F,0).rotate(rotation);
            }
            float alpha=p.appear*fade*target.alpha();
            int rgb=p.flower?0xFFFFFF:mix(0xFFFFFF,rose?-1522998:-11551,p.tint);
            quad(p.flower?flowers:petals,center,right,up,color(rgb,alpha));
            Mesh.writeValue603(glow,center.x,center.y,center.z,size*1.3F,target.right(),target.up(),
                color(rose?-54710:-24892,alpha*(p.flower?.1F:.035F)));
        }
        return new Frame(petals,flowers,glow);
    }

    private static void quad(Mesh mesh,Vector3f c,Vector3f r,Vector3f u,int color) {
        Vector3f a=new Vector3f(c).sub(r).sub(u),b=new Vector3f(c).add(r).sub(u);
        Vector3f d=new Vector3f(c).sub(r).add(u),e=new Vector3f(c).add(r).add(u);
        Mesh.writeValue604(mesh,a.x,a.y,a.z,0,1,color);
        Mesh.writeValue604(mesh,b.x,b.y,b.z,1,1,color);
        Mesh.writeValue604(mesh,e.x,e.y,e.z,1,0,color);
        Mesh.writeValue604(mesh,d.x,d.y,d.z,0,0,color);
    }
    private static int color(int rgb,float alpha) { return Math.round(Math.clamp(alpha,0,1)*255)<<24|rgb&0xFFFFFF; }
    private static int mix(int a,int b,float t) {
        int r=Math.round(((a>>16)&255)+(((b>>16)&255)-((a>>16)&255))*t);
        int g=Math.round(((a>>8)&255)+(((b>>8)&255)-((a>>8)&255))*t);
        int blue=Math.round((a&255)+((b&255)-(a&255))*t);
        return r<<16|g<<8|blue;
    }
    private static final class Particle {
        boolean flower;
        float angle,height,orbitSpeed,fallSpeed,radius,phase,size,yaw,pitch,yawSpeed,pitchSpeed,tint,appear;
    }
}
