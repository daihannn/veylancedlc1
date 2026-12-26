package ru.veylance.mixin;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EditBox.class)
public interface EditBoxStaticFieldsAccessor {
    @Accessor("veylance$FIELD_FOCUSED")
    static Identifier recovery$get$veylance$FIELD_FOCUSED() {
        throw new AssertionError("Mixin accessor must be transformed by Fabric");
    }

    @Accessor("veylance$FIELD")
    static Identifier recovery$get$veylance$FIELD() {
        throw new AssertionError("Mixin accessor must be transformed by Fabric");
    }
}
