package zako.opt.feature;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import net.irisshaders.iris.api.v0.IrisApi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.Exceptions;
import zako.opt.ZakoOptConfig;
import zako.opt.block.Terrain;
import zako.opt.feature.blocks.BlockEntityCacheFeature;
import zako.opt.feature.blocks.BlockEntityEarlyCullFeature;
import zako.opt.feature.blocks.CrackCacheFeature;
import zako.opt.feature.blocks.FarLeavesFeature;
import zako.opt.feature.blocks.FewerAllocationsFeature;
import zako.opt.feature.blocks.LeafCullFeature;
import zako.opt.feature.blocks.LookupCachesFeature;
import zako.opt.feature.blocks.MicroOptsFeature;
import zako.opt.feature.blocks.MovingBlockCacheFeature;
import zako.opt.feature.blocks.MovingBlockFlatLightFeature;
import zako.opt.feature.blocks.SignCacheFeature;
import zako.opt.feature.create.CreateAddressesFeature;
import zako.opt.feature.create.CreateCouplingsFeature;
import zako.opt.feature.create.CreateDoorsFeature;
import zako.opt.feature.create.CreateFarTickFeature;
import zako.opt.feature.create.CreateItemsFeature;
import zako.opt.feature.create.CreatePathsFeature;
import zako.opt.feature.items.EntityAnimFreezeFeature;
import zako.opt.feature.items.EntityLodFeature;
import zako.opt.feature.items.ItemLodFeature;
import zako.opt.feature.items.ItemSingleCopyFeature;
import zako.opt.feature.items.ParallelModelsFeature;
import zako.opt.feature.items.PlayerLodFeature;
import zako.opt.feature.items.RestingItemsFeature;
import zako.opt.feature.items.StatePoolFeature;
import zako.opt.feature.particles.ParallelParticlesFeature;
import zako.opt.feature.particles.ParticleLightFeature;
import zako.opt.feature.particles.ParticleLodFeature;
import zako.opt.feature.particles.ParticlePhysicsFeature;
import zako.opt.feature.render.CorePinFeature;
import zako.opt.feature.render.DisplayCullFeature;
import zako.opt.feature.render.FastBlitFeature;
import zako.opt.feature.render.FboShareFeature;
import zako.opt.feature.render.FrameFenceFeature;
import zako.opt.feature.render.ImmediateRingFeature;
import zako.opt.feature.render.LazyClearFeature;
import zako.opt.feature.render.LunarMultiDrawFeature;
import zako.opt.feature.render.NoEntitySortFeature;
import zako.opt.feature.render.NoItemSortFeature;
import zako.opt.feature.render.OcclusionCullFeature;
import zako.opt.feature.render.OutlineSkipFeature;
import zako.opt.feature.render.RenderScaleFeature;
import zako.opt.feature.render.RingZeroCopyFeature;
import zako.opt.feature.render.SkinAtlasFeature;
import zako.opt.feature.render.WriterCacheFeature;
import zako.opt.feature.spawners.SpawnerCullFeature;
import zako.opt.feature.spawners.SpawnerReplayFeature;
import zako.opt.feature.spawners.SpawnerTickCacheFeature;
import zako.opt.feature.ui.BidiCacheFeature;
import zako.opt.feature.ui.GuiAnimatedItemsFeature;
import zako.opt.feature.ui.HudCacheFeature;
import zako.opt.feature.ui.PreparedTextCacheFeature;
import zako.opt.feature.ui.UpdateCheckFeature;

