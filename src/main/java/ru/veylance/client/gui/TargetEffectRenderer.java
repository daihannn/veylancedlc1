package ru.veylance.client.gui;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Snippet;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhases;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer.Submit;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.veylance.client.util.RecordSupport;

public final class TargetEffectRenderer {
    private static final RenderType renderType25;
    private static final RenderType renderType26;
    private static final RenderType renderType27;
    private static final int[][] countArray92;
    private static final Vector3f vector3f30;
    private static RenderPipeline renderPipeline21;
    private static Snippet snippet;
    private static final Map table113;
    private static int count1265;

    private TargetEffectRenderer() {
    }

    public static float compute245(float f, float f2) {
        return f2 * (0.5F - 0.5F * Mth.cos(f * 1.6F));
    }

    public static float compute247(float f) {
        return Mth.sin(f * 1.6F);
    }

    public static float compute246(float f, float f2) {
        return (f * 0.5F + 0.12F) * f2;
    }

    private static final ThreadLocal<Boolean> GUI_PREVIEW=ThreadLocal.withInitial(()->false);
    public static void renderPreview(SubmitNodeCollector collector,PoseStack pose,Params params) {
        GUI_PREVIEW.set(true);
        try { render182(collector,pose,params); }
        finally { GUI_PREVIEW.remove(); }
    }

    public static void render182(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, TargetEffectRenderer.Params params) {
        if ("Lightning".equals(params.mode())) { importedLightning(submitNodeCollector,poseStack,params); return; }
        if ("Cube".equals(params.mode())) { importedCube(submitNodeCollector,poseStack,params); return; }
        if ("Sakura".equals(params.mode()) || "Roses".equals(params.mode())) { importedFlowers(submitNodeCollector,poseStack,params); return; }
        if ("Circle".equals(params.mode())) { importedCircle(submitNodeCollector,poseStack,params); return; }
        if ("Bloom".equals(params.mode())) { importedBloom(submitNodeCollector,poseStack,params); return; }
        if ("Skull".equals(params.mode())) { importedSkull(submitNodeCollector,poseStack,params); return; }
        if ("Crystals".equals(params.mode()) || "Swords".equals(params.mode())) {
            Mesh solid = new Mesh();
            Mesh glow = new Mesh();
            if ("Crystals".equals(params.mode())) importedCrystals(solid, glow, params);
            else importedSwords(solid, glow, params);
            send(submitNodeCollector, poseStack, importedSolidType, solid);
            send(submitNodeCollector, poseStack, "Swords".equals(params.mode())?importedLightningType:renderType27, glow);
            return;
        }

        if (params.image() != null) {
            TargetEffectRenderer.Mesh mesh = new TargetEffectRenderer.Mesh();
            process399(mesh, params);
            send(submitNodeCollector, poseStack, resolveRenderType(params.image()), mesh);
        } else {
            TargetEffectRenderer.Mesh mesh2 = new TargetEffectRenderer.Mesh();
            TargetEffectRenderer.Mesh mesh3 = new TargetEffectRenderer.Mesh();
            TargetEffectRenderer.Mesh mesh4 = new TargetEffectRenderer.Mesh();
            String str = params.mode();
            switch (str) {
                case "Ring":
                    ring(mesh4, params);
                    sparks(mesh4, params);
                    break;
                case "Helix":
                    process398(mesh4, params);
                    break;
                default:
                    for (int i = 0; i < params.cubes().length; i++) {
                        String obj = params.mode();
                        switch (obj) {
                            case "Ghosts":
                                process397(mesh4, params, i);
                                break;
                            case "Cubes":
                                process396(mesh3, mesh4, params, i);
                                break;
                            default:
                                process401(mesh2, mesh4, params, i);
                        }
                    }
            }

            send(submitNodeCollector, poseStack, renderType25, mesh2);
            send(submitNodeCollector, poseStack, renderType26, mesh3);
            send(submitNodeCollector, poseStack, renderType27, mesh4);
        }
    }

    // RenderT Circle: the source 1.75-second vertical sweep and fading curtain.
    private static void importedCircle(SubmitNodeCollector collector, PoseStack pose, Params p) {
        double cycle=((p.time()%1.75)+1.75)%1.75;
        boolean descending=cycle>.875;
        double phase=cycle/.875;
        double progress=descending?phase-1:1-phase;
        double eased=progress<.5?2*progress*progress:1-Math.pow(-2*progress+2,2)/2;
        float height=p.markerHeight()+.02F;
        float y=p.markerY()+height*(float)eased;
        float tail=height*.8F*(float)Math.min(eased,1-eased)*(descending?-1:1);
        float radius=p.markerWidth()*.8F*p.scale();
        Mesh curtain=new Mesh(),rim=new Mesh();
        int base=tint(p,0);
        for(int degrees=0;degrees<360;degrees++) {
            double a=Math.toRadians(degrees), b=Math.toRadians(degrees+1);
            float ax=p.markerX()+(float)Math.cos(a)*radius;
            float az=p.markerZ()+(float)Math.sin(a)*radius;
            float bx=p.markerX()+(float)Math.cos(b)*radius;
            float bz=p.markerZ()+(float)Math.sin(b)*radius;
            Mesh.writeValue604(curtain,ax,y,az,0,0,color(base,p.alpha()*.55F));
            Mesh.writeValue604(curtain,bx,y,bz,1,0,color(base,p.alpha()*.55F));
            Mesh.writeValue604(curtain,bx,y+tail,bz,1,1,color(base,0));
            Mesh.writeValue604(curtain,ax,y+tail,az,0,1,color(base,0));
            importedEdge(rim,new Vector3f(ax,y,az),new Vector3f(bx,y,bz),p,color(base,p.alpha()),.004F*p.scale());
        }
        send(collector,pose,renderType26,curtain);
        send(collector,pose,renderType26,rim);
    }

    private static final ImportedLightningGeometry LIGHTNING=new ImportedLightningGeometry();
    private static void importedLightning(SubmitNodeCollector collector,PoseStack pose,Params p) {
        float[] segments=LIGHTNING.extract(p);
        Mesh mesh=new Mesh();
        float distance=(float)Math.sqrt(p.markerX()*p.markerX()+p.markerY()*p.markerY()+p.markerZ()*p.markerZ());
        float pixel=Math.max(.0002F,distance*.00042F);
        float[] widths={30,20,13,8,4,1.6F};
        float[] opacities={.035F,.06F,.1F,.18F,.75F,1};
        for(int layer=0;layer<widths.length;layer++)for(int offset=0;offset<segments.length;offset+=8) {
            Vector3f a=new Vector3f(segments[offset],segments[offset+1],segments[offset+2]);
            Vector3f b=new Vector3f(segments[offset+3],segments[offset+4],segments[offset+5]);
            Vector3f direction=new Vector3f(b).sub(a);
            if(direction.lengthSquared()<1e-10F)continue;
            Vector3f view=new Vector3f(a).add(b).mul(.5F);
            Vector3f normal=direction.cross(view,new Vector3f());
            if(normal.lengthSquared()<1e-10F)normal.set(p.right());
            float alphaA=segments[offset+6],alphaB=segments[offset+7];
            normal.normalize().mul(pixel*widths[layer]*(.35F+.65F*Math.max(alphaA,alphaB))*.5F);
            int rgb=mix(tint(p,0),0xFFFFFF,layer<4?.15F:layer==4?.35F:.85F);
            Vector3f[] corners={new Vector3f(a).sub(normal),new Vector3f(a).add(normal),new Vector3f(b).add(normal),new Vector3f(b).sub(normal)};
            for(int index=0;index<4;index++) {
                Vector3f v=corners[index];
                Mesh.writeValue604(mesh,v.x,v.y,v.z,0,0,color(rgb,(index<2?alphaA:alphaB)*opacities[layer]));
            }
        }
        send(collector,pose,importedLightningType,mesh);
    }
    private static final RenderType importedLightningType=type("imported_lightning",true,true);
    private static final RenderType importedSolidType=type("imported_solid",false,true);

