package ru.veylance.client.script;

import java.util.function.Function;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.OneArgFunction;

public class LuaUnaryFunction extends OneArgFunction {
    public final Function body;

    public LuaUnaryFunction(Function func) {
        this.body = func;
    }

    @Override
    public LuaValue call(LuaValue argument_arg) {
        Object instance = this;
        Object argument = argument_arg;
        Object obj = ((LuaUnaryFunction)instance).body.apply(argument);
        return (LuaValue)((LuaValue)obj);
        }

}
