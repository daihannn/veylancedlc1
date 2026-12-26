package ru.veylance.client.util;
import ru.veylance.client.command.BlockEspCommands;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.config.ConfigProfileStore;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.neuro.NeuroRotationService;
import ru.veylance.client.command.WaypointCommands;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import org.slf4j.LoggerFactory;

public final class ClientCommandManager {
    public static final ClientCommandManager INSTANCE;
    private final CommandDispatcher<ClientSuggestionProvider> dispatcher;
    private final CommandDispatcher<ClientSuggestionProvider> navigator;

    private ClientCommandManager() {
        this.dispatcher = new CommandDispatcher<>();
        this.navigator = new CommandDispatcher<>();
        registerHelpImpl(this);
        registerBindImpl(this);
        registerFriendImpl(this);
        registerConfigImpl(this);
        registerNavigatorImpl(this);
        registerNeuroRotationImpl(this);
        WaypointCommands.register(this.dispatcher);
        BlockEspCommands.register(this.dispatcher);
    }

    private void registerNeuroRotation() {
        registerNeuroRotationImpl(this);
    }

    private void registerNavigator() {
        registerNavigatorImpl(this);
    }

    private static List<String> playerNames() {
        return (List<String>)playerNamesImpl();
    }

    public CommandDispatcher<ClientSuggestionProvider> dispatcher() {
        return (CommandDispatcher<ClientSuggestionProvider>)resolveObject62(this);
    }

    public CommandDispatcher<ClientSuggestionProvider> dispatcher(String str) {
        return (CommandDispatcher<ClientSuggestionProvider>)resolveObject310(this, str);
    }

    public static boolean isLocal(String str) {
        return isLocalImpl(str);
    }

    public boolean execute(String str) {
        return executeImpl(this, str);
    }

    public static void reply(String str, boolean flag) {
        replyImpl(str, flag);
    }

    private void registerHelp() {
        registerHelpImpl(this);
    }

    private void registerBind() {
        registerBindImpl(this);
    }

