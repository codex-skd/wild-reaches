// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import com.skd.wildreaches.WildReaches;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.neoforge.registries.DeferredRegister;



public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.PARTICLE_TYPE);

    public static final Supplier<SimpleParticleType> DANDELION_FLUFF =
            PARTICLES.register("dandelion_fluff", () -> new SimpleParticleType(false));
}
