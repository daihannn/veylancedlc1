package zako.opt.feature.blocks;

import zako.opt.MixinPlugin;
import zako.opt.bench.BenchView;
import zako.opt.feature.Feature;
import zako.opt.feature.FeatureData;
import zako.opt.feature.FeatureGroup;
import zako.opt.feature.Features;

@FeatureData(
    key = "block_entity_cache",
    group = FeatureGroup.BLOCKS,
    mixins = {"block.ChestRendererMixin", "block.SodiumChestMeshMixin"},
    bench = BenchView.BLOCKS
)
public class BlockEntityCacheFeature extends Feature {
    private static final boolean MESH = MixinPlugin.applies("block.SodiumChestMeshMixin");
    public boolean chestMesh;

    @Override
    public void refresh() {
        super.refresh();
        boolean was = this.chestMesh;
        this.chestMesh = this.on && MESH && this.flag("block_entity_cache.chest_mesh", this.value) && !Features.shaders();
        if (was != this.chestMesh) {
            Features.terrainChanged = true;
        }
    }
}
