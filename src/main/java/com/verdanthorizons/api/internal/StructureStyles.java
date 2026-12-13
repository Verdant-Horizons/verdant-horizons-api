package com.verdanthorizons.api.internal;

import com.verdanthorizons.api.StructureStyle;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * What other mods have registered through the structure API. Registered at startup, read while the game runs, so
 * everything here is safe to use from any thread. Plain Java, so it is unit tested.
 */
public final class StructureStyles {

    private record Prefix(String namespace, String pathPrefix, StructureStyle style) {}

    private static final Map<String, StructureStyle> EXACT = new ConcurrentHashMap<>();
    // Longest prefix first, so the most specific family wins.
    private static final List<Prefix> PREFIXES = new CopyOnWriteArrayList<>();
    private static final Map<String, StructureStyle> NAMESPACES = new ConcurrentHashMap<>();
    private static final Map<String, StructureRef> DECORATIONS = new ConcurrentHashMap<>();
    private static final Set<String> TYPES = ConcurrentHashMap.newKeySet();

    private StructureStyles() {}

    private static String key(String namespace, String path) {
        return namespace + ":" + path;
    }

    public static void register(String namespace, String path, StructureStyle style) {
        EXACT.put(key(namespace, path), style);
        rememberType(style);
    }

    public static synchronized void registerPrefix(String namespace, String pathPrefix, StructureStyle style) {
        PREFIXES.removeIf(p -> p.namespace().equals(namespace) && p.pathPrefix().equals(pathPrefix));
        PREFIXES.add(new Prefix(namespace, pathPrefix, style));
        PREFIXES.sort(Comparator.comparingInt((Prefix p) -> p.pathPrefix().length()).reversed());
        rememberType(style);
    }

    public static void registerNamespace(String namespace, StructureStyle style) {
        NAMESPACES.put(namespace, style);
        rememberType(style);
    }

    /** A type a style gives is kept for good: waypoints already stored under it keep their name. */
    static void rememberType(StructureStyle style) {
        if (style.type() != null) TYPES.add(style.type());
    }

    // ---- Removal. Each says whether there was something to remove.

    public static boolean unregister(String namespace, String path) {
        return EXACT.remove(key(namespace, path)) != null;
    }

    public static synchronized boolean unregisterPrefix(String namespace, String pathPrefix) {
        return PREFIXES.removeIf(p -> p.namespace().equals(namespace) && p.pathPrefix().equals(pathPrefix));
    }

    public static boolean unregisterNamespace(String namespace) {
        return NAMESPACES.remove(namespace) != null;
    }

    public static boolean unregisterMapDecoration(String decorationNamespace, String decorationPath) {
        return DECORATIONS.remove(key(decorationNamespace, decorationPath)) != null;
    }

    public static void registerMapDecoration(String decorationNamespace, String decorationPath, StructureRef structure) {
        DECORATIONS.put(key(decorationNamespace, decorationPath), structure);
    }

    /**
     * The style registered for the structure itself: an exact registration, else the longest matching prefix, else null.
     * What was registered for a tag or a namespace is tried after this, see the mod's {@code StructureIds}.
     */
    public static StructureStyle find(String namespace, String path) {
        StructureStyle exact = EXACT.get(key(namespace, path));
        if (exact != null) return exact;
        for (Prefix prefix : PREFIXES) {
            if (prefix.namespace().equals(namespace) && path.startsWith(prefix.pathPrefix())) return prefix.style();
        }
        return null;
    }

    /** The style registered for every structure of the namespace, or null. The last to be tried, after the tags. */
    public static StructureStyle findNamespace(String namespace) {
        return NAMESPACES.get(namespace);
    }

    /** The structure a map decoration of another mod stands for, or null if none was registered for it. */
    public static StructureRef structureForDecoration(String namespace, String path) {
        return DECORATIONS.get(key(namespace, path));
    }

    /** Whether some registered style gives structures this type, so a stored waypoint name of it is taken as is. */
    public static boolean isKnownType(String type) {
        return TYPES.contains(type);
    }

    /** For tests, which share one JVM. */
    static void clear() {
        EXACT.clear();
        PREFIXES.clear();
        NAMESPACES.clear();
        DECORATIONS.clear();
        TYPES.clear();
    }
}
