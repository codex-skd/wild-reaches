// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import com.skd.wildreaches.lib.registry.DeferredRegister;
import net.minecraft.core.registries.Registries;
import com.skd.wildreaches.lib.registry.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.SOUND_EVENT);

    public static final RegistryObject<SoundEvent> DANDELION_BLOW = makeSoundEvent("item.dandelion_puff.blow");
    public static final RegistryObject<SoundEvent> CALTROPS_THROWN = makeSoundEvent("block.caltrops.throw");

    private static RegistryObject<SoundEvent> makeSoundEvent(String id) {
        return SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, id)));
    }
}
