package ru.veylance.client.util;
import ru.veylance.client.hud.HudVitalsAnimation;
import ru.veylance.client.module.visuals.NoRenderModule;

import java.lang.reflect.Array;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class UiComponent {
    private static final Identifier[][][] resourceIdArray4;
    private static final Identifier[][] resourceIdArray5;
    private static final Identifier resourceId8;
    private static final Identifier resourceId9;
    private static final Identifier resourceId10;
    private static final Identifier resourceId11;
    private static long stamp124;
    private static Object state183;
    private static Object state184;

    private UiComponent() {
    }

    public static void process137(Player player) {
        long obj = System.nanoTime();
        Level level2 = player == null ? null : player.level();
        float f = stamp124 != 0L && state183 == player && state184 == level2 ? Math.max(0.0F, (float)(obj - stamp124) / 1.0E9F) : 0.0F;
        stamp124 = obj;
        state183 = player;
        state184 = level2;
        if (player == null) {
            HudVitalsAnimation.INSTANCE.reset();
        } else {
            HudVitalsAnimation.INSTANCE
                .update(
                    player,
                    level2,
                    player.getHealth(),
                    (float)player.getAttributeValue(Attributes.MAX_HEALTH),
                    player.getAbsorptionAmount(),
                    player.getFoodData().getFoodLevel(),
                    player.getFoodData().getSaturationLevel(),
                    f
                );
        }
    }

    public static void render150(
        GuiGraphicsExtractor graphics, Player player, int i, int i2, int i3, int i4, float f, int i5, int i6, boolean flag, RandomSource randomSource
    ) {
        HudVitalsAnimation instance = HudVitalsAnimation.INSTANCE;
        int i7 = player.hasEffect(MobEffects.POISON)
            ? 1
            : (player.hasEffect(MobEffects.WITHER) && !NoRenderModule.hidden(NoRenderModule.Aspect.BLACK_HEARTS) ? 2 : (player.isFullyFrozen() ? 4 : 0));
        int i8 = player.level().getLevelData().isHardcore() ? 1 : 0;
        int i9 = Mth.ceil(f / 2.0F);
        int i10 = Mth.ceil(instance.absorption() / 2.0F);

        for (int i11 = i9 + i10 - 1; i11 >= 0; i11--) {
            int obj = i + i11 % 10 * 8;
            int i12 = i2 - i11 / 10 * i3;
            if (i5 + instance.absorption() <= 4.0F) {
                i12 += randomSource.nextInt(2);
            }

            if (i11 < i9 && i11 == i4) {
                i12 -= 2;
            }

            float obj2 = i11 < i9
                ? Math.min(1.0F, HudVitalsAnimation.iconAmount(instance.maxHealth(), i11))
                : Math.min(1.0F, HudVitalsAnimation.iconAmount(instance.absorption(), i11 - i9));
            if (i11 < i9 && i11 * 2 < Math.max(i5, i6)) {
                obj2 = 1.0F;
            }

            if (!(obj2 <= 0.0F)) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, resourceIdArray5[i8][flag ? 1 : 0], obj, i12, 9, 9, obj2);
                if (i11 >= i9) {
                    render149(
                        graphics,
                        resourceIdArray4[i7 == 2 ? 2 : 3][i8][0],
                        resourceIdArray4[i7 == 2 ? 2 : 3][i8][1],
                        obj,
                        i12,
                        HudVitalsAnimation.iconAmount(instance.absorption(), i11 - i9),
                        1.0F
                    );
                }

                if (flag && i11 * 2 < i6) {
                    graphics.blitSprite(RenderPipelines.GUI_TEXTURED, resourceIdArray4[i7][i8][i11 * 2 + 1 == i6 ? 2 : 3], obj, i12, 9, 9, obj2);
                }

                if (i11 < i9) {
                    render149(graphics, resourceIdArray4[i7][i8][0], resourceIdArray4[i7][i8][1], obj, i12, HudVitalsAnimation.iconAmount(instance.health(), i11), obj2);
                }
            }
        }
    }

    public static void food(GuiGraphicsExtractor graphics, Identifier id, int i, int i2, int i3, float f) {
        boolean obj = id.getPath().contains("hunger");
        render149(graphics, obj ? resourceId10 : resourceId8, obj ? resourceId11 : resourceId9, i, i2, HudVitalsAnimation.iconAmount(f, i3), 1.0F);
    }

    public static void render149(GuiGraphicsExtractor graphics, Identifier id, Identifier id2, int i, int i2, float f, float f2) {
        float obj = Math.max(0.0F, Math.min(2.0F, f));
        if (!(obj <= 0.0F) && !(f2 <= 0.0F)) {
            float obj2 = Math.max(0.0F, obj - 1.0F);
            float f3 = obj <= 1.0F ? obj : 2.0F - obj;
            if (f3 > 0.001F) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, id, i, i2, 9, 9, f3 * f2);
            }

            if (obj2 > 0.001F) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, id2, i, i2, 9, 9, obj2 * f2);
            }
        }
    }

    private static Identifier sprite(String str) {
        return Identifier.withDefaultNamespace("hud/" + str);
    }

    static {
        Identifier[][][] obj = new Identifier[5][2][4];
        resourceIdArray4 = obj;
        Identifier[][] idArr = new Identifier[2][2];
        resourceIdArray5 = idArr;
        Identifier id = sprite("food_half");
        resourceId8 = id;
        Identifier id2 = sprite("food_full");
        resourceId9 = id2;
        Identifier id3 = sprite("food_half_hunger");
        resourceId10 = id3;
        Identifier id4 = sprite("food_full_hunger");
        resourceId11 = id4;
        String[] strings = new String[]{"", "poisoned_", "withered_", "absorbing_", "frozen_"};
        int i = 0;

        while (true) {
            int length = Array.getLength(strings);
            if (i >= length) {
                for (int i3 = 0; i3 < 2; i3++) {
                    String obj8;
                    if (i3 == 1) {
                        obj8 = "_hardcore";
                    } else {
                        obj8 = "";
                    }

                    String obj9 = ("heart/container" + obj8);
                    Object obj10 = ((Object[])resourceIdArray5)[i3];
                    Identifier id9 = sprite(obj9);
                    ((Object[])obj10)[0] = id9;
                    Object obj11 = ((Object[])resourceIdArray5)[i3];
                    Identifier id10 = sprite((obj9 + "_blinking"));
                    ((Object[])obj11)[1] = id10;
                }

                break;
            }

            for (int i2 = 0; i2 < 2; i2++) {
                Object obj2 = strings[i];
                String str;
                if (i2 == 1) {
                    str = "hardcore_";
                } else {
                    str = "";
                }

                String obj3 = ("heart/" + obj2 + str);
                Object obj4 = ((Object[])((Object[])resourceIdArray4)[i])[i2];
                Identifier id5 = sprite((obj3 + "half"));
                ((Object[])obj4)[0] = id5;
                Object obj5 = ((Object[])((Object[])resourceIdArray4)[i])[i2];
                Identifier id6 = sprite((obj3 + "full"));
                ((Object[])obj5)[1] = id6;
                Object obj6 = ((Object[])((Object[])resourceIdArray4)[i])[i2];
                Identifier id7 = sprite((obj3 + "half_blinking"));
                ((Object[])obj6)[2] = id7;
                Object obj7 = ((Object[])((Object[])resourceIdArray4)[i])[i2];
                Identifier id8 = sprite((obj3 + "full_blinking"));
                ((Object[])obj7)[3] = id8;
            }

            i++;
        }

    }
}
