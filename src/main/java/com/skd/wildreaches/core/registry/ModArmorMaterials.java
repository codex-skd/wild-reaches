// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.ARMOR_MATERIAL);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> FLOWERS = ARMOR_MATERIALS.register("flowers", () -> new ArmorMaterial(
            Map.of(
                    ArmorItem.Type.BOOTS, 0,
                    ArmorItem.Type.LEGGINGS, 0,
                    ArmorItem.Type.CHESTPLATE, 0,
                    ArmorItem.Type.HELMET, 0,
                    ArmorItem.Type.BODY, 0
            ),
            10,
            SoundEvents.ARMOR_EQUIP_GENERIC,
            (Supplier<Ingredient>) () -> Ingredient.of(ItemTags.FLOWERS),
            List.of(
                    new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, "flowers"), "", true),
                    new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, "flowers"), "_overlay", false)
            ),
            0.0f,
            0.0f
    ));

    public static void init() {
        // classloading
    }
}
