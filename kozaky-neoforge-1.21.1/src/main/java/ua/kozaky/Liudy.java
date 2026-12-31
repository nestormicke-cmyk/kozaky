package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** The kobzar, the priest, the fortune teller and the clerk. */
@EventBusSubscriber(modid = Kozaky.ID)
public class Liudy {
    static void menu(Player player, EntityType<?> who) {
        if (who == Maister.KOBZAR.get()) {
            Menu.title(player, "kozaky.kobzar.hello");
            Menu.button(player, Component.translatable("kozaky.kobzar.play", 2), "talk song");
            Menu.button(player, Component.translatable("kozaky.kobzar.tale"), "talk tale");
        } else if (who == Maister.PIP.get()) {
            Menu.title(player, "kozaky.pip.hello");
            Menu.button(player, Component.translatable("kozaky.pip.bless", 3), "talk bless");
        } else if (who == Maister.VOROZHKA.get()) {
            Menu.title(player, "kozaky.vorozhka.hello");
            Menu.button(player, Component.translatable("kozaky.vorozhka.tell", 3), "talk fortune");
        } else {
            Menu.title(player, "kozaky.pysar.hello");
            int state = player.getPersistentData().getInt("kozaky_letter");
            Menu.button(player, Component.translatable(state == 0 ? "kozaky.pysar.take" : state == 1 ? "kozaky.pysar.where"
                    : "kozaky.pysar.report"), "talk letter");
        }
    }

    static void act(ServerPlayer player, String what) {
        var random = player.getRandom();
        var data = player.getPersistentData();
        switch (what) {
            case "song" -> {
                if (!Menu.near(player, Maister.KOBZAR) || !Menu.pay(player, 2)) return;
                player.level().playSound(null, player.blockPosition(), Sounds.BANDURA.get(), SoundSource.RECORDS, 3.0F, 1.0F);
                // the cossacks around start dancing
                data.putLong("kozaky_until", player.level().getGameTime() + 600);
            }
            case "tale" -> {
                if (Menu.near(player, Maister.KOBZAR)) {
                    player.displayClientMessage(Component.translatable("kozaky.tale." + random.nextInt(6)), false);
                }
            }
            case "bless" -> {
                if (!Menu.near(player, Maister.PIP) || !Menu.pay(player, 3)) return;
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 12000, 1));
                player.addEffect(new MobEffectInstance(MobEffects.LUCK, 12000, 0));
                player.level().playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0F, 1.0F);
                player.displayClientMessage(Component.translatable("kozaky.pip.done"), false);
            }
            case "fortune" -> {
                if (!Menu.near(player, Maister.VOROZHKA) || !Menu.pay(player, 3)) return;
                int fate = random.nextInt(6);
                var effect = java.util.List.of(MobEffects.MOVEMENT_SPEED, MobEffects.DAMAGE_BOOST, MobEffects.LUCK,
                        MobEffects.REGENERATION, MobEffects.UNLUCK, MobEffects.WEAKNESS).get(fate);
                player.addEffect(new MobEffectInstance(effect, fate < 4 ? 6000 : 1200, 0));
                player.displayClientMessage(Component.translatable("kozaky.fate." + fate), false);
            }
            case "letter" -> letter(player);
            default -> {}
        }
    }

    // carry a letter far into the steppe, then come back to any clerk
    private static void letter(ServerPlayer player) {
        if (!Menu.near(player, Maister.PYSAR)) return;
        var data = player.getPersistentData();
        int state = data.getInt("kozaky_letter");
        if (state == 0) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2;
            int distance = 150 + player.getRandom().nextInt(150);
            data.putInt("kozaky_letter", 1);
            data.putInt("kozaky_lx", player.getBlockX() + (int) (Math.cos(angle) * distance));
            data.putInt("kozaky_lz", player.getBlockZ() + (int) (Math.sin(angle) * distance));
            player.displayClientMessage(Component.translatable("kozaky.pysar.go"), false);
        } else if (state == 2) {
            data.putInt("kozaky_letter", 0);
            Menu.give(player, new ItemStack(Kozaky.DUKAT.get(), 20 + player.getRandom().nextInt(15)));
            Stosunky.add(player, 6);
            player.displayClientMessage(Component.translatable("kozaky.pysar.done"), false);
        }
    }

    @SubscribeEvent
    static void road(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        var data = player.getPersistentData();
        if (data.getInt("kozaky_letter") != 1) return;
        BlockPos goal = new BlockPos(data.getInt("kozaky_lx"), player.getBlockY(), data.getInt("kozaky_lz"));
        if (player.blockPosition().distSqr(goal) < 100) {
            data.putInt("kozaky_letter", 2);
            player.displayClientMessage(Component.translatable("kozaky.pysar.delivered"), false);
        } else if (player.getMainHandItem().isEmpty()) {
            player.displayClientMessage(Component.literal("✉ " + Dorohy.arrow(player, goal)), true);
        }
    }
}
