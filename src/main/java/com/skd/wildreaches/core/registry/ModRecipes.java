// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.recipe.FiddleheadStewAdditionRecipe;
import com.skd.wildreaches.common.recipe.FiddleheadStewRecipe;
import com.skd.wildreaches.common.recipe.WreathRecipe;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.RECIPE_SERIALIZER);

    public static final Supplier<SimpleCraftingRecipeSerializer<WreathRecipe>> WREATH = RECIPE_SERIALIZERS.register(
            "wreath",
            () -> new SimpleCraftingRecipeSerializer<>(WreathRecipe::new)
    );

    public static final Supplier<SimpleCraftingRecipeSerializer<FiddleheadStewRecipe>> FIDDLEHEAD_SUSPICIOUS_STEW = RECIPE_SERIALIZERS.register(
            "fiddlehead_suspicious_stew",
            () -> new SimpleCraftingRecipeSerializer<>(FiddleheadStewRecipe::new)
    );

    public static final Supplier<SimpleCraftingRecipeSerializer<FiddleheadStewAdditionRecipe>> FIDDLEHEAD_STEW_ADDITION = RECIPE_SERIALIZERS.register(
            "fiddlehead_stew_addition",
            () -> new SimpleCraftingRecipeSerializer<>(FiddleheadStewAdditionRecipe::new)
    );

    public static void init() {
        // classloading
    }

    public static void onServerStarted(ServerStartedEvent event) {
        RegistryAccess access = event.getServer().registryAccess();
        WreathRecipe.buildFlowerToDyeMap(event.getServer().getRecipeManager(), access);
    }
}
