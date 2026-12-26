package ru.veylance.client.gui.imported.atmosphere;
import com.google.gson.*;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.*;
import com.mojang.renderpearl.api.textures.*;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** RenderPearl adapter of the source SystemDLC pass graph. */
public final class AtmospherePipeline implements AutoCloseable {
   private final AtmosphereC b = new AtmosphereC();
   private final AtmosphereB c = new AtmosphereB();
   private final AtmospherePipeline.NestedB d = new AtmospherePipeline.NestedB();
   private final AtmospherePipeline.NestedB e = new AtmospherePipeline.NestedB();
   private final AtmospherePipeline.NestedB f = new AtmospherePipeline.NestedB();
   private final AtmospherePipeline.NestedB g = new AtmospherePipeline.NestedB();
   private final AtmospherePipeline.NestedB h = new AtmospherePipeline.NestedB();
   private final AtmospherePipeline.NestedB i = new AtmospherePipeline.NestedB();
   private final AtmospherePipeline.NestedB j = new AtmospherePipeline.NestedB();
   private ClientLevel k;
   private boolean l;
   private AtmosphereA m;
   private GpuBuffer n;
   private GpuBuffer o;
   private final Set<String> p = new HashSet<>();
   private static final Map<String, AtmospherePipeline.NestedA> a = c();

