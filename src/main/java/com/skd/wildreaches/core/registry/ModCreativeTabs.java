package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.woodtype.AppleWoodType;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import com.skd.wildreaches.core.registry.ModEntities;
import com.skd.wildreaches.lib.registry.BlockEntry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import com.skd.wildreaches.lib.registry.DeferredRegister;
import com.skd.wildreaches.lib.registry.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.CREATIVE_MODE_TAB);

    public static final RegistryObject<CreativeModeTab> WILD_REACHES = TABS.register("wild_reaches", () -> FabricItemGroup.builder()
            .title(Component.translatable("itemGroup.wild_reaches"))
            .icon(() -> new ItemStack(ModBlocks.DANDELION_PUFF.asItem()))
            .displayItems((parameters, output) -> {
                for (BlockEntry<?> flower : ModBlocks.FLOWERS) {
                    output.accept(flower.asItem());
                }

                output.accept(ModBlocks.SMOOTH_CACTUS.asItem());

                for (BlockEntry<?> sweetPea : ModBlocks.SWEET_PEAS) {
                    output.accept(sweetPea.asItem());
                }

                output.accept(ModBlocks.SMALL_LILY_PAD.asItem());

                for (BlockEntry<?> lotus : ModBlocks.LOTUSES) {
                    output.accept(lotus.asItem());
                }

                output.accept(ModBlocks.SWAMP_REEDS.asItem());
                output.accept(ModBlocks.SOUR_BERRY_SPROUTS.asItem());
                output.accept(ModBlocks.CARIBOU_MOSS.asItem());
                output.accept(ModBlocks.HANGING_MOSS.asItem());

                output.accept(ModBlocks.PEAT.asItem());
                output.accept(ModBlocks.FLOWERING_GRASS.asItem());
                output.accept(ModBlocks.MOSSY_GRAVEL.asItem());
                output.accept(ModBlocks.CALTROPS.asItem());
                output.accept(ModBlocks.BASKET.asItem());
                output.accept(ModBlocks.WICKER_MAT.asItem());
                output.accept(ModBlocks.WICKER_LANTERN.asItem());
                output.accept(ModBlocks.HAZELNUT_SACK.asItem());
                output.accept(ModBlocks.SOUR_BERRY_SACK.asItem());

                for (WRWoodType woodType : ModWoodTypes.VALUES) {
                    output.accept(woodType.SAPLING.asItem());
                    output.accept(woodType.LEAVES.asItem());
                    if (woodType instanceof AppleWoodType appleWoodType) {
                        output.accept(appleWoodType.BLOSSOMING_LEAVES.asItem());
                    }
                    output.accept(woodType.LOG.asItem());
                    output.accept(woodType.STRIPPED_LOG.asItem());
                    output.accept(woodType.WOOD.asItem());
                    output.accept(woodType.STRIPPED_WOOD.asItem());
                    output.accept(woodType.PLANKS.asItem());
                    output.accept(woodType.STAIRS.asItem());
                    output.accept(woodType.SLAB.asItem());
                    output.accept(woodType.FENCE.asItem());
                    output.accept(woodType.FENCE_GATE.asItem());
                    output.accept(woodType.BUTTON.asItem());
                    output.accept(woodType.PRESSURE_PLATE.asItem());
                    output.accept(woodType.DOOR.asItem());
                    output.accept(woodType.TRAPDOOR.asItem());
                    output.accept(woodType.SIGN.asItem());
                    output.accept(woodType.CHEST.asItem());
                    output.accept(woodType.TRAPPED_CHEST.asItem());
                    output.accept(woodType.BEEHIVE.asItem());
                    output.accept(woodType.BOAT.asItem());
                }

                output.accept(ModItems.TAFFY.asItem());
                output.accept(ModItems.NOTCH_CARROT.asItem());
                output.accept(ModItems.FIDDLEHEAD.asItem());
                output.accept(ModItems.KELP_SOUP.asItem());
                output.accept(ModItems.BERRY_SORBET.asItem());
                output.accept(ModItems.SOUR_BERRIES.asItem());
                output.accept(ModItems.SOUR_BERRY_PIE.asItem());
                output.accept(ModItems.SOUR_BERRY_JAM.asItem());
                output.accept(ModItems.HAZELNUT.asItem());
                output.accept(ModItems.CANDIED_HAZELNUT.asItem());
                output.accept(ModItems.HAZELNUT_COOKIE.asItem());
                output.accept(ModItems.CACTUS_NEEDLE.asItem());

                output.accept(ModEntities.BUTTERFLY.SPAWN_EGG.asItem());
                output.accept(ModItems.BOTTLED_BUTTERFLY.asItem());

                output.accept(ModItems.FLEUR_DE_LIS_BANNER_PATTERN.asItem());
                output.accept(ModItems.FERN_BANNER_PATTERN.asItem());
                output.accept(ModItems.BUTTERFLY_BANNER_PATTERN.asItem());

                for (DyeColor color : DyeColor.values()) {
                    ItemStack wreath = new ItemStack(ModItems.WREATH.asItem());
                    wreath.set(DataComponents.DYED_COLOR, new DyedItemColor(color.getFireworkColor(), false));
                    output.accept(wreath);
                }
            })
            .build());
}
