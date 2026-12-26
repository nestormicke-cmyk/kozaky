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
import net.minecraft.world.item.Item;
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
        int roll = level.random.nextInt(100);
        int count = roll < 40 ? 2 + level.random.nextInt(6) : roll < 70 ? 8 + level.random.nextInt(9)
                : roll < 87 ? 17 + level.random.nextInt(14) : 45 + level.random.nextInt(26);
        return raid(level, player, count);
    }

    static boolean raid(ServerLevel level, ServerPlayer player, int count) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) return false;
        double angle = level.random.nextDouble() * Math.PI * 2;
        int spawned = 0;
        int spread = 5 + (int) Math.sqrt(count);
        var chumaks = level.getEntitiesOfClass(Chumak.class, player.getBoundingBox().inflate(48));
        for (int i = 0; i < count; i++) {
            Mob mob = Ordynets.TYPE.get().create(level);
            if (mob == null) continue;
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, player.blockPosition().offset(
                    (int) (Math.cos(angle) * 28) + level.random.nextInt(spread * 2 + 1) - spread, 0,
                    (int) (Math.sin(angle) * 28) + level.random.nextInt(spread * 2 + 1) - spread));
            mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            Item[] blades = {Kozaky.SHABLIA.get(), Kozaky.SHABLIA.get(), Kozaky.SPYS.get(), Kozaky.BULAVA.get(),
                    Kozaky.KELEP.get(), Kozaky.NIZH.get(), Kozaky.NAHAIKA.get()};
            mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(i % 3 == 0 ? net.minecraft.world.item.Items.BOW
                    : blades[level.random.nextInt(blades.length)]));
            mob.setCustomName(Component.translatable("kozaky.orda"));
            mob.addTag("kozaky_orda");
            mob.setTarget(!chumaks.isEmpty() && i % 2 == 0 ? chumaks.get(level.random.nextInt(chumaks.size())) : player);
            if (level.addFreshEntity(mob)) spawned++;
        }
        if (spawned > 0) {
            player.displayClientMessage(Component.translatable(count >= 40 ? "kozaky.orda.huge" : "kozaky.orda.alarm"), false);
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
            if (mob.getRandom().nextInt(12) == 0) {
                Item[] loot = {Kozaky.OBEREH.get(), Kozaky.VOVCHYI_ZUB.get(), Kozaky.KHUSTKA.get(), Kozaky.KOVBASA.get(),
                        Kozaky.NIZH.get(), Kozaky.NAHAIKA.get()};
                event.getDrops().add(new ItemEntity(mob.level(), mob.getX(), mob.getY(), mob.getZ(),
                        new ItemStack(loot[mob.getRandom().nextInt(loot.length)])));
            }
        }
    }
}
