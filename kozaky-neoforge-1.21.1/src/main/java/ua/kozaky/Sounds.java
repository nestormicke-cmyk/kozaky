package ua.kozaky;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class Sounds {
    static final DeferredRegister<SoundEvent> ALL = DeferredRegister.create(Registries.SOUND_EVENT, Kozaky.ID);
    static final DeferredHolder<SoundEvent, SoundEvent> BANDURA = register("bandura");
    static final DeferredHolder<SoundEvent, SoundEvent> LITAVRY = register("litavry");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return ALL.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, name)));
    }
}
