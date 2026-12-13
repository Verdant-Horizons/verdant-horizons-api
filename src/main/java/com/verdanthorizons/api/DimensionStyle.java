package com.verdanthorizons.api;

/**
 * How Explorer maps treat a dimension. Every part is optional; what is left out behaves as it does for a dimension
 * nobody has registered: it is named after its id, its name is shown under the minimap, and its structures are not
 * checked against the height of the ground.
 *
 * @param labelKey   the translation key of the name shown under the minimap while the player is in the dimension. A
 *                   text that is not a key in any language file is shown as it is. Left out: the vanilla dimensions
 *                   have their own names, and any other is named after its id ({@code my_dimension} becomes
 *                   {@code My dimension}).
 * @param showLabel  whether that name is shown. Left out: shown, except in the overworld.
 * @param hasSurface whether the dimension has open sky over ground a map can see, as the overworld has. In one, a
 *                   structure of {@link StructureVisibility#SURFACE} visibility that ends well below the ground gets
 *                   no waypoint just because the ground above it was discovered. Without one, as in the nether, every
 *                   structure counts. Left out: only the overworld has one.
 * @param mapsEnabled whether Explorer maps work while the player is in the dimension. If false, no minimap is shown
 *                   there and nothing is discovered, on the client or on the server. The map screen still opens, and a
 *                   map held there is not changed. Left out: they work.
 */
public record DimensionStyle(String labelKey, Boolean showLabel, Boolean hasSurface, Boolean mapsEnabled) {

    public DimensionStyle {
        if (labelKey != null && labelKey.isBlank()) {
            throw new IllegalArgumentException("Label key must not be blank");
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    /** A style that only gives the dimension a name. */
    public static DimensionStyle of(String labelKey) {
        return builder().label(labelKey).build();
    }

    public static final class Builder {
        private String labelKey;
        private Boolean showLabel;
        private Boolean hasSurface;
        private Boolean mapsEnabled;

        private Builder() {}

        public Builder label(String translationKey) {
            this.labelKey = translationKey;
            return this;
        }

        public Builder showLabel(boolean showLabel) {
            this.showLabel = showLabel;
            return this;
        }

        public Builder hasSurface(boolean hasSurface) {
            this.hasSurface = hasSurface;
            return this;
        }

        public Builder mapsEnabled(boolean mapsEnabled) {
            this.mapsEnabled = mapsEnabled;
            return this;
        }

        public DimensionStyle build() {
            return new DimensionStyle(labelKey, showLabel, hasSurface, mapsEnabled);
        }
    }
}
