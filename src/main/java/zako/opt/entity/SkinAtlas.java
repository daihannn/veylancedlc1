package zako.opt.entity;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.backend.opengl.GlTexture;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL43C;
import zako.opt.MixinPlugin;

public final class SkinAtlas {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("zakoopt", "skin_atlas");
    private static final int SIZE = 1024;
    private static final int SKIN = 64;
    private static final int PER_ROW = 16;
    private static final Map<Identifier, SkinAtlas.Slot> SLOTS = new LinkedHashMap<>(64, 0.75F, true);
    private static final ArrayDeque<Integer> FREE = new ArrayDeque<>();
    private static AtlasTexture texture;
    private static NativeImage placeholder;
    private static long frame;
    private static Boolean supported;

    public static void endFrame() {
        frame++;
    }

    public static TextureAtlasSprite sprite(Identifier skin) {
        GpuTexture source = Minecraft.getInstance().getTextureManager().getTexture(skin).getTexture();
        if (source instanceof GlTexture src && source.getWidth(0) == 64 && source.getHeight(0) == 64 && !source.isClosed()) {
            if (supported == null) {
                supported = !MixinPlugin.VULKAN && (GL.getCapabilities().OpenGL43 || GL.getCapabilities().GL_ARB_copy_image);
            }

            if (!supported) {
                return null;
            }

            if (texture == null) {
                texture = new AtlasTexture("zakoopt skin atlas", 1024);
                Minecraft.getInstance().getTextureManager().register(ID, texture);
                placeholder = new NativeImage(1, 1, false);

                for (int i = 0; i < 256; i++) {
                    FREE.add(i);
                }
            }

            SkinAtlas.Slot slot = SLOTS.get(skin);
            if (slot == null) {
                slot = allocate(skin);
                if (slot == null) {
                    return null;
                }
            }

            if (slot.source != source) {
                int x = slot.index % 16 * 64;
                int y = slot.index / 16 * 64;
                GL43C.glCopyImageSubData(src.glId(), 3553, 0, 0, 0, 0, ((GlTexture)texture.getTexture()).glId(), 3553, 0, x, y, 0, 64, 64, 1);
                slot.source = source;
            }

            slot.lastFrame = frame;
            return slot.sprite;
        } else {
            return null;
        }
    }

    private static SkinAtlas.Slot allocate(Identifier skin) {
        Integer index = FREE.poll();
        if (index == null) {
            Iterator<Entry<Identifier, SkinAtlas.Slot>> eldest = SLOTS.entrySet().iterator();
            SkinAtlas.Slot victim = eldest.next().getValue();
            if (victim.lastFrame == frame) {
                return null;
            }

            eldest.remove();
            index = victim.index;
        }

        int x = index % 16 * 64;
        int y = index / 16 * 64;
        SkinAtlas.Slot slot = new SkinAtlas.Slot(index, new AtlasSprite(ID, AtlasSprite.contents(skin, 64, placeholder), 1024, x, y));
        SLOTS.put(skin, slot);
        return slot;
    }

    @Generated
    private SkinAtlas() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static final class Slot {
        final int index;
        final TextureAtlasSprite sprite;
        GpuTexture source;
        long lastFrame;

        Slot(int index, TextureAtlasSprite sprite) {
            this.index = index;
            this.sprite = sprite;
        }
    }
}
