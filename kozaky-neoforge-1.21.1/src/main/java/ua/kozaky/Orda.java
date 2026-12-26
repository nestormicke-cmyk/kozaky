package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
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
        if (level.getDifficulty() == Difficulty.PEACEFUL) return false;
        double angle = level.random.nextDouble() * Math.PI * 2;
        int spawned = 0;
        for (int i = 0; i < 5; i++) {
            Mob mob = i < 3 ? EntityType.PILLAGER.create(level) : EntityType.VINDICATOR.create(level);
            if (mob == null) continue;
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, player.blockPosition().offset(
                    (int) (Math.cos(angle) * 24) + i, 0, (int) (Math.sin(angle) * 24) + level.random.nextInt(4)));
            mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            if (i >= 3) mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Kozaky.SHABLIA.get()));
            mob.setCustomName(Component.translatable("kozaky.orda"));
            mob.addTag("kozaky_orda");
            mob.setTarget(player);
            if (level.addFreshEntity(mob)) spawned++;
        }
        if (spawned > 0) {
            player.displayClientMessage(Component.translatable("kozaky.orda.alarm"), false);
            level.playSound(null, player.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 8.0F, 0.8F);
        }
        return spawned > 0;
    }

    @SubscribeEvent
    static void night(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 1200 == 0
                && !player.isCreative() && !player.isSpectator()) {
            ServerLevel level = player.serverLevel();
            if (level.dimension() == Level.OVERWORLD && level.isNight() && level.canSeeSky(player.blockPosition())
                    && level.random.nextInt(20) == 0) raid(level, player);
        }
    }

    @SubscribeEvent
    static void drops(LivingDropsEvent event) {
        var mob = event.getEntity();
        if (mob.getTags().contains("kozaky_orda")) {
            event.getDrops().add(new ItemEntity(mob.level(), mob.getX(), mob.getY(), mob.getZ(),
                    new ItemStack(Kozaky.DUKAT.get(), 1 + mob.getRandom().nextInt(3))));
        }
    }
}
