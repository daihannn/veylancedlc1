package ru.veylance.client.gui;

import java.util.Arrays;

/** Recoin EspL recursive bolt geometry and interpolated noise, adapted without render API dependencies. */
final class ImportedLightningGeometry {
    private float c;
    private float[] v=new float[512];
    private int w;
    float[] extract(TargetEffectRenderer.Params p) {
        c=p.time();
        a(p.markerX(),p.markerY(),p.markerHeight(),p.markerZ(),(p.markerWidth()*.75F+.16F)*p.scale(),p.alpha());
        return Arrays.copyOf(v,w*8);
    }
   private void a(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      int var9 = this.w * 8;
      if (var9 + 8 > this.v.length) {
         this.v = Arrays.copyOf(this.v, this.v.length * 2);
      }

      float[] var10 = this.v;
      var10[var9] = var1;
      var10[var9 + 1] = var2;
      var10[var9 + 2] = var3;
      var10[var9 + 3] = var4;
      var10[var9 + 4] = var5;
      var10[var9 + 5] = var6;
      var10[var9 + 6] = var7;
      var10[var9 + 7] = var8;
      this.w++;
   }

   private void a(float var1, float var2, float var3, float var4, float var5, float var6) {
      this.w = 0;
      byte var7 = 3;
      byte var8 = 3;
      float var9 = this.c * 6.0F;
      int var10 = (int)var9;
      float var11 = var9 - var10;
      float var12 = (float) (Math.PI * 2);

      for (int var13 = 0; var13 < var7; var13++) {
         float var14 = this.c * 1.3F + (float)var13 / var7;
         int var15 = (int)Math.floor(var14);
         float var16 = var14 - var15;
         float var17 = net.minecraft.util.Mth.clamp(var16 / 0.08F, 0.0F, 1.0F);
         float var18 = 1.0F - net.minecraft.util.Mth.clamp((var16 - 0.42F) / 0.3F, 0.0F, 1.0F);
         float var19 = net.minecraft.util.Mth.clamp(0.55F + 0.45F * a(var13, 900, 0, var10, var11), 0.0F, 1.0F);
         float var20 = var17 * var18 * var19;
         if (!(var20 <= 0.01F)) {
            float var21 = var6 * var20;
            float var22 = this.c * 0.9F;
            float var23 = var3 * 0.16F * (float)Math.sin(this.c * 1.7F + var13 * 2.1F);
            float var24 = a(var13, 11, var15) * (float) Math.PI;
            float var25 = 0.6F + 0.5F * Math.abs(a(var13, 12, var15));
            float var26 = a(var13, 13, var15) >= 0.0F ? 1.0F : -1.0F;
            float var27 = var2 + var3 * (0.85F + 0.05F * a(var13, 14, var15));
            float var28 = var3 * 0.67F;
            float var29 = var5 * (1.0F + 0.12F * a(var13, 15, var15));
            float var30 = 0.0F;
            float var31 = 0.0F;
            float var32 = 0.0F;

            for (int var33 = 0; var33 <= var8; var33++) {
               float var34 = (float)var33 / var8;
               float var35 = var24 + var22 + var26 * var25 * var12 * var34;
               float var36 = var1 + (float)Math.cos(var35) * var29;
               float var37 = var4 + (float)Math.sin(var35) * var29;
               float var38 = var27 - var28 * var34 + var23;
               if (var33 > 0) {
                  int var39 = (var13 * 131 + var33) * 17 + var15 * 101 | 1;
                  this.a(var30, var31, var32, var36, var38, var37, 4, var21, var21, var39, 0, var10, var11);
               }

               var30 = var36;
               var31 = var38;
               var32 = var37;
            }
         }
      }
   }

   private void a(
      float var1, float var2, float var3, float var4, float var5, float var6, int var7, float var8, float var9, int var10, int var11, int var12, float var13
   ) {
      float var14 = var4 - var1;
      float var15 = var5 - var2;
      float var16 = var6 - var3;
      float var17 = (float)Math.sqrt(var14 * var14 + var15 * var15 + var16 * var16);
      if (var7 > 0 && var17 >= 1.0E-4F) {
         float var18 = var14 / var17;
         float var19 = var15 / var17;
         float var20 = var16 / var17;
         float var21 = Math.abs(var19) < 0.9F ? 0.0F : 1.0F;
         float var22 = Math.abs(var19) < 0.9F ? 1.0F : 0.0F;
         float var23 = -var20 * var22;
         float var24 = var20 * var21;
         float var25 = var18 * var22 - var19 * var21;
         float var26 = (float)Math.sqrt(var23 * var23 + var24 * var24 + var25 * var25);
         if (var26 < 1.0E-5F) {
            var26 = 1.0F;
         }

         var23 /= var26;
         var24 /= var26;
         var25 /= var26;
         float var27 = var19 * var25 - var20 * var24;
         float var28 = var20 * var23 - var18 * var25;
         float var29 = var18 * var24 - var19 * var23;
         float var30 = a(var10, 0, 0, var12, var13);
         float var31 = a(var10, 1, 0, var12, var13);
         float var32 = var17 * 0.3F;
         float var33 = (var1 + var4) * 0.5F + (var23 * var30 + var27 * var31) * var32;
         float var34 = (var2 + var5) * 0.5F + (var24 * var30 + var28 * var31) * var32;
         float var35 = (var3 + var6) * 0.5F + (var25 * var30 + var29 * var31) * var32;
         float var36 = (var8 + var9) * 0.5F;
         this.a(var1, var2, var3, var33, var34, var35, var7 - 1, var8, var36, var10 * 2 + 7, var11, var12, var13);
         this.a(var33, var34, var35, var4, var5, var6, var7 - 1, var36, var9, var10 * 2 + 9, var11, var12, var13);
         if (var11 < 2 && var7 >= 2 && a(var10, 2, 0, var12, var13) > 0.45F) {
            float var37 = a(var10, 3, 0, var12, var13);
            float var38 = a(var10, 4, 0, var12, var13);
            float var39 = var18 * 0.4F + var23 * var37 + var27 * var38;
            float var40 = var19 * 0.4F + var24 * var37 + var28 * var38;
            float var41 = var20 * 0.4F + var25 * var37 + var29 * var38;
            float var42 = (float)Math.sqrt(var39 * var39 + var40 * var40 + var41 * var41);
            if (var42 < 1.0E-5F) {
               var42 = 1.0F;
            }

            float var43 = var17 * 0.65F;
            this.a(
               var33,
               var34,
               var35,
               var33 + var39 / var42 * var43,
               var34 + var40 / var42 * var43,
               var35 + var41 / var42 * var43,
               var7 - 1,
               var36 * 0.7F,
               0.0F,
               var10 * 3 + 13,
               var11 + 1,
               var12,
               var13
            );
         }
      } else {
         this.a(var1, var2, var3, var4, var5, var6, var8, var9);
      }
   }

   private static float a(int var0, int var1, int var2, int var3, float var4) {
      float var5 = a(var0, var1, var3 * 4 + var2);
      float var6 = a(var0, var1, (var3 + 1) * 4 + var2);
      float var7 = var4 * var4 * (3.0F - 2.0F * var4);
      return var5 + (var6 - var5) * var7;
   }

   private static float a(int var0, int var1, int var2) {
      int var3 = var0 * 374761393 + var1 * 668265263 + var2 * 1274126177;
      var3 = (var3 ^ var3 >>> 13) * 1274126177;
      var3 ^= var3 >>> 16;
      return (var3 & 65535) / 32768.0F - 1.0F;
   }

}
