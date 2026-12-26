package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.util.PvpStateTracker;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.gui.WidgetDrawing;
import ru.veylance.client.util.WorldProjection;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Vector3f;

public final class EnemyCooldownsModule extends ClientModule implements HudElement {
    private static final GuiShapeRenderer guiShapeRenderer30;
    private static final long stamp430 = 60000L;
    private static final float ratio1443 = 5.0F;
    private static final float ratio1444 = 24.0F;
    private static final float ratio1445 = 14.0F;
    private static final float ratio1446 = 7.0F;
    private static final float ratio1447 = 10.5F;
    private static final float ratio1448 = 8.0F;
    private static final float ratio1449 = 80.0F;
    private final BooleanSetting pearlSetting = new BooleanSetting("pearl", "Ender pearls", true);
    private final BooleanSetting totemSetting = new BooleanSetting("totem", "Totem", true);
    private final BooleanSetting dustSetting = new BooleanSetting("dust", "Clear dust", true);
    private final BooleanSetting booleanSetting26 = new BooleanSetting("disorientation", "Disorientation", true);
    private final MultiSelectSetting multiSelectSetting3 = (MultiSelectSetting)this.addSetting(
        new MultiSelectSetting("items", "Items", List.of(this.pearlSetting, this.totemSetting, this.dustSetting, this.booleanSetting26))
    );
    private final ChoiceSetting positionSetting = (ChoiceSetting)this.addSetting(
        new ChoiceSetting("position", "Position", List.of("Under feet", "Above head"), "Under feet")
    );
    private final SliderSetting sliderSetting27 = (SliderSetting)this.addSetting(new SliderSetting("size", "Size", 60, 160, 5, 100, "%"));
    private final BooleanSetting booleanSetting27 = (BooleanSetting)this.addSetting(new BooleanSetting("friends", "Friends", false));
    private final Map table98 = new HashMap();
    private final Map table99 = new HashMap();
    private final Set tracked34 = new HashSet();
    private final Map table100 = new HashMap();
    private final WorldProjection worldProjection5 = new WorldProjection();
    private final Vector3f vector3f20 = new Vector3f();
    private final List entries131 = new ArrayList(4);
    private Object state541;
    private Object state542;
    private boolean enabled450;
    private long stamp431;

    public EnemyCooldownsModule() {
        super("enemycooldowns", "EnemyCooldowns", ModuleCategory.VISUALS, "hud-alarm", 0.0F, false);
    }

    @Override
    public void tick(Minecraft mc) {
        if (mc.level != null && mc.player != null) {
            if (this.state542 != mc.getConnection()) {
                this.clear();
                this.state542 = mc.getConnection();
            }

            if (this.state541 != mc.level) {
                this.state541 = mc.level;
                this.table99.clear();
                this.tracked34.clear();
            }

            HashSet obj = new HashSet();

            for (Entity entity : mc.level.entitiesForRendering()) {
                if (entity instanceof ThrownEnderpearl thrownEnderpearl) {
                    obj.add(thrownEnderpearl.getId());
                    if (this.tracked34.add(thrownEnderpearl.getId()) && thrownEnderpearl.tickCount <= 3 && thrownEnderpearl.getOwner() instanceof Player player2 && player2 != mc.player) {
                        this.start(player2.getUUID(), EnemyCooldownsModule.Kind.PEARL);
                    }
                }
            }

            this.tracked34.retainAll(obj);
            HashSet set = new HashSet();

            for (Player player3 : mc.level.players()) {
                if (player3 != mc.player) {
                    UUID uuid = player3.getUUID();
                    set.add(uuid);
                    ItemStack[] stackArr = (ItemStack[])(this.table99.computeIfAbsent(uuid, ((Function)((_p0) -> EnemyCooldownsModule.readValue842((UUID)_p0)))));

                    for (InteractionHand interactionHand : InteractionHand.values()) {
                        ItemStack itemInHand = player3.getItemInHand(interactionHand);
                        EnemyCooldownsModule.Kind kind = usedOne(stackArr[interactionHand.ordinal()], itemInHand);
                        if (kind != null) {
                            this.start(uuid, kind);
                        }

                        stackArr[interactionHand.ordinal()] = itemInHand.copy();
                    }
                }
            }

            this.table99.keySet().retainAll(set);
            boolean inCombat = PvpStateTracker.isInCombat();
            if (this.enabled450 && !inCombat) {
                this.table98.clear();
            }

            this.enabled450 = inCombat;
            long l = System.currentTimeMillis();
            Iterator it = this.table98.values().iterator();

            while (it.hasNext()) {
                EnumMap obj2 = (EnumMap)it.next();
                obj2.values().removeIf(makePredicate34(l));
                if (obj2.isEmpty()) {
                    it.remove();
                }
            }
        } else {
            this.clear();
        }
    }

