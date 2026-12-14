// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import com.skd.wildreaches.lib.registry.DeferredRegister;
import net.minecraft.core.registries.Registries;
import com.skd.wildreaches.lib.registry.RegistryObject;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.PARTICLE_TYPE);

    public static final RegistryObject<SimpleParticleType> DANDELION_FLUFF =
            PARTICLES.register("dandelion_fluff", () -> new SimpleParticleType(false));
}
