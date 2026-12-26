// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.common.data.conditions;

import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public final class ConfigFlagManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<String, Map<String, Supplier<Boolean>>> FLAGS_BY_MODID = new HashMap<>();

    private ConfigFlagManager() {

    }

    public static void putFlag(ResourceLocation flag, Supplier<Boolean> value) {
        putFlag(flag.getNamespace(), flag.getPath(), value);
    }

    public static void putFlag(String modid, String flag, Supplier<Boolean> value) {
        FLAGS_BY_MODID.computeIfAbsent(modid, key -> Maps.newHashMap()).put(flag, value);
    }

    public static boolean getFlag(ResourceLocation id) {
        return getFlag(id.getNamespace(), id.getPath());
    }

    public static boolean getFlag(String modid, String flag) {
        Map<String, Supplier<Boolean>> flags = FLAGS_BY_MODID.get(modid);
        if (flags != null) {
            Supplier<Boolean> flagSupplier = flags.get(flag);
            if (flagSupplier != null) {
                return flagSupplier.get();
            }
        }

        if (ModList.get().isLoaded(modid)) {
            LOGGER.warn("Unknown config flag '{}:{}', defaulting to false", modid, flag);
            putFlag(modid, flag, () -> false);
        }

        return false;
    }

    public static void registerRecipeCondition(DeferredRegister<MapCodec<? extends ICondition>> registry) {
        registry.register("config", () -> RecipeConfigCondition.CODEC);
    }

    public static void registerLootCondition(DeferredRegister<LootItemConditionType> registry) {
        registry.register("config", () -> LootConfigCondition.TYPE);
    }
}
