package ru.veylance.client.util;

import java.util.List;

public record WardenRouteConfig(
    List<Integer> anarchies,
    int anarchy,
    int supply_anarchy,
    int storage_anarchy,
    String storage_clan_home,
    String warden_home,
    String supply_container,
    String loot_container
) {
    public WardenRouteConfig with_anarchy(int i) {
        return (WardenRouteConfig)with_anarchyImpl(this, i);
    }

    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText134((WardenRouteConfig)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum207((WardenRouteConfig)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public List<Integer> anarchies() {
        return (List<Integer>)anarchiesImpl(this);
    }

    public int anarchy() {
        return anarchyImpl(this);
    }

    public int supply_anarchy() {
        return supply_anarchyImpl(this);
    }

    public int storage_anarchy() {
        return storage_anarchyImpl(this);
    }

    public String storage_clan_home() {
        return (String)storage_clan_homeImpl(this);
    }

    public String warden_home() {
        return (String)warden_homeImpl(this);
    }

    public String supply_container() {
        return (String)supply_containerImpl(this);
    }

    public String loot_container() {
        return (String)loot_containerImpl(this);
    }

    private static String buildText134(WardenRouteConfig wardenRouteConfig) {
        return RecordSupport.toString(
            wardenRouteConfig,
            WardenRouteConfig.class,
            "anarchies;anarchy;supply_anarchy;storage_anarchy;storage_clan_home;warden_home;supply_container;loot_container",
            "1:anarchies\n1:anarchy\n1:supply_anarchy\n1:storage_anarchy\n1:storage_clan_home\n1:warden_home\n1:supply_container\n1:loot_container"
        );
    }

    private static int calcNum207(WardenRouteConfig wardenRouteConfig) {
        return RecordSupport.hashCode(
            wardenRouteConfig,
            WardenRouteConfig.class,
            "anarchies;anarchy;supply_anarchy;storage_anarchy;storage_clan_home;warden_home;supply_container;loot_container",
            "1:anarchies\n1:anarchy\n1:supply_anarchy\n1:storage_anarchy\n1:storage_clan_home\n1:warden_home\n1:supply_container\n1:loot_container"
        );
    }

    private static boolean evalCheck469(WardenRouteConfig wardenRouteConfig, Object obj) {
        return RecordSupport.equals(
            wardenRouteConfig,
            obj,
            WardenRouteConfig.class,
            "anarchies;anarchy;supply_anarchy;storage_anarchy;storage_clan_home;warden_home;supply_container;loot_container",
            "1:anarchies\n1:anarchy\n1:supply_anarchy\n1:storage_anarchy\n1:storage_clan_home\n1:warden_home\n1:supply_container\n1:loot_container"
        );
    }

    public static Object anarchiesImpl(Object instance) {
        return ((WardenRouteConfig)instance).anarchies;
    }

    public static int anarchyImpl(Object instance) {
        return ((WardenRouteConfig)instance).anarchy;
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck469((WardenRouteConfig)instance, obj);
    }

    public static Object loot_containerImpl(Object instance) {
        return ((WardenRouteConfig)instance).loot_container;
    }

    public static int storage_anarchyImpl(Object instance) {
        return ((WardenRouteConfig)instance).storage_anarchy;
    }

    public static Object storage_clan_homeImpl(Object instance) {
        return ((WardenRouteConfig)instance).storage_clan_home;
    }

    public static int supply_anarchyImpl(Object instance) {
        return ((WardenRouteConfig)instance).supply_anarchy;
    }

    public static Object supply_containerImpl(Object instance) {
        return ((WardenRouteConfig)instance).supply_container;
    }

    public static Object warden_homeImpl(Object instance) {
        return ((WardenRouteConfig)instance).warden_home;
    }

    public static Object with_anarchyImpl(Object instance, int i) {
        int anarchy = ((WardenRouteConfig)instance).anarchy;
        if (i == anarchy) {
            return instance;
        }

        List anarchies = ((WardenRouteConfig)instance).anarchies;
        String storage_clan_home = ((WardenRouteConfig)instance).storage_clan_home;
        String warden_home = ((WardenRouteConfig)instance).warden_home;
        String supply_container = ((WardenRouteConfig)instance).supply_container;
        String loot_container = ((WardenRouteConfig)instance).loot_container;
        return new WardenRouteConfig(anarchies, i, i, i, storage_clan_home, warden_home, supply_container, loot_container);
    }
}
