package com.verdanthorizons.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StructureWaypointDecisionTest {

    @Test
    void hidingIsTheHiddenVisibilityAndNothingElse() {
        StructureWaypointDecision decision = StructureWaypointDecision.hide();
        assertEquals(StructureVisibility.HIDDEN, decision.visibility());
        assertFalse(decision.hasPosition());
    }

    @Test
    void aPositionNeedsBothCoordinatesAndAFiniteNumber() {
        StructureWaypointDecision decision = StructureWaypointDecision.at(10.5, -20.0);
        assertTrue(decision.hasPosition());
        assertEquals(10.5, decision.x());
        assertEquals(-20.0, decision.z());
        assertNull(decision.visibility());

        assertThrows(IllegalArgumentException.class, () -> new StructureWaypointDecision(null, 1.0, null));
        assertThrows(IllegalArgumentException.class, () -> new StructureWaypointDecision(null, null, 1.0));
        assertThrows(IllegalArgumentException.class, () -> StructureWaypointDecision.at(Double.NaN, 0));
        assertThrows(IllegalArgumentException.class, () -> StructureWaypointDecision.at(0, Double.NEGATIVE_INFINITY));
    }

    @Test
    void theWithersCombineAVisibilityAndAPosition() {
        StructureWaypointDecision both = StructureWaypointDecision.of(StructureVisibility.ANYWHERE).withPosition(1, 2);
        assertEquals(StructureVisibility.ANYWHERE, both.visibility());
        assertEquals(1.0, both.x());
        assertEquals(2.0, both.z());

        StructureWaypointDecision other = StructureWaypointDecision.at(3, 4).withVisibility(StructureVisibility.SURFACE);
        assertEquals(StructureVisibility.SURFACE, other.visibility());
        assertEquals(3.0, other.x());
    }

    @Test
    void aVisibilityIsRequiredWhereOneIsGiven() {
        assertThrows(IllegalArgumentException.class, () -> StructureWaypointDecision.of(null));
        assertThrows(IllegalArgumentException.class, () -> StructureWaypointDecision.at(1, 2).withVisibility(null));
    }

    @Test
    void unchangedChangesNothing() {
        assertNull(StructureWaypointDecision.UNCHANGED.visibility());
        assertFalse(StructureWaypointDecision.UNCHANGED.hasPosition());
    }
}
