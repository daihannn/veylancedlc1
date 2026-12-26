package zako.opt.entity;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import lombok.Generated;
import net.minecraft.client.model.geom.ModelPart;
import ru.veylance.client.util.Exceptions;
import zako.opt.Platform;

public final class SkinLayers {
    private static final MethodHandle MESH = find();
    public static final boolean ACTIVE = MESH != null;

    public static boolean meshed(ModelPart part) {
        try {
            try {
                return (Object)MESH.invokeExact((ModelPart)part) != null;
            } catch (Throwable failure) {
                throw new RuntimeException(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static MethodHandle find() {
        try {
            if (!Platform.isModLoaded("skinlayers3d")) {
                return null;
            }

            try {
                Class<?> injector = Class.forName("dev.tr7zw.skinlayers.accessor.ModelPartInjector");
                return MethodHandles.publicLookup()
                    .findVirtual(injector, "getInjectedMesh", MethodType.methodType(Class.forName("dev.tr7zw.skinlayers.api.Mesh")))
                    .asType(MethodType.methodType(Object.class, ModelPart.class));
            } catch (Throwable failure) {
                if (failure instanceof ReflectiveOperationException reflectiveOperationException) {
                    return MethodHandles.dropArguments(MethodHandles.constant(Object.class, Boolean.TRUE), 0, ModelPart.class);
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Generated
    private SkinLayers() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
