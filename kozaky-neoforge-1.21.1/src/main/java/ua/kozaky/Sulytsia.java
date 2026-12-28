package ua.kozaky;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** A short throwing spear. */
public class Sulytsia extends Item {
    public Sulytsia(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            Arrow spear = new Arrow(level, player, new ItemStack(Items.ARROW), null);
            spear.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.0F, 0.8F);
            spear.setBaseDamage(4.5);
            spear.pickup = AbstractArrow.Pickup.DISALLOWED;
            level.addFreshEntity(spear);
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.2F);
            player.getCooldowns().addCooldown(this, 20);
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
