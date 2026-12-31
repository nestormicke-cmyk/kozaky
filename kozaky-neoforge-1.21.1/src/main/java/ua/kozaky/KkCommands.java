package ua.kozaky;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** The commands behind the chat buttons; each checks that the right person is near. */
@EventBusSubscriber(modid = Kozaky.ID)
public class KkCommands {
    @SubscribeEvent
    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("kk")
                .then(Commands.literal("talk").then(Commands.argument("what", StringArgumentType.word()).executes(c -> {
                    Liudy.act(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "what"));
                    return 1;
                })))
                .then(Commands.literal("smith").then(Commands.argument("what", StringArgumentType.word()).executes(c -> {
                    Kuznia.act(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "what"));
                    return 1;
                })))
                .then(Commands.literal("heal").then(Commands.argument("what", StringArgumentType.word()).executes(c -> {
                    Znakhar.act(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "what"));
                    return 1;
                })))
                .then(Commands.literal("game").then(Commands.argument("kind", StringArgumentType.word())
                        .then(Commands.argument("level", IntegerArgumentType.integer(1, 3)).executes(c -> {
                            Zmahannia.start(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "kind"),
                                    IntegerArgumentType.getInteger(c, "level"));
                            return 1;
                        })))));
        for (String name : new String[] {"kuznya", "znakharka", "sudia"}) {
            event.getDispatcher().register(Commands.literal("kozaky").requires(s -> s.hasPermission(2))
                    .then(Commands.literal(name).executes(c -> {
                        var player = c.getSource().getPlayerOrException();
                        var at = player.blockPosition().relative(player.getDirection(), 9);
                        if (name.equals("kuznya")) {
                            Plans.place(new Khata.Plan(player.serverLevel(), at.below(),
                                    Khata.facing(player.getDirection().getOpposite())), "kuznya");
                        }
                        Maister.spawn(player.serverLevel(), name.equals("kuznya") ? Maister.KOVAL
                                : name.equals("sudia") ? Maister.SUDIA : Maister.ZNAKHARKA, name.equals("kuznya") ? at : at.relative(player.getDirection(), -6));
                        return 1;
                    })));
        }
    }
}
