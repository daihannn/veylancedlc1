package ru.veylance.client.script;
import ru.veylance.client.gui.GuiShapeRenderer;

import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaOutlineFunction extends VarArgFunction {
    public final ru.veylance.client.gui.GuiShapeRenderer val$ui;
    public final ru.veylance.client.script.LuaScriptRuntime this$0;
    public LuaOutlineFunction(LuaScriptRuntime luaScriptRuntime, GuiShapeRenderer guiShapeRenderer) {
        this.val$ui = guiShapeRenderer;
        Objects.requireNonNull(luaScriptRuntime);
        this.this$0 = luaScriptRuntime;
        super();
    }

    @Override
    public Varargs invoke(Varargs var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (LuaScriptRuntime.readGraphics(((LuaOutlineFunction)instance).this$0) != null) {
            GuiShapeRenderer obj2 = ((LuaOutlineFunction)instance).val$ui;
            Object obj3 = LuaScriptRuntime.readGraphics(((LuaOutlineFunction)instance).this$0);
            float f = LuaScriptRuntime.readValue447((Varargs)obj, 1);
            float f2 = LuaScriptRuntime.readValue447((Varargs)obj, 2);
            float f3 = LuaScriptRuntime.readValue447((Varargs)obj, 3);
            float f4 = LuaScriptRuntime.readValue447((Varargs)obj, 4);
            float f5 = LuaScriptRuntime.readValue447((Varargs)obj, 5);
            int i = LuaScriptRuntime.readValue474((Varargs)obj, 6);
            int i2 = ((Varargs)obj).narg();
            float f6;
            if (i2 >= 7) {
                f6 = LuaScriptRuntime.readValue447((Varargs)obj, 7);
            } else {
                f6 = 1.0F;
            }

            obj2.outline((GuiGraphicsExtractor)obj3, f, f2, f3, f4, f5, i, f6);
        }

        return (Varargs)(NONE);
        }

}