    public void onEntityEvent(Entity entity, byte b) {
        if (b == 35 && this.isEnabled() && entity instanceof Player player2 && player2 != Minecraft.getInstance().player) {
            this.start(player2.getUUID(), EnemyCooldownsModule.Kind.TOTEM);
        }
    }

    public static EnemyCooldownsModule.Kind usedOne(ItemStack stack, ItemStack stack2) {
        if (stack.isEmpty()) {
            return null;
        } else {
            EnemyCooldownsModule.Kind obj = kindOf(stack.getItem());
            if (obj == null || obj == EnemyCooldownsModule.Kind.TOTEM) {
                return null;
            } else if (stack2.isEmpty()) {
                return stack.getCount() == 1 ? obj : null;
            } else if (stack2.getItem() == stack.getItem() && stack2.getCount() == stack.getCount() - 1) {
                return stack2.getHoverName().getString().equals(stack.getHoverName().getString()) ? obj : null;
            } else {
                return null;
            }
        }
    }

    private static EnemyCooldownsModule.Kind kindOf(Item item) {
        for (EnemyCooldownsModule.Kind kind : EnemyCooldownsModule.Kind.values()) {
            if (kind.item18 == item) {
                return kind;
            }
        }

        return null;
    }

    private void start(UUID uuid, EnemyCooldownsModule.Kind kind) {
        ((java.util.Map)this.table98.computeIfAbsent(uuid, ((Function)((_p0) -> EnemyCooldownsModule.readValue844((UUID)_p0))))).put(kind, System.currentTimeMillis() + 60000L);
    }

    private boolean shows(EnemyCooldownsModule.Kind kind) {
        return switch (kind) {
            case PEARL -> this.pearlSetting.getValue();
            case TOTEM -> this.totemSetting.getValue();
            case DUST -> this.dustSetting.getValue();
            case DISORIENTATION -> this.booleanSetting26.getValue();
        };
    }

    private void clear() {
        this.table98.clear();
        this.table99.clear();
        this.tracked34.clear();
        this.table100.clear();
        this.state541 = null;
        this.state542 = null;
        this.enabled450 = false;
    }

