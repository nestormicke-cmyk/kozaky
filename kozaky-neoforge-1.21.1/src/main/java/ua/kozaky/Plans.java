package ua.kozaky;

import com.google.gson.JsonParser;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;

/** Buildings designed block by block and stored in assets/kozaky/plans. */
public class Plans {
    // "a|b" means: a if that mod is installed, otherwise b
    private static BlockState parse(String text) {
        for (String option : text.split("\\|")) {
            try {
                return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), option, false).blockState();
            } catch (com.mojang.brigadier.exceptions.CommandSyntaxException ignored) {
                // try the next one
            }
        }
        return null;
    }

    static void place(Khata.Plan plan, String name) {
        try (var in = Plans.class.getResourceAsStream("/assets/kozaky/plans/" + name + ".json")) {
            var json = JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var palette = json.getAsJsonArray("palette");
            BlockState[] states = new BlockState[palette.size()];
            for (int i = 0; i < states.length; i++) states[i] = parse(palette.get(i).getAsString());
            var blocks = json.getAsJsonArray("blocks");
            for (int i = 0; i < blocks.size(); i += 4) {
                BlockState state = states[blocks.get(i + 3).getAsInt()];
                if (state == null) continue;
                int x = blocks.get(i).getAsInt(), y = blocks.get(i + 1).getAsInt(), z = blocks.get(i + 2).getAsInt();
                plan.put(x, y, z, state);
                if (plan.level().getBlockEntity(plan.at(x, y, z)) instanceof Torba.Store chest) Skarby.fill(chest, plan.level().getRandom());
            }
            if (name.startsWith("kamyanytsia")) Svitlytsia.furnish(plan, plan.level().getRandom());
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
