package com.verdanthorizons.api;

/**
 * What a {@link StructureWaypointFilter} says about one structure. Every part is optional: what is left out stays as
 * it was, from the structure's registered style or the defaults.
 *
 * @param visibility when the structure gets a waypoint, in place of the one it would have. A data pack's
 *                   {@code #verdanthorizons:hidden} and {@code #verdanthorizons:show_underground} still win over it.
 * @param x          the world x the waypoint is put at, in place of the center of the structure; with {@code z}
 * @param z          the world z, with {@code x}
 */
public record StructureWaypointDecision(StructureVisibility visibility, Double x, Double z) {

    /** A decision that changes nothing, but that is final: the filters after it are not asked. */
    public static final StructureWaypointDecision UNCHANGED = new StructureWaypointDecision(null, null, null);

    public StructureWaypointDecision {
        if ((x == null) != (z == null)) throw new IllegalArgumentException("A position needs both x and z");
        if (x != null && (!Double.isFinite(x) || !Double.isFinite(z))) {
            throw new IllegalArgumentException("A position must be a finite number");
        }
    }

    /** The structure gets no waypoint. */
    public static StructureWaypointDecision hide() {
        return new StructureWaypointDecision(StructureVisibility.HIDDEN, null, null);
    }

    /** The structure gets a waypoint by these rules. */
    public static StructureWaypointDecision of(StructureVisibility visibility) {
        if (visibility == null) throw new IllegalArgumentException("A visibility is required");
        return new StructureWaypointDecision(visibility, null, null);
    }

    /** The waypoint goes here and not at the center of the structure. */
    public static StructureWaypointDecision at(double x, double z) {
        return new StructureWaypointDecision(null, x, z);
    }

    public StructureWaypointDecision withVisibility(StructureVisibility visibility) {
        if (visibility == null) throw new IllegalArgumentException("A visibility is required");
        return new StructureWaypointDecision(visibility, x, z);
    }

    public StructureWaypointDecision withPosition(double x, double z) {
        return new StructureWaypointDecision(visibility, x, z);
    }

    public boolean hasPosition() {
        return x != null;
    }
}
