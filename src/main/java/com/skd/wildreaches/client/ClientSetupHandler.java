package com.skd.wildreaches.client;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import com.skd.wildreaches.core.registry.ModWoodTypes;
import net.minecraft.client.renderer.Sheets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = WildReaches.MOD_ID, value = Dist.CLIENT)
public class ClientSetupHandler {
    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (WRWoodType type : ModWoodTypes.VALUES) {
                Sheets.addWoodType(type.getWoodType());
            }
        });
    }
}
