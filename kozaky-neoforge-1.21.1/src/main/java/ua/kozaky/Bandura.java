package ua.kozaky;

import com.google.gson.JsonParser;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Right click to play a random melody, right click again to stop. */
public class Bandura extends Item {
    public Bandura(Properties props) { super(props); }

    // seconds of every track, written by music.py
    private static int[] lengths() {
        try (var in = Bandura.class.getResourceAsStream("/assets/kozaky/tracks.json")) {
            var list = JsonParser.parseReader(new java.io.InputStreamReader(in)).getAsJsonObject().getAsJsonArray("bandura");
            int[] result = new int[list.size()];
            for (int i = 0; i < result.length; i++) result[i] = list.get(i).getAsInt();
            return result;
        } catch (Exception e) {
            return new int[] {1};
        }
    }

    private static ResourceLocation track(int i) {
        return ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "bandura_" + i);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel server) {
            var data = player.getPersistentData();
            long now = level.getGameTime();
            if (data.getLong("kozaky_until") > now) {
                var stop = new ClientboundStopSoundPacket(track(data.getInt("kozaky_track")), SoundSource.RECORDS);
                for (ServerPlayer other : server.players()) other.connection.send(stop);
                data.putLong("kozaky_until", 0);
            } else {
                int[] lengths = lengths();
                int i = level.random.nextInt(lengths.length);
                level.playSound(null, player, Holder.direct(SoundEvent.createVariableRangeEvent(track(i))).value(),
                        SoundSource.RECORDS, 3.0F, 1.0F);
                data.putInt("kozaky_track", i);
                data.putLong("kozaky_until", now + lengths[i] * 20L);
            }
            player.getCooldowns().addCooldown(this, 10);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
