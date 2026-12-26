package ua.kozaky;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Jab with the left button; hold the right one and ride at the enemy to charge. */
public class Spys extends SwordItem {
    public Spys(Properties props) { super(Tiers.IRON, props); }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.SPEAR; }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) { return 72000; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.getPersistentData().remove("kozaky_x");
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel) || !(user instanceof Player player)) return;
        var data = player.getPersistentData();
        double speed = data.contains("kozaky_x")
                ? Math.hypot(player.getX() - data.getDouble("kozaky_x"), player.getZ() - data.getDouble("kozaky_z")) : 0;
        data.putDouble("kozaky_x", player.getX());
        data.putDouble("kozaky_z", player.getZ());
        if (speed < 0.18) return;
        var tip = player.getEyePosition().add(player.getLookAngle().scale(2.8));
        var area = new net.minecraft.world.phys.AABB(tip, tip).inflate(1.2);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player && e != player.getVehicle())) {
            if (target.hurt(level.damageSources().playerAttack(player), (float) Math.min(24, 4 + speed * 22))) {
                target.knockback(1.0, player.getX() - target.getX(), player.getZ() - target.getZ());
            }
        }
    }
}
