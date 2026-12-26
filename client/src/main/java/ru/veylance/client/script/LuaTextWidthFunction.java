package ru.veylance.client.script;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.UiDrawing;

import java.util.Objects;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaTextWidthFunction extends VarArgFunction {
    public LuaTextWidthFunction(LuaScriptRuntime luaScriptRuntime) {
        Objects.requireNonNull(luaScriptRuntime);
        super();
    }

    @Override
    public Varargs invoke(Varargs var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        FontRenderer.Face face = UiDrawing.face15;
        String str = ((Varargs)obj).arg(1).tojstring();
        int i = ((Varargs)obj).narg();
        float f;
        if (i >= 2) {
            f = LuaScriptRuntime.readValue447((Varargs)obj, 2);
        } else {
            f = 11.0F;
        }

        return (Varargs)(valueOf(UiDrawing.width(face, str, f)));
        }

}
