// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import java.util.function.Supplier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.registries.Registries;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.effect.StickyMouthEffect;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredRegister;



public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.MOB_EFFECT);

    public static final DeferredHolder<MobEffect, MobEffect> STICKY_MOUTH = EFFECTS.register("sticky_mouth", StickyMouthEffect::new);
}
