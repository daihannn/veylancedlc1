package zako.opt.mixin.text;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.util.Exceptions;
import zako.opt.feature.Features;
import zako.opt.text.LruMap;
import zako.opt.text.StableText;

@Mixin(ClientLanguage.class)
public class ClientLanguageMixin {
    @Unique
    private final Map<Component, FormattedCharSequence> zakoopt$visualOrder = new LruMap<>(1024);
    @Unique
    private final Map<Component, FormattedCharSequence> zakoopt$byIdentity = new IdentityHashMap<>();

    @Inject(method = "getVisualOrder", at = @At("HEAD"), cancellable = true)
    private void zakoopt$cached(FormattedText text, CallbackInfoReturnable<FormattedCharSequence> cir) {
        try {
            if (text instanceof Component component && Features.BIDI_CACHE.on) {
                boolean identity = Features.MICRO_OPTS.stableResults;
                FormattedCharSequence cached;
                synchronized (this.zakoopt$visualOrder) {
                    cached = identity ? this.zakoopt$byIdentity.get(component) : null;
                    if (cached == null) {
                        cached = this.zakoopt$visualOrder.get(component);
                        if (cached != null && identity) {
                            this.zakoopt$remember(component, cached);
                        }
                    }
                }

                if (cached != null) {
                    cir.setReturnValue(cached);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Inject(method = "getVisualOrder", at = @At("RETURN"), cancellable = true)
    private void zakoopt$store(FormattedText text, CallbackInfoReturnable<FormattedCharSequence> cir) {
        try {
            if (text instanceof Component component && Features.BIDI_CACHE.on) {
                FormattedCharSequence stable = StableText.mark(cir.getReturnValue());
                synchronized (this.zakoopt$visualOrder) {
                    this.zakoopt$visualOrder.put(component, stable);
                    if (Features.MICRO_OPTS.stableResults) {
                        this.zakoopt$remember(component, stable);
                    }
                }

                cir.setReturnValue(stable);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Unique
    private void zakoopt$remember(Component component, FormattedCharSequence value) {
        if (this.zakoopt$byIdentity.size() >= 2048) {
            this.zakoopt$byIdentity.clear();
        }

        this.zakoopt$byIdentity.put(component, value);
    }
}
