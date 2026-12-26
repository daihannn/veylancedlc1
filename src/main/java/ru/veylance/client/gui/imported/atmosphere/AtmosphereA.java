package ru.veylance.client.gui.imported.atmosphere;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;

public final class AtmosphereA implements AutoCloseable {
   private final Map<String, Integer> a = new LinkedHashMap<>();
   private final ByteBuffer b;

   public AtmosphereA() {
      try {
         try (InputStream var1 = this.getClass().getResourceAsStream("/assets/veylance/imported/recoin/atmosphere/systemdlc/uniforms.json")) {
            if (var1 == null) {
               throw new IllegalStateException("Missing atmosphere uniform layout");
            }

            JsonObject var2 = JsonParser.parseReader(new InputStreamReader(var1, StandardCharsets.UTF_8)).getAsJsonObject();

            for (JsonElement var4 : var2.getAsJsonArray("uniforms")) {
               JsonObject var5 = var4.getAsJsonObject();
               this.a.put(var5.get("name").getAsString(), var5.get("offset").getAsInt());
            }

            this.b = MemoryUtil.memAlloc(var2.get("size").getAsInt());
         }
      } catch (Exception var8) {
         throw new IllegalStateException("Unable to read atmosphere uniform layout", var8);
      }
   }

   public void a() {
      MemoryUtil.memSet(MemoryUtil.memAddress(this.b), 0, this.b.capacity());
   }

   public void a(String var1, float... var2) {
      this.a(var1, var2, 0, var2.length);
   }

   public void a(String var1, float[] var2, int var3, int var4) {
      Objects.checkFromIndexSize(var3, var4, var2.length);
      int var5 = this.b(var1);

      for (int var6 = 0; var6 < var4; var6++) {
         float var7 = var2[var3 + var6];
         this.b.putFloat(var5 + var6 * 4, Float.isFinite(var7) ? var7 : 0.0F);
      }
   }

   public void b(String var1, float[] var2) {
      this.a(var1, var2);
   }

   public void a(String var1, Matrix4f var2) {
      var2.get(this.b(var1), this.b);
   }

   public float a(String var1) {
      return this.b.getFloat(this.b(var1));
   }

   public ByteBuffer b() {
      return this.b.clear();
   }

   private int b(String var1) {
      Integer var2 = this.a.get(var1);
      if (var2 == null) {
         throw new IllegalArgumentException("Unknown atmosphere uniform: " + var1);
      } else {
         return var2;
      }
   }

   @Override
   public void close() {
      MemoryUtil.memFree(this.b);
   }
}
