package ru.veylance.client.command;
import ru.veylance.client.module.visuals.BlockESPModule;
import ru.veylance.client.util.BlockEspChangeSwitch;
import ru.veylance.client.util.BlockEspConfig;
import ru.veylance.client.util.BlockNameIndex;
import ru.veylance.client.util.ClientChatMessages;
import ru.veylance.client.util.ClientCommandManager;
import ru.veylance.client.module.ModuleRegistry;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.SuggestCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import ru.veylance.client.util.Exceptions;

public final class BlockEspCommands {
    private BlockEspCommands() {
    }

    public static void register(CommandDispatcher dispatcher) {
        LiteralArgumentBuilder root = (LiteralArgumentBuilder)literal("blockesp").executes(((Command)((_p0) -> BlockEspCommands.readValue716(_p0))));
        root.then(literal("list").executes(((Command)((_p0) -> BlockEspCommands.readValue717(_p0)))));
        root.then(
            ((LiteralArgumentBuilder)literal("add").executes(((Command)((_p0) -> BlockEspCommands.readValue718(_p0)))))
                .then(greedyArgument("block").suggests(((SuggestionProvider)((_p0, _p1) -> BlockEspCommands.readValue719(_p0, _p1)))).executes(((Command)((_p0) -> BlockEspCommands.readValue720(_p0)))))
        );

        for (String alias : List.of("remove", "del", "delete")) {
            root.then(
                ((LiteralArgumentBuilder)literal(alias).executes(makeCommand(alias)))
                    .then(greedyArgument("block").suggests(values(((Supplier)(() -> BlockEspCommands.readValue722())))).executes(((Command)((_p0) -> BlockEspCommands.readValue723(_p0)))))
            );
        }

        root.then(literal("clear").executes(((Command)((_p0) -> BlockEspCommands.readValue724(_p0)))));
        LiteralCommandNode registeredRoot = dispatcher.register(root);
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)literal("besp").executes(((Command)((_p0) -> BlockEspCommands.readValue725(_p0))))).redirect(registeredRoot));
    }

    public static void help() {
        ClientChatMessages.usage(".blockesp", "add <блок> [#цвет] · remove <блок> · list · clear", "подсветка блоков, рус/англ");
    }

    private static int add(String specification) {
        String query = specification.strip();
        int colorOverride = -1;
        int lastSpace = query.lastIndexOf(32);
        int parsedColor = BlockEspConfig.parseColor(lastSpace < 0 ? query : query.substring(lastSpace + 1));
        if (parsedColor >= 0) {
            colorOverride = parsedColor;
            query = lastSpace < 0 ? "" : query.substring(0, lastSpace).strip();
        }

        if (query.isEmpty()) {
            return error("Сначала блок, потом цвет: .blockesp add алмазная руда #00FFFF");
        }

        BlockNameIndex.Resolution resolution = BlockNameIndex.resolveQuery(query);
        if (resolution.found() == null) {
            return explainResolution(query, resolution, "add");
        }

        BlockNameIndex.Named match = resolution.found();
        Block block = match.block();
        BlockEspConfig.Change change = BlockEspConfig.INSTANCE.add(block, colorOverride);
        if (change == BlockEspConfig.Change.FULL) {
            return error("В списке уже 64 блока. Убери лишние: .blockesp remove <блок>");
        }

        BlockEspConfig.Entry entry = BlockEspConfig.INSTANCE.find(block);
        int displayRgb = entry != null ? entry.rgb() : BlockEspConfig.defaultColor(block);
        String enableSuffix = enableModuleSuffix();
        switch (BlockEspChangeSwitch.CASE_BY_CHANGE[change.ordinal()]) {
            case 1:
                ClientChatMessages.send(blockMessage("Подсвечиваю: ", displayRgb, match.display(), familySuffix(block) + enableSuffix));
                break;
            case 2:
                ClientChatMessages.send(
                    blockMessage("Новый цвет: ", displayRgb, match.display(), "  ·  " + BlockEspConfig.formatColor(displayRgb) + enableSuffix)
                );
                break;
            default:
                ClientChatMessages.send(blockMessage("Уже подсвечиваю: ", displayRgb, match.display(), enableSuffix));
        }

        return 1;
    }

    private static int remove(String input) {
        String query = input.strip();
        BlockNameIndex.Resolution resolution = BlockNameIndex.resolveQuery(query);
        if (resolution.found() == null) {
            return explainResolution(query, resolution, "remove");
        }

        BlockNameIndex.Named match = resolution.found();
        BlockEspConfig.Entry removed = BlockEspConfig.INSTANCE.remove(match.block());
        if (removed == null) {
            return error(match.display() + " нет в своём списке. Список: .blockesp list");
        }

        Block block = removed.block();
        return reply("Больше не подсвечиваю: " + (block == null ? removed.id().toString() : BlockNameIndex.displayName(block)) + ".");
    }

    private static int list() {
        List entries = BlockEspConfig.INSTANCE.entries();
        if (entries.isEmpty()) {
            reply("Свой список подсветки пуст. Пример: .blockesp add алмазная руда");
        } else {
            ClientChatMessages.sendDetail("Подсветка (" + entries.size() + ")", "нажми, чтобы убрать");
            int primaryRgb = ClientChatMessages.primaryRgb();
            int detailRgb = ClientChatMessages.lightenRgb(primaryRgb);

            for (BlockEspConfig.Entry entry : (Iterable<BlockEspConfig.Entry>)(Object)(entries)) {
                Block block = entry.block();
                String id = commandBlockId(entry.id());
                String displayName = block == null ? id + " (нет в этой игре)" : BlockNameIndex.displayName(block);
                String removeCommand = ".blockesp remove " + id;
                Style style = Style.EMPTY
                    .withClickEvent(new SuggestCommand(removeCommand))
                    .withHoverEvent(new ShowText(Component.literal("Убрать " + displayName).withStyle(makeUnaryOperator3(primaryRgb))));
                ClientChatMessages.send(
                    Component.literal("  ")
                        .setStyle(style)
                        .append(Component.literal("◆ ").setStyle(style.withColor(entry.rgb())))
                        .append(Component.literal(displayName).setStyle(style.withColor(16777215)))
                        .append(
                            Component.literal("  ·  " + id + (entry.color() == -1 ? "" : "  ·  " + BlockEspConfig.formatColor(entry.color())))
                                .setStyle(style.withColor(detailRgb))
                        )
                );
            }
        }

        help();
        return 1;
    }

    private static int explainResolution(String query, BlockNameIndex.Resolution resolution, String subcommand) {
        if (resolution.total() == 0) {
            return error("Не нашёл блок «" + query + "». Пиши как в игре: алмазная руда, diamond ore или diamond_ore");
        }

        ClientChatMessages.sendDetail(
            "Уточни «" + query + "»",
            resolution.total() > resolution.options().size() ? "показаны " + resolution.options().size() + " из " + resolution.total() : "нажми на нужный"
        );

        for (BlockNameIndex.Named option : resolution.options()) {
            ClientChatMessages.usage(".blockesp " + subcommand + " " + commandBlockId(option.id()), "", option.display());
        }

        return 0;
    }

    private static String enableModuleSuffix() {
        BlockESPModule blockESPModule = (BlockESPModule)ModuleRegistry.INSTANCE.getByClass(BlockESPModule.class);
        if (blockESPModule != null && !blockESPModule.isConfiguredEnabled()) {
            blockESPModule.setEnabled(true);
            return blockESPModule.isConfiguredEnabled() ? "  ·  BlockESP включён" : "  ·  BlockESP сейчас выключен";
        } else {
            return "";
        }
    }

    private static String familySuffix(Block block) {
        Set family = BlockEspConfig.blockFamily(block);
        if (family.size() <= 1) {
            return "";
        }

        if (block instanceof ShulkerBoxBlock) {
            return "  ·  все цвета";
        }

        ArrayList otherNames = new ArrayList();

        for (Block member : (Iterable<Block>)(Object)(family)) {
            if (member != block) {
                otherNames.add(BlockNameIndex.displayName(member));
            }
        }

        return "  ·  и " + String.join(", ", otherNames).toLowerCase(Locale.ROOT);
    }

    private static MutableComponent blockMessage(String prefix, int rgb, String displayName, String suffix) {
        int detailRgb = ClientChatMessages.lightenRgb(ClientChatMessages.primaryRgb());
        return ClientChatMessages.message(prefix, false)
            .append(Component.literal("◆ ").setStyle(Style.EMPTY.withColor(rgb)))
            .append(Component.literal(displayName).setStyle(Style.EMPTY.withColor(16777215)))
            .append(Component.literal(suffix).setStyle(Style.EMPTY.withColor(detailRgb)));
    }

    private static List configuredBlockNames() {
        ArrayList names = new ArrayList();

        for (BlockEspConfig.Entry entry : (Iterable<BlockEspConfig.Entry>)(Object)(BlockEspConfig.INSTANCE.entries())) {
            Block block = entry.block();
            if (block != null) {
                names.add(BlockNameIndex.displayName(block));
            }

            names.add(commandBlockId(entry.id()));
        }

        return names;
    }

    private static String commandBlockId(Identifier id) {
        return id.getNamespace().equals("minecraft") ? id.getPath() : id.toString();
    }

    private static int reply(String message) {
        ClientCommandManager.reply(message, false);
        return 1;
    }

    private static int error(String message) {
        ClientCommandManager.reply(message, true);
        return 0;
    }

    private static LiteralArgumentBuilder literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    private static RequiredArgumentBuilder greedyArgument(String name) {
        return RequiredArgumentBuilder.argument(name, StringArgumentType.greedyString());
    }

    private static SuggestionProvider values(Supplier supplier) {
        return makeReturn373(supplier);
    }

    private static CompletableFuture lmb_values_0(Supplier supplier, CommandContext context, SuggestionsBuilder builder) throws CommandSyntaxException {
        String prefix = builder.getRemainingLowerCase();

        for (String candidate : (Iterable<String>)(Object)((List)supplier.get())) {
            if (candidate.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                builder.suggest(candidate);
            }
        }

        return builder.buildFuture();
    }

    private static Style lmb_list_0(int rgb, Style style) {
        return style.withColor(rgb);
    }

    private static int lmb_register_8(CommandContext context) throws CommandSyntaxException {
        return list();
    }

    private static int lmb_register_7(CommandContext context) throws CommandSyntaxException {
        int removedCount = BlockEspConfig.INSTANCE.clear();
        return reply(removedCount == 0 ? "Свой список подсветки и так пуст." : "Свой список подсветки очищен: " + removedCount + ".");
    }

    private static int lmb_register_6(CommandContext context) throws CommandSyntaxException {
        return remove(StringArgumentType.getString(context, "block"));
    }

    private static int lmb_register_5(String subcommand, CommandContext context) throws CommandSyntaxException {
        ClientChatMessages.usage(".blockesp " + subcommand, "<блок>", "убрать блок из подсветки");
        return 1;
    }

    private static int lmb_register_4(CommandContext context) throws CommandSyntaxException {
        return add(StringArgumentType.getString(context, "block"));
    }

    private static CompletableFuture lmb_register_3(CommandContext context, SuggestionsBuilder builder) throws CommandSyntaxException {
        for (String suggestion : (Iterable<String>)(Object)(BlockNameIndex.suggestions(builder.getRemaining()))) {
            builder.suggest(suggestion);
        }

        return builder.buildFuture();
    }

    private static int lmb_register_2(CommandContext context) throws CommandSyntaxException {
        ClientChatMessages.usage(".blockesp add", "<блок> [#цвет]", "по-русски, по-английски или id: алмазная руда, diamond ore");
        return 1;
    }

    private static int lmb_register_1(CommandContext context) throws CommandSyntaxException {
        return list();
    }

    private static int lmb_register_0(CommandContext context) throws CommandSyntaxException {
        return list();
    }

    public static Command makeCommand(String str) {
        return (_p0) -> BlockEspCommands.readValue721(str, _p0);
    }

    public static UnaryOperator<Style> makeUnaryOperator3(int i) {
        return (_p0) -> BlockEspCommands.readValue726(i, (Style)_p0);
    }

    public static SuggestionProvider makeReturn373(Supplier supplier) {
        return (_p0, _p1) -> BlockEspCommands.readValue727(supplier, _p0, _p1);
    }

    public static int readValue716(CommandContext commandContext) {
        try {
            return lmb_register_0(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue717(CommandContext commandContext) {
        try {
            return lmb_register_1(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue718(CommandContext commandContext) {
        try {
            return lmb_register_2(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static CompletableFuture readValue719(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
        try {
            return lmb_register_3(commandContext, suggestionsBuilder);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue720(CommandContext commandContext) {
        try {
            return lmb_register_4(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue721(String str, CommandContext commandContext) {
        try {
            return lmb_register_5(str, commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static List readValue722() {
        return configuredBlockNames();
    }

    public static int readValue723(CommandContext commandContext) {
        try {
            return lmb_register_6(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue724(CommandContext commandContext) {
        try {
            return lmb_register_7(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue725(CommandContext commandContext) {
        try {
            return lmb_register_8(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Style readValue726(int i, Style style) {
        return lmb_list_0(i, style);
    }

    public static CompletableFuture readValue727(Supplier supplier, CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
        try {
            return lmb_values_0(supplier, commandContext, suggestionsBuilder);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

}
