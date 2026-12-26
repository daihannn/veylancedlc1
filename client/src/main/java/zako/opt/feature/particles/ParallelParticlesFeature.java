package zako.opt.feature.particles;

import zako.opt.ZakoOptConfig;
import zako.opt.bench.BenchView;
import zako.opt.feature.Feature;
import zako.opt.feature.FeatureData;
import zako.opt.feature.FeatureGroup;
import zako.opt.feature.Features;

@FeatureData(
    key = "parallel_particles",
    group = FeatureGroup.PARTICLES,
    mixins = {"particle.QuadParticleGroupMixin", "particle.ParticleEngineParallelMixin"},
    bench = BenchView.HOLOGRAMS
)
public class ParallelParticlesFeature extends Feature {
    public boolean vertices;

    @Override
    public String blocked() {
        return ZakoOptConfig.CORES < 4 ? "zakoopt.blocked.cpu" : null;
    }

    @Override
    public void refresh() {
        String p = System.getProperty(this.property());
        this.on = Features.active && (p == null ? this.value && this.blocked() == null : p.equals("true") || p.equals("auto") && this.blocked() == null);
        this.vertices = this.on && this.flag("parallelvertices", true);
    }
}
