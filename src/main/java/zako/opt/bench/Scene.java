package zako.opt.bench;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Predicate;
import lombok.Generated;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import ru.veylance.client.util.RecordSupport;

public final class Scene {
    private static final String ARMOUR = "equipment:{head:{id:\"diamond_helmet\",count:1},chest:{id:\"diamond_chestplate\",count:1},legs:{id:\"diamond_leggings\",count:1},feet:{id:\"diamond_boots\",count:1},mainhand:{id:\"diamond_sword\",count:1}}";
    public static final int Y = 250;
    public static final int LEVELS = 60;
    private static final int ROWS = 10;
    private static final int STOREY = 4;
    public static final boolean MANNEQUIN = BuiltInRegistries.ENTITY_TYPE.keySet().stream().anyMatch(((Predicate)((_p0) -> Scene.lmb_static_0((Identifier)_p0))));
    private static final String[] KINDS = new String[]{"zombie", "skeleton", "husk", "stray", "piglin", "vindicator"};
    private static final String[] ITEMS = new String[]{
        "diamond",
        "iron_ingot",
        "gold_ingot",
        "emerald",
        "cobblestone",
        "oak_log",
        "redstone",
        "bone",
        "arrow",
        "rotten_flesh",
        "diamond_sword",
        "golden_apple",
        "ender_pearl",
        "torch",
        "oak_planks",
        "glass",
        "string",
        "gunpowder",
        "apple",
        "bread"
    };
    private static final String[] BLOCKS = new String[]{
        "chest[type=left,facing=north]", "chest[type=right,facing=north]", "oak_sign[rotation=8]", "campfire[lit=true]", "player_head", "white_banner"
    };
    public static final Scene.View OVERVIEW = new Scene.View("overview", 60, 290, -25, 0, 40);
    public static final Scene.View LOD = new Scene.View("lod", -1, 252, -6, 0, 8);
    public static final Scene.View ITEMS_CLOSE = new Scene.View("items_close", 48, 252, 1, 0, 45);
    public static final Scene.View SPAWNERS = new Scene.View("spawners", 232, 253, -6, 0, 15);
    public static final Scene.View FOREST = new Scene.View("forest", 32, 266, -40, 180, 25);
    public static Scene.View terrain = new Scene.View("terrain", 60, 190, -40, 180, 10);
    public static final int SPAWNER_STRIPS = 15;
    public static final int FOREST_X0 = -10;
    public static final int FOREST_Z0 = -130;
    public static final int FOREST_X1 = 74;
    public static final int FOREST_Z1 = -46;
    public static final String RULER = "zakoopt_ruler";
    public static final String PILE = "zakoopt_pile";

    public static void terrainAt(int x, int y, int z) {
        terrain = new Scene.View("terrain", x, y + 40, z, 180, 10);
    }

    public static List<Scene.View> views() {
        return List.of(
            terrain,
            FOREST,
            new Scene.View("crowd", 14, 266, -10, 0, 35),
            new Scene.View("items", 48, 266, -10, 0, 35),
            new Scene.View("blocks", 76, 266, -10, 0, 35),
            new Scene.View("pistons", 123, 266, -10, 0, 35),
            new Scene.View("holograms", 104, 266, -10, 0, 30),
            OVERVIEW
        );
    }

