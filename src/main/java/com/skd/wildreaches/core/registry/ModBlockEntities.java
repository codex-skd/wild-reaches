// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.blockentity.BasketBlockEntity;
import com.skd.wildreaches.common.blockentity.WRBeehiveBlockEntity;
import com.skd.wildreaches.common.blockentity.WRChestBlockEntity;
import com.skd.wildreaches.common.blockentity.WRSignBlockEntity;
import com.skd.wildreaches.common.blockentity.WRTrappedChestBlockEntity;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import com.skd.wildreaches.lib.registry.BlockEntityEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(ForgeRegistries.BLOCK_ENTITY_TYPES);

    public static final BlockEntityEntry<WRSignBlockEntity> SIGN =
            WildReaches.REGISTRY_HELPER.createBlockEntity("sign", WRSignBlockEntity::new, getSignBlocks());

    public static final BlockEntityEntry<WRChestBlockEntity> CHEST =
            WildReaches.REGISTRY_HELPER.createBlockEntity("chest", WRChestBlockEntity::new, getBlocks(type -> type.CHEST));

    public static final BlockEntityEntry<WRTrappedChestBlockEntity> TRAPPED_CHEST =
            WildReaches.REGISTRY_HELPER.createBlockEntity("trapped_chest", WRTrappedChestBlockEntity::new, getBlocks(type -> type.TRAPPED_CHEST));

    public static final BlockEntityEntry<WRBeehiveBlockEntity> BEEHIVE =
            WildReaches.REGISTRY_HELPER.createBlockEntity("beehive", WRBeehiveBlockEntity::new, getBlocks(type -> type.BEEHIVE));

    public static final BlockEntityEntry<BasketBlockEntity> BASKET =
            WildReaches.REGISTRY_HELPER.createBlockEntity("basket", BasketBlockEntity::new, ModBlocks.BASKET);

    private static List<Supplier<? extends Block>> getBlocks(Function<WRWoodType, Supplier<? extends Block>> getter) {
        List<Supplier<? extends Block>> blocks = new ArrayList<>();
        for (WRWoodType type : ModWoodTypes.VALUES) {
            blocks.add(getter.apply(type));
        }
        return blocks;
    }

    private static List<Supplier<? extends Block>> getSignBlocks() {
        List<Supplier<? extends Block>> blocks = new ArrayList<>();
        for (WRWoodType type : ModWoodTypes.VALUES) {
            blocks.add(type.SIGN);
            blocks.add(type.WALL_SIGN);
        }
        return blocks;
    }
}