    public static int parseKey(String str) throws CommandSyntaxException {
        try {
            return runStep252(str);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private void registerFriend() {
        registerFriendImpl(this);
    }

    private static Collection<String> onlineNames() {
        return (Collection<String>)onlineNamesImpl();
    }

    private void registerConfig() {
        registerConfigImpl(this);
    }

    private static CompletableFuture lmb_values_0(Supplier supplier, CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
        try {
            return (CompletableFuture)resolveObject45(supplier, commandContext, suggestionsBuilder);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerConfig_5(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep190(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerConfig_4(String str, CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep13(str, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static Collection lmb_registerConfig_3() {
        return (Collection)(ConfigProfileStore.namesImpl(ConfigProfileStore.INSTANCE));
        }

    private static int lmb_registerConfig_2(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep116(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerConfig_1(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep212(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerConfig_0(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep46(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerFriend_6(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep101(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerFriend_5(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep241(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static Collection lmb_registerFriend_4() {
        return (Collection)(FriendsManager.INSTANCE.names());
        }

    private static int lmb_registerFriend_3(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep165(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerFriend_2(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep25(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerFriend_1(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep355(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerFriend_0(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep254(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static Collection lmb_moduleArgument_0() {
        Stream obj = ModuleRegistry.INSTANCE.getModules().stream();
        Function func = resolveFunction4();
        Stream stream2 = obj.map(func);
        return (Collection)(stream2.toList());
        }

    private static int lmb_bindArguments_1(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep44(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static Collection lmb_bindArguments_0() {
        return (Collection)(KeybindNames.resolveObject190());
        }

    private static int lmb_registerBind_5(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep82(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerBind_2(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep48(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static String lmb_registerBind_4(ClientModule var0_arg) {
        Object obj = var0_arg;
        String name = ((ClientModule)obj).getName();
        String str = KeybindNames.bind(((ClientModule)obj).getKeyBind());
        return (String)((name + " = " + str));
        }

    private static boolean lmb_registerBind_3(ClientModule var0_arg) {
        Object obj = var0_arg;
        int keyBind = ((ClientModule)obj).getKeyBind();
        return keyBind > 0;
        }

    private static int lmb_registerBind_1(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep49(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerBind_0(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep250(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerHelp_0(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep214(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static boolean lmb_playerNames_1(String var0_arg) {
        Object obj = var0_arg;
        String name = Minecraft.getInstance().getUser().getName();
        boolean flag = ((String)obj).equals(name);
        return !flag;
        }

    private static String lmb_playerNames_0(AbstractClientPlayer var0_arg) {
        Object obj = var0_arg;
        return (String)(((AbstractClientPlayer)obj).getGameProfile().name());
        }

    private static int lmb_registerNavigator_6(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep157(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNavigator_5(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep287(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNavigator_4(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep339(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNavigator_3(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep180(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNavigator_2(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep12(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNavigator_1(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep307(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNavigator_0(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep63(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNeuroRotation_12(NeuroRotationService neuroRotationService, CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep311(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNeuroRotation_11(NeuroRotationService neuroRotationService, CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep276(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNeuroRotation_10(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep127(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNeuroRotation_9(NeuroRotationService neuroRotationService, CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep147(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNeuroRotation_8(NeuroRotationService neuroRotationService, CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep306(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNeuroRotation_7(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep316(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNeuroRotation_6(NeuroRotationService neuroRotationService, CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep350(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNeuroRotation_5(NeuroRotationService neuroRotationService, CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep364(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNeuroRotation_4(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep333(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNeuroRotation_3(NeuroRotationService neuroRotationService, CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep269(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNeuroRotation_2(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep284(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNeuroRotation_1(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep8(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int lmb_registerNeuroRotation_0(CommandContext commandContext) throws CommandSyntaxException {
        try {
            return runStep319(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static Command resolveCommand26() {
        return ((Command)((_p0) -> ClientCommandManager.readValue770(_p0)));
    }

    private static Command resolveCommand36() {
        return ((Command)((_p0) -> ClientCommandManager.readValue771(_p0)));
    }

    private static Command resolveCommand15() {
        return ((Command)((_p0) -> ClientCommandManager.readValue772(_p0)));
    }

    private static Command resolveCommand12(NeuroRotationService neuroRotationService) {
        return makeReturn409(neuroRotationService);
    }

    private static Command resolveCommand14() {
        return ((Command)((_p0) -> ClientCommandManager.readValue774(_p0)));
    }

    private static Command resolveCommand(NeuroRotationService neuroRotationService) {
        return makeReturn410(neuroRotationService);
    }

    private static Command resolveCommand33(NeuroRotationService neuroRotationService) {
        return makeReturn411(neuroRotationService);
    }

    private static Command resolveCommand5() {
        return ((Command)((_p0) -> ClientCommandManager.readValue777(_p0)));
    }

    private static Supplier<Collection> resolveSupplier10(NeuroRotationService neuroRotationService) {
        return makeReturn412(neuroRotationService);
    }

    private static Command resolveCommand16(NeuroRotationService neuroRotationService) {
        return makeReturn413(neuroRotationService);
    }

    private static Command resolveCommand25(NeuroRotationService neuroRotationService) {
        return makeReturn414(neuroRotationService);
    }

    private static Command resolveCommand18() {
        return ((Command)((_p0) -> ClientCommandManager.readValue780(_p0)));
    }

    private static Supplier<Collection> resolveSupplier92(NeuroRotationService neuroRotationService) {
        return makeReturn415(neuroRotationService);
    }

    private static Command resolveCommand9(NeuroRotationService neuroRotationService) {
        return makeReturn416(neuroRotationService);
    }

    private static Command resolveCommand6(NeuroRotationService neuroRotationService) {
        return makeReturn417(neuroRotationService);
    }

    private static Command resolveCommand34() {
        return ((Command)((_p0) -> ClientCommandManager.readValue783(_p0)));
    }

    private static Command resolveCommand20() {
        return ((Command)((_p0) -> ClientCommandManager.readValue784(_p0)));
    }

    private static Command resolveCommand31() {
        return ((Command)((_p0) -> ClientCommandManager.readValue785(_p0)));
    }

    private static Supplier<Collection> resolveSupplier64() {
        return ((Supplier)(() -> ClientCommandManager.readValue786()));
    }

    private static Command resolveCommand4() {
        return ((Command)((_p0) -> ClientCommandManager.readValue787(_p0)));
    }

    private static Command resolveCommand21() {
        return ((Command)((_p0) -> ClientCommandManager.readValue788(_p0)));
    }

    private static Supplier<Collection> resolveSupplier50() {
        return ((Supplier)(() -> ClientCommandManager.readValue786()));
    }

    private static Command resolveCommand29() {
        return ((Command)((_p0) -> ClientCommandManager.readValue789(_p0)));
    }

    private static Command resolveCommand10() {
        return ((Command)((_p0) -> ClientCommandManager.readValue790(_p0)));
    }

    private static Function<AbstractClientPlayer, String> resolveFunction62() {
        return ((Function)((_p0) -> ClientCommandManager.readValue791((AbstractClientPlayer)_p0)));
    }

    private static Predicate<String> resolvePredicate65() {
        return ((Predicate)((_p0) -> ClientCommandManager.readValue792((String)_p0)));
    }

    private static Command resolveCommand30() {
        return ((Command)((_p0) -> ClientCommandManager.readValue793(_p0)));
    }

    private static Command resolveCommand37() {
        return ((Command)((_p0) -> ClientCommandManager.readValue794(_p0)));
    }

    private static Command resolveCommand28() {
        return ((Command)((_p0) -> ClientCommandManager.readValue795(_p0)));
    }

    private static Command resolveCommand24() {
        return ((Command)((_p0) -> ClientCommandManager.readValue796(_p0)));
    }

    private static Command resolveCommand35() {
        return ((Command)((_p0) -> ClientCommandManager.readValue797(_p0)));
    }

    private static Supplier<Collection> resolveSupplier89() {
        return ((Supplier)(() -> ClientCommandManager.readValue798()));
    }

    private static Command resolveCommand23() {
        return ((Command)((_p0) -> ClientCommandManager.readValue799(_p0)));
    }

    private static Supplier<Collection> resolveSupplier86() {
        return ((Supplier)(() -> ClientCommandManager.readValue800()));
    }

    private static Command resolveCommand11() {
        return ((Command)((_p0) -> ClientCommandManager.readValue801(_p0)));
    }

    private static Command resolveCommand19() {
        return ((Command)((_p0) -> ClientCommandManager.readValue802(_p0)));
    }

    private static Command resolveCommand2() {
        return ((Command)((_p0) -> ClientCommandManager.readValue803(_p0)));
    }

    private static Supplier<Collection> resolveSupplier80() {
        return ((Supplier)(() -> ClientCommandManager.readValue804()));
    }

    private static Command resolveCommand13() {
        return ((Command)((_p0) -> ClientCommandManager.readValue805(_p0)));
    }

    private static Supplier<Collection> resolveSupplier33() {
        return ((Supplier)(() -> ClientCommandManager.readValue806()));
    }

    private static Command resolveCommand8() {
        return ((Command)((_p0) -> ClientCommandManager.readValue807(_p0)));
    }

    private static Supplier<Collection> resolveSupplier88() {
        return ((Supplier)(() -> ClientCommandManager.readValue804()));
    }

    private static Command resolveCommand7() {
        return ((Command)((_p0) -> ClientCommandManager.readValue808(_p0)));
    }

    private static Command resolveCommand22() {
        return ((Command)((_p0) -> ClientCommandManager.readValue809(_p0)));
    }

    private static Command resolveCommand17() {
        return ((Command)((_p0) -> ClientCommandManager.readValue810(_p0)));
    }

    private static Command resolveCommand27() {
        return ((Command)((_p0) -> ClientCommandManager.readValue811(_p0)));
    }

    private static Supplier<Collection> resolveSupplier32() {
        return ((Supplier)(() -> ClientCommandManager.readValue812()));
    }

    private static Command resolveCommand32(String str) {
        return makeReturn418(str);
    }

    private static Command resolveCommand3() {
        return ((Command)((_p0) -> ClientCommandManager.readValue814(_p0)));
    }

    private static SuggestionProvider resolveSuggestionProvider(Supplier supplier) {
        return makeReturn419(supplier);
    }

    private static Function<ClientModule, String> resolveFunction4() {
        return ((Function)((_p0) -> ((ClientModule)_p0).getName()));
    }

    private static Predicate<ClientModule> resolvePredicate207() {
        return ((Predicate)((_p0) -> ClientCommandManager.readValue816((ClientModule)_p0)));
    }

    private static Function<ClientModule, String> resolveFunction29() {
        return ((Function)((_p0) -> ClientCommandManager.readValue817((ClientModule)_p0)));
    }

    public static Object resolveObject62(Object obj) {
        return ((ClientCommandManager)obj).dispatcher;
    }

    public static Object resolveObject310(Object obj, Object obj2) {
        return obj2 != null && ((String)obj2).stripLeading().startsWith("#") ? ((ClientCommandManager)obj).navigator : ((ClientCommandManager)obj).dispatcher;
    }

    public static boolean executeImpl(Object instance, Object obj) {
        try {
            Object obj2 = instance;
            if (!isLocalImpl(obj)) {
                return false;
            }

            String obj3 = ((String)obj).strip();
            if (obj3.length() == 1) {
                if (obj3.equals("#")) {
                    ClientChatMessages.usage("#goto", "<x> <y> <z> · <x> <z> · <ник>", "навигатор: путь к точке");
                    ClientChatMessages.usage("#follow", "<ник>", "навигатор: следовать за игроком");
                    ClientChatMessages.usage("#stop", "", "остановить навигатор");
                } else {
                    ClientChatMessages.calcNum70();
                }

                return true;
            } else {
                StringReader stringReader = new StringReader(obj3);
                stringReader.skip();
                LocalPlayer player = Minecraft.getInstance().player;
                ClientSuggestionProvider clientSuggestionProvider;
                if (player == null) {
                    clientSuggestionProvider = null;
                } else {
                    clientSuggestionProvider = player.connection.getSuggestionsProvider();
                }

                try {
                    ((CommandDispatcher)resolveObject310(obj2, obj3)).execute(stringReader, clientSuggestionProvider);
                } catch (Throwable failure) {
                    if (failure instanceof CommandSyntaxException) {
                        String string = ((CommandSyntaxException)failure).getRawMessage().getString();
                        replyImpl(("Ошибка: " + string + ". Подсказки: .help"), true);
                    } else {
                        if (!(failure instanceof RuntimeException runtimeException)) {
                            throw Exceptions.rethrow(failure);
                        }

                        LoggerFactory.getLogger("veylance/commands").warn("Unable to execute local command", runtimeException);
                        replyImpl("Не удалось выполнить команду.", true);
                    }
                }

                return true;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean isLocalImpl(Object obj) {
        if (obj == null) {
            return false;
        }

        String obj2 = ((String)obj).stripLeading();
        return !obj2.startsWith(".") && !obj2.equals("#") ? obj2.startsWith("#") && Character.isLetter(obj2.charAt(1)) : true;
    }

    public static int runStep44(Object obj) throws CommandSyntaxException {
        try {
            Object obj2 = resolveObject224(obj);
            int i = runStep252(StringArgumentType.getString((CommandContext<?>)obj, "key"));
            ((ClientModule)obj2).setKeyBind(i);
            String name = ((ClientModule)obj2).getName();
            String str = KeybindNames.bind(i);
            return runStep280((name + " = " + str));
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int runStep250(Object obj) throws CommandSyntaxException {
        ClientChatMessages.usage(".bind", "<модуль> <клавиша> · add · remove · list · clear", "например: .bind attackaura R");
        return 1;
    }

    public static int runStep49(Object obj) throws CommandSyntaxException {
        Object obj2 = resolveObject224(obj);
        ((ClientModule)obj2).setKeyBind(-1);
        String name = ((ClientModule)obj2).getName();
        return runStep280(("Бинд " + name + " удалён."));
    }

    public static int runStep48(Object obj) throws CommandSyntaxException {
        Stream obj2 = ModuleRegistry.INSTANCE.getModules().stream();
        Predicate pred = resolvePredicate207();
        Stream stream2 = obj2.filter(pred);
        Function func = resolveFunction29();
        Stream stream3 = stream2.map(func);
        List list = stream3.toList();
        boolean empty = list.isEmpty();
        String str;
        if (empty) {
            str = "Биндов нет.";
        } else {
            int obj3 = list.size();
            String str2 = String.join("  ·  ", list);
            str = ("Бинды (" + obj3 + ")  •  " + str2);
        }

        return runStep280(str);
    }

    public static int runStep82(Object obj) throws CommandSyntaxException {
        for (Object obj2 : ModuleRegistry.INSTANCE.getModules()) {
            ((ClientModule)obj2).setKeyBind(-1);
        }

        return runStep280("Бинды модулей очищены.");
    }

    public static int runStep46(Object obj) throws CommandSyntaxException {
        return runStep54();
    }

    public static int runStep212(Object obj) throws CommandSyntaxException {
        return runStep54();
    }

    public static int runStep116(Object obj) throws CommandSyntaxException {
        return runStep371();
    }

    public static int runStep13(Object obj, Object obj2) throws CommandSyntaxException {
        try {
            try {
                String obj3 = ConfigProfileStore.sanitizeProfileName(StringArgumentType.getString((CommandContext<?>)obj2, "name"));
                if (obj3.isEmpty()) {
                    throw Exceptions.rethrow((Throwable)resolveObject735("Имя конфига: 1–24 буквы, цифры, пробел, _ или -"));
                }

                byte obj4 = -1;
                int i = ((String)obj).hashCode();
                switch (i) {
                    case 96417:
                        if (((String)obj).equals("add")) {
                            obj4 = 1;
                        }
                        break;
                    case 3327206:
                        if (((String)obj).equals("load")) {
                            obj4 = 2;
                        }
                        break;
                    case 3522941:
                        if (((String)obj).equals("save")) {
                            obj4 = 0;
                        }
                }
                if (!(switch (obj4) {
                    case 0, 1 -> ConfigProfileStore.saveImpl(ConfigProfileStore.INSTANCE, obj3);
                    case 2 -> ConfigProfileStore.loadImpl(ConfigProfileStore.INSTANCE, obj3);
                    default -> ConfigProfileStore.deleteImpl(ConfigProfileStore.INSTANCE, obj3);
                })) {
                    throw Exceptions.rethrow((Throwable)resolveObject735(("Не удалось " + obj + " конфиг " + obj3)));
                }

                byte obj5 = -1;
                int i2 = ((String)obj).hashCode();
                switch (i2) {
                    case 96417:
                        if (((String)obj).equals("add")) {
                            obj5 = 1;
                        }
                        break;
                    case 3327206:
                        if (((String)obj).equals("load")) {
                            obj5 = 2;
                        }
                        break;
                    case 3522941:
                        if (((String)obj).equals("save")) {
                            obj5 = 0;
                        }
                }
                return runStep280(("Конфиг " + obj3 + (switch (obj5) {
                    case 0, 1 -> " сохранён.";
                    case 2 -> " загружен.";
                    default -> " удалён.";
                })));
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int runStep190(Object obj) throws CommandSyntaxException {
        return runStep54();
    }

    public static int runStep254(Object obj) throws CommandSyntaxException {
        return runStep273();
    }

    public static int runStep355(Object obj) throws CommandSyntaxException {
        return runStep273();
    }

    public static int runStep25(Object obj) throws CommandSyntaxException {
        FriendsManager.INSTANCE.clear();
        return runStep280("Список друзей очищен.");
    }

    public static int runStep165(Object obj) throws CommandSyntaxException {
        Object obj2 = resolveObject63(obj);
        boolean flag = FriendsManager.INSTANCE.add((String)obj2);
        String str;
        if (flag) {
            str = (obj2 + " добавлен в друзья.");
        } else {
            str = (obj2 + " уже в друзьях.");
        }

        return runStep280(str);
    }

    public static int runStep241(Object obj) throws CommandSyntaxException {
        Object obj2 = resolveObject63(obj);
        boolean flag = FriendsManager.INSTANCE.remove((String)obj2);
        String str;
        if (flag) {
            str = (obj2 + " удалён из друзей.");
        } else {
            str = (obj2 + " отсутствует в друзьях.");
        }

        return runStep280(str);
    }

    public static int runStep101(Object obj) throws CommandSyntaxException {
        Object obj2 = resolveObject63(obj);
        boolean flag = FriendsManager.INSTANCE.toggle((String)obj2);
        String str;
        if (flag) {
            str = (obj2 + " добавлен в друзья.");
        } else {
            str = (obj2 + " удалён из друзей.");
        }

        return runStep280(str);
    }

    public static int runStep214(Object obj) throws CommandSyntaxException {
        return ClientChatMessages.calcNum70();
    }

    public static int runStep63(Object obj) throws CommandSyntaxException {
        ClientChatMessages.usage("#goto", "<x> <y> <z> · <x> <z> · <ник>", "навигатор идёт к точке или игроку");
        return 1;
    }

    public static int runStep307(Object obj) throws CommandSyntaxException {
        NavigationController obj2 = NavigationController.get();
        Class<Integer> clazz = Integer.class;
        Object argument = ((CommandContext)obj).getArgument("x", clazz);
        int i = (Integer)argument;
        Class<Integer> clazz2 = Integer.class;
        Object argument2 = ((CommandContext)obj).getArgument("y", clazz2);
        int i2 = (Integer)argument2;
        Class<Integer> clazz3 = Integer.class;
        Object argument3 = ((CommandContext)obj).getArgument("z", clazz3);
        int i3 = (Integer)argument3;
        NavigationController.goToImpl(obj2, i, i2, i3, false);
        return 1;
    }

    public static int runStep12(Object obj) throws CommandSyntaxException {
        NavigationController obj2 = NavigationController.get();
        Class<Integer> clazz = Integer.class;
        Object argument = ((CommandContext)obj).getArgument("x", clazz);
        int i = (Integer)argument;
        Class<Integer> clazz2 = Integer.class;
        Object argument2 = ((CommandContext)obj).getArgument("y", clazz2);
        int i2 = (Integer)argument2;
        NavigationController.goToImpl(obj2, i, 0, i2, true);
        return 1;
    }

    public static int runStep180(Object obj) throws CommandSyntaxException {
        NavigationController obj2 = NavigationController.get();
        String string = StringArgumentType.getString((CommandContext<?>)obj, "player");
        NavigationController.followImpl(obj2, string);
        return 1;
    }

    public static int runStep339(Object obj) throws CommandSyntaxException {
        ClientChatMessages.usage("#follow", "<ник>", "навигатор следует за игроком");
        return 1;
    }

    public static int runStep287(Object obj) throws CommandSyntaxException {
        NavigationController obj2 = NavigationController.get();
        String string = StringArgumentType.getString((CommandContext<?>)obj, "player");
        NavigationController.followImpl(obj2, string);
        return 1;
    }

    public static int runStep157(Object obj) throws CommandSyntaxException {
        NavigationController.stopImpl(NavigationController.get(), "Навигатор остановлен");
        return 1;
    }

    public static int runStep319(Object obj) throws CommandSyntaxException {
        return runStep117();
    }

    public static int runStep8(Object obj) throws CommandSyntaxException {
        return runStep117();
    }

    public static int runStep127(Object obj) throws CommandSyntaxException {
        ClientChatMessages.usage(".neuro delete", "<имя>", "удалить модель и записи с этим именем");
        return 1;
    }

    public static int runStep276(Object obj, Object obj2) throws CommandSyntaxException {
        String string = StringArgumentType.getString((CommandContext<?>)obj2, "name");
        NeuroRotationService.deleteImpl(obj, string);
        return 1;
    }

    public static int runStep311(Object obj, Object obj2) throws CommandSyntaxException {
        NeuroRotationService.openDirectoryImpl(obj);
        return 1;
    }

    public static int runStep284(Object obj) throws CommandSyntaxException {
        ClientChatMessages.usage(".neuro record", "<имя>", "новая запись твоего боя руками");
        return 1;
    }

    public static int runStep269(Object obj, Object obj2) throws CommandSyntaxException {
        String string = StringArgumentType.getString((CommandContext<?>)obj2, "name");
        NeuroRotationService.recordImpl(obj, string);
        return 1;
    }

    public static int runStep333(Object obj) throws CommandSyntaxException {
        ClientChatMessages.usage(".neuro stop", "<имя>", "остановить запись с этим именем");
        return 1;
    }

    public static int runStep364(Object obj, Object obj2) throws CommandSyntaxException {
        String string = StringArgumentType.getString((CommandContext<?>)obj2, "name");
        NeuroRotationService.stopImpl(obj, string);
        return 1;
    }

    public static int runStep350(Object obj, Object obj2) throws CommandSyntaxException {
        NeuroRotationService.saveImpl(obj);
        return 1;
    }

    public static int runStep316(Object obj) throws CommandSyntaxException {
        ClientChatMessages.usage(".neuro load", "<имя>", "включить обученную модель");
        return 1;
    }

    public static int runStep306(Object obj, Object obj2) throws CommandSyntaxException {
        String string = StringArgumentType.getString((CommandContext<?>)obj2, "name");
        NeuroRotationService.loadImpl(obj, string);
        return 1;
    }

    public static int runStep147(Object obj, Object obj2) throws CommandSyntaxException {
        NeuroRotationService.listImpl(obj);
        return 1;
    }

    public static Object resolveObject45(Object obj, Object obj2, Object obj3) throws CommandSyntaxException {
        Object obj4 = obj3;
        String remainingLowerCase = ((SuggestionsBuilder)obj3).getRemainingLowerCase();
        if (remainingLowerCase.startsWith("\"")) {
            remainingLowerCase = remainingLowerCase.substring(1);
        }

        Object obj5 = ((Supplier)obj).get();

        for (Object obj6 : (Collection)obj5) {
            String obj7 = (String)obj6;
            Locale root = Locale.ROOT;
            if (obj7.toLowerCase(root).startsWith(remainingLowerCase)) {
                String obj8 = StringArgumentType.escapeIfRequired(obj7);
                ((SuggestionsBuilder)obj4).suggest(obj8);
            }
        }

        return ((SuggestionsBuilder)obj4).buildFuture();
    }

    public static Object onlineNamesImpl() {
        List obj = FriendsManager.INSTANCE.names();
        LinkedHashSet linkedHashSet = new LinkedHashSet(obj);
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            for (Object obj2 : player.connection.getOnlinePlayers()) {
                String obj3 = ((PlayerInfo)obj2).getProfile().name();
                linkedHashSet.add(obj3);
            }
        }

        return linkedHashSet;
    }

    public static int runStep252(Object obj) throws CommandSyntaxException {
        try {
            try {
                String obj2 = ((String)obj).strip();
                List list = List.of("none", "off", "remove", "unbind");
                Locale root = Locale.ROOT;
                String str = obj2.toLowerCase(root);
                if (list.contains(str)) {
                    return -1;
                }

                Locale root2 = Locale.ROOT;
                String str2 = obj2.toLowerCase(root2);
                byte b = -1;
                int i = str2.hashCode();
                switch (i) {
                    case -1374852087:
                        if (str2.equals("rightmouse")) {
                            b = 7;
                        }
                        break;
                    case 107265:
                        if (str2.equals("lmb")) {
                            b = 0;
                        }
                        break;
                    case 108226:
                        if (str2.equals("mmb")) {
                            b = 3;
                        }
                        break;
                    case 113031:
                        if (str2.equals("rmb")) {
                            b = 6;
                        }
                        break;
                    case 434051120:
                        if (str2.equals("middlemouse")) {
                            b = 4;
                        }
                        break;
                    case 587072044:
                        if (str2.equals("mouseleft")) {
                            b = 2;
                        }
                        break;
                    case 1025025175:
                        if (str2.equals("mouseright")) {
                            b = 8;
                        }
                        break;
                    case 1567770234:
                        if (str2.equals("mousemiddle")) {
                            b = 5;
                        }
                        break;
                    case 1754761470:
                        if (str2.equals("leftmouse")) {
                            b = 1;
                        }
                }
                byte obj3 = switch (b) {
                    case 0, 1, 2 -> 1;
                    case 3, 4, 5 -> 2;
                    case 6, 7, 8 -> 3;
                    default -> -1;
                };
                if (obj3 > 0) {
                    return KeybindNames.encodeMouseButton(obj3);
                }

                Locale root3 = Locale.ROOT;
                String str3 = obj2.toLowerCase(root3);
                if (str3.startsWith("mouse")) {
                    try {
                        int obj4 = KeybindNames.encodeMouseButton(Integer.parseInt(str3.substring(5)));
                        if (KeybindNames.isValidBind(obj4)) {
                            return obj4;
                        }
                    } catch (NumberFormatException numberFormatException) {
                    }
                }

                Locale root4 = Locale.ROOT;
                String str4 = obj2.toLowerCase(root4);
                byte b2 = -1;
                int i2 = str4.hashCode();
                switch (i2) {
                    case -1887895690:
                        if (str4.equals("leftcontrol")) {
                            b2 = 3;
                        }
                        break;
                    case -1436077555:
                        if (str4.equals("rightalt")) {
                            b2 = 9;
                        }
                        break;
                    case -1369531418:
                        if (str4.equals("rightshift")) {
                            b2 = 6;
                        }
                        break;
                    case -1335458389:
                        if (str4.equals("delete")) {
                            b2 = 14;
                        }
                        break;
                    case -1294172031:
                        if (str4.equals("escape")) {
                            b2 = 12;
                        }
                        break;
                    case -934396624:
                        if (str4.equals("return")) {
                            b2 = 13;
                        }
                        break;
                    case 96681:
                        if (str4.equals("alt")) {
                            b2 = 11;
                        }
                        break;
                    case 3064427:
                        if (str4.equals("ctrl")) {
                            b2 = 4;
                        }
                        break;
                    case 55445570:
                        if (str4.equals("leftalt")) {
                            b2 = 10;
                        }
                        break;
                    case 109407362:
                        if (str4.equals("shift")) {
                            b2 = 8;
                        }
                        break;
                    case 196498289:
                        if (str4.equals("lcontrol")) {
                            b2 = 2;
                        }
                        break;
                    case 951543133:
                        if (str4.equals("control")) {
                            b2 = 5;
                        }
                        break;
                    case 1325550529:
                        if (str4.equals("rightcontrol")) {
                            b2 = 1;
                        }
                        break;
                    case 1760082139:
                        if (str4.equals("leftshift")) {
                            b2 = 7;
                        }
                        break;
                    case 2063425707:
                        if (str4.equals("rcontrol")) {
                            b2 = 0;
                        }
                }

                switch (b2) {
                    case 0:
                    case 1:
                        obj2 = "RCtrl";
                        break;
                    case 2:
                    case 3:
                    case 4:
                    case 5:
                        obj2 = "LCtrl";
                        break;
                    case 6:
                        obj2 = "RShift";
                        break;
                    case 7:
                    case 8:
                        obj2 = "LShift";
                        break;
                    case 9:
                        obj2 = "RAlt";
                        break;
                    case 10:
                    case 11:
                        obj2 = "LAlt";
                        break;
                    case 12:
                        obj2 = "Esc";
                        break;
                    case 13:
                        obj2 = "Enter";
                        break;
                    case 14:
                        obj2 = "Delete";
                }

                for (int i3 = 1; i3 < 512; i3++) {
                    if (KeybindNames.keyboard(i3).equalsIgnoreCase(obj2)) {
                        return i3;
                    }
                }

                if (obj2.startsWith("key.")) {
                    try {
                        Key key = InputConstants.getKey(obj2);
                        Type type = key.getType();
                        Type mouse = Type.MOUSE;
                        int i4;
                        if (type == mouse) {
                            i4 = KeybindNames.encodeMouseButton(key.getValue());
                        } else {
                            i4 = key.getValue();
                        }

                        if (KeybindNames.isValidBind(i4)) {
                            return i4;
                        }
                    } catch (IllegalArgumentException illegalArgumentException) {
                    }
                }

                throw Exceptions.rethrow(
                    (Throwable)resolveObject735(("Клавиша не найдена: " + obj + ". Пример: R, F6, RShift, LMB, MMB, RMB, Mouse4, None"))
                );
            } catch (Throwable failure3) {
                throw Exceptions.rethrow(failure3);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object playerNamesImpl() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return List.of();
        }

        Stream obj = level.players().stream();
        Function func = resolveFunction62();
        Stream stream2 = obj.map(func);
        Predicate pred = resolvePredicate65();
        return stream2.filter(pred).toList();
    }

    public static void registerBindImpl(Object instance) {
        Object obj = resolveObject385("bind");
        Command command = resolveCommand37();
        ArgumentBuilder argumentBuilder = ((LiteralArgumentBuilder)obj).executes(command);
        LiteralArgumentBuilder literalArgumentBuilder = (LiteralArgumentBuilder)argumentBuilder;
        Object obj2 = resolveObject537(instance);
        literalArgumentBuilder.then((ArgumentBuilder)obj2);
        Object obj3 = resolveObject385("add");
        Object obj4 = resolveObject537(instance);
        ArgumentBuilder argumentBuilder2 = ((LiteralArgumentBuilder)obj3).then((ArgumentBuilder)obj4);
        literalArgumentBuilder.then(argumentBuilder2);

        for (Object obj5 : List.of("remove", "del", "unbind")) {
            Object obj6 = resolveObject385((String)obj5);
            Object obj7 = resolveObject200();
            Command command2 = resolveCommand28();
            ArgumentBuilder argumentBuilder3 = ((RequiredArgumentBuilder)obj7).executes(command2);
            ArgumentBuilder argumentBuilder4 = ((LiteralArgumentBuilder)obj6).then(argumentBuilder3);
            literalArgumentBuilder.then(argumentBuilder4);
        }

        Object obj8 = resolveObject385("list");
        Command command3 = resolveCommand24();
        ArgumentBuilder argumentBuilder5 = ((LiteralArgumentBuilder)obj8).executes(command3);
        literalArgumentBuilder.then(argumentBuilder5);
        Object obj9 = resolveObject385("clear");
        Command command4 = resolveCommand35();
        ArgumentBuilder argumentBuilder6 = ((LiteralArgumentBuilder)obj9).executes(command4);
        literalArgumentBuilder.then(argumentBuilder6);
        ((ClientCommandManager)instance).dispatcher.register(literalArgumentBuilder);
    }

    public static void registerConfigImpl(Object instance) {
        Object obj = resolveObject385("config");
        Command command = resolveCommand22();
        ArgumentBuilder argumentBuilder = ((LiteralArgumentBuilder)obj).executes(command);
        LiteralArgumentBuilder literalArgumentBuilder = (LiteralArgumentBuilder)argumentBuilder;
        Object obj2 = resolveObject385("list");
        Command command2 = resolveCommand17();
        ArgumentBuilder argumentBuilder2 = ((LiteralArgumentBuilder)obj2).executes(command2);
        literalArgumentBuilder.then(argumentBuilder2);
        Object obj3 = resolveObject385("dir");
        Command command3 = resolveCommand27();
        ArgumentBuilder argumentBuilder3 = ((LiteralArgumentBuilder)obj3).executes(command3);
        literalArgumentBuilder.then(argumentBuilder3);

        for (Object obj4 : List.of("save", "add", "load", "delete", "remove", "del")) {
            String obj5 = (String)obj4;
            Object obj6 = resolveObject385(obj5);
            Object obj7 = resolveObject314("name");
            Object obj8 = resolveObject741(resolveSupplier32());
            RequiredArgumentBuilder requiredArgumentBuilder = ((RequiredArgumentBuilder)obj7).suggests((SuggestionProvider)obj8);
            Command command4 = resolveCommand32(obj5);
            ArgumentBuilder argumentBuilder4 = requiredArgumentBuilder.executes(command4);
            ArgumentBuilder argumentBuilder5 = ((LiteralArgumentBuilder)obj6).then(argumentBuilder4);
            literalArgumentBuilder.then(argumentBuilder5);
        }

        LiteralCommandNode obj9 = ((ClientCommandManager)instance).dispatcher.register(literalArgumentBuilder);
        CommandDispatcher dispatcher = ((ClientCommandManager)instance).dispatcher;
        Object obj10 = resolveObject385("cfg");
        Command command5 = resolveCommand3();
        ArgumentBuilder argumentBuilder6 = ((LiteralArgumentBuilder)obj10).executes(command5);
        ArgumentBuilder argumentBuilder7 = ((LiteralArgumentBuilder)argumentBuilder6).redirect(obj9);
        LiteralArgumentBuilder literalArgumentBuilder2 = (LiteralArgumentBuilder)argumentBuilder7;
        dispatcher.register(literalArgumentBuilder2);
    }

    public static void registerFriendImpl(Object instance) {
        Object obj = resolveObject385("friend");
        Command command = resolveCommand11();
        ArgumentBuilder argumentBuilder = ((LiteralArgumentBuilder)obj).executes(command);
        LiteralArgumentBuilder literalArgumentBuilder = (LiteralArgumentBuilder)argumentBuilder;
        Object obj2 = resolveObject385("list");
        Command command2 = resolveCommand19();
        ArgumentBuilder argumentBuilder2 = ((LiteralArgumentBuilder)obj2).executes(command2);
        literalArgumentBuilder.then(argumentBuilder2);
        Object obj3 = resolveObject385("clear");
        Command command3 = resolveCommand2();
        ArgumentBuilder argumentBuilder3 = ((LiteralArgumentBuilder)obj3).executes(command3);
        literalArgumentBuilder.then(argumentBuilder3);
        Object obj4 = resolveObject385("add");
        Object obj5 = resolveObject314("name");
        Object obj6 = resolveObject741(resolveSupplier80());
        RequiredArgumentBuilder requiredArgumentBuilder = ((RequiredArgumentBuilder)obj5).suggests((SuggestionProvider)obj6);
        Command command4 = resolveCommand13();
        ArgumentBuilder argumentBuilder4 = requiredArgumentBuilder.executes(command4);
        ArgumentBuilder argumentBuilder5 = ((LiteralArgumentBuilder)obj4).then(argumentBuilder4);
        literalArgumentBuilder.then(argumentBuilder5);

        for (Object obj7 : List.of("remove", "del")) {
            Object obj8 = resolveObject385((String)obj7);
            Object obj9 = resolveObject314("name");
            Object obj10 = resolveObject741(resolveSupplier33());
            RequiredArgumentBuilder requiredArgumentBuilder2 = ((RequiredArgumentBuilder)obj9).suggests((SuggestionProvider)obj10);
            Command command5 = resolveCommand8();
            ArgumentBuilder argumentBuilder6 = requiredArgumentBuilder2.executes(command5);
            ArgumentBuilder argumentBuilder7 = ((LiteralArgumentBuilder)obj8).then(argumentBuilder6);
            literalArgumentBuilder.then(argumentBuilder7);
        }

        Object obj11 = resolveObject385("toggle");
        Object obj12 = resolveObject314("name");
        Object obj13 = resolveObject741(resolveSupplier88());
        RequiredArgumentBuilder requiredArgumentBuilder3 = ((RequiredArgumentBuilder)obj12).suggests((SuggestionProvider)obj13);
        Command command6 = resolveCommand7();
        ArgumentBuilder argumentBuilder8 = requiredArgumentBuilder3.executes(command6);
        ArgumentBuilder argumentBuilder9 = ((LiteralArgumentBuilder)obj11).then(argumentBuilder8);
        literalArgumentBuilder.then(argumentBuilder9);
        ((ClientCommandManager)instance).dispatcher.register(literalArgumentBuilder);
    }

    public static void registerHelpImpl(Object instance) {
        CommandDispatcher dispatcher = ((ClientCommandManager)instance).dispatcher;
        Object obj = resolveObject385("help");
        Command command = resolveCommand30();
        ArgumentBuilder argumentBuilder = ((LiteralArgumentBuilder)obj).executes(command);
        LiteralArgumentBuilder literalArgumentBuilder = (LiteralArgumentBuilder)argumentBuilder;
        dispatcher.register(literalArgumentBuilder);
    }

    public static void registerNavigatorImpl(Object instance) {
        Object obj = resolveObject385("goto");
        Command command = resolveCommand34();
        ArgumentBuilder argumentBuilder = ((LiteralArgumentBuilder)obj).executes(command);
        LiteralArgumentBuilder literalArgumentBuilder = (LiteralArgumentBuilder)argumentBuilder;
        IntegerArgumentType integerArgumentType = IntegerArgumentType.integer();
        RequiredArgumentBuilder requiredArgumentBuilder = RequiredArgumentBuilder.argument("x", integerArgumentType);
        IntegerArgumentType integerArgumentType2 = IntegerArgumentType.integer();
        RequiredArgumentBuilder requiredArgumentBuilder2 = RequiredArgumentBuilder.argument("y", integerArgumentType2);
        IntegerArgumentType integerArgumentType3 = IntegerArgumentType.integer();
        RequiredArgumentBuilder requiredArgumentBuilder3 = RequiredArgumentBuilder.argument("z", integerArgumentType3);
        IntegerArgumentType integerArgumentType4 = IntegerArgumentType.integer();
        RequiredArgumentBuilder requiredArgumentBuilder4 = RequiredArgumentBuilder.argument("z", integerArgumentType4);
        Command command2 = resolveCommand20();
        requiredArgumentBuilder3.executes(command2);
        Command command3 = resolveCommand31();
        requiredArgumentBuilder2.executes(command3);
        requiredArgumentBuilder2.then(requiredArgumentBuilder3);
        requiredArgumentBuilder.then(requiredArgumentBuilder2);
        literalArgumentBuilder.then(requiredArgumentBuilder);
        Object obj2 = resolveObject314("player");
        Object obj3 = resolveObject741(resolveSupplier64());
        RequiredArgumentBuilder requiredArgumentBuilder5 = ((RequiredArgumentBuilder)obj2).suggests((SuggestionProvider)obj3);
        Command command4 = resolveCommand4();
        ArgumentBuilder argumentBuilder2 = requiredArgumentBuilder5.executes(command4);
        literalArgumentBuilder.then(argumentBuilder2);
        ((ClientCommandManager)instance).navigator.register(literalArgumentBuilder);
        CommandDispatcher navigator = ((ClientCommandManager)instance).navigator;
        Object obj4 = resolveObject385("follow");
        Command command5 = resolveCommand21();
        ArgumentBuilder argumentBuilder3 = ((LiteralArgumentBuilder)obj4).executes(command5);
        LiteralArgumentBuilder literalArgumentBuilder2 = (LiteralArgumentBuilder)argumentBuilder3;
        Object obj5 = resolveObject314("player");
        Object obj6 = resolveObject741(resolveSupplier50());
        RequiredArgumentBuilder requiredArgumentBuilder6 = ((RequiredArgumentBuilder)obj5).suggests((SuggestionProvider)obj6);
        Command command6 = resolveCommand29();
        ArgumentBuilder argumentBuilder4 = requiredArgumentBuilder6.executes(command6);
        ArgumentBuilder argumentBuilder5 = literalArgumentBuilder2.then(argumentBuilder4);
        LiteralArgumentBuilder literalArgumentBuilder3 = (LiteralArgumentBuilder)argumentBuilder5;
        navigator.register(literalArgumentBuilder3);
        CommandDispatcher navigator2 = ((ClientCommandManager)instance).navigator;
        Object obj7 = resolveObject385("stop");
        Command command7 = resolveCommand10();
        ArgumentBuilder argumentBuilder6 = ((LiteralArgumentBuilder)obj7).executes(command7);
        LiteralArgumentBuilder literalArgumentBuilder4 = (LiteralArgumentBuilder)argumentBuilder6;
        navigator2.register(literalArgumentBuilder4);
    }

    public static void registerNeuroRotationImpl(Object instance) {
        NeuroRotationService obj = NeuroRotationService.get();
        Object obj2 = resolveObject385("neuro");
        Command command = resolveCommand26();
        ArgumentBuilder argumentBuilder = ((LiteralArgumentBuilder)obj2).executes(command);
        LiteralArgumentBuilder literalArgumentBuilder = (LiteralArgumentBuilder)argumentBuilder;
        Object obj3 = resolveObject385("info");
        Command command2 = resolveCommand36();
        ArgumentBuilder argumentBuilder2 = ((LiteralArgumentBuilder)obj3).executes(command2);
        literalArgumentBuilder.then(argumentBuilder2);
        Object obj4 = resolveObject385("record");
        Command command3 = resolveCommand15();
        ArgumentBuilder argumentBuilder3 = ((LiteralArgumentBuilder)obj4).executes(command3);
        LiteralArgumentBuilder literalArgumentBuilder2 = (LiteralArgumentBuilder)argumentBuilder3;
        Object obj5 = resolveObject314("name");
        Command command4 = resolveCommand12(obj);
        ArgumentBuilder argumentBuilder4 = ((RequiredArgumentBuilder)obj5).executes(command4);
        ArgumentBuilder argumentBuilder5 = literalArgumentBuilder2.then(argumentBuilder4);
        literalArgumentBuilder.then(argumentBuilder5);
        Object obj6 = resolveObject385("stop");
        Command command5 = resolveCommand14();
        ArgumentBuilder argumentBuilder6 = ((LiteralArgumentBuilder)obj6).executes(command5);
        LiteralArgumentBuilder literalArgumentBuilder3 = (LiteralArgumentBuilder)argumentBuilder6;
        Object obj7 = resolveObject314("name");
        Command command6 = resolveCommand(obj);
        ArgumentBuilder argumentBuilder7 = ((RequiredArgumentBuilder)obj7).executes(command6);
        ArgumentBuilder argumentBuilder8 = literalArgumentBuilder3.then(argumentBuilder7);
        literalArgumentBuilder.then(argumentBuilder8);
        Object obj8 = resolveObject385("save");
        Command command7 = resolveCommand33(obj);
        ArgumentBuilder argumentBuilder9 = ((LiteralArgumentBuilder)obj8).executes(command7);
        literalArgumentBuilder.then(argumentBuilder9);
        Object obj9 = resolveObject385("load");
        Command command8 = resolveCommand5();
        ArgumentBuilder argumentBuilder10 = ((LiteralArgumentBuilder)obj9).executes(command8);
        LiteralArgumentBuilder literalArgumentBuilder4 = (LiteralArgumentBuilder)argumentBuilder10;
        Object obj10 = resolveObject314("name");
        Objects.requireNonNull(obj);
        Object obj11 = resolveObject741(resolveSupplier10(obj));
        RequiredArgumentBuilder requiredArgumentBuilder = ((RequiredArgumentBuilder)obj10).suggests((SuggestionProvider)obj11);
        Command command9 = resolveCommand16(obj);
        ArgumentBuilder argumentBuilder11 = requiredArgumentBuilder.executes(command9);
        ArgumentBuilder argumentBuilder12 = literalArgumentBuilder4.then(argumentBuilder11);
        literalArgumentBuilder.then(argumentBuilder12);
        Object obj12 = resolveObject385("list");
        Command command10 = resolveCommand25(obj);
        ArgumentBuilder argumentBuilder13 = ((LiteralArgumentBuilder)obj12).executes(command10);
        literalArgumentBuilder.then(argumentBuilder13);
        Object obj13 = resolveObject385("delete");
        Command command11 = resolveCommand18();
        ArgumentBuilder argumentBuilder14 = ((LiteralArgumentBuilder)obj13).executes(command11);
        LiteralArgumentBuilder literalArgumentBuilder5 = (LiteralArgumentBuilder)argumentBuilder14;
        Object obj14 = resolveObject314("name");
        Objects.requireNonNull(obj);
        Object obj15 = resolveObject741(resolveSupplier92(obj));
        RequiredArgumentBuilder requiredArgumentBuilder2 = ((RequiredArgumentBuilder)obj14).suggests((SuggestionProvider)obj15);
        Command command12 = resolveCommand9(obj);
        ArgumentBuilder argumentBuilder15 = requiredArgumentBuilder2.executes(command12);
        ArgumentBuilder argumentBuilder16 = literalArgumentBuilder5.then(argumentBuilder15);
        literalArgumentBuilder.then(argumentBuilder16);
        Object obj16 = resolveObject385("dir");
        Command command13 = resolveCommand6(obj);
        ArgumentBuilder argumentBuilder17 = ((LiteralArgumentBuilder)obj16).executes(command13);
        literalArgumentBuilder.then(argumentBuilder17);
        ((ClientCommandManager)instance).dispatcher.register(literalArgumentBuilder);
    }

    public static void replyImpl(Object obj, boolean flag) {
        ClientChatMessages.send(ClientChatMessages.message((String)obj, flag));
    }

    public static Object resolveObject63(Object obj) {
        try {
            try {
                String string = StringArgumentType.getString((CommandContext<?>)obj, "name");
                if (!FriendsManager.isValidName(string)) {
                    throw Exceptions.rethrow((Throwable)resolveObject735("Ник должен содержать 1–16 букв, цифр или _"));
                } else {
                    return string;
                }
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int runStep54() {
        Object namesResult = ConfigProfileStore.namesImpl(ConfigProfileStore.INSTANCE);
        boolean empty = ((List)namesResult).isEmpty();
        String str;
        if (empty) {
            str = "Сохранённых конфигов нет.";
        } else {
            int obj = ((List)namesResult).size();
            String str2 = String.join("  ·  ", (Iterable<? extends CharSequence>)namesResult);
            str = ("Конфиги (" + obj + ")  •  " + str2);
        }

        return runStep280(str);
    }

    public static Object resolveObject200() {
        Object obj = resolveObject314("module");
        Object obj2 = resolveObject741(resolveSupplier86());
        return ((RequiredArgumentBuilder)obj).suggests((SuggestionProvider)obj2);
    }

    public static Object resolveObject224(Object obj) {
        try {
            try {
                String string = StringArgumentType.getString((CommandContext<?>)obj, "module");
                Iterator it = ModuleRegistry.INSTANCE.getModules().iterator();

                ClientModule clientModule;
                boolean flag;
                do {
                    if (!it.hasNext()) {
                        throw Exceptions.rethrow((Throwable)resolveObject735(("Модуль не найден: " + string)));
                    }

                    Object obj2 = it.next();
                    clientModule = (ClientModule)obj2;
                    if (clientModule.getId().equalsIgnoreCase(string)) {
                        break;
                    }

                    flag = clientModule.getName().equalsIgnoreCase(string);
                } while (!flag);

                return clientModule;
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int runStep117() {
        NeuroRotationService.infoImpl(NeuroRotationService.get());
        ClientChatMessages.usage(
            ".neuro",
            "info · record <имя> · stop <имя> · save · load <имя> · list · delete <имя> · dir",
            "Neuro: запиши бой, останови, save — обучится только на этой записи"
        );
        return 1;
    }

    public static Object resolveObject314(Object obj) {
        StringArgumentType obj2 = StringArgumentType.string();
        return RequiredArgumentBuilder.argument((String)obj, obj2);
    }

    public static Object resolveObject385(Object obj) {
        return LiteralArgumentBuilder.literal((String)obj);
    }

    public static void executeMacroStepImpl(Object manager, Object minecraft, Object step) {
        try {
            ClientPacketListener connection = ((Minecraft)minecraft).getConnection();
            LocalPlayer player = ((Minecraft)minecraft).player;
            String str = ((MacroManager.Step)step).value.strip();
            int i = ((MacroManager.Step)step).type.ordinal();
            switch (i) {
                case 0:
                    if (str.isEmpty()) {
                        return;
                    }

                    if (isLocal(str)) {
                        executeImpl(INSTANCE, str);
                    } else {
                        if (str.startsWith("/")) {
                            str = str.substring(1);
                        }

                        connection.sendCommand(str);
                    }
                case 1:
                default:
                    break;
                case 2:
                    if (!str.isEmpty()) {
                        connection.sendChat(str);
                    }
                    break;
                case 3:
                    try {
                        int obj = Integer.parseInt(str);
                        if (obj >= 1 && obj <= 9) {
                            Inventory inventory = player.getInventory();
                            int i2 = obj - 1;
                            inventory.setSelectedSlot(i2);
                        }
                    } catch (NumberFormatException numberFormatException) {
                    }
                    break;
                case 4:
                    Locale root = Locale.ROOT;
                    boolean flag = str.toUpperCase(root).startsWith("П");
                    KeyMapping keyMapping;
                    if (flag) {
                        keyMapping = ((Minecraft)minecraft).options.keyUse;
                    } else {
                        keyMapping = ((Minecraft)minecraft).options.keyAttack;
                    }

                    KeyMapping.click(InputConstants.getKey(keyMapping.saveString()));
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int runStep273() {
        List obj = FriendsManager.INSTANCE.names();
        boolean empty = obj.isEmpty();
        String str;
        if (empty) {
            str = "Друзей нет.";
        } else {
            int obj2 = obj.size();
            String str2 = String.join("  ·  ", obj);
            str = ("Друзья (" + obj2 + ")  •  " + str2);
        }

        return runStep280(str);
    }

    public static Object resolveObject537(Object obj) {
        Object obj2 = resolveObject200();
        Object obj3 = resolveObject314("key");
        Object obj4 = resolveObject741(resolveSupplier89());
        RequiredArgumentBuilder requiredArgumentBuilder = ((RequiredArgumentBuilder)obj3).suggests((SuggestionProvider)obj4);
        Command command = resolveCommand23();
        ArgumentBuilder argumentBuilder = requiredArgumentBuilder.executes(command);
        ArgumentBuilder argumentBuilder2 = ((RequiredArgumentBuilder)obj2).then(argumentBuilder);
        return (RequiredArgumentBuilder)argumentBuilder2;
    }

    public static int runStep280(Object obj) {
        replyImpl(obj, false);
        return 1;
    }

    public static int runStep371() {
        try {
            try {
                Path obj = ((Path)ConfigProfileStore.profileDirectoryImpl(ConfigProfileStore.INSTANCE)).toAbsolutePath().normalize();

                try {
                    FileAttribute[] obj2 = new FileAttribute[0];
                    Files.createDirectories(obj, obj2);
                } catch (Throwable failure) {
                    if (failure instanceof IOException ioEx) {
                        LoggerFactory.getLogger("veylance/commands").warn("Unable to create config directory {}", obj, ioEx);
                        String str = String.valueOf(obj);
                        throw Exceptions.rethrow((Throwable)resolveObject735(("Не удалось создать папку конфигов: " + str)));
                    }

                    throw Exceptions.rethrow(failure);
                }

                Blaze3D.openPath(obj);
                String str2 = String.valueOf(obj);
                return runStep280(("Папка конфигов: " + str2));
            } catch (Throwable failure2) {
                throw Exceptions.rethrow(failure2);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject735(Object obj) {
        MutableComponent obj2 = Component.literal((String)obj);
        return new SimpleCommandExceptionType(obj2).create();
    }

    public static Object resolveObject741(Object obj) {
        return resolveSuggestionProvider((Supplier)obj);
    }

    public static Command makeReturn409(NeuroRotationService neuroRotationService) {
        return (_p0) -> ClientCommandManager.readValue773(neuroRotationService, _p0);
    }

    public static Command makeReturn410(NeuroRotationService neuroRotationService) {
        return (_p0) -> ClientCommandManager.readValue775(neuroRotationService, _p0);
    }

    public static Command makeReturn411(NeuroRotationService neuroRotationService) {
        return (_p0) -> ClientCommandManager.readValue776(neuroRotationService, _p0);
    }

    public static Supplier<Collection> makeReturn412(NeuroRotationService neuroRotationService) {
        return () -> neuroRotationService.modelNames();
    }

    public static Command makeReturn413(NeuroRotationService neuroRotationService) {
        return (_p0) -> ClientCommandManager.readValue778(neuroRotationService, _p0);
    }

    public static Command makeReturn414(NeuroRotationService neuroRotationService) {
        return (_p0) -> ClientCommandManager.readValue779(neuroRotationService, _p0);
    }

    public static Supplier<Collection> makeReturn415(NeuroRotationService neuroRotationService) {
        return () -> neuroRotationService.modelNames();
    }

    public static Command makeReturn416(NeuroRotationService neuroRotationService) {
        return (_p0) -> ClientCommandManager.readValue781(neuroRotationService, _p0);
    }

    public static Command makeReturn417(NeuroRotationService neuroRotationService) {
        return (_p0) -> ClientCommandManager.readValue782(neuroRotationService, _p0);
    }

    public static Command makeReturn418(String str) {
        return (_p0) -> ClientCommandManager.readValue813(str, _p0);
    }

    public static SuggestionProvider makeReturn419(Supplier supplier) {
        return (_p0, _p1) -> ClientCommandManager.readValue815(supplier, _p0, _p1);
    }

    public static int readValue770(CommandContext commandContext) {
        try {
            return lmb_registerNeuroRotation_0(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue771(CommandContext commandContext) {
        try {
            return lmb_registerNeuroRotation_1(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue772(CommandContext commandContext) {
        try {
            return lmb_registerNeuroRotation_2(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue773(NeuroRotationService neuroRotationService, CommandContext commandContext) {
        try {
            return lmb_registerNeuroRotation_3(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue774(CommandContext commandContext) {
        try {
            return lmb_registerNeuroRotation_4(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue775(NeuroRotationService neuroRotationService, CommandContext commandContext) {
        try {
            return lmb_registerNeuroRotation_5(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue776(NeuroRotationService neuroRotationService, CommandContext commandContext) {
        try {
            return lmb_registerNeuroRotation_6(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue777(CommandContext commandContext) {
        try {
            return lmb_registerNeuroRotation_7(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue778(NeuroRotationService neuroRotationService, CommandContext commandContext) {
        try {
            return lmb_registerNeuroRotation_8(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue779(NeuroRotationService neuroRotationService, CommandContext commandContext) {
        try {
            return lmb_registerNeuroRotation_9(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue780(CommandContext commandContext) {
        try {
            return lmb_registerNeuroRotation_10(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue781(NeuroRotationService neuroRotationService, CommandContext commandContext) {
        try {
            return lmb_registerNeuroRotation_11(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue782(NeuroRotationService neuroRotationService, CommandContext commandContext) {
        try {
            return lmb_registerNeuroRotation_12(neuroRotationService, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue783(CommandContext commandContext) {
        try {
            return lmb_registerNavigator_0(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue784(CommandContext commandContext) {
        try {
            return lmb_registerNavigator_1(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue785(CommandContext commandContext) {
        try {
            return lmb_registerNavigator_2(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static List readValue786() {
        return playerNames();
    }

    public static int readValue787(CommandContext commandContext) {
        try {
            return lmb_registerNavigator_3(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue788(CommandContext commandContext) {
        try {
            return lmb_registerNavigator_4(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue789(CommandContext commandContext) {
        try {
            return lmb_registerNavigator_5(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue790(CommandContext commandContext) {
        try {
            return lmb_registerNavigator_6(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static String readValue791(AbstractClientPlayer abstractClientPlayer) {
        return lmb_playerNames_0(abstractClientPlayer);
    }

    public static boolean readValue792(String str) {
        return lmb_playerNames_1(str);
    }

    public static int readValue793(CommandContext commandContext) {
        try {
            return lmb_registerHelp_0(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue794(CommandContext commandContext) {
        try {
            return lmb_registerBind_0(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue795(CommandContext commandContext) {
        try {
            return lmb_registerBind_1(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue796(CommandContext commandContext) {
        try {
            return lmb_registerBind_2(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue797(CommandContext commandContext) {
        try {
            return lmb_registerBind_5(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Collection readValue798() {
        return lmb_bindArguments_0();
    }

    public static int readValue799(CommandContext commandContext) {
        try {
            return lmb_bindArguments_1(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Collection readValue800() {
        return lmb_moduleArgument_0();
    }

    public static int readValue801(CommandContext commandContext) {
        try {
            return lmb_registerFriend_0(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue802(CommandContext commandContext) {
        try {
            return lmb_registerFriend_1(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue803(CommandContext commandContext) {
        try {
            return lmb_registerFriend_2(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Collection readValue804() {
        return onlineNames();
    }

    public static int readValue805(CommandContext commandContext) {
        try {
            return lmb_registerFriend_3(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Collection readValue806() {
        return lmb_registerFriend_4();
    }

    public static int readValue807(CommandContext commandContext) {
        try {
            return lmb_registerFriend_5(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue808(CommandContext commandContext) {
        try {
            return lmb_registerFriend_6(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue809(CommandContext commandContext) {
        try {
            return lmb_registerConfig_0(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue810(CommandContext commandContext) {
        try {
            return lmb_registerConfig_1(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue811(CommandContext commandContext) {
        try {
            return lmb_registerConfig_2(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Collection readValue812() {
        return lmb_registerConfig_3();
    }

    public static int readValue813(String str, CommandContext commandContext) {
        try {
            return lmb_registerConfig_4(str, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue814(CommandContext commandContext) {
        try {
            return lmb_registerConfig_5(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static CompletableFuture readValue815(Supplier supplier, CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
        try {
            return lmb_values_0(supplier, commandContext, suggestionsBuilder);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean readValue816(ClientModule clientModule) {
        return lmb_registerBind_3(clientModule);
    }

    public static String readValue817(ClientModule clientModule) {
        return lmb_registerBind_4(clientModule);
    }

    static {
        ClientCommandManager instance = new ClientCommandManager();
        INSTANCE = instance;
    }

}
