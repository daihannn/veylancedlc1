package ru.veylance.client.script;
import ru.veylance.client.gui.GuiShapeRenderer;

import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaRectFunction extends VarArgFunction {
    public final ru.veylance.client.gui.GuiShapeRenderer val$ui;
    public final ru.veylance.client.script.LuaScriptRuntime this$0;
    public LuaRectFunction(LuaScriptRuntime luaScriptRuntime, GuiShapeRenderer guiShapeRenderer) {
        this.val$ui = guiShapeRenderer;
        Objects.requireNonNull(luaScriptRuntime);
        this.this$0 = luaScriptRuntime;
        super();
    }

    @Override
    public Varargs invoke(Varargs var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (LuaScriptRuntime.readGraphics(((LuaRectFunction)instance).this$0) != null) {
            GuiShapeRenderer obj2 = ((LuaRectFunction)instance).val$ui;
            Object obj3 = LuaScriptRuntime.readGraphics(((LuaRectFunction)instance).this$0);
            float f = LuaScriptRuntime.readValue447((Varargs)obj, 1);
            float f2 = LuaScriptRuntime.readValue447((Varargs)obj, 2);
            float f3 = LuaScriptRuntime.readValue447((Varargs)obj, 3);
            float f4 = LuaScriptRuntime.readValue447((Varargs)obj, 4);
            float f5 = LuaScriptRuntime.readValue447((Varargs)obj, 5);
            int i = LuaScriptRuntime.readValue474((Varargs)obj, 6);
            obj2.render191((GuiGraphicsExtractor)obj3, f, f2, f3, f4, f5, i);
        }

        return (Varargs)(NONE);
        }

}
