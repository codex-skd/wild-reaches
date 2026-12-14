// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import com.google.common.collect.Maps;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier;
import net.minecraftforge.client.event.RegisterNamedRenderTypesEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.function.Function;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public class RegistryHelper {
    public final String modid;
    private final Map<ResourceKey<?>, DeferredRegister<?>> registries = Maps.newHashMap();

    private Queue<Pair<Identifier, BlockRenderType>> renderTypes = com.google.common.collect.Lists.newLinkedList();
    private Queue<Pair<EntityEntry<? extends LivingEntity>, Supplier<AttributeSupplier>>> attributeSuppliers = com.google.common.collect.Lists.newLinkedList();

    public RegistryHelper(String modid) {
        this.modid = modid;

        BusGroup modBusGroup = FMLJavaModLoadingContext.get().getModBusGroup();
        EntityAttributeCreationEvent.BUS.addListener(this::onAttributeCreation);
        FMLClientSetupEvent.getBus(modBusGroup).addListener(event -> event.enqueueWork(this::initRenderTypes));
        RegisterNamedRenderTypesEvent.BUS.addListener(this::registerNamedRenderTypes);
    }

    public ResourceKey<Item> itemKey(String id) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(modid, id));
    }

    public ResourceKey<Block> blockKey(String id) {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(modid, id));
    }

    public Item.Properties itemProperties(String id) {
        return new Item.Properties().setId(itemKey(id));
    }

    @SuppressWarnings("unchecked")
    public <T> DeferredRegister<T> getOrCreateRegistry(ResourceKey<? extends Registry<T>> registryKey) {
        DeferredRegister<?> register = registries.get(registryKey);
        if (register == null) {
            register = DeferredRegister.create(registryKey, modid);
            registries.put(registryKey, register);
        }

        return (DeferredRegister<T>) register;
    }

    public <T> DeferredRegister<T> getOrCreateRegistry(IForgeRegistry<T> registry) {
        return getOrCreateRegistry(registry.getRegistryKey());
    }

    // Blocks
    public <T extends Block> BlockEntry.Builder<T> createBlock(String id, Supplier<T> constructor) {
        return new BlockEntry.Builder<T>(this, id, constructor);
    }

    public <T extends Block> BlockEntry.Builder<T> createBlock(String id, Function<BlockBehaviour.Properties, T> constructor, BlockBehaviour.Properties properties) {
        return new BlockEntry.Builder<T>(this, id, constructor, properties);
    }

    public BlockEntry.Builder<Block> createBlock(String id, BlockBehaviour.Properties properties) {
        return new BlockEntry.Builder<Block>(this, id, Block::new, properties);
    }

    // Items
    public <T extends Item> ItemEntry<T> createItem(String id, Supplier<T> constructor) {
        return new ItemEntry<T>(this, id, constructor);
    }

    public <T extends Item> ItemEntry<T> createItem(String id, Function<Item.Properties, T> constructor, Item.Properties props) {
        return new ItemEntry<T>(this, id, () -> constructor.apply(props.setId(itemKey(id))));
    }

    public ItemEntry<Item> createItem(String id, Item.Properties props) {
        return new ItemEntry<Item>(this, id, () -> new Item(props.setId(itemKey(id))));
    }

    public ItemEntry<Item> createItem(String id) {
        return createItem(id, itemProperties(id));
    }

    public ItemEntry<Item> createFood(String id, FoodProperties props) {
        return createItem(id, itemProperties(id).food(props));
    }

    public <T extends Mob> ItemEntry<SpawnEggItem> createSpawnEgg(String entityId, Supplier<EntityType<T>> entityType) {
        String id = entityId + "_spawn_egg";
        return createItem(id, () -> new SpawnEggItem(itemProperties(id).spawnEgg(entityType.get())));
    }

    // Block entities
    @SafeVarargs
    public final <T extends BlockEntity> BlockEntityEntry<T> createBlockEntity(String id, BlockEntitySupplier<T> constructor, Supplier<? extends Block>... blockSuppliers) {
        return new BlockEntityEntry<T>(this, id, constructor, blockSuppliers);
    }

    public final <T extends BlockEntity> BlockEntityEntry<T> createBlockEntity(String id, BlockEntitySupplier<T> constructor, List<Supplier<? extends Block>> blockSuppliers) {
        return new BlockEntityEntry<T>(this, id, constructor, blockSuppliers);
    }

    // Entities
    public final <T extends Entity> EntityEntry<T> createEntity(String id, EntityType.Builder<T> builder) {
        return new EntityEntry<T>(this, id, builder);
    }

    public final <T extends Mob> MobEntry.Builder<T> createMob(String id, EntityType.Builder<T> builder) {
        return new MobEntry.Builder<T>(this, id, builder);
    }

    public final <T extends Mob> void setEntityAttributes(EntityEntry<? extends LivingEntity> entity, Supplier<AttributeSupplier> supplier) {
        if (attributeSuppliers == null) {
            throw new IllegalStateException("Entity attributes already initialized");
        }

        attributeSuppliers.add(Pair.of(entity, supplier));
    }

    public final void onAttributeCreation(EntityAttributeCreationEvent event) {
        while (!attributeSuppliers.isEmpty()) {
            var pair = attributeSuppliers.poll();
            event.put(pair.getLeft().get(), pair.getRight().get());
        }

        attributeSuppliers = null;
    }

    // Render types
    public final void setBlockRenderType(BlockEntry<?> blockEntry, BlockRenderType renderType) {
        if (renderTypes == null) {
            throw new IllegalStateException("Render types already initialized");
        }

        renderTypes.add(Pair.of(blockEntry.block.getId(), renderType));
    }

    private final void registerNamedRenderTypes(RegisterNamedRenderTypesEvent event) {
        while (!renderTypes.isEmpty()) {
            var pair = renderTypes.poll();
            Identifier id = pair.getLeft();
            event.register(id, pair.getRight().layer(), net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(id));
        }
    }

    public final void initRenderTypes() {
        renderTypes = null;
    }

    public enum BlockRenderType {
        SOLID, CUTOUT, CUTOUT_MIPPED, TRANSCULENT;

        public net.minecraft.client.renderer.chunk.ChunkSectionLayer layer() {
            return switch (this) {
                case SOLID, CUTOUT_MIPPED -> net.minecraft.client.renderer.chunk.ChunkSectionLayer.SOLID;
                case CUTOUT -> net.minecraft.client.renderer.chunk.ChunkSectionLayer.CUTOUT;
                case TRANSCULENT -> net.minecraft.client.renderer.chunk.ChunkSectionLayer.TRANSLUCENT;
            };
        }
    }
}
