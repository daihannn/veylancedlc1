package ru.veylance.client.script;

import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.luaj.vm2.LuaInteger;
import org.luaj.vm2.LuaNumber;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaPosFunction extends VarArgFunction {
    public LuaPosFunction(LuaScriptRuntime luaScriptRuntime) {
        Objects.requireNonNull(luaScriptRuntime);
        super();
    }

    @Override
    public Varargs invoke(Varargs var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            LuaInteger obj2 = valueOf(0);
            LuaInteger luaInteger = valueOf(0);
            LuaInteger luaInteger2 = valueOf(0);
            return (Varargs)(varargsOf(obj2, luaInteger, luaInteger2));
        } else {
            LuaNumber obj3 = valueOf(player.getX());
            LuaNumber luaNumber = valueOf(player.getY());
            LuaNumber luaNumber2 = valueOf(player.getZ());
            return (Varargs)(varargsOf(obj3, luaNumber, luaNumber2));
        }
        }

}
