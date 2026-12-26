package ru.veylance.client.script;
import ru.veylance.client.hud.NotificationsHudWidget;

import java.util.Objects;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaNotifyFunction extends VarArgFunction {
    public LuaNotifyFunction(LuaScriptRuntime luaScriptRuntime) {
        Objects.requireNonNull(luaScriptRuntime);
        super();
    }

    @Override
    public Varargs invoke(Varargs var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        String str = ((Varargs)obj).optjstring(1, "");
        String str2 = ((Varargs)obj).optjstring(2, "");
        if (!str2.isEmpty()) {
            str = (str + " — " + str2);
        }

        NotificationsHudWidget.push(str, "code");
        return (Varargs)(NONE);
        }

}
