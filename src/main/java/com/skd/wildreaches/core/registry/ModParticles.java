// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(ForgeRegistries.PARTICLE_TYPES);

    public static final RegistryObject<SimpleParticleType> DANDELION_FLUFF =
            PARTICLES.register("dandelion_fluff", () -> new SimpleParticleType(false));
}
