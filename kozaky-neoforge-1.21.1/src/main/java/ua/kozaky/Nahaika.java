package ua.kozaky;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A whip: a short burst of speed for the horse you ride. */
public class Nahaika extends Item {
    public Nahaika(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player.getVehicle() instanceof LivingEntity horse) {
            if (!level.isClientSide) {
                horse.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 2));
                level.playSound(null, player.blockPosition(), SoundEvents.LEASH_KNOT_BREAK, SoundSource.PLAYERS, 1.5F, 1.8F);
                player.getCooldowns().addCooldown(this, 160);
            }
            player.swing(hand);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
