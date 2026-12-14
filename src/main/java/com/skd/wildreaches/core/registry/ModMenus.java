// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.menu.BasketMenu;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import com.skd.wildreaches.lib.registry.DeferredRegister;
import net.minecraft.core.registries.Registries;
import com.skd.wildreaches.lib.registry.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.MENU);

    public static final RegistryObject<MenuType<BasketMenu>> BASKET =
            MENUS.register("basket", () -> new MenuType<>(BasketMenu::new, FeatureFlags.VANILLA_SET));
}
