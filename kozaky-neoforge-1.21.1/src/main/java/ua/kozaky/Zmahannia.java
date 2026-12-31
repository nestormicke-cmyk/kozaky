package ua.kozaky;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Fair games: horse race, shooting and wrestling, three levels of difficulty. */
@EventBusSubscriber(modid = Kozaky.ID)
public class Zmahannia {
    private static class Game {
        String kind;
        int level, time, limit, score, shots, goal;
        boolean turned;
        BlockPos start, mark;
        Chumak rival;
    }

    private static final Map<UUID, Game> GAMES = new HashMap<>();

    static void menu(Player player) {
        Menu.title(player, "kozaky.games.hello");
        for (String kind : new String[] {"race", "shoot", "fight"}) {
            for (int level = 1; level <= 3; level++) {
                Menu.button(player, Component.translatable("kozaky.games." + kind, Component.translatable("kozaky.games.level." + level),
                        level * 5), "game " + kind + " " + level);
            }
        }
        player.displayClientMessage(Component.translatable("kozaky.games.wins", player.getPersistentData().getInt("kozaky_wins")), false);
    }

    static void start(ServerPlayer player, String kind, int level) {
        if (!Menu.near(player, Maister.SUDIA) || GAMES.containsKey(player.getUUID()) || level < 1 || level > 3
                || !Menu.pay(player, level * 5)) return;
        Game game = new Game();
        game.kind = kind;
        game.level = level;
        game.start = player.blockPosition();
        var world = player.serverLevel();
        if (kind.equals("race")) {
            BlockPos far = game.start.relative(player.getDirection(), 30 + level * 15);
            game.mark = Dorohy.ground(world, far.getX(), game.start.getY(), far.getZ());
            game.limit = new int[] {700, 640, 560}[level - 1];
        } else if (kind.equals("shoot")) {
            game.goal = new int[] {25, 35, 44}[level - 1];
            game.limit = 1600;
            Menu.give(player, new ItemStack(Kozaky.KULI.get(), 5));
        } else {
            game.limit = 1800;
        }
        if (!kind.equals("shoot")) {
            game.rival = Chumak.TYPE.get().create(world);
            if (game.rival == null) return;
            var side = game.start.relative(player.getDirection(), 3);
            game.rival.moveTo(side.getX() + 0.5, side.getY(), side.getZ() + 0.5, 0, 0);
            game.rival.addTag("kozaky_rival");
            game.rival.setCustomName(Component.translatable("kozaky.games.rival"));
            game.rival.setCustomNameVisible(true);
            world.addFreshEntity(game.rival);
            if (kind.equals("fight")) {
                game.rival.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(level * 1.5);
                game.rival.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20 + level * 12);
                game.rival.setHealth(game.rival.getMaxHealth());
                game.rival.setTarget(player);
            }
        }
        GAMES.put(player.getUUID(), game);
        player.displayClientMessage(Component.translatable("kozaky.games.rules." + kind, game.goal), false);
    }

    private static void end(Player player, boolean won) {
        Game game = GAMES.remove(player.getUUID());
        if (game == null) return;
        if (game.rival != null) game.rival.discard();
        if (won) {
            Menu.give(player, new ItemStack(Kozaky.DUKAT.get(), game.level * 15));
            player.getPersistentData().putInt("kozaky_wins", player.getPersistentData().getInt("kozaky_wins") + 1);
            Stosunky.add(player, game.level * 2);
        }
        player.displayClientMessage(Component.translatable(won ? "kozaky.games.won" : "kozaky.games.lost"), false);
    }

    static void shot(Player player, int points) {
        Game game = GAMES.get(player.getUUID());
        if (game == null || !game.kind.equals("shoot")) return;
        game.score += points;
        game.shots++;
        player.displayClientMessage(Component.translatable("kozaky.games.score", game.score, game.goal, game.shots), false);
        if (game.score >= game.goal) end(player, true);
        else if (game.shots >= 5) end(player, false);
    }

    @SubscribeEvent
    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Game game = GAMES.get(player.getUUID());
        if (game == null) return;
        if (++game.time > game.limit || !player.isAlive() || player.blockPosition().distSqr(game.start) > 160 * 160) {
            end(player, false);
            return;
        }
        if (!game.kind.equals("race")) return;
        var world = player.serverLevel();
        BlockPos goal = game.turned ? game.start : game.mark;
        if (game.time % 5 == 0) {
            // a tall pillar of light at the goal, and an arrow on the screen
            for (int h = 0; h < 30; h += 2) {
                world.sendParticles(player, ParticleTypes.END_ROD, true, goal.getX() + 0.5, goal.getY() + h, goal.getZ() + 0.5,
                        3, 0.25, 0.8, 0.25, 0);
                world.sendParticles(player, ParticleTypes.FLAME, true, goal.getX() + 0.5, goal.getY() + h + 1, goal.getZ() + 0.5,
                        2, 0.15, 0.5, 0.15, 0);
            }
            player.displayClientMessage(Component.literal(Dorohy.arrow(player, goal) + "   " + (game.limit - game.time) / 20 + " с"), true);
        }
        // the rival runs there and back in the given time
        double part = (double) game.time / game.limit * 2;
        double along = part <= 1 ? part : 2 - part;
        double x = game.start.getX() + (game.mark.getX() - game.start.getX()) * along + 2.5;
        double z = game.start.getZ() + (game.mark.getZ() - game.start.getZ()) * along + 0.5;
        BlockPos ground = Dorohy.ground(world, (int) Math.floor(x), game.start.getY(), (int) Math.floor(z));
        game.rival.getNavigation().stop();
        game.rival.teleportTo(x, ground.getY(), z);
        if (!game.turned && player.blockPosition().distSqr(game.mark) < 36) {
            game.turned = true;
            player.displayClientMessage(Component.translatable("kozaky.games.back"), false);
        } else if (game.turned && player.blockPosition().distSqr(game.start) < 36) {
            end(player, true);
        }
    }

    // nobody dies in a wrestling match
    @SubscribeEvent
    static void fight(LivingIncomingDamageEvent event) {
        for (var entry : new java.util.ArrayList<>(GAMES.entrySet())) {
            Game game = entry.getValue();
            if (!game.kind.equals("fight")) continue;
            var victim = event.getEntity();
            if (victim == game.rival && event.getSource().getEntity() instanceof Player player
                    && player.getUUID().equals(entry.getKey())) {
                if (!player.getMainHandItem().isEmpty()) {
                    event.setCanceled(true);
                    player.displayClientMessage(Component.translatable("kozaky.games.hands"), true);
                } else if (victim.getHealth() - event.getAmount() * 3 < victim.getMaxHealth() * 0.2F) {
                    event.setCanceled(true);
                    end(player, true);
                } else {
                    event.setAmount(event.getAmount() * 3);
                }
            } else if (victim instanceof Player player && player.getUUID().equals(entry.getKey())
                    && event.getSource().getEntity() == game.rival && player.getHealth() - event.getAmount() < 7) {
                event.setCanceled(true);
                end(player, false);
            }
        }
    }

    @SubscribeEvent
    static void stop(ServerStoppedEvent event) { GAMES.clear(); }
}
