package com.verdanthorizons.api;

import com.verdanthorizons.api.internal.ApiGuard;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;

import java.util.Map;

/**
 * Events other mods can listen to, on the logical server and on its thread. Safe to load on a dedicated server.
 * An exception a listener throws is logged and does not reach the other listeners or the mod.
 *
 * <pre>{@code
 * VerdantHorizonsEvents.WAYPOINT_CHANGED.register((change, dimension, map, waypoint) -> {
 *     if (change == VerdantHorizonsEvents.WaypointChange.ADDED && !waypoint.isForEveryone()) audit(waypoint);
 * });
 *
 * VerdantHorizonsEvents.MAP_DISCOVERED.register((player, dimension, map, added, total) ->
 *         checkExplorerAdvancement(player, total));
 * }</pre>
 */
public final class VerdantHorizonsEvents {

    private VerdantHorizonsEvents() {}

    public enum WaypointChange {
        ADDED,
        /** A waypoint that was already on the map was edited: renamed, given another icon or color, or moved. */
        CHANGED,
        REMOVED
    }

    @FunctionalInterface
    public interface WaypointChanged {
        /**
         * A waypoint was added to a map tile, changed or removed, by a player, by the mod itself (a structure, a
         * banner, a map target) or through {@link VerdantHorizonsWaypointApi}. Not for the waypoints of a map that is
         * copied as a whole.
         *
         * @param dimension the dimension of the map
         * @param map       the map tile the waypoint is on
         * @param waypoint  as it is now; for a removal, as it was
         */
        void onWaypointChanged(WaypointChange change, ResourceKey<Level> dimension, MapId map, MapWaypoint waypoint);
    }

    @FunctionalInterface
    public interface MapDiscovered {
        /**
         * A player has discovered more of a map tile by exploring with it.
         *
         * @param player          who discovered it
         * @param dimension       the dimension of the map
         * @param map             the map tile
         * @param newPixels       how many map pixels (each one a block, or more on a zoomed-out map) were new to them
         * @param discoveredPixels how many the player has discovered of the tile now, out of 16384
         */
        void onMapDiscovered(ServerPlayer player, ResourceKey<Level> dimension, MapId map, int newPixels,
                             int discoveredPixels);
    }

    @FunctionalInterface
    public interface MapExpanded {
        /**
         * A player expanded a map with a new tile, at the cartography table. Fired once the tile is joined to the map
         * and the player has paid for it.
         *
         * @param player     who expanded it
         * @param dimension  the dimension of the map
         * @param map        the tile that was expanded
         * @param expansion  the tile that was joined to it: a new map, or a map that was already there
         * @param direction  the side of {@code map} it was joined on: north, south, east or west
         * @param highDetail whether it is the expansion that costs ink and a compass
         */
        void onMapExpanded(ServerPlayer player, ResourceKey<Level> dimension, MapId map, MapId expansion,
                           Direction direction, boolean highDetail);
    }

    @FunctionalInterface
    public interface MapLocked {
        /**
         * A map was locked: vanilla made a locked copy of it under a new map id and the mod carried over what it keeps
         * for the map. Fired once that is done, wherever the map was locked, so there is no player.
         *
         * @param dimension the dimension of the map
         * @param map       the map that was locked
         * @param locked    the locked copy
         * @param tiles     the maps of its expansion tiles, each with its locked copy, the map and its copy first. A
         *                  tile that could not be copied is not in it.
         */
        void onMapLocked(ResourceKey<Level> dimension, MapId map, MapId locked, Map<MapId, MapId> tiles);
    }

    @FunctionalInterface
    public interface MapZoomedOut {
        /**
         * A map was zoomed out: vanilla made a map of a larger area under a new map id, and the mod carried over what
         * it keeps for the map, as far as it fits. Fired once that is done.
         *
         * @param dimension the dimension of the map
         * @param map       the map that was zoomed out
         * @param zoomedOut the new map
         */
        void onMapZoomedOut(ResourceKey<Level> dimension, MapId map, MapId zoomedOut);
    }

    public static final Event<WaypointChanged> WAYPOINT_CHANGED = EventFactory.createArrayBacked(
            WaypointChanged.class,
            listeners -> (change, dimension, map, waypoint) -> {
                for (WaypointChanged listener : listeners) {
                    try {
                        listener.onWaypointChanged(change, dimension, map, waypoint);
                    } catch (RuntimeException e) {
                        ApiGuard.failed("a waypoint change listener", e);
                    }
                }
            });

    public static final Event<MapDiscovered> MAP_DISCOVERED = EventFactory.createArrayBacked(
            MapDiscovered.class,
            listeners -> (player, dimension, map, newPixels, discoveredPixels) -> {
                for (MapDiscovered listener : listeners) {
                    try {
                        listener.onMapDiscovered(player, dimension, map, newPixels, discoveredPixels);
                    } catch (RuntimeException e) {
                        ApiGuard.failed("a map discovery listener", e);
                    }
                }
            });

    public static final Event<MapExpanded> MAP_EXPANDED = EventFactory.createArrayBacked(
            MapExpanded.class,
            listeners -> (player, dimension, map, expansion, direction, highDetail) -> {
                for (MapExpanded listener : listeners) {
                    try {
                        listener.onMapExpanded(player, dimension, map, expansion, direction, highDetail);
                    } catch (RuntimeException e) {
                        ApiGuard.failed("a map expansion listener", e);
                    }
                }
            });

    public static final Event<MapLocked> MAP_LOCKED = EventFactory.createArrayBacked(
            MapLocked.class,
            listeners -> (dimension, map, locked, tiles) -> {
                for (MapLocked listener : listeners) {
                    try {
                        listener.onMapLocked(dimension, map, locked, tiles);
                    } catch (RuntimeException e) {
                        ApiGuard.failed("a map lock listener", e);
                    }
                }
            });

    public static final Event<MapZoomedOut> MAP_ZOOMED_OUT = EventFactory.createArrayBacked(
            MapZoomedOut.class,
            listeners -> (dimension, map, zoomedOut) -> {
                for (MapZoomedOut listener : listeners) {
                    try {
                        listener.onMapZoomedOut(dimension, map, zoomedOut);
                    } catch (RuntimeException e) {
                        ApiGuard.failed("a map zoom-out listener", e);
                    }
                }
            });
}
