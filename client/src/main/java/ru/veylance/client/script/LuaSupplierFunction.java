package ru.veylance.client.script;

import java.util.function.Supplier;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.ZeroArgFunction;

public class LuaSupplierFunction extends ZeroArgFunction {
    public final Supplier body;

    public LuaSupplierFunction(Supplier supplier) {
        this.body = supplier;
    }

    @Override
    public LuaValue call() {
        Object instance = this;
        Object obj = ((LuaSupplierFunction)instance).body.get();
        return (LuaValue)((LuaValue)obj);
        }

    public static Object resolveObject166(Object obj) {
        return new LuaSupplierFunction((Supplier)obj);
    }
}
