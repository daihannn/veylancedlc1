package zako.opt.feature.blocks;

import zako.opt.feature.Feature;
import zako.opt.feature.FeatureData;
import zako.opt.feature.FeatureGroup;
import zako.opt.feature.Features;

@FeatureData(
    key = "fewer_allocations",
    group = FeatureGroup.MEMORY,
    mixins = {"block.BlockEntityRenderStatePoolMixin", "entity.SubmitPosePoolMixin", "gl.BatchableBufferSourceSetPoolMixin", "entity.ModelPartChildrenMixin"}
)
public class FewerAllocationsFeature extends Feature {
    @Override
    public String blocked() {
        return Features.shaders() ? "Iris" : null;
    }
}