   private static Map<String,NestedA> c() {
      Map<String,NestedA> programs=new LinkedHashMap<>();
      try(InputStream input=AtmospherePipeline.class.getResourceAsStream("/assets/veylance/imported/recoin/atmosphere/systemdlc/uniforms.json")) {
         if(input==null)throw new IllegalStateException("Missing source atmosphere programs");
         for(JsonElement entry:JsonParser.parseReader(new InputStreamReader(input,StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("programs")) {
            JsonObject json=entry.getAsJsonObject();String name=json.get("name").getAsString();
            if(name.contains("aurora"))continue;
            List<String> samplers=new ArrayList<>();
            for(JsonElement sampler:json.getAsJsonArray("samplers"))samplers.add(sampler.getAsString());
            if(name.equals("mood_snow"))samplers.add("Sampler3");
            BindGroupLayout.Builder layout=BindGroupLayout.builder().withUniform("Uniforms",UniformType.UNIFORM_BUFFER);
            for(String sampler:samplers)layout.withUniform(sampler,UniformType.COMBINED_IMAGE_SAMPLER);
            boolean geometry=name.equals("prop")||name.equals("precip");
            RenderPipeline pipeline=RenderPipeline.builder()
               .withLocation(Identifier.fromNamespaceAndPath("veylance","pipeline/imported_atmosphere/"+name))
               .withVertexShader(Identifier.fromNamespaceAndPath("veylance","core/imported_atmosphere/"+name))
               .withFragmentShader(Identifier.fromNamespaceAndPath("veylance","core/imported_atmosphere/"+name))
               .withBindGroupLayout(layout.build()).withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
               .withDepthStencilState(new DepthStencilState(geometry?CompareOp.GREATER_THAN_OR_EQUAL:CompareOp.ALWAYS_PASS,name.equals("prop")))
               .withColorTargetState(name.equals("precip")?new ColorTargetState(BlendFunction.TRANSLUCENT):ColorTargetState.DEFAULT).withCull(false).build();
            programs.put(name,new NestedA(pipeline,List.copyOf(samplers)));
         }
      } catch(Exception failure) { throw new IllegalStateException("Unable to load source atmosphere pipelines",failure); }
      return Map.copyOf(programs);
   }

   private static boolean verified;
   private String reportedMode;
   public static void verifyShaders() {
      if(verified)return;
      verified=true;
      for(var entry:a.entrySet()) {
         try { RenderSystem.getCompiledPipeline(entry.getValue().pipeline());
            org.slf4j.LoggerFactory.getLogger("veylance/atmosphere").info("Verified atmosphere pipeline: {}",entry.getKey());
         } catch(RuntimeException failure) { org.slf4j.LoggerFactory.getLogger("veylance/atmosphere").error("Atmosphere pipeline failed: "+entry.getKey(),failure); }
      }
   }

   public void a(AtmosphereD var1, Matrix4f var2) {
      Minecraft var3 = Minecraft.getInstance();
      RenderTarget var4 = var3.gameRenderer.mainRenderTarget();
      if (a(var2)
         && var4 != null
         && var4.getColorTexture() != null
         && var4.getDepthTexture() != null
         && var4.width > 0
         && var4.height > 0
         && var3.level != null) {
         if(!var1.a().equals(reportedMode)) {
            reportedMode=var1.a();
            org.slf4j.LoggerFactory.getLogger("veylance/atmosphere").info("Rendering atmosphere mode: {}",reportedMode);
         }
         this.d();
         if (var1.b() >= 0 && var1.b() != 8) {
            this.c.a(var3.gameRenderer.mainCamera().position());
         }

         int var5 = var4.width;
         int var6 = var4.height;
         this.d.a(var5, var6, var4.getColorTexture().getFormat(), false);
         this.f.a(var5, var6, var4.getColorTexture().getFormat(), true);
         this.b.a(var1, this.c, this.m, var2, var3.gameRenderer.mainCamera(), var5, var6);
         if (var1.b() == 1 && (!this.l || this.k != var3.level || this.j.a == null || this.j.a.getWidth(0) != var5 || this.j.a.getHeight(0) != var6)) {
            this.m.a("SnowCover", 0.0F);
         }

         this.l = false;
         CommandEncoder var7 = RenderSystem.getDevice().createCommandEncoder();
         this.a(var7, var4);
         this.b(var7, var4);
         GpuTextureView var8 = this.c.d() ? this.c.e() : this.d.b;
         if (var1.b() >= 0 && this.m.a("Lights") > 0.001F) {
            int var9 = Math.max(1, var5 / 4);
            int var10 = Math.max(1, var6 / 4);
            this.g.a(var9, var10, GpuFormat.RGBA8_UNORM, true);
            this.h.a(var9, var10, GpuFormat.RGBA8_UNORM, true);
            this.i.a(var9, var10, GpuFormat.RGBA8_UNORM, true);
            this.m.a("OutSize", var9, var10);
            this.m.a("Threshold", 0.65F);
            this.m.a("Focus", 0.0F);
            if (!this.a(var7, "mood_lights", this.g.b, null, this.d.b, this.e.b, this.d.b, 3)) {
               return;
            }

            this.m.a("MaxRadius", 5.0F);
            this.m.a("Gain", 1.0F);
            if (!this.a(var7, "mood_bokeh", this.h.b, null, this.g.b, this.g.b, this.g.b, 3)) {
               return;
            }

            this.m.a("Step", 1.0F);
            this.m.a("Mix", 0.45F);
            this.m.a("Tint", 1.0F, 1.0F, 1.0F);
            if (!this.a(var7, "mood_streak", this.i.b, null, this.g.b, this.h.b, this.h.b, 3)) {
               return;
            }

            var8 = this.i.b;
         }

         this.m.a("OutSize", var5, var6);
         String var12 = var1.b() < 0 ? "dawn" : "mood_" + var1.a();
         if (this.a(var7, var12, this.f.b, null, this.d.b, this.e.b, var8, 3)) {
            var7.copyTextureToTexture(this.f.a, var4.getColorTexture(), 0, 0, 0, 0, 0, var5, var6);
            boolean var13 = this.b.c() > 0;
            if (var13) {
               this.a(var7, "prop", var4.getColorTextureView(), var4.getDepthTextureView(), this.d.b, this.e.b, var8, this.b.c());
            }

            if (this.b.b() > 0 && this.c.d()) {
               GpuTextureView var11 = var13 ? this.d.b : this.f.b;
               if (var13) {
                  this.a(var7, var4);
                  this.b(var7, var4);
               }

               this.a(var7, "precip", var4.getColorTextureView(), var4.getDepthTextureView(), var11, this.e.b, this.c.e(), this.b.b());
            }
         }
      }
   }

   private void a(CommandEncoder var1, RenderTarget var2) {
      var1.copyTextureToTexture(var2.getColorTexture(), this.d.a, 0, 0, 0, 0, 0, var2.width, var2.height);
   }

   private void b(CommandEncoder var1, RenderTarget var2) {
      this.e.a(var2.width, var2.height, var2.getDepthTexture().getFormat(), false);
      var1.copyTextureToTexture(var2.getDepthTexture(), this.e.a, 0, 0, 0, 0, 0, var2.width, var2.height);
   }

   private static boolean a(Matrix4f var0) {
      return var0 != null && var0.isFinite() && Math.abs(var0.determinant()) > 1.0E-12F;
   }

   public void a() {
      Minecraft var1 = Minecraft.getInstance();
      RenderTarget var2 = var1.gameRenderer.mainRenderTarget();
      this.l = false;
      if (var1.level != null && var2 != null && var2.getDepthTexture() != null && var2.width > 0 && var2.height > 0) {
         this.j.a(var2.width, var2.height, var2.getDepthTexture().getFormat(), false);
         RenderSystem.getDevice()
            .createCommandEncoder()
            .copyTextureToTexture(var2.getDepthTexture(), this.j.a, 0, 0, 0, 0, 0, var2.width, var2.height);
         this.k = var1.level;
         this.l = true;
      }
   }

   public void a(Matrix4f var1, Matrix4f var2, Vector3f var3, float var4, float var5, int var6, float var7) {
      RenderTarget var8 = Minecraft.getInstance().gameRenderer.mainRenderTarget();
      if (a(var1)
         && var2.isFinite()
         && var3.isFinite()
         && Float.isFinite(var5)
         && var8 != null
         && var8.getColorTexture() != null
         && var8.getDepthTexture() != null
         && var8.width > 0
         && var8.height > 0) {
         this.d();
         this.d.a(var8.width, var8.height, var8.getColorTexture().getFormat(), false);
         this.f.a(var8.width, var8.height, var8.getColorTexture().getFormat(), true);
         this.m.a();
         this.m.a("InvViewProj", new Matrix4f(var2).mul(new Matrix4f(var1).invert()));
         this.m.a("CamPos", var3.x, var3.y, var3.z);
         this.m.a("Resolution", var8.width, var8.height);
         this.m.a("Time", var4);
         this.m.a("FogDensity", var5);
         this.m.a("GroundY", 63.0F);
         this.m.a("Tint", (var6 >>> 16 & 0xFF) / 255.0F, (var6 >>> 8 & 0xFF) / 255.0F, (var6 & 0xFF) / 255.0F);
         this.m.a("SunDir", -((float)Math.cos(var7)), (float)Math.sin(var7), 0.0F);
         CommandEncoder var9 = RenderSystem.getDevice().createCommandEncoder();
         this.a(var9, var8);
         this.b(var9, var8);
         if (this.a(var9, "world_fog", this.f.b, null, this.d.b, this.e.b, this.d.b, 3)) {
            var9.copyTextureToTexture(this.f.a, var8.getColorTexture(), 0, 0, 0, 0, 0, var8.width, var8.height);
         }
      }
   }

   private boolean a(
      CommandEncoder var1, String var2, GpuTextureView var3, GpuTextureView var4, GpuTextureView var5, GpuTextureView var6, GpuTextureView var7, int var8
   ) {
      AtmospherePipeline.NestedA var9 = a.get(var2);
      if (var9 == null) {
         throw new IllegalStateException("Missing atmosphere program: " + var2);
      } else {
         try { RenderSystem.getCompiledPipeline(var9.pipeline); }
         catch(RuntimeException failure) {
            if(this.p.add(var2))org.slf4j.LoggerFactory.getLogger("veylance/atmosphere").error("Source atmosphere shader failed: "+var2,failure);
            return false;
         }
         var1.writeToBuffer(this.n.slice(), this.m.b());

         try (RenderPass var10 = var1.createRenderPass(() -> "recoin:system_atmosphere/" + var2, var3, Optional.empty(), var4, OptionalDouble.empty())) {
            var10 .setPipeline(RenderSystem.getCompiledPipeline(var9.pipeline));
            var10.disableScissor();

            var10.setUniform("Uniforms", this.n);

            for (String var12 : var9.samplers) {
               GpuTextureView var13 = switch (var12) {
                  case "Sampler1" -> var6;
                  case "Sampler3" -> this.j.b == null ? var6 : this.j.b;
                  case "Sampler2", "Columns" -> var7;
                  default -> var5;
               };
               FilterMode var14 = !var12.equals("Sampler1")
                     && !var12.equals("Sampler3")
                     && !var12.equals("Columns")
                     && (!var12.equals("Sampler2") || var13 != this.c.e())
                  ? FilterMode.LINEAR
                  : FilterMode.NEAREST;
               var10.setUniform(var12, var13, RenderSystem.getSamplerCache() .getClampToEdge(var14));
            }

            var10.draw(var8,1,0,0);
         }

         return true;
      }
   }

   private void d() {
      if (this.m == null) {
         this.m = new AtmosphereA();
      }

      if (this.n == null) {
         this.n = RenderSystem.getDevice().createBuffer(() -> "recoin:system_atmosphere_uniforms", 136, this.m.b().capacity());
      }

      if (this.o == null) {
         this.o = RenderSystem.getDevice().createBuffer(() -> "recoin:system_atmosphere_vertices", 32, ByteBuffer.allocateDirect(4));
      }
   }

   public void b() {
      this.b.a();
   }

   @Override
   public void close() {
      this.d.close();
      this.e.close();
      this.f.close();
      this.g.close();
      this.h.close();
      this.i.close();
      this.c.close();
      this.j.close();
      this.p.clear();
      this.k = null;
      this.l = false;
      if (this.n != null) {
         this.n.close();
      }

      if (this.o != null) {
         this.o.close();
      }

      if (this.m != null) {
         this.m.close();
      }

      this.n = null;
      this.o = null;
      this.m = null;
      this.b.a();
   }

   private record NestedA(RenderPipeline pipeline, List<String> samplers) {
   }

   private static final class NestedB implements AutoCloseable {
      GpuTexture a;
      GpuTextureView b;

      void a(int var1, int var2, GpuFormat var3, boolean var4) {
         if (this.b == null || this.a.getWidth(0) != var1 || this.a.getHeight(0) != var2 || this.a.getFormat() != var3) {
            this.close();
            byte var5 = 5;
            if (var4) {
               var5 |= 10;
            }

            this.a = RenderSystem.getDevice().createTexture(() -> "recoin:system_atmosphere_target", var5, var3, var1, var2, 1, 1);
            this.b = RenderSystem.getDevice().createTextureView(this.a);
         }
      }

      @Override
      public void close() {
         if (this.b != null) {
            this.b.close();
         }

         if (this.a != null) {
            this.a.close();
         }

         this.b = null;
         this.a = null;
      }
   }
}
