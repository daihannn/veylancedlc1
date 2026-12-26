package ru.veylance.client.script;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.UiDrawing;

import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaTextFunction extends VarArgFunction {
    public final ru.veylance.client.script.LuaScriptRuntime this$0;
    public LuaTextFunction(LuaScriptRuntime luaScriptRuntime) {
        Objects.requireNonNull(luaScriptRuntime);
        this.this$0 = luaScriptRuntime;
        super();
    }

    @Override
    public Varargs invoke(Varargs var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (LuaScriptRuntime.readGraphics(((LuaTextFunction)instance).this$0) == null) {
            return (Varargs)(valueOf(0));
        }

        int obj2 = ((Varargs)obj).narg();
        float f;
        if (obj2 >= 4) {
            f = LuaScriptRuntime.readValue447((Varargs)obj, 4);
        } else {
            f = 11.0F;
        }

        Object obj3 = LuaScriptRuntime.readGraphics(((LuaTextFunction)instance).this$0);
        FontRenderer.Face face = UiDrawing.face15;
        String str = ((Varargs)obj).arg(1).tojstring();
        float f2 = LuaScriptRuntime.readValue447((Varargs)obj, 2);
        float f3 = LuaScriptRuntime.readValue447((Varargs)obj, 3);
        float f4 = f * 0.5F;
        float f5 = f3 + f4;
        int i = ((Varargs)obj).narg();
        int i2;
        if (i >= 5) {
            i2 = LuaScriptRuntime.readValue474((Varargs)obj, 5);
        } else {
            i2 = -1;
        }

        return (Varargs)(valueOf(UiDrawing.text((GuiGraphicsExtractor)obj3, face, str, f2, f5, f, i2)));
        }

}
