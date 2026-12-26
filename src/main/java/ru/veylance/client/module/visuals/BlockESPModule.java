package ru.veylance.client.module.visuals;
import ru.veylance.client.util.BlockEspConfig;
import ru.veylance.client.util.BlockEspMesh;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.util.ClientChatMessages;
import ru.veylance.client.util.ClientCommandManager;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.gui.WidgetDrawing;
import ru.veylance.client.util.WorldProjection;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.SuggestCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;
import ru.veylance.client.util.RecordSupport;

public final class BlockESPModule extends ClientModule {
    private static final int count1096 = 64;
    private static final int count1097 = 1500;
    private static final int count1098 = 10;
    private static final int count1099 = 64;
    private static final int count1100 = 8;
    private static final int count1101 = 6;
    private static final int count1102 = 20;
    private static final int count1103 = 100000;
    private static final long stamp412 = 350000000L;
    private static final long stamp413 = 900000000L;
    private static final float ratio1378 = 0.42F;
    private static final long[] stampArray6;
    private static final int[][] countArray53;
    private static final GuiShapeRenderer guiShapeRenderer28;
    private final BooleanSetting chestsSetting = new BooleanSetting("chests", "Chests", true);
    private final BooleanSetting enderchestsSetting = new BooleanSetting("enderchests", "Ender chests", true);
    private final BooleanSetting shulkersSetting = new BooleanSetting("shulkers", "Shulker boxes", true);
    private final BooleanSetting barrelsSetting = new BooleanSetting("barrels", "Barrels", false);
    private final BooleanSetting spawnersSetting = new BooleanSetting("spawners", "Spawners", true);
    private final BooleanSetting diamondsSetting = new BooleanSetting("diamonds", "Diamond ore", false);
    private final BooleanSetting debrisSetting = new BooleanSetting("debris", "Ancient debris", false);
    private final MultiSelectSetting multiSelectSetting2 = (MultiSelectSetting)this.addSetting(
        new MultiSelectSetting("blocks", "Blocks", List.of(this.chestsSetting, this.enderchestsSetting, this.shulkersSetting, this.barrelsSetting, this.spawnersSetting, this.diamondsSetting, this.debrisSetting))
    );
    private final SliderSetting sliderSetting14 = (SliderSetting)this.addSetting(new SliderSetting("range", "Range", 2, 10, 1, 5, "chunks"));
    private final SliderSetting sliderSetting15 = (SliderSetting)this.addSetting(new SliderSetting("opacity", "Fill opacity", 5, 100, 5, 35, "%"));
    private final BooleanSetting throughwallsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("throughwalls", "Through walls", true));
    private final BooleanSetting labelsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("labels", "Labels", true));
    private final BooleanSetting notifySetting = (BooleanSetting)this.addSetting(new BooleanSetting("notify", "Chat alerts", true));
    private final Map table93 = new HashMap();
    private final Long2LongOpenHashMap long2LongOpenHashMap = new Long2LongOpenHashMap();
    private final LongOpenHashSet longOpenHashSet1 = new LongOpenHashSet();
    private final LongOpenHashSet longOpenHashSet5 = new LongOpenHashSet();
    private final Map table94 = new LinkedHashMap();
    private final ArrayDeque arrayDeque14 = new ArrayDeque();
    private final MutableBlockPos mutableBlockPos5 = new MutableBlockPos();
    private final WorldProjection worldProjection3 = new WorldProjection();
    private final Vector3f vector3f16 = new Vector3f();
    private BlockESPModule.ChunkScan chunkScan1;
    private ClientLevel level6;
    private Map table95 = Map.of();
    private List entries122 = List.of();
    private String label395 = "";
    private String label397 = "";
    private int count1104 = -1;
    private int count1105;
    private boolean enabled442 = true;
    private BlockEspMesh blockEspMesh1;
    private long[] stampArray7;
    private long[] stampArray8;
    private long[] stampArray9;
    private BlockState[] blockStateArray;
    private int[] countArray54;
    private long stamp414;
    private double coord259;
    private double coord260;
    private double coord261;

    public BlockESPModule() {
        super("blockesp", "BlockESP", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.stampArray7 = stampArray6;
        this.stampArray8 = stampArray6;
        this.stampArray9 = stampArray6;
        this.blockStateArray = new BlockState[0];
        this.countArray54 = new int[0];
    }

    @Override
    protected void onDisable() {
        this.table93.clear();
        this.long2LongOpenHashMap.clear();
        this.arrayDeque14.clear();
        this.table94.clear();
        this.longOpenHashSet5.clear();
        this.count1104 = -1;
        this.chunkScan1 = null;
        this.blockEspMesh1 = null;
        this.stampArray7 = this.stampArray8 = this.stampArray9 = stampArray6;
        this.blockStateArray = new BlockState[0];
        this.enabled442 = true;
        this.label395 = "";
    }

    @Override
    public void tick(Minecraft mc) {
        if (this.isEnabled() && mc.level != null && mc.player != null) {
            ClientLevel level = mc.level;
            if (level != this.level6) {
                this.onDisable();
                this.longOpenHashSet1.clear();
                this.level6 = level;
            }

            if (this.check302()) {
                this.arrayDeque14.clear();
                this.chunkScan1 = null;
                this.enabled442 = true;
            }

            String obj = this.sliderSetting15.getValue() + "," + this.throughwallsSetting.getValue();
            if (!obj.equals(this.label397)) {
                this.label397 = obj;
                this.enabled442 = true;
            }

            ChunkPos obj2 = mc.player.chunkPosition();
            int i = this.sliderSetting14.getValue();
            this.process280(obj2, i);
            this.update188(level, obj2, i);
            this.update185(mc.player);
            if (!this.enabled442 && this.check301(level)) {
                this.enabled442 = true;
            }

            this.count1105++;
            if (this.enabled442 || this.count1105 >= 20 && mc.player.position().distanceToSqr(this.coord259, this.coord260, this.coord261) > 4.0) {
                this.update187(level, mc.player);
            }
        }
    }

    private boolean check302() {
        BlockEspConfig instance = BlockEspConfig.INSTANCE;
        String str = this.chestsSetting.getValue()
            + ","
            + this.enderchestsSetting.getValue()
            + ","
            + this.shulkersSetting.getValue()
            + ","
            + this.barrelsSetting.getValue()
            + ","
            + this.spawnersSetting.getValue()
            + ","
            + this.diamondsSetting.getValue()
            + ","
            + this.debrisSetting.getValue()
            + ","
            + instance.version();
        if (str.equals(this.label395)) {
            return false;
        }

        this.label395 = str;
        IdentityHashMap identityHashMap = new IdentityHashMap();
        HashMap map = new HashMap();
        ArrayList list = new ArrayList();

        for (BlockEspConfig.Entry entry : (Iterable<BlockEspConfig.Entry>)(Object)(instance.entries())) {
            Block obj = entry.block();
            if (obj != null) {
                String string = obj.getName().getString();

                for (Block block2 : (Iterable<Block>)(Object)(BlockEspConfig.blockFamily(obj))) {
                    int obj2 = entry.color() != -1 ? entry.color() : BlockEspConfig.defaultColor(block2);
                    identityHashMap.putIfAbsent(block2, kind(map, list, string, obj2));
                }
            }
        }

        if (this.chestsSetting.getValue()) {
            preset(identityHashMap, map, list, Blocks.CHEST);
            preset(identityHashMap, map, list, Blocks.TRAPPED_CHEST);
        }

        if (this.enderchestsSetting.getValue()) {
            preset(identityHashMap, map, list, Blocks.ENDER_CHEST);
        }

        if (this.shulkersSetting.getValue()) {
            String string2 = Blocks.SHULKER_BOX.getName().getString();

            for (Block block4 : BuiltInRegistries.BLOCK) {
                if (block4 instanceof ShulkerBoxBlock && !identityHashMap.containsKey(block4)) {
                    identityHashMap.put(block4, kind(map, list, string2, BlockEspConfig.defaultColor(block4)));
                }
            }
        }

        if (this.barrelsSetting.getValue()) {
            preset(identityHashMap, map, list, Blocks.BARREL);
        }

        if (this.spawnersSetting.getValue()) {
            preset(identityHashMap, map, list, Blocks.SPAWNER);
            preset(identityHashMap, map, list, Blocks.TRIAL_SPAWNER);
        }

        if (this.diamondsSetting.getValue()) {
            for (Block block3 : (Iterable<Block>)(Object)(BlockEspConfig.blockFamily(Blocks.DIAMOND_ORE))) {
                if (!identityHashMap.containsKey(block3)) {
                    identityHashMap.put(block3, kind(map, list, Blocks.DIAMOND_ORE.getName().getString(), BlockEspConfig.defaultColor(block3)));
                }
            }
        }

        if (this.debrisSetting.getValue()) {
            preset(identityHashMap, map, list, Blocks.ANCIENT_DEBRIS);
        }

        this.table95 = identityHashMap;
        this.entries122 = List.copyOf(list);
        return true;
    }

    private static void preset(Map map, Map map2, List list, Block block) {
        if (!map.containsKey(block)) {
            map.put(block, kind(map2, list, block.getName().getString(), BlockEspConfig.defaultColor(block)));
        }
    }

    private static BlockESPModule.Kind kind(Map map, List list, String str, int i) {
        return (Kind)(map.computeIfAbsent(str + "#" + (i & 16777215), makeFunction25(list, str, i)));
    }

    private BlockESPModule.Kind resolveKind(ClientLevel level, long l) {
        return (BlockESPModule.Kind)this.table95.get(level.getBlockState(this.mutableBlockPos5.set(l)).getBlock());
    }

    private void process280(ChunkPos chunkPos, int i) {
        Iterator obj = this.table93.entrySet().iterator();

        while (obj.hasNext()) {
            Entry obj2 = (Entry)obj.next();
            long key = (Long)obj2.getKey();
            if (Math.abs(ChunkPos.getX(key) - chunkPos.x()) > i + 1 || Math.abs(ChunkPos.getZ(key) - chunkPos.z()) > i + 1) {
                for (long l : (long[])obj2.getValue()) {
                    this.long2LongOpenHashMap.remove(l);
                }

                obj.remove();
                this.enabled442 = true;
            }
        }
    }

    private void update188(ClientLevel level, ChunkPos chunkPos, int i) {
        ArrayDeque arrayDeque = new ArrayDeque();

        for (int[] ints : countArray53) {
            if (Math.abs(ints[0]) <= i && Math.abs(ints[1]) <= i) {
                int obj = chunkPos.x() + ints[0];
                int i2 = chunkPos.z() + ints[1];
                if (!this.table93.containsKey(ChunkPos.pack(obj, i2)) && (this.chunkScan1 == null || this.chunkScan1.count1092 != obj || this.chunkScan1.count1093 != i2)) {
                    if (level.getChunkSource().getChunk(obj, i2, false) != null) {
                        arrayDeque.add(new long[]{obj, i2});
                    }

                    if (arrayDeque.size() >= 64) {
                        break;
                    }
                }
            }
        }

        boolean obj2 = false;
        int i3 = 64;

        while (i3 > 0) {
            if (this.chunkScan1 == null) {
                long[] obj3 = (long[])arrayDeque.poll();
                if (obj3 == null) {
                    if (this.arrayDeque14.isEmpty()) {
                        if (obj2) {
                            break;
                        }

                        this.update186(level, chunkPos, i);
                        obj2 = true;
                    }

                    obj3 = (long[])this.arrayDeque14.poll();
                    if (obj3 == null) {
                        break;
                    }
                }

                this.chunkScan1 = new BlockESPModule.ChunkScan((int)obj3[0], (int)obj3[1]);
            }

            LevelChunk chunk = level.getChunkSource().getChunk(this.chunkScan1.count1092, this.chunkScan1.count1093, false);
            if (chunk != null && Math.abs(this.chunkScan1.count1092 - chunkPos.x()) <= i && Math.abs(this.chunkScan1.count1093 - chunkPos.z()) <= i) {
                LevelChunkSection[] obj4;
                for (obj4 = chunk.getSections(); i3 > 0 && this.chunkScan1.count1094 < obj4.length; i3--) {
                    this.process281(chunk, obj4[this.chunkScan1.count1094], this.chunkScan1);
                    this.chunkScan1.count1094++;
                }

                if (this.chunkScan1.count1094 >= obj4.length) {
                    this.update184(level, this.chunkScan1);
                    this.chunkScan1 = null;
                }
            } else {
                this.chunkScan1 = null;
                i3--;
            }
        }
    }

    private void update186(ClientLevel level, ChunkPos chunkPos, int i) {
        for (int[] ints : countArray53) {
            if (Math.abs(ints[0]) <= i && Math.abs(ints[1]) <= i) {
                int obj = chunkPos.x() + ints[0];
                int i2 = chunkPos.z() + ints[1];
                if (level.getChunkSource().getChunk(obj, i2, false) != null) {
                    this.arrayDeque14.add(new long[]{obj, i2});
                }
            }
        }
    }

    private void process281(LevelChunk levelChunk, LevelChunkSection levelChunkSection, BlockESPModule.ChunkScan chunkScan) {
        Map obj = this.table95;
        if (!obj.isEmpty() && levelChunkSection != null && !levelChunkSection.hasOnlyAir() && levelChunkSection.maybeHas(makePredicate59(obj))) {
            int obj2 = chunkScan.count1092 << 4;
            int i = levelChunk.getSectionYFromSectionIndex(chunkScan.count1094) << 4;
            int i2 = chunkScan.count1093 << 4;

            for (int i3 = 0; i3 < 16; i3++) {
                for (int i4 = 0; i4 < 16; i4++) {
                    for (int i5 = 0; i5 < 16; i5++) {
                        if (obj.containsKey(levelChunkSection.getBlockState(i5, i3, i4).getBlock())) {
                            chunkScan.longArrayList.add(BlockPos.asLong(obj2 + i5, i + i3, i2 + i4));
                        }
                    }
                }
            }
        }
    }

    private void update184(ClientLevel level, BlockESPModule.ChunkScan chunkScan) {
        long[] obj = chunkScan.longArrayList.isEmpty() ? stampArray6 : chunkScan.longArrayList.toLongArray();
        long[] longs = (long[])(this.table93.put(ChunkPos.pack(chunkScan.count1092, chunkScan.count1093), obj));
        if (longs == null || !Arrays.equals(longs, obj)) {
            this.enabled442 = true;
            if (longs != null && longs.length > 0) {
                LongOpenHashSet longOpenHashSet = new LongOpenHashSet(obj);

                for (long l : longs) {
                    if (!longOpenHashSet.contains(l)) {
                        this.long2LongOpenHashMap.remove(l);
                    }
                }
            }

            long obj2 = System.nanoTime();

            for (long l2 : obj) {
                if (!this.long2LongOpenHashMap.containsKey(l2)) {
                    this.long2LongOpenHashMap.put(l2, obj2);
                    this.update183(level, l2, this.resolveKind(level, l2));
                }
            }
        }
    }

    public void process279(BlockPos pos, BlockState state) {
        ClientLevel level = Minecraft.getInstance().level;
        if (this.isEnabled() && level != null && level == this.level6) {
            long obj = ChunkPos.pack(pos);
            long[] longs = (long[])this.table93.get(obj);
            if (longs != null) {
                long obj2 = pos.asLong();
                int i = -1;

                for (int i2 = 0; i2 < longs.length; i2++) {
                    if (longs[i2] == obj2) {
                        i = i2;
                        break;
                    }
                }

                BlockESPModule.Kind obj4 = (BlockESPModule.Kind)this.table95.get(state.getBlock());
                if (obj4 != null && i < 0) {
                    long[] obj5 = Arrays.copyOf(longs, longs.length + 1);
                    obj5[longs.length] = obj2;
                    this.table93.put(obj, obj5);
                    if (!this.long2LongOpenHashMap.containsKey(obj2)) {
                        this.long2LongOpenHashMap.put(obj2, System.nanoTime());
                        this.update183(level, obj2, obj4);
                    }

                    this.enabled442 = true;
                } else if (obj4 == null && i >= 0) {
                    long[] obj3 = new long[longs.length - 1];
                    System.arraycopy(longs, 0, obj3, 0, i);
                    System.arraycopy(longs, i + 1, obj3, i, longs.length - i - 1);
                    this.table93.put(obj, obj3.length == 0 ? stampArray6 : obj3);
                    this.long2LongOpenHashMap.remove(obj2);
                    this.enabled442 = true;
                }
            }
        }
    }

    private void update183(ClientLevel level, long l, BlockESPModule.Kind kind) {
        if (kind != null && !this.longOpenHashSet1.contains(l) && !this.longOpenHashSet5.contains(l)) {
            if (this.notifySetting.getValue() && !this.hasMatch22(level, l, kind.label())) {
                ((BlockESPModule.Report)this.table94.computeIfAbsent(kind.label(), makeFunction26(kind))).longArrayList2.add(l);
                this.longOpenHashSet5.add(l);
                if (this.count1104 < 0) {
                    this.count1104 = 0;
                }
            } else {
                this.longOpenHashSet1.add(l);
            }
        }
    }

    private boolean hasMatch22(ClientLevel level, long l, String str) {
        int x = BlockPos.getX(l);
        int y = BlockPos.getY(l);
        int z = BlockPos.getZ(l);

        for (int i = -2; i <= 2; i++) {
            for (int i2 = -2; i2 <= 2; i2++) {
                for (int i3 = -2; i3 <= 2; i3++) {
                    long obj = BlockPos.asLong(x + i, y + i2, z + i3);
                    if (obj != l && this.longOpenHashSet1.contains(obj)) {
                        BlockESPModule.Kind obj2 = this.resolveKind(level, obj);
                        if (obj2 != null && obj2.label().equals(str)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    private void update185(LocalPlayer player) {
        if (this.count1104 >= 0 && ++this.count1104 >= 8) {
            Vec3 obj = player.position();
            int i = 0;
            int i2 = 0;
            if (this.longOpenHashSet1.size() + this.longOpenHashSet5.size() > 100000) {
                this.longOpenHashSet1.clear();
            }

            for (Entry entry : (Iterable<Entry>)(Object)(this.table94.entrySet())) {
                BlockESPModule.Report obj2 = (BlockESPModule.Report)entry.getValue();
                this.longOpenHashSet1.addAll(obj2.longArrayList2);
                if (i < 6) {
                    ClientChatMessages.send(resolveMutableComponent2((String)entry.getKey(), obj2, obj));
                    i++;
                } else {
                    i2 += obj2.longArrayList2.size();
                }
            }

            if (i2 > 0) {
                ClientCommandManager.reply("Ещё найдено блоков: " + i2 + ".", false);
            }

            this.table94.clear();
            this.longOpenHashSet5.clear();
            this.count1104 = -1;
        }
    }

    private static MutableComponent resolveMutableComponent2(String str, BlockESPModule.Report report, Vec3 vec) {
        long obj = report.longArrayList2.getLong(0);
        double maxValue = Double.MAX_VALUE;

        for (int i = 0; i < report.longArrayList2.size(); i++) {
            long obj2 = report.longArrayList2.getLong(i);
            double d = vec.distanceToSqr(BlockPos.getX(obj2) + 0.5, BlockPos.getY(obj2) + 0.5, BlockPos.getZ(obj2) + 0.5);
            if (d < maxValue) {
                maxValue = d;
                obj = obj2;
            }
        }

        int x = BlockPos.getX(obj);
        int y = BlockPos.getY(obj);
        int z = BlockPos.getZ(obj);
        int i4 = report.longArrayList2.size();
        int i2 = ClientChatMessages.primaryRgb();
        int i3 = ClientChatMessages.lightenRgb(i2);
        String str2 = ".gps " + x + " " + y + " " + z;
        Style style = Style.EMPTY
            .withColor(i3)
            .withClickEvent(new SuggestCommand(str2))
            .withHoverEvent(new ShowText(Component.literal("Нажми — GPS к блоку").withStyle(makeUnaryOperator4(i2))));
        return ClientChatMessages.message("Найдено: ", false)
            .append(Component.literal("◆ ").setStyle(Style.EMPTY.withColor(report.count1095)))
            .append(Component.literal(str).setStyle(Style.EMPTY.withColor(16777215)))
            .append(Component.literal(i4 > 1 ? " ×" + i4 : "").setStyle(Style.EMPTY.withColor(i3)))
            .append(Component.literal("  ·  " + x + " " + y + " " + z + "  ·  " + formatText14(Math.sqrt(maxValue))).setStyle(style));
    }

    private boolean check301(ClientLevel level) {
        for (int i = 0; i < this.stampArray7.length; i++) {
            if (level.getBlockState(this.mutableBlockPos5.set(this.stampArray7[i])) != this.blockStateArray[i]) {
                return true;
            }
        }

        return false;
    }

    private void update187(ClientLevel level, LocalPlayer player) {
        this.enabled442 = false;
        this.count1105 = 0;
        this.coord259 = player.getX();
        this.coord260 = player.getY();
        this.coord261 = player.getZ();
        Vec3 eyePosition = player.getEyePosition();
        int i = 0;

        for (long[] longs : (Iterable<long[]>)(Object)(this.table93.values())) {
            i += longs.length;
        }

        long[] obj3 = new long[i];
        double[] doubles = new double[i];
        BlockState[] stateArr = new BlockState[i];
        int i2 = 0;

        for (long[] longs2 : (Iterable<long[]>)(Object)(this.table93.values())) {
            for (long l : longs2) {
                BlockState blockState = level.getBlockState(this.mutableBlockPos5.set(l));
                if (this.table95.containsKey(blockState.getBlock())) {
                    obj3[i2] = l;
                    stateArr[i2] = blockState;
                    doubles[i2++] = eyePosition.distanceToSqr(BlockPos.getX(l) + 0.5, BlockPos.getY(l) + 0.5, BlockPos.getZ(l) + 0.5);
                }
            }
        }

        Integer[] obj4 = new Integer[i2];

        for (int i5 = 0; i5 < i2; i5++) {
            obj4[i5] = i5;
        }

        Arrays.sort(obj4, makeComparator3(doubles));
        int i6 = Math.min(1500, i2);
        long[] longs3 = new long[i6];
        long[] longs4 = new long[i6];
        int[] ints = new int[i6];
        float[] floats2 = new float[i6 * 6];
        float[] floats = new float[i6];
        BlockState[] stateArr2 = new BlockState[i6];
        boolean flag = this.throughwallsSetting.getValue();

        for (int i3 = 0; i3 < i6; i3++) {
            int obj = obj4[i3];
            longs3[i3] = obj3[obj];
            stateArr2[i3] = stateArr[obj];
            ints[i3] = ((BlockESPModule.Kind)this.table95.get(stateArr[obj].getBlock())).index();
            longs4[i3] = this.long2LongOpenHashMap.getOrDefault(longs3[i3], 0L);
            VoxelShape shape = stateArr[obj].getShape(level, this.mutableBlockPos5.set(longs3[i3]));
            AABB box = shape.isEmpty() ? new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : shape.bounds();
            floats2[i3 * 6] = (float)box.minX;
            floats2[i3 * 6 + 1] = (float)box.minY;
            floats2[i3 * 6 + 2] = (float)box.minZ;
            floats2[i3 * 6 + 3] = (float)box.maxX;
            floats2[i3 * 6 + 4] = (float)box.maxY;
            floats2[i3 * 6 + 5] = (float)box.maxZ;
            floats[i3] = flag ? 0.002F : 0.004F + (float)Math.sqrt(doubles[obj]) * 6.0E-4F;
        }

        int[] obj5 = new int[this.entries122.size()];

        for (BlockESPModule.Kind kind : (Iterable<BlockESPModule.Kind>)(Object)(this.entries122)) {
            obj5[kind.index()] = kind.rgb();
        }

        int obj6 = Math.round(this.sliderSetting15.getValue().intValue() / 100.0F * 15.0F);
        BlockEspMesh blockEspMesh = BlockEspMesh.build(
            longs3, ints, floats2, floats, obj5, obj6, Mth.floor(eyePosition.x) & -16, Mth.floor(eyePosition.y) & -16, Mth.floor(eyePosition.z) & -16
        );
        long[] longs5 = new long[blockEspMesh.groups.size()];
        Arrays.fill(longs5, Long.MAX_VALUE);
        long l2 = 0L;

        for (int i4 = 0; i4 < i6; i4++) {
            int obj2 = blockEspMesh.groupByBlock[i4];
            longs5[obj2] = Math.min(longs5[obj2], longs4[i4]);
            l2 = Math.max(l2, longs4[i4]);
        }

        this.blockEspMesh1 = blockEspMesh;
        this.stampArray7 = longs3;
        this.blockStateArray = stateArr2;
        this.stampArray8 = longs4;
        this.stampArray9 = longs5;
        this.stamp414 = l2;
    }

    public void process282(LevelRenderContext levelRenderContext) {
        BlockEspMesh obj = this.blockEspMesh1;
        if (this.isEnabled() && !ModuleSuspension.isSuspended() && obj != null && obj.vertexCount != 0) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level != null && level == this.level6) {
                Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
                long l = System.nanoTime();
                int[] ints = this.computeIndex146(obj, pos, l);
                RenderType renderType = this.throughwallsSetting.getValue() ? BlockESPModule.Types.renderType8 : BlockESPModule.Types.renderType7;
                PoseStack poseStack2 = levelRenderContext.poseStack();
                poseStack2.pushPose();
                poseStack2.translate(obj.originX - pos.x, obj.originY - pos.y, obj.originZ - pos.z);
                ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), poseStack2, renderType, obj.positions, obj.uvs, ints, 0, obj.vertexCount);
                this.render172(levelRenderContext, poseStack2, obj, renderType, l);
                poseStack2.popPose();
            }
        }
    }

    private int[] computeIndex146(BlockEspMesh blockEspMesh, Vec3 vec, long l) {
        if (this.countArray54.length < blockEspMesh.vertexCount) {
            this.countArray54 = new int[blockEspMesh.vertexCount];
        }

        int[] obj = this.countArray54;
        double d = vec.x - blockEspMesh.originX;
        double d2 = vec.y - blockEspMesh.originY;
        double d3 = vec.z - blockEspMesh.originZ;
        long[] longs = this.stampArray8;
        boolean flag = l - this.stamp414 < 350000000L && longs.length == blockEspMesh.blockVertexOffsets.length - 1;
        int i = blockEspMesh.blockVertexOffsets.length - 1;

        for (int i2 = 0; i2 < i; i2++) {
            float obj2 = 1.0F;
            if (flag) {
                long obj3 = l - longs[i2];
                if (obj3 < 350000000L) {
                    obj2 = smooth((float)obj3 / 3.5E8F);
                }
            }

            for (int i4 = blockEspMesh.blockVertexOffsets[i2]; i4 < blockEspMesh.blockVertexOffsets[i2 + 1]; i4 += 4) {
                float obj4 = blockEspMesh.isFaceToward(i4 >> 2, d, d2, d3) ? obj2 : obj2 * 0.42F;
                int i3 = Math.round(255.0F * obj4) << 24 | blockEspMesh.colors[i4] & 16777215;
                obj[i4] = obj[i4 + 1] = obj[i4 + 2] = obj[i4 + 3] = i3;
            }
        }

        return obj;
    }

    private void render172(LevelRenderContext levelRenderContext, PoseStack poseStack, BlockEspMesh blockEspMesh, RenderType renderType, long l) {
        long[] obj = this.stampArray9;
        if (obj.length == blockEspMesh.groups.size()) {
            int obj2 = 0;

            for (int i = 0; i < obj.length && obj2 < 64; i++) {
                if (l - obj[i] < 900000000L) {
                    obj2++;
                }
            }

            if (obj2 != 0) {
                float[] obj5 = new float[obj2 * 72];
                float[] floats = new float[obj2 * 48];
                int[] ints = new int[obj2 * 24];
                int i2 = 0;
                int i3 = 0;

                for (int i4 = 0; i4 < obj.length && i3 < obj2; i4++) {
                    long obj3 = l - obj[i4];
                    if (obj3 < 900000000L && obj3 >= 0L) {
                        float obj4 = (float)obj3 / 9.0E8F;
                        float f = 1.0F - (1.0F - obj4) * (1.0F - obj4) * (1.0F - obj4);
                        double d = 0.04 + 0.6 * f;
                        BlockEspMesh.Group group = (BlockEspMesh.Group)blockEspMesh.groups.get(i4);
                        int i5 = Math.round(230.0F * (1.0F - obj4) * (1.0F - obj4)) << 24 | ((BlockESPModule.Kind)this.entries122.get(group.kind())).rgb();
                        i2 = BlockEspMesh.box(
                            obj5,
                            floats,
                            ints,
                            i2,
                            group.minX() - d - blockEspMesh.originX,
                            group.minY() - d - blockEspMesh.originY,
                            group.minZ() - d - blockEspMesh.originZ,
                            group.maxX() + d - blockEspMesh.originX,
                            group.maxY() + d - blockEspMesh.originY,
                            group.maxZ() + d - blockEspMesh.originZ,
                            0,
                            i5
                        );
                        i3++;
                    }
                }

                ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), poseStack, renderType, obj5, floats, ints, 0, i2);
            }
        }
    }

    public void render173(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        BlockEspMesh obj = this.blockEspMesh1;
        if (this.isEnabled() && this.labelsSetting.getValue() && obj != null && !obj.groups.isEmpty()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level != null && minecraft.level == this.level6 && !this.entries122.isEmpty() && this.worldProjection3.capture(minecraft, graphics.guiWidth(), graphics.guiHeight())) {
                List groups = obj.groups;
                long[] longs = this.stampArray9;
                int i = groups.size();
                double[] doubles = new double[i];
                Integer[] iArr = new Integer[i];

                for (int i2 = 0; i2 < i; i2++) {
                    BlockEspMesh.Group obj2 = (BlockEspMesh.Group)groups.get(i2);
                    doubles[i2] = this.worldProjection3.distanceSquared(obj2.centerX(), obj2.centerY(), obj2.centerZ());
                    iArr[i2] = i2;
                }

                Arrays.sort(iArr, makeComparator4(doubles));
                int i4 = Math.min(10, i);
                float f = HudRenderer.scale(graphics.guiWidth(), graphics.guiHeight());
                long l = System.nanoTime();

                for (int i3 = i4 - 1; i3 >= 0; i3--) {
                    int obj3 = iArr[i3];
                    BlockEspMesh.Group group = (BlockEspMesh.Group)groups.get(obj3);
                    if (group.kind() < this.entries122.size() && this.worldProjection3.project(group.centerX(), group.maxY() + 0.4, group.centerZ(), this.vector3f16)) {
                        float obj4 = longs.length == i ? smooth(Math.min(1.0F, (float)(l - longs[obj3]) / 3.5E8F)) : 1.0F;
                        BlockESPModule.Kind kind2 = (BlockESPModule.Kind)this.entries122.get(group.kind());
                        this.label(graphics, kind2, group.count(), (float)Math.sqrt(doubles[obj3]), f, obj4);
                    }
                }
            }
        }
    }

    private void label(GuiGraphicsExtractor graphics, BlockESPModule.Kind kind, int i, float f, float f2, float f3) {
        String obj = i > 1 ? kind.label() + " ×" + i : kind.label();
        String str = formatText14(f);
        float f4 = UiDrawing.width(UiDrawing.face16, obj, 10.0F);
        float f5 = UiDrawing.width(UiDrawing.face15, str, 9.0F);
        float f6 = 18.0F + f4 + 5.0F + f5 + 7.0F;
        float f7 = f2 * Mth.clamp(1.05F - f / 140.0F, 0.72F, 1.0F);
        float f8 = guiShapeRenderer28.opacity();
        guiShapeRenderer28.draw41(f8 * f3);
        graphics.pose().pushMatrix();
        graphics.pose().translate(this.vector3f16.x, this.vector3f16.y);
        graphics.pose().scale(f7, f7);
        WidgetDrawing.drawPanel(graphics, -f6 / 2.0F, -17.0F, f6, 17.0F, 6.0F);
        guiShapeRenderer28.dot(graphics, -f6 / 2.0F + 7.0F, -11.5F, 6.0F, 0xFF000000 | kind.rgb());
        UiDrawing.text(graphics, UiDrawing.face16, obj, -f6 / 2.0F + 18.0F, -8.5F, 10.0F, -1);
        UiDrawing.text(graphics, UiDrawing.face15, str, -f6 / 2.0F + 18.0F + f4 + 5.0F, -8.5F, 9.0F, -5657674);
        graphics.pose().popMatrix();
        guiShapeRenderer28.draw41(f8);
    }

    private static String formatText14(double d) {
        return d >= 1000.0 ? String.format(Locale.ROOT, "%.1f км", d / 1000.0) : Math.round(d) + " м";
    }

    private static float smooth(float f) {
        float obj = Mth.clamp(f, 0.0F, 1.0F);
        return obj * obj * (3.0F - 2.0F * obj);
    }

    private static int[][] computeIndex147(int i) {
        ArrayList obj = new ArrayList();

        for (int i2 = -i; i2 <= i; i2++) {
            for (int i3 = -i; i3 <= i; i3++) {
                obj.add(new int[]{i2, i3});
            }
        }

        obj.sort(((Comparator)((_p0, _p1) -> BlockESPModule.readValue171((int[])_p0, (int[])_p1))));
        return (int[][])obj.toArray(new int[0][]);
    }

    private static int lmb_spiral_0(int[] ints, int[] ints2) {
        return Integer.compare(ints[0] * ints[0] + ints[1] * ints[1], ints2[0] * ints2[0] + ints2[1] * ints2[1]);
    }

    private static int lmb_renderLabels_0(double[] doubles, Integer i, Integer i2) {
        return Double.compare(doubles[i], doubles[i2]);
    }

    private static int lmb_rebuildMesh_0(double[] doubles, Integer i, Integer i2) {
        return Double.compare(doubles[i], doubles[i2]);
    }

    private static Style lmb_report_0(int i, Style style) {
        return style.withColor(i);
    }

    private static BlockESPModule.Report lmb_discovered_0(BlockESPModule.Kind kind, String str) {
        return new BlockESPModule.Report(kind.rgb());
    }

    private static boolean lmb_scanSection_0(Map map, BlockState state) {
        return map.containsKey(state.getBlock());
    }

    private static BlockESPModule.Kind lmb_kind_0(List list, String str, int i, String str2) {
        BlockESPModule.Kind kind = new BlockESPModule.Kind(list.size(), str, i & 16777215);
        list.add(kind);
        return kind;
    }

    public static Function<String, BlockESPModule.Kind> makeFunction25(List list, String str, int i) {
        return (_p0) -> BlockESPModule.readValue165(list, str, i, (String)_p0);
    }

    public static Predicate<BlockState> makePredicate59(Map map) {
        return (_p0) -> BlockESPModule.readValue166(map, (BlockState)_p0);
    }

    public static Function<String, BlockESPModule.Report> makeFunction26(BlockESPModule.Kind kind) {
        return (_p0) -> BlockESPModule.readValue167(kind, (String)_p0);
    }

    public static UnaryOperator<Style> makeUnaryOperator4(int i) {
        return (_p0) -> BlockESPModule.readValue168(i, (Style)_p0);
    }

    public static Comparator<Integer> makeComparator3(double[] doubles) {
        return (_p0, _p1) -> BlockESPModule.readValue169(doubles, (Integer)_p0, (Integer)_p1);
    }

    public static Comparator<Integer> makeComparator4(double[] doubles) {
        return (_p0, _p1) -> BlockESPModule.readValue170(doubles, (Integer)_p0, (Integer)_p1);
    }

    public static BlockESPModule.Kind readValue165(List list, String str, int i, String str2) {
        return lmb_kind_0(list, str, i, str2);
    }

    public static boolean readValue166(Map map, BlockState state) {
        return lmb_scanSection_0(map, state);
    }

    public static BlockESPModule.Report readValue167(BlockESPModule.Kind kind, String str) {
        return lmb_discovered_0(kind, str);
    }

    public static Style readValue168(int i, Style style) {
        return lmb_report_0(i, style);
    }

    public static int readValue169(double[] doubles, Integer i, Integer i2) {
        return lmb_rebuildMesh_0(doubles, i, i2);
    }

    public static int readValue170(double[] doubles, Integer i, Integer i2) {
        return lmb_renderLabels_0(doubles, i, i2);
    }

    public static int readValue171(int[] ints, int[] ints2) {
        return lmb_spiral_0(ints, ints2);
    }

    static {
        long[] obj = new long[0];
        stampArray6 = obj;
        int[][] ints = computeIndex147(10);
        countArray53 = ints;
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer28 = instance;
    }

    public static final class ChunkScan {
        public final int count1092;
        public final int count1093;
        public int count1094;
        public final LongArrayList longArrayList = new LongArrayList();

        public ChunkScan(int i, int i2) {
            this.count1092 = i;
            this.count1093 = i2;
        }
    }

    public record Kind(int index, String label, int rgb) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, BlockESPModule.Kind.class, "index;label;rgb", "1:index\n1:label\n1:rgb");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, BlockESPModule.Kind.class, "index;label;rgb", "1:index\n1:label\n1:rgb");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, BlockESPModule.Kind.class, "index;label;rgb", "1:index\n1:label\n1:rgb");
        }
    }

    public static final class Report {
        public final int count1095;
        public final LongArrayList longArrayList2 = new LongArrayList();

        public Report(int i) {
            this.count1095 = i;
        }
    }

    public static final class Types {
        public static final RenderType renderType7;
        public static final RenderType renderType8;

        private Types() {
        }

        static {
            VertexFormat positionTexColor = DefaultVertexFormat.POSITION_TEX_COLOR;
            RenderType renderType = ClientRenderTypes.type("block_esp", "block_esp", positionTexColor, true, true, false);
            renderType7 = renderType;
            VertexFormat positionTexColor2 = DefaultVertexFormat.POSITION_TEX_COLOR;
            RenderType renderType2 = ClientRenderTypes.type("block_esp", "block_esp", positionTexColor2, true, true, true);
            renderType8 = renderType2;
        }
    }
}
