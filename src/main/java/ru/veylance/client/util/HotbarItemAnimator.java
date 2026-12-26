package ru.veylance.client.util;
import ru.veylance.client.hud.HotbarHudWidget;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class HotbarItemAnimator {
    private static final int SLOT_COUNT = 10;
    private static final int OFFHAND_SLOT = 9;
    private static final float TRANSFER_DURATION_SECONDS = 0.28F;
    private static final float ARRIVAL_DURATION_SECONDS = 0.22F;
    private static final float DEPARTURE_DURATION_SECONDS = 0.14F;
    private final ItemStack[] stacks = new ItemStack[10];
    private final HotbarItemAnimator.Motion[] motions = new HotbarItemAnimator.Motion[10];
    private final List leavingMotions = new ArrayList();
    private Player player;
    private Object level;
    private boolean initialized;

    public HotbarItemAnimator() {
        Arrays.fill(this.stacks, ItemStack.EMPTY);
    }

    public void update(Player player, float deltaSeconds) {
        if (player == null) {
            this.reset();
        } else {
            if (this.player != player || this.level != player.level()) {
                this.reset();
                this.player = player;
                this.level = player.level();
            }

            ItemStack[] obj = new ItemStack[10];

            for (int i = 0; i < 9; i++) {
                obj[i] = player.getInventory().getItem(i);
            }

            obj[9] = player.getOffhandItem();
            boolean flag = Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen;
            this.updateItems(obj, flag, deltaSeconds);
        }
    }

    public void render(GuiGraphicsExtractor graphics, float originX, float originY, HotbarItemAnimator.StackDrawer drawer) {
        if (this.initialized) {
            for (int i = 0; i < 10; i++) {
                if (!this.stacks[i].isEmpty()) {
                    HotbarItemAnimator.Motion obj = this.motions[i];
                    draw(
                        graphics,
                        drawer,
                        this.stacks[i],
                        "slot." + i,
                        obj == null
                            ? new HotbarItemAnimator.Position(slotX(i), HotbarHudWidget.slotTop(), 1.0F)
                            : HotbarItemAnimator.Motion.readValue959(obj),
                        originX,
                        originY
                    );
                }
            }

            for (HotbarItemAnimator.Motion motion : (Iterable<HotbarItemAnimator.Motion>)(Object)(this.leavingMotions)) {
                draw(
                    graphics,
                    drawer,
                    HotbarItemAnimator.Motion.readStack2(motion),
                    "leaving." + System.identityHashCode(motion),
                    HotbarItemAnimator.Motion.readValue959(motion),
                    originX,
                    originY
                );
            }
        }
    }

    private void updateItems(ItemStack[] items, boolean containerOpen, float deltaSeconds) {
        if (!this.initialized) {
            for (int i3 = 0; i3 < 10; i3++) {
                this.stacks[i3] = items[i3].copy();
            }

            this.initialized = true;
        } else {
            float obj = Float.isFinite(deltaSeconds) ? Math.min(0.05F, Math.max(0.0F, deltaSeconds)) : 0.0F;
            boolean[] flags = new boolean[10];
            boolean[] flags2 = new boolean[10];
            HotbarItemAnimator.Position[] positionArr = new HotbarItemAnimator.Position[10];
            int[] ints = new int[10];
            int[] ints2 = new int[10];
            Arrays.fill(ints2, -1);

            for (int i = 0; i < 10; i++) {
                flags[i] = !ItemStack.matches(this.stacks[i], items[i]);
                flags2[i] = sameIgnoringDamage(this.stacks[i], items[i]);
                positionArr[i] = this.motions[i] == null
                    ? new HotbarItemAnimator.Position(slotX(i), HotbarHudWidget.slotTop(), 1.0F)
                    : HotbarItemAnimator.Motion.readValue959(this.motions[i]);
            }

            for (int i4 = 0; i4 < 10; i4++) {
                if (flags[i4] && flags2[i4]) {
                    for (int i2 = 0; i2 < 10; i2++) {
                        if (i2 != i4
                            && flags[i2]
                            && ItemStack.matches(this.stacks[i2], items[i4])
                            && ItemStack.matches(this.stacks[i4], items[i2])) {
                            flags2[i4] = false;
                            flags2[i2] = false;
                            break;
                        }
                    }
                }
            }

            for (int i5 = 0; i5 < 10; i5++) {
                if (flags[i5] && !this.stacks[i5].isEmpty()) {
                    ints[i5] = flags2[i5] ? Math.max(0, this.stacks[i5].getCount() - items[i5].getCount()) : this.stacks[i5].getCount();
                }
            }

            this.matchSources(items, flags, flags2, ints, ints2, true);
            this.matchSources(items, flags, flags2, ints, ints2, false);

            for (int i6 = 0; i6 < 10; i6++) {
                if (!flags[i6]) {
                    if (this.motions[i6] != null && HotbarItemAnimator.Motion.readValue960(this.motions[i6], obj)) {
                        this.motions[i6] = null;
                    }
                } else if (items[i6].isEmpty()) {
                    this.motions[i6] = null;
                } else if (flags2[i6]) {
                    if (containerOpen && items[i6].getCount() > this.stacks[i6].getCount()) {
                        HotbarItemAnimator.Position obj2 = this.motions[i6] == null
                            ? new HotbarItemAnimator.Position(slotX(i6), HotbarHudWidget.slotTop(), 0.72F)
                            : positionArr[i6];
                        this.motions[i6] = arrivalMotion(items[i6], obj2, i6);
                    } else if (this.motions[i6] != null && HotbarItemAnimator.Motion.readValue960(this.motions[i6], obj)) {
                        this.motions[i6] = null;
                    }
                } else if (ints2[i6] >= 0) {
                    int obj3 = ints2[i6];
                    float f = slotX(i6) < HotbarItemAnimator.Position.readX(positionArr[obj3]) ? -8.0F : 8.0F;
                    this.motions[i6] = new HotbarItemAnimator.Motion(
                        items[i6], positionArr[obj3], new HotbarItemAnimator.Position(slotX(i6), HotbarHudWidget.slotTop(), 1.0F), 0.28F, f
                    );
                } else {
                    HotbarItemAnimator.Position obj4 = this.takeLeavingPosition(items[i6]);
                    if (obj4 == null) {
                        obj4 = new HotbarItemAnimator.Position(slotX(i6), HotbarHudWidget.slotTop(), 0.0F);
                    }

                    this.motions[i6] = arrivalMotion(items[i6], obj4, i6);
                }
            }

            this.leavingMotions.removeIf(makePredicate5(obj));

            for (int i7 = 0; i7 < 10; i7++) {
                if (flags[i7] && !flags2[i7] && ints[i7] > 0) {
                    ItemStack obj5 = this.stacks[i7].copyWithCount(ints[i7]);
                    HotbarItemAnimator.Position position = positionArr[i7];
                    this.leavingMotions
                        .add(
                            new HotbarItemAnimator.Motion(
                                obj5,
                                position,
                                new HotbarItemAnimator.Position(
                                    HotbarItemAnimator.Position.readX(position), HotbarItemAnimator.Position.readY2(position), 0.0F
                                ),
                                0.14F,
                                0.0F
                            )
                        );
                }

                if (flags[i7]) {
                    this.stacks[i7] = items[i7].copy();
                }
            }
        }
    }

    private void matchSources(ItemStack[] items, boolean[] changed, boolean[] sameKind, int[] remainingCounts, int[] sourceSlots, boolean exactMatch) {
        for (int i = 0; i < 10; i++) {
            if (changed[i] && !sameKind[i] && !items[i].isEmpty() && sourceSlots[i] < 0) {
                int obj = -1;
                float positiveInfinity = Float.POSITIVE_INFINITY;

                for (int i2 = 0; i2 < 10; i2++) {
                    if (i2 != i && remainingCounts[i2] >= items[i].getCount()) {
                        boolean obj2 = exactMatch ? ItemStack.matches(this.stacks[i2], items[i]) : sameIgnoringDamage(this.stacks[i2], items[i]);
                        float f = Math.abs(slotX(i2) - slotX(i));
                        if (obj2 && f < positiveInfinity) {
                            obj = i2;
                            positiveInfinity = f;
                        }
                    }
                }

                if (obj >= 0) {
                    sourceSlots[i] = obj;
                    remainingCounts[obj] -= items[i].getCount();
                }
            }
        }
    }

    private HotbarItemAnimator.Position takeLeavingPosition(ItemStack stack) {
        for (int i = 0; i < 2; i++) {
            for (int i2 = 0; i2 < this.leavingMotions.size(); i2++) {
                HotbarItemAnimator.Motion obj = (HotbarItemAnimator.Motion)this.leavingMotions.get(i2);
                boolean flag = i == 0
                    ? ItemStack.matches(HotbarItemAnimator.Motion.readStack2(obj), stack)
                    : HotbarItemAnimator.Motion.readStack2(obj).getCount() == stack.getCount()
                        && sameIgnoringDamage(HotbarItemAnimator.Motion.readStack2(obj), stack);
                if (flag) {
                    this.leavingMotions.remove(i2);
                    return HotbarItemAnimator.Motion.readValue959(obj);
                }
            }
        }

        return null;
    }

    private static HotbarItemAnimator.Motion arrivalMotion(ItemStack stack, HotbarItemAnimator.Position start, int slot) {
        return new HotbarItemAnimator.Motion(stack, start, new HotbarItemAnimator.Position(slotX(slot), HotbarHudWidget.slotTop(), 1.0F), 0.22F, 0.0F);
    }

    private static void draw(
        GuiGraphicsExtractor graphics,
        HotbarItemAnimator.StackDrawer drawer,
        ItemStack stack,
        String key,
        HotbarItemAnimator.Position position,
        float originX,
        float originY
    ) {
        if (!(HotbarItemAnimator.Position.readScale(position) <= 0.01F) && !stack.isEmpty()) {
            graphics.pose().pushMatrix();
            float f = HotbarHudWidget.slotSize() / 2.0F;
            graphics.pose()
                .translate(
                    originX + HotbarItemAnimator.Position.readX(position) + f,
                    originY + HotbarItemAnimator.Position.readY2(position) + f
                );
            graphics.pose().scale(HotbarItemAnimator.Position.readScale(position), HotbarItemAnimator.Position.readScale(position));
            drawer.draw(graphics, stack, key, -f, -f);
            graphics.pose().popMatrix();
        }
    }

    private void reset() {
        Arrays.fill(this.stacks, ItemStack.EMPTY);
        Arrays.fill(this.motions, null);
        this.leavingMotions.clear();
        this.player = null;
        this.level = null;
        this.initialized = false;
    }

    private static boolean sameIgnoringDamage(ItemStack first, ItemStack second) {
        if (!first.isEmpty() && !second.isEmpty() && ItemStack.isSameItem(first, second)) {
            if (ItemStack.isSameItemSameComponents(first, second)) {
                return true;
            }

            DataComponentMap components = first.getComponents();
            DataComponentMap components2 = second.getComponents();
            int i = components.size() - (components.has(DataComponents.DAMAGE) ? 1 : 0);
            int i2 = components2.size() - (components2.has(DataComponents.DAMAGE) ? 1 : 0);
            if (i != i2) {
                return false;
            }

            for (TypedDataComponent typedDataComponent : components) {
                if (typedDataComponent.type() != DataComponents.DAMAGE && !Objects.equals(typedDataComponent.value(), components2.get(typedDataComponent.type()))) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private static float slotX(int slot) {
        return HotbarHudWidget.slotX(slot);
    }

    private static boolean lmb_update_0(float deltaSeconds, HotbarItemAnimator.Motion motion) {
        return HotbarItemAnimator.Motion.readValue960(motion, deltaSeconds);
    }

    public static Predicate<HotbarItemAnimator.Motion> makePredicate5(float f) {
        return (_p0) -> HotbarItemAnimator.readValue333(f, (HotbarItemAnimator.Motion)_p0);
    }

    public static boolean readValue333(float f, HotbarItemAnimator.Motion motion) {
        return lmb_update_0(f, motion);
    }

    public static final class Motion {
        private final ItemStack stack;
        private final HotbarItemAnimator.Position start;
        private final HotbarItemAnimator.Position end;
        private final float durationSeconds;
        private final float arcHeight;
        private float progress;

        public Motion(ItemStack stack2, HotbarItemAnimator.Position position, HotbarItemAnimator.Position position2, float f, float f2) {
            this.stack = stack2.copy();
            this.start = position;
            this.end = position2;
            this.durationSeconds = f;
            this.arcHeight = f2;
        }

        private boolean advance(float deltaSeconds) {
            this.progress = Math.min(1.0F, this.progress + deltaSeconds / this.durationSeconds);
            return this.progress >= 1.0F;
        }

        private HotbarItemAnimator.Position position() {
            float obj = this.progress * this.progress * (3.0F - 2.0F * this.progress);
            return new HotbarItemAnimator.Position(
                HotbarItemAnimator.Position.readX(this.start)
                    + (HotbarItemAnimator.Position.readX(this.end) - HotbarItemAnimator.Position.readX(this.start)) * obj,
                HotbarItemAnimator.Position.readY2(this.start)
                    + (HotbarItemAnimator.Position.readY2(this.end) - HotbarItemAnimator.Position.readY2(this.start)) * obj
                    + (float)Math.sin(obj * Math.PI) * this.arcHeight,
                HotbarItemAnimator.Position.readScale(this.start)
                    + (HotbarItemAnimator.Position.readScale(this.end) - HotbarItemAnimator.Position.readScale(this.start)) * obj
            );
        }

        public static HotbarItemAnimator.Position readValue959(HotbarItemAnimator.Motion motion) {
            return motion.position();
        }

        public static ItemStack readStack2(HotbarItemAnimator.Motion motion) {
            return motion.stack;
        }

        public static boolean readValue960(HotbarItemAnimator.Motion motion, float f) {
            return motion.advance(f);
        }
    }

    public record Position(float x, float y, float scale) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, HotbarItemAnimator.Position.class, "x;y;scale", "1:x\n1:y\n1:scale");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, HotbarItemAnimator.Position.class, "x;y;scale", "1:x\n1:y\n1:scale");
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(this, other, HotbarItemAnimator.Position.class, "x;y;scale", "1:x\n1:y\n1:scale");
        }

        public static float readX(HotbarItemAnimator.Position position) {
            return position.x;
        }

        public static float readY2(HotbarItemAnimator.Position position) {
            return position.y;
        }

        public static float readScale(HotbarItemAnimator.Position position) {
            return position.scale;
        }
    }

    @FunctionalInterface
    public interface StackDrawer {
        public void draw(GuiGraphicsExtractor graphics, ItemStack stack2, String str, float f, float f2);
    }
}
