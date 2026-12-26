package zako.opt.feature.render;

import zako.opt.ZakoOptConfig;
import zako.opt.bench.BenchView;
import zako.opt.feature.Feature;
import zako.opt.feature.FeatureData;
import zako.opt.feature.FeatureGroup;
import zako.opt.feature.Features;
import zako.opt.feature.Setting;
import zako.opt.gl.RingAutoTune;

@FeatureData(
    key = "immediate_ring",
    group = FeatureGroup.RENDER,
    mixins = {"gl.BatchableBufferSourceMixin", "gl.BufferUploaderMixin"},
    bench = BenchView.OVERVIEW
)
public class ImmediateRingFeature extends Feature {
    @Setting(key = "immediate_ring_force")
    public boolean force = false;

    public boolean forced() {
        return System.getProperty(this.property()) != null || this.force;
    }

    @Override
    public void refresh() {
        boolean forced = this.forced();
        if (Features.active && this.value && !forced && ZakoOptConfig.RING_PRESENT) {
            RingAutoTune.frame();
        }

        this.on = this.flag(this.value) && (forced || RingAutoTune.ringAllowed());
    }
}
