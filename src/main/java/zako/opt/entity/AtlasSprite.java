package zako.opt.entity;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.Identifier;

public class AtlasSprite extends TextureAtlasSprite {
    public AtlasSprite(Identifier atlas, SpriteContents contents, int atlasSize, int x, int y) {
        super(atlas, contents, atlasSize, atlasSize, x, y, 0);
    }

    public static SpriteContents contents(Identifier id, int size, NativeImage image) {
        return new SpriteContents(id, new FrameSize(size, size), image);
    }
}
