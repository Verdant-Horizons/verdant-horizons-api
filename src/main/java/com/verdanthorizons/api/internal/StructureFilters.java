package com.verdanthorizons.api.internal;

import com.verdanthorizons.api.StructureWaypointDecision;
import com.verdanthorizons.api.StructureWaypointFilter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.Optional;

/** The filters other mods registered to decide about single structures, tried highest priority first. */
public final class StructureFilters {

    // A filter is not scoped to anything: it is asked about every structure.
    private static final PrioritizedRules<Object, StructureWaypointFilter> FILTERS = new PrioritizedRules<>();

    private StructureFilters() {}

    public static void register(int priority, StructureWaypointFilter filter) {
        FILTERS.add(null, 0, priority, filter);
    }

    public static boolean unregister(StructureWaypointFilter filter) {
        return FILTERS.remove(filter);
    }

    public static boolean isEmpty() {
        return FILTERS.isEmpty();
    }

    /** The first decision a filter gives about the structure, or null if none has anything to say. */
    public static StructureWaypointDecision decide(ServerLevel world, Identifier structure, StructureStart start) {
        for (StructureWaypointFilter filter : FILTERS.matching(scope -> true)) {
            try {
                Optional<StructureWaypointDecision> decision = filter.decide(world, structure, start);
                if (decision != null && decision.isPresent()) return decision.get();
            } catch (RuntimeException e) {
                ApiGuard.failed("a structure waypoint filter", e);
            }
        }
        return null;
    }
}
