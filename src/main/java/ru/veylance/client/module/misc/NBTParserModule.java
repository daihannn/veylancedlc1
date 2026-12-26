package ru.veylance.client.module.misc;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.hud.NotificationsHudWidget;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.component.DataComponentPatch.SplitResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.veylance.mixin.AbstractContainerScreenAccessor2;

public final class NBTParserModule extends ClientModule {
    public static final String label348 = "NBT";
    public static final String label352 = "Give command";
    private final KeyBindSetting copyBindSetting;
    private final ChoiceSetting formatSetting;
    private final BooleanSetting hoveredSlotSetting;

    public NBTParserModule() {
        super("nbtparser", "NBTParser", ModuleCategory.MISC, "hud-command", 0.0F, false);
        this.copyBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("copyBind", "Copy bind", 18));
        List list = List.of("NBT", "Give command");
        this.formatSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("format", "Format", list, "NBT"));
        this.hoveredSlotSetting = (BooleanSetting)this.addSetting(new BooleanSetting("hovered", "Hovered slot", true));
    }

    public void update98(Minecraft var1_arg, int i, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = obj;
        if (i2 == 1 && ((NBTParserModule)obj).isEnabled() && KeybindNames.isValidBind(i)) {
            int keyCode = ((NBTParserModule)obj).copyBindSetting.getKeyCode();
            if (i == keyCode) {
                if (((Minecraft)obj2).player != null && ((Minecraft)obj2).level != null && ((Minecraft)obj2).gui.overlay() == null) {
                    Screen obj4 = ((Minecraft)obj2).gui.screen();
                    ItemStack stack;
                    if (obj4 == null) {
                        stack = ((Minecraft)obj2).player.getMainHandItem();
                        if (stack.isEmpty()) {
                            NotificationsHudWidget.icon("NBTParser", "нет предмета в руке", "", -39296, "spark");
                            return;
                        }
                    } else {
                        Object hoveredSlotValue = ((NBTParserModule)obj).hoveredSlotSetting.getValue();
                        if (!(Boolean)hoveredSlotValue) {
                            return;
                        }

                        boolean obj5 = obj4 instanceof AbstractContainerScreen;
                        if (!obj5) {
                            return;
                        }

                        AbstractContainerScreen obj6 = (AbstractContainerScreen)obj4;
                        if (evalCheck84(obj4)) {
                            return;
                        }

                        Slot obj7 = ((AbstractContainerScreenAccessor2)obj6).veylance$hoveredSlot();
                        if (obj7 == null) {
                            return;
                        }

                        if (!obj7.hasItem()) {
                            return;
                        }

                        stack = obj7.getItem();
                    }

                    RegistryAccess obj8 = ((Minecraft)obj2).level.registryAccess();
                    NbtOps instance = NbtOps.INSTANCE;
                    RegistryOps registryOps = obj8.createSerializationContext(instance);

                    Object obj9;
                    try {
                        Object formatValue = ((NBTParserModule)obj3).formatSetting.getValue();
                        if ("Give command".equals(formatValue)) {
                            obj9 = resolveObject739(stack, registryOps);
                        } else {
                            DataResult obj10 = ItemStack.CODEC.encodeStart(registryOps, stack);
                            Object orThrow = obj10.getOrThrow();
                            obj9 = ((Tag)orThrow).toString();
                        }
                    } catch (RuntimeException failure) {
                        NotificationsHudWidget.icon("NBTParser", "не удалось прочитать NBT", "", -39296, "spark");
                        return;
                    }

                    ((Minecraft)obj2).keyboardHandler.setClipboard((String)obj9);
                    Object formatValue2 = ((NBTParserModule)obj).formatSetting.getValue();
                    boolean flag = "Give command".equals(formatValue2);
                    String str;
                    if (flag) {
                        str = "/give";
                    } else {
                        str = "NBT";
                    }

                    String string = stack.getHoverName().getString();
                    NotificationsHudWidget.item(str, "скопирован:", string, -9508952, stack, "");
                    return;
                }

                return;
            }
        }
        }

    private static void lmb_giveCommand_0(StringJoiner var0_arg, TypedDataComponent var1_arg, Tag var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Registry dataComponentType = BuiltInRegistries.DATA_COMPONENT_TYPE;
        DataComponentType dataComponentType2 = ((TypedDataComponent)obj2).type();
        String str = String.valueOf(dataComponentType.getKey(dataComponentType2));
        String str2 = String.valueOf(obj3);
        String str3 = (str + "=" + str2);
        ((StringJoiner)obj).add(str3);
        }

    private static Consumer<Tag> resolveConsumer35(StringJoiner stringJoiner, TypedDataComponent typedDataComponent) {
        return makeReturn205(stringJoiner, typedDataComponent);
    }

    public static boolean evalCheck84(Object obj) {
        for (Object obj2 : ((Screen)obj).children()) {
            GuiEventListener obj3 = (GuiEventListener)obj2;
            boolean flag = obj3 instanceof EditBox;
            if (flag && ((EditBox)obj3).isFocused()) {
                return true;
            }
        }

        return false;
    }

    public static Object resolveObject739(Object obj, Object obj2) {
        Object obj3 = obj2;
        StringJoiner stringJoiner = new StringJoiner(",", "[", "]").setEmptyValue("");
        SplitResult splitResult = ((ItemStack)obj).getComponentsPatch().split();

        for (Object obj4 : splitResult.added()) {
            TypedDataComponent obj5 = (TypedDataComponent)obj4;
            DataResult dataResult = obj5.encodeValue((DynamicOps)obj3);
            Optional opt = dataResult.result();
            Consumer consumer = resolveConsumer35(stringJoiner, obj5);
            opt.ifPresent(consumer);
        }

        for (Object obj6 : splitResult.removed()) {
            DataComponentType obj7 = (DataComponentType)obj6;
            String str = String.valueOf(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(obj7));
            String str2 = ("!" + str);
            stringJoiner.add(str2);
        }

        DefaultedRegistry item = BuiltInRegistries.ITEM;
        Item item2 = ((ItemStack)obj).getItem();
        String str3 = String.valueOf(item.getKey(item2));
        String str4 = String.valueOf(stringJoiner);
        int count = ((ItemStack)obj).getCount();
        return ("/give @s " + str3 + str4 + " " + count);
    }

    public static Consumer<Tag> makeReturn205(StringJoiner stringJoiner, TypedDataComponent typedDataComponent) {
        return (_p0) -> { NBTParserModule.writeValue320(stringJoiner, typedDataComponent, (Tag)_p0); };
    }

    public static void writeValue320(StringJoiner stringJoiner, TypedDataComponent typedDataComponent, Tag tag) {
        lmb_giveCommand_0(stringJoiner, typedDataComponent, tag);
    }

}
