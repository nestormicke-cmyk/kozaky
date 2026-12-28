package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Steppe raiders: they come at night, or when the letter is opened. */
@EventBusSubscriber(modid = Kozaky.ID)
public class Orda {
    static boolean raid(ServerLevel level, ServerPlayer player) {
        return raid(level, player, level.random.nextInt(3) == 0);
    }

    static boolean raid(ServerLevel level, ServerPlayer player, boolean muscovites) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) return false;
        double angle = level.random.nextDouble() * Math.PI * 2;
        int spawned = 0;
        int roll = level.random.nextInt(10);
        int count = roll < 6 ? 3 + level.random.nextInt(4) : roll < 9 ? 8 + level.random.nextInt(7) : 20 + level.random.nextInt(11);
        for (int i = 0; i < count; i++) {
            Mob mob = muscovites ? Moskovyt.TYPE.get().create(level) : Ordynets.TYPE.get().create(level);
            if (mob == null) continue;
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, player.blockPosition().offset(
                    (int) (Math.cos(angle) * 28) + level.random.nextInt(11) - 5, 0, (int) (Math.sin(angle) * 28) + level.random.nextInt(11) - 5));
            mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            var weapon = muscovites ? (i % 3 == 2 ? Kozaky.BERDYSH.get() : Kozaky.MUSHKET.get())
                    : (i % 2 == 0 ? net.minecraft.world.item.Items.BOW : Kozaky.YATAGAN.get());
            mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon));
            mob.setCustomName(Component.translatable(muscovites ? "kozaky.mosk" : "kozaky.orda"));
            mob.addTag("kozaky_orda");
            if (i == 1 && count >= 8) {
                mob.addTag("kozaky_murza");
                mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(70);
                mob.setHealth(70);
                mob.setCustomName(Component.translatable(muscovites ? "kozaky.voivode" : "kozaky.murza"));
                mob.setCustomNameVisible(true);
            }
            mob.setTarget(player);
            if (level.addFreshEntity(mob)) {
                spawned++;
                // most of the horde's archers come on horseback
                if (!muscovites && i % 2 == 0 && level.random.nextInt(3) != 0) mount(level, mob);
            }
        }
        if (spawned > 0) {
            player.displayClientMessage(Component.translatable(muscovites ? "kozaky.mosk.alarm" : count >= 20 ? "kozaky.orda.huge" : "kozaky.orda.alarm"), false);
            level.playSound(null, player.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 8.0F, 0.8F);
        }
        return spawned > 0;
    }

    static void mount(net.minecraft.world.level.ServerLevelAccessor level, Mob rider) {
        var horse = net.minecraft.world.entity.EntityType.HORSE.create(level.getLevel());
        if (horse == null) return;
        horse.moveTo(rider.getX(), rider.getY(), rider.getZ(), rider.getYRot(), 0);
        horse.setTamed(true);
        horse.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0.27);
        level.addFreshEntity(horse);
        rider.startRiding(horse, true);
    }

    @SubscribeEvent
    static void night(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 1200 == 0
                && !player.isCreative() && !player.isSpectator()) {
            ServerLevel level = player.serverLevel();
            if ((level.dimension() == Level.OVERWORLD || Stepovyk.custom(level)) && level.isNight() && level.canSeeSky(player.blockPosition())
                    && level.random.nextInt(20) == 0) raid(level, player);
        }
    }

    @SubscribeEvent
    static void drops(LivingDropsEvent event) {
        var mob = event.getEntity();
        if (mob.getTags().contains("kozaky_orda")) {
            event.getDrops().add(new ItemEntity(mob.level(), mob.getX(), mob.getY(), mob.getZ(),
                    new ItemStack(Kozaky.DUKAT.get(), 1 + mob.getRandom().nextInt(3))));
            // now and then something from their bags
            if (mob.getRandom().nextInt(4) == 0) {
                var bag = new net.minecraft.world.SimpleContainer(9);
                Skarby.fill(bag, mob.getRandom());
                for (int i = 0; i < bag.getContainerSize(); i++) {
                    if (!bag.getItem(i).isEmpty()) {
                        event.getDrops().add(new ItemEntity(mob.level(), mob.getX(), mob.getY(), mob.getZ(), bag.getItem(i)));
                        break;
                    }
                }
            }
        }
    }
}