    @Override
    protected void onDisable() {
        this.clear();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        long obj = System.nanoTime();
        float f = this.stamp431 == 0L ? 0.016F : Math.min(0.05F, (float)(obj - this.stamp431) / 1.0E9F);
        this.stamp431 = obj;
        Minecraft minecraft = Minecraft.getInstance();
        if (this.isEnabled() && minecraft.level != null && minecraft.player != null) {
            if (this.worldProjection5.capture(minecraft, graphics.guiWidth(), graphics.guiHeight())) {
                for (EnemyCooldownsModule.Strip strip : (Iterable<EnemyCooldownsModule.Strip>)(Object)(this.table100.values())) {
                    strip.enabled449 = false;
                }

                long obj6 = System.currentTimeMillis();

                for (Player player2 : minecraft.level.players()) {
                    if (player2 != minecraft.player && !player2.isSpectator() && player2.isAlive()) {
                        EnumMap obj2 = (EnumMap)this.table98.get(player2.getUUID());
                        if (obj2 != null && !obj2.isEmpty() && (this.booleanSetting27.getValue() || !FriendsManager.INSTANCE.contains(player2.getGameProfile().name()))) {
                            EnemyCooldownsModule.Strip obj3 = (Strip)(this.table100.computeIfAbsent(player2.getUUID(), ((Function)((_p0) -> EnemyCooldownsModule.readValue845((UUID)_p0)))));
                            obj3.player9 = player2;
                            obj3.enabled449 = obj2.keySet().stream().anyMatch(makePredicate35(this));
                        }
                    }
                }

                float obj7 = HudRenderer.scale(graphics.guiWidth(), graphics.guiHeight()) * this.sliderSetting27.getValue().intValue() / 100.0F;
                boolean flag2 = "Above head".equals(this.positionSetting.getValue());
                float gameTimeDeltaPartialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
                float f2 = guiShapeRenderer30.opacity();
                Iterator it = this.table100.values().iterator();

                while (it.hasNext()) {
                    EnemyCooldownsModule.Strip obj4 = (EnemyCooldownsModule.Strip)it.next();
                    Player player3 = obj4.player9;
                    boolean flag = false;
                    if (player3 != null && !player3.isRemoved()) {
                        double obj5 = Mth.lerp(gameTimeDeltaPartialTick, player3.xOld, player3.getX());
                        double d = Mth.lerp(gameTimeDeltaPartialTick, player3.yOld, player3.getY());
                        double d2 = Mth.lerp(gameTimeDeltaPartialTick, player3.zOld, player3.getZ());
                        flag = this.worldProjection5.project(obj5, flag2 ? d + player3.getBbHeight() + 0.1 : d, d2, this.vector3f20);
                    }

                    obj4.ratio1442 = HudDrawing.approach(obj4.ratio1442, obj4.enabled449 && flag ? 1.0F : 0.0F, f, obj4.enabled449 ? 10.0F : 8.0F);
                    if (obj4.ratio1442 <= 0.01F && !obj4.enabled449) {
                        it.remove();
                    } else if (flag && !(obj4.ratio1442 <= 0.01F)) {
                        EnumMap obj8 = (EnumMap)this.table98.get(player3.getUUID());
                        this.entries131.clear();
                        if (obj8 != null) {
                            for (EnemyCooldownsModule.Kind kind : EnemyCooldownsModule.Kind.values()) {
                                if (obj8.containsKey(kind) && this.shows(kind)) {
                                    this.entries131.add(kind);
                                }
                            }
                        }

                        if (!this.entries131.isEmpty()) {
                            float obj9 = (float)Math.sqrt(this.worldProjection5.distanceSquared(player3.getX(), player3.getY(), player3.getZ()));
                            float f3 = obj7 * Mth.clamp(1.2F - obj9 / 50.0F, 0.7F, 1.1F) * (0.9F + 0.1F * obj4.ratio1442);
                            guiShapeRenderer30.draw41(f2 * obj4.ratio1442 * obj4.ratio1442 * (3.0F - 2.0F * obj4.ratio1442));
                            graphics.pose().pushMatrix();
                            graphics.pose().translate(this.vector3f20.x, this.vector3f20.y);
                            graphics.pose().scale(f3, f3);
                            this.drawStrip(graphics, obj8, obj6, flag2 ? -104.0F : 8.0F);
                            graphics.pose().popMatrix();
                        }
                    }
                }

                guiShapeRenderer30.draw41(f2);
            }
        } else {
            this.table100.clear();
        }
    }

