package ru.veylance.client.hud;
import ru.veylance.client.util.AnimatedHudRows;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import ru.veylance.client.util.RecordSupport;

public final class TrackedItemsHudWidget implements HudWidget {
    private static final float ratio941 = 150.0F;
    private final AnimatedHudRows animatedHudRows2 = new AnimatedHudRows(((Function)((_p0) -> ((TrackedItemsHudWidget.Entry)_p0).id())));
    private List entries64 = List.of();
    private Object state185;

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.ITEMS;
    }

    @Override
    public boolean isVisible(Minecraft minecraft) {
        return this.animatedHudRows2.hasRows();
    }

    @Override
    public float width(Minecraft mc) {
        return WidgetDrawing.easeValue("w.items", !this.animatedHudRows2.hasRows() ? WidgetDrawing.compute124() : Math.max(150.0F, this.animatedHudRows2.shownRowExtent() * 156.0F - 6.0F));
    }

    @Override
    public float height(Minecraft mc) {
        return this.animatedHudRows2.hasRows() ? 30.0F : 32.0F;
    }

    @Override
    public void tick(Minecraft minecraft) {
        if (this.state185 != minecraft.level) {
            this.state185 = minecraft.level;
            this.animatedHudRows2.clear();
            this.entries64 = List.of();
        }

        if (minecraft.player == null) {
            this.entries64 = List.of();
        } else {
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            ItemCooldowns cooldowns = minecraft.player.getCooldowns();
            Inventory inventory = minecraft.player.getInventory();

            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack item = inventory.getItem(i);
                if (!item.isEmpty() && cooldowns.isOnCooldown(item)) {
                    Identifier cooldownGroup = cooldowns.getCooldownGroup(item);
                    linkedHashMap.putIfAbsent(
                        cooldownGroup,
                        new TrackedItemsHudWidget.Entry(
                            cooldownGroup, item.copy(), CooldownsHudWidget.remainingTicks(cooldowns, item), cooldowns.getCooldownPercent(item, 0.0F)
                        )
                    );
                }

                if (linkedHashMap.size() == 3) {
                    break;
                }
            }

            this.entries64 = List.copyOf(linkedHashMap.values());
        }
    }

    @Override
    public void update(Minecraft minecraft, float deltaSeconds) {
        this.animatedHudRows2.update(this.entries64, deltaSeconds);
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        if (!this.animatedHudRows2.hasRows()) {
            if (minecraft.gui.screen() instanceof HudEditorScreen || minecraft.gui.screen() instanceof ChatScreen) {
                WidgetDrawing.list(graphics, x, y, this.width(minecraft), 32.0F, "Item timers", null, "timer");
            }
        } else {
            for (AnimatedHudRows.Row row : (Iterable<AnimatedHudRows.Row>)(Object)(this.animatedHudRows2.rows())) {
                TrackedItemsHudWidget.Entry obj = (TrackedItemsHudWidget.Entry)row.value();
                float f = x + row.position() * 156.0F;
                float f2 = y + 15.0F;
                float f3 = AnimatedHudRows.beginRow(graphics, row, f, y, 150.0F, 30.0F);
                WidgetDrawing.drawRoundedPanel(graphics, f, y, 150.0F, 30.0F);
                HudDrawing.item(graphics, obj.stack(), f + 9.0F, f2 - 6.5F, 13.0F);
                float f4 = WidgetDrawing.chip(
                    graphics,
                    "items." + obj.id() + ".time",
                    f + 150.0F - 8.0F,
                    f2,
                    HudDrawing.clock(obj.ticks()),
                    obj.fraction(),
                    WidgetDrawing.white(0.7F)
                );
                WidgetDrawing.text(
                    graphics,
                    WidgetDrawing.face23,
                    WidgetDrawing.ellipsize(WidgetDrawing.face23, obj.stack().getHoverName().getString(), 11.0F, 121.0F - f4 - 12.0F),
                    f + 28.0F,
                    f2,
                    11.0F,
                    WidgetDrawing.white(0.9F)
                );
                AnimatedHudRows.end(graphics, f3);
            }
        }
    }

    public record Entry(Identifier id, ItemStack stack, int ticks, float fraction) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, TrackedItemsHudWidget.Entry.class, "id;stack;ticks;fraction", "1:id\n1:stack\n1:ticks\n1:fraction");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, TrackedItemsHudWidget.Entry.class, "id;stack;ticks;fraction", "1:id\n1:stack\n1:ticks\n1:fraction");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, TrackedItemsHudWidget.Entry.class, "id;stack;ticks;fraction", "1:id\n1:stack\n1:ticks\n1:fraction");
        }
    }

}
