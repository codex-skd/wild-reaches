package com.skd.wildreaches.core;

import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.entity.npc.VillagerTrades;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Fabric replacement for Forge's WandererTradesEvent, using TradeOfferHelper. Level 1 is the
 * generic wandering trader pool, level 2 the rare pool.
 */
public final class ModTradesHandler {
    private static final List<VillagerTrades.ItemListing> COMMON = new ArrayList<>();
    private static final List<VillagerTrades.ItemListing> RARE = new ArrayList<>();
    private static boolean initialized = false;

    private ModTradesHandler() {
    }

    public static void init() {
        TradeOfferHelper.registerWanderingTraderOffers(1, trades -> {
            ensureInitialized();
            trades.addAll(COMMON);
        });
        TradeOfferHelper.registerWanderingTraderOffers(2, trades -> {
            ensureInitialized();
            trades.addAll(RARE);
        });
    }

    private static synchronized void ensureInitialized() {
        if (!initialized) {
            ModTrades.initWandererTrades();
            initialized = true;
        }
    }

    public static void addCommonTrade(VillagerTrades.ItemListing listing) {
        COMMON.add(listing);
    }

    public static void addCommonTrades(VillagerTrades.ItemListing... listings) {
        Collections.addAll(COMMON, listings);
    }

    public static void addRareTrade(VillagerTrades.ItemListing listing) {
        RARE.add(listing);
    }
}
