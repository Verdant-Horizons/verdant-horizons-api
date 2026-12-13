package com.verdanthorizons.api.internal;

import com.verdanthorizons.api.VerdantHorizonsWaypointApi.AddResult;
import com.verdanthorizons.api.MapWaypoint;
import com.verdanthorizons.api.WaypointSpec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.maps.MapId;

import java.util.List;
import java.util.UUID;

/**
 * What the waypoint API does behind the scenes: it needs the saved map data, which only the Explorer Map mod has, so
 * the mod implements this and installs it with {@link ApiBackends#install(WaypointBackend)}. Arguments are already
 * checked by the time they get here. Not part of the API.
 */
public interface WaypointBackend {

    AddResult add(MinecraftServer server, MapId map, WaypointSpec waypoint);

    boolean remove(MinecraftServer server, MapId map, UUID waypointId);

    List<MapWaypoint> list(MinecraftServer server, MapId map);
}
