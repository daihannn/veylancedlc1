package zako.opt.feature.blocks;

import zako.opt.feature.Feature;
import zako.opt.feature.FeatureData;
import zako.opt.feature.FeatureGroup;
import zako.opt.feature.Features;

@FeatureData(key = "leaf_cull", group = FeatureGroup.BLOCKS, mixins = {"block.SodiumLeafCullMixin", "block.SodiumLeafCullOldMixin"})
public class LeafCullFeature extends Feature {
    @Override
    public void refresh() {
        boolean was = this.on;
        super.refresh();
        if (was != this.on) {
            Features.terrainChanged = true;
        }
    }
}
