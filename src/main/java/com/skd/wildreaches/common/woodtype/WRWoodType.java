// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.woodtype;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.block.woodset.WRBeehiveBlock;
import com.skd.wildreaches.common.block.woodset.chest.WRChestBlock;
import com.skd.wildreaches.common.block.woodset.chest.WRTrappedChestBlock;
import com.skd.wildreaches.common.block.woodset.sign.WRStandingSignBlock;
import com.skd.wildreaches.common.block.woodset.sign.WRWallSignBlock;
import com.skd.wildreaches.common.entity.WRBoat;
import com.skd.wildreaches.common.item.WRBoatItem;
import com.skd.wildreaches.core.registry.ModBlocks;
import com.skd.wildreaches.lib.registry.BlockEntry;
import com.skd.wildreaches.lib.registry.EntityEntry;
import com.skd.wildreaches.lib.registry.ItemEntry;
import com.skd.wildreaches.lib.util.DataUtil;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;

public class WRWoodType {
    public final String name;
    public final MapColor woodColor;
    public final MapColor barkColor;

    private final BlockSetType blockSetType;
    private final WoodType woodType;

    public final BlockEntry<SaplingBlock> SAPLING;
    public final BlockEntry<LeavesBlock> LEAVES;
    public final BlockEntry<RotatedPillarBlock> LOG;
    public final BlockEntry<RotatedPillarBlock> STRIPPED_LOG;
    public final BlockEntry<RotatedPillarBlock> WOOD;
    public final BlockEntry<RotatedPillarBlock> STRIPPED_WOOD;
    public final BlockEntry<Block> PLANKS;
    public final BlockEntry<StairBlock> STAIRS;
    public final BlockEntry<SlabBlock> SLAB;
    public final BlockEntry<FenceBlock> FENCE;
    public final BlockEntry<FenceGateBlock> FENCE_GATE;
    public final BlockEntry<ButtonBlock> BUTTON;
    public final BlockEntry<PressurePlateBlock> PRESSURE_PLATE;
    public final BlockEntry<DoorBlock> DOOR;
    public final BlockEntry<TrapDoorBlock> TRAPDOOR;
    public final BlockEntry<WRWallSignBlock> WALL_SIGN;
    public final BlockEntry<WRStandingSignBlock> SIGN;
    public final BlockEntry<WRChestBlock> CHEST;
    public final BlockEntry<WRTrappedChestBlock> TRAPPED_CHEST;
    public final BlockEntry<WRBeehiveBlock> BEEHIVE;
    public final EntityEntry<WRBoat> BOAT_TYPE;
    public ItemEntry<WRBoatItem> BOAT;

    public WRWoodType(String name, TreeGrower tree, MapColor woodColor, MapColor barkColor) {
        this.name = name;
        this.woodColor = woodColor;
        this.barkColor = barkColor;

        this.blockSetType = BlockSetType.register(new BlockSetType(WildReaches.MOD_ID + ":" + name));
        this.woodType = WoodType.register(new WoodType(WildReaches.MOD_ID + ":" + name, blockSetType));

        SAPLING = ModBlocks.createPlant(name + "_sapling", () -> new SaplingBlock(tree, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING).setId(BlockEntry.currentId())));
        LEAVES = WildReaches.REGISTRY_HELPER.createBlock(name + "_leaves", this::createLeaves).cutoutMippedRender().build();

        LOG = WildReaches.REGISTRY_HELPER.createBlock(name + "_log", () -> createLogBlock(woodColor, barkColor)).build();
        STRIPPED_LOG = WildReaches.REGISTRY_HELPER.createBlock("stripped_" + name + "_log", () -> createLogBlock(woodColor, woodColor)).build();
        WOOD = WildReaches.REGISTRY_HELPER.createBlock(name + "_wood", () -> createWoodBlock(barkColor)).build();
        STRIPPED_WOOD = WildReaches.REGISTRY_HELPER.createBlock("stripped_" + name + "_wood", () -> createWoodBlock(woodColor)).build();

