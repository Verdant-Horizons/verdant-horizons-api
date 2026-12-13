package com.verdanthorizons.api;

import com.verdanthorizons.api.internal.IconIds;
import com.verdanthorizons.api.internal.StructureFilters;
import com.verdanthorizons.api.internal.StructureRef;
import com.verdanthorizons.api.internal.StructureStyles;
import com.verdanthorizons.api.internal.StructureTagStyles;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * Lets other mods decide how their structures appear on Explorer maps.
 *
 * <p>Explorer maps already put an automatic waypoint on every structure a player has seen, whatever mod added it; a
 * structure that is not registered here gets a pin named after its id. Registering it gives it an icon, a color, a
 * name and a say in when it shows. Call these from your mod's initializer, on both the client and the dedicated
 * server: waypoints are created on the server, so that is where the style has to be known. Unlike
 * {@link VerdantHorizonsApi} this class is safe to load on a server.
 *
 * <pre>{@code
 * // One structure: its own icon and color.
 * VerdantHorizonsStructureApi.register(Identifier.fromNamespaceAndPath("mymod", "crypt"),
 *         StructureStyle.of("mymod:crypt", 0xFF88AA55));
 *
 * // A family of variants, folded into one kind of waypoint. The longest matching prefix wins.
 * VerdantHorizonsStructureApi.registerPrefix("mymod", "village_", StructureStyle.builder()
 *         .type("village")                       // borrows the vanilla village icon, color and name
 *         .build());
 *
 * // Keep a small decoration off the map.
 * VerdantHorizonsStructureApi.hide(Identifier.fromNamespaceAndPath("mymod", "well"));
 *
 * // An explorer map of yours marks the crypt with this decoration, so it gets a waypoint too.
 * VerdantHorizonsStructureApi.registerMapDecoration(Identifier.fromNamespaceAndPath("mymod", "crypt_marker"),
 *         Identifier.fromNamespaceAndPath("mymod", "crypt"));
 *
 * // Decide about single structures, from how they are in the world rather than only their id.
 * VerdantHorizonsStructureApi.registerFilter((world, id, start) ->
 *         isLooted(world, start) ? Optional.of(StructureWaypointDecision.hide()) : Optional.empty());
 * }</pre>
 *
 * <p>When several registrations style the same structure, the first that applies wins, in this order: its exact id,
 * a prefix of its id (the longest), a tag it is in, and its namespace. What a {@linkplain #registerFilter filter}
 * decides comes after that, and a data pack's tags after that.
 *
 * <p>Without code, a modpack or data pack can hide structures, show them underground or give them the look of a
 * vanilla type through structure tags such as {@code #verdanthorizons:hidden}; see
 * the mod's {@code StructureTags}. Those take precedence over what is registered here.
 *
 * <p>Icons: {@code VerdantHorizonsApi.registerWaypointIcon("mymod:crypt", texture)} on the client gives the texture of an
 * icon id; the server only checks that the id is well formed. Names: a waypoint of type {@code crypt} is shown with
 * the translation {@code verdanthorizons.structure.crypt}, which your mod can add to its own language files, and
 * without one a readable form of the type is used.
 */
public final class VerdantHorizonsStructureApi {

    private VerdantHorizonsStructureApi() {}

    /** Styles one structure. Registering the same id again replaces the earlier style. */
    public static void register(Identifier structure, StructureStyle style) {
        if (structure == null) throw new IllegalArgumentException("Structure id is required");
        validate(style);
        StructureStyles.register(structure.getNamespace(), structure.getPath(), style);
    }

    /**
     * Styles every structure of the namespace whose path starts with the prefix, for a family of variants. A
     * structure registered by its exact id wins over a prefix, and a longer prefix over a shorter one.
     */
    public static void registerPrefix(String namespace, String pathPrefix, StructureStyle style) {
        if (namespace == null || namespace.isBlank() || pathPrefix == null || pathPrefix.isEmpty()) {
            throw new IllegalArgumentException("Namespace and path prefix are required");
        }
        validate(style);
        StructureStyles.registerPrefix(namespace, pathPrefix, style);
    }

    /**
     * Styles every structure in a structure tag, such as one a mod or a data pack lists its structures in. A structure
     * in several registered tags takes the style of the one registered last. It is tried after the structure's exact id
     * and its prefixes, and before its namespace. Tags are read when a waypoint is made from a structure that is
     * generated, so they do not reach waypoints made from a map decoration.
     */
    public static void registerTag(TagKey<Structure> tag, StructureStyle style) {
        if (tag == null) throw new IllegalArgumentException("Structure tag is required");
        validate(style);
        StructureTagStyles.register(tag, style);
    }

    /**
     * Styles every structure of a mod (or of vanilla, with {@code "minecraft"}) that nothing more specific styles: it is
     * the last thing tried, after the exact id, the prefixes and the tags.
     */
    public static void registerNamespace(String namespace, StructureStyle style) {
        if (namespace == null || namespace.isBlank()) throw new IllegalArgumentException("Namespace is required");
        validate(style);
        StructureStyles.registerNamespace(namespace, style);
    }

    /** Keeps the structure off maps. A shorthand for registering a {@link StructureVisibility#HIDDEN} style. */
    public static void hide(Identifier structure) {
        register(structure, StructureStyle.hidden());
    }

    /**
     * Says that a map decoration of yours (what a treasure or explorer map draws at its destination) marks this
     * structure. A map holding that decoration then gets a waypoint at the destination, styled as the structure is.
     */
    public static void registerMapDecoration(Identifier decoration, Identifier structure) {
        if (decoration == null || structure == null) {
            throw new IllegalArgumentException("Decoration and structure ids are required");
        }
        StructureStyles.registerMapDecoration(decoration.getNamespace(), decoration.getPath(),
                new StructureRef(structure.getNamespace(), structure.getPath()));
    }

    /**
     * Lets code decide about each structure as it is about to get a waypoint, see {@link StructureWaypointFilter}.
     * Filters are asked highest priority first, and among those of the same priority the one registered last first;
     * the first to answer decides, and the rest are not asked. What a filter decides takes precedence over a
     * structure's registered style, and a data pack's tags over a filter.
     */
    public static void registerFilter(int priority, StructureWaypointFilter filter) {
        if (filter == null) throw new IllegalArgumentException("A filter is required");
        StructureFilters.register(priority, filter);
    }

    /** As {@link #registerFilter(int, StructureWaypointFilter)}, with priority 0. */
    public static void registerFilter(StructureWaypointFilter filter) {
        registerFilter(0, filter);
    }

    // ---- Removal, for a mod that changes what it registered, such as when its config is reloaded. Each says
    // ---- whether there was something to remove. A type a removed style gave is remembered, so that waypoints already
    // ---- on maps under it keep their names.

    /** Removes what {@link #register} or {@link #hide} registered for the structure. */
    public static boolean unregister(Identifier structure) {
        if (structure == null) throw new IllegalArgumentException("Structure id is required");
        return StructureStyles.unregister(structure.getNamespace(), structure.getPath());
    }

    /** Removes what {@link #registerPrefix} registered for exactly this namespace and prefix. */
    public static boolean unregisterPrefix(String namespace, String pathPrefix) {
        if (namespace == null || pathPrefix == null) throw new IllegalArgumentException("Namespace and path prefix are required");
        return StructureStyles.unregisterPrefix(namespace, pathPrefix);
    }

    public static boolean unregisterTag(TagKey<Structure> tag) {
        if (tag == null) throw new IllegalArgumentException("Structure tag is required");
        return StructureTagStyles.unregister(tag);
    }

    public static boolean unregisterNamespace(String namespace) {
        if (namespace == null) throw new IllegalArgumentException("Namespace is required");
        return StructureStyles.unregisterNamespace(namespace);
    }

    public static boolean unregisterMapDecoration(Identifier decoration) {
        if (decoration == null) throw new IllegalArgumentException("Decoration id is required");
        return StructureStyles.unregisterMapDecoration(decoration.getNamespace(), decoration.getPath());
    }

    /** Removes a filter, the very object that was registered, whatever its priority. */
    public static boolean unregisterFilter(StructureWaypointFilter filter) {
        if (filter == null) throw new IllegalArgumentException("A filter is required");
        return StructureFilters.unregister(filter);
    }

    private static void validate(StructureStyle style) {
        if (style == null) throw new IllegalArgumentException("A style is required");
        if (style.iconId() != null && !IconIds.isAcceptable(style.iconId())) {
            throw new IllegalArgumentException("Not a valid icon id: \"" + style.iconId() + "\"");
        }
    }
}
