package zako.opt.feature.blocks;

import zako.opt.bench.BenchView;
import zako.opt.feature.Feature;
import zako.opt.feature.FeatureData;
import zako.opt.feature.FeatureGroup;

@FeatureData(key = "micro_opts", group = FeatureGroup.BLOCKS, bench = BenchView.OVERVIEW)
public class MicroOptsFeature extends Feature {
    public boolean stableResults;
    public boolean fewerChecks;
    public boolean texBufferOnce;
    public boolean sharedItemBounds;
    public boolean fastCubes;
    public boolean spawnerMobMesh;

    @Override
    public void refresh() {
        super.refresh();
        this.stableResults = this.flag("micro_opts.stable_results", this.value);
        this.fewerChecks = this.flag("micro_opts.fewer_checks", this.value);
        this.texBufferOnce = this.flag("micro_opts.tex_buffer_once", this.value);
        this.sharedItemBounds = this.flag("micro_opts.shared_item_bounds", this.value);
        this.fastCubes = this.flag("micro_opts.fast_cubes", true);
        this.spawnerMobMesh = this.flag("micro_opts.spawner_mob_mesh", true);
    }
}
