package zako.opt.feature.render;

import zako.opt.bench.BenchView;
import zako.opt.feature.Feature;
import zako.opt.feature.FeatureData;
import zako.opt.feature.FeatureGroup;
import zako.opt.feature.Features;

@FeatureData(
    key = "ring_zero_copy",
    group = FeatureGroup.RENDER,
    mixins = {"gl.BatchableBufferSourceMixin", "gl.BufferUploaderMixin"},
    bench = BenchView.OVERVIEW
)
public class RingZeroCopyFeature extends Feature {
    @Override
    public String blocked() {
        return Features.shaders() ? "Iris" : null;
    }
}
