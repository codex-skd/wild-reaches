// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.recipe.FiddleheadStewAdditionRecipe;
import com.skd.wildreaches.common.recipe.FiddleheadStewRecipe;
import com.skd.wildreaches.common.recipe.WreathRecipe;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.registries.DeferredRegister;



public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.RECIPE_SERIALIZER);

    public static final Supplier<RecipeSerializer<WreathRecipe>> WREATH = RECIPE_SERIALIZERS.register(
            "wreath",
            () -> new RecipeSerializer<>(MapCodec.unit(WreathRecipe.INSTANCE), StreamCodec.unit(WreathRecipe.INSTANCE))
    );

    public static final Supplier<RecipeSerializer<FiddleheadStewRecipe>> FIDDLEHEAD_SUSPICIOUS_STEW = RECIPE_SERIALIZERS.register(
            "fiddlehead_suspicious_stew",
            () -> new RecipeSerializer<>(MapCodec.unit(FiddleheadStewRecipe.INSTANCE), StreamCodec.unit(FiddleheadStewRecipe.INSTANCE))
    );

    public static final Supplier<RecipeSerializer<FiddleheadStewAdditionRecipe>> FIDDLEHEAD_STEW_ADDITION = RECIPE_SERIALIZERS.register(
            "fiddlehead_stew_addition",
            () -> new RecipeSerializer<>(MapCodec.unit(FiddleheadStewAdditionRecipe.INSTANCE), StreamCodec.unit(FiddleheadStewAdditionRecipe.INSTANCE))
    );

    public static void init() {
        // classloading
    }

    public static void onServerStarted(ServerStartedEvent event) {
        WreathRecipe.buildFlowerToDyeMap(event.getServer().getRecipeManager());
    }
}
