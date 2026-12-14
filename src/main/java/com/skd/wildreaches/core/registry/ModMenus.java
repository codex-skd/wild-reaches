// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.menu.BasketMenu;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;



public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.MENU);

    public static final Supplier<MenuType<BasketMenu>> BASKET =
            MENUS.register("basket", () -> new MenuType<>(BasketMenu::new, FeatureFlags.VANILLA_SET));
}