    public static List<String> base() {
        List<String> c = new ArrayList<>();

        for (String rule : List.of(
            "doDaylightCycle false",
            "advance_time false",
            "doWeatherCycle false",
            "advance_weather false",
            "doMobSpawning false",
            "spawn_mobs false",
            "randomTickSpeed 0",
            "random_tick_speed 0",
            "commandBlockOutput false",
            "command_block_output false"
        )) {
            c.add("gamerule " + rule);
        }

        c.add("time set 6000");
        c.add("weather clear");
        c.add("gamemode creative @a");
        c.add(f("fill -4 %d -8 130 %d 4 minecraft:smooth_stone", 249, 249));
        c.add("scoreboard objectives add zakoopt_t dummy");
        c.add("scoreboard players set #4 zakoopt_t 4");
        c.addAll(zone(OVERVIEW));
        c.add(
            f(
                "setblock 130 %d -6 minecraft:repeating_command_block[facing=up]{auto:1b,Command:\"execute store result score #p zakoopt_t run time query gametime\"}",
                244
            )
        );
        c.add(
            f(
                "setblock 130 %d -6 minecraft:chain_command_block[facing=up]{auto:1b,Command:\"scoreboard players operation #p zakoopt_t %%= #4 zakoopt_t\"}",
                245
            )
        );

        for (int ix = 0; ix < 3; ix++) {
            c.add(f("bossbar add zakoopt:b%d %s", ix, text("Boss " + ix)));
            c.add(f("bossbar set zakoopt:b%d value %d", ix, 30 + ix * 25));
            c.add(f("bossbar set zakoopt:b%d players @a", ix));
        }

        c.add("scoreboard objectives add zakoopt dummy " + text("ZakoOpt"));
        c.add("scoreboard objectives setdisplay sidebar zakoopt");

        for (int ix = 0; ix < 15; ix++) {
            c.add(f("scoreboard players set line%d zakoopt %d", ix, ix * 7));
        }

        for (int ix = 0; ix < 20; ix++) {
            c.add("tellraw @a " + text("Chat line " + ix + ": ZakoOpt benchmark scene"));
        }

        return c;
    }

    public static List<String> ruler(String blocksLabel) {
        List<String> c = new ArrayList<>();
        c.add(f("fill -11 %d -2 -5 %d 60 minecraft:smooth_stone", 249, 249));

        for (int d = 8; d <= 64; d += 4) {
            int z = LOD.z() + d;
            c.add(
                f(
                    "summon minecraft:zombie -7 %d %d {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"%s\"],Rotation:[180f,0f],%s}",
                    250,
                    z,
                    "zakoopt_ruler",
                    "equipment:{head:{id:\"diamond_helmet\",count:1},chest:{id:\"diamond_chestplate\",count:1},legs:{id:\"diamond_leggings\",count:1},feet:{id:\"diamond_boots\",count:1},mainhand:{id:\"diamond_sword\",count:1}}"
                )
            );
            c.add(
                f(
                    "summon minecraft:%s -9 %d %d {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"%s\"],Rotation:[180f,0f],%s}",
                    MANNEQUIN ? "mannequin" : "skeleton",
                    250,
                    z,
                    "zakoopt_ruler",
                    "equipment:{head:{id:\"diamond_helmet\",count:1},chest:{id:\"diamond_chestplate\",count:1},legs:{id:\"diamond_leggings\",count:1},feet:{id:\"diamond_boots\",count:1},mainhand:{id:\"diamond_sword\",count:1}}"
                )
            );
            if (d % 8 == 0) {
                c.add(
                    f(
                        "summon minecraft:text_display -8 %d.6 %d {billboard:\"center\",alignment:\"center\",Tags:[\"%s\"],text:%s}",
                        252,
                        z,
                        "zakoopt_ruler",
                        nbtText(blocksLabel.formatted(d))
                    )
                );
            }
        }

        return c;
    }

    public static List<String> spawnerLabels(String blocksLabel) {
        List<String> c = new ArrayList<>();
        c.add(f("fill 216 %d -8 248 %d 64 minecraft:smooth_stone", 249, 249));

        for (int d = 8; d <= 64; d += 8) {
            c.add(
                f(
                    "summon minecraft:text_display 218 %d.6 %d {billboard:\"center\",alignment:\"center\",Tags:[\"%s\"],text:%s}",
                    251,
                    SPAWNERS.z() + d,
                    "zakoopt_ruler",
                    nbtText(blocksLabel.formatted(d))
                )
            );
        }

        return c;
    }

    public static List<String> spawnerStrip(int strip) {
        int z = SPAWNERS.z() + 8 + strip * 4;
        return List.of(
            f(
                "fill 220 %d %d 244 %d %d minecraft:spawner{SpawnData:{entity:{id:\"minecraft:%s\"}},Delay:32767s,MinSpawnDelay:32767s,MaxSpawnDelay:32767s,RequiredPlayerRange:128s}",
                250,
                z,
                250,
                z + 3,
                KINDS[strip % KINDS.length]
            )
        );
    }

