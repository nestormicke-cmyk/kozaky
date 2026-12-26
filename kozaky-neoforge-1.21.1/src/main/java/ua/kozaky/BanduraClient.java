package ua.kozaky;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.PacketDistributor;

/** Client side of the bandura: at most one song per musician. */
class BanduraClient {
    private static final Map<Integer, SoundInstance> PLAYING = new HashMap<>();

    private static ResourceLocation track(int i) {
        return ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "bandura_" + i);
    }

    static void toggle() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        SoundInstance current = PLAYING.get(mc.player.getId());
        int next = -1;
        if (current == null || !mc.getSoundManager().isActive(current)) {
            int count = 0;
            while (mc.getSoundManager().getSoundEvent(track(count)) != null) count++;
            if (count == 0) return;
            next = mc.player.getRandom().nextInt(count);
        }
        PacketDistributor.sendToServer(new BanduraPlay(next));
    }

    static void receive(int entityId, int track) {
        Minecraft mc = Minecraft.getInstance();
        SoundInstance old = PLAYING.remove(entityId);
        if (old != null) mc.getSoundManager().stop(old);
        if (track < 0 || mc.level == null) return;
        var musician = mc.level.getEntity(entityId);
        if (musician == null) return;
        var sound = new EntityBoundSoundInstance(SoundEvent.createVariableRangeEvent(track(track)),
                SoundSource.RECORDS, 3.0F, 1.0F, musician, mc.level.random.nextLong());
        mc.getSoundManager().play(sound);
        PLAYING.put(entityId, sound);
    }
}
