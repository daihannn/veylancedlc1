package ru.veylance.mixin;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.AltModelBlockRendererImpl", remap = false)
public abstract class AltModelBlockRendererImplMixin {
    @Shadow
    private BlockAndTintGetter level;
    @Shadow
    private BlockPos pos;
    @Shadow
    private BlockState blockState;
    @Unique
    private static final int VEYLANCE_SNOW_TOP = 65536;
    @Unique
    private static final int VEYLANCE_SNOW_RIM = 1;

    @Inject(method = "transform", at = @At("RETURN"))
    private void hf13fa(MutableQuadView mutableQuadView, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && this.level instanceof RenderSectionRegion) {
            int obj = this.veylance$snowSurface(mutableQuadView);

            for (int i = 0; i < 4; i++) {
                int obj2 = mutableQuadView.lightmap(i);
                mutableQuadView.lightmap(i, obj2 & -65538 | obj);
            }
        }
    }

    @Unique
    private int veylance$snowSurface(MutableQuadView mutableQuadView) {
        float obj = mutableQuadView.faceNormal().y();
        boolean flag = obj >= 0.95F;
        if ((flag || !(Math.abs(obj) > 0.04F)) && this.blockState.getFluidState().isEmpty()) {
            BlockPos obj2 = this.pos.above();
            if (this.level.getBrightness(LightLayer.SKY, obj2) != 15) {
                return 0;
            }

            BlockState blockState = this.level.getBlockState(obj2);
            if (blockState.getFluidState().isEmpty() && !blockState.isCollisionShapeFullBlock(this.level, obj2)) {
                if (!flag) {
                    if (!this.blockState.isCollisionShapeFullBlock(this.level, this.pos)) {
                        return 0;
                    }

                    float obj3 = SectionPos.sectionRelative(this.pos.getY()) + 1;
                    int i = 0;

                    for (int i2 = 0; i2 < 4; i2++) {
                        if (Math.abs(mutableQuadView.y(i2) - obj3) < 1.0E-4F) {
                            i++;
                        }
                    }

                    return i >= 2 ? 1 : 0;
                } else {
                    return !this.blockState.is(Blocks.SNOW) && this.blockState.getCollisionShape(this.level, this.pos).isEmpty() ? 0 : 65536;
                }
            } else {
                return 0;
            }
        } else {
            return 0;
        }
    }
}