    public static List<String> clearSpawnerField() {
        return List.of(f("fill 220 %d %d 244 %d %d minecraft:air", 250, SPAWNERS.z() + 8, 250, SPAWNERS.z() + 8 + 60));
    }

    public static List<String> zone(Scene.View view) {
        boolean all = view == OVERVIEW;
        return List.of(
            f("scoreboard players set #pistons zakoopt_t %d", !all && !view.key().equals("pistons") ? 0 : 1),
            f("scoreboard players set #particles zakoopt_t %d", !all && !view.key().equals("holograms") ? 0 : 1)
        );
    }

    public static List<String> forestLoaded(boolean loaded) {
        return List.of(f("forceload %s %d %d %d %d", loaded ? "add" : "remove", -10, -130, 74, -46));
    }

    public static List<String> forest() {
        Random random = new Random(42L);
        List<String> c = new ArrayList<>();
        c.add(f("fill %d %d %d %d %d %d minecraft:grass_block", -10, 249, -130, 74, 249, -46));

        for (int x = -8; x <= 72; x += 5) {
            for (int z = -128; z <= -50; z += 5) {
                c.add(f("place feature minecraft:%s %d %d %d", random.nextInt(4) == 0 ? "oak" : "dark_oak", x + random.nextInt(3), 250, z + random.nextInt(3)));
            }
        }

        return c;
    }

    public static List<String> pile(int batch) {
        Random random = new Random(1000 + batch);
        List<String> c = new ArrayList<>();

        for (int i = 0; i < 200; i++) {
            c.add(
                f(
                    "summon minecraft:item %.2f %.1f %.2f {Item:{id:\"%s\",count:64},PickupDelay:32767,Age:-32768,Tags:[\"%s\"]}",
                    ITEMS_CLOSE.x() - 8 + random.nextDouble() * 16.0,
                    250.2,
                    ITEMS_CLOSE.z() + 5 + random.nextDouble() * 8.0,
                    ITEMS[random.nextInt(ITEMS.length)],
                    "zakoopt_pile"
                )
            );
        }

        return c;
    }

