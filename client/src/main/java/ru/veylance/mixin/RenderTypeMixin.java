package ru.veylance.mixin;

import java.lang.reflect.Method;
import java.util.Optional;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.Exceptions;

@Mixin(RenderType.class)
public abstract class RenderTypeMixin {
    @Shadow
    @Final
    @Mutable
    private Optional<RenderType> outline;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void h5663d(String str, RenderSetup renderSetup, CallbackInfo ci) {
        try {
            if (!this.outline.isEmpty() && str.startsWith("armor")) {
                try {
                    Object obj = ((RenderSetupAccessor)(Object)renderSetup).veylance$textures().get("Sampler0");
                    if (obj == null) {
                        return;
                    }

                    Method declaredMethod = obj.getClass().getDeclaredMethod("location");
                    declaredMethod.setAccessible(true);
                    Identifier id = (Identifier)declaredMethod.invoke(obj);
                    this.outline = Optional.of(RenderTypesAccessor.veylance$outline().apply(id, true));
                } catch (Throwable failure) {
                    if (!(failure instanceof ReflectiveOperationException declaredMethod)) {
                        throw Exceptions.rethrow(failure);
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
