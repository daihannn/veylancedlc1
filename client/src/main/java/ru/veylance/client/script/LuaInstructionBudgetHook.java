package ru.veylance.client.script;

import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.ZeroArgFunction;
import ru.veylance.client.util.Exceptions;

public class LuaInstructionBudgetHook extends ZeroArgFunction {
    public final LuaScriptRuntime.Running script;

    public LuaInstructionBudgetHook(LuaScriptRuntime.Running running) {
        this.script = running;
    }

    @Override
    public LuaValue call() {
        Object instance = this;
        LuaScriptRuntime.Running script = ((LuaInstructionBudgetHook)instance).script;
        int i = script.count277 - 1;
        script.count277 = i;
        if (i < 0) {
            throw Exceptions.rethrow(new LuaError("слишком долгий код (бесконечный цикл?)"));
        } else {
            return (LuaValue)(NONE);
        }

        }

}
