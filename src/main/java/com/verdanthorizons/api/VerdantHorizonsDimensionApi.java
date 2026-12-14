package com.verdanthorizons.api;

import com.verdanthorizons.api.internal.DimensionRegistry;
import net.minecraft.resources.Identifier;

/**
 * Lets other mods decide how their dimensions are treated by Explorer maps.
 *
 * <p>A dimension that is not registered here is named after its id and treated as the nether and the end are.
 * Registering it gives it a name of your choosing and says whether it has a surface. Call these from your mod's
 * initializer, on both the client and the dedicated server: the name is used by the minimap on the client, and the
 * surface by the server, where waypoints are created. Unlike {@link VerdantHorizonsApi} this class is safe to load on a
 * server.
 *
 * <p>When several registrations style the same dimension, the first that applies wins: its exact id, a prefix of its
 * id (the longest), and its namespace. What that leaves open is taken from a default, see {@link #registerDefault}.
 *
 * <p>A dimension is given by its own id, the one {@code /execute in} takes, and not by the id of its dimension type.
 *
 * <pre>{@code
 * // A name for the minimap, from your mod's language files.
 * VerdantHorizonsDimensionApi.register(Identifier.fromNamespaceAndPath("mymod", "aether"),
 *         DimensionStyle.of("mymod.dimension.aether"));
 *
 * // A dimension with ground under open sky: its buried structures do not get a waypoint from above.
 * VerdantHorizonsDimensionApi.register(Identifier.fromNamespaceAndPath("mymod", "skylands"),
 *         DimensionStyle.builder().label("mymod.dimension.skylands").hasSurface(true).build());
 *
 * // A family of dimensions a mod makes as it goes. The longest matching prefix wins.
 * VerdantHorizonsDimensionApi.registerPrefix("mymod", "dungeon_", DimensionStyle.builder()
 *         .label("mymod.dimension.dungeon")
 *         .build());
 *
 * // A dimension where maps make no sense: no minimap there, and nothing is discovered.
 * VerdantHorizonsDimensionApi.register(Identifier.fromNamespaceAndPath("mymod", "void_realm"),
 *         DimensionStyle.builder().mapsEnabled(false).build());
 *
 * // A dimension that looks like the overworld, so it needs no name under the minimap...
 * Identifier mirror = Identifier.fromNamespaceAndPath("mymod", "mirror_world");
 * VerdantHorizonsDimensionApi.register(mirror, DimensionStyle.builder().showLabel(false).hasSurface(true).build());
 *
 * // ...and whose land lines up with the overworld's, so a map made in either is explored in both.
 * VerdantHorizonsDimensionApi.linkMaps(Identifier.fromNamespaceAndPath("minecraft", "overworld"), mirror);
 * }</pre>
 *
 * <p>Names: the label is a translation key, which your mod adds to its own language files. How structures in a
 * dimension with a surface are told apart is described at {@link StructureVisibility#SURFACE}.
 *
 * <p>Linked maps: an Explorer map belongs to the dimension it was made in, and is only shown and explored there.
 * {@link #linkMaps} lets it be used in another dimension too. It is drawn and explored there at the player's own x
 * and z, or if the link has a scale, at those multiplied by it, as for a dimension whose blocks are worth 8 of the
 * overworld's as the nether's are. A {@link DimensionLink} can also work one way only, and join families of
 * dimensions by the start of their ids.
 *
 * <pre>{@code
 * // A nether-like dimension: overworld maps work in it with coordinates divided by 8, and nether-made ones back.
 * VerdantHorizonsDimensionApi.linkMaps(DimensionLink.twoWay(
 *         DimensionSelector.exact("minecraft", "overworld"), DimensionSelector.exact("mymod", "hell")).withScale(8));
 * }</pre>
 *
 * <p>Vanilla paints a map only in the dimension it was made in, so in the other it keeps the colors it had, and what
 * the player sees there is added to their discovery of it. Structure waypoints and banner labels still belong to the
 * map's own dimension: they are found and kept up there only.
 */
public final class VerdantHorizonsDimensionApi {

    private VerdantHorizonsDimensionApi() {}

    /** Styles one dimension. Registering the same id again replaces the earlier style. */
    public static void register(Identifier dimension, DimensionStyle style) {
        if (dimension == null) throw new IllegalArgumentException("Dimension id is required");
        validate(style);
        DimensionRegistry.register(dimension.getNamespace(), dimension.getPath(), style);
    }

    /**
     * Styles every dimension of the namespace whose path starts with the prefix, for a family of dimensions. A
     * dimension registered by its exact id wins over a prefix, and a longer prefix over a shorter one.
     */
    public static void registerPrefix(String namespace, String pathPrefix, DimensionStyle style) {
        if (namespace == null || namespace.isBlank() || pathPrefix == null || pathPrefix.isEmpty()) {
            throw new IllegalArgumentException("Namespace and path prefix are required");
        }
        validate(style);
        DimensionRegistry.registerPrefix(namespace, pathPrefix, style);
    }