    private static long cubeTick;
    private static float cubeAngle=1,cubePreviousAngle=1,cubeVelocity=1;
    private static boolean cubeDescending;

    // RenderT Cube uses a rotating textured marker rather than the legacy solid Cubes mode.
    private static void importedCube(SubmitNodeCollector collector,PoseStack pose,Params p) {
        long tick=System.nanoTime()/50_000_000L;
        if(cubeTick==0 || tick-cubeTick>20)cubeTick=tick;
        while(cubeTick<tick) {
            cubePreviousAngle=cubeAngle;
            cubeAngle+=cubeVelocity;
            if(cubeVelocity>25)cubeDescending=true;
            if(cubeVelocity< -25)cubeDescending=false;
            cubeVelocity+=cubeDescending?-.5F:.5F;
            cubeTick++;
        }
        float partial=(System.nanoTime()%50_000_000L)/50_000_000F;
        float angle=(float)Math.toRadians(cubePreviousAngle+(cubeAngle-cubePreviousAngle)*partial);
        Vector3f right=new Vector3f(p.right()).mul((float)Math.cos(angle)).add(new Vector3f(p.up()).mul((float)Math.sin(angle)));
        Vector3f up=new Vector3f(p.up()).mul((float)Math.cos(angle)).sub(new Vector3f(p.right()).mul((float)Math.sin(angle)));
        float appearance=1-p.alpha();
        float halfSize=.6F*(1+appearance*appearance*.35F)*(1-p.hurt()/3)*p.scale();
        Vector3f center=new Vector3f(p.markerX(),p.markerY()+p.markerHeight()*.5F,p.markerZ());
        Vector3f[] vertices={new Vector3f(center).sub(new Vector3f(right).mul(halfSize)).add(new Vector3f(up).mul(halfSize)),
            new Vector3f(center).sub(new Vector3f(right).mul(halfSize)).sub(new Vector3f(up).mul(halfSize)),
            new Vector3f(center).add(new Vector3f(right).mul(halfSize)).sub(new Vector3f(up).mul(halfSize)),
            new Vector3f(center).add(new Vector3f(right).mul(halfSize)).add(new Vector3f(up).mul(halfSize))};
        float[][] uv={{0,0},{0,1},{1,1},{1,0}};
        float[] phases={.25F,0,.5F,.75F};
        Mesh mesh=new Mesh();
        for(int layer=0;layer<3;layer++)for(int corner=0;corner<4;corner++) {
            Vector3f v=vertices[corner];
            int rgb=mix(tint(p,phases[corner]),0xFFFFFF,Math.clamp(p.hurt()*.65F,0,1));
            Mesh.writeValue604(mesh,v.x,v.y,v.z,uv[corner][0],uv[corner][1],color(rgb,p.alpha()*(layer<2?.34F:1)));
        }
        send(collector,pose,resolveRenderType(id("textures/imported/recoin/targetesp/cube.png")),mesh);
    }

    private static final ImportedFlowerParticles SAKURA=new ImportedFlowerParticles(false);
    private static final ImportedFlowerParticles ROSES=new ImportedFlowerParticles(true);
    private static final ImportedFlowerParticles PREVIEW_SAKURA=new ImportedFlowerParticles(false);
    private static final ImportedFlowerParticles PREVIEW_ROSES=new ImportedFlowerParticles(true);
    private static void importedFlowers(SubmitNodeCollector collector,PoseStack pose,Params p) {
        boolean rose="Roses".equals(p.mode());
        ImportedFlowerParticles particles=GUI_PREVIEW.get()?(rose?PREVIEW_ROSES:PREVIEW_SAKURA):(rose?ROSES:SAKURA);
        ImportedFlowerParticles.Frame frame=particles.extract(p);
        String prefix="textures/imported/recoin/targetesp/";
        send(collector,pose,bloomRenderType(),frame.glow());
        send(collector,pose,flowerRenderType(id(prefix+(rose?"fx_rose_petal.png":"sakura_petal.png"))),frame.petals());
        send(collector,pose,flowerRenderType(id(prefix+(rose?"fx_rose.png":"sakura_flower.png"))),frame.flowers());
    }