    public static List<String> level(int lv) {
        Random random = new Random(lv);
        List<String> c = new ArrayList<>();
        int st = lv / 10;
        int z = 5 + lv % 10 * 3;
        int y = 250 + st * 4;
        c.add(f("fill -4 %d %d 130 %d %d minecraft:%s", y - 1, z, y - 1, z + 2, st == 0 ? "smooth_stone" : "glass"));

        for (int i = 0; i < 28; i++) {
            int n = lv * 28 + i;
            String name = n % 3 == 0 ? f(",CustomName:%s,CustomNameVisible:1b", nbtText("Mob_" + n)) : "";
            c.add(
                f(
                    "summon minecraft:%s %.1f %d %.1f {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[%df,0f]%s,%s}",
                    MANNEQUIN && i % 4 == 3 ? "mannequin" : KINDS[(i % 14 + lv) % 6],
                    i % 14 * 2.2 + i / 14 * 1.1,
                    y,
                    z + 0.7 + i / 14 * 1.5,
                    random.nextInt(360),
                    name,
                    "equipment:{head:{id:\"diamond_helmet\",count:1},chest:{id:\"diamond_chestplate\",count:1},legs:{id:\"diamond_leggings\",count:1},feet:{id:\"diamond_boots\",count:1},mainhand:{id:\"diamond_sword\",count:1}}"
                )
            );
        }

        for (int i = 0; i < 60; i++) {
            c.add(
                f(
                    "summon minecraft:item %.2f %.1f %.2f {Item:{id:\"%s\",count:%d},PickupDelay:32767,Age:-32768}",
                    36.0 + random.nextDouble() * 24.0,
                    y + 0.2,
                    z + random.nextDouble() * 3.0,
                    ITEMS[random.nextInt(ITEMS.length)],
                    1 + random.nextInt(64)
                )
            );
        }

        for (int i = 0; i < 24; i++) {
            String b = BLOCKS[i % 6];

            String nbt = switch (b) {
                case "oak_sign[rotation=8]" -> f(
                    "{front_text:{messages:[%s,%s,%s,%s]}}", nbtText("Sign " + lv + "." + i), nbtText("ZakoOpt"), nbtText("benchmark"), nbtText("line 4")
                );
                case "player_head" -> "{profile:{name:\"Notch\"}}";
                default -> "";
            };
            c.add(f("setblock %d %d %d minecraft:%s%s", 64 + i % 12 * 2, y, z + i / 12 * 2, b, nbt));
        }

        for (int i = 0; i < 4; i++) {
            c.add(
                f(
                    "setblock %d %d %d minecraft:spawner{SpawnData:{entity:{id:\"minecraft:%s\"}},Delay:32767s,MinSpawnDelay:32767s,MaxSpawnDelay:32767s,RequiredPlayerRange:128s}",
                    88 + i * 2,
                    y,
                    z + 1,
                    KINDS[(lv + i) % 6]
                )
            );
        }

        for (int i = 0; i < 6; i++) {
            c.add(f("setblock %d %d %d minecraft:air", 118 + i * 2, y - 1, z + 1));
            c.add(f("setblock %d %d %d minecraft:piston[facing=up]", 118 + i * 2, y, z + 1));
            c.add(f("setblock %d %d %d minecraft:stone", 118 + i * 2, y + 1, z + 1));
        }

        c.add(
            f(
                "setblock 120 %d %d minecraft:repeating_command_block{auto:1b,Command:\"execute if score #pistons zakoopt_t matches 1 if score #p zakoopt_t matches 0..1 run fill 118 %d %d 128 %d %d minecraft:redstone_block replace minecraft:air\"}",
                248 - st,
                z + 1,
                y - 1,
                z + 1,
                y - 1,
                z + 1
            )
        );
        c.add(
            f(
                "setblock 124 %d %d minecraft:repeating_command_block{auto:1b,Command:\"execute if score #p zakoopt_t matches 2..3 run fill 118 %d %d 128 %d %d minecraft:air replace minecraft:redstone_block\"}",
                248 - st,
                z + 1,
                y - 1,
                z + 1,
                y - 1,
                z + 1
            )
        );

        for (int i = 0; i < 6; i++) {
            c.add(
                f(
                    "summon minecraft:text_display %d %.1f %d {billboard:\"center\",alignment:\"center\",text:%s}",
                    94 + i * 4,
                    y + 2.5,
                    z + 1,
                    nbtText("Hologram " + lv + "." + i + "\nZakoOpt benchmark\nline three")
                )
            );
        }

        if (lv % 2 == 0) {
            c.add(
                f(
                    "setblock 104 %d %d minecraft:repeating_command_block{auto:1b,Command:\"execute if score #particles zakoopt_t matches 1 run particle minecraft:end_rod 104 %d %d 6 1 1 0.02 15\"}",
                    248 - st,
                    z + 1,
                    y + 3,
                    z + 1
                )
            );
            c.add(
                f(
                    "setblock 112 %d %d minecraft:repeating_command_block{auto:1b,Command:\"execute if score #particles zakoopt_t matches 1 run particle minecraft:flame 112 %d %d 4 0.5 1 0.01 10\"}",
                    248 - st,
                    z + 1,
                    y + 1,
                    z + 1
                )
            );
        }

        return c;
    }

    private static String f(String format, Object... args) {
        return String.format(Locale.ROOT, format, args);
    }

    public static String text(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }

    private static String nbtText(String s) {
        return text(s);
    }

    @Generated
    private Scene() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static boolean lmb_static_0(Identifier id) {
        return id.getPath().equals("mannequin");
    }

    public record View(String key, int x, int y, int z, int yaw, int pitch) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, Scene.View.class, "key;x;y;z;yaw;pitch", "1:key\n1:x\n1:y\n1:z\n1:yaw\n1:pitch");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, Scene.View.class, "key;x;y;z;yaw;pitch", "1:key\n1:x\n1:y\n1:z\n1:yaw\n1:pitch");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, Scene.View.class, "key;x;y;z;yaw;pitch", "1:key\n1:x\n1:y\n1:z\n1:yaw\n1:pitch");
        }
    }
}
