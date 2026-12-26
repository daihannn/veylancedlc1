package zako.opt.mixin.hud;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.util.Exceptions;
import zako.opt.feature.Features;

@Mixin(Scoreboard.class)
public class ScoreboardListCacheMixin {
    @Unique
    private int zakoopt$version;
    @Unique
    private int zakoopt$cachedVersion = -1;
    @Unique
    private Objective zakoopt$cachedObjective;
    @Unique
    private List<PlayerScoreEntry> zakoopt$cached;

    @Inject(
        method = {
                "getOrCreatePlayerScore(Lnet/minecraft/world/scores/ScoreHolder;Lnet/minecraft/world/scores/Objective;Z)Lnet/minecraft/world/scores/ScoreAccess;",
                "resetAllPlayerScores",
                "resetSinglePlayerScore",
                "removeObjective",
                "onScoreChanged"
        },
        at = @At("HEAD")
    )
    private void zakoopt$changed(CallbackInfo ci) {
        this.zakoopt$version++;
    }

    @Inject(method = "listPlayerScores(Lnet/minecraft/world/scores/Objective;)Ljava/util/Collection;", at = @At("HEAD"), cancellable = true)
    private void zakoopt$cachedList(Objective objective, CallbackInfoReturnable<Collection<PlayerScoreEntry>> cir) {
        try {
            if (Features.MICRO_OPTS.on && objective == this.zakoopt$cachedObjective && this.zakoopt$version == this.zakoopt$cachedVersion) {
                cir.setReturnValue(new ArrayList<>(this.zakoopt$cached));
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Inject(method = "listPlayerScores(Lnet/minecraft/world/scores/Objective;)Ljava/util/Collection;", at = @At("RETURN"))
    private void zakoopt$storeList(Objective objective, CallbackInfoReturnable<Collection<PlayerScoreEntry>> cir) {
        this.zakoopt$cachedObjective = objective;
        this.zakoopt$cachedVersion = this.zakoopt$version;
        this.zakoopt$cached = new ArrayList<>(cir.getReturnValue());
    }
}