    private record BloomParticle(float height,float radius,float angle,float orbitSpeed,float verticalSpeed,
        float pulseSpeed,float pulsePhase,float spinSpeed,float spin,float sizeFactor,float radialFrequency,float radialAmplitude) {}
    private static final BloomParticle[] IMPORTED_BLOOM = createImportedBloom();
    private static BloomParticle[] createImportedBloom() {
        BloomParticle[] particles=new BloomParticle[64];
        for(int index=0;index<64;index++) {
            java.util.Random random=new java.util.Random(index*2654435761L+987654321L);
            particles[index]=new BloomParticle(index/64F+(random.nextFloat()-.5F)*.06F,
                .45F+random.nextFloat()*.55F,random.nextFloat()*(float)(Math.PI*2),
                (index%2==0?1F:-1F)*(.8F+random.nextFloat()*1.2F),.25F+random.nextFloat()*.45F,
                2F+random.nextFloat()*3.5F,random.nextFloat()*(float)(Math.PI*2),
                (random.nextFloat()-.5F)*90F,random.nextFloat()*360F,.75F+random.nextFloat()*.5F,
                1.2F+random.nextFloat()*2F,.04F+random.nextFloat()*.09F);
        }
        return particles;
    }
    // Recoin EspA's seeded particles, orbit, vertical fade and two-layer bloom.
    private static void importedBloom(SubmitNodeCollector collector,PoseStack pose,Params p) {
        Mesh mesh=new Mesh();
        for(int index=0;index<Math.clamp(p.particleCount(),1,64);index++) {
            BloomParticle particle=IMPORTED_BLOOM[index];
            float height=(particle.height()+p.time()*particle.verticalSpeed()*.22F)%1.15F;
            float fade=height<.12F?height/.12F:height>.92F?Math.max(0,(1.15F-height)/.23F):1;
            double angle=particle.angle()+p.time()*particle.orbitSpeed()+Math.sin(p.time()*particle.radialFrequency()+particle.pulsePhase())*.35;
            double radius=p.markerWidth()*.65*particle.radius()+Math.sin(p.time()*particle.radialFrequency()*1.4+particle.pulsePhase())*particle.radialAmplitude();
            float x=p.markerX()+(float)Math.cos(angle)*(float)radius*p.scale();
            float y=p.markerY()+height*p.markerHeight();
            float z=p.markerZ()+(float)Math.sin(angle)*(float)radius*p.scale();
            float pulse=.78F+.32F*(float)Math.sin(p.time()*particle.pulseSpeed()+particle.pulsePhase());
            float size=.2F*particle.sizeFactor()*pulse*p.alpha()*p.scale();
            float alpha=p.alpha()*fade*(.6F+.4F*(float)Math.cos(p.time()*particle.pulseSpeed()+particle.pulsePhase()));
            float spin=(float)Math.toRadians(particle.spin()+p.time()*particle.spinSpeed());
            Vector3f right=new Vector3f(p.right()).mul((float)Math.cos(spin)).add(new Vector3f(p.up()).mul((float)Math.sin(spin)));
            Vector3f upVector=new Vector3f(p.up()).mul((float)Math.cos(spin)).sub(new Vector3f(p.right()).mul((float)Math.sin(spin)));
            int base=tint(p,index/64F);
            Mesh.writeValue603(mesh,x,y,z,size*.775F,right,upVector,color(base,alpha*.55F));
            Mesh.writeValue603(mesh,x,y,z,size*.5F,right,upVector,color(base,alpha*.9F));
        }
        send(collector,pose,bloomRenderType(),mesh);
    }
    // RenderT skull fill/outline layers, including the three source health variants.
    private static void importedSkull(SubmitNodeCollector collector,PoseStack pose,Params p) {
        int variant=p.health()<8?2:p.health()<13?1:0;
        float pulse=1F+.035F*(float)Math.sin(p.time()*1000/320);
        float size=.44F*pulse*p.scale();
        float y=p.markerY()+p.markerHeight()*.55F;
        int base=tint(p,0);
        Mesh fill=new Mesh(),line=new Mesh();
        Mesh.writeValue603(fill,p.markerX(),y,p.markerZ(),size,p.right(),p.up(),color(base,.3F*p.alpha()));
        Mesh.writeValue603(line,p.markerX(),y,p.markerZ(),size,p.right(),p.up(),color(mix(base,0xFFFFFF,.22F),.92F*p.alpha()));
        send(collector,pose,resolveRenderType(id("textures/imported/recoin/targetesp/skull_"+variant+"_fill.png")),fill);
        send(collector,pose,resolveRenderType(id("textures/imported/recoin/targetesp/skull_"+variant+"_line.png")),line);
    }

    // Adapted from Recoin EspE: 18 inward-facing octahedra, source face weights and orbit.
    private static void importedCrystals(Mesh solid, Mesh glow, Params p) {
        Vector3f[] vertices = {new Vector3f(0,1.5F,0),new Vector3f(0,-1.5F,0),
            new Vector3f(1,0,0),new Vector3f(-1,0,0),new Vector3f(0,0,1),new Vector3f(0,0,-1)};
        int[][] faces={{0,4,2},{0,3,4},{0,5,3},{0,2,5},{1,2,4},{1,4,3},{1,3,5},{1,5,2}};
        float[] weights={1F,.8F,.6F,.9F,.7F,.5F,.4F,.6F};
        float radius=p.markerWidth()*1.5F*(1.25F-.5F*p.alpha())*p.scale();
        for(int degrees=0;degrees<360;degrees+=20) {
            double angle=Math.toRadians(degrees+p.time()*120F);
            Vector3f center=new Vector3f(p.markerX()+(float)Math.sin(angle)*radius,
                p.markerY()+.1F+p.markerHeight()*(float)Math.abs(Math.sin(degrees)),
                p.markerZ()+(float)Math.cos(angle)*radius);
            Vector3f inward=new Vector3f(p.markerX(),p.markerY()+p.markerHeight()/2,p.markerZ()).sub(center).normalize();
            Quaternionf rotation=new Quaternionf().rotationTo(new Vector3f(0,1,0),inward);
            Vector3f[] transformed=new Vector3f[6];
            for(int index=0;index<6;index++) transformed[index]=new Vector3f(vertices[index]).mul(.1F*p.scale()).rotate(rotation).add(center);
            int base=tint(p,degrees/360F);
            for(int face=0;face<faces.length;face++) {
                int[] indices=faces[face];
                Vector3f a=transformed[indices[0]],b=transformed[indices[1]],c=transformed[indices[2]];
                Mesh.writeValue605(solid,a,b,c,c,color(computeIndex177(base,weights[face]),p.alpha()));
            }
            Mesh.writeValue603(glow,center.x,center.y,center.z,.35F*p.alpha()*p.scale()*p.glow(),p.right(),p.up(),color(base,p.alpha()*.18F));
            Mesh.writeValue603(glow,center.x,center.y,center.z,.7F*p.alpha()*p.scale()*p.glow(),p.right(),p.up(),color(base,p.alpha()*.06F));
        }
    }

    // Adapted from Recoin EspR with the original EspQ sword mesh, not a billboard substitute.
    private static void importedSwords(Mesh solid, Mesh glow, Params p) {
        float radius=p.markerWidth()*.5F+.2F;
        for(int sword=0;sword<7;sword++) {
            double angle=p.time()*2.1+Math.PI*2*sword/7;
            float orbit=radius+(float)Math.sin(p.time()*3+sword*.7)*.025F;
            Vector3f center=new Vector3f(p.markerX()+(float)Math.cos(angle)*orbit,
                p.markerY()+p.markerHeight()/1.4F-.06F+(float)Math.sin(p.time()*5+sword*.65)*.032F,
                p.markerZ()+(float)Math.sin(angle)*orbit);
            float yaw=(float)-Math.atan2(Math.cos(angle),-Math.sin(angle));
            float tilt=(float)Math.toRadians(Math.sin(p.time()*4+sword)*2.5);
            float scale=.12F*(1+(float)Math.sin(p.time()*4)*.025F)*(.78F+.22F*p.alpha())*p.scale();
            Quaternionf rotation=new Quaternionf().rotationY(yaw).rotateX(-(float)Math.PI/2).rotateZ(tilt);
            Vector3f[] points=new Vector3f[ImportedSwordMesh.a.length/3];
            for(int index=0;index<points.length;index++) {
                int offset=index*3;
                points[index]=new Vector3f(ImportedSwordMesh.a[offset],-ImportedSwordMesh.a[offset+1],ImportedSwordMesh.a[offset+2]).mul(scale).rotate(rotation).add(center);
            }
            int base=tint(p,sword/7F);
            for(int index=0;index+2<ImportedSwordMesh.b.length;index+=3) {
                Vector3f a=points[ImportedSwordMesh.b[index]],b=points[ImportedSwordMesh.b[index+1]],c=points[ImportedSwordMesh.b[index+2]];
                Mesh.writeValue605(solid,a,b,c,c,color(base,p.alpha()*.5F));
            }
            for(int index=0;index+1<ImportedSwordMesh.c.length;index+=2) {
                importedEdge(glow,points[ImportedSwordMesh.c[index]],points[ImportedSwordMesh.c[index+1]],p,color(0xFFFFFF,p.alpha()*.8F),.003F*p.scale());
            }
        }
    }
    private static void importedEdge(Mesh mesh,Vector3f a,Vector3f b,Params p,int color,float thickness) {
        Vector3f direction=new Vector3f(b).sub(a);
        Vector3f normal=new Vector3f(direction).cross(p.up());
        if(normal.lengthSquared()<.000001F)normal.set(p.right());
        normal.normalize().mul(thickness);
        Mesh.writeValue605(mesh,new Vector3f(a).sub(normal),new Vector3f(a).add(normal),new Vector3f(b).add(normal),new Vector3f(b).sub(normal),color);
    }

