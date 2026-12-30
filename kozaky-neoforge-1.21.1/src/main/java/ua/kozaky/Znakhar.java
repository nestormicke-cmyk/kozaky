package ua.kozaky;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Wounds after hard fights, and the woman who heals them. */
@EventBusSubscriber(modid = Kozaky.ID)
public class Znakhar {
    static void menu(Player player) {
        Menu.title(player, "kozaky.babka.hello");
        Menu.button(player, Component.translatable("kozaky.babka.heal", 6), "heal full");
        Menu.button(player, Component.translatable("kozaky.babka.brew", 4), "heal brew");
    }

    static void act(ServerPlayer player, String what) {
        if (!Menu.near(player, Maister.ZNAKHARKA)) return;
        if (what.equals("brew")) {
            if (Menu.pay(player, 4)) Menu.give(player, new net.minecraft.world.item.ItemStack(Kozaky.ZILLIA.get()));
        } else if (Menu.pay(player, 6)) {
            cure(player);
            player.removeAllEffects();
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void cure(Player player) {
        if (player.getPersistentData().getBoolean("kozaky_wound")) {
            player.getPersistentData().putBoolean("kozaky_wound", false);
            player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            player.removeEffect(MobEffects.WEAKNESS);
            player.displayClientMessage(Component.translatable("kozaky.wound.healed"), false);
        }
    }

    @SubscribeEvent
    static void hurt(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide
                && event.getSource().getEntity() instanceof LivingEntity && !(event.getSource().getEntity() instanceof Player)
                && !(event.getSource().getEntity() instanceof Chumak) && player.getHealth() > 0 && player.getHealth() < 7
                && !player.getPersistentData().getBoolean("kozaky_wound") && player.getRandom().nextInt(3) == 0) {
            player.getPersistentData().putBoolean("kozaky_wound", true);
            player.displayClientMessage(Component.translatable("kozaky.wound"), false);
        }
    }

    @SubscribeEvent
    static void drink(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide && event.getItem().is(Kozaky.ZILLIA.get())) {
            cure(player);
        }
    }

    @SubscribeEvent
    static void death(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player) player.getPersistentData().putBoolean("kozaky_wound", false);
    }

    @SubscribeEvent
    static void ache(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.tickCount % 60 != 0 || !player.getPersistentData().getBoolean("kozaky_wound")) return;
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, true, false));
    }
}
