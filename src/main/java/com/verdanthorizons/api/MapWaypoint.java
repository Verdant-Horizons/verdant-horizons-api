package com.verdanthorizons.api;

import java.util.UUID;

/**
 * A waypoint as it is on a map, as {@link VerdantHorizonsWaypointApi#list} and the events of {@link VerdantHorizonsEvents}
 * give it. This is a copy: changing the map afterwards does not change it.
 *
 * @param owner the player it belongs to, or null for a waypoint everyone with the map sees (those the mod makes for
 *              structures and banners, and those added without an owner)
 */
public record MapWaypoint(UUID id, String name, double x, double z, String iconId, int color, UUID owner) {

    /** Whether it is one for everyone, not a player's own. */
    public boolean isForEveryone() {
        return owner == null;
    }
}
