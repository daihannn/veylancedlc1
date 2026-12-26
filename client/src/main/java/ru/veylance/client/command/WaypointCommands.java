package ru.veylance.client.command;
import ru.veylance.client.util.ClientChatMessages;
import ru.veylance.client.util.ClientCommandManager;
import ru.veylance.client.util.WaypointManager;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import ru.veylance.client.util.Exceptions;

public final class WaypointCommands {
    private WaypointCommands() {
    }

    public static void register(CommandDispatcher dispatcher) {
        LiteralArgumentBuilder wayRoot = (LiteralArgumentBuilder)literal("way").executes(((Command)((_p0) -> WaypointCommands.readValue875(_p0))));
        wayRoot.then(literal("list").executes(((Command)((_p0) -> WaypointCommands.readValue876(_p0)))));
        wayRoot.then(
            ((LiteralArgumentBuilder)literal("add").executes(((Command)((_p0) -> WaypointCommands.readValue877(_p0))))).then(greedyArgument("spec").executes(((Command)((_p0) -> WaypointCommands.readValue878(_p0)))))
        );

        for (String alias : List.of("remove", "del", "delete")) {
            wayRoot.then(literal(alias).then(greedyArgument("name").suggests(values(((Supplier)(() -> WaypointCommands.readValue879())))).executes(((Command)((_p0) -> WaypointCommands.readValue880(_p0))))));
        }

        wayRoot.then(literal("clear").executes(((Command)((_p0) -> WaypointCommands.readValue881(_p0)))));
        dispatcher.register(wayRoot);
        LiteralArgumentBuilder gpsRoot = (LiteralArgumentBuilder)literal("gps").executes(((Command)((_p0) -> WaypointCommands.readValue882(_p0))));
        gpsRoot.then(greedyArgument("target").suggests(values(((Supplier)(() -> WaypointCommands.readValue883())))).executes(((Command)((_p0) -> WaypointCommands.readValue884(_p0)))));
        dispatcher.register(gpsRoot);
    }

    public static void help() {
        ClientChatMessages.usage(".way", "add <имя> [x y z] · remove <имя> · list · clear", "метки в мире");
        ClientChatMessages.usage(".gps", "<x> <z> · <x> <y> <z> · <метка> · off", "стрелка-навигатор сверху");
    }

