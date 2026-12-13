package com.verdanthorizons.api;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.OptionalInt;

/**
 * Decides how many of the item in the lower slot a cartography table takes for one lock, copy or zoom-out of a
 * map. Register one with {@link VerdantHorizonsCostApi#registerTableCost}.
 *
 * <p>Vanilla takes one item. The mod takes more for a map with expansion tiles, by its config; a provider can set
 * the price itself, from the map, the player or anything else. It runs on the server thread each time a player
 * takes the result, so keep it cheap. An exception it throws is logged and the provider skipped.
 */
@FunctionalInterface
public interface TableCostProvider {

    /**
     * @param player       the player taking the result
     * @param action       what the table is doing
     * @param map          a copy of the stack in the upper slot: the map
     * @param payment      a copy of the stack in the lower slot: glass panes, empty maps or paper
     * @param tiles        how many expansion tiles the map has, not counting itself
     * @param defaultCount how many of the payment item it costs without a provider: from the mod's config
     * @return how many of the payment item one craft takes: at least 1, which is what vanilla takes, and at most a
     *         stack; or empty to leave it to the next provider and in the end to the config
     */
    OptionalInt requiredCount(ServerPlayer player, TableAction action, ItemStack map, ItemStack payment,
                              int tiles, int defaultCount);
}
