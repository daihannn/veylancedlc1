package ru.veylance.client.script;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.misc.ScriptModule;
import ru.veylance.client.module.Setting;
import ru.veylance.client.module.SliderSetting;

import java.util.Objects;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.OneArgFunction;

public class LuaGetFunction extends OneArgFunction {
    public final java.lang.String val$file;
    public LuaGetFunction(LuaScriptRuntime luaScriptRuntime, String str) {
        this.val$file = str;
        Objects.requireNonNull(luaScriptRuntime);
        super();
    }

    @Override
    public LuaValue call(LuaValue var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = obj;
        ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
        String str = ScriptModule.id(((LuaGetFunction)instance).val$file);
        ClientModule byId = instance2.getById(str);
        if (byId == null) {
            return (LuaValue)(NIL);
        }

        for (Object obj3 : byId.getSettings()) {
            Setting obj4 = (Setting)obj3;
            String id = obj4.getId();
            String str2 = ((LuaValue)obj2).checkjstring();
            boolean flag = id.equals(str2);
            if (flag) {
                boolean obj5 = obj4 instanceof BooleanSetting;
                if (obj5) {
                    Object obj6 = ((BooleanSetting)obj4).getValue();
                    return (LuaValue)(valueOf((Boolean)obj6));
                }

                boolean obj7 = obj4 instanceof SliderSetting;
                if (obj7) {
                    Integer var24_i = ((SliderSetting)obj4).getValue();
                    return (LuaValue)(valueOf(var24_i));
                }

                boolean obj8 = obj4 instanceof ChoiceSetting;
                if (obj8) {
                    Object obj9 = ((ChoiceSetting)obj4).getValue();
                    return (LuaValue)(valueOf((String)obj9));
                }

                Object obj10 = obj4.getValue();
                return (LuaValue)(valueOf(String.valueOf(obj10)));
            }
        }

        return (LuaValue)(NIL);
        }

}
