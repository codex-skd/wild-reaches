// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.effect.StickyMouthEffect;
import net.minecraft.world.effect.MobEffect;
import com.skd.wildreaches.lib.registry.DeferredRegister;
import com.skd.wildreaches.lib.registry.RegistryObject;



public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.MOB_EFFECT);

    public static final RegistryObject<MobEffect> STICKY_MOUTH = EFFECTS.register("sticky_mouth", StickyMouthEffect::new);
}