        PLANKS = WildReaches.REGISTRY_HELPER.createBlock(name + "_planks", () -> createPlanks(woodColor)).build();
        STAIRS = WildReaches.REGISTRY_HELPER.createBlock(name + "_stairs",
                () -> new StairBlock(PLANKS.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS).setId(BlockEntry.currentId()).mapColor(woodColor))).build();
        SLAB = WildReaches.REGISTRY_HELPER.createBlock(name + "_slab",
                () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB).setId(BlockEntry.currentId()).mapColor(woodColor))).build();
        FENCE = WildReaches.REGISTRY_HELPER.createBlock(name + "_fence",
                () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE).setId(BlockEntry.currentId()).mapColor(woodColor))).build();
        FENCE_GATE = WildReaches.REGISTRY_HELPER.createBlock(name + "_fence_gate",
                () -> new FenceGateBlock(woodType, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE).setId(BlockEntry.currentId()).mapColor(woodColor))).build();

        BUTTON = WildReaches.REGISTRY_HELPER.createBlock(name + "_button",
                () -> new ButtonBlock(blockSetType, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_BUTTON).setId(BlockEntry.currentId()))).build();
        PRESSURE_PLATE = WildReaches.REGISTRY_HELPER.createBlock(name + "_pressure_plate",
                () -> new PressurePlateBlock(blockSetType, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PRESSURE_PLATE).setId(BlockEntry.currentId()))).build();

        DOOR = WildReaches.REGISTRY_HELPER.createBlock(name + "_door",
                () -> new DoorBlock(blockSetType, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR).setId(BlockEntry.currentId()))).cutoutRender().build();
        TRAPDOOR = WildReaches.REGISTRY_HELPER.createBlock(name + "_trapdoor",
                () -> new TrapDoorBlock(blockSetType, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_TRAPDOOR).setId(BlockEntry.currentId()))).cutoutRender().build();

        WALL_SIGN = WildReaches.REGISTRY_HELPER.createBlock(name + "_wall_sign",
                () -> new WRWallSignBlock(this, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_SIGN).setId(BlockEntry.currentId()))).noItemForm().build();
        SIGN = WildReaches.REGISTRY_HELPER.createBlock(name + "_sign",
                        () -> new WRStandingSignBlock(this, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SIGN).setId(BlockEntry.currentId())))
                .blockItem((block, props) -> new StandingAndWallBlockItem(block, WALL_SIGN.get(), Direction.DOWN, props.stacksTo(16).signText()), new Item.Properties()).build();

        CHEST = WildReaches.REGISTRY_HELPER.createBlock(name + "_chest",
                () -> new WRChestBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST).setId(BlockEntry.currentId())))
                .blockItem((block, props) -> new net.minecraft.world.item.BlockItem(block, props), new Item.Properties()).build();
        TRAPPED_CHEST = WildReaches.REGISTRY_HELPER.createBlock(name + "_trapped_chest",
                () -> new WRTrappedChestBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TRAPPED_CHEST).setId(BlockEntry.currentId())))
                .blockItem((block, props) -> new net.minecraft.world.item.BlockItem(block, props), new Item.Properties()).build();
        BEEHIVE = WildReaches.REGISTRY_HELPER.createBlock(name + "_beehive",
                () -> new WRBeehiveBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEEHIVE).setId(BlockEntry.currentId()))).build();

        BOAT_TYPE = WildReaches.REGISTRY_HELPER.createEntity(name + "_boat",
                EntityType.Builder.<WRBoat>of((type, level) -> new WRBoat(type, level, () -> BOAT.get()), MobCategory.MISC)
                        .sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10));
        BOAT = WildReaches.REGISTRY_HELPER.createItem(name + "_boat", props -> new WRBoatItem(this, props), new Item.Properties());
    }

    public BlockSetType getBlockSetType() {
        return blockSetType;
    }

    public WoodType getWoodType() {
        return woodType;
    }

    protected LeavesBlock createLeaves() {
        return new TintedParticleLeavesBlock(0.005F, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(BlockEntry.currentId()).mapColor(MapColor.PLANT));
    }

    protected RotatedPillarBlock createLogBlock(MapColor topColor, MapColor barkColor) {
        return new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG).setId(BlockEntry.currentId())
                .mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? topColor : barkColor));
    }

    protected RotatedPillarBlock createWoodBlock(MapColor color) {
        return new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD).setId(BlockEntry.currentId()).mapColor(color));
    }

    protected Block createPlanks(MapColor color) {
        return new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).setId(BlockEntry.currentId()).mapColor(color));
    }

    public void initFlammability() {
        DataUtil.registerFlammable(LEAVES, 30, 60);
        DataUtil.registerFlammable(LOG, 5, 5);
        DataUtil.registerFlammable(STRIPPED_LOG, 5, 5);
        DataUtil.registerFlammable(WOOD, 5, 5);
        DataUtil.registerFlammable(STRIPPED_WOOD, 5, 5);
        DataUtil.registerFlammable(PLANKS, 5, 20);
        DataUtil.registerFlammable(STAIRS, 5, 20);
        DataUtil.registerFlammable(SLAB, 5, 20);
        DataUtil.registerFlammable(FENCE, 5, 20);
        DataUtil.registerFlammable(FENCE_GATE, 5, 20);
        DataUtil.registerFlammable(BEEHIVE, 5, 20);
    }
}