    private static float share(TargetEffectRenderer.Params params, int i) {
        return (float)i / Math.max(1, params.cubes().length);
    }

    private static Quaternionf spin(TargetEffectRenderer.Params params, int i) {
        return new Quaternionf().rotationYXZ(params.time() * 2.1F + i, params.time() * 1.6F + i * 0.7F, params.time() * 1.2F + i * 1.3F);
    }

    private static void process402(
        TargetEffectRenderer.Mesh mesh, TargetEffectRenderer.Params params, TargetEffectRenderer.Cube cube, int i, int i2, float f, float f2
    ) {
        float obj = share(params, i);
        int i3 = cube.tail().length / 3;

        for (int i4 = 0; i4 < Math.min(i2, i3); i4++) {
            float obj2 = (i4 + 1.0F) / i2;
            float f3 = (1.0F - obj2) * (1.0F - obj2 * 0.5F);
            TargetEffectRenderer.Mesh.writeValue603(
                mesh,
                cube.tail()[i4 * 3],
                cube.tail()[i4 * 3 + 1],
                cube.tail()[i4 * 3 + 2],
                f * (1.0F - 0.65F * obj2) * params.glow(),
                params.right(),
                params.up(),
                color(tint(params, obj), Math.min(1.0F, params.alpha() * f2 * (0.1F + 0.9F * f3)))
            );
        }
    }

    private static void process401(TargetEffectRenderer.Mesh mesh, TargetEffectRenderer.Mesh mesh2, TargetEffectRenderer.Params params, int i) {
        TargetEffectRenderer.Cube obj = params.cubes()[i];
        float f = 0.085F * params.scale();
        float f2 = share(params, i);
        apply31(mesh, obj.x(), obj.y(), obj.z(), f, spin(params, i), tint(params, f2), params.alpha() * 0.9F, 0.45F);
        float f3 = 0.88F + 0.12F * Mth.sin(params.time() * 4.0F + i * 1.9F);
        TargetEffectRenderer.Mesh.writeValue603(
            mesh2, obj.x(), obj.y(), obj.z(), 0.2F * params.glow(), params.right(), params.up(), color(mix(tint(params, f2), 16777215, 0.4F), params.alpha() * 0.6F)
        );
        TargetEffectRenderer.Mesh.writeValue603(
            mesh2, obj.x(), obj.y(), obj.z(), 0.5F * params.glow() * f3, params.right(), params.up(), color(tint(params, f2), params.alpha() * 0.5F)
        );
        process402(mesh2, params, obj, i, 16, 0.24F, 0.55F);
    }

    private static void process397(TargetEffectRenderer.Mesh mesh, TargetEffectRenderer.Params params, int i) {
        TargetEffectRenderer.Cube obj = params.cubes()[i];
        float f = share(params, i);
        float f2 = 0.85F + 0.15F * Mth.sin(params.time() * 3.2F + i * 2.3F);
        TargetEffectRenderer.Mesh.writeValue603(
            mesh, obj.x(), obj.y(), obj.z(), 0.62F * params.glow() * f2, params.right(), params.up(), color(tint(params, f), params.alpha() * 0.5F)
        );
        TargetEffectRenderer.Mesh.writeValue603(
            mesh,
            obj.x(),
            obj.y(),
            obj.z(),
            0.22F * params.glow(),
            params.right(),
            params.up(),
            color(mix(tint(params, f), 16777215, 0.55F), params.alpha() * 0.75F)
        );
        process402(mesh, params, obj, i, 16, 0.3F, 0.5F);
    }

    private static void process396(TargetEffectRenderer.Mesh mesh, TargetEffectRenderer.Mesh mesh2, TargetEffectRenderer.Params params, int i) {
        TargetEffectRenderer.Cube obj = params.cubes()[i];
        float f = share(params, i);
        float f2 = 1.0F + 0.07F * Mth.sin(params.time() * 3.4F + i * 1.7F);
        float f3 = 0.26F * params.scale() * f2;
        Quaternionf quaternionf = new Quaternionf().rotationYXZ(params.time() * 0.9F + i, params.time() * 0.7F + i * 0.6F, params.time() * 0.5F);
        Quaternionf quaternionf2 = new Quaternionf().rotationYXZ(-params.time() * 1.7F + i, -params.time() * 1.3F, params.time() * 0.9F + i);
        int i2 = tint(params, f);
        process400(mesh, obj.x(), obj.y(), obj.z(), f3, quaternionf, i2, params.alpha() * 0.62F);
        process400(mesh, obj.x(), obj.y(), obj.z(), f3 * 0.5F, quaternionf2, mix(i2, 16777215, 0.4F), params.alpha() * 0.85F);
        TargetEffectRenderer.Mesh.writeValue603(
            mesh2, obj.x(), obj.y(), obj.z(), 0.3F * params.glow(), params.right(), params.up(), color(mix(i2, 16777215, 0.6F), params.alpha() * 0.9F)
        );
        TargetEffectRenderer.Mesh.writeValue603(
            mesh2, obj.x(), obj.y(), obj.z(), 0.75F * params.glow() * f2, params.right(), params.up(), color(i2, params.alpha() * 0.45F)
        );
        TargetEffectRenderer.Mesh.writeValue603(
            mesh2, obj.x(), obj.y(), obj.z(), 1.25F * params.glow(), params.right(), params.up(), color(i2, params.alpha() * 0.16F)
        );
        process402(mesh2, params, obj, i, 12, 0.3F, 0.55F);
    }

