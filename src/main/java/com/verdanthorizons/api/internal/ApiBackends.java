package com.verdanthorizons.api.internal;

/**
 * Where the Explorer Map mod plugs in what the API cannot do by itself. Installed once, while the mod initializes, long
 * before a server exists for the API to be used on. Not part of the API.
 */
public final class ApiBackends {

    private static volatile WaypointBackend waypoints;

    private ApiBackends() {}

    public static void install(WaypointBackend backend) {
        if (backend == null) throw new IllegalArgumentException("A backend is required");
        waypoints = backend;
    }

    /** @throws IllegalStateException if the Explorer Map mod has not installed its backend, as when only the API is present */
    public static WaypointBackend waypoints() {
        WaypointBackend backend = waypoints;
        if (backend == null) {
            throw new IllegalStateException("The waypoint API needs the Explorer Map mod, which has not set it up");
        }
        return backend;
    }
}
