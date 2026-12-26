package zako.opt.entity;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.Submit;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.UvMapping;
import org.lwjgl.system.MemoryStack;
import zako.opt.mixin.entity.ModelFeatureRendererInvoker;
import zako.opt.mixin.entity.RenderTypeFeatureRendererInvoker;

public final class ParallelModelHook {
    private static final List<ParallelModels.Job> JOBS = new ArrayList<>();

    public static boolean buildGroup(ModelFeatureRenderer renderer, List<Submit<?>> submits) {
        if (ParallelModels.enabled() && submits.size() >= 24) {
            JOBS.clear();
            ParallelModels.begin();

            try {
                for (Submit<?> s : submits) {
                    UvMapping uv = s.uvMapping();
                    JOBS.add(
                        s.sheetedDecalPose() != null
                                || s.renderType().format() != ParallelModels.FORMAT
                                || AnimFreeze.freezes(s.state(), s.pose().pose())
                                || uv != null && !(uv instanceof TextureAtlasSprite)
                            ? null
                            : ParallelModels.add(s.model(), s.state(), s.pose(), s.lightCoords(), s.overlayCoords(), s.tintedColor(), (TextureAtlasSprite)uv)
                    );
                }
            } finally {
                ParallelModels.end();
            }

            RenderTypeFeatureRendererInvoker obj = (RenderTypeFeatureRendererInvoker)renderer;
            ModelFeatureRendererInvoker modelFeatureRendererInvoker = (ModelFeatureRendererInvoker)renderer;

            try (MemoryStack memoryStack = MemoryStack.stackPush()) {
                for (int k = 0; k < submits.size(); k++) {
                    Submit<?> s = submits.get(k);
                    ParallelModels.Job job = JOBS.get(k);
                    if (job == null || !ParallelModels.emit(job, obj.zakoopt$vertexBuilder(s.renderType()), memoryStack)) {
                        modelFeatureRendererInvoker.zakoopt$prepareModel(s);
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Generated
    private ParallelModelHook() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
