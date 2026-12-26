package ru.veylance.client.script;
import ru.veylance.client.gui.ScriptWorldRenderer;

import java.util.Objects;
import net.minecraft.world.entity.Entity;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaTracerFunction extends VarArgFunction {
    public final ru.veylance.client.script.LuaScriptRuntime this$0;
    public LuaTracerFunction(LuaScriptRuntime luaScriptRuntime) {
        Objects.requireNonNull(luaScriptRuntime);
        this.this$0 = luaScriptRuntime;
        super();
    }

    @Override
    public Varargs invoke(Varargs var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Entity entity = LuaScriptRuntime.readValue544(((Varargs)obj).arg(1));
        if (entity != null) {
            ScriptWorldRenderer obj2 = ((LuaTracerFunction)instance).this$0.scriptWorldRenderer1;
            int i = LuaScriptRuntime.readValue474((Varargs)obj, 2);
            ScriptWorldRenderer.tracerImpl(obj2, entity, i);
        }

        return (Varargs)(NONE);
        }

}
