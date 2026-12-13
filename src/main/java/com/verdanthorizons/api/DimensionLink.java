package com.verdanthorizons.api;

/**
 * Lets a map made in one dimension be shown and explored in another, see {@link VerdantHorizonsDimensionApi#linkMaps}.
 *
 * <p>A map made in a dimension that {@code from} selects is used by a player in one that {@code to} selects. With
 * {@code bothWays} the maps of {@code to} are used in {@code from} as well. Nothing is passed on from link to link.
 *
 * <p>The map is drawn and explored at the player's position multiplied by the scale: {@code scale} is how many
 * blocks of {@code from}'s coordinates one block of {@code to}'s is. For a dimension that is to the overworld what the
 * nether is, with every block of it worth 8 of the overworld's, link the overworld to it with scale 8. The way back
 * then has scale 1/8 by itself.
 *
 * <pre>{@code
 * // Exactly the same coordinates, both ways.
 * DimensionLink.twoWay(DimensionSelector.exact("minecraft", "overworld"), DimensionSelector.exact("mymod", "mirror"));
 *
 * // An overworld map is used in a nether-like dimension, with its coordinates scaled by 8, and the other way round.
 * DimensionLink.twoWay(DimensionSelector.exact("minecraft", "overworld"), DimensionSelector.exact("mymod", "hell"))
 *         .withScale(8);
 *
 * // Overworld maps are also used in every dimension the mod makes with a name like "dungeon_", but not the other way.
 * DimensionLink.oneWay(DimensionSelector.exact("minecraft", "overworld"), DimensionSelector.prefix("mymod", "dungeon_"));
 * }</pre>
 *
 * @param from     the dimensions whose maps are used
 * @param to       the dimensions they are used in
 * @param scale    how many blocks of {@code from}'s coordinates one block of {@code to}'s is, from 1/{@value #MAX_SCALE}
 *                 to {@value #MAX_SCALE}
 * @param bothWays whether the maps of {@code to} are used in {@code from} too, at scale 1 over {@code scale}
 */
public record DimensionLink(DimensionSelector from, DimensionSelector to, double scale, boolean bothWays) {

    /** The largest scale, and the smallest is its inverse: more would make one block cover too many pixels. */
    public static final double MAX_SCALE = 32.0;

    public DimensionLink {
        if (from == null || to == null) throw new IllegalArgumentException("Both dimensions are required");
        if (from.equals(to)) throw new IllegalArgumentException("A dimension's maps already work in it: " + from);
        if (!Double.isFinite(scale) || scale < 1.0 / MAX_SCALE || scale > MAX_SCALE) {
            throw new IllegalArgumentException("Scale must be from 1/" + (int) MAX_SCALE + " to " + (int) MAX_SCALE
                    + ", but was " + scale);
        }
    }

    /** Maps of either are used in the other, at the same coordinates. */
    public static DimensionLink twoWay(DimensionSelector a, DimensionSelector b) {
        return new DimensionLink(a, b, 1.0, true);
    }

    /** Maps of {@code from} are used in {@code to}, at the same coordinates, and not the other way. */
    public static DimensionLink oneWay(DimensionSelector from, DimensionSelector to) {
        return new DimensionLink(from, to, 1.0, false);
    }

    public DimensionLink withScale(double scale) {
        return new DimensionLink(from, to, scale, bothWays);
    }
}
