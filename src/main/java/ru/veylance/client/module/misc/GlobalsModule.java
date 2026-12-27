package ru.veylance.client.module.misc;

import java.util.List;
import net.minecraft.world.entity.player.Player;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.util.AnarchyServerContext;
import java.security.SecureRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ActionSetting;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.StringSetting;
import ru.veylance.client.util.GlobalsChannel;

public final class GlobalsModule extends ClientModule {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final StringSetting code = new StringSetting("code", "Текущая группа", "").setMaxLength(32);
    private final StringSetting invite = new StringSetting("invite", "Код группы", "").setMaxLength(32);
    private final KeyBindSetting mark = new KeyBindSetting("mark", "Поставить метку");
    private GlobalsChannel channel;
    private ClientLevel world;
    private boolean pressed;
    private long connectAt;
    private String pendingCode = "";
    private String lastStatus = "";
    private long attackUntil;

    public GlobalsModule() {
        super("globals", "Globals", ModuleCategory.MISC, "hud-box", 0.0F, false);
        code.setVisibility(() -> false);
        addSetting(code);
        invite.setVisibility(() -> true);
        addSetting(invite);
        addSetting(new ActionSetting("join", "Вступить по коду", "Введи код друга в поле выше", "users",
            "Вступить", () -> join(invite.getValue().strip())));
        addSetting(new ActionSetting("create", "Группа Globals", "Создать группу или выйти", "plus",
            "Создать", () -> hasGroup() ? "Выйти" : "Создать", this::createOrLeave));
        addSetting(new ActionSetting("copy", "Код текущей группы", "Нажми, чтобы скопировать", "copy",
            "Нет группы", () -> hasGroup() ? code.getValue() : "Нет группы", this::copyCode));
        addSetting(mark);
    }

    private boolean hasGroup() {
        return !code.getValue().isBlank();
    }

    private void join(String key) {
        if (!key.matches("[A-Za-z0-9_-]{6,32}")) {
            notifyStatus("Проверь код группы: 6–32 символа");
            return;
        }
        if (!key.equals(code.getValue())) {
            stop();
            code.setValue(key);
            pendingCode = "";
        }
        setEnabled(true);
        notifyStatus("Подключение к группе…");
    }

    private void createOrLeave() {
        if (hasGroup()) {
            stop();
            pendingCode = "";
            code.setValue("");
            invite.setValue("");
            setEnabled(false);
            notifyStatus("Вы вышли из группы");
        } else {
            join(Integer.toString(100000 + RANDOM.nextInt(900000)));
            copyCode();
        }
    }

    private void copyCode() {
        if (!hasGroup()) return;
        Minecraft.getInstance().keyboardHandler.setClipboard(code.getValue());
        notifyStatus("Код группы скопирован");
    }

    public static List<GlobalsChannel.Peer> currentPeers() {
        GlobalsModule module = (GlobalsModule)ModuleRegistry.INSTANCE.getByClass(GlobalsModule.class);
        return module == null ? List.of() : module.peers(Minecraft.getInstance().level);
    }

    public static boolean isPeer(String name) {
        if (name == null) return false;
        for (var peer : currentPeers()) {
            if (peer.expires() - System.nanoTime() > 0 && name.equalsIgnoreCase(peer.name())) return true;
        }
        return false;
    }

    @Override
    protected void onDisable() {
        stop();
        world = null;
        pendingCode = "";
    }

    private void stop() {
        if (channel != null) channel.close();
        channel = null;
        pressed = false;
        attackUntil = 0;
        lastStatus = "";
    }

    @Override
    public void tick(Minecraft mc) {
        String key = code.getValue().strip();
        if (!isEnabled() || mc.player == null || mc.level == null) {
            onDisable();
            return;
        }
        if (world != mc.level || !pendingCode.equals(key)) {
            stop();
            world = mc.level;
            pendingCode = key;
            connectAt = System.nanoTime() + 600_000_000L;
        }
        if (!mc.getWindow().isFocused()) pressed = false;
        if (channel == null && System.nanoTime() - connectAt >= 0) {
            if (!key.matches("[A-Za-z0-9_-]{6,32}")) {
                if (lastStatus.isEmpty()) {
                    lastStatus = "Создайте группу или вступите по коду";
                    notifyStatus(lastStatus);
                }
                return;
            }
            channel = new GlobalsChannel(new GlobalsChannel.Group(key,
                world.dimension().identifier().toString(), mc.player.getGameProfile().name()));
        }
        if (channel != null && !lastStatus.equals(channel.status())) {
            lastStatus = channel.status();
            if (!lastStatus.startsWith("Подключение")) notifyStatus(lastStatus);
        }
        if (channel != null) {
            LocalPlayer p = mc.player;
            if (p.tickCount % 10 == 0 || channel.anarchy < 0) channel.anarchy = AnarchyServerContext.calcNum28();
            if (mc.options.keyAttack.isDown()) attackUntil = System.nanoTime() + 350_000_000L;
            channel.update(new GlobalsChannel.State(new double[]{p.getX(), p.getY(), p.getZ()},
                p.getHealth(), p.getMaxHealth(), p.getArmorValue(), p.getBbHeight(), p.getBbWidth(), action(p)));
        }
    }

