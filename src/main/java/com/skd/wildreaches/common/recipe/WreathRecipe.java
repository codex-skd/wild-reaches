// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.recipe;

import com.skd.wildreaches.core.registry.ModItems;
import com.skd.wildreaches.core.registry.ModRecipes;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WreathRecipe extends CustomRecipe {
    public static final WreathRecipe INSTANCE = new WreathRecipe();

    public static final Map<Item, DyeItem> FLOWER_TO_DYE_MAP = new ConcurrentHashMap<>();
    private static volatile boolean mapBuilt = false;

    public WreathRecipe() {
    }

    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    public static void buildFlowerToDyeMap(RecipeManager recipeManager) {
        if (recipeManager == null) {
            return;
        }
        FLOWER_TO_DYE_MAP.clear();

        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(BlockItemTags.SMALL_FLOWERS.item())) {
            Item flower = holder.value();
            CraftingInput input = CraftingInput.of(1, 1, List.of(new ItemStack(flower)));
            for (RecipeHolder<?> recipe : recipeManager.getRecipes()) {
                if (!(recipe.value() instanceof CraftingRecipe craftingRecipe)) {
                    continue;
                }
                try {
                    if (!craftingRecipe.matches(input, null)) {
                        continue;
                    }
                    ItemStack result = craftingRecipe.assemble(input);
                    if (result.getItem() instanceof DyeItem dye) {
                        FLOWER_TO_DYE_MAP.put(flower, dye);
                        break;
                    }
                } catch (Exception ignored) {
                    // Recipes that need a level cannot be probed here.
                }
            }
        }
        mapBuilt = true;
    }

    public static void ensureMap(Level level) {
        if (!mapBuilt && level != null) {
            try {
                if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) buildFlowerToDyeMap(serverLevel.getServer().getRecipeManager());
            } catch (Exception ignored) {
                // fall back to white dye per flower
            }
        }
    }

    @Override
    public boolean matches(@NotNull CraftingInput input, @NotNull Level level) {
        ensureMap(level);
        int numFlowers = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.is(BlockItemTags.SMALL_FLOWERS.item())) {
                numFlowers++;
            } else if (!stack.isEmpty()) {
                return false;
            }
        }

        if (numFlowers == 4) {
            for (int row = 0; row < input.height() - 1; row++) {
                for (int col = 0; col < input.width() - 1; col++) {
                    int i = row * input.width() + col;
                    if (!input.getItem(i).isEmpty()) {
                        return !input.getItem(i + 1).isEmpty()
                                && !input.getItem(i + input.width()).isEmpty()
                                && !input.getItem(i + input.width() + 1).isEmpty();
                    }
                }
            }
        }

        return false;
    }

    @NotNull
    @Override
    public ItemStack assemble(@NotNull CraftingInput input) {
        List<DyeItem> dyes = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                DyeItem dye = FLOWER_TO_DYE_MAP.getOrDefault(stack.getItem(), (DyeItem) Items.DYE.white());
                dyes.add(dye);
            }
        }

        ItemStack output = DyedItemColor.applyDyes(ModItems.WREATH.makeStack(), dyes.stream().map(dye -> {
                    String path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(dye).getPath();
                    return java.util.Arrays.stream(net.minecraft.world.item.DyeColor.values())
                            .filter(color -> path.equals(color.getName().toLowerCase(java.util.Locale.ROOT) + "_dye"))
                            .findFirst().orElse(net.minecraft.world.item.DyeColor.WHITE);
                }).toList());
        DyedItemColor color = output.get(DataComponents.DYED_COLOR);
        if (color != null) {
            output.set(DataComponents.DYED_COLOR, new DyedItemColor(color.rgb()));
        }
        return output;
    }

    @NotNull
    @Override
    public RecipeSerializer<? extends net.minecraft.world.item.crafting.CustomRecipe> getSerializer() {
        return ModRecipes.WREATH.get();
    }
}
