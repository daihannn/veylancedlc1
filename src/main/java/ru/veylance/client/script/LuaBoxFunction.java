package ru.veylance.client.script;
import ru.veylance.client.gui.ScriptWorldRenderer;

import java.util.Objects;
import net.minecraft.world.entity.Entity;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaBoxFunction extends VarArgFunction {
    public final ru.veylance.client.script.LuaScriptRuntime this$0;
    public LuaBoxFunction(LuaScriptRuntime luaScriptRuntime) {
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
            ScriptWorldRenderer obj2 = ((LuaBoxFunction)instance).this$0.scriptWorldRenderer1;
            int i = LuaScriptRuntime.readValue474((Varargs)obj, 2);
            boolean flag;
            if (((Varargs)obj).narg() >= 3 && !((Varargs)obj).arg(3).toboolean()) {
                flag = false;
            } else {
                flag = true;
            }

            ScriptWorldRenderer.entityImpl(obj2, entity, i, flag);
        }

        return (Varargs)(NONE);
        }

}
