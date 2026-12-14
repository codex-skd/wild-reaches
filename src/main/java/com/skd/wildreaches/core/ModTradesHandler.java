package com.skd.wildreaches.core;

import com.skd.wildreaches.WildReaches;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@EventBusSubscriber(modid = WildReaches.MOD_ID)
public class ModTradesHandler {
    private static final List<VillagerTrades.ItemListing> COMMON = new ArrayList<>();
    private static final List<VillagerTrades.ItemListing> RARE = new ArrayList<>();
    private static boolean initialized = false;

    public static void addCommonTrade(VillagerTrades.ItemListing listing) {
        COMMON.add(listing);
    }

    public static void addCommonTrades(VillagerTrades.ItemListing... listings) {
        Collections.addAll(COMMON, listings);
    }

    public static void addRareTrade(VillagerTrades.ItemListing listing) {
        RARE.add(listing);
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        if (!initialized) {
            ModTrades.initWandererTrades();
            initialized = true;
        }
        event.getGenericTrades().addAll(COMMON);
        event.getRareTrades().addAll(RARE);
    }
}
