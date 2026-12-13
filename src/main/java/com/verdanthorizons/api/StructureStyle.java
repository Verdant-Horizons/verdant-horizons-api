package com.verdanthorizons.api;

import java.util.regex.Pattern;

/**
 * How a structure appears on maps. Every part is optional; what is left out is worked out from the structure's id
 * as it is for a vanilla structure of that name.
 *
 * @param type       the kind of structure it is. It names the waypoint (translation key
 *                   {@code verdanthorizons.structure.<type>}, which falls back to a readable form of the type) and
 *                   decides what counts as a duplicate: structures of the same type close together share one
 *                   waypoint. Giving several structures the same type folds them together, and a vanilla type such
 *                   as {@code village} also gives the vanilla icon and color. Lowercase letters, digits and
 *                   underscores, at most {@value #MAX_TYPE_LENGTH} characters.
 * @param iconId     the waypoint icon, as registered with {@code VerdantHorizonsApi.registerWaypointIcon} on the client
 *                   (or one of the mod's own). The server only checks the id's format.
 * @param color      the tint of the waypoint's name, as ARGB (the alpha is made opaque)
 * @param visibility when the structure gets a waypoint; {@link StructureVisibility#SURFACE} if left out
 * @param dedupeRadius how close, in blocks, an automatic waypoint of the same type has to be for this structure to
 *                   count as a duplicate of it and get none. For structures that are large or far apart: a structure
 *                   spread over 300 blocks wants a radius of about that, and one that is often built in rows of
 *                   small ones, a small radius. {@value #DEFAULT_DEDUPE_RADIUS} if left out, from
 *                   {@value #MIN_DEDUPE_RADIUS} to {@value #MAX_DEDUPE_RADIUS}.
 */
public record StructureStyle(String type, String iconId, Integer color, StructureVisibility visibility,
                             Integer dedupeRadius) {

    public static final int MAX_TYPE_LENGTH = 32;
    public static final int DEFAULT_DEDUPE_RADIUS = 64;
    public static final int MIN_DEDUPE_RADIUS = 1;
    public static final int MAX_DEDUPE_RADIUS = 1024;
    private static final Pattern VALID_TYPE = Pattern.compile("[a-z0-9_]{1," + MAX_TYPE_LENGTH + "}");

    public StructureStyle {
        if (type != null && !VALID_TYPE.matcher(type).matches()) {
            throw new IllegalArgumentException("Structure type must be 1 to " + MAX_TYPE_LENGTH
                    + " characters of a-z, 0-9 and _, but was \"" + type + "\"");
        }
        if (iconId != null && iconId.isBlank()) {
            throw new IllegalArgumentException("Icon id must not be blank");
        }
        if (color != null) color = color | 0xFF000000;
        if (dedupeRadius != null && (dedupeRadius < MIN_DEDUPE_RADIUS || dedupeRadius > MAX_DEDUPE_RADIUS)) {
            throw new IllegalArgumentException("Dedupe radius must be from " + MIN_DEDUPE_RADIUS + " to "
                    + MAX_DEDUPE_RADIUS + ", but was " + dedupeRadius);
        }
    }

    /** As before the dedupe radius was added: a style that leaves it out. */
    public StructureStyle(String type, String iconId, Integer color, StructureVisibility visibility) {
        this(type, iconId, color, visibility, null);
    }

    public static Builder builder() {
        return new Builder();
    }

    /** A style that only gives an icon and a color. */
    public static StructureStyle of(String iconId, int color) {
        return builder().icon(iconId).color(color).build();
    }

    /** A style that keeps the structure off maps. */
    public static StructureStyle hidden() {
        return builder().visibility(StructureVisibility.HIDDEN).build();
    }

    public static final class Builder {
        private String type;
        private String iconId;
        private Integer color;
        private StructureVisibility visibility;
        private Integer dedupeRadius;

        private Builder() {}

        public Builder type(String type) {
            this.type = type;
            return this;
        }

        public Builder icon(String iconId) {
            this.iconId = iconId;
            return this;
        }

        public Builder color(int argb) {
            this.color = argb;
            return this;
        }

        public Builder visibility(StructureVisibility visibility) {
            this.visibility = visibility;
            return this;
        }

        public Builder dedupeRadius(int blocks) {
            this.dedupeRadius = blocks;
            return this;
        }

        public StructureStyle build() {
            return new StructureStyle(type, iconId, color, visibility, dedupeRadius);
        }
    }
}
