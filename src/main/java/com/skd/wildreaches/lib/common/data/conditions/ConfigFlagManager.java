// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.common.data.conditions;

import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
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

        if (FabricLoader.getInstance().isModLoaded(modid)) {
            LOGGER.warn("Unknown config flag '{}:{}', defaulting to false", modid, flag);
            putFlag(modid, flag, () -> false);
        }

        return false;
    }

    public static void registerRecipeCondition() {
        ResourceConditions.register(ConfigResourceCondition.TYPE);
    }

    public static void registerLootCondition() {
        // Config gated loot is handled by Fabric resource load conditions on the loot table JSON
        // files, so no loot condition type is needed.
    }

    public record ConfigResourceCondition(ResourceLocation flag) implements ResourceCondition {
        public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("wild_reaches", "config");
        public static final MapCodec<ConfigResourceCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("config").forGetter(ConfigResourceCondition::flag)
        ).apply(instance, ConfigResourceCondition::new));
        public static final ResourceConditionType<ConfigResourceCondition> TYPE = ResourceConditionType.create(ID, CODEC);

        @Override
        public ResourceConditionType<?> getType() {
            return TYPE;
        }

        @Override
        public boolean test(@Nullable HolderLookup.Provider registryLookup) {
            return ConfigFlagManager.getFlag(flag);
        }
    }
}
