package ru.veylance.client.module.misc;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;

public final class AutoDuelModule extends ClientModule {
    private static final Object state259;
    private static final List entries86;
    private final ChoiceSetting kitSetting;
    private final List entries87;
    private final Map table75;
    private int count663;
    private long stamp177;
    private long stamp178;
    private long stamp179;
    private double coord163;
    private double coord164;
    private double coord165;
    private boolean enabled214;

    public AutoDuelModule() {
        super("autoduel", "AutoDuel", ModuleCategory.MISC, "hud-sword", 0.0F, false);
        List list = entries86;
        this.kitSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("kit", "Kit", list, "Шары"));
        this.entries87 = new ArrayList();
        this.table75 = new HashMap();
    }

    public static AutoDuelModule active() {
        return (AutoDuelModule)activeImpl();
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        ((AutoDuelModule)instance).entries87.clear();
        ((AutoDuelModule)instance).table75.clear();
        ((AutoDuelModule)instance).count663 = 0;
        ((AutoDuelModule)instance).enabled214 = false;
        ((AutoDuelModule)instance).stamp178 = 0L;
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void apply15(int i, String var2_arg) {
        Object obj = this;
        Object obj2 = var2_arg;
        if (((String)obj2).contains("Выбор набора (1/1)")) {
            Map obj3 = ((AutoDuelModule)obj).table75;
            Integer i2 = i;
            obj3.put(i2, "kit");
        } else if (((String)obj2).contains("Настройка поединка")) {
            Map obj4 = ((AutoDuelModule)obj).table75;
            Integer i3 = i;
            obj4.put(i3, "setup");
        }
        }

    public void onChat(String str) {
        onChatImpl(this, str);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public static Object activeImpl() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        AutoDuelModule autoDuelModule;
        if (instance == null) {
            autoDuelModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<AutoDuelModule> clazz = AutoDuelModule.class;
            autoDuelModule = (AutoDuelModule)instance2.getByClass(clazz);
        }

        return autoDuelModule != null && autoDuelModule.isEnabled() ? autoDuelModule : null;
    }

    public static void onChatImpl(Object instance, Object obj) {
        Locale root = Locale.ROOT;
        String str = ((String)obj).toLowerCase(root);
        if (str.contains("начало") && str.contains("через") && str.contains("секунд!")) {
            ((AutoDuelModule)instance).setEnabled(false);
        }
    }

    public static void onDisableImpl(Object instance) {
        ((AutoDuelModule)instance).table75.clear();
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).level != null && ((Minecraft)obj).gameMode != null && ((Minecraft)obj).getConnection() != null) {
            if (((AutoDuelModule)instance).enabled214) {
                double obj2 = ((AutoDuelModule)instance).coord163;
                double d = ((AutoDuelModule)instance).coord164;
                double d2 = ((AutoDuelModule)instance).coord165;
                double d3 = Math.sqrt(player.distanceToSqr(obj2, d, d2));
                int i = d3 != 500.0 ? (!Double.isNaN(d3) && !Double.isNaN(500.0) ? Double.compare(d3, 500.0) : -1) : 0;
                if (i > 0) {
                    ((AutoDuelModule)instance).setEnabled(false);
                    return;
                }
            }

            double x = player.getX();
            ((AutoDuelModule)instance).coord163 = x;
            double y = player.getY();
            ((AutoDuelModule)instance).coord164 = y;
            double z = player.getZ();
            ((AutoDuelModule)instance).coord165 = z;
            ((AutoDuelModule)instance).enabled214 = true;
            Object obj3 = resolveObject719(obj);
            long l = System.currentTimeMillis();
            if (Long.compare(((AutoDuelModule)instance).stamp178, 0L) == 0) {
                int obj4 = ((List)obj3).size();
                long l2 = Math.max(1, obj4);
                long l3 = 800L * l2;
                long l4 = l + l3;
                ((AutoDuelModule)instance).stamp178 = l4;
            }

            long obj5 = ((AutoDuelModule)instance).stamp178;
            if (Long.compare(l, obj5) >= 0) {
                ((AutoDuelModule)instance).entries87.clear();
                ((AutoDuelModule)instance).count663 = 0;
                int i2 = ((List)obj3).size();
                long l5 = Math.max(1, i2);
                long l6 = 800L * l5;
                long l7 = l + l6;
                ((AutoDuelModule)instance).stamp178 = l7;
            }

            execStep694(instance, obj, player, l);
            if (!((List)obj3).isEmpty()) {
                long obj6 = ((AutoDuelModule)instance).stamp177;
                if (Long.compare(l, obj6) >= 0) {
                    int obj7 = ((AutoDuelModule)instance).count663;
                    int i3 = ((List)obj3).size();
                    if (obj7 >= i3) {
                        ((AutoDuelModule)instance).count663 = 0;
                    }

                    int obj8 = ((AutoDuelModule)instance).count663;
                    int i4 = obj8 + 1;
                    ((AutoDuelModule)instance).count663 = i4;
                    Object obj9 = ((List)obj3).get(obj8);
                    String str = (String)obj9;
                    if (!((AutoDuelModule)instance).entries87.contains(str)) {
                        String name = ((Minecraft)obj).getUser().getName();
                        if (!str.equals(name)) {
                            ClientPacketListener connection = ((Minecraft)obj).getConnection();
                            String str2 = ("duel " + str);
                            connection.sendCommand(str2);
                            ((AutoDuelModule)instance).entries87.add(str);
                        }
                    }

                    long obj10 = l + 1000L;
                    ((AutoDuelModule)instance).stamp177 = obj10;
                    return;
                }
            }
        }
    }

    public static void execStep694(Object obj, Object obj2, Object obj3, long l) {
        AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
        boolean flag = containerMenu instanceof ChestMenu;
        if (flag) {
            ChestMenu obj4 = (ChestMenu)containerMenu;
            Map map = ((AutoDuelModule)obj).table75;
            Integer containerId = obj4.containerId;
            Object obj5 = map.get(containerId);
            String str = (String)obj5;
            if (str != null) {
                if (((Minecraft)obj2).gui.screen() != null) {
                    ((Minecraft)obj2).gui.setScreen((Screen)null);
                }

                long obj6 = ((AutoDuelModule)obj).stamp179;
                if (Long.compare(l, obj6) >= 0) {
                    boolean obj7 = "kit".equals(str);
                    int i;
                    if (obj7) {
                        List obj8 = entries86;
                        Object kitValue = ((AutoDuelModule)obj).kitSetting.getValue();
                        i = obj8.indexOf(kitValue);
                    } else {
                        i = 0;
                    }

                    if (i >= 0) {
                        MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                        int containerId2 = obj4.containerId;
                        ContainerInput quickMove = ContainerInput.QUICK_MOVE;
                        gameMode.handleContainerInput(containerId2, i, 0, quickMove, (Player)obj3);
                    }

                    long obj9 = l + 150L;
                    ((AutoDuelModule)obj).stamp179 = obj9;
                }
            }
        } else {
            ((AutoDuelModule)obj).table75.clear();
        }
    }

    public static Object resolveObject719(Object obj) {
        ArrayList obj2 = new ArrayList();

        for (Object obj3 : ((Minecraft)obj).getConnection().getOnlinePlayers()) {
            String obj4 = ((PlayerInfo)obj3).getProfile().name();
            if (obj4 != null && ((Pattern)state259).matcher(obj4).matches()) {
                obj2.add(obj4);
            }
        }

        return obj2;
    }

    static {
        Pattern obj = Pattern.compile("^\\w{3,16}$");
        state259 = obj;
        List list = List.of("Щит", "Шипы 3", "Лук", "Тотемы", "Нодебафф", "Шары", "Классик", "Читерский рай", "Незеритка");
        entries86 = list;
    }
}
