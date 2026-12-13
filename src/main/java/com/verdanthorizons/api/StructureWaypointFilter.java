package com.verdanthorizons.api;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.Optional;

/**
 * Decides about one structure when it is about to get a waypoint, with the structure as it is in the world and not
 * only its id: whether to leave it off the map, when to show it, or where to put it. Register one with
 * {@link VerdantHorizonsStructureApi#registerFilter}.
 *
 * <pre>{@code
 * // Keep structures that have been looted out of the map; put an outpost's marker at its gate.
 * VerdantHorizonsStructureApi.registerFilter((world, id, start) -> {
 *     if (id.getNamespace().equals("mymod") && isLooted(world, start)) return Optional.of(StructureWaypointDecision.hide());
 *     if (id.equals(OUTPOST)) return Optional.of(StructureWaypointDecision.at(gateX(start), gateZ(start)));
 *     return Optional.empty();
 * });
 * }</pre>
 *
 * <p>It runs on the server thread while a map is scanned for structures, and more than once for the same structure:
 * every time that part of a map is looked at again. So keep it cheap and free of side effects. An exception it throws
 * is logged and the filter skipped for that structure.
 */
@FunctionalInterface
public interface StructureWaypointFilter {

    /**
     * @param world     the world the structure is in
     * @param structure the id of its structure type
     * @param start     the structure as generated: its pieces and bounding box
     * @return what to do with it, or empty to leave it to the filters after this one and in the end to the structure's
     *         registered style
     */
    Optional<StructureWaypointDecision> decide(ServerLevel world, Identifier structure, StructureStart start);
}
