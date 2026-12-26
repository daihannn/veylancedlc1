package ru.veylance.client.config;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.veylance.client.util.RecordSupport;

public final class InventoryPresetComparison {
    public static final int MATCHING_ITEM = 1;
    public static final int ITEM_ELSEWHERE = 2;
    public static final int ITEM_MISSING = 3;
    public final int[] slotStates = new int[37];
    public final List missingItems;
    public int requestedSlots;
    public int matchingItemSlots;
    public int misplacedItemSlots;
    public int unmatchedItemSlots;
    private static final Object DECORATIVE_BRACKETS;
    private static final Object DECORATIVE_SYMBOLS;

    private InventoryPresetComparison() {
        this.missingItems = new ArrayList();
    }

    public static InventoryPresetComparison of(InventoryPreset preset_arg, Minecraft minecraft_arg) {
        Object preset = preset_arg;
        Object minecraft = minecraft_arg;
        Object presetView = preset;
        Object minecraftView = minecraft;
        InventoryPresetComparison comparison = new InventoryPresetComparison();
        LocalPlayer player = ((Minecraft)minecraft).player;
        if (preset != null && player != null) {
            ItemStack[] currentStacks = new ItemStack[37];
            ItemStack[] desiredStacks = new ItemStack[37];

            for (int snapshotSlot = 0; snapshotSlot < 37; snapshotSlot++) {
                Object snapshotCurrentValue = currentImpl(player, snapshotSlot);
                currentStacks[snapshotSlot] = (ItemStack)(snapshotCurrentValue);
                Object snapshotDesiredValue = InventoryPreset.stackImpl(presetView, snapshotSlot, minecraftView);
                desiredStacks[snapshotSlot] = (ItemStack)(snapshotDesiredValue);
            }

            boolean[] reserved = new boolean[37];

            for (int matchSlot = 0; matchSlot < 37; matchSlot++) {
                if (!desiredStacks[matchSlot].isEmpty()) {
                    int requestedCount = comparison.requestedSlots + 1;
                    comparison.requestedSlots = requestedCount;
                    Object currentValue = currentStacks[matchSlot];
                    Object desiredValue = desiredStacks[matchSlot];
                    if (InventoryPresetApplier.matchesItem((ItemStack)currentValue, (ItemStack)desiredValue)) {
                        int[] states = comparison.slotStates;
                        states[matchSlot] = 1;
                        reserved[matchSlot] = true;
                        int matchingCount = comparison.matchingItemSlots + 1;
                        comparison.matchingItemSlots = matchingCount;
                    }
                }
            }

            for (int requestSlot = 0; requestSlot < 37; requestSlot++) {
                if (!desiredStacks[requestSlot].isEmpty() && comparison.slotStates[requestSlot] != 1) {
                    int sourceSlot = -1;

                    for (int candidateSlot = 0; candidateSlot < 37 && sourceSlot < 0; candidateSlot++) {
                        if (!reserved[candidateSlot]) {
                            Object sourceValue = currentStacks[candidateSlot];
                            Object requestValue = desiredStacks[requestSlot];
                            if (InventoryPresetApplier.matchesItem((ItemStack)sourceValue, (ItemStack)requestValue)) {
                                sourceSlot = candidateSlot;
                            }
                        }
                    }

                    if (sourceSlot >= 0) {
                        reserved[sourceSlot] = true;
                        int[] misplacedStates = comparison.slotStates;
                        misplacedStates[requestSlot] = 2;
                        int misplacedCount = comparison.misplacedItemSlots + 1;
                        comparison.misplacedItemSlots = misplacedCount;
                    } else {
                        int[] missingStates = comparison.slotStates;
                        missingStates[requestSlot] = 3;
                        int unmatchedCount = comparison.unmatchedItemSlots + 1;
                        comparison.unmatchedItemSlots = unmatchedCount;
                    }
                }
            }

            ArrayList representatives = new ArrayList();
            ArrayList requiredCounts = new ArrayList();
            int desiredLength = Array.getLength(desiredStacks);

            for (int desiredIndex = 0; desiredIndex < desiredLength; desiredIndex++) {
                Object desiredStack = desiredStacks[desiredIndex];
                if (!((ItemStack)desiredStack).isEmpty()) {
                    int selectedGroupIndex = -1;
                    int searchGroupIndex = 0;

                    while (true) {
                        int groupCount = representatives.size();
                        if (searchGroupIndex >= groupCount || selectedGroupIndex >= 0) {
                            if (selectedGroupIndex < 0) {
                                representatives.add(desiredStack);
                                Integer initialCount = ((ItemStack)desiredStack).getCount();
                                requiredCounts.add(initialCount);
                            } else {
                                Object previousCountValue = requiredCounts.get(selectedGroupIndex);
                                int previousCount = (Integer)previousCountValue;
                                int desiredCount = ((ItemStack)desiredStack).getCount();
                                Integer updatedRequiredCount = previousCount + desiredCount;
                                requiredCounts.set(selectedGroupIndex, updatedRequiredCount);
                            }
                            break;
                        }

                        Object representative = representatives.get(searchGroupIndex);
                        if (sameMissingItemGroupImpl((ItemStack)representative, desiredStack)) {
                            selectedGroupIndex = searchGroupIndex;
                        }

                        searchGroupIndex++;
                    }
                }
            }

            int groupIndex = 0;

            while (true) {
                int representativeCount = representatives.size();
                if (groupIndex >= representativeCount) {
                    return (InventoryPresetComparison)(comparison);
                }

                Object groupValue = representatives.get(groupIndex);
                ItemStack groupStack = (ItemStack)groupValue;
                int availableCount = 0;
                ItemStack[] inventoryStacks = currentStacks;
                int inventoryLength = Array.getLength(currentStacks);

                for (int inventoryIndex = 0; inventoryIndex < inventoryLength; inventoryIndex++) {
                    Object currentStackValue = inventoryStacks[inventoryIndex];
                    if (!((ItemStack)currentStackValue).isEmpty() && sameMissingItemGroupImpl(currentStackValue, groupStack)) {
                        int stackCount = ((ItemStack)currentStackValue).getCount();
                        availableCount += stackCount;
                    }
                }

                Object requiredCountValue = requiredCounts.get(groupIndex);
                int deficit = (Integer)requiredCountValue - availableCount;
                if (deficit > 0) {
                    List needs = comparison.missingItems;
                    ItemStack singleStack = groupStack.copyWithCount(1);
                    Object queryText = queryImpl(groupStack);
                    InventoryPresetComparison.Need need = new InventoryPresetComparison.Need(singleStack, deficit, (String)queryText);
                    needs.add(need);
                }

                groupIndex++;
            }
        } else {
            return (InventoryPresetComparison)(comparison);
        }

        }

