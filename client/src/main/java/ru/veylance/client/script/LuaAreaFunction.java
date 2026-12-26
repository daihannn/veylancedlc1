package ru.veylance.client.script;
import ru.veylance.client.gui.ScriptWorldRenderer;

import java.util.Objects;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaAreaFunction extends VarArgFunction {
    public final ru.veylance.client.script.LuaScriptRuntime this$0;
    public LuaAreaFunction(LuaScriptRuntime luaScriptRuntime) {
        Objects.requireNonNull(luaScriptRuntime);
        this.this$0 = luaScriptRuntime;
        super();
    }

    @Override
    public Varargs invoke(Varargs var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        ScriptWorldRenderer scriptWorldRenderer = ((LuaAreaFunction)instance).this$0.scriptWorldRenderer1;
        double d = ((Varargs)obj).arg(1).todouble();
        double d2 = ((Varargs)obj).arg(2).todouble();
        double d3 = ((Varargs)obj).arg(3).todouble();
        double d4 = ((Varargs)obj).arg(4).todouble();
        double d5 = ((Varargs)obj).arg(5).todouble();
        double d6 = ((Varargs)obj).arg(6).todouble();
        int i = LuaScriptRuntime.readValue474((Varargs)obj, 7);
        boolean flag;
        if (((Varargs)obj).narg() >= 8 && !((Varargs)obj).arg(8).toboolean()) {
            flag = false;
        } else {
            flag = true;
        }

        ScriptWorldRenderer.boxImpl(scriptWorldRenderer, d, d2, d3, d4, d5, d6, i, flag);
        return (Varargs)(NONE);
        }

}
