package ua.kozaky;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class Bunchuk extends Item {
    public Bunchuk(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            int limit = Stosunky.squad(player), count = 0;
            for (Chumak cossack : level.getEntitiesOfClass(Chumak.class, player.getBoundingBox().inflate(24))) {
                var data = cossack.getPersistentData();
                boolean mine = cossack.leader() == player;
                if (player.isShiftKeyDown()) {
                    // dismissed: they settle where they stand
                    if (mine) {
                        data.remove("kozaky_leader");
                        data.putLong("kozaky_home", cossack.blockPosition().asLong());
                    }
                } else if (mine) {
                    count++;
                } else if (!(cossack instanceof Maister) && count < limit && data.contains("kozaky_home") && !data.hasUUID("kozaky_leader")
                        && !cossack.getTags().contains("kozaky_captive")) {
                    data.putUUID("kozaky_leader", player.getUUID());
                    count++;
                }
            }
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    player.isShiftKeyDown() ? "kozaky.squad.dismissed" : limit == 0 ? "kozaky.squad.norank" : "kozaky.squad", count, limit), true);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.RAID_HORN, SoundSource.PLAYERS, 8.0F, 1.0F);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(24))) {
                if (e instanceof Player || e instanceof AbstractHorse) {
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0));
                    if (e instanceof Player) e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 0));
                }
            }
            player.getCooldowns().addCooldown(this, 1800);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
