package com.verdanthorizons.api;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaypointSpecTest {

    @Test
    void aWaypointForEveryoneHasThePinInWhiteByDefault() {
        WaypointSpec spec = WaypointSpec.of("The old mill", 120, -340);
        assertEquals("The old mill", spec.name());
        assertEquals(120.0, spec.x());
        assertEquals(-340.0, spec.z());
        assertEquals("verdanthorizons:pin", spec.iconId());
        assertEquals(0xFFFFFFFF, spec.color());
        assertNull(spec.owner());
        assertNull(spec.id());
    }

    @Test
    void theWithersChangeOnePartAndLeaveTheRest() {
        UUID id = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        WaypointSpec spec = WaypointSpec.of("Camp", 1, 2).withId(id).withIcon("mymod:camp").withColor(0x112233).withOwner(owner);
        assertEquals(new WaypointSpec(id, "Camp", 1, 2, "mymod:camp", 0x112233, owner), spec);
        assertNull(spec.withOwner(null).owner());
        assertEquals("Camp", spec.withIcon("mymod:other").name());
    }

    @Test
    void aNameIsTrimmedAndMustBeThereAndNotTooLong() {
        assertEquals("Camp", WaypointSpec.of("  Camp \n", 0, 0).name());
        assertThrows(IllegalArgumentException.class, () -> WaypointSpec.of(null, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> WaypointSpec.of("   ", 0, 0));
        assertEquals(WaypointSpec.MAX_NAME_LENGTH,
                WaypointSpec.of("x".repeat(WaypointSpec.MAX_NAME_LENGTH), 0, 0).name().length());
        assertThrows(IllegalArgumentException.class,
                () -> WaypointSpec.of("x".repeat(WaypointSpec.MAX_NAME_LENGTH + 1), 0, 0));
    }

    @Test
    void aPositionMustBeANumber() {
        assertThrows(IllegalArgumentException.class, () -> WaypointSpec.of("a", Double.NaN, 0));
        assertThrows(IllegalArgumentException.class, () -> WaypointSpec.of("a", 0, Double.POSITIVE_INFINITY));
    }

    @Test
    void anIconIsTheDefaultWhenLeftOutButNotWhenBlank() {
        assertEquals("verdanthorizons:pin", WaypointSpec.of("a", 0, 0).withIcon(null).iconId());
        assertThrows(IllegalArgumentException.class, () -> WaypointSpec.of("a", 0, 0).withIcon(" "));
    }

    @Test
    void aWaypointReadFromAMapSaysWhetherItIsForEveryone() {
        UUID id = UUID.randomUUID();
        assertTrue(new MapWaypoint(id, "a", 0, 0, "verdanthorizons:pin", 0, null).isForEveryone());
        assertFalse(new MapWaypoint(id, "a", 0, 0, "verdanthorizons:pin", 0, UUID.randomUUID()).isForEveryone());
    }

    @Test
    void theAddResultSaysWhetherItWorked() {
        assertTrue(new VerdantHorizonsWaypointApi.AddResult(VerdantHorizonsWaypointApi.Status.ADDED, UUID.randomUUID()).added());
        assertFalse(new VerdantHorizonsWaypointApi.AddResult(VerdantHorizonsWaypointApi.Status.LOCKED, null).added());
    }
}
