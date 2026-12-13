package com.verdanthorizons.api;

import com.verdanthorizons.api.internal.CostRules;

/**
 * Lets other mods set what it costs to lock, copy and zoom out a map at a cartography table, and to expand one with
 * a new tile. Without a provider the prices are the mod's config: vanilla's one item, and more for a map with expansion
 * tiles. Safe to load on a dedicated server; register at startup, on the server (a client has nothing to register).
 *
 * <pre>{@code
 * // Zooming out costs a paper for every expansion tile too, and locking is free for operators' maps.
 * VerdantHorizonsCostApi.registerTableCost((player, action, map, payment, tiles, defaultCount) ->
 *         action == TableAction.ZOOM_OUT ? OptionalInt.of(1 + tiles) : OptionalInt.empty());
 *
 * // Each tile a map has makes the next one cost one paper more.
 * VerdantHorizonsCostApi.registerExpansionPaperCost((player, map, tiles, defaultCost) -> OptionalInt.of(1 + tiles));
 * }</pre>
 *
 * <p>Providers are asked highest priority first, and among those of the same priority the one registered last first.
 * The first to answer decides and the rest are not asked. Creative players pay nothing, whatever a provider says.
 */
public final class VerdantHorizonsCostApi {

    /** The most paper an expansion can cost. */
    public static final int MAX_EXPANSION_PAPER_COST = CostRules.MAX_EXPANSION_PAPER_COST;

    private VerdantHorizonsCostApi() {}

    public static void registerTableCost(int priority, TableCostProvider provider) {
        if (provider == null) throw new IllegalArgumentException("A provider is required");
        CostRules.registerTable(priority, provider);
    }

    /** As {@link #registerTableCost(int, TableCostProvider)}, with priority 0. */
    public static void registerTableCost(TableCostProvider provider) {
        registerTableCost(0, provider);
    }

    public static void registerExpansionPaperCost(int priority, ExpansionPaperCostProvider provider) {
        if (provider == null) throw new IllegalArgumentException("A provider is required");
        CostRules.registerExpansion(priority, provider);
    }

    /** As {@link #registerExpansionPaperCost(int, ExpansionPaperCostProvider)}, with priority 0. */
    public static void registerExpansionPaperCost(ExpansionPaperCostProvider provider) {
        registerExpansionPaperCost(0, provider);
    }

    /** Removes a provider, the very object that was registered, whatever its priority. Whether there was one. */
    public static boolean unregisterTableCost(TableCostProvider provider) {
        if (provider == null) throw new IllegalArgumentException("A provider is required");
        return CostRules.unregisterTable(provider);
    }

    public static boolean unregisterExpansionPaperCost(ExpansionPaperCostProvider provider) {
        if (provider == null) throw new IllegalArgumentException("A provider is required");
        return CostRules.unregisterExpansion(provider);
    }
}
