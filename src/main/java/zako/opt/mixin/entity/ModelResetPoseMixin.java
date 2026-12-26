package zako.opt.mixin.entity;

import java.util.List;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Model.class)
public class ModelResetPoseMixin {
    @Shadow
    @Final
    private List<ModelPart> allParts;

    @Overwrite
    public final void resetPose() {
        List<ModelPart> parts = this.allParts;
        int i = 0;

        for (int n = parts.size(); i < n; i++) {
            parts.get(i).resetPose();
        }
    }
}
