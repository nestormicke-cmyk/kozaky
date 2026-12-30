package ua.kozaky;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Chumak parties that come by, and the test commands. */
@EventBusSubscriber(modid = Kozaky.ID)
public class Visitors {
    static void chumaks(ServerLevel level, ServerPlayer player) {
        double angle = level.random.nextDouble() * Math.PI * 2;
        BlockPos camp = player.blockPosition().offset((int) (Math.cos(angle) * 10), 0, (int) (Math.sin(angle) * 10));
        int count = 5 + level.random.nextInt(3);
        for (int i = 0; i < count; i++) {
            Chumak chumak = Chumak.TYPE.get().create(level);
            if (chumak == null) continue;
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, player.blockPosition().offset(
                    (int) (Math.cos(angle) * 28) + i % 3, 0, (int) (Math.sin(angle) * 28) + i / 3));
            chumak.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            chumak.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            chumak.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(Kozaky.SHABLIA.get()));
            if (i % 3 == 1) Stosunky.arm(chumak, level.random);
            chumak.setCustomName(Component.translatable("entity.kozaky.chumak"));
            chumak.getPersistentData().putLong("kozaky_camp", camp.asLong());
            chumak.getPersistentData().putBoolean("kozaky_leader", i == 0);
            level.addFreshEntity(chumak);
        }
        player.displayClientMessage(Component.translatable("kozaky.chumaks.arrive"), false);
    }

    @SubscribeEvent
    static void sometimes(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 6000 == 0 && !player.isSpectator()) {
            ServerLevel level = player.serverLevel();
            if ((level.dimension() == Level.OVERWORLD || Stepovyk.custom(level)) && level.isDay() && level.canSeeSky(player.blockPosition())
                    && level.random.nextInt(5) == 0
                    && level.getEntitiesOfClass(Chumak.class, player.getBoundingBox().inflate(128)).isEmpty()) {
                chumaks(level, player);
            }
        }
    }

    @SubscribeEvent
    static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("litopys").executes(context -> {
            Zhyttia.chronicle(context.getSource().getPlayerOrException());
            return 1;
        }));
        event.getDispatcher().register(Commands.literal("kozaky").requires(source -> source.hasPermission(2))
                .then(Commands.literal("obloha").executes(context -> {
                    Obloha.start(context.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("vidun").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    Zhyttia.vidun(player.serverLevel(), player.blockPosition().offset(2, 0, 2));
                    return 1;
                })));
        event.getDispatcher().register(Commands.literal("slava").executes(context -> {
            ServerPlayer player = context.getSource().getPlayerOrException();
            int fame = Stosunky.fame(player);
            player.displayClientMessage(Component.translatable("kozaky.fame", fame, Stosunky.rank(fame)), false);
            player.displayClientMessage(Component.translatable("kozaky.benefits",
                    Math.round(Stosunky.discount(player) * 100), Stosunky.squad(player)), false);
            player.displayClientMessage(Component.translatable("kozaky.ranks"), false);
            return 1;
        }));
        event.getDispatcher().register(Commands.literal("kozaky").requires(source -> source.hasPermission(2))
                .then(Commands.literal("pole").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    Krasa.fields(player.serverLevel(), player.blockPosition().below(), 40);
                    return 1;
                })));
        for (int size = 2; size <= 3; size++) {
            int n = size;
            event.getDispatcher().register(Commands.literal("kozaky").requires(source -> source.hasPermission(2))
                    .then(Commands.literal(n == 2 ? "selo" : "misto").executes(context -> {
                        ServerPlayer player = context.getSource().getPlayerOrException();
                        Misto.force = true;
                        boolean built = Mista.build(player.serverLevel(), player.blockPosition().offset(0, -1, n == 3 ? 0 : 24), n);
                        Misto.force = false;
                        if (!built) {
                            player.displayClientMessage(Component.translatable("kozaky.mazanka.nospace"), false);
                        }
                        return 1;
                    })));
        }
        for (String name : Sporudy.NAMES) {
            event.getDispatcher().register(Commands.literal("kozaky").requires(source -> source.hasPermission(2))
                    .then(Commands.literal(name).executes(context -> {
                        ServerPlayer player = context.getSource().getPlayerOrException();
                        BlockPos at = player.blockPosition().offset(0, -1, name.equals("sich") ? 0 : 20);
                        Misto.force = true;
                        boolean built = Sporudy.build(name, player.serverLevel(), at);
                        Misto.force = false;
                        if (!built) {
                            player.displayClientMessage(Component.translatable("kozaky.mazanka.nospace"), false);
                        }
                        return 1;
                    })));
        }
        event.getDispatcher().register(Commands.literal("kozaky").requires(source -> source.hasPermission(2))
                .then(Commands.literal("chumaky").executes(Visitors::callChumaks))
                .then(Commands.literal("mazanka").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    if (!Mazanka.build(player.serverLevel(), player.blockPosition().offset(-5, -1, 7))) {
                        player.displayClientMessage(Component.translatable("kozaky.mazanka.nospace"), false);
                    }
                    return 1;
                }))
                .then(Commands.literal("orda").executes(Visitors::callOrda))
                .then(Commands.literal("moskovity").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    Orda.raid(player.serverLevel(), player, true);
                    return 1;
                })));
    }

    private static int callChumaks(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        chumaks(player.serverLevel(), player);
        return 1;
    }

    private static int callOrda(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Orda.raid(player.serverLevel(), player, false);
        return 1;
    }
}