    /**
     * Styles every dimension of the namespace that nothing more specific styles: the exact id and the prefixes are
     * tried first.
     */
    public static void registerNamespace(String namespace, DimensionStyle style) {
        if (namespace == null || namespace.isBlank()) throw new IllegalArgumentException("Namespace is required");
        validate(style);
        DimensionRegistry.registerNamespace(namespace, style);
    }

    /**
     * Gives a dimension base data: what it is styled with where nothing else says otherwise. It is applied field by
     * field. A style from {@link #register} (or the modpack's config) that leaves a field out gets that field from
     * here, and where there is none either, the dimension is treated as an unregistered one is.
     *
     * <p>For a mod that ships the base data for dimensions it does not own, as Explorer Map does for the vanilla ones.
     * To style a dimension of your own, use {@link #register}. A default is for an exact id only: there are no
     * prefixes or namespaces of them.
     */
    public static void registerDefault(Identifier dimension, DimensionStyle style) {
        if (dimension == null) throw new IllegalArgumentException("Dimension id is required");
        validate(style);
        DimensionRegistry.registerDefault(dimension.getNamespace(), dimension.getPath(), style);
    }

    // ---- Removal, for a mod that changes what it registered, or whose dimensions are removed. Each says whether
    // ---- there was something to remove.

    /** Removes the default registered for exactly this dimension. */
    public static boolean unregisterDefault(Identifier dimension) {
        if (dimension == null) throw new IllegalArgumentException("Dimension id is required");
        return DimensionRegistry.unregisterDefault(dimension.getNamespace(), dimension.getPath());
    }

    /** Removes the style registered for exactly this dimension. */
    public static boolean unregister(Identifier dimension) {
        if (dimension == null) throw new IllegalArgumentException("Dimension id is required");
        return DimensionRegistry.unregister(dimension.getNamespace(), dimension.getPath());
    }

    /** Removes what {@link #registerPrefix} registered for exactly this namespace and prefix. */
    public static boolean unregisterPrefix(String namespace, String pathPrefix) {
        if (namespace == null || pathPrefix == null) throw new IllegalArgumentException("Namespace and path prefix are required");
        return DimensionRegistry.unregisterPrefix(namespace, pathPrefix);
    }

    public static boolean unregisterNamespace(String namespace) {
        if (namespace == null) throw new IllegalArgumentException("Namespace is required");
        return DimensionRegistry.unregisterNamespace(namespace);
    }

    /** Ends what {@link #linkMaps(Identifier, Identifier)} did for this pair, in either order. */
    public static boolean unlinkMaps(Identifier dimension, Identifier other) {
        if (dimension == null || other == null) throw new IllegalArgumentException("Both dimension ids are required");
        return unlinkMaps(DimensionLink.twoWay(exact(dimension), exact(other)));
    }

    /**
     * Makes a map made in either dimension usable in the other, so that it is shown on the minimap and explored there
     * as well, at the same coordinates. Linking is between exactly these two: a third dimension linked to one of them is
     * not linked to the other. Linking a pair again changes nothing. Call it on both the client and the dedicated
     * server (the client shows the map, the server accepts what is discovered on it). It may also be called while the
     * game runs, for a dimension a mod creates as it goes.
     *
     * <p>For a link between families of dimensions, one that works only one way, or one between dimensions whose
     * coordinates are not the same, see {@link #linkMaps(DimensionLink)}.
     */
    public static void linkMaps(Identifier dimension, Identifier other) {
        if (dimension == null || other == null) throw new IllegalArgumentException("Both dimension ids are required");
        if (dimension.equals(other)) {
            throw new IllegalArgumentException("A dimension's maps already work in it: \"" + dimension + "\"");
        }
        linkMaps(DimensionLink.twoWay(exact(dimension), exact(other)));
    }

    /**
     * Makes maps usable in other dimensions as the link says: in which direction, between which dimensions or families
     * of them, and at what scale. Linking the same dimensions in the same direction again replaces the earlier link,
     * which is how its scale is changed. Where several links apply to the same dimensions, the one with the narrowest
     * selectors counts: an exact id over a prefix, a longer prefix over a shorter one, and of equals the one made last.
     */
    public static void linkMaps(DimensionLink link) {
        if (link == null) throw new IllegalArgumentException("A link is required");
        DimensionRegistry.link(link);
    }

    /**
     * Ends what the link made, whatever scale it was made with. Whether there was something to end.
     */
    public static boolean unlinkMaps(DimensionLink link) {
        if (link == null) throw new IllegalArgumentException("A link is required");
        return DimensionRegistry.unlink(link);
    }

    private static DimensionSelector exact(Identifier dimension) {
        return DimensionSelector.exact(dimension.getNamespace(), dimension.getPath());
    }

    private static void validate(DimensionStyle style) {
        if (style == null) throw new IllegalArgumentException("A style is required");
    }
}
