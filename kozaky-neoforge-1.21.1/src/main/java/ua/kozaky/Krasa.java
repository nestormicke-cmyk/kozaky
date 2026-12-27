package ua.kozaky;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/** The big sights: church, gate tower, Sich and the wheat fields. */
public class Krasa {
    private static BlockState stair(Block block, Direction facing) {
        return Khata.turned(block, facing);
    }

    // a hip roof over a rectangle: a slab fringe and then rings of stairs
    static int roof(Khata.Plan p, int cx, int cz, int hx, int hz, int y, Dakh.Roof roof, int maxLayers) {
        Block stairs = roof.stairs().get();
        for (int x = -hx - 2; x <= hx + 2; x++) for (int z = -hz - 2; z <= hz + 2; z++) {
            if (Math.abs(x) == hx + 2 || Math.abs(z) == hz + 2) p.put(cx + x, y, cz + z, roof.slab().get());
        }
        int k = 0;
        for (; k < maxLayers; k++) {
            int a = hx + 1 - k, b = hz + 1 - k;
            if (a < 0 || b < 0) break;
            for (int x = -a; x <= a; x++) {
                p.put(cx + x, y + k, cz - b, stair(stairs, Direction.SOUTH));
                p.put(cx + x, y + k, cz + b, stair(stairs, Direction.NORTH));
            }
            for (int z = -b + 1; z < b; z++) {
                p.put(cx - a, y + k, cz + z, stair(stairs, Direction.EAST));
                p.put(cx + a, y + k, cz + z, stair(stairs, Direction.WEST));
            }
            var shape = BlockStateProperties.STAIRS_SHAPE;
            p.put(cx - a, y + k, cz - b, stair(stairs, Direction.SOUTH).setValue(shape, StairsShape.OUTER_LEFT));
            p.put(cx + a, y + k, cz - b, stair(stairs, Direction.SOUTH).setValue(shape, StairsShape.OUTER_RIGHT));
            p.put(cx - a, y + k, cz + b, stair(stairs, Direction.NORTH).setValue(shape, StairsShape.OUTER_RIGHT));
            p.put(cx + a, y + k, cz + b, stair(stairs, Direction.NORTH).setValue(shape, StairsShape.OUTER_LEFT));
            if (a == 0 || b == 0) return y + k;
        }
        for (int x = -(hx + 1 - k); x <= hx + 1 - k; x++) for (int z = -(hz + 1 - k); z <= hz + 1 - k; z++) {
            p.put(cx + x, y + k - 1, cz + z, roof.block().get());
        }
        return y + k - 1;
    }

    // walls with log pillars at the corners and every third block
    private static void walls(Khata.Plan p, int cx, int cz, int hx, int hz, int y0, int y1, Block wall, Block post, Block window) {
        for (int x = -hx; x <= hx; x++) for (int z = -hz; z <= hz; z++) {
            boolean ex = Math.abs(x) == hx, ez = Math.abs(z) == hz;
            if (!ex && !ez) continue;
            boolean pillar = ex && ez || ex && z % 3 == 0 || ez && x % 3 == 0;
            for (int y = y0; y <= y1; y++) p.put(cx + x, y, cz + z, pillar ? post : wall);
            boolean middle = ez && Math.floorMod(x, 3) != 0 && Math.floorMod(x, 3) == 1 || ex && Math.floorMod(z, 3) == 1;
            if (middle && window != null) for (int y = y0 + 1; y <= y0 + 2 && y < y1; y++) p.put(cx + x, y, cz + z, window);
        }
    }

    private static void cross(Khata.Plan p, int x, int y, int z) {
        p.put(x, y, z, Blocks.DARK_OAK_FENCE);
        p.put(x, y + 1, z, Dakh.CROSS.get());
    }

    // a drum with its own roof, again and again, then a cross
    private static void dome(Khata.Plan p, int cx, int cz, int y, int size) {
        for (int r = size; r >= 1; r--) {
            walls(p, cx, cz, r, r, y, y + 2, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_SPRUCE_LOG, Blocks.YELLOW_STAINED_GLASS);
            y = roof(p, cx, cz, r, r, y + 3, Dakh.GONT, r) + 1;
        }
        cross(p, cx, y, cz);
    }

