package ru.veylance.client.script;

import java.util.Objects;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaPrintFunction extends VarArgFunction {
    public final java.lang.String val$file;
    public LuaPrintFunction(LuaScriptRuntime luaScriptRuntime, String str) {
        this.val$file = str;
        Objects.requireNonNull(luaScriptRuntime);
        super();
    }

    @Override
    public Varargs invoke(Varargs var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = obj;
        StringBuilder stringBuilder = new StringBuilder();
        int i = 1;

        while (true) {
            int obj3 = ((Varargs)obj2).narg();
            if (i > obj3) {
                ScriptRepository instance2 = ScriptRepository.INSTANCE;
                String str2 = ((LuaPrintFunction)instance).val$file;
                String str3 = String.valueOf(stringBuilder);
                String str4 = (str2 + ": " + str3);
                ScriptRepository.execStep515(instance2, str4, true);
                return (Varargs)(NONE);
            }

            String obj4;
            if (i > 1) {
                obj4 = " ";
            } else {
                obj4 = "";
            }

            StringBuilder obj5 = stringBuilder.append(obj4);
            String str = ((Varargs)obj2).arg(i).tojstring();
            obj5.append(str);
            i++;
        }
        }

}
