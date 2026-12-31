package ua.kozaky;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Rooms of the two-storey houses: every floor gets its own trade. */
public class Svitlytsia {
    static void furnish(Khata.Plan p, RandomSource random) {
        ground(p, random.nextInt(5), random);
        upper(p, random.nextInt(4), random);
    }

    private static void table(Khata.Plan p, int x, int y, int z, String thing) {
        p.put(x, y, z, Khata.own("stil"));
        p.put(x, y + 1, z, Khata.own(thing));
    }

    private static void rug(Khata.Plan p, int y, Block colour) {
        for (int x = -1; x <= 2; x++) for (int z = -1; z <= 1; z++) p.put(x, y, z, colour);
    }

    private static <T> T pick(RandomSource random, java.util.List<T> list) { return Mazanka.pick(random, list); }

    private static void ground(Khata.Plan p, int kind, RandomSource random) {
        var drinks = java.util.List.of("horilka", "medovukha", "pyvo", "nalyvka");
        var dishes = java.util.List.of("borshch", "varenyky", "salo", "holubtsi", "pampushky", "palianytsia", "kulish");
        switch (kind) {
            case 0 -> { // tavern
                for (int x : new int[] {-3, 3}) for (int z : new int[] {-1, 1}) {
                    table(p, x, 1, z, pick(random, drinks));
                    p.put(x + (x < 0 ? 1 : -1), 1, z, Khata.own("lava"));
                }
                for (int x = 0; x <= 3; x++) p.put(x, 1, 3, Khata.own("bochka"));
            }
            case 1 -> { // shop
                for (int x = -3; x <= 3; x += 2) table(p, x, 1, 1, pick(random, dishes));
                for (int x = 0; x <= 4; x++) {
                    p.put(x, 1, 3, Blocks.BARREL);
                    if (random.nextBoolean()) p.put(x, 2, 3, Khata.own("glechyk"));
                }
                p.put(-4, 1, -2, Blocks.HAY_BLOCK);
                p.put(4, 1, -2, Blocks.PUMPKIN);
            }
            case 2 -> { // craftsman
                p.put(3, 1, 3, Blocks.CRAFTING_TABLE);
                p.put(4, 1, 3, Blocks.SMITHING_TABLE);
                p.put(4, 1, 2, Blocks.GRINDSTONE);
                p.put(2, 1, 3, Blocks.LOOM);
                p.put(-4, 1, -2, Blocks.CARTOGRAPHY_TABLE);
                p.put(0, 1, 3, Blocks.ANVIL);
                table(p, -3, 1, 1, "kahanets");
            }
            case 3 -> { // kitchen
                p.put(3, 1, 3, Khata.turned(Khata.own("pich"), Direction.NORTH));
                p.put(1, 1, 3, Khata.own("kazan"));
                table(p, -3, 1, 0, pick(random, dishes));
                table(p, -3, 1, 1, pick(random, dishes));
                p.put(-4, 1, -2, Khata.own("glechyk"));
                p.put(4, 1, -2, Khata.own("bochka"));
            }
            default -> { // living room
                rug(p, 1, pick(random, java.util.List.of(Blocks.RED_CARPET, Blocks.GREEN_CARPET, Blocks.BLUE_CARPET)));
                table(p, -3, 1, 0, pick(random, dishes));
                p.put(-4, 1, 0, Khata.turned(Khata.own("lava"), Direction.EAST));
                p.put(3, 1, 3, Khata.own("skrynia"));
                for (int x = 0; x <= 2; x++) p.put(x, 1, 3, Blocks.BOOKSHELF);
                p.put(4, 1, 0, Blocks.FLOWER_POT);
            }
        }
    }

    private static void upper(Khata.Plan p, int kind, RandomSource random) {
        Block colour = pick(random, java.util.List.of(Blocks.RED_BED, Blocks.WHITE_BED, Blocks.GREEN_BED, Blocks.BLUE_BED));
        switch (kind) {
            case 0, 1 -> { // bedroom
                int beds = kind == 0 ? 1 : 3;
                for (int i = 0; i < beds; i++) {
                    int z = 2 - i * 2;
                    var bed = Khata.turned(colour, Direction.EAST);
                    p.put(3, 6, z, bed.setValue(BlockStateProperties.BED_PART, BedPart.FOOT));
                    p.put(4, 6, z, bed.setValue(BlockStateProperties.BED_PART, BedPart.HEAD));
                }
                p.put(-4, 6, -2, Khata.own("skrynia"));
                rug(p, 6, Blocks.BROWN_CARPET);
            }
            case 2 -> { // study
                for (int x = -4; x <= 1; x++) {
                    p.put(x, 6, -3, Blocks.BOOKSHELF);
                    p.put(x, 7, -3, Blocks.BOOKSHELF);
                }
                table(p, 2, 6, 0, "kahanets");
                p.put(3, 6, 0, Khata.own("lava"));
                p.put(4, 6, 3, Blocks.LECTERN);
                p.put(4, 6, -3, Khata.own("skrynia"));
                rug(p, 6, Blocks.RED_CARPET);
            }
            default -> { // store room
                for (int x = 1; x <= 4; x++) for (int z = 2; z <= 3; z++) p.put(x, 6, z, random.nextBoolean() ? Blocks.BARREL : Blocks.HAY_BLOCK);
                p.put(4, 7, 3, Blocks.HAY_BLOCK);
                p.put(-4, 6, -3, Khata.own("skrynia"));
                p.put(-3, 6, -3, Khata.own("bochka"));
                p.put(3, 6, -3, Khata.own("zhorna"));
            }
        }
    }
}
