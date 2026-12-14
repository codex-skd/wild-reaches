// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("FieldCanBeLocal")
public class DandelionFluffParticle extends SingleQuadParticle {
    private static final float PARTICLE_SCALE_FOR_ONE_BLOCK = 0.5f;
    private static final float BASE_SIZE = 0.2f;

    public DandelionFluffParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprite) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, sprite.get(level.getRandom()));

        quadSize = PARTICLE_SCALE_FOR_ONE_BLOCK * BASE_SIZE;
        setSize(BASE_SIZE, BASE_SIZE);

        lifetime = (int) (20.0F / (random.nextFloat() * 0.9F + 0.1F));
        gravity = 0.05f;
    }

    @NotNull
    @Override
    protected Layer getLayer() {
        return Layer.OPAQUE;
    }

    public record Factory(SpriteSet sprite) implements ParticleProvider<SimpleParticleType> {
        @Override
        public @NotNull Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level,
                                                double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
                                                @NotNull RandomSource random) {
            return new DandelionFluffParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, sprite);
        }
    }
}
