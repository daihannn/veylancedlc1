package ru.veylance.client.util;
import ru.veylance.client.gui.WorldBoxRenderer;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ContainerLocationTracker {
    private final Set locations;
    private final MillisTimer scanTimer;
    private Object level;
    private int lastChunkRevision;

    public ContainerLocationTracker() {
        this.locations = new LinkedHashSet();
        this.scanTimer = new MillisTimer();
        this.lastChunkRevision = -1;
    }

    public void clear() {
        clearImpl(this);
    }

    public void update(Minecraft mc) {
        updateImpl(this, mc);
    }

    public void render(LevelRenderContext context) {
        renderImpl(this, context);
    }

    private void lmb_update_0(RandomizableContainerBlockEntity var1_arg, String var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Set locations = ((ContainerLocationTracker)obj).locations;
        AABB box = ContainerSignScanner.containerBounds((Level)((ContainerLocationTracker)obj).level, (RandomizableContainerBlockEntity)obj2);
        locations.add(box);
        }

    private static BiConsumer<RandomizableContainerBlockEntity, String> resolveBiConsumer17(ContainerLocationTracker containerLocationTracker) {
        return makeReturn49(containerLocationTracker);
    }

    public static void clearImpl(Object instance) {
        ((ContainerLocationTracker)instance).locations.clear();
        ((ContainerLocationTracker)instance).level = null;
        ((ContainerLocationTracker)instance).lastChunkRevision = -1;
    }

    public static void renderImpl(Object instance, Object context) {
        Object obj = context;
        Object level = ((ContainerLocationTracker)instance).level;
        ClientLevel level2 = Minecraft.getInstance().level;
        if (level == level2) {
            int obj2 = ThemeManager.INSTANCE.primaryColor() & 16777215;
            int i = 0xFF000000 | obj2;

            for (Object obj3 : ((ContainerLocationTracker)instance).locations) {
                AABB obj4 = ((AABB)obj3).inflate(5.0E-4);
                WorldBoxRenderer.submit((LevelRenderContext)obj, obj4, i, 1.5F, 0.1F);
            }
        }
    }

    public static void updateImpl(Object instance, Object obj) {
        Object level = ((ContainerLocationTracker)instance).level;
        ClientLevel level2 = ((Minecraft)obj).level;
        if (level != level2) {
            clearImpl(instance);
            ClientLevel level3 = ((Minecraft)obj).level;
            ((ContainerLocationTracker)instance).level = level3;
        }

        int lastChunkRevision = LoadedChunkIndex.revision();
        if (((ContainerLocationTracker)instance).lastChunkRevision != lastChunkRevision
            || MillisTimer.hasElapsedImpl(((ContainerLocationTracker)instance).scanTimer, 250L)) {
            MillisTimer.resetImpl(((ContainerLocationTracker)instance).scanTimer);
            ((ContainerLocationTracker)instance).lastChunkRevision = lastChunkRevision;
            ((ContainerLocationTracker)instance).locations.clear();
            Object level4 = ((ContainerLocationTracker)instance).level;
            List list = LoadedChunkIndex.blockEntities((ClientLevel)((ContainerLocationTracker)instance).level);
            Vec3 vec = ((Minecraft)obj).gameRenderer.mainCamera().position();
            BiConsumer biConsumer = resolveBiConsumer17((ContainerLocationTracker)instance);
            ContainerSignScanner.scan((Level)level4, list, vec, biConsumer);
        }
    }

    public static BiConsumer<RandomizableContainerBlockEntity, String> makeReturn49(ContainerLocationTracker containerLocationTracker) {
        return (_p0, _p1) -> { ContainerLocationTracker.writeValue176(containerLocationTracker, (RandomizableContainerBlockEntity)_p0, (String)_p1); };
    }

    public static void writeValue176(ContainerLocationTracker containerLocationTracker, RandomizableContainerBlockEntity randomizableContainerBlockEntity, String str) {
        containerLocationTracker.lmb_update_0(randomizableContainerBlockEntity, str);
    }

}
