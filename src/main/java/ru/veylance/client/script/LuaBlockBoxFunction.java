package ru.veylance.client.script;
import ru.veylance.client.gui.ScriptWorldRenderer;

import java.util.Objects;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaBlockBoxFunction extends VarArgFunction {
    public final ru.veylance.client.script.LuaScriptRuntime this$0;
    public LuaBlockBoxFunction(LuaScriptRuntime luaScriptRuntime) {
        Objects.requireNonNull(luaScriptRuntime);
        this.this$0 = luaScriptRuntime;
        super();
    }

    @Override
    public Varargs invoke(Varargs var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        double d = Math.floor(((Varargs)obj).arg(1).todouble());
        double d2 = Math.floor(((Varargs)obj).arg(2).todouble());
        double d3 = Math.floor(((Varargs)obj).arg(3).todouble());
        ScriptWorldRenderer scriptWorldRenderer = ((LuaBlockBoxFunction)instance).this$0.scriptWorldRenderer1;
        double d4 = d + 1.0;
        double d5 = d2 + 1.0;
        double d6 = d3 + 1.0;
        int i = LuaScriptRuntime.readValue474((Varargs)obj, 4);
        boolean flag;
        if (((Varargs)obj).narg() >= 5 && !((Varargs)obj).arg(5).toboolean()) {
            flag = false;
        } else {
            flag = true;
        }

        ScriptWorldRenderer.boxImpl(scriptWorldRenderer, d, d2, d3, d4, d5, d6, i, flag);
        return (Varargs)(NONE);
        }

    public static Object resolveObject591(Object obj) {
        LuaTable luaTable = new LuaTable();
        LuaBoxFunction luaBoxFunction = new LuaBoxFunction((LuaScriptRuntime)obj);
        luaTable.set("box", luaBoxFunction);
        LuaBlockBoxFunction luaBlockBoxFunction = new LuaBlockBoxFunction((LuaScriptRuntime)obj);
        luaTable.set("blockBox", luaBlockBoxFunction);
        LuaAreaFunction luaAreaFunction = new LuaAreaFunction((LuaScriptRuntime)obj);
        luaTable.set("area", luaAreaFunction);
        LuaLineFunction luaLineFunction = new LuaLineFunction((LuaScriptRuntime)obj);
        luaTable.set("line", luaLineFunction);
        LuaTracerFunction luaTracerFunction = new LuaTracerFunction((LuaScriptRuntime)obj);
        luaTable.set("tracer", luaTracerFunction);
        return luaTable;
    }
}