    private static void ring(TargetEffectRenderer.Mesh mesh, TargetEffectRenderer.Params params) {
        float obj = params.markerHeight();
        float f = params.markerY() + compute245(params.time(), obj);
        float f2 = compute247(params.time());
        float f3 = compute246(params.markerWidth(), params.scale());
        float f4 = (0.028F + 0.022F * params.glow()) * params.scale();
        float f5 = -Math.signum(f2) * obj * 0.14F * f2 * f2;
        float f6 = params.markerX();
        float f7 = params.markerZ();

        for (int i = 0; i < 64; i++) {
            float obj2 = i / 64.0F;
            float f8 = (i + 1) / 64.0F;
            float f9 = obj2 * (float) (Math.PI * 2);
            float f10 = f8 * (float) (Math.PI * 2);
            float f11 = Mth.cos(f9);
            float f12 = Mth.sin(f9);
            float f13 = Mth.cos(f10);
            float f14 = Mth.sin(f10);
            int i2 = computeIndex176(params, obj2);
            int i3 = computeIndex176(params, f8);
            float f15 = f3 - f4;
            float f16 = f3 + f4;
            int i4 = color(i2, params.alpha() * 0.85F);
            int i5 = color(i3, params.alpha() * 0.85F);
            TargetEffectRenderer.Mesh.writeValue604(mesh, f6 + f11 * f15, f, f7 + f12 * f15, 0.5F, 0.0F, i4);
            TargetEffectRenderer.Mesh.writeValue604(mesh, f6 + f11 * f16, f, f7 + f12 * f16, 0.5F, 1.0F, i4);
            TargetEffectRenderer.Mesh.writeValue604(mesh, f6 + f13 * f16, f, f7 + f14 * f16, 0.5F, 1.0F, i5);
            TargetEffectRenderer.Mesh.writeValue604(mesh, f6 + f13 * f15, f, f7 + f14 * f15, 0.5F, 0.0F, i5);
            float f17 = f4 * 0.4F;
            int i6 = color(mix(i2, 16777215, 0.55F), params.alpha() * 0.75F);
            int i7 = color(mix(i3, 16777215, 0.55F), params.alpha() * 0.75F);
            TargetEffectRenderer.Mesh.writeValue604(mesh, f6 + f11 * (f3 - f17), f, f7 + f12 * (f3 - f17), 0.5F, 0.0F, i6);
            TargetEffectRenderer.Mesh.writeValue604(mesh, f6 + f11 * (f3 + f17), f, f7 + f12 * (f3 + f17), 0.5F, 1.0F, i6);
            TargetEffectRenderer.Mesh.writeValue604(mesh, f6 + f13 * (f3 + f17), f, f7 + f14 * (f3 + f17), 0.5F, 1.0F, i7);
            TargetEffectRenderer.Mesh.writeValue604(mesh, f6 + f13 * (f3 - f17), f, f7 + f14 * (f3 - f17), 0.5F, 0.0F, i7);
            if (Math.abs(f5) > 0.01F) {
                float obj3 = f + f5;
                int i8 = color(i2, params.alpha() * 0.22F);
                int i9 = color(i3, params.alpha() * 0.22F);
                TargetEffectRenderer.Mesh.writeValue604(mesh, f6 + f11 * f3, f, f7 + f12 * f3, 0.5F, 0.5F, i8);
                TargetEffectRenderer.Mesh.writeValue604(mesh, f6 + f11 * f3, obj3, f7 + f12 * f3, 0.5F, 1.0F, i8);
                TargetEffectRenderer.Mesh.writeValue604(mesh, f6 + f13 * f3, obj3, f7 + f14 * f3, 0.5F, 1.0F, i9);
                TargetEffectRenderer.Mesh.writeValue604(mesh, f6 + f13 * f3, f, f7 + f14 * f3, 0.5F, 0.5F, i9);
            }
        }
    }

    private static void sparks(TargetEffectRenderer.Mesh mesh, TargetEffectRenderer.Params params) {
        float[] obj = params.sparks();
        if (obj != null) {
            for (int i = 0; i + 4 < obj.length; i += 5) {
                float obj2 = obj[i + 3];
                if (!(obj2 <= 0.0F)) {
                    int obj3 = computeIndex176(params, obj[i + 4]);
                    float f = 0.045F * params.scale() * (0.4F + 0.6F * obj2) * (0.7F + 0.3F * params.glow());
                    TargetEffectRenderer.Mesh.writeValue603(
                        mesh, obj[i], obj[i + 1], obj[i + 2], f * 2.2F, params.right(), params.up(), color(obj3, params.alpha() * 0.35F * obj2)
                    );
                    TargetEffectRenderer.Mesh.writeValue603(
                        mesh,
                        obj[i],
                        obj[i + 1],
                        obj[i + 2],
                        f,
                        params.right(),
                        params.up(),
                        color(mix(obj3, 16777215, 0.5F), params.alpha() * 0.8F * obj2)
                    );
                }
            }
        }
    }

    private static void process398(TargetEffectRenderer.Mesh mesh, TargetEffectRenderer.Params params) {
        float obj = (params.markerWidth() * 0.5F + 0.22F) * params.scale();

        for (int i = 0; i < 2; i++) {
            for (int i2 = 0; i2 < 28; i2++) {
                float obj2 = i2 / 27.0F;
                float f = params.time() * 2.2F + obj2 * (float) (Math.PI * 2) * 1.25F + i * (float) Math.PI;
                float f2 = params.markerX() + Mth.cos(f) * obj;
                float f3 = params.markerZ() + Mth.sin(f) * obj;
                float f4 = params.markerY() + obj2 * params.markerHeight();
                float f5 = 0.5F + 0.5F * Mth.sin(params.time() * 3.0F - obj2 * 8.0F + i * (float) Math.PI);
                int i3 = computeIndex176(params, obj2 * 0.5F + i * 0.5F);
                TargetEffectRenderer.Mesh.writeValue603(
                    mesh,
                    f2,
                    f4,
                    f3,
                    0.13F * params.glow() * params.scale() * (0.7F + 0.5F * f5),
                    params.right(),
                    params.up(),
                    color(i3, params.alpha() * (0.25F + 0.55F * f5))
                );
                if (f5 > 0.6F) {
                    TargetEffectRenderer.Mesh.writeValue603(
                        mesh,
                        f2,
                        f4,
                        f3,
                        0.05F * params.glow() * params.scale(),
                        params.right(),
                        params.up(),
                        color(mix(i3, 16777215, 0.6F), params.alpha() * (f5 - 0.6F) * 2.0F)
                    );
                }
            }
        }
    }

    private static void process399(TargetEffectRenderer.Mesh mesh, TargetEffectRenderer.Params params) {
        float obj = params.markerX();
        float f = params.markerY() + params.markerHeight() * 0.5F;
        float f2 = params.markerZ();
        float f3 = Math.max(params.markerHeight(), params.markerWidth()) * 0.45F * params.scale() * (1.0F - 0.12F * Math.min(1.0F, params.hurt()));
        float f4 = params.time() * 1.2F;
        float f5 = Mth.cos(f4);
        float f6 = Mth.sin(f4);
        Vector3f vector3f = new Vector3f(params.right()).mul(f5).add(new Vector3f(params.up()).mul(f6)).mul(f3);
        Vector3f vector3f2 = new Vector3f(params.up()).mul(f5).sub(new Vector3f(params.right()).mul(f6)).mul(f3);
        int i = params.tintImage() ? tint(params, 0.0F) : 16777215;
        if (params.hurt() > 0.0F) {
            i = mix(i, 16726586, Math.min(1.0F, params.hurt()) * 0.7F);
        }

        int obj2 = color(i, params.alpha());
        TargetEffectRenderer.Mesh.writeValue604(mesh, obj - vector3f.x + vector3f2.x, f - vector3f.y + vector3f2.y, f2 - vector3f.z + vector3f2.z, 0.0F, 0.0F, obj2);
        TargetEffectRenderer.Mesh.writeValue604(mesh, obj - vector3f.x - vector3f2.x, f - vector3f.y - vector3f2.y, f2 - vector3f.z - vector3f2.z, 0.0F, 1.0F, obj2);
        TargetEffectRenderer.Mesh.writeValue604(mesh, obj + vector3f.x - vector3f2.x, f + vector3f.y - vector3f2.y, f2 + vector3f.z - vector3f2.z, 1.0F, 1.0F, obj2);
        TargetEffectRenderer.Mesh.writeValue604(mesh, obj + vector3f.x + vector3f2.x, f + vector3f.y + vector3f2.y, f2 + vector3f.z + vector3f2.z, 1.0F, 0.0F, obj2);
    }

