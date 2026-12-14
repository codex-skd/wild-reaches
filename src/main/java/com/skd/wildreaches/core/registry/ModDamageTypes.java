// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

public final class ModDamageTypes {
    // Defined in data/wild_reaches/damage_type/caltrops.json
    public static final ResourceKey<DamageType> CALTROPS = ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, "caltrops"));

    private ModDamageTypes() {
    }

    public static DamageSource caltrops(Level level) {
        var registry = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE);
        return new DamageSource(registry.wrapAsHolder(registry.getValueOrThrow(CALTROPS)));
    }
}
