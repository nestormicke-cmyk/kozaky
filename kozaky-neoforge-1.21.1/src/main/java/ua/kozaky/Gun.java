package ua.kozaky;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class Gun extends Item {
    private final float damage;
    private final double range;
    private final int cooldown;

    public Gun(Properties props, float damage, double range, int cooldown) {
        super(props);
        this.damage = damage;
        this.range = range;
        this.cooldown = cooldown;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) { return 72000; }

    public void shoot(Level level, Player player) {
        ItemStack gun = player.getMainHandItem();
        if (!(level instanceof ServerLevel server) || player.getCooldowns().isOnCooldown(this)) return;
        int slot = player.getInventory().findSlotMatchingItem(new ItemStack(Kozaky.KULI.get()));
        boolean free = player.getAbilities().instabuild;
        if (slot < 0 && !free) return;
        if (!free) player.getInventory().getItem(slot).shrink(1);
        HitResult hit = ProjectileUtil.getHitResultOnViewVector(player, e -> !e.isSpectator() && e.isPickable(), range);
        if (hit instanceof EntityHitResult target) target.getEntity().hurt(level.damageSources().playerAttack(player), damage + Kuznia.level(gun) * 2);
        else if (hit instanceof net.minecraft.world.phys.BlockHitResult block
                && level.getBlockState(block.getBlockPos()).getBlock() instanceof Mishen) Mishen.score(level, player, block);
        Vec3 muzzle = player.getEyePosition().add(player.getLookAngle().scale(1.6));
        server.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y - 0.2, muzzle.z, 25, 0.1, 0.1, 0.1, 0.03);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.5F, 1.8F);
        gun.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        player.getCooldowns().addCooldown(this, cooldown);
    }
}