    private static int computeIndex176(TargetEffectRenderer.Params params, float f) {
        return !params.rainbow() ? tint(params, f) : Mth.hsvToRgb(Mth.frac(params.time() * 0.12F + f), 0.75F, 1.0F) & 16777215;
    }

    private static void box(TargetEffectRenderer.Mesh mesh, float f, float f2, float f3, float f4, float f5, float f6, Quaternionf quaternionf, int i) {
        Vector3f[] obj = new Vector3f[8];

        for (int i2 = 0; i2 < 8; i2++) {
            float obj2 = i2 != 1 && i2 != 2 && i2 != 5 && i2 != 6 ? -f4 : f4;
            float f7 = i2 != 2 && i2 != 3 && i2 != 6 && i2 != 7 ? -f5 : f5;
            float f8 = i2 >= 4 ? f6 : -f6;
            obj[i2] = new Vector3f(obj2, f7, f8).rotate(quaternionf).add(f, f2, f3);
        }

        for (int[] ints : countArray92) {
            TargetEffectRenderer.Mesh.writeValue605(mesh, obj[ints[0]], obj[ints[1]], obj[ints[2]], obj[ints[3]], i);
        }
    }

    private static void process400(TargetEffectRenderer.Mesh mesh, float f, float f2, float f3, float f4, Quaternionf quaternionf, int i, float f5) {
        apply31(mesh, f, f2, f3, f4, quaternionf, i, f5, 1.0F);
    }

    private static void apply31(TargetEffectRenderer.Mesh mesh, float f, float f2, float f3, float f4, Quaternionf quaternionf, int i, float f5, float f6) {
        Vector3f[] obj = new Vector3f[8];

        for (int i2 = 0; i2 < 8; i2++) {
            float obj2 = i2 != 1 && i2 != 2 && i2 != 5 && i2 != 6 ? -f4 : f4;
            float f7 = i2 != 2 && i2 != 3 && i2 != 6 && i2 != 7 ? -f4 : f4;
            float f8 = i2 >= 4 ? f4 : -f4;
            obj[i2] = new Vector3f(obj2, f7, f8).rotate(quaternionf).add(f, f2, f3);
        }

        float[][] obj3 = new float[][]{
            {0.0F, 0.0F, -1.0F}, {0.0F, 0.0F, 1.0F}, {-1.0F, 0.0F, 0.0F}, {1.0F, 0.0F, 0.0F}, {0.0F, -1.0F, 0.0F}, {0.0F, 1.0F, 0.0F}
        };

        for (int i3 = 0; i3 < 6; i3++) {
            Vector3f obj4 = new Vector3f(obj3[i3][0], obj3[i3][1], obj3[i3][2]).rotate(quaternionf);
            float f9 = 0.38F + 0.82F * Math.max(0.0F, obj4.dot(vector3f30)) + 0.12F * Math.abs(obj4.y);
            f9 = 1.0F + (f9 - 1.0F) * f6;
            int[] ints = countArray92[i3];
            TargetEffectRenderer.Mesh.writeValue605(mesh, obj[ints[0]], obj[ints[1]], obj[ints[2]], obj[ints[3]], color(computeIndex177(i, f9), f5));
        }
    }

    private static int computeIndex177(int i, float f) {
        int obj = Mth.clamp(Math.round((i >> 16 & 0xFF) * f), 0, 255);
        int i2 = Mth.clamp(Math.round((i >> 8 & 0xFF) * f), 0, 255);
        int i3 = Mth.clamp(Math.round((i & 0xFF) * f), 0, 255);
        return obj << 16 | i2 << 8 | i3;
    }

    private static int tint(TargetEffectRenderer.Params params, float f) {
        if (params.rainbow()) {
            return Mth.hsvToRgb(Mth.frac(params.time() * 0.12F + f * 0.55F), 0.75F, 1.0F) & 16777215;
        }

        float obj = 0.5F + 0.5F * Mth.sin(params.time() * 0.9F + f * (float) (Math.PI * 2));
        int i = mix(params.primary(), params.second(), obj);
        return params.hurt() > 0.0F ? mix(i, 16726586, Math.min(1.0F, params.hurt())) : i;
    }

    public static int mix(int i, int i2, float f) {
        float obj = Mth.clamp(f, 0.0F, 1.0F);
        int i3 = Math.round(Mth.lerp(obj, i >> 16 & 0xFF, i2 >> 16 & 0xFF));
        int i4 = Math.round(Mth.lerp(obj, i >> 8 & 0xFF, i2 >> 8 & 0xFF));
        int i5 = Math.round(Mth.lerp(obj, i & 0xFF, i2 & 0xFF));
        return i3 << 16 | i4 << 8 | i5;
    }

    private static int color(int i, float f) {
        return Mth.clamp(Math.round(f * 255.0F), 0, 255) << 24 | i & 16777215;
    }

    private static void send(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, RenderType renderType, TargetEffectRenderer.Mesh mesh) {
        int obj = TargetEffectRenderer.Mesh.readValue973(mesh);
        if (obj >= 4) {
            float[] obj2 = TargetEffectRenderer.Mesh.readValue974(mesh);
            float[] floats = TargetEffectRenderer.Mesh.readValue975(mesh);
            int[] ints = TargetEffectRenderer.Mesh.readValue976(mesh);
            CustomGeometryRenderer customGeometryRenderer = makeCustomGeometryRenderer6(obj, obj2, floats, ints);
            if (!GUI_PREVIEW.get() && !Minecraft.getInstance().options.improvedTransparency().get()) {
                submitNodeCollector.submitCustom(SubmitRenderPhases.AFTER_TERRAIN, new Submit(poseStack.last().copy(), renderType, customGeometryRenderer));
            } else {
                submitNodeCollector.submitCustomGeometry(poseStack, renderType, customGeometryRenderer);
            }
        }
    }

    private static RenderType resolveRenderType(Identifier id) {
        return (RenderType)(table113.computeIfAbsent(id, ((Function)((_p0) -> TargetEffectRenderer.readValue432((Identifier)_p0)))));
    }

    public static void forgetImage(Identifier id) {
        table113.remove(id);
    }

