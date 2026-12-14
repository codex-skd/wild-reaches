// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import com.skd.wildreaches.WildReaches;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;



public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.SOUND_EVENT);

    public static final Supplier<SoundEvent> DANDELION_BLOW = makeSoundEvent("item.dandelion_puff.blow");
    public static final Supplier<SoundEvent> CALTROPS_THROWN = makeSoundEvent("block.caltrops.throw");

    private static Supplier<SoundEvent> makeSoundEvent(String id) {
        return SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(
                Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, id)));
    }
}
