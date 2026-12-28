package ua.kozaky;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Fame of players, alarm calls and truces. */
@EventBusSubscriber(modid = Kozaky.ID)
public class Stosunky {
    static CompoundTag data(Player player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag kept = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, kept);
        return kept;
    }

    static int fame(Player player) { return data(player).getInt("kozaky_fame"); }

    static boolean enemy(LivingEntity entity) { return entity instanceof Player player && fame(player) < -20; }

    static boolean truce(LivingEntity entity) {
        return entity instanceof Player player && data(player).getLong("kozaky_truce") > player.level().getGameTime();
    }

    static Component rank(int fame) {
        String key = fame < -20 ? "enemy" : fame < 0 ? "suspect" : fame < 20 ? "novyk" : fame < 60 ? "kozak"
                : fame < 150 ? "sotnyk" : "polkovnyk";
        return Component.translatable("kozaky.rank." + key);
    }

    static void add(Player player, int change) {
        int before = fame(player);
        data(player).putInt("kozaky_fame", Math.max(-100, Math.min(500, before + change)));
        player.displayClientMessage(Component.translatable("kozaky.fame", fame(player), rank(fame(player))), true);
        reward(player);
    }

    static float discount(Player player) {
        int fame = fame(player);
        return fame >= 150 ? 0.4F : fame >= 60 ? 0.25F : fame >= 20 ? 0.1F : 0;
    }

    static int squad(Player player) {
        int fame = fame(player);
        return fame >= 150 ? 10 : fame >= 60 ? 5 : fame >= 20 ? 2 : 0;
    }

    // a present for each new rank, only once
    private static void reward(Player player) {
        CompoundTag data = data(player);
        int rank = data.getInt("kozaky_rank");
        int[] needed = {20, 60, 150};
        while (rank < 3 && fame(player) >= needed[rank]) {
            var gifts = rank == 0 ? new net.minecraft.world.item.Item[] {Kozaky.SHABLIA.get(), Kozaky.SHAROVARY.get(), Kozaky.BUNCHUK.get()}
                    : rank == 1 ? new net.minecraft.world.item.Item[] {Kozaky.PERNACH.get(), Kozaky.OTAMAN_SHAPKA.get()}
                    : new net.minecraft.world.item.Item[] {Kozaky.BULAVA.get(), Kozaky.OTAMAN_ZHUPAN.get()};
            for (var gift : gifts) {
                ItemStack stack = new ItemStack(gift);
                if (!player.getInventory().add(stack)) player.drop(stack, false);
            }
            rank++;
            data.putInt("kozaky_rank", rank);
            player.displayClientMessage(Component.translatable("kozaky.rankup." + rank), false);
        }
    }

    static void arm(Mob mob, RandomSource random) {
        int roll = random.nextInt(10);
        var weapon = roll < 2 ? Kozaky.MUSHKET.get() : roll < 5 ? Kozaky.SHABLIA.get() : roll < 7 ? Kozaky.SPYS.get()
                : roll < 8 ? Kozaky.KOSA.get() : null;
        if (weapon != null) mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon));
    }

    // everyone of the same side nearby turns on the attacker
    private static <T extends Mob> void alarm(LivingEntity victim, LivingEntity attacker, Class<T> side) {
        if (side.isInstance(attacker)) return;
        for (T friend : victim.level().getEntitiesOfClass(side, victim.getBoundingBox().inflate(28))) {
            if (friend.getTarget() == null && !friend.getTags().contains("kozaky_captive")) friend.setTarget(attacker);
        }
    }

    @SubscribeEvent
    static void hurt(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide || !(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        if (attacker instanceof Player commander && !(victim instanceof Chumak)) {
            for (Chumak friend : victim.level().getEntitiesOfClass(Chumak.class, commander.getBoundingBox().inflate(32))) {
                if (friend.leader() == commander) friend.setTarget(victim);
            }
        }
        if (victim instanceof Chumak) {
            if (attacker instanceof Player player) {
                add(player, -3);
                if (enemy(player)) alarm(victim, attacker, Chumak.class);
            } else {
                alarm(victim, attacker, Chumak.class);
            }
        } else if (victim instanceof Ordynets) {
            if (attacker instanceof Player player) data(player).putLong("kozaky_truce", 0);
            alarm(victim, attacker, Ordynets.class);
        } else if (victim instanceof Player player && fame(player) >= 0 && !(attacker instanceof Player)) {
            alarm(victim, attacker, Chumak.class);
        }
    }

    @SubscribeEvent
    static void death(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) return;
        boolean leader = victim.getTags().contains("kozaky_murza");
        if (event.getSource().getEntity() instanceof Player player) {
            if (victim instanceof Ordynets) add(player, leader ? 12 : 2);
            if (victim instanceof Chumak) add(player, -25);
        }
        // without their leader the raiders run away
        if (leader) {
            for (Ordynets other : victim.level().getEntitiesOfClass(Ordynets.class, victim.getBoundingBox().inflate(48))) {
                other.addTag("kozaky_flee");
                other.setTarget(null);
                other.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400, 0));
            }
        }
    }
}
