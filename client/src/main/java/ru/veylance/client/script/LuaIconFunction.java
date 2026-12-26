package ru.veylance.client.script;
import ru.veylance.client.gui.UiDrawing;

import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaIconFunction extends VarArgFunction {
    public final ru.veylance.client.script.LuaScriptRuntime this$0;
    public LuaIconFunction(LuaScriptRuntime luaScriptRuntime) {
        Objects.requireNonNull(luaScriptRuntime);
        this.this$0 = luaScriptRuntime;
        super();
    }

    @Override
    public Varargs invoke(Varargs var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (LuaScriptRuntime.readGraphics(((LuaIconFunction)instance).this$0) != null) {
            Object obj2 = LuaScriptRuntime.readGraphics(((LuaIconFunction)instance).this$0);
            String str = ((Varargs)obj).arg(1).tojstring();
            float f = LuaScriptRuntime.readValue447((Varargs)obj, 2);
            float f2 = LuaScriptRuntime.readValue447((Varargs)obj, 3);
            float f3 = LuaScriptRuntime.readValue447((Varargs)obj, 4);
            int i = ((Varargs)obj).narg();
            int i2;
            if (i >= 5) {
                i2 = LuaScriptRuntime.readValue474((Varargs)obj, 5);
            } else {
                i2 = -1;
            }

            UiDrawing.icon((GuiGraphicsExtractor)obj2, str, f, f2, f3, i2);
        }

        return (Varargs)(NONE);
        }

}
