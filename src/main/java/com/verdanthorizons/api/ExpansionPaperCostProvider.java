package com.verdanthorizons.api;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.maps.MapId;

import java.util.OptionalInt;

/**
 * Decides how much paper it costs a player to expand a map by one tile. Register one with
 * {@link VerdantHorizonsCostApi#registerExpansionPaperCost}.
 *
 * <p>The player is shown the price when they hold the map, and again after every expansion, and the server charges
 * what it works out when they ask for the expansion. So a price that only depends on the player and the map is always
 * the one shown; one that changes between those moments may be out of date on the screen for a while. It runs on the
 * server thread, so keep it cheap. An exception it throws is logged and the provider skipped.
 */
@FunctionalInterface
public interface ExpansionPaperCostProvider {

    /**
     * @param player      the player who expands the map, or who is shown the price
     * @param map         the map they hold
     * @param tiles       how many expansion tiles it has already, not counting itself
     * @param defaultCost how much paper it costs without a provider: from the mod's config
     * @return how much paper the expansion costs: from 1 to {@value VerdantHorizonsCostApi#MAX_EXPANSION_PAPER_COST}; or
     *         empty to leave it to the next provider and in the end to the config
     */
    OptionalInt paperCost(ServerPlayer player, MapId map, int tiles, int defaultCost);
}
