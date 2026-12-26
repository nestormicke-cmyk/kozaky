package ua.kozaky;

import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Right click: a random melody. Shift + right click: silence. */
public class Bandura extends Item {
    public Bandura(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel server) {
            var stop = new ClientboundStopSoundPacket(Sounds.BANDURA.getId(), SoundSource.RECORDS);
            for (ServerPlayer other : server.players()) other.connection.send(stop);
            if (!player.isShiftKeyDown()) {
                level.playSound(null, player, Sounds.BANDURA.get(), SoundSource.RECORDS, 3.0F, 1.0F);
            }
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