    /** The wooden church with three tops; the door looks north. */
    static void church(WorldGenLevel level, BlockPos at) {
        Khata.Plan p = new Khata.Plan(level, at, Rotation.NONE);
        for (int x = -11; x <= 11; x++) for (int z = -7; z <= 7; z++) p.put(x, 0, z, Blocks.COBBLESTONE);
        int[][] parts = {{0, 5, 8}, {-7, 3, 6}, {7, 3, 6}};
        for (int[] part : parts) {
            int cx = part[0], r = part[1], h = part[2];
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                p.put(cx + x, 0, z, Blocks.SPRUCE_PLANKS);
                for (int y = 1; y <= h; y++) p.put(cx + x, y, z, Blocks.AIR);
            }
            walls(p, cx, 0, r, r, 1, h, Blocks.OAK_PLANKS, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.YELLOW_STAINED_GLASS);
            roof(p, cx, 0, r, r, h + 1, Dakh.GONT, 3);
            dome(p, cx, 0, h + 4, r - 2);
        }
        for (int y = 1; y <= 4; y++) {
            for (int z = -1; z <= 1; z++) {
                for (int x : new int[] {-5, -4, 4, 5}) p.put(x, y, z, Blocks.AIR);
            }
            if (y <= 3) p.put(0, y, -5, Blocks.AIR);
        }
        // porch
        for (int x : new int[] {-2, 2}) for (int y = 1; y <= 3; y++) p.put(x, y, -7, Blocks.DARK_OAK_FENCE);
        roof(p, 0, -6, 2, 0, 4, Dakh.GONT, 2);
        p.put(0, 3, -6, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        for (int x = -3; x <= 3; x += 6) for (int z = -2; z <= 2; z += 2) p.put(x, 1, z, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH));
        for (int x : new int[] {-2, 2}) p.put(x, 1, 3, Khata.own("kahanets").defaultBlockState().setValue(BlockStateProperties.LIT, true));
        p.put(0, 1, 3, Blocks.LECTERN);
    }

    // a long white barrack with pillars under a thick roof
    private static void kurin(WorldGenLevel level, BlockPos at, Rotation turn) {
        Khata.Plan p = new Khata.Plan(level, at, turn);
        Dakh.Roof roofing = level.getRandom().nextInt(3) == 0 ? Dakh.GONT : Dakh.STRIKHA;
        for (int x = -6; x <= 6; x++) for (int z = -3; z <= 3; z++) p.put(x, 0, z, Blocks.SPRUCE_PLANKS);
        walls(p, 0, 0, 6, 3, 1, 3, Blocks.CALCITE, Blocks.STRIPPED_OAK_LOG, Blocks.GLASS_PANE);
        roof(p, 0, 0, 6, 3, 4, roofing, 9);
        p.put(0, 1, -3, Blocks.AIR);
        p.put(0, 2, -3, Blocks.AIR);
        for (int x = -5; x <= 5; x += 2) p.put(x, 1, 2, Khata.own("lava"));
        p.put(0, 1, 2, Khata.own("kahanets").defaultBlockState().setValue(BlockStateProperties.LIT, true));
        p.put(-5, 1, -2, Khata.own("bochka"));
        p.put(5, 1, -2, Khata.own("skrynia"));
    }

    private static void gateTower(WorldGenLevel level, BlockPos at) {
        Khata.Plan p = new Khata.Plan(level, at, Rotation.NONE);
        for (int x : new int[] {-4, -3, 3, 4}) for (int z = -2; z <= 2; z++) for (int y = 1; y <= 4; y++) p.put(x, y, z, Blocks.COBBLESTONE);
        for (int x = -4; x <= 4; x++) for (int z = -2; z <= 2; z++) p.put(x, 5, z, Blocks.DARK_OAK_PLANKS);
        walls(p, 0, 0, 4, 2, 6, 8, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.AIR);
        for (int x = -5; x <= 5; x++) for (int z = -3; z <= 3; z++) p.put(x, 9, z, Blocks.DARK_OAK_PLANKS);
        walls(p, 0, 0, 5, 3, 10, 11, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_SPRUCE_LOG, Blocks.AIR);
        int top = roof(p, 0, 0, 5, 3, 12, Dakh.GONT, 8);
        for (int x : new int[] {-2, 2}) {
            for (int y = 1; y <= 4; y++) p.put(x, top + y, 0, Blocks.OAK_FENCE);
            for (int d = 1; d <= 3; d++) p.put(x + d, top + 4, 0, d % 2 == 1 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL);
        }
        for (int x : new int[] {-2, 2}) p.put(x, 4, -2, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
    }

    private static boolean natural(BlockState state) { return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND); }

    /** A round fortress with a moat, a rampart, barracks, church and gate tower. */
    static boolean sich(WorldGenLevel level, BlockPos center) {
        int size = 38;
        Khata.Plan p = new Khata.Plan(level, center, Rotation.NONE);
        // every fourth column is checked: flat, natural and with nothing built
        for (int x = -size; x <= size; x += 4) for (int z = -size; z <= size; z += 4) {
            if (!natural(p.get(x, 0, z)) && !Mazanka.vegetation(p.get(x, 0, z))) return false;
            if (Mazanka.vegetation(p.get(x, -2, z))) return false;
            for (int y = 2; y <= 7; y++) if (!Mazanka.vegetation(p.get(x, y, z))) return false;
        }
        for (int strip = -size; strip <= size; strip += 7) {
            int from = strip;
            Mista.JOBS.add(() -> ground(p, from, Math.min(size, from + 6), size));
        }
        int[][] barracks = {{-10, -21, 0}, {10, -21, 0}, {-22, -7, 1}, {-22, 8, 1}, {22, -7, 1}, {22, 8, 1}, {-11, 21, 0}, {11, 21, 0}};
        for (int[] b : barracks) {
            Mista.JOBS.add(() -> kurin(level, center.offset(b[0], 0, b[1]),
                    b[2] == 0 ? (b[1] > 0 ? Rotation.NONE : Rotation.CLOCKWISE_180)
                            : (b[0] > 0 ? Rotation.CLOCKWISE_90 : Rotation.COUNTERCLOCKWISE_90)));
        }
        Mista.JOBS.add(() -> church(level, center.offset(0, 0, 7)));
        Mista.JOBS.add(() -> gateTower(level, center.offset(0, 0, -31)));
        Mista.JOBS.add(() -> garrison(p));
        return true;
    }

    private static void ground(Khata.Plan p, int from, int to, int size) {
        RandomSource random = p.level().getRandom();
        for (int x = from; x <= to; x++) for (int z = -size; z <= size; z++) {
            double d = Math.sqrt(x * x + z * z);
            if (d > size) continue;
            boolean road = Math.abs(x) <= 2 && z < 0;
            if (Mazanka.vegetation(p.get(x, -1, z))) p.put(x, -1, z, Blocks.DIRT);
            for (int y = 1; y <= 8; y++) if (!p.get(x, y, z).isAir()) p.put(x, y, z, Blocks.AIR);
            if (d >= 35 && d < 38) {
                // the moat, bridged in front of the gate
                p.put(x, -2, z, Blocks.DIRT);
                p.put(x, -1, z, Blocks.WATER);
                p.put(x, 0, z, road ? Blocks.SPRUCE_PLANKS : Blocks.AIR);
                continue;
            }
            Block floor = d < 29 ? (random.nextInt(5) == 0 ? Blocks.COARSE_DIRT : random.nextInt(6) == 0 ? Blocks.PACKED_MUD : Blocks.DIRT_PATH)
                    : Blocks.GRASS_BLOCK;
            p.put(x, 0, z, road ? Blocks.DIRT_PATH : floor);
            if (road) continue;
            if (d >= 30 && d < 31.2) {
                // palisade of uneven pointed logs
                int top = 4 + Math.floorMod(x * 7 + z * 13, 3);
                for (int y = 1; y <= top; y++) p.put(x, y, z, y % 7 == 0 ? Blocks.SPRUCE_LOG : Blocks.DARK_OAK_LOG);
                p.put(x, top + 1, z, Blocks.SPRUCE_FENCE);
            } else if (d >= 31.2 && d < 34) {
                int height = d < 32.4 ? 2 : 1;
                for (int y = 1; y <= height; y++) p.put(x, y, z, y == height ? Blocks.GRASS_BLOCK : Blocks.COARSE_DIRT);
                if (random.nextInt(3) == 0) p.put(x, height + 1, z, random.nextInt(4) == 0 ? Blocks.DANDELION : Blocks.SHORT_GRASS);
            } else if (d >= 28.8 && d < 30) {
                p.put(x, 2, z, Blocks.SPRUCE_SLAB);
            }
        }
    }

    private static void garrison(Khata.Plan p) {
        RandomSource random = p.level().getRandom();
        p.put(0, 1, -9, Blocks.CAMPFIRE);
        p.put(4, 1, -9, Khata.own("kazan"));
        p.put(-4, 1, -9, Khata.own("litavry"));
        p.put(-9, 1, -6, Khata.own("mishen"));
        p.put(9, 1, -6, Khata.own("viz"));
        for (int y = 1; y <= 9; y++) p.put(7, y, -12, Blocks.SPRUCE_FENCE);
        for (int x = 8; x <= 11; x++) {
            p.put(x, 9, -12, Blocks.RED_WOOL);
            p.put(x, 8, -12, Blocks.YELLOW_WOOL);
        }
        Khata.well(p, -12, 9);
        for (int i = 0; i < 16; i++) Khata.villager(p, random.nextInt(17) - 8, -16 + random.nextInt(10));
    }

    /** Huge patchwork fields that follow the land: wheat, some sunflowers, paths between. */
    static void fields(WorldGenLevel level, BlockPos center, int radius) {
        RandomSource random = level.getRandom();
        List<int[]> seeds = new ArrayList<>();
        for (int i = 0; i < radius * radius / 170 + 3; i++) {
            int kind = random.nextInt(10);
            seeds.add(new int[] {random.nextInt(radius * 2) - radius, random.nextInt(radius * 2) - radius,
                    kind < 7 ? 0 : kind < 9 ? 1 : 2});
        }
        for (int strip = -radius; strip <= radius; strip += 6) {
            int from = strip;
            Mista.JOBS.add(() -> {
                for (int x = from; x < from + 6 && x <= radius; x++) for (int z = -radius; z <= radius; z++) {
                    if (x * x + z * z <= radius * radius) column(level, center, x, z, seeds);
                }
            });
        }
    }

    private static void column(WorldGenLevel level, BlockPos center, int x, int z, List<int[]> seeds) {
        BlockPos pos = null;
        for (int dy = 4; dy >= -5; dy--) {
            BlockPos test = center.offset(x, dy, z);
            BlockState state = level.getBlockState(test);
            if (state.isAir() || Mazanka.vegetation(state)) continue;
            if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT)) pos = test;
            break;
        }
        if (pos == null || !Mazanka.vegetation(level.getBlockState(pos.above()))) return;
        double first = 1e9, second = 1e9;
        int kind = 0;
        for (int[] seed : seeds) {
            double d = Math.hypot(x - seed[0], z - seed[1]);
            if (d < first) {
                second = first;
                first = d;
                kind = seed[2];
            } else if (d < second) {
                second = d;
            }
        }
        level.setBlock(pos.above(2), Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 2);
        if (second - first < 1.6) {
            level.setBlock(pos, Blocks.DIRT_PATH.defaultBlockState(), 2);
        } else if (kind == 1) {
            level.setBlock(pos, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
            if ((x + z) % 2 == 0) {
                BlockState flower = Blocks.SUNFLOWER.defaultBlockState();
                level.setBlock(pos.above(), flower.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER), 2);
                level.setBlock(pos.above(2), flower.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), 2);
            }
        } else {
            level.setBlock(pos, Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7), 2);
            level.setBlock(pos.above(), Blocks.WHEAT.defaultBlockState()
                    .setValue(BlockStateProperties.AGE_7, kind == 2 ? 5 : 7), 2);
            if (level.getRandom().nextInt(350) == 0) level.setBlock(pos.above(), Blocks.HAY_BLOCK.defaultBlockState(), 2);
        }
    }
}
