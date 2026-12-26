package ua.kozaky;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Shoe a horse to make it faster for ten minutes. */
public class Pidkova extends Item {
    public Pidkova(Properties props) { super(props); }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof AbstractHorse)) return InteractionResult.PASS;
        if (!player.level().isClientSide) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 12000, 1));
            target.playSound(SoundEvents.ANVIL_USE, 0.5F, 1.6F);
            if (!player.getAbilities().instabuild) player.getItemInHand(hand).shrink(1);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }
}