    private static int add(String specification) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && WaypointManager.currentServer() != null) {
            String[] tokens = specification.strip().split("\\s+");
            int[] origin = new int[]{player.getBlockX(), player.getBlockY(), player.getBlockZ()};
            int[] targetCoordinates = (int[])origin.clone();
            int nameTokenCount = tokens.length;
            int[] xyz = tokens.length >= 4 ? coordinates(tail(tokens, 3), origin) : null;
            int[] xz = xyz == null && tokens.length >= 3 ? coordinates(tail(tokens, 2), origin) : null;
            if (xyz != null) {
                targetCoordinates = xyz;
                nameTokenCount -= 3;
            } else if (xz != null) {
                targetCoordinates = xz;
                nameTokenCount -= 2;
            }

            String name = unquote(String.join(" ", Arrays.copyOf(tokens, nameTokenCount)));
            if (!WaypointManager.isValidName(name)) {
                return error("Имя метки: 1–32 символов.");
            }

            if (!WaypointManager.areValidCoordinates(targetCoordinates[0], targetCoordinates[1], targetCoordinates[2])) {
                return error("Координаты вне мира.");
            }

            boolean replaced = WaypointManager.INSTANCE.add(name, targetCoordinates[0], targetCoordinates[1], targetCoordinates[2]);
            return reply(
                "Метка "
                    + name
                    + (replaced ? " перенесена" : " поставлена")
                    + ": "
                    + targetCoordinates[0]
                    + " "
                    + targetCoordinates[1]
                    + " "
                    + targetCoordinates[2]
                    + "  ·  .gps "
                    + name
            );
        } else {
            return error("Метки ставятся только в мире.");
        }
    }

    private static int list() {
        List points = WaypointManager.INSTANCE.serverPoints();
        if (points.isEmpty()) {
            reply("Меток на этом сервере нет.");
        } else {
            ClientChatMessages.sendDetail("Метки (" + points.size() + ")", "нажми, чтобы включить GPS");
            String dimension = WaypointManager.currentDimension();

            for (WaypointManager.Point point : (Iterable<WaypointManager.Point>)(Object)(points)) {
                String description = point.x() + " " + point.y() + " " + point.z() + (point.dim().equals(dimension) ? "" : "  ·  " + shortDim(point.dim()));
                ClientChatMessages.usage(".gps " + point.name(), "", description);
            }
        }

        help();
        return 1;
    }

    private static int gps(String input) {
        String target = input.strip();
        String lowerTarget = target.toLowerCase(Locale.ROOT);
        if (List.of("off", "stop", "clear", "выкл").contains(lowerTarget)) {
            boolean wasActive = WaypointManager.INSTANCE.gps() != null;
            WaypointManager.INSTANCE.clearGps();
            return reply(wasActive ? "GPS выключен." : "GPS и так выключен.");
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && WaypointManager.currentServer() != null) {
            String[] tokens = target.split("\\s+");
            int[] origin = new int[]{player.getBlockX(), player.getBlockY(), player.getBlockZ()};
            int[] targetCoordinates = tokens.length != 3 && tokens.length != 2 ? null : coordinates(tokens, origin);
            WaypointManager.Point destination;
            if (targetCoordinates != null) {
                if (!WaypointManager.areValidCoordinates(targetCoordinates[0], targetCoordinates[1], targetCoordinates[2])) {
                    return error("Координаты вне мира.");
                }

                boolean includesY = tokens.length == 3;
                String coordinateLabel = includesY
                    ? targetCoordinates[0] + " " + targetCoordinates[1] + " " + targetCoordinates[2]
                    : targetCoordinates[0] + " " + targetCoordinates[2];
                destination = new WaypointManager.Point(
                    coordinateLabel,
                    targetCoordinates[0],
                    includesY ? targetCoordinates[1] : origin[1],
                    targetCoordinates[2],
                    includesY,
                    WaypointManager.currentServer(),
                    WaypointManager.currentDimension()
                );
            } else {
                destination = WaypointManager.INSTANCE.find(unquote(target));
                if (destination == null) {
                    return error("Метки " + target + " нет. Список: .way list");
                }
            }

            WaypointManager.INSTANCE.setGps(destination);
            return reply(
                "GPS: "
                    + destination.name()
                    + (destination.dim().equals(WaypointManager.currentDimension()) ? "" : "  ·  в измерении " + shortDim(destination.dim()))
                    + "  ·  .gps off — выключить"
            );
        } else {
            return error("GPS работает только в мире.");
        }
    }

    private static int gpsStatus() {
        WaypointManager.Point destination = WaypointManager.INSTANCE.gps();
        reply(destination == null ? "GPS выключен." : "GPS ведёт к " + destination.name() + ".");
        help();
        return 1;
    }

    public static int[] coordinates(String[] tokens, int[] origin) {
        if (tokens.length == 3) {
            Integer parsedX = coordinate(tokens[0], origin[0]);
            Integer parsedY = coordinate(tokens[1], origin[1]);
            Integer parsedZ = coordinate(tokens[2], origin[2]);
            return parsedX != null && parsedY != null && parsedZ != null ? new int[]{parsedX, parsedY, parsedZ} : null;
        }

        if (tokens.length != 2) {
            return null;
        }

        Integer parsedFlatX = coordinate(tokens[0], origin[0]);
        Integer parsedFlatZ = coordinate(tokens[1], origin[2]);
        return parsedFlatX != null && parsedFlatZ != null ? new int[]{parsedFlatX, origin[1], parsedFlatZ} : null;
    }

    public static Integer coordinate(String token, int origin) {
        try {
            try {
                if (token.startsWith("~")) {
                    long relativeOffset = token.length() == 1 ? 0L : Long.parseLong(token.substring(1));
                    long absoluteValue = origin + relativeOffset;
                    return absoluteValue >= -2147483648L && absoluteValue <= 2147483647L ? (int)absoluteValue : null;
                } else {
                    return Integer.parseInt(token);
                }
            } catch (NumberFormatException failure) {
                return null;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static String[] tail(String[] tokens, int count) {
        return Arrays.copyOfRange(tokens, tokens.length - count, tokens.length);
    }

    private static String unquote(String input) {
        String stripped = input.strip();
        return stripped.length() >= 2 && stripped.startsWith("\"") && stripped.endsWith("\"") ? stripped.substring(1, stripped.length() - 1).strip() : stripped;
    }

    public static String shortDim(String dimension) {
        return switch (dimension) {
            case "minecraft:overworld" -> "Верхний мир";
            case "minecraft:the_nether" -> "Ад";
            case "minecraft:the_end" -> "Энд";
            default -> dimension;
        };
    }

    private static List waypointNames() {
        return WaypointManager.INSTANCE.serverPoints().stream().map(((Function)((_p0) -> ((WaypointManager.Point)_p0).name()))).toList();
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
        return makeReturn457(supplier);
    }

    private static CompletableFuture lmb_values_0(Supplier supplier, CommandContext context, SuggestionsBuilder builder) throws CommandSyntaxException {
        String prefix = builder.getRemainingLowerCase();

        for (String candidate : (Iterable<String>)(Object)((Collection)supplier.get())) {
            if (candidate.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                builder.suggest(candidate);
            }
        }

        return builder.buildFuture();
    }

    private static int lmb_register_8(CommandContext context) throws CommandSyntaxException {
        return gps(StringArgumentType.getString(context, "target"));
    }

    private static Collection lmb_register_7() {
        ArrayList suggestions = new ArrayList(waypointNames());
        suggestions.add("off");
        return suggestions;
    }

    private static int lmb_register_6(CommandContext context) throws CommandSyntaxException {
        return gpsStatus();
    }

    private static int lmb_register_5(CommandContext context) throws CommandSyntaxException {
        int removedCount = WaypointManager.INSTANCE.clearServer();
        return reply(removedCount == 0 ? "Меток на этом сервере нет." : "Удалено меток: " + removedCount + ".");
    }

    private static int lmb_register_4(CommandContext context) throws CommandSyntaxException {
        String name = StringArgumentType.getString(context, "name").strip();
        return reply(WaypointManager.INSTANCE.remove(name) ? "Метка " + name + " удалена." : "Метки " + name + " нет.");
    }

    private static int lmb_register_3(CommandContext context) throws CommandSyntaxException {
        return add(StringArgumentType.getString(context, "spec"));
    }

    private static int lmb_register_2(CommandContext context) throws CommandSyntaxException {
        ClientChatMessages.usage(".way add", "<имя> [x y z | x z]", "метка здесь или по координатам");
        return 1;
    }

    private static int lmb_register_1(CommandContext context) throws CommandSyntaxException {
        return list();
    }

    private static int lmb_register_0(CommandContext context) throws CommandSyntaxException {
        return list();
    }

    public static SuggestionProvider makeReturn457(Supplier supplier) {
        return (_p0, _p1) -> WaypointCommands.readValue885(supplier, _p0, _p1);
    }

    public static int readValue875(CommandContext commandContext) {
        try {
            return lmb_register_0(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue876(CommandContext commandContext) {
        try {
            return lmb_register_1(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue877(CommandContext commandContext) {
        try {
            return lmb_register_2(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue878(CommandContext commandContext) {
        try {
            return lmb_register_3(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static List readValue879() {
        return waypointNames();
    }

    public static int readValue880(CommandContext commandContext) {
        try {
            return lmb_register_4(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue881(CommandContext commandContext) {
        try {
            return lmb_register_5(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue882(CommandContext commandContext) {
        try {
            return lmb_register_6(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Collection readValue883() {
        return lmb_register_7();
    }

    public static int readValue884(CommandContext commandContext) {
        try {
            return lmb_register_8(commandContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static CompletableFuture readValue885(Supplier supplier, CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
        try {
            return lmb_values_0(supplier, commandContext, suggestionsBuilder);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

}
