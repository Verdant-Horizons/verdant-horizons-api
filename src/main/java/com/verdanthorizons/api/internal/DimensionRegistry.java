package com.verdanthorizons.api.internal;

import com.verdanthorizons.api.DimensionLink;
import com.verdanthorizons.api.DimensionSelector;
import com.verdanthorizons.api.DimensionStyle;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * What other mods have registered through the dimension API: the styles and the map links. What a dimension gets where
 * nothing was registered is up to Explorer Map, which asks this. Registered at startup, read while the game runs, so
 * everything here is safe to use from any thread. Dimensions are given by namespace and path, as in their ids, so this
 * is plain Java. Not part of the API.
 */
public final class DimensionRegistry {

    private record Prefix(String namespace, String pathPrefix, DimensionStyle style) {}

    private static final Map<String, DimensionStyle> EXACT = new ConcurrentHashMap<>();
    // Longest prefix first, so the most specific family wins.
    private static final List<Prefix> PREFIXES = new CopyOnWriteArrayList<>();
    private static final Map<String, DimensionStyle> NAMESPACES = new ConcurrentHashMap<>();
    // What a link says in one direction: a map of `from` is used in `to`, at the player's coordinates times `factor`.
    // A link that works both ways is two of these.
    private record MapLink(DimensionSelector from, DimensionSelector to, double factor) {}

    private static final List<MapLink> LINKS = new CopyOnWriteArrayList<>();

    // The base data a mod ships for dimensions it does not own: asked last, field by field, and only for the exact id.
    private static final Map<String, DimensionStyle> DEFAULTS = new ConcurrentHashMap<>();
    // Whether a default says if maps work there: that is asked every frame, and skipped when nothing was registered.
    private static volatile boolean defaultsSayIfMapsWork;

    private DimensionRegistry() {}

    private static String key(String namespace, String path) {
        return namespace + ":" + path;
    }

    public static void register(String namespace, String path, DimensionStyle style) {
        EXACT.put(key(namespace, path), style);
    }

    public static synchronized void registerPrefix(String namespace, String pathPrefix, DimensionStyle style) {
        PREFIXES.removeIf(p -> p.namespace().equals(namespace) && p.pathPrefix().equals(pathPrefix));
        PREFIXES.add(new Prefix(namespace, pathPrefix, style));
        PREFIXES.sort(Comparator.comparingInt((Prefix p) -> p.pathPrefix().length()).reversed());
    }

    public static void registerNamespace(String namespace, DimensionStyle style) {
        NAMESPACES.put(namespace, style);
    }

    public static synchronized void registerDefault(String namespace, String path, DimensionStyle style) {
        DEFAULTS.put(key(namespace, path), style);
        defaultsSayIfMapsWork = DEFAULTS.values().stream().anyMatch(s -> s.mapsEnabled() != null);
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

    public static synchronized boolean unregisterDefault(String namespace, String path) {
        boolean removed = DEFAULTS.remove(key(namespace, path)) != null;
        defaultsSayIfMapsWork = DEFAULTS.values().stream().anyMatch(s -> s.mapsEnabled() != null);
        return removed;
    }

    /**
     * The style registered for the dimension: an exact registration, else the longest matching prefix, else one for the
     * whole namespace, else null.
     */
    public static DimensionStyle find(String namespace, String path) {
        DimensionStyle exact = EXACT.get(key(namespace, path));
        if (exact != null) return exact;
        for (Prefix prefix : PREFIXES) {
            if (prefix.namespace().equals(namespace) && path.startsWith(prefix.pathPrefix())) return prefix.style();
        }
        return NAMESPACES.get(namespace);
    }

    /**
     * The default registered for exactly this dimension, or null. What a registration leaves open is taken from here.
     */
    public static DimensionStyle findDefault(String namespace, String path) {
        return DEFAULTS.get(key(namespace, path));
    }

    /**
     * Whether anything was registered that can change what is asked about every frame, so that it can skip the lookup
     * when not. Defaults count only where one says whether maps work.
     */
    public static boolean hasRegistrations() {
        return !EXACT.isEmpty() || !PREFIXES.isEmpty() || !NAMESPACES.isEmpty() || defaultsSayIfMapsWork;
    }

    // ---- Links

    /**
     * Makes the link work. Linking the same dimensions in the same direction again replaces the earlier link, which is
     * how its scale is changed.
     */
    public static synchronized void link(DimensionLink link) {
        add(new MapLink(link.from(), link.to(), link.scale()));
        if (link.bothWays()) add(new MapLink(link.to(), link.from(), 1.0 / link.scale()));
    }

    private static void add(MapLink link) {
        LINKS.removeIf(existing -> existing.from().equals(link.from()) && existing.to().equals(link.to()));
        LINKS.add(link);
    }

    /** Ends what the link made, whatever scale it had was. Whether there was something to end. */
    public static synchronized boolean unlink(DimensionLink link) {
        boolean removed = LINKS.removeIf(l -> l.from().equals(link.from()) && l.to().equals(link.to()));
        if (link.bothWays()) {
            removed |= LINKS.removeIf(l -> l.from().equals(link.to()) && l.to().equals(link.from()));
        }
        return removed;
    }

    public static boolean hasLinks() {
        return !LINKS.isEmpty();
    }

    /**
     * How many blocks of the map's coordinates one block of the player's is, for a map made in one dimension used by a
     * player in another; or 0 if the maps of the first are not used in the second. Of several links that match, the
     * one with the narrowest selectors counts, and of equals the one made last. Does not know whether the two are the
     * same dimension, where it is 1.
     */
    public static double mapScale(String mapNamespace, String mapPath, String playerNamespace, String playerPath) {
        MapLink best = null;
        long bestSpecificity = -1;
        for (MapLink link : LINKS) {
            if (!link.from().matches(mapNamespace, mapPath) || !link.to().matches(playerNamespace, playerPath)) continue;
            long specificity = (long) link.from().specificity() + link.to().specificity();
            if (specificity >= bestSpecificity) {
                best = link;
                bestSpecificity = specificity;
            }
        }
        return best == null ? 0.0 : best.factor();
    }
}
