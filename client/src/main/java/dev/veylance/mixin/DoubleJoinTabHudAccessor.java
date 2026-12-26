package dev.veylance.mixin;
import java.util.Comparator;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(PlayerTabOverlay.class)
public interface DoubleJoinTabHudAccessor {
    @Accessor("header") Component veylance$header();
    @Accessor("footer") Component veylance$footer();
    @Accessor("PLAYER_COMPARATOR") static Comparator<PlayerInfo> veylance$order() {throw new AssertionError();}
}
