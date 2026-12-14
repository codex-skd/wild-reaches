// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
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

    private Queue<Pair<BlockEntry<?>, BlockRenderType>> renderTypes = Lists.newLinkedList();
    private Queue<Pair<EntityEntry<? extends LivingEntity>, Supplier<AttributeSupplier>>> attributeSuppliers = Lists.newLinkedList();

    public RegistryHelper(String modid) {
        this.modid = modid;
    }

    @SuppressWarnings("unchecked")
    public static <T> Registry<T> getRegistry(ResourceKey<? extends Registry<T>> registryKey) {
        Registry<?> registry = BuiltInRegistries.REGISTRY.getValue(registryKey.identifier());
        if (registry == null) {
            throw new IllegalStateException("Unknown registry " + registryKey.identifier());
        }

        return (Registry<T>) registry;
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

    /**
     * Registers every queued entry with the game registries. Registration order matters:
     * blocks go first (block entities and items reference them), then entity types (spawn
     * eggs reference them), then everything else.
     */
    public void registerAll() {
        registerRegistry(Registries.BLOCK);
        registerRegistry(Registries.ENTITY_TYPE);
        registerRegistry(Registries.MOB_EFFECT);
        registerRegistry(Registries.SOUND_EVENT);
        registerRegistry(Registries.ITEM);
        registerRegistry(Registries.BLOCK_ENTITY_TYPE);

        // Remaining registries have no ordering dependencies of their own.
        for (ResourceKey<?> key : List.copyOf(registries.keySet())) {
            registerRegistry(key);
        }
    }

    @SuppressWarnings("unchecked")
    private void registerRegistry(ResourceKey<?> key) {
        DeferredRegister<?> register = registries.get(key);
        if (register != null) {
            ((DeferredRegister<Object>) register).register();
        }
    }

    // Blocks
    public <T extends Block> BlockEntry.Builder<T> createBlock(String id, Supplier<T> constructor) {
        return new BlockEntry.Builder<T>(this, id, constructor);
    }

    public <T extends Block> BlockEntry.Builder<T> createBlock(String id, Function<BlockBehaviour.Properties, T> constructor, BlockBehaviour.Properties properties) {
        return new BlockEntry.Builder<T>(this, id, constructor, properties);
    }

    public BlockEntry.Builder<Block> createBlock(String id, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = blockKey(id);
        return new BlockEntry.Builder<Block>(this, id, () -> new Block(properties.setId(key)));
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
    public final <T extends BlockEntity> BlockEntityEntry<T> createBlockEntity(String id, FabricBlockEntityTypeBuilder.Factory<T> constructor, Supplier<? extends Block>... blockSuppliers) {
        return new BlockEntityEntry<T>(this, id, constructor, blockSuppliers);
    }

    public final <T extends BlockEntity> BlockEntityEntry<T> createBlockEntity(String id, FabricBlockEntityTypeBuilder.Factory<T> constructor, List<Supplier<? extends Block>> blockSuppliers) {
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
        attributeSuppliers.add(Pair.of(entity, supplier));
    }

    public final void registerAttributes() {
        while (!attributeSuppliers.isEmpty()) {
            var pair = attributeSuppliers.poll();
            FabricDefaultAttributeRegistry.register(pair.getLeft().get(), pair.getRight().get());
        }

        attributeSuppliers = null;
    }

    // Render types
    public final void setBlockRenderType(BlockEntry<?> blockEntry, BlockRenderType renderType) {
        if (renderTypes == null) {
            throw new IllegalStateException("Render types already initialized");
        }

        renderTypes.add(Pair.of(blockEntry, renderType));
    }

    @Environment(EnvType.CLIENT)
    public final void initRenderTypes() {
        // Minecraft 26.1 decides the block render type from the baked model material flags
        // (translucent vs cutout), so the per-block render layer registrations are no longer
        // needed. The queue is only drained to release the references.
        renderTypes.clear();
        renderTypes = null;
    }

    public enum BlockRenderType {
        SOLID, CUTOUT, CUTOUT_MIPPED, TRANSCULENT
    }

    @Environment(EnvType.CLIENT)
    public static <T extends Entity> void registerEntityRenderer(EntityEntry<T> entry, EntityRendererProvider<T> renderer) {
        EntityRenderers.register(entry.get(), renderer);
    }

    @Environment(EnvType.CLIENT)
    public static <T extends BlockEntity, S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void registerBlockEntityRenderer(BlockEntityEntry<T> entry, BlockEntityRendererProvider<T, S> renderer) {
        BlockEntityRenderers.register(entry.get(), renderer);
    }
}