public final class Features {
    @Generated
    private static final Logger log = LoggerFactory.getLogger("zakoopt");
    private static final List<Feature> LIST = new ArrayList<>();
    public static final CorePinFeature CORE_PIN = add(new CorePinFeature());
    public static final FrameFenceFeature FRAME_FENCE = add(new FrameFenceFeature());
    public static final LunarMultiDrawFeature LUNAR_MULTIDRAW = add(new LunarMultiDrawFeature());
    public static final LazyClearFeature LAZY_CLEAR = add(new LazyClearFeature());
    public static final NoEntitySortFeature NO_ENTITY_SORT = add(new NoEntitySortFeature());
    public static final NoItemSortFeature NO_ITEM_SORT = add(new NoItemSortFeature());
    public static final SkinAtlasFeature SKIN_ATLAS = add(new SkinAtlasFeature());
    public static final WriterCacheFeature WRITER_CACHE = add(new WriterCacheFeature());
    public static final FboShareFeature FBO_SHARE = add(new FboShareFeature());
    public static final OutlineSkipFeature OUTLINE_SKIP = add(new OutlineSkipFeature());
    public static final DisplayCullFeature DISPLAY_CULL = add(new DisplayCullFeature());
    public static final ImmediateRingFeature IMMEDIATE_RING = add(new ImmediateRingFeature());
    public static final RingZeroCopyFeature RING_ZERO_COPY = add(new RingZeroCopyFeature());
    public static final FastBlitFeature FAST_BLIT = add(new FastBlitFeature());
    public static final RenderScaleFeature RENDER_SCALE = add(new RenderScaleFeature());
    public static final OcclusionCullFeature OCCLUSION_CULL = add(new OcclusionCullFeature());
    public static final ItemLodFeature ITEM_LOD = add(new ItemLodFeature());
    public static final ItemSingleCopyFeature ITEM_SINGLE_COPY = add(new ItemSingleCopyFeature());
    public static final RestingItemsFeature RESTING_ITEMS = add(new RestingItemsFeature());
    public static final ParallelModelsFeature PARALLEL_MODELS = add(new ParallelModelsFeature());
    public static final StatePoolFeature STATE_POOL = add(new StatePoolFeature());
    public static final EntityLodFeature ENTITY_LOD = add(new EntityLodFeature());
    public static final PlayerLodFeature PLAYER_LOD = add(new PlayerLodFeature());
    public static final EntityAnimFreezeFeature ENTITY_ANIM_FREEZE = add(new EntityAnimFreezeFeature());
    public static final SpawnerCullFeature SPAWNER_CULL = add(new SpawnerCullFeature());
    public static final SpawnerTickCacheFeature SPAWNER_TICK_CACHE = add(new SpawnerTickCacheFeature());
    public static final SpawnerReplayFeature SPAWNER_REPLAY = add(new SpawnerReplayFeature());
    public static final LeafCullFeature LEAF_CULL = add(new LeafCullFeature());
    public static final FarLeavesFeature FAR_LEAVES = add(new FarLeavesFeature());
    public static final MovingBlockFlatLightFeature MOVING_BLOCK_FLAT_LIGHT = add(new MovingBlockFlatLightFeature());
    public static final MovingBlockCacheFeature MOVING_BLOCK_CACHE = add(new MovingBlockCacheFeature());
    public static final BlockEntityCacheFeature BLOCK_ENTITY_CACHE = add(new BlockEntityCacheFeature());
    public static final BlockEntityEarlyCullFeature BLOCK_ENTITY_EARLY_CULL = add(new BlockEntityEarlyCullFeature());
    public static final SignCacheFeature SIGN_CACHE = add(new SignCacheFeature());
    public static final CrackCacheFeature CRACK_CACHE = add(new CrackCacheFeature());
    public static final LookupCachesFeature LOOKUP_CACHES = add(new LookupCachesFeature());
    public static final MicroOptsFeature MICRO_OPTS = add(new MicroOptsFeature());
    public static final CreatePathsFeature CREATE_PATHS = add(new CreatePathsFeature());
    public static final CreateItemsFeature CREATE_ITEMS = add(new CreateItemsFeature());
    public static final CreateAddressesFeature CREATE_ADDRESSES = add(new CreateAddressesFeature());
    public static final CreateFarTickFeature CREATE_FAR_TICK = add(new CreateFarTickFeature());
    public static final CreateCouplingsFeature CREATE_COUPLINGS = add(new CreateCouplingsFeature());
    public static final CreateDoorsFeature CREATE_DOORS = add(new CreateDoorsFeature());
    public static final FewerAllocationsFeature FEWER_ALLOCATIONS = add(new FewerAllocationsFeature());
    public static final ParticleLightFeature PARTICLE_LIGHT = add(new ParticleLightFeature());
    public static final ParticlePhysicsFeature PARTICLE_PHYSICS = add(new ParticlePhysicsFeature());
    public static final ParticleLodFeature PARTICLE_LOD = add(new ParticleLodFeature());
    public static final ParallelParticlesFeature PARALLEL_PARTICLES = add(new ParallelParticlesFeature());
    public static final HudCacheFeature HUD_CACHE = add(new HudCacheFeature());
    public static final GuiAnimatedItemsFeature GUI_ANIMATED_ITEMS = add(new GuiAnimatedItemsFeature());
    public static final BidiCacheFeature BIDI_CACHE = add(new BidiCacheFeature());
    public static final PreparedTextCacheFeature PREPARED_TEXT_CACHE = add(new PreparedTextCacheFeature());
    public static final UpdateCheckFeature UPDATE_CHECK = add(new UpdateCheckFeature());
    private static final Feature[] ALL = LIST.toArray(new Feature[0]);
    public static boolean active;
    public static boolean terrainChanged;
    private static final Map<String, Object> LAUNCH_OVERRIDDEN = new LinkedHashMap<>();

    private static <T extends Feature> T add(T feature) {
        LIST.add(feature);
        return feature;
    }

    public static List<Feature> all() {
        return List.of(ALL);
    }

    public static Feature byKey(String key) {
        for (Feature f : ALL) {
            if (f.key().equals(key)) {
                return f;
            }
        }

        return null;
    }

    public static boolean shaders() {
        return ZakoOptConfig.IRIS && IrisApi.getInstance().isShaderPackInUse();
    }

