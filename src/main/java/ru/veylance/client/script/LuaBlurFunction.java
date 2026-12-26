package ru.veylance.client.script;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaBlurFunction extends VarArgFunction {
    public final ru.veylance.client.script.LuaScriptRuntime this$0;
    public LuaBlurFunction(LuaScriptRuntime luaScriptRuntime) {
        Objects.requireNonNull(luaScriptRuntime);
        this.this$0 = luaScriptRuntime;
        super();
    }

    @Override
    public Varargs invoke(Varargs var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (LuaScriptRuntime.readGraphics(((LuaBlurFunction)instance).this$0) != null) {
            Object obj2 = LuaScriptRuntime.readGraphics(((LuaBlurFunction)instance).this$0);
            float f = LuaScriptRuntime.readValue447((Varargs)obj, 1);
            float f2 = LuaScriptRuntime.readValue447((Varargs)obj, 2);
            float f3 = LuaScriptRuntime.readValue447((Varargs)obj, 3);
            float f4 = LuaScriptRuntime.readValue447((Varargs)obj, 4);
            int i = ((Varargs)obj).narg();
            float f5;
            if (i >= 5) {
                f5 = LuaScriptRuntime.readValue447((Varargs)obj, 5);
            } else {
                f5 = 9.0F;
            }

            WidgetDrawing.drawPanel((GuiGraphicsExtractor)obj2, f, f2, f3, f4, f5);
        }

        return (Varargs)(NONE);
        }

}
