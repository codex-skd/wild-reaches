package com.skd.wildreaches.core;

import net.minecraft.world.item.trading.VillagerTrade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModTradesHandler {
    private static final List<VillagerTrade> COMMON = new ArrayList<>();
    private static final List<VillagerTrade> RARE = new ArrayList<>();
    private static boolean initialized = false;

    public static void addCommonTrade(VillagerTrade listing) {
        COMMON.add(listing);
    }

    public static void addCommonTrades(VillagerTrade... listings) {
        Collections.addAll(COMMON, listings);
    }

    public static void addRareTrade(VillagerTrade listing) {
        RARE.add(listing);
    }

    public static List<VillagerTrade> getCommonTrades() {
        ensureInitialized();
        return COMMON;
    }

    public static List<VillagerTrade> getRareTrades() {
        ensureInitialized();
        return RARE;
    }

    private static void ensureInitialized() {
        if (!initialized) {
            ModTrades.initWandererTrades();
            initialized = true;
        }
    }
}