    private static RenderType type(String str, boolean flag, boolean flag2) {
        Builder obj = RenderPipeline.builder()
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader(id("core/target_esp"))
            .withFragmentShader(id("core/target_esp"))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withCull(false);
        if (str.startsWith("imported_")) {
            obj.withShaderDefine("TARGET_FLAT");
        }
        if (flag) {
            obj.withShaderDefine("TARGET_HALO");
        }

        if (flag2) {
            obj.withShaderDefine("TARGET_SOLID");
        }

        Snippet obj2 = obj.buildSnippet();
        BlendFunction blendFunction = flag ? new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE) : BlendFunction.TRANSLUCENT;
        RenderPipeline renderPipeline = RenderPipeline.builder(obj2)
            .withLocation(id("pipeline/" + str))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withColorTargetState(new ColorTargetState(blendFunction))
            .withDepthStencilState(new DepthStencilState(flag ? CompareOp.ALWAYS_PASS : CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();
        Builder builder2 = RenderPipeline.builder(obj2);
        if (flag) {
            builder2.withShaderDefine("OIT_ADDITIVE");
        }

        return RenderType.create(
            "veylance_" + str,
            RenderSetup.builder(renderPipeline).setOitPipelines(OitPipelineSet.builder("veylance_" + str, builder2).build()).sortOnUpload().createRenderSetup()
        );
    }

    private static Identifier id(String str) {
        return Identifier.fromNamespaceAndPath("veylance", str);
    }

    private static RenderType importedBloomType;
    private static RenderType bloomRenderType() {
        if(importedBloomType==null) {
            Snippet base=RenderPipeline.builder()
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS).withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexShader(id("core/target_esp")).withFragmentShader(id("core/target_esp_image"))
                .withVertexBinding(0,DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS).withCull(false).buildSnippet();
            RenderPipeline pipeline=RenderPipeline.builder(base).withLocation(id("pipeline/imported_bloom"))
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA,BlendFactor.ONE)))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false)).build();
            importedBloomType=RenderType.create("veylance_imported_bloom",RenderSetup.builder(pipeline)
                .withTexture("Sampler0",id("textures/imported/recoin/targetesp/bloom.png"),
                    ()->com.mojang.blaze3d.systems.RenderSystem.getSamplerCache().getClampToEdge(com.mojang.renderpearl.api.textures.FilterMode.LINEAR))
                .setOitPipelines(OitPipelineSet.builder("veylance_imported_bloom",RenderPipeline.builder(base).withShaderDefine("OIT_ADDITIVE")).build())
                .createRenderSetup());
        }
        return importedBloomType;
    }

    private static final Map<Identifier,RenderType> FLOWER_TYPES=new HashMap<>();
    private static RenderType flowerRenderType(Identifier texture) {
        return FLOWER_TYPES.computeIfAbsent(texture,key->{
            Snippet base=RenderPipeline.builder()
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexShader(id("core/target_esp"))
                .withFragmentShader(id("core/target_esp_image"))
                .withVertexBinding(0,DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS).withCull(false).buildSnippet();
            String name="veylance_flower_"+count1265++;
            RenderPipeline pipeline=RenderPipeline.builder(base).withLocation(id("pipeline/"+name))
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false)).build();
            return RenderType.create(name,RenderSetup.builder(pipeline)
                .withTexture("Sampler0",key,()->com.mojang.blaze3d.systems.RenderSystem.getSamplerCache()
                    .getClampToEdge(com.mojang.renderpearl.api.textures.FilterMode.LINEAR))
                .sortOnUpload().setOitPipelines(OitPipelineSet.builder(name,RenderPipeline.builder(base)).build()).createRenderSetup());
        });
    }

    private static RenderType lmb_imageType_0(Identifier id2) {
        if (renderPipeline21 == null) {
            snippet = RenderPipeline.builder()
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexShader(id("core/target_esp"))
                .withFragmentShader(id("core/target_esp_image"))
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withCull(false)
                .buildSnippet();
            renderPipeline21 = RenderPipeline.builder(snippet)
                .withLocation(id("pipeline/target_esp_image"))
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                .build();
        }

        String obj = "veylance_target_esp_image_" + count1265++;
        return RenderType.create(
            obj,
            RenderSetup.builder(renderPipeline21)
                .withTexture("Sampler0", id2)
                .setOitPipelines(OitPipelineSet.builder(obj, RenderPipeline.builder(snippet)).build())
                .createRenderSetup()
        );
    }

    private static void lmb_send_0(int i, float[] floats, float[] floats2, int[] ints, Pose pose, VertexConsumer vertexConsumer) {
        for (int i2 = 0; i2 < i; i2++) {
            vertexConsumer.addVertex(pose, floats[i2 * 3], floats[i2 * 3 + 1], floats[i2 * 3 + 2]).setUv(floats2[i2 * 2], floats2[i2 * 2 + 1]).setColor(ints[i2]);
        }
    }

    public static CustomGeometryRenderer makeCustomGeometryRenderer6(int i, float[] floats, float[] floats2, int[] ints) {
        return (_p0, _p1) -> { TargetEffectRenderer.writeValue272(i, floats, floats2, ints, _p0, _p1); };
    }

    public static void writeValue272(int i, float[] floats, float[] floats2, int[] ints, Pose pose, VertexConsumer vertexConsumer) {
        lmb_send_0(i, floats, floats2, ints, pose, vertexConsumer);
    }

    public static RenderType readValue432(Identifier id) {
        return lmb_imageType_0(id);
    }

    static {
        RenderType obj = type("target_esp_fill", false, false);
        renderType25 = obj;
        RenderType renderType = type("target_esp_solid", false, true);
        renderType26 = renderType;
        RenderType renderType2 = type("target_esp_halo", true, false);
        renderType27 = renderType2;
        int[][] ints = new int[6][];
        int[] ints2 = new int[]{0, 3, 2, 1};
        ((Object[])ints)[0] = ints2;
        int[] ints3 = new int[]{4, 5, 6, 7};
        ((Object[])ints)[1] = ints3;
        int[] ints4 = new int[]{0, 4, 7, 3};
        ((Object[])ints)[2] = ints4;
        int[] ints5 = new int[]{1, 2, 6, 5};
        ((Object[])ints)[3] = ints5;
        int[] ints6 = new int[]{0, 1, 5, 4};
        ((Object[])ints)[4] = ints6;
        int[] ints7 = new int[]{3, 7, 6, 2};
        ((Object[])ints)[5] = ints7;
        countArray92 = ints;
        Vector3f vector3f = new Vector3f(0.35F, 0.85F, 0.4F).normalize();
        vector3f30 = vector3f;
        HashMap hashMap = new HashMap();
        table113 = hashMap;
    }

    public record Cube(float x, float y, float z, float[] tail) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, TargetEffectRenderer.Cube.class, "x;y;z;tail", "1:x\n1:y\n1:z\n1:tail");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, TargetEffectRenderer.Cube.class, "x;y;z;tail", "1:x\n1:y\n1:z\n1:tail");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, TargetEffectRenderer.Cube.class, "x;y;z;tail", "1:x\n1:y\n1:z\n1:tail");
        }
    }

    public static final class Mesh {
        private float[] ratioArray186 = new float[3072];
        private float[] ratioArray187 = new float[2048];
        private int[] countArray91 = new int[1024];
        private int count1264;

        private void process408(float f, float f2, float f3, float f4, float f5, int i) {
            if (this.count1264 == this.countArray91.length) {
                this.ratioArray186 = Arrays.copyOf(this.ratioArray186, this.ratioArray186.length * 2);
                this.ratioArray187 = Arrays.copyOf(this.ratioArray187, this.ratioArray187.length * 2);
                this.countArray91 = Arrays.copyOf(this.countArray91, this.countArray91.length * 2);
            }

            this.ratioArray186[this.count1264 * 3] = f;
            this.ratioArray186[this.count1264 * 3 + 1] = f2;
            this.ratioArray186[this.count1264 * 3 + 2] = f3;
            this.ratioArray187[this.count1264 * 2] = f4;
            this.ratioArray187[this.count1264 * 2 + 1] = f5;
            this.countArray91[this.count1264++] = i;
        }

        private void process404(Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3, Vector3f vector3f4, int i) {
            this.process408(vector3f.x, vector3f.y, vector3f.z, 0.0F, 0.0F, i);
            this.process408(vector3f2.x, vector3f2.y, vector3f2.z, 0.0F, 1.0F, i);
            this.process408(vector3f3.x, vector3f3.y, vector3f3.z, 1.0F, 1.0F, i);
            this.process408(vector3f4.x, vector3f4.y, vector3f4.z, 1.0F, 0.0F, i);
        }

        private void process407(Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3, int i) {
            this.process408(vector3f.x, vector3f.y, vector3f.z, 0.5F, 0.0F, i);
            this.process408(vector3f2.x, vector3f2.y, vector3f2.z, 0.0F, 1.0F, i);
            this.process408(vector3f3.x, vector3f3.y, vector3f3.z, 1.0F, 1.0F, i);
            this.process408(vector3f3.x, vector3f3.y, vector3f3.z, 1.0F, 1.0F, i);
        }

        private void process405(
            float f,
            float f2,
            float f3,
            float f4,
            float f5,
            float f6,
            float f7,
            float f8,
            float f9,
            float f10,
            float f11,
            float f12,
            int i
        ) {
            this.process408(f, f2, f3, 0.5F, 0.0F, i);
            this.process408(f4, f5, f6, 0.5F, 1.0F, i);
            this.process408(f7, f8, f9, 0.5F, 1.0F, i);
            this.process408(f10, f11, f12, 0.5F, 0.0F, i);
        }

        private void process406(
            float f,
            float f2,
            float f3,
            float f4,
            float f5,
            float f6,
            float f7,
            float f8,
            float f9,
            float f10,
            float f11,
            float f12,
            int i,
            int i2,
            int i3,
            int i4
        ) {
            this.process408(f, f2, f3, 0.5F, 0.0F, i);
            this.process408(f4, f5, f6, 0.5F, 1.0F, i2);
            this.process408(f7, f8, f9, 0.5F, 1.0F, i3);
            this.process408(f10, f11, f12, 0.5F, 0.0F, i4);
        }

        private void process403(float f, float f2, float f3, float f4, Vector3f vector3f, Vector3f vector3f2, int i) {
            float obj = vector3f.x * f4;
            float f5 = vector3f.y * f4;
            float f6 = vector3f.z * f4;
            float f7 = vector3f2.x * f4;
            float f8 = vector3f2.y * f4;
            float f9 = vector3f2.z * f4;
            this.process408(f - obj - f7, f2 - f5 - f8, f3 - f6 - f9, 0.0F, 0.0F, i);
            this.process408(f - obj + f7, f2 - f5 + f8, f3 - f6 + f9, 0.0F, 1.0F, i);
            this.process408(f + obj + f7, f2 + f5 + f8, f3 + f6 + f9, 1.0F, 1.0F, i);
            this.process408(f + obj - f7, f2 + f5 - f8, f3 + f6 - f9, 1.0F, 0.0F, i);
        }

        public static void writeValue603(
            TargetEffectRenderer.Mesh mesh, float f, float f2, float f3, float f4, Vector3f vector3f, Vector3f vector3f2, int i
        ) {
            mesh.process403(f, f2, f3, f4, vector3f, vector3f2, i);
        }

        public static void writeValue604(TargetEffectRenderer.Mesh mesh, float f, float f2, float f3, float f4, float f5, int i) {
            mesh.process408(f, f2, f3, f4, f5, i);
        }

        public static void writeValue605(TargetEffectRenderer.Mesh mesh, Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3, Vector3f vector3f4, int i) {
            mesh.process404(vector3f, vector3f2, vector3f3, vector3f4, i);
        }

        public static int readValue973(TargetEffectRenderer.Mesh mesh) {
            return mesh.count1264;
        }

        public static float[] readValue974(TargetEffectRenderer.Mesh mesh) {
            return mesh.ratioArray186;
        }

        public static float[] readValue975(TargetEffectRenderer.Mesh mesh) {
            return mesh.ratioArray187;
        }

        public static int[] readValue976(TargetEffectRenderer.Mesh mesh) {
            return mesh.countArray91;
        }
    }

    public record Params(
        String mode,
        float time,
        float alpha,
        float scale,
        float glow,
        int primary,
        int second,
        boolean rainbow,
        float hurt,
        Vector3f right,
        Vector3f up,
        TargetEffectRenderer.Cube[] cubes,
        float markerX,
        float markerY,
        float markerZ,
        float markerWidth,
        float markerHeight,
        Identifier image,
        boolean tintImage,
        float[] sparks,
        float health,
        int particleCount
    ) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                TargetEffectRenderer.Params.class,
                "mode;time;alpha;scale;glow;primary;second;rainbow;hurt;right;up;cubes;markerX;markerY;markerZ;markerWidth;markerHeight;image;tintImage;sparks;health;particleCount",
                "1:mode\n1:time\n1:alpha\n1:scale\n1:glow\n1:primary\n1:second\n1:rainbow\n1:hurt\n1:right\n1:up\n1:cubes\n1:markerX\n1:markerY\n1:markerZ\n1:markerWidth\n1:markerHeight\n1:image\n1:tintImage\n1:sparks\n1:health\n1:particleCount"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                TargetEffectRenderer.Params.class,
                "mode;time;alpha;scale;glow;primary;second;rainbow;hurt;right;up;cubes;markerX;markerY;markerZ;markerWidth;markerHeight;image;tintImage;sparks;health;particleCount",
                "1:mode\n1:time\n1:alpha\n1:scale\n1:glow\n1:primary\n1:second\n1:rainbow\n1:hurt\n1:right\n1:up\n1:cubes\n1:markerX\n1:markerY\n1:markerZ\n1:markerWidth\n1:markerHeight\n1:image\n1:tintImage\n1:sparks\n1:health\n1:particleCount"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                TargetEffectRenderer.Params.class,
                "mode;time;alpha;scale;glow;primary;second;rainbow;hurt;right;up;cubes;markerX;markerY;markerZ;markerWidth;markerHeight;image;tintImage;sparks;health;particleCount",
                "1:mode\n1:time\n1:alpha\n1:scale\n1:glow\n1:primary\n1:second\n1:rainbow\n1:hurt\n1:right\n1:up\n1:cubes\n1:markerX\n1:markerY\n1:markerZ\n1:markerWidth\n1:markerHeight\n1:image\n1:tintImage\n1:sparks\n1:health\n1:particleCount"
            );
        }
    }

}
