package com.verdanthorizons.api.internal;

import net.minecraft.resources.Identifier;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * The waypoint icons other mods registered through the API, in the order they were registered. Explorer Map's own
 * icons are not here: it keeps those itself, and asks this for the rest. Not part of the API.
 */
public final class WaypointIcons {

    private static final Map<String, Identifier> ICONS = new LinkedHashMap<>();

    private WaypointIcons() {}

    public static void register(String iconId, Identifier texture) {
        ICONS.put(iconId, texture);
    }

    /** The texture registered for the icon id, or null. */
    public static Identifier get(String iconId) {
        return ICONS.get(iconId);
    }

    public static boolean contains(String iconId) {
        return ICONS.containsKey(iconId);
    }

    /** The registered icon ids, in registration order. */
    public static Set<String> ids() {
        return new LinkedHashSet<>(ICONS.keySet());
    }
}
