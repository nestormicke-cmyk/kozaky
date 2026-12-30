package ua.kozaky;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** A siege: three waves. Beat them all while staying alive. */
@EventBusSubscriber(modid = Kozaky.ID)
public class Obloha {
    private static final Map<UUID, Integer> WAVES = new HashMap<>();

    static void start(ServerPlayer player) {
        WAVES.put(player.getUUID(), 0);
        player.displayClientMessage(Component.translatable("kozaky.siege.start"), false);
    }

    @SubscribeEvent
    static void tick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 60 != 0) return;
        for (var entry : new java.util.ArrayList<>(WAVES.entrySet())) {
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null) continue;
            if (!player.isAlive()) {
                WAVES.remove(entry.getKey());
                player.displayClientMessage(Component.translatable("kozaky.siege.lost"), false);
                continue;
            }
            var level = player.serverLevel();
            var area = player.getBoundingBox().inflate(90);
            if (!level.getEntitiesOfClass(Ordynets.class, area, e -> e.getTags().contains("kozaky_siege")).isEmpty()) continue;
            int wave = entry.getValue();
            if (wave >= 3) {
                WAVES.remove(entry.getKey());
                Stosunky.add(player, 30);
                ItemStack prize = new ItemStack(Kozaky.TALER.get(), 8);
                if (!player.getInventory().add(prize)) player.drop(prize, false);
                player.displayClientMessage(Component.translatable("kozaky.siege.won"), false);
            } else if (Orda.raid(level, player, wave == 2)) {
                entry.setValue(wave + 1);
                for (Ordynets enemy : level.getEntitiesOfClass(Ordynets.class, area)) enemy.addTag("kozaky_siege");
                player.displayClientMessage(Component.translatable("kozaky.siege.wave", wave + 1), false);
            }
        }
    }

    @SubscribeEvent
    static void stop(ServerStoppedEvent event) { WAVES.clear(); }
}
