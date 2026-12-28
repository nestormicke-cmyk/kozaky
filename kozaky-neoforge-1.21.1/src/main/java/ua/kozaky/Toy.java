package ua.kozaky;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** The smoking pipe: use it by hand, or wear it in the mouth slot. */
public class Toy extends Item implements ICurioItem {
    public Toy(Properties props, boolean unused) { super(props); }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.TOOT_HORN; }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) { return 45; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.15F, 0.6F);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level instanceof ServerLevel server) exhale(server, entity, 18);
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(this, 60);
            // with tobacco in the pockets the smoke also restores strength
            int slot = player.getInventory().findSlotMatchingItem(new ItemStack(Kozaky.TIUTIUN.get()));
            if (!level.isClientSide && slot >= 0) {
                player.getInventory().getItem(slot).shrink(1);
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 160, 0));
            }
        }
        return stack;
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        LivingEntity entity = context.entity();
        // one short puff every 75 seconds
        int time = entity.tickCount % 1500;
        if (entity.level() instanceof ServerLevel server && time < 30 && time % 10 == 0) exhale(server, entity, 4);
    }

    private static void exhale(ServerLevel level, LivingEntity entity, int count) {
        Vec3 look = entity.getLookAngle();
        Vec3 mouth = entity.getEyePosition().add(look.scale(0.55)).add(0, -0.15, 0);
        for (int i = 0; i < count; i++) {
            level.sendParticles(ParticleTypes.WHITE_SMOKE, mouth.x, mouth.y, mouth.z, 0,
                    look.x + level.random.nextGaussian() * 0.2,
                    look.y + 0.25 + level.random.nextGaussian() * 0.15,
                    look.z + level.random.nextGaussian() * 0.2, 0.04);
        }
    }
}
