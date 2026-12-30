package ua.kozaky;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/** A lasso: pulls a creature up to 12 blocks away and slows it. */
public class Arkan extends Item {
    public Arkan(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide
                && ProjectileUtil.getHitResultOnViewVector(player, e -> e instanceof LivingEntity, 12) instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target) {
            var pull = player.position().subtract(target.position()).normalize().scale(1.2);
            target.setDeltaMovement(pull.x, 0.35, pull.z);
            target.hurtMarked = true;
            if (target instanceof net.minecraft.world.entity.animal.horse.AbstractHorse horse && !horse.isTamed()) {
                horse.tameWithName(player);
            }
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3));
            player.getCooldowns().addCooldown(this, 100);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
