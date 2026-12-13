package com.verdanthorizons.api;

import java.util.UUID;

/**
 * A waypoint to put on a map with {@link VerdantHorizonsWaypointApi#add}.
 *
 * @param id    a fixed id for the waypoint, or null for a new one. Adding a waypoint with an id the map already has
 *              replaces that waypoint, wherever on the map it was, so a mod can keep its markers up to date by id.
 * @param name  the text shown with the waypoint, as plain text: it is shown as it is, in every language. At most
 *              {@value #MAX_NAME_LENGTH} characters, and not blank.
 * @param x     the world x it marks
 * @param z     the world z it marks
 * @param iconId the id of its icon: one of the mod's own ({@code verdanthorizons:pin}, {@code verdanthorizons:village}, ...)
 *              or one registered with {@link VerdantHorizonsApi#registerWaypointIcon}. Left out: the pin. An icon the
 *              client does not know is drawn as the pin.
 * @param color the tint of its icon and name (RGB; the alpha is ignored). Left out: white.
 * @param owner the player it is for, or null for a waypoint everyone with the map sees. Whose it is decides who
 *              sees and who may remove it, see {@link VerdantHorizonsWaypointApi}.
 */
public record WaypointSpec(UUID id, String name, double x, double z, String iconId, int color, UUID owner) {

    /** The longest name a waypoint can have; the same limit waypoints made by players have. */
    public static final int MAX_NAME_LENGTH = 64;

    public static final String DEFAULT_ICON = "verdanthorizons:pin";
    public static final int DEFAULT_COLOR = 0xFFFFFFFF;

    public WaypointSpec {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("A waypoint needs a name");
        name = name.trim();
        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("A waypoint's name has at most " + MAX_NAME_LENGTH + " characters");
        }
        if (!Double.isFinite(x) || !Double.isFinite(z)) {
            throw new IllegalArgumentException("A waypoint's position must be a finite number");
        }
        if (iconId == null) iconId = DEFAULT_ICON;
        if (iconId.isBlank()) throw new IllegalArgumentException("Icon id must not be blank");
    }

    /** A waypoint for everyone, with the pin icon in white. */
    public static WaypointSpec of(String name, double x, double z) {
        return new WaypointSpec(null, name, x, z, DEFAULT_ICON, DEFAULT_COLOR, null);
    }

    public WaypointSpec withId(UUID id) {
        return new WaypointSpec(id, name, x, z, iconId, color, owner);
    }

    public WaypointSpec withIcon(String iconId) {
        return new WaypointSpec(id, name, x, z, iconId, color, owner);
    }

    public WaypointSpec withColor(int color) {
        return new WaypointSpec(id, name, x, z, iconId, color, owner);
    }

    /** Makes it the player's own, or with null, one for everyone. */
    public WaypointSpec withOwner(UUID owner) {
        return new WaypointSpec(id, name, x, z, iconId, color, owner);
    }
}
