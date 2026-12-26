package zako.opt;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class MixinPlugin implements IMixinConfigPlugin {
    public static final boolean SODIUM = Platform.isModLoaded("sodium");
    public static final boolean VULKAN = Platform.isModLoaded("vulkanmod");
    public static final boolean POLYDIUM = Platform.isModLoaded("polydium");
    public static final boolean ASYNC_PARTICLES = Platform.isModLoaded("asyncparticles");
    private static final List<String> PARTICLE_MIXINS = List.of("particle.ParticleEngineParallelMixin", "particle.QuadParticleGroupMixin");
    public static final boolean LUNAR = MixinPlugin.class.getClassLoader().getResource("com/moonsworth/lunar/genesis/Genesis.class") != null;
    private static final List<String> LUNAR_MIXINS = List.of(
        "gl.LunarMultiDrawMixin", "gl.LunarSodiumMultiDrawMixin", "block.BlockEntityRenderDispatcherCullMixin"
    );
    private static final List<String> NO_LUNAR_MIXINS = List.of("block.BlockEntityRenderDispatcherCullWrapMixin");
    public static final boolean NEOFORGE = MixinPlugin.class.getClassLoader().getResource("net/fabricmc/loader/api/FabricLoader.class") == null;
    private static final List<String> NEOFORGE_OFF = List.of(
        "block.BlockEntityRenderDispatcherCullWrapMixin",
        "block.BlockEntityRenderDispatcherMixin",
        "block.BlockEntityRenderStatePoolMixin",
        "block.LevelRendererCrackTessMixin"
    );
    private static final List<String> NEOFORGE_ONLY = List.of("block.NeoBlockEntityRenderDispatcherMixin", "block.NeoLevelRendererCrackMixin");
    public static final List<String> SODIUM_MIXINS = List.of(
        "entity.SodiumEntityRendererMixin",
        "entity.SodiumBakedModelEncoderMixin",
        "gl.VertexConsumerUtilsMixin",
        "block.NonTerrainBlockRenderContextMixin",
        "block.SodiumChestMeshMixin",
        "block.SodiumSignMeshMixin",
        "gl.LunarSodiumMultiDrawMixin",
        "gl.SodiumOcclusionCullMixin",
        "gl.SodiumTerrainTimerMixin",
        "block.SodiumLeafCullMixin",
        "block.SodiumLeafCullOldMixin",
        "block.SodiumFarLeavesMixin",
        "gl.SodiumCubicSamplerMixin",
        "gl.SodiumSerializerCacheMixin"
    );
    public static final boolean CREATE = NEOFORGE && Platform.isModLoaded("create");
    private static final List<String> CREATE_MIXINS = List.of(
        "block.CreateFactoryPanelMixin",
        "block.CreateValueBoxMixin",
        "block.CreateBeltMixin",
        "block.CreatePackageAddressMixin",
        "block.CreateFarTickMixin",
        "block.CreateLevelTickersMixin",
        "block.CreateCouplingMixin",
        "block.CreateDoorMixin",
        "block.CreateBoundTickerAccessor",
        "block.CreateRebindableTickerAccessor",
        "block.CreateFrustumAccessor",
        "block.CreateBogeyAccessor",
        "block.CreateDoorAccessor"
    );
    private static final List<String> NO_SODIUM_MIXINS = List.of("entity.ModelPartFastMixin");
    private static final List<String> RING_MIXINS = List.of(
        "gl.BatchableBufferSourceMixin", "gl.BufferUploaderMixin", "gl.ByteBufferBuilderMixin", "gl.ByteBufferBuilderPoolMixin", "gl.RenderTypeDrawMixin"
    );
    private static final String OLD_LEAF_CULL_TARGET = "net/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockOcclusionCache.class";
    private static boolean modsAdded;

    @Override
    public List<String> getMixins() {
        if (modsAdded) {
            return null;
        }

        modsAdded = true;
        return Stream.concat(
                SODIUM ? SODIUM_MIXINS.stream().filter(((Predicate)((_p0) -> MixinPlugin.lmb_getMixins_0((String)_p0)))) : Stream.empty(), CREATE ? CREATE_MIXINS.stream() : Stream.empty()
            )
            .filter(((Predicate)((_p0) -> MixinPlugin.built((String)_p0))))
            .toList();
    }

    public static boolean built(String mixin) {
        return MixinPlugin.class.getClassLoader().getResource("zako/opt/mixin/" + mixin.replace('.', '/') + ".class") != null;
    }

    public static boolean applies(String mixin) {
        return built(mixin) && (SODIUM || !SODIUM_MIXINS.contains(mixin)) && (CREATE || !CREATE_MIXINS.contains(mixin)) && allowed(mixin);
    }

    private static boolean allowed(String mixin) {
        return (!VULKAN || !openGl(mixin))
            && (!SODIUM || !NO_SODIUM_MIXINS.contains(mixin))
            && (LUNAR || !LUNAR_MIXINS.contains(mixin))
            && (!LUNAR || !NO_LUNAR_MIXINS.contains(mixin))
            && (!NEOFORGE || !NEOFORGE_OFF.contains(mixin))
            && (NEOFORGE || !NEOFORGE_ONLY.contains(mixin))
            && (!POLYDIUM || !mixin.equals("entity.ModelResetPoseMixin"))
            && (!ASYNC_PARTICLES || !PARTICLE_MIXINS.contains(mixin));
    }

    private static boolean openGl(String mixin) {
        return mixin.startsWith("gl.Gl")
            || RING_MIXINS.contains(mixin)
            || mixin.startsWith("hud.") && !mixin.equals("hud.ChatComponentBatchMixin")
            || mixin.endsWith("TimerMixin")
            || mixin.equals("gl.RenderTargetBlitMixin")
            || mixin.equals("gl.GameRendererScaleMixin");
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return allowed(mixinClassName.substring("zako.opt.mixin.".length()));
    }

    @Override
    public void onLoad(String mixinPackage) {
        LogSanitizer.install();
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        GuardWeaver.weave(targetClass, mixinClassName, mixinInfo);
    }

    private static boolean lmb_getMixins_0(String m) {
        return (LUNAR || !LUNAR_MIXINS.contains(m))
            && (
                !m.equals("block.SodiumLeafCullOldMixin")
                    || MixinPlugin.class
                            .getClassLoader()
                            .getResource("net/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockOcclusionCache.class")
                        != null
            );
    }

}
