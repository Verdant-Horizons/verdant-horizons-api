package com.verdanthorizons.api;

/** What a cartography table is doing with a map, for {@link TableCostProvider}. */
public enum TableAction {
    /** A glass pane in the lower slot: a locked copy of the map. */
    LOCK,
    /** An empty map in the lower slot: a copy of the map. */
    CLONE,
    /** Paper in the lower slot: a map of a larger area. Costs one paper, as in vanilla, unless a mod says otherwise. */
    ZOOM_OUT
}