    public static void refresh() {
        active = ZakoOptConfig.enabled && !"false".equals(System.getProperty("zakoopt.all"));

        for (Feature f : ALL) {
            f.refresh();
        }

        if (terrainChanged) {
            terrainChanged = false;
            Terrain.rebuild();
        }
    }

    public static Map<String, Object> snapshot() {
        Map<String, Object> values = new LinkedHashMap<>();

        for (Feature f : ALL) {
            values.put(f.key(), f.value);

            for (Field s : f.settings()) {
                values.put(s.getAnnotation(Setting.class).key(), f.get(s));
            }
        }

        return values;
    }

    public static void restore(Map<String, Object> values) {
        for (Feature f : ALL) {
            f.value = (Boolean)values.getOrDefault(f.key(), f.value);

            for (Field s : f.settings()) {
                f.set(s, values.getOrDefault(s.getAnnotation(Setting.class).key(), f.get(s)));
            }
        }
    }

    public static Map<String, Object> defaults() {
        try {
            try {
                Map<String, Object> values = new LinkedHashMap<>();

                for (Feature f : ALL) {
                    Feature fresh = (Feature)f.getClass().getDeclaredConstructor().newInstance();
                    values.put(f.key(), fresh.value);

                    for (Field s : fresh.settings()) {
                        values.put(s.getAnnotation(Setting.class).key(), fresh.get(s));
                    }
                }

                return values;
            } catch (Throwable failure) {
                if (failure instanceof ReflectiveOperationException) {
                    throw Exceptions.rethrow((ReflectiveOperationException)failure);
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void read(JsonObject json) {
        for (Feature f : ALL) {
            String name = config(f.data().config(), f.key());
            if (json.has(name)) {
                f.value = jsonBoolean(json, name, f.value);
            }

            for (Field s : f.settings()) {
                Setting setting = s.getAnnotation(Setting.class);
                String field = config(setting.config(), setting.key());
                if (json.has(field)) {
                    f.set(s, jsonValue(json, field, s, f.get(s)));
                }

                String launch = System.getProperty("zakoopt." + setting.key());
                if (launch != null) {
                    LAUNCH_OVERRIDDEN.put(setting.key(), f.get(s));
                    f.set(s, launchValue(launch, setting.key(), s, f.get(s)));
                }
            }
        }
    }

    public static boolean jsonBoolean(JsonObject json, String name, boolean fallback) {
        JsonElement e = json.get(name);
        if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean()) {
            return e.getAsBoolean();
        }

        bad(name, e, fallback);
        return fallback;
    }

    public static Object jsonValue(JsonObject json, String name, Field setting, Object fallback) {
        JsonElement e = json.get(name);
        if (setting.getType() != int.class) {
            return jsonBoolean(json, name, (Boolean)fallback);
        }

        int value;
        try {
            value = e.getAsInt();
        } catch (RuntimeException failure) {
            bad(name, e, fallback);
            return fallback;
        }

        return inRange(setting, name, value);
    }

    private static Object launchValue(String given, String name, Field setting, Object fallback) {
        try {
            if (setting.getType() != int.class) {
                return Boolean.parseBoolean(given);
            }

            try {
                return inRange(setting, name, Integer.parseInt(given.trim()));
            } catch (NumberFormatException failure) {
                log.warn("-Dzakoopt.{} is \"{}\", not a number; the configured value stands", name, given);
                return fallback;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int inRange(Field setting, String name, int value) {
        Range range = setting.getAnnotation(Range.class);
        if (range == null || value >= range.min() && value <= range.max()) {
            return value;
        }

        int clamped = Math.min(range.max(), Math.max(range.min(), value));
        log.warn("{} is {}, pulled back to {} (its range is {}..{})", name, value, clamped, range.min(), range.max());
        return clamped;
    }

    private static void bad(String name, JsonElement e, Object fallback) {
        log.warn("{} in the config is {}, not a usable value; keeping {}", name, e, fallback);
    }

    public static void write(JsonObject json) {
        for (Feature f : ALL) {
            json.addProperty(config(f.data().config(), f.key()), f.value);

            for (Field s : f.settings()) {
                Setting setting = s.getAnnotation(Setting.class);
                Object value = LAUNCH_OVERRIDDEN.getOrDefault(setting.key(), f.get(s));
                String str = config(setting.config(), setting.key());
                JsonPrimitive jsonPrimitive;
                if (value instanceof Number n) {
                    jsonPrimitive = new JsonPrimitive(n);
                } else {
                    jsonPrimitive = new JsonPrimitive((Boolean)value);
                }

                json.add(str, jsonPrimitive);
            }
        }
    }

    private static String config(String explicit, String key) {
        if (!explicit.isEmpty()) {
            return explicit;
        }

        StringBuilder s = new StringBuilder();
        boolean upper = false;

        for (char c : key.toCharArray()) {
            if (c == '_') {
                upper = true;
            } else {
                s.append(upper ? Character.toUpperCase(c) : c);
                upper = false;
            }
        }

        return s.toString();
    }

    @Generated
    private Features() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
