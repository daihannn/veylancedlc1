package ru.veylance.client.gui.imported.atmosphere;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class AtmosphereB implements AutoCloseable {
   private final float[] b = new float[4096];
   private final float[] c = new float[4096];
   private final int[] d = new int[4096];
   private final boolean[] e = new boolean[4096];
   private final MutableBlockPos f = new MutableBlockPos();
   private DynamicTexture g;
   private ClientLevel h;
   private long l;
   private int i;
   private int j;
   private int k;
   public static final int a = 64;

   public void a(Vec3 var1) {
      Minecraft var2 = Minecraft.getInstance();
      ClientLevel var3 = var2.level;
      if (var3 != null) {
         int var4 = Mth.floor(var1.x) - 32;
         int var5 = Mth.floor(var1.z) - 32;
         long var6 = System.nanoTime();
         if (var3 != this.h || var4 != this.i || var5 != this.j || var6 - this.l >= 250000000L) {
            this.h = var3;
            this.i = var4;
            this.j = var5;
            this.k = var3.getMinY();
            if (this.g == null) {
               this.g = new DynamicTexture(() -> "recoin:system_atmosphere_columns", new NativeImage(64, 64, true));
            }

            NativeImage var8 = this.g.getPixels();
            if (var8 != null) {
               for (int var9 = 0; var9 < 64; var9++) {
                  for (int var10 = 0; var10 < 64; var10++) {
                     int var11 = var4 + var10;
                     int var12 = var5 + var9;
                     int var13 = var9 * 64 + var10;
                     this.e[var13] = var3.getChunkSource().hasChunk(var11 >> 4, var12 >> 4);
                     if (!this.e[var13]) {
                        this.d[var13] = 0;
                        var8.setPixel(var10, var9, 0);
                     } else {
                        int var14 = var3.getHeight(Types.MOTION_BLOCKING, var11, var12);
                        int var15 = var3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var11, var12);
                        BlockState var16 = var3.getBlockState(this.f.set(var11, var14 - 1, var12));
                        int var17 = var16.is(BlockTags.LEAVES) ? 3 : (!var16.getFluidState().isEmpty() ? 2 : 1);
                        this.b[var13] = var14;
                        this.c[var13] = var15;
                        this.d[var13] = var17;
                        int var18 = Mth.clamp(Math.round((var14 - this.k) * 16.0F), 0, 8191);
                        int var19 = Mth.clamp(Math.round((var15 - this.k) * 16.0F), 0, 8191);
                        int var20 = var18 & 0xFF;
                        int var21 = var18 >>> 8 | var17 << 5;
                        int var22 = var19 & 0xFF;
                        int var23 = var19 >>> 8 | 128;
                        var8.setPixel(var10, var9, var23 << 24 | var20 << 16 | var21 << 8 | var22);
                     }
                  }
               }

               this.g.upload();
               this.l = var6;
            }
         }
      }
   }

   public int a() {
      return this.i;
   }

   public int b() {
      return this.j;
   }

   public int c() {
      return this.k;
   }

   public boolean d() {
      return this.g != null && this.h == Minecraft.getInstance().level;
   }

   public GpuTextureView e() {
      return this.g == null ? null : this.g.getTextureView();
   }

   public float a(int var1, int var2) {
      int var3 = this.c(var1, var2);
      return var3 >= 0 && this.e[var3] ? this.c[var3] : Float.NaN;
   }

   public int b(int var1, int var2) {
      int var3 = this.c(var1, var2);
      return var3 >= 0 && this.e[var3] ? this.d[var3] : 0;
   }

   private int c(int var1, int var2) {
      int var3 = var1 - this.i;
      int var4 = var2 - this.j;
      return var3 >= 0 && var4 >= 0 && var3 < 64 && var4 < 64 ? var4 * 64 + var3 : -1;
   }

   @Override
   public void close() {
      if (this.g != null) {
         this.g.close();
      }

      this.g = null;
      this.h = null;
      this.l = 0L;
   }
}
