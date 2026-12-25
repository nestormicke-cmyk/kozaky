package ua.kozaky;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class Bandura extends Item {
    // note block steps 0..24, -1 is a rest
    private static final int[][] SONGS = {
        {6,-1,9,11,13,-1,11,9,11,-1,9,6,4,-1,6,-1,9,11,13,16,13,-1,11,-1,9,11,9,6,6,-1,-1,-1},
        {13,13,17,13,18,17,13,-1,12,12,15,12,17,15,12,-1,13,17,20,18,17,15,13,12,13,-1,8,-1,13,-1,-1,-1},
        {6,-1,-1,13,-1,-1,11,-1,9,-1,-1,8,-1,-1,6,-1,9,-1,-1,16,-1,-1,13,-1,11,-1,9,-1,8,-1,6,-1}
    };

    public Bandura(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            var data = player.getPersistentData();
            if (player.isShiftKeyDown()) {
                int song = (data.getInt("kozaky_song") + 1) % SONGS.length;
                data.putInt("kozaky_song", song);
                data.putInt("kozaky_step", 0);
                player.displayClientMessage(Component.translatable("kozaky.song." + song), true);
            } else {
                data.putBoolean("kozaky_play", !data.getBoolean("kozaky_play"));
                data.putInt("kozaky_step", 0);
            }
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof Player player) || player.getMainHandItem() != stack) return;
        var data = player.getPersistentData();
        if (!data.getBoolean("kozaky_play") || player.tickCount % 5 != 0) return;
        int[] song = SONGS[data.getInt("kozaky_song") % SONGS.length];
        int step = data.getInt("kozaky_step");
        int note = song[step % song.length];
        data.putInt("kozaky_step", step + 1);
        if (note >= 0) level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.NOTE_BLOCK_GUITAR, SoundSource.RECORDS, 2.0F, (float) Math.pow(2, (note - 12) / 12.0));
    }
}
