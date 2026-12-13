package com.verdanthorizons.api.internal;

import com.verdanthorizons.api.ExpansionPaperCostProvider;
import com.verdanthorizons.api.TableAction;
import com.verdanthorizons.api.TableCostProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapId;

import java.util.OptionalInt;

/** The prices other mods set through the cost API, applied on top of what the config says. */
public final class CostRules {

    public static final int MAX_EXPANSION_PAPER_COST = 64;

    // Providers are not scoped to anything: each is asked about every map.
    private static final PrioritizedRules<Object, TableCostProvider> TABLE = new PrioritizedRules<>();
    private static final PrioritizedRules<Object, ExpansionPaperCostProvider> EXPANSION = new PrioritizedRules<>();

    private CostRules() {}

    public static void registerTable(int priority, TableCostProvider provider) {
        TABLE.add(null, 0, priority, provider);
    }

    public static void registerExpansion(int priority, ExpansionPaperCostProvider provider) {
        EXPANSION.add(null, 0, priority, provider);
    }

    public static boolean unregisterTable(TableCostProvider provider) {
        return TABLE.remove(provider);
    }

    public static boolean unregisterExpansion(ExpansionPaperCostProvider provider) {
        return EXPANSION.remove(provider);
    }

    public static boolean hasTableProviders() {
        return !TABLE.isEmpty();
    }

    /**
     * How many of the payment item one craft takes: what the first provider that has a say gives, else the default; at
     * least 1 and at most a stack. The providers get copies of the stacks, so they cannot change the table.
     */
    public static int tableCount(ServerPlayer player, TableAction action, ItemStack map, ItemStack payment,
                                 int tiles, int defaultCount) {
        int count = defaultCount;
        for (TableCostProvider provider : TABLE.matching(scope -> true)) {
            try {
                OptionalInt answer = provider.requiredCount(player, action, map.copy(), payment.copy(), tiles, defaultCount);
                if (answer != null && answer.isPresent()) {
                    count = answer.getAsInt();
                    break;
                }
            } catch (RuntimeException e) {
                ApiGuard.failed("a table cost provider", e);
            }
        }
        return clamp(count, 1, Math.max(1, payment.getMaxStackSize()));
    }

    /** How much paper expanding the map by a tile costs this player: a provider's answer, else the default; from 1 up. */
    public static int expansionPaperCost(ServerPlayer player, MapId map, int tiles, int defaultCost) {
        int cost = defaultCost;
        for (ExpansionPaperCostProvider provider : EXPANSION.matching(scope -> true)) {
            try {
                OptionalInt answer = provider.paperCost(player, map, tiles, defaultCost);
                if (answer != null && answer.isPresent()) {
                    cost = answer.getAsInt();
                    break;
                }
            } catch (RuntimeException e) {
                ApiGuard.failed("an expansion cost provider", e);
            }
        }
        return clamp(cost, 1, MAX_EXPANSION_PAPER_COST);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
