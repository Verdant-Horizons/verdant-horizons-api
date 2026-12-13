package com.verdanthorizons.api;

import com.verdanthorizons.api.internal.ApiBackends;
import com.verdanthorizons.api.internal.IconIds;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.maps.MapId;

import java.util.List;
import java.util.UUID;

/**
 * Lets other mods put waypoints on Explorer maps, take them off again, and read what is there. Everything here is
 * for the logical server and from its thread, so it is safe to load on a dedicated server; the players' clients are
 * sent what changed.
 *
 * <p>A map is given by its vanilla map id, the {@code MAP_ID} component of the item. A waypoint goes on the tile of
 * that map's expansions that covers its position, so the id is the one of the map the player holds. The position is
 * in the map's own dimension.
 *
 * <pre>{@code
 * MapId map = stack.get(DataComponents.MAP_ID);
 *
 * // A marker only this player sees, wherever their map reaches it.
 * AddResult result = VerdantHorizonsWaypointApi.add(server, map,
 *         WaypointSpec.of("The old mill", 120, -340).withIcon("mymod:quest").withOwner(player.getUUID()));
 * if (result.added()) saveForLater(result.id());
 *
 * // Later, and for as long as the mod keeps the id.
 * VerdantHorizonsWaypointApi.remove(server, map, savedId);
 * }</pre>
 *
 * <p>Who sees a waypoint and who may change it is the same as for the ones the mod makes itself:
 * <ul>
 *   <li>A waypoint <b>for everyone</b> (no owner) is shown to a player once they have discovered its spot, so the
 *       coordinates of undiscovered places never leave the server. Operators may remove it from the map screen.</li>
 *   <li>A waypoint <b>with an owner</b> is shown to that player only, or whoever they share it with, wherever it
 *       is. They can edit and remove it like one they made themselves. It takes one of their waypoint slots, but is
 *       added even if they have none left.</li>
 *   <li>A <b>locked</b> map is a fixed copy and takes no waypoints, and none are taken off it.</li>
 *   <li>A tile holds at most {@value #MAX_WAYPOINTS_PER_TILE}: past that, players are not sent them all.</li>
 * </ul>
 *
 * <p>To be told when waypoints change, whoever changes them, listen to {@link VerdantHorizonsEvents#WAYPOINT_CHANGED}.
 */
public final class VerdantHorizonsWaypointApi {

    /**
     * The most waypoints one tile takes through the API. Players are sent at most this many of a tile's waypoints, and
     * a tile that holds more than 4096 cannot be loaded again, so well below that.
     */
    public static final int MAX_WAYPOINTS_PER_TILE = 512;

    private VerdantHorizonsWaypointApi() {}

    /** Why a waypoint was or was not added. */
    public enum Status {
        ADDED,
        /** There is no such map, or its data is not available. */
        NO_SUCH_MAP,
        /** The map is locked. */
        LOCKED,
        /** The position is not on the map, nor on any tile expanded from it. */
        OUTSIDE_MAP,
        /** The tile that covers the position already holds as many waypoints as it can. */
        TOO_MANY
    }

    /**
     * What came of {@link #add}.
     *
     * @param id the waypoint's id, if it was added: the one given, or the one made for it
     */
    public record AddResult(Status status, UUID id) {
        public boolean added() {
            return status == Status.ADDED;
        }
    }

    /**
     * Puts a waypoint on the map. If the spec has an id that the map already has, that waypoint is replaced (even if
     * the new position is on another tile), which is also how one is moved or renamed.
     *
     * @throws IllegalArgumentException if an argument is missing or the icon id is not an id
     */
    public static AddResult add(MinecraftServer server, MapId map, WaypointSpec waypoint) {
        if (server == null || map == null || waypoint == null) {
            throw new IllegalArgumentException("A server, a map and a waypoint are required");
        }
        if (!IconIds.isAcceptable(waypoint.iconId())) {
            throw new IllegalArgumentException("Not an icon id: \"" + waypoint.iconId() + "\"");
        }
        return ApiBackends.waypoints().add(server, map, waypoint);
    }

    /**
     * Takes the waypoint with this id off the map, whoever it belongs to.
     *
     * @return whether it was there and has been removed: false if there is no such map or waypoint, or the map is
     *         locked
     */
    public static boolean remove(MinecraftServer server, MapId map, UUID waypointId) {
        if (server == null || map == null || waypointId == null) {
            throw new IllegalArgumentException("A server, a map and a waypoint id are required");
        }
        return ApiBackends.waypoints().remove(server, map, waypointId);
    }

    /**
     * Every waypoint on the map and on the tiles expanded from it, whoever they are for, as copies. Empty if there is
     * no such map.
     */
    public static List<MapWaypoint> list(MinecraftServer server, MapId map) {
        if (server == null || map == null) throw new IllegalArgumentException("A server and a map are required");
        return ApiBackends.waypoints().list(server, map);
    }
}
