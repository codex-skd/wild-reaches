package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.block.BasketBlock;
import com.skd.wildreaches.common.block.CaltropsBlock;
import com.skd.wildreaches.common.block.PeatBlock;
import com.skd.wildreaches.common.block.PeatFarmBlock;
import com.skd.wildreaches.common.block.WickerLanternBlock;
import com.skd.wildreaches.common.block.fruit.AppleBlock;
import com.skd.wildreaches.common.block.fruit.HazelnutBlock;
import com.skd.wildreaches.common.block.plant.AlpineFlowerBlock;
import com.skd.wildreaches.common.block.plant.CactusFlowerBlock;
import com.skd.wildreaches.common.block.plant.CaribouMossBlock;
import com.skd.wildreaches.common.block.plant.CaribouMossWallBlock;
import com.skd.wildreaches.common.block.plant.HangingMossBlock;
import com.skd.wildreaches.common.block.plant.SaxifrageBlock;
import com.skd.wildreaches.common.block.plant.SmallLilyPadBlock;
import com.skd.wildreaches.common.block.plant.SmoothCactusBlock;
import com.skd.wildreaches.common.block.plant.SourBerryBushBlock;
import com.skd.wildreaches.common.block.plant.SourBerrySproutBlock;
import com.skd.wildreaches.common.block.plant.SwampReedsBlock;
import com.skd.wildreaches.common.block.plant.SweetPeasBlock;
import com.skd.wildreaches.common.block.plant.TIFlowerBlock;
import com.skd.wildreaches.common.block.plant.TIFlowerBlock.StewEffect;
import com.skd.wildreaches.common.block.plant.TILilyPadBlock;
import com.skd.wildreaches.common.block.plant.WaterFlagBlock;
import com.skd.wildreaches.common.item.block.BasketItem;
import com.skd.wildreaches.common.item.block.CaltropsItem;
import com.skd.wildreaches.common.item.block.DandelionPuffItem;
import com.skd.wildreaches.common.item.block.SmallLilypadItem;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import com.skd.wildreaches.lib.registry.BlockEntry;
import com.skd.wildreaches.lib.util.DataUtil;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import net.minecraftforge.registries.ForgeRegistries;

