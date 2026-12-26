package ru.veylance.client.gui.imported.atmosphere;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class AtmosphereC {
   private final float[] b = new float[32];
   private final float[] c = new float[32];
   private final float[] d = new float[32];
   private final float[] e = new float[384];
   private final float[] f = new float[128];
   private final float[] g = new float[180];
   private final Matrix4f h = new Matrix4f();
   private final Matrix4f i = new Matrix4f();
   private final Vector3f j = new Vector3f();
   private final Vector4f k = new Vector4f();
   private long r;
   private float p;
   private int o;
   private int n;
   private int m;
   private int l;
   private float q;
   private String s;
   private static final float[][] a = d();

   public void a() {
      this.r = 0L;
      this.q = 0.0F;
      this.s = null;
   }

   private static float[][] d() {
      try {
         float[][] var10;
         try (InputStream var0 = AtmosphereC.class.getResourceAsStream("/assets/veylance/imported/recoin/atmosphere/systemdlc/palettes.bin")) {
            if (var0 == null) {
               throw new IllegalStateException("Missing SystemDLC atmosphere palettes");
            }

            ByteBuffer var1 = ByteBuffer.wrap(var0.readAllBytes()).order(ByteOrder.LITTLE_ENDIAN);
            float[][] var2 = new float[8][44];

            for (int var3 = 0; var3 < 7; var3++) {
               int var4 = var1.position();
               int var5 = var1.getInt();
               var1.position(var4);

               for (int var6 = 0; var6 < 44; var6++) {
                  var2[var5][var6] = var1.getFloat();
               }

               var2[var5][0] = var5;
               var2[var5][36] = Float.floatToRawIntBits(var2[var5][36]) == 0 ? 0.0F : 1.0F;
            }

            var10 = var2;
         }

         return var10;
      } catch (Exception var9) {
         throw new IllegalStateException("Unable to read SystemDLC atmosphere palettes", var9);
      }
   }

   public void a(AtmosphereD var1, AtmosphereB var2, AtmosphereA var3, Matrix4f var4, Camera var5, int var6, int var7) {
      long var8 = System.nanoTime();
      if (!var1.a().equals(this.s)) {
         this.q = 0.0F;
         this.r = var8;
         this.s = var1.a();
      }

      if (this.r != 0L && !Minecraft.getInstance().isPaused()) {
         this.q = this.q + Math.min(0.1F, (float)(var8 - this.r) * 1.0E-9F);
      }

      this.r = var8;
      int var10 = var1.b();
      Vec3 var11 = var5.position();
      this.h.set(var4).rotate(var5.rotation().conjugate(new Quaternionf()));
      this.i.set(this.h).invert();
      var3.a();
      var3.a("InvViewProj", this.i);
      var3.a("ViewProj", this.h);
      var3.a("CamPos", (float)var11.x, (float)var11.y, (float)var11.z);
      var3.a("Resolution", var6, var7);
      var3.a("OutSize", var6, var7);
      var3.a("SourceTexel", 1.0F / var6, 1.0F / var7);
      var3.a("ReversedDepth", com.mojang.blaze3d.systems.RenderSystem.getDevice().getDeviceInfo().isZZeroToOne()?1F:0F);
      var3.a("Kind", var10);
      var3.a("Time", this.q);
      var3.a("PixelWorld", 2.0F / (Math.max(var4.m11(), 0.001F) * var7));
      var3.a("ColumnBaseY", var2.c());
      var3.a("HasMap", var2.d() ? 1.0F : 0.0F);
      var3.a("MapOrigin", var2.a() - (float)var11.x, (float)(-var11.y), var2.b() - (float)var11.z);
      var3.a("GridOrigin", var2.a() - (float)var11.x, (float)(-var11.y), var2.b() - (float)var11.z);
      var3.a("BoxOrigin", (float)var11.x, (float)var11.y, (float)var11.z);
      var3.a("BoxSize", 32.0F);
      var3.a("GroundY", Minecraft.getInstance().player == null ? (float)var11.y - 1.62F : (float)Minecraft.getInstance().player.getY());
      var3.a("ViewDistance", Minecraft.getInstance().options.renderDistance().get().intValue() * 16.0F);
      Arrays.fill(this.b, 0.0F);
      Arrays.fill(this.c, 0.0F);
      Arrays.fill(this.d, 0.0F);
      Arrays.fill(this.e, 0.0F);
      Arrays.fill(this.f, 0.0F);
      Arrays.fill(this.g, 0.0F);
      this.l = 0;
      this.m = 0;
      this.n = 0;
      this.o = 0;
      double var12 = Minecraft.getInstance().level == null ? 0.0 : Minecraft.getInstance().level.getOverworldClockTime() % 24000L / 24000.0 - 0.25;
      var12 -= Math.floor(var12);
      var12 = (2.0 * var12 + 0.5 - Math.cos(var12 * Math.PI) * 0.5) / 3.0;
      this.p = Mth.clamp((float)Math.cos(var12 * Math.PI * 2.0) * 2.0F + 0.5F, 0.0F, 1.0F);
      float var14 = Math.sin(var12 * Math.PI * 2.0) > 0.0 ? -1.0F : 1.0F;
      this.j.set((float)Math.cos(0.11) * var14, (float)Math.sin(0.11), 0.0F);
      if (var10 < 0) {
         this.b(var1, var3);

      } else {
         this.a(var1, var3, var10, var2, var11);
      }

      var3.a("SunDir", this.j.x, this.j.y, this.j.z);
      this.k.set(this.j.x * 1000.0F, this.j.y * 1000.0F, this.j.z * 1000.0F, 1.0F).mul(this.h);
      float var15 = this.k.w > 0.0F ? 1.0F : 0.0F;
      float var16 = Math.abs(this.k.w) > 1.0E-4F ? 1.0F / this.k.w : 0.0F;
      var3.a("SunScreen", this.k.x * var16 * 0.5F + 0.5F, this.k.y * var16 * 0.5F + 0.5F, var15);
      var3.b("MoodDetail", this.b);
      var3.b("FallDetail", this.c);
      var3.b("PropDetail", this.d);
      var3.b("Props", this.e);
      var3.b("Lamps", this.f);
      var3.b("Beams", this.g);
      var3.a("PropVerts", 6144.0F);
   }

   private void b(AtmosphereD var1, AtmosphereA var2) {
      int var3 = var1.d(2280);
      float var4 = (var3 >>> 16 & 0xFF) / 255.0F;
      float var5 = (var3 >>> 8 & 0xFF) / 255.0F;
      float var6 = (var3 & 0xFF) / 255.0F;
      var2.a("FogDensity", var1.a(1000));
      var2.a("FogMinHeight", var1.a(1320) - 18.0F);
      var2.a("FogMaxHeight", var1.a(1320));
      var2.a("GodRays", var1.b(1640));
      var2.a("Softness", var1.b(1960));
      var2.b("PalZenith", a(new float[]{0.16F, 0.19F, 0.38F}, new float[]{var4, var5, var6}, 0.14F));
      var2.a("PalHorizonWarm", a(var4 * 1.12F), a(var5 * 0.88F), a(var6 * 0.62F));
      var2.a("PalHorizonCool", 0.56F, 0.62F, 0.8F);
      var2.b("PalFogWarm", a(new float[]{var4, var5, var6}, new float[]{0.95F, 0.55F, 0.63F}, 0.42F));
      var2.a("PalFogCool", 0.6F, 0.67F, 0.82F);
      var2.a("PalRay", a(var4 * 1.08F), a(var5 * 0.94F), a(var6 * 0.72F));
   }

   private void a(AtmosphereD var1, AtmosphereA var2, int var3, AtmosphereB var4, Vec3 var5) {
      float[] var6 = a[var3];
      var2.a("SkyTop", var6, 1, 3);
      var2.a("SkyHorizon", var6, 4, 3);
      var2.a("SkySun", var6, 7, 3);
      var2.a("HazeColor", var6, 10, 3);
      var2.a("ParticleColor", var6, 13, 3);
      var2.a("ShadowTint", var6, 16, 3);
      var2.a("LightTint", var6, 19, 3);
      var2.a("GradeParams", var6, 22, 4);
      var2.a("Rays", var6[26]);
      var2.a("Shimmer", var6[27]);
      var2.a("SkyMix", var6[28]);
      var2.a("Chroma", var6[29]);
      var2.a("Lights", var6[30]);
      this.j.set(var6[31], var6[32], var6[33]).normalize();
      var2.a("LightDir", this.j.x, this.j.y, this.j.z);
      var2.a("LightGain", var6, 37, 3);
      var2.a("Relight", var6[40]);
      var2.a("Occlusion", var6[41]);
      var2.a("SnowCover", var6[42]);
      var2.a("Amount", var1.b(2536));
      var2.a("Speed", var1.b(3176));
      var2.a("Haze", 2.0F * var1.b(3496) * var6[35]);
      var2.a("Grade", var1.b(3816));
      var2.a("Vignette", var1.b(4136));
      var2.a("Ground", var3 != 1 && var3 != 3 && var3 != 4 && var3 != 6 && var3 != 7 ? 1.0F : var1.b(2856));
      switch (var3) {
         case 1:
            this.c(var1, var2);
         case 2:
         case 5:
         default:
            break;
         case 3:
            this.d(var1, var2);
            break;
         case 4:
            this.e(var1, var2);
            break;
         case 6:
            this.a(var1, var2, var5);
            break;
         case 7:
            this.f(var1, var2);
      }

      this.a(var1, var2, var3);
      this.a(var1, var2, var4, var5, var3);
      if (var2.a("Lights") > 0.001F) {
         var2.a("HasMap", 0.0F);
      }
   }

   private void c(AtmosphereD var1, AtmosphereA var2) {
      var2.a("Amount", 0.0F);
      this.b[0] = var1.b(4456);
      this.b[1] = var1.b(4776);
      this.b[2] = var1.b(5096);
      this.b[3] = var1.b(5416);
      this.b[4] = var1.b(5736) * 2.0F - 1.0F;
      this.b[5] = var1.b(6056);
      this.b[6] = var1.b(6376) * 2.0F - 1.0F;
      this.b[7] = var1.b(6696);
      this.b[8] = var1.b(7016);
      this.b[9] = 2.0F * var1.b(9472) * var1.b(2536);
      this.b[10] = var1.b(7336);
      float var3 = var1.b(8832);
      this.b[11] = (var3 > 0.3F ? (var3 - 0.3F) / 0.7F * 2.0F + 1.0F : var3 / 0.3F) - 1.0F;
      if (var1.c(7656)) {
         float var4 = 1.0F - this.p;
         var2.a("SkyTop", Mth.lerp(var4, 0.6F, 0.045F), Mth.lerp(var4, 0.67F, 0.055F), Mth.lerp(var4, 0.78F, 0.095F));
         var2.a("SkyHorizon", Mth.lerp(var4, 0.86F, 0.1F), Mth.lerp(var4, 0.88F, 0.11F), Mth.lerp(var4, 0.93F, 0.16F));
         var2.a("HazeColor", Mth.lerp(var4, 0.84F, 0.11F), Mth.lerp(var4, 0.88F, 0.12F), Mth.lerp(var4, 0.94F, 0.17F));
      }
   }

   private void d(AtmosphereD var1, AtmosphereA var2) {
      var2.a("Amount", var1.b(31936) * 0.4F);
      var2.a("LightDir", 0.0181F, 0.3873F, 0.9218F);
      this.b[0] = var1.b(30400);
      this.b[1] = var1.b(35792);
      this.b[2] = var1.b(36112);
      this.b[3] = var1.c(35296) ? 1.0F : 0.0F;
      int var3 = var1.d(30720);
      this.b[4] = (var3 >>> 16 & 0xFF) / 246.0F - 1.0F;
      this.b[5] = (var3 >>> 8 & 0xFF) / 195.0F - 1.0F;
      this.b[6] = (var3 & 0xFF) / 213.0F - 1.0F;
      this.b[7] = var1.c(35544) ? 1.0F : 0.0F;
      this.b[8] = var1.a(32544) / 50.0F;
      this.b[9] = var1.b(32864);
      this.b[10] = var1.b(33184);
      this.b[11] = var1.b(33504);
   }

   private void e(AtmosphereD var1, AtmosphereA var2) {
      var2.a("Amount", 0.0F);
      var2.a("Rays", var1.b(42808));
      this.b[0] = var1.b(36720);
      this.b[1] = var1.c(37040) ? 1.0F : 0.0F;
      this.b[2] = var1.b(37288);
      this.b[4] = var1.b(37896);
      this.b[5] = var1.b(38216);
      this.b[6] = var1.b(38536);
      this.b[7] = var1.b(38856);
      this.b[8] = var1.b(41280);
      this.b[9] = var1.b(41600);
      this.b[10] = var1.c(41920) ? 1.0F : 0.0F;
      this.b[11] = var1.b(42168);
      float var3 = var1.a(42488) * (float) (Math.PI / 180.0);
      this.j.set(-((float)Math.cos(var3)), (float)Math.sin(var3), 0.0F);
      var2.a("LightDir", this.j.x, this.j.y, this.j.z);
   }

   private void a(AtmosphereD var1, AtmosphereA var2, Vec3 var3) {
      float var4 = var1.a(11776) * (float) (Math.PI / 180.0);
      this.j.set((float)Math.cos(var4) * 0.924F, (float)Math.sin(var4), (float)Math.cos(var4) * 0.383F).normalize();
      boolean var5 = var1.c(10952);
      int var6 = var1.d(11200);
      float var7 = (var6 >>> 16 & 0xFF) / 255.0F;
      float var8 = (var6 >>> 8 & 0xFF) / 255.0F;
      float var9 = (var6 & 0xFF) / 255.0F;
      var2.a("LightDir", var5 ? this.j.x : 0.0F, var5 ? this.j.y : 1.0F, var5 ? this.j.z : 0.0F);
      var2.a("SkySun", var5 ? var7 * 0.72F : 0.0F, var5 ? var8 * 0.72F : 0.0F, var5 ? var9 * 0.72F : 0.0F);
      var2.a("Rays", var5 ? var1.b(12416) * 0.9F : 0.0F);
      a(var2, "HazeColor", var1.d(15904), 0.5F);
      var2.a("Shimmer", var1.a(19224) * 0.01F);
      var2.a("GroundY", Minecraft.getInstance().player == null ? (float)var3.y - 1.62F : (float)Minecraft.getInstance().player.getY());
      this.b[0] = var1.b(16696) * (var5 ? 1.0F : 0.5F);
      this.b[1] = var1.b(17336);
      this.b[2] = var1.b(17016);
      this.b[3] = var1.b(17656);
      this.b[4] = var5 ? var1.b(11456) * 0.024F : 0.0F;
      this.b[5] = var1.b(12096);
      this.b[6] = var1.b(12736);
      this.b[7] = var1.b(13376);
      this.b[8] = a(this.q, var1.b(14016));
      this.b[9] = var1.b(14336);
      this.b[10] = var1.b(19544);
      this.b[11] = var1.b(13056);
      this.b[12] = var1.b(14944);
      this.b[13] = var1.a(15264);
      this.b[14] = var2.a("GroundY");
      this.b[15] = var1.b(15584);
      this.b[16] = var1.b(17976);
      this.b[17] = var1.b(18616);
      this.b[18] = var1.b(18296);
      this.b[19] = 1.0F;
      this.b[20] = var1.b(13696);
      this.b[27] = var1.c();
      this.b[21] = var1.c(24648) ? 1.0F : 0.0F;
      this.b[22] = var1.b(24896);
      this.b[23] = 0.3F + this.p * 0.7F;
      this.b[24] = var1.c(27672) ? var1.a(28176) : 0.0F;
      this.b[25] = a((int)(this.q / 15.0F), 817);
      this.b[26] = 1.8F;
      this.b[31] = var1.b(28816) * Math.max(0.0F, (float)Math.sin(this.q * 0.08F));
      float var10 = a((int)(this.q / 40.0F), 1723) * (float) (Math.PI * 2);
      this.b[28] = (float)Math.cos(var10) * 9.0F;
      this.b[29] = var2.a("GroundY") - (float)var3.y;
      this.b[30] = (float)Math.sin(var10) * 9.0F;
   }

   private void f(AtmosphereD var1, AtmosphereA var2) {
      float var3 = var1.b(43416);
      float var4 = Mth.lerp(a(var3), 18.0F, 3.0F);
      float var5 = this.q % var4;
      float var6 = var5 < 0.7F ? (float)Math.pow(Math.max(0.0, Math.sin(var5 * 31.0)), 8.0) : 0.0F;
      this.b[0] = var6;
      this.b[1] = a((int)(this.q / var4), 43) * (float) (Math.PI * 2);
      this.b[2] = a((int)(this.q / var4), 79) * 0.6F + 0.2F;
      this.b[3] = 1.0F;
      this.b[4] = (float)Math.sin(this.q * 0.17F);
      this.b[5] = 0.5F;
      this.b[6] = 1.0F;
      this.b[7] = var6 * var1.b(44056);
      this.b[8] = var1.b(44944);
      this.b[9] = var1.c(44376) ? var1.b(2536) : 0.0F;
      this.b[10] = 1.5F * var1.b(44624);
      this.b[11] = 0.5F;
      this.b[12] = var1.b(43736);
   }

   private void a(AtmosphereD var1, AtmosphereA var2, int var3) {
      float var4 = var1.b(2536);
      if (var3 == 1) {
         this.c[0] = var1.b(8192) - 1.0F;
         this.c[1] = var1.b(8512);
         this.c[2] = this.b[11];
         this.c[3] = var1.b(9152);
         this.c[4] = Math.round(14000.0F * var4);
         this.c[5] = var1.b(4456);
         this.c[6] = var2.a("Haze") * 0.012F;
         float var5 = var1.c(7656) ? 1.0F - this.p : 0.0F;
         this.c[7] = Mth.lerp(var5, 0.84F, 0.11F) * 0.2126F
            + Mth.lerp(var5, 0.88F, 0.12F) * 0.7152F
            + Mth.lerp(var5, 0.94F, 0.17F) * 0.0722F;
         this.l = (int)this.c[4] + Math.round(this.c[3] * 2000.0F);
      } else if (var3 == 3) {
         this.c[0] = var1.b(31296);
         this.c[1] = var1.b(31616);
         this.c[2] = this.c[0] * 1.5F;
         this.c[3] = var1.b(30976);
         this.l = Math.round(3000.0F * var4 * (1.0F + this.c[0] * 1.5F) * (1.0F + this.c[1]));
         var2.a("BoxSize", 28.0F);
      } else if (var3 == 4) {
         this.c[4] = this.j.x;
         this.c[5] = this.j.y;
         this.c[6] = this.j.z;
         this.c[8] = a[4][7];
         this.c[9] = a[4][8];
         this.c[10] = a[4][9];
         this.c[11] = var1.b(39712);
         this.c[12] = Math.round(2400.0F * var4);
         this.c[13] = (float)Math.ceil(var1.b(40352) * 300.0F * Math.min(2.0F, var1.b(2856)));
         this.c[14] = (float)Math.ceil(var1.b(40672) * 160.0F);
         this.c[15] = var1.c(39464) ? 1.0F : 0.0F;
         this.c[16] = var1.b(40032);
         int var6 = this.c[16] > 0.0F ? (int)Math.ceil(Math.min(1.0F, var1.b(2856)) * 90.0F) : 0;
         this.l = (int)(this.c[12] + this.c[13] + this.c[14]) + var6;
         var2.a("BoxSize", 28.0F);
      } else if (var3 == 6) {
         this.c[0] = var1.b(29744) - 1.0F;
         this.c[1] = var1.b(10080);
         int var7 = 16 + var1.c() * 8;
         this.c[2] = var1.a(28496) <= 0.0F ? 0.0F : var7 + var1.b(28496) * 0.999F;
         this.c[3] = var1.a(27112) <= 0.0F ? -1.0F : this.q / Math.max(20.0F, 300.0F - 250.0F * var1.b(27112)) % 64.0F;
         this.c[4] = Math.round(2400.0F * var4);
         this.c[5] = this.c[4] + (float)Math.ceil(var1.b(29424) * 250.0F * var1.b(2856));
         this.c[6] = this.c[5] + (float)Math.ceil(var1.b(26792) * 64.0F) * 2.0F;
         this.c[7] = this.c[6] + (var1.a(27112) > 0.0F ? 56.0F : 0.0F);
         this.c[8] = this.j.x;
         this.c[9] = this.j.y;
         this.c[10] = this.j.z;
         this.c[11] = var1.c(10952) ? 1.0F : 0.0F;
         this.c[12] = 0.0F;
         this.c[13] = 0.0F;
         this.c[14] = var2.a("Haze") * 0.012F;
         this.c[15] = this.q;
         this.c[16] = -1.62F;
         this.c[17] = var1.a(15264);
         this.c[18] = var1.b(14944);
         this.c[19] = 0.0F;
         this.c[28] = 1.0F;
         this.c[29] = 0.56F;
         this.c[30] = 0.2F;
         this.c[31] = var1.b(16696);
         this.l = (int)this.c[7] + (var1.a(28496) > 0.0F ? var7 * var7 : 0);
         var2.a("BoxSize", 48.0F);
      } else if (var3 == 7 && var1.c(44376)) {
         this.c[1] = var1.b(44624) * 1.5F;
         this.c[2] = this.b[7];
         this.c[3] = var2.a("Haze") * 0.012F;
         this.c[4] = 0.4F;
         this.c[5] = Math.round(6000.0F * var4);
         this.l = (int)this.c[5];
         var2.a("BoxSize", 24.0F);
      }

      this.l = Mth.clamp(this.l, 0, 36000);
      float[] var8 = a[var3];
      var2.a("Tint", var8[13], var8[14], var8[15]);
   }

   private void a(AtmosphereD var1, AtmosphereA var2, AtmosphereB var3, Vec3 var4, int var5) {
      if (var3.d() && (var5 == 3 || var5 == 6)) {
         byte var6 = 5;
         int var7 = Mth.floor(var4.x / var6);
         int var8 = Mth.floor(var4.z / var6);
         float var9 = var5 == 6 ? var1.a(22336) : 28.0F;
         float[] var10 = var5 == 6
            ? new float[]{var1.b(20168), var1.b(20488), var1.b(20808), var1.b(21128), var1.b(26144), var1.b(25824), var1.b(21448)}
            : new float[]{var1.b(34112)};
         float var11 = 0.0F;

         for (float var15 : var10) {
            var11 += var15;
         }

         for (int var37 = 0; var37 <= 5 && this.m < 48; var37++) {
            for (int var39 = 0; var39 < (2 * var37 + 1) * (2 * var37 + 1) && this.m < 48; var39++) {
               int var41 = 2 * var37 + 1;
               int var43 = var7 + var39 % var41 - var37;
               int var16 = var8 + var39 / var41 - var37;
               if (Math.max(Math.abs(var43 - var7), Math.abs(var16 - var8)) == var37) {
                  float var17 = a(var43, var16);
                  if (!(var17 > Math.min(var11 * 0.22F, 0.85F)) && !(var11 <= 0.0F)) {
                     int var18 = var43 * var6 + 1 + (int)(a(var43 + 41, var16) * 3.0F);
                     int var19 = var16 * var6 + 1 + (int)(a(var43, var16 + 59) * 3.0F);
                     float var20 = var3.a(var18, var19);
                     if (Float.isFinite(var20) && var3.b(var18, var19) != 2 && !(Math.abs(var20 - var4.y) > 10.0)) {
                        double var21 = var18 + 0.5 - var4.x;
                        double var23 = var19 + 0.5 - var4.z;
                        if (!(var21 * var21 + var23 * var23 > var9 * var9)) {
                           int var25 = this.m * 8;
                           float var26 = a(var43 + 91, var16 - 47);
                           int var27 = 16 + (int)(var26 * 5.0F);
                           if (var5 == 6) {
                              float var28 = a(var43 - 31, var16 + 43) * var11;
                              var27 = var10.length - 1;

                              for (int var29 = 0; var29 < var10.length; var29++) {
                                 var28 -= var10[var29];
                                 if (var28 < 0.0F) {
                                    var27 = var29;
                                    break;
                                 }
                              }
                           }

                           float var55 = var5 == 6 && var1.c(22088) ? (float)Math.atan2(-var21, -var23) : a(var43 - 17, var16 + 3) * (float) (Math.PI * 2);
                           float var56 = var5 == 6 ? Math.max(0.05F, var1.b(21768)) : 1.0F;
                           float var30 = var5 == 6 ? var1.b(23688) : var1.b(34432);
                           boolean var31 = var5 == 3 || var27 != 2 && var27 != 5 && var1.c(23184);
                           float var32 = var5 == 6 ? 1.0F - var1.b(24328) * (0.16F + 0.12F * (float)Math.sin(this.q * 7.0F + var26 * 31.0F)) : 1.0F;
                           this.e[var25] = (float)var21;
                           this.e[var25 + 1] = var20 - (float)var4.y;
                           this.e[var25 + 2] = (float)var23;
                           this.e[var25 + 3] = var26;
                           this.e[var25 + 4] = var55;
                           this.e[var25 + 5] = var56;
                           this.e[var25 + 6] = var27;
                           this.e[var25 + 7] = var31 ? var30 * var32 : 0.0F;
                           if (var31) {
                              int var33 = var1.d(var5 == 6 ? 23432 : '蟀');
                              float var34 = this.e[var25 + 1] + (var5 == 6 && var27 == 6 ? 1.7F : 0.55F) * var56;
                              float var35 = var5 == 6 ? var1.a(24008) : 5.0F;
                              int var36 = (int)(var26 * 255.0F)
                                 | (Math.round((var56 - 0.5F) * 10.0F) & 15) << 8
                                 | ((int)(var55 * 256.0F / (float) (Math.PI * 2)) & 0xFF) << 12
                                 | (var1.c(24648) ? (var27 == 1 ? 6 : 0) : 14) << 20;
                              this.a((float)var21, var34, (float)var23, var35, var33, var30 * var32, var36);
                              if (var5 == 6 && var1.b(24896) > 0.0F && this.o < 3) {
                                 this.a((float)var21, var34, (float)var23, var55, var33, var30 * var32 * var1.b(24896), var35);
                              }
                           }

                           this.m++;
                        }
                     }
                  }
               }
            }
         }

         int var38 = var1.d(var5 == 6 ? 23432 : '蟀');
         float var40 = (var38 >>> 16 & 0xFF) / 255.0F;
         float var42 = (var38 >>> 8 & 0xFF) / 255.0F;
         float var44 = (var38 & 0xFF) / 255.0F;
         float var45 = Math.max(0.001F, Math.max(var40, Math.max(var42, var44)));
         this.d[0] = var40 / var45;
         this.d[1] = var42 / var45;
         this.d[2] = var44 / var45;
         this.d[3] = var5 == 3 ? var1.b(34432) : (var1.c(23184) ? var1.b(23688) : 0.0F);
         this.d[4] = 1.0F - this.p;
         this.d[5] = var5 == 6 ? var1.b(25216) : 0.0F;
         this.d[6] = this.q;
         this.d[7] = var1.c();
         this.d[8] = (float)(var4.x - Math.floor(var4.x / 4096.0) * 4096.0);
         this.d[9] = (float)(var4.z - Math.floor(var4.z / 4096.0) * 4096.0);
         this.d[10] = var1.b(10080);
         this.d[11] = var9;
         if (var5 == 6 && var1.c(27672)) {
            int var46 = Math.min(8, Math.max(0, Math.round(var1.a(28176))));
            int var48 = var1.d(27920);

            for (int var50 = 0; var50 < var46 && this.n < 16; var50++) {
               float var52 = this.q * (0.09F + var50 * 0.013F) + var50 * (float) (Math.PI * 2) / Math.max(var46, 1);
               float var53 = (float)Math.cos(var52) * (5.0F + var50);
               float var22 = (float)Math.sin(var52) * (5.0F + var50);
               float var54 = var3.a(Mth.floor(var4.x + var53), Mth.floor(var4.z + var22));
               if (Float.isFinite(var54)) {
                  this.a(var53, var54 - (float)var4.y + 1.0F + (float)Math.sin(this.q + var50) * 0.35F, var22, 4.0F, var48, 1.0F, 12582912 | var50);
               }
            }
         }

         for (int var47 = 0; var47 < Math.min(2, this.n); var47++) {
            int var49 = var47 * 8;
            int var51 = 20 + var47 * 4;
            System.arraycopy(this.f, var49, this.c, var51, 3);
            this.c[var51 + 3] = this.f[var49 + 4] * 0.2126F + this.f[var49 + 5] * 0.7152F + this.f[var49 + 6] * 0.0722F;
         }

         this.c[28] = var40 / var45;
         this.c[29] = var42 / var45;
         this.c[30] = var44 / var45;
         var2.a("LampCount", this.n);
         var2.a("LampReach", var9 + 8.0F);
      }
   }

   private void a(float var1, float var2, float var3, float var4, int var5, float var6, int var7) {
      if (this.n < 16) {
         int var8 = this.n++ * 8;
         this.f[var8] = var1;
         this.f[var8 + 1] = var2;
         this.f[var8 + 2] = var3;
         this.f[var8 + 3] = Math.max(var4, 0.1F);
         this.f[var8 + 4] = (var5 >>> 16 & 0xFF) / 255.0F * var6;
         this.f[var8 + 5] = (var5 >>> 8 & 0xFF) / 255.0F * var6;
         this.f[var8 + 6] = (var5 & 0xFF) / 255.0F * var6;
         this.f[var8 + 7] = Float.intBitsToFloat(var7);
      }
   }

   private void a(float var1, float var2, float var3, float var4, int var5, float var6, float var7) {
      int var8 = this.o++ * 60;
      this.g[var8] = var1;
      this.g[var8 + 1] = var2;
      this.g[var8 + 2] = var3;
      this.g[var8 + 3] = var6;
      this.g[var8 + 4] = (var5 >>> 16 & 0xFF) / 255.0F;
      this.g[var8 + 5] = (var5 >>> 8 & 0xFF) / 255.0F;
      this.g[var8 + 6] = (var5 & 0xFF) / 255.0F;

      for (int var9 = 0; var9 < 3; var9++) {
         int var10 = var8 + 8 + var9 * 16;
         float var11 = var4 + (var9 - 1) * 0.28F;
         float var12 = (float)Math.sin(var11);
         float var13 = (float)Math.cos(var11);
         float var15 = -var12;
         this.g[var10] = var12;
         this.g[var10 + 2] = var13;
         this.g[var10 + 3] = 0.2F;
         this.g[var10 + 4] = var13;
         this.g[var10 + 6] = var15;
         this.g[var10 + 7] = 0.16F;
         this.g[var10 + 9] = 1.0F;
         this.g[var10 + 11] = 0.13F;
         this.g[var10 + 12] = -(var1 * var13 + var3 * var15);
         this.g[var10 + 13] = -var2;
         this.g[var10 + 14] = -(var1 * var12 + var3 * var13);
         this.g[var8 + 56 + var9] = Math.max(var7, 0.4F);
      }
   }

   public int b() {
      return this.l * 6;
   }

   public int c() {
      return this.m * 6144;
   }

   private static float a(float var0, float var1) {
      if (var1 <= 0.0F) {
         return -1.0F;
      } else {
         float var2 = 5.0F / var1;
         float var3 = var0 % var2;
         return var3 < 1.0F ? var3 : -1.0F;
      }
   }

   private static void a(AtmosphereA var0, String var1, int var2, float var3) {
      var0.a(var1, (var2 >>> 16 & 0xFF) / 255.0F * var3, (var2 >>> 8 & 0xFF) / 255.0F * var3, (var2 & 0xFF) / 255.0F * var3);
   }

   private static float a(int var0, int var1) {
      int var2 = var0 * 521288629 ^ var1 * 1597334677;
      var2 ^= var2 >>> 16;
      var2 *= 2146121005;
      var2 ^= var2 >>> 15;
      var2 *= -2073254261;
      var2 ^= var2 >>> 16;
      return (var2 >>> 8) / 1.6777216E7F;
   }

   private static float a(float var0) {
      return Mth.clamp(var0, 0.0F, 1.0F);
   }

   private static float[] a(float[] var0, float[] var1, float var2) {
      float[] var3 = a(var0);
      float[] var4 = a(var1);
      float var5 = Mth.lerp(var2, var3[0], var4[0]);
      float var6 = Mth.lerp(var2, var3[1], var4[1]);
      float var7 = Mth.lerp(var2, var3[2], var4[2]);
      var5 = var5 * var5 * var5;
      var6 = var6 * var6 * var6;
      var7 = var7 * var7 * var7;
      return new float[]{
         c(4.0767417F * var5 - 3.3077116F * var6 + 0.23096994F * var7),
         c(-1.268438F * var5 + 2.6097574F * var6 - 0.34131938F * var7),
         c(-0.0041960864F * var5 - 0.7034186F * var6 + 1.7076147F * var7)
      };
   }

   private static float[] a(float[] var0) {
      float var1 = b(var0[0]);
      float var2 = b(var0[1]);
      float var3 = b(var0[2]);
      return new float[]{
         (float)Math.cbrt(0.41222146F * var1 + 0.53633255F * var2 + 0.051445995F * var3),
         (float)Math.cbrt(0.2119035F * var1 + 0.6806995F * var2 + 0.10739696F * var3),
         (float)Math.cbrt(0.08830246F * var1 + 0.28171885F * var2 + 0.6299787F * var3)
      };
   }

   private static float b(float var0) {
      return var0 <= 0.04045F ? var0 / 12.92F : (float)Math.pow((var0 + 0.055F) / 1.055F, 2.4);
   }

   private static float c(float var0) {
      return a(var0 <= 0.0031308F ? var0 * 12.92F : 1.055F * (float)Math.pow(var0, 0.4166666666666667) - 0.055F);
   }
}