    private void drawStrip(GuiGraphicsExtractor graphics, EnumMap enumMap, long l, float f) {
        float obj = 3.0F;
        String[] strings = new String[this.entries131.size()];

        for (int i = 0; i < this.entries131.size(); i++) {
            long obj2 = Math.max(0L, (Long)enumMap.get(this.entries131.get(i)) - l);
            strings[i] = seconds(obj2);
            obj += 17.0F + WidgetDrawing.width(WidgetDrawing.face28, strings[i], 10.5F) + 7.0F;
        }

        float obj4 = -obj / 2.0F;
        float f6 = f + 12.0F - 1.0F;
        WidgetDrawing.drawPanel(graphics, obj4, f, obj, 24.0F, 8.0F);
        float f2 = obj4 + 5.0F;

        for (int i2 = 0; i2 < this.entries131.size(); i2++) {
            EnemyCooldownsModule.Kind obj3 = (EnemyCooldownsModule.Kind)this.entries131.get(i2);
            long l2 = Math.max(0L, (Long)enumMap.get(obj3) - l);
            float f3 = Mth.clamp((float)l2 / 60000.0F, 0.0F, 1.0F);
            HudDrawing.item(graphics, obj3.itemStack17, f2, f6 - 7.0F, 14.0F);
            float f4 = WidgetDrawing.width(WidgetDrawing.face28, strings[i2], 10.5F);
            int i3 = l2 < 5000L ? -9508952 : WidgetDrawing.blendColor16();
            WidgetDrawing.text(graphics, WidgetDrawing.face28, strings[i2], f2 + 14.0F + 3.0F, f6, 10.5F, i3);
            float f5 = 17.0F + f4;
            WidgetDrawing.drawProgressBar(graphics, f2, f + 24.0F - 3.5F, f5, 2.0F, f3, WidgetDrawing.accent(0.9F));
            f2 += f5 + 7.0F;
        }
    }

    public static String seconds(long l) {
        long obj = (l + 999L) / 1000L;
        return obj >= 60L ? String.format(Locale.ROOT, "%d:%02d", obj / 60L, obj % 60L) : obj + "s";
    }

    private static EnemyCooldownsModule.Strip lmb_extractRenderState_0(UUID uuid) {
        return new EnemyCooldownsModule.Strip();
    }

    private static EnumMap lmb_start_0(UUID uuid) {
        return new EnumMap<>(EnemyCooldownsModule.Kind.class);
    }

    private static boolean lmb_tick_1(long l, Long l2) {
        return l2 <= l;
    }

    private static ItemStack[] lmb_tick_0(UUID uuid) {
        return new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY};
    }

    public static Predicate<Long> makePredicate34(long l) {
        return (_p0) -> EnemyCooldownsModule.readValue843(l, (Long)_p0);
    }

    public static Predicate<EnemyCooldownsModule.Kind> makePredicate35(EnemyCooldownsModule enemyCooldownsModule) {
        return (_p0) -> EnemyCooldownsModule.readINSTANCE15(enemyCooldownsModule, (EnemyCooldownsModule.Kind)_p0);
    }

    public static ItemStack[] readValue842(UUID uuid) {
        return lmb_tick_0(uuid);
    }

    public static boolean readValue843(long l, Long l2) {
        return lmb_tick_1(l, l2);
    }

    public static EnumMap readValue844(UUID uuid) {
        return lmb_start_0(uuid);
    }

    public static EnemyCooldownsModule.Strip readValue845(UUID uuid) {
        return lmb_extractRenderState_0(uuid);
    }

    public static boolean readINSTANCE15(EnemyCooldownsModule enemyCooldownsModule, EnemyCooldownsModule.Kind kind) {
        return enemyCooldownsModule.shows(kind);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer30 = instance;
    }

    public enum Kind {
        PEARL(Items.ENDER_PEARL),
        TOTEM(Items.TOTEM_OF_UNDYING),
        DUST(Items.SUGAR),
        DISORIENTATION(Items.ENDER_EYE);

        public final Item item18;
        public final ItemStack itemStack17;

        Kind(Item item) {
            this.item18 = item;
            this.itemStack17 = new ItemStack(item);
        }

        private static EnemyCooldownsModule.Kind[] $values() {
            return new EnemyCooldownsModule.Kind[]{PEARL, TOTEM, DUST, DISORIENTATION};
        }
    }

    public static final class Strip {
        public Player player9;
        public boolean enabled449;
        public float ratio1442;
    }
}