@SuppressWarnings({"unused", "deprecation"})
public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = WildReaches.REGISTRY_HELPER.getOrCreateRegistry(ForgeRegistries.BLOCKS);

    // Small flowers
    public static final BlockEntry<?> DANDELION_PUFF = createPlant("dandelion_puff", () -> new TIFlowerBlock(StewEffect.SATURATION), DandelionPuffItem::new);

    // Plain flowers
    public static final BlockEntry<?> CHICORY = createPlant("chicory", () -> new TIFlowerBlock(StewEffect.SPEED));
    public static final BlockEntry<?> YARROW = createPlant("yarrow", () -> new TIFlowerBlock(StewEffect.NIGHT_VISION));
    public static final BlockEntry<?> DAFFODIL = createPlant("daffodil", () -> new TIFlowerBlock(StewEffect.BLINDNESS));

    // Forest flowers
    public static final BlockEntry<?> YELLOW_PRIMROSE = createPlant("yellow_primrose", () -> new TIFlowerBlock(StewEffect.STRENGTH));
    public static final BlockEntry<?> PINK_PRIMROSE = createPlant("pink_primrose", () -> new TIFlowerBlock(StewEffect.STRENGTH));
    public static final BlockEntry<?> PURPLE_PRIMROSE = createPlant("purple_primrose", () -> new TIFlowerBlock(StewEffect.STRENGTH));
    public static final BlockEntry<?> FOXGLOVE = createPlant("foxglove", () -> new TIFlowerBlock(StewEffect.POISON));
    public static final BlockEntry<?> WILD_GARLIC = createPlant("wild_garlic", () -> new TIFlowerBlock(StewEffect.SATURATION));

    // Savanna flowers
    public static final BlockEntry<?> MARIGOLD = createPlant("marigold", () -> new TIFlowerBlock(StewEffect.REGENERATION));
    public static final BlockEntry<?> SNAPDRAGON = createPlant("snapdragon", () -> new TIFlowerBlock(StewEffect.HASTE));
    public static final BlockEntry<?> BLUE_IRIS = createPlant("blue_iris", () -> new TIFlowerBlock(StewEffect.INVISIBILITY));
    public static final BlockEntry<?> PURPLE_IRIS = createPlant("purple_iris", () -> new TIFlowerBlock(StewEffect.INVISIBILITY));
    public static final BlockEntry<?> BLACK_IRIS = createPlant("black_iris", () -> new TIFlowerBlock(StewEffect.INVISIBILITY));
    public static final BlockEntry<TallFlowerBlock> OLEANDER = createTallPlant("oleander");
    public static final BlockEntry<TallFlowerBlock> SAGE = createTallPlant("sage");

    // Alpine flowers
    public static final BlockEntry<?> ALPINE_PINK = createPlant("alpine_pink", () -> new AlpineFlowerBlock(StewEffect.SLOWNESS));
    public static final BlockEntry<?> ASTER = createPlant("aster", () -> new AlpineFlowerBlock(StewEffect.NIGHT_VISION));
    public static final BlockEntry<?> GENTIAN = createPlant("gentian", () -> new AlpineFlowerBlock(StewEffect.WEAKNESS));
    public static final BlockEntry<?> EDELWEISS = createPlant("edelweiss", () -> new AlpineFlowerBlock(StewEffect.HASTE));
    public static final BlockEntry<?> YELLOW_SAXIFRAGE = createPlant("yellow_saxifrage", SaxifrageBlock::new);
    public static final BlockEntry<?> MAGENTA_SAXIFRAGE = createPlant("magenta_saxifrage", SaxifrageBlock::new);

    // Swamp flowers
    public static final BlockEntry<?> FORGET_ME_NOT = createPlant("forget_me_not", () -> new TIFlowerBlock(StewEffect.SLOWNESS));
    public static final BlockEntry<?> GLOBEFLOWER = createPlant("globeflower", () -> new TIFlowerBlock(StewEffect.RESISTANCE));
    public static final BlockEntry<WaterFlagBlock> WATER_FLAG = createTallWaterloggablePlant("water_flag");

    // Arctic flowers
    public static final BlockEntry<?> HEATHER = createPlant("heather", () -> new TIFlowerBlock(StewEffect.SPEED));
    public static final BlockEntry<?> WHITE_DRYAD = createPlant("white_dryad", () -> new TIFlowerBlock(StewEffect.SLOWNESS));
    public static final BlockEntry<TallFlowerBlock> FIREWEED = createTallPlant("fireweed");
    public static final BlockEntry<TallFlowerBlock> WHITE_RHODODENDRON = createTallPlant("white_rhododendron");

    // Cacti
    public static final BlockEntry<CactusFlowerBlock> CACTUS_FLOWER = createPlant("cactus_flower", CactusFlowerBlock::new);
    public static final BlockEntry<SmoothCactusBlock> SMOOTH_CACTUS = WildReaches.REGISTRY_HELPER.createBlock("smooth_cactus", SmoothCactusBlock::new).build();

    public static final List<BlockEntry<?>> FLOWERS = List.of(
            DANDELION_PUFF, CHICORY, YARROW, DAFFODIL, YELLOW_PRIMROSE, PINK_PRIMROSE, PURPLE_PRIMROSE, FOXGLOVE, WILD_GARLIC,
            MARIGOLD, SNAPDRAGON, BLUE_IRIS, PURPLE_IRIS, BLACK_IRIS, OLEANDER, SAGE, ALPINE_PINK, ASTER, GENTIAN, EDELWEISS,
            YELLOW_SAXIFRAGE, MAGENTA_SAXIFRAGE, FORGET_ME_NOT, GLOBEFLOWER, WATER_FLAG, HEATHER, WHITE_DRYAD, FIREWEED,
            WHITE_RHODODENDRON, CACTUS_FLOWER
    );

    // Sweet peas
    public static final List<BlockEntry<SweetPeasBlock>> SWEET_PEAS =
            Stream.of("white", "pink", "red", "magenta", "purple", "blue", "light_blue")
                    .map(ModBlocks::createSweetPeas)
                    .toList();

    // Lily pads
    public static final BlockEntry<SmallLilyPadBlock> SMALL_LILY_PAD = WildReaches.REGISTRY_HELPER.createBlock("small_lilypad", SmallLilyPadBlock::new)
            .blockItem(SmallLilypadItem::new, new Item.Properties()).build();

    public static final BlockEntry<TILilyPadBlock> PINK_LOTUS = createLotus("pink");
    public static final BlockEntry<TILilyPadBlock> WHITE_LOTUS = createLotus("white");
    public static final BlockEntry<TILilyPadBlock> YELLOW_LOTUS = createLotus("yellow");
    public static final List<BlockEntry<TILilyPadBlock>> LOTUSES = List.of(PINK_LOTUS, WHITE_LOTUS, YELLOW_LOTUS);

    // Fruits
    public static final BlockEntry<AppleBlock> APPLE = WildReaches.REGISTRY_HELPER.createBlock("apple", AppleBlock::new).noItemForm().build();
    public static final BlockEntry<HazelnutBlock> HAZELNUT = WildReaches.REGISTRY_HELPER.createBlock("hazelnut", HazelnutBlock::new).noItemForm().build();

    // Other vegetation
    public static final BlockEntry<SwampReedsBlock> SWAMP_REEDS = createPlant("swamp_reeds", SwampReedsBlock::new);

    public static final BlockEntry<SourBerrySproutBlock> SOUR_BERRY_SPROUTS = WildReaches.REGISTRY_HELPER.createBlock("sour_berry_sprouts", SourBerrySproutBlock::new).build();
    public static final BlockEntry<SourBerryBushBlock> SOUR_BERRY_BUSH = WildReaches.REGISTRY_HELPER.createBlock("sour_berry_bush", SourBerryBushBlock::new).noItemForm().build();

    public static final BlockEntry<CaribouMossWallBlock> CARIBOU_MOSS_WALL = WildReaches.REGISTRY_HELPER.createBlock("caribou_moss_wall", CaribouMossWallBlock::new).noItemForm().build();
    public static final BlockEntry<CaribouMossBlock> CARIBOU_MOSS = WildReaches.REGISTRY_HELPER.createBlock("caribou_moss", CaribouMossBlock::new)
            .wallOrFloorItem(CARIBOU_MOSS_WALL, new Item.Properties(), Direction.DOWN).build();

    public static final BlockEntry<HangingMossBlock> HANGING_MOSS = WildReaches.REGISTRY_HELPER.createBlock("hanging_moss", HangingMossBlock::new).build();

    // Other blocks
    public static final BlockEntry<PeatBlock> PEAT = WildReaches.REGISTRY_HELPER.createBlock("peat", PeatBlock::new).build();
    public static final BlockEntry<PeatFarmBlock> TILLED_PEAT = WildReaches.REGISTRY_HELPER.createBlock("tilled_peat", PeatFarmBlock::new).noItemForm().build();
    public static final BlockEntry<GrassBlock> FLOWERING_GRASS = WildReaches.REGISTRY_HELPER.createBlock("flowering_grass", GrassBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.GRASS_BLOCK)).cutoutMippedRender().build();
    public static final BlockEntry<Block> MOSSY_GRAVEL = WildReaches.REGISTRY_HELPER.createBlock("mossy_gravel", BlockBehaviour.Properties.ofFullCopy(Blocks.GRAVEL)).build();
    public static final BlockEntry<CaltropsBlock> CALTROPS = WildReaches.REGISTRY_HELPER.createBlock("caltrops", CaltropsBlock::new).blockItem(CaltropsItem::new, new Item.Properties()).cutoutRender().build();
    public static final BlockEntry<BasketBlock> BASKET = WildReaches.REGISTRY_HELPER.createBlock("basket", BasketBlock::new).blockItem(BasketItem::new, new Item.Properties()).build();
    public static final BlockEntry<CarpetBlock> WICKER_MAT = WildReaches.REGISTRY_HELPER.createBlock("wicker_mat", CarpetBlock::new, BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BROWN).strength(0.1F).sound(SoundType.WOOL).noOcclusion()).build();
    public static final BlockEntry<WickerLanternBlock> WICKER_LANTERN = WildReaches.REGISTRY_HELPER.createBlock("wicker_lantern", WickerLanternBlock::new).cutoutRender().build();

    public static final BlockEntry<Block> HAZELNUT_SACK = WildReaches.REGISTRY_HELPER.createBlock("hazelnut_sack", BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BROWN).strength(0.5F).sound(SoundType.WOOL)).build();
    public static final BlockEntry<Block> SOUR_BERRY_SACK = WildReaches.REGISTRY_HELPER.createBlock("sour_berry_sack", BlockBehaviour.Properties.of()
            .mapColor(MapColor.TERRACOTTA_ORANGE).strength(0.5F).sound(SoundType.WOOL)).build();

    static {
        createFlowerPot("caribou_moss", CARIBOU_MOSS);
    }

    public static <T extends Block> BlockEntry<T> createPlant(String id, Supplier<T> constructor) {
        return createPlant(id, constructor, null);
    }

    public static <T extends Block> BlockEntry<T> createPlant(String id, Supplier<T> constructor, BiFunction<Block, Item.Properties, ? extends BlockItem> blockItemConstructor) {
        var builder = WildReaches.REGISTRY_HELPER.createBlock(id, constructor);
        if (blockItemConstructor != null) {
            builder.blockItem(blockItemConstructor, new Item.Properties());
        }
        var plant = builder.build();
        createFlowerPot(id, plant);
        return plant;
    }

    public static BlockEntry<TallFlowerBlock> createTallPlant(String id) {
        var plant = WildReaches.REGISTRY_HELPER.createBlock(id, TallFlowerBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.ROSE_BUSH))
                .tallBlockItem(new Item.Properties()).build();
        createFlowerPot(id, plant);
        return plant;
    }

    public static BlockEntry<WaterFlagBlock> createTallWaterloggablePlant(String id) {
        var plant = WildReaches.REGISTRY_HELPER.createBlock(id, WaterFlagBlock::new)
                .tallBlockItem(new Item.Properties()).build();
        createFlowerPot(id, plant);
        return plant;
    }

    private static void createFlowerPot(String id, Supplier<? extends Block> plantSupplier) {
        WildReaches.REGISTRY_HELPER.<FlowerPotBlock>createBlock("potted_" + id, props -> new FlowerPotBlock(plantSupplier.get(), props), BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT)).noItemForm().build();
    }

    private static BlockEntry<TILilyPadBlock> createLotus(String color) {
        return WildReaches.REGISTRY_HELPER.createBlock(color + "_lotus", TILilyPadBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.LILY_PAD)).build();
    }

    private static BlockEntry<SweetPeasBlock> createSweetPeas(String color) {
        return WildReaches.REGISTRY_HELPER.createBlock(color + "_sweet_peas", SweetPeasBlock::new).build();
    }

    public static void initFlammability() {
        for (BlockEntry<?> flower : FLOWERS) {
            DataUtil.registerFlammable(flower, 60, 100);
        }

        for (BlockEntry<SweetPeasBlock> sweetPea : SWEET_PEAS) {
            DataUtil.registerFlammable(sweetPea, 15, 100);
        }

        for (WRWoodType woodType : ModWoodTypes.VALUES) {
            woodType.initFlammability();
        }

        DataUtil.registerFlammable(WICKER_MAT, 60, 20);
    }
}