    private String action(LocalPlayer p) {
        if (!p.isAlive()) return "dead";
        if (p.hurtTime > 0) return "hurt";
        if (p.isUsingItem()) return switch (p.getUseItem().getUseAnimation().name()) {
            case "EAT" -> "eat";
            case "DRINK" -> "drink";
            case "BLOCK" -> "block";
            case "BOW", "CROSSBOW", "SPEAR" -> "aim";
            default -> "use";
        };
        if (attackUntil - System.nanoTime() > 0) return "hit";
        if (p.isFallFlying()) return "fly";
        if (p.isInWater()) return "water";
        if (p.isShiftKeyDown()) return "crouch";
        if (p.isSprinting()) return "run";
        return p.getDeltaMovement().horizontalDistanceSqr() > .001 ? "move" : "idle";
    }

    public List<GlobalsChannel.Peer> peers(ClientLevel level) {
        return isEnabled() && world == level && channel != null ? channel.peers() : List.of();
    }

    private void notifyStatus(String message) {
        NotificationsHudWidget.push("Globals · " + message, "pin");
    }

    public List<GlobalsChannel.Mark> marks(ClientLevel level) {
        return isEnabled() && world == level && channel != null ? channel.marks() : List.of();
    }

    public int anarchy() { return channel == null ? -1 : channel.anarchy; }

    public static boolean highlighted(net.minecraft.world.entity.Entity entity) {
        if (!(entity instanceof Player player) || !player.isAlive() || player.isSpectator()) return false;
        Minecraft mc = Minecraft.getInstance();
        if (player == mc.player || mc.level == null) return false;
        GlobalsModule g = (GlobalsModule)ModuleRegistry.INSTANCE.getByClass(GlobalsModule.class);
        if (g == null || !g.isEnabled()) return false;
        String name = player.getGameProfile().name();
        if (FriendsManager.INSTANCE.contains(name)) return false;
        for (var pin : g.marks(mc.level)) {
            if (pin.expires() > System.nanoTime() && name.equalsIgnoreCase(pin.target())
                    && !(g.anarchy() > 0 && pin.anarchy() > 0 && g.anarchy() != pin.anarchy())) return true;
        }
        return false;
    }

    public void handleKey(Minecraft mc, int key, int action) {
        if (action == 0 && key == mark.getKeyCode()) pressed = false;
        if (!isEnabled() || action != 1 || pressed || key != mark.getKeyCode() || !KeybindNames.isValidBind(key)
                || mc.gui.screen() != null || mc.player == null || mc.level == null || !mc.getWindow().isFocused()) return;
        pressed = true;
        if (channel == null || world != mc.level || !channel.group.code().equals(code.getValue().strip())) {
            notifyStatus("Укажите общий код: 6–32 символа A–Z, a–z, 0–9, _ или -");
            return;
        }
        if (channel.online() == 0) {
            notifyStatus(channel.status());
            return;
        }
        HitResult hit = mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult entityHit
            ? entityHit : mc.player.pick(256, 1.0F, false);
        Vec3 pos = hit.getType() == HitResult.Type.BLOCK
            ? Vec3.atCenterOf(((BlockHitResult)hit).getBlockPos()).add(0, 0.5, 0) : hit.getLocation();
        Vec3 eye = mc.player.getEyePosition();
        Vec3 end = hit.getLocation();
        double nearest = eye.distanceToSqr(end) + .001;
        Player target = null;
        for (Player candidate : mc.level.players()) {
            if (candidate == mc.player || candidate.isSpectator() || !candidate.isAlive()) continue;
            var contact = candidate.getBoundingBox().inflate(.08).clip(eye, end);
            if (contact.isPresent() && eye.distanceToSqr(contact.get()) < nearest) {
                nearest = eye.distanceToSqr(contact.get());
                target = candidate;
            }
        }
        String targetName = "";
        if (target != null) {
            targetName = target.getGameProfile().name();
            if (FriendsManager.INSTANCE.contains(targetName)) return;
            pos = target.position().add(0, target.getBbHeight(), 0);
        }
        if (!channel.send(pos.x, pos.y, pos.z, targetName)) notifyStatus("Метка не отправлена, повторите через секунду");
    }
}
