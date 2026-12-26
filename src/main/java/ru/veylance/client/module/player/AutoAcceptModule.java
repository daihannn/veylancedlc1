package ru.veylance.client.module.player;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.MultiSelectSetting;

import java.lang.reflect.Array;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.ClickEvent.SuggestCommand;

public final class AutoAcceptModule extends ClientModule {
    private static final String[] labelArray59;
    private static final String[] labelArray60;
    private final BooleanSetting teleportRequestsSetting;
    private final BooleanSetting clanInvitesSetting;
    private final MultiSelectSetting acceptSetting;
    private final ChoiceSetting teleportFromSetting;
    private final BooleanSetting clanOnlyFromFriendsSetting;
    private boolean enabled389;
    private long stamp341;

    public AutoAcceptModule() {
        super("autoaccept", "AutoAccept", ModuleCategory.PLAYER, "hud-user", 80.0F, false);
        this.teleportRequestsSetting = new BooleanSetting("tp", "Teleport requests", true);
        this.clanInvitesSetting = new BooleanSetting("clan", "Clan invites", true);
        BooleanSetting teleportRequestsSetting = this.teleportRequestsSetting;
        BooleanSetting clanInvitesSetting = this.clanInvitesSetting;
        List list = List.of(teleportRequestsSetting, clanInvitesSetting);
        this.acceptSetting = (MultiSelectSetting)this.addSetting(new MultiSelectSetting("accept", "Accept", list));
        List list2 = List.of("Friends", "Everyone");
        this.teleportFromSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("from", "Teleport from", list2, "Friends"));
        this.clanOnlyFromFriendsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("clanfriends", "Clan only from friends", true));
        ChoiceSetting teleportFromSetting = this.teleportFromSetting;
        BooleanSetting teleportRequestsSetting2 = this.teleportRequestsSetting;
        Objects.requireNonNull(teleportRequestsSetting2);
        BooleanSupplier booleanSupplier = resolveBooleanSupplier54(teleportRequestsSetting2);
        teleportFromSetting.setVisibility(booleanSupplier);
        BooleanSetting clanOnlyFromFriendsSetting = this.clanOnlyFromFriendsSetting;
        BooleanSetting clanInvitesSetting2 = this.clanInvitesSetting;
        Objects.requireNonNull(clanInvitesSetting2);
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier30(clanInvitesSetting2);
        clanOnlyFromFriendsSetting.setVisibility(booleanSupplier2);
    }

    public static void process258(Component var0_arg) {
        Object obj = var0_arg;
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AutoAcceptModule> clazz = AutoAcceptModule.class;
        AutoAcceptModule autoAcceptModule = (AutoAcceptModule)instance.getByClass(clazz);
        if (autoAcceptModule != null && autoAcceptModule.isEnabled() && Minecraft.getInstance().player != null) {
            execStep218(autoAcceptModule, obj);
        }
        }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    private static BooleanSupplier resolveBooleanSupplier54(BooleanSetting booleanSetting) {
        return makeReturn462(booleanSetting);
    }

    private static BooleanSupplier resolveBooleanSupplier30(BooleanSetting booleanSetting) {
        return makeReturn463(booleanSetting);
    }

    public static void tickImpl(Object instance, Object obj) {
        if (((AutoAcceptModule)instance).enabled389 && ((Minecraft)obj).getConnection() != null) {
            ((AutoAcceptModule)instance).enabled389 = false;
            ((Minecraft)obj).getConnection().sendCommand("tpaccept");
        }
    }

    public static void execStep218(Object obj, Object obj2) {
        String obj3 = ((Component)obj2).getString().replaceAll("§.", "");
        Locale root = Locale.ROOT;
        String str = obj3.toLowerCase(root);
        long l = ((AutoAcceptModule)obj).stamp341;
        long l2 = System.currentTimeMillis();
        if (Long.compare(l, l2) > 0) {
            Object obj4 = resolveObject567(obj2, "Вступить");
            if (obj4 != null) {
                execStep615(obj4);
                ((AutoAcceptModule)obj).stamp341 = 0L;
                return;
            }
        }

        Object teleportRequestsValue = ((AutoAcceptModule)obj).teleportRequestsSetting.getValue();
        if ((Boolean)teleportRequestsValue) {
            String[] obj5 = labelArray59;
            if (evalCheck4(str, obj5)) {
                Object teleportFromValue = ((AutoAcceptModule)obj).teleportFromSetting.getValue();
                if ("Everyone".equals(teleportFromValue)) {
                    ((AutoAcceptModule)obj).enabled389 = true;
                } else {
                    for (Object obj6 : FriendsManager.INSTANCE.list()) {
                        String obj7 = (String)obj6;
                        Locale root2 = Locale.ROOT;
                        String str2 = obj7.toLowerCase(root2);
                        if (str.contains(str2)) {
                            ((AutoAcceptModule)obj).enabled389 = true;
                            break;
                        }
                    }
                }
            }
        }

        Object clanInvitesValue = ((AutoAcceptModule)obj).clanInvitesSetting.getValue();
        if ((Boolean)clanInvitesValue) {
            String[] obj8 = labelArray60;
            if (evalCheck4(str, obj8)) {
                Object obj9 = resolveObject149(obj3, "приглашает");
                Object clanOnlyFromFriendsValue = ((AutoAcceptModule)obj).clanOnlyFromFriendsSetting.getValue();
                if ((Boolean)clanOnlyFromFriendsValue) {
                    if (obj9 == null) {
                        return;
                    }

                    if (!FriendsManager.INSTANCE.contains((String)obj9)) {
                        return;
                    }
                }

                Object obj10 = resolveObject567(obj2, "Вступить");
                if (obj10 != null) {
                    execStep615(obj10);
                } else {
                    long obj11 = System.currentTimeMillis() + 5000L;
                    ((AutoAcceptModule)obj).stamp341 = obj11;
                }
            }
        }
    }

    public static boolean evalCheck4(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int length = Array.getLength(obj2);

        for (int i = 0; i < length; i++) {
            Object obj5 = ((Object[])obj4)[i];
            Locale root = Locale.ROOT;
            String str = ((String)obj5).toLowerCase(root);
            if (((String)obj3).contains(str)) {
                return true;
            }
        }

        return false;

    }

    public static Object resolveObject149(Object obj, Object obj2) {
        int obj3 = ((String)obj).indexOf((String)obj2);
        if (obj3 <= 0) {
            return null;
        }

        String obj4 = ((String)obj).substring(0, obj3).strip();
        int i = obj4.lastIndexOf(32);
        if (i >= 0) {
            int obj5 = i + 1;
            obj4 = obj4.substring(obj5).strip();
        }

        return obj4;
    }

    public static void execStep615(Object obj) {
        Object obj2 = obj;
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            if (((String)obj).startsWith("/")) {
                obj2 = ((String)obj).substring(1);
            }

            connection.sendCommand((String)obj2);
        }
    }

    public static Object resolveObject567(Object obj, Object obj2) {
        Object obj3 = obj2;
        ClickEvent clickEvent = ((Component)obj).getStyle().getClickEvent();
        if (clickEvent != null && ((Component)obj).getString().contains((CharSequence)obj2)) {
            boolean obj4 = clickEvent instanceof RunCommand;
            if (obj4) {
                return ((RunCommand)clickEvent).command();
            }

            boolean obj5 = clickEvent instanceof SuggestCommand;
            if (obj5) {
                return ((SuggestCommand)clickEvent).command();
            }
        }

        for (Object obj6 : ((Component)obj).getSiblings()) {
            Object obj7 = resolveObject567((Component)obj6, obj3);
            if (obj7 != null) {
                return obj7;
            }
        }

        return null;
    }

    public static BooleanSupplier makeReturn462(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static BooleanSupplier makeReturn463(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    static {
        String[] obj = new String[]{"has requested teleport", "просит телепортироваться", "хочет телепортироваться к вам", "просит к вам телепортироваться"};
        labelArray59 = obj;
        String[] strings = new String[]{"приглашает вас в клан", "invited you to clan"};
        labelArray60 = strings;
    }

}