    public static ItemStack current(Player player, int slot) {
        return (ItemStack)currentImpl(player, slot);
    }

    public static boolean sameMissingItemGroup(ItemStack first, ItemStack second) {
        return sameMissingItemGroupImpl(first, second);
    }

    public static String query(ItemStack stack) {
        return (String)queryImpl(stack);
    }

    public static Object currentImpl(Object player, int slot) {
        if (player == null) {
            return ItemStack.EMPTY;
        }

        ItemStack currentStack;
        if (slot == 36) {
            currentStack = ((Player)player).getOffhandItem();
        } else {
            currentStack = ((Player)player).getInventory().getItem(slot);
        }

        return currentStack;
    }

    public static Object queryImpl(Object stack) {
        Object searchText = cleanSearchText(((ItemStack)stack).getHoverName().getString());
        if (((String)searchText).isEmpty()) {
            searchText = cleanSearchText(((ItemStack)stack).getItemName().getString());
        }

        return searchText;
    }

    public static boolean sameMissingItemGroupImpl(Object first, Object second) {
        if (!ItemStack.isSameItem((ItemStack)first, (ItemStack)second)) {
            return false;
        }

        DataComponentType firstPotionType = DataComponents.POTION_CONTENTS;
        Object firstPotion = ((ItemStack)first).get(firstPotionType);
        DataComponentType secondPotionType = DataComponents.POTION_CONTENTS;
        Object secondPotion = ((ItemStack)second).get(secondPotionType);
        if (!Objects.equals(firstPotion, secondPotion)) {
            return false;
        }

        DataComponentType firstNameType = DataComponents.CUSTOM_NAME;
        Object firstName = ((ItemStack)first).get(firstNameType);
        DataComponentType secondNameType = DataComponents.CUSTOM_NAME;
        Object secondName = ((ItemStack)second).get(secondNameType);
        return Objects.equals(firstName, secondName);
    }

    public static Object cleanSearchText(Object text) {
        String unformatted = ChatFormatting.stripFormatting((String)text);
        if (unformatted == null) {
            return "";
        }

        Object symbolsPattern = DECORATIVE_SYMBOLS;
        String bracketsCleaned = ((Pattern)DECORATIVE_BRACKETS).matcher(unformatted).replaceAll(" ");
        return ((Pattern)symbolsPattern).matcher(bracketsCleaned).replaceAll(" ").replaceAll("\\s+", " ").strip();
    }

    static {
        Pattern obj = Pattern.compile("[\\[【][^\\[\\]【】\\p{L}\\p{N}]*[\\]】]");
        DECORATIVE_BRACKETS = obj;
        Pattern pattern = Pattern.compile("[*\\u2605\\u2606\\u2721-\\u274B\\u2B50\\uE000-\\uF8FF]");
        DECORATIVE_SYMBOLS = pattern;
    }

    public record Need(ItemStack stack, int count, String query) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(recordString((InventoryPresetComparison.Need)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return recordHash((InventoryPresetComparison.Need)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public ItemStack stack() {
            return (ItemStack)stackImpl(this);
        }

        public int count() {
            return countImpl(this);
        }

        public String query() {
            return (String)queryImpl(this);
        }

        private static String recordString(InventoryPresetComparison.Need record) {
            return RecordSupport.toString(record, InventoryPresetComparison.Need.class, "stack;count;query", "1:stack\n1:count\n1:query");
        }

        private static int recordHash(InventoryPresetComparison.Need record) {
            return RecordSupport.hashCode(record, InventoryPresetComparison.Need.class, "stack;count;query", "1:stack\n1:count\n1:query");
        }

        private static boolean recordEquals(InventoryPresetComparison.Need record, Object other) {
            return RecordSupport.equals(record, other, InventoryPresetComparison.Need.class, "stack;count;query", "1:stack\n1:count\n1:query");
        }

        public static int countImpl(Object instance) {
            return ((InventoryPresetComparison.Need)instance).count;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((InventoryPresetComparison.Need)instance, other);
        }

        public static Object queryImpl(Object instance) {
            return ((InventoryPresetComparison.Need)instance).query;
        }

        public static Object stackImpl(Object instance) {
            return ((InventoryPresetComparison.Need)instance).stack;
        }

    }
}
