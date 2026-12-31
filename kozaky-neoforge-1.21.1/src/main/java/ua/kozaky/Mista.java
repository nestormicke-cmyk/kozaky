package ua.kozaky;

import java.util.ArrayDeque;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Settlements: 1 is a khutir, 2 a village, 3 a town. Built lot by lot so the game does not freeze. */
@EventBusSubscriber(modid = Kozaky.ID)
public class Mista {
    private static final int STEP = 21;
    static final ArrayDeque<Runnable> JOBS = new ArrayDeque<>();

    @SubscribeEvent
    static void tick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 6 == 0 && !JOBS.isEmpty()) JOBS.poll().run();
    }

    @SubscribeEvent
    static void stop(ServerStoppedEvent event) { JOBS.clear(); }

    static boolean build(WorldGenLevel level, BlockPos center, int size) {
        if (size == 3) return Misto.town(level, center);
        RandomSource random = level.getRandom();
        Khata.Plan square = new Khata.Plan(level, center, Rotation.NONE);
        if (!square.free(8)) return false;
        square.level(8);
        square(square, size, random);
        int reach = size == 1 ? 1 : 2;
        int chance = size == 1 ? 60 : size == 2 ? 65 : 92;
        boolean church = size == 3;
        boolean inn = size == 2, forge = size == 2;
        for (int i = -reach; i <= reach; i++) for (int j = -reach; j <= reach; j++) {
            if (i == 0 && j == 0) continue;
            // the four neighbours of the square always try to be houses
            boolean near = Math.abs(i) + Math.abs(j) == 1;
            if (!near && random.nextInt(100) >= chance) continue;
            BlockPos at = center.offset(i * STEP, 0, j * STEP);
            Direction front = Math.abs(i) > Math.abs(j) ? (i > 0 ? Direction.WEST : Direction.EAST)
                    : (j > 0 ? Direction.NORTH : Direction.SOUTH);
            if (church && near && j == -1) {
                church = false;
                JOBS.add(() -> {
                    Khata.Plan lot = new Khata.Plan(level, at, Rotation.NONE);
                    if (lot.free(8)) {
                        lot.level(8);
                        Krasa.church(level, at);
                    }
                });
                continue;
            }
            if (inn && near && i == 1) {
                inn = false;
                JOBS.add(() -> {
                    Khata.Plan lot = new Khata.Plan(level, at, Khata.facing(front));
                    if (!lot.free(7)) return;
                    lot.level(7);
                    Plans.place(lot, "kamyanytsia_" + level.getRandom().nextInt(4));
                    Chumak host = Chumak.TYPE.get().create(level.getLevel());
                    if (host == null) return;
                    BlockPos spot = lot.at(0, 1, -1);
                    host.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0, 0);
                    host.addTag("kozaky_shynkar");
                    host.getPersistentData().putLong("kozaky_home", spot.asLong());
                    host.setCustomName(net.minecraft.network.chat.Component.translatable("kozaky.shynkar"));
                    host.setCustomNameVisible(true);
                    host.setPersistenceRequired();
                    level.addFreshEntity(host);
                });
                continue;
            }
            if (forge && near && j == 1) {
                forge = false;
                JOBS.add(() -> smithy(level, at, front));
                continue;
            }
            int roll = near ? 0 : random.nextInt(10);
            JOBS.add(() -> lot(level, at, front, roll));
        }
        JOBS.add(() -> streets(level, center, reach));
        if (size > 1) {
            JOBS.add(() -> {
                Maister.spawn(level, Maister.ZNAKHARKA, center.offset(-6, 1, -3));
                Maister.spawn(level, Maister.SUDIA, center.offset(6, 1, -3));
                Maister.spawn(level, Maister.KOBZAR, center.offset(-6, 1, 3));
                Maister.spawn(level, Maister.VOROZHKA, center.offset(6, 1, 3));
            });
        }
        // wheat all around
        int away = reach * STEP + 40;
        for (Direction side : new Direction[] {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
            if (size > 1 || random.nextInt(2) == 0) JOBS.add(() -> Krasa.fields(level, center.relative(side, away), 16 + size * 8));
        }
        return true;
    }

    static void smithy(WorldGenLevel level, BlockPos at, Direction front) {
        Khata.Plan lot = new Khata.Plan(level, at, Khata.facing(front));
        if (!lot.free(7) && !Misto.force) return;
        lot.level(7);
        Plans.place(lot, "kuznya");
        Maister.spawn(level, Maister.KOVAL, lot.at(2, 1, -1));
    }

    private static void lot(WorldGenLevel level, BlockPos at, Direction front, int roll) {
        if (roll < 7) {
            if (Khata.house(level, at, Khata.facing(front))) {
                Khata.Plan home = new Khata.Plan(level, at, Khata.facing(front));
                Khata.villager(home, 0, -1);
                if (level.getRandom().nextBoolean()) Khata.villager(home, 1, -7);
            }
            return;
        }
        Khata.Plan lot = new Khata.Plan(level, at, Rotation.NONE);
        if (!lot.free(7)) return;
        lot.level(7);
        if (roll == 7) Khata.stable(lot, level.getRandom());
        else if (roll == 8) Khata.field(lot, level.getRandom());
        else for (int x : new int[] {-4, 3}) for (int z : new int[] {-4, 3}) Khata.tree(lot, x, z, level.getRandom());
    }

    private static void square(Khata.Plan p, int size, RandomSource random) {
        for (int k = -8; k <= 8; k++) for (int w = -1; w <= 1; w++) {
            p.put(k, 0, w, Blocks.DIRT_PATH);
            p.put(w, 0, k, Blocks.DIRT_PATH);
        }
        Khata.well(p, 3, 3);
        Khata.tree(p, -5, -5, random);
        p.put(-3, 1, -5, Khata.turned(Khata.own("lava"), Direction.EAST));
        p.put(4, 1, -4, Khata.own("litavry"));
        p.put(-4, 1, 4, Khata.own("viz"));
        // market stalls in bigger places
        if (size > 1) {
            for (int x : new int[] {-6, 6}) {
                Plans.place(new Khata.Plan(p.level(), p.at(x, 0, 6), Rotation.NONE), "stall_" + random.nextInt(3));
                Khata.villager(p, x, 7);
            }
        }
        for (int i = 0; i < size + 1; i++) Khata.villager(p, -2 + i, -2);
    }

    // a wooden cossack church with three domes
    static void church(WorldGenLevel level, BlockPos at) {
        Khata.Plan p = new Khata.Plan(level, at, Rotation.NONE);
        if (!p.free(8)) return;
        p.level(8);
        int[][] towers = {{0, 4, 12}, {-6, 3, 8}, {6, 3, 8}};
        for (int[] t : towers) {
            int cx = t[0], r = t[1], h = t[2];
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                boolean edge = Math.abs(x) == r || Math.abs(z) == r;
                p.put(cx + x, 0, z, Blocks.SPRUCE_PLANKS);
                for (int y = 1; y <= h; y++) if (edge) p.put(cx + x, y, z, y % 4 == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
            }
            for (int k = 0; k <= r; k++) for (int x = -r - 1 + k; x <= r + 1 - k; x++) for (int z = -r - 1 + k; z <= r + 1 - k; z++) {
                if (Math.abs(x) == r + 1 - k || Math.abs(z) == r + 1 - k) p.put(cx + x, h + 1 + k, z, Blocks.DARK_OAK_PLANKS);
            }
            int top = h + r + 2;
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                p.put(cx + x, top, z, Blocks.OXIDIZED_COPPER);
                p.put(cx + x, top + 1, z, Blocks.OXIDIZED_COPPER);
            }
            p.put(cx, top + 2, 0, Blocks.OXIDIZED_COPPER);
            p.put(cx, top + 3, 0, Blocks.GOLD_BLOCK);
            p.put(cx, top + 4, 0, Blocks.LIGHTNING_ROD);
            p.put(cx, 5, -r, Blocks.YELLOW_STAINED_GLASS);
            p.put(cx, 5, r, Blocks.YELLOW_STAINED_GLASS);
        }
        // openings between the parts and the entrance
        for (int y = 1; y <= 3; y++) {
            p.put(0, y, -4, Blocks.AIR);
            for (int x : new int[] {-4, -3, 3, 4}) p.put(x, y, 0, Blocks.AIR);
        }
        p.put(0, 1, 3, Blocks.LECTERN);
        for (int x : new int[] {-2, 2}) p.put(x, 1, 3, Khata.own("kahanets").defaultBlockState().setValue(BlockStateProperties.LIT, true));
    }

    // the ground height of a street column, or MIN_VALUE when there is water or nothing
    private static int ground(WorldGenLevel level, int x, int y, int z) {
        for (int dy = 3; dy >= -4; dy--) {
            BlockState state = level.getBlockState(new BlockPos(x, y + dy, z));
            if (!state.getFluidState().isEmpty()) return Integer.MIN_VALUE;
            if (state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(Blocks.DIRT_PATH)) return y + dy;
        }
        return Integer.MIN_VALUE;
    }

    private static boolean water(WorldGenLevel level, BlockPos pos) {
        for (int dy = 0; dy >= -4; dy--) if (!level.getBlockState(pos.offset(0, dy, 0)).getFluidState().isEmpty()) return true;
        return false;
    }

    // streets run between the lots; where they meet a river a bridge is laid
    private static void streets(WorldGenLevel level, BlockPos center, int reach) {
        int length = reach * STEP + 32;
        for (int line = -reach; line < reach; line++) {
            int offset = line * STEP + 10;
            for (Direction.Axis axis : new Direction.Axis[] {Direction.Axis.X, Direction.Axis.Z}) {
                street(level, center, axis, offset, length);
            }
        }
    }

    private static void street(WorldGenLevel level, BlockPos center, Direction.Axis axis, int offset, int length) {
        boolean alongX = axis == Direction.Axis.X;
        int lastLand = Integer.MIN_VALUE, height = center.getY(), wet = 0;
        for (int k = -length; k <= length; k++) {
            int x = center.getX() + (alongX ? k : offset), z = center.getZ() + (alongX ? offset : k);
            int y = ground(level, x, height, z);
            if (y == Integer.MIN_VALUE) {
                if (water(level, new BlockPos(x, height, z))) wet++;
                continue;
            }
            if (wet > 0 && wet <= 28 && lastLand != Integer.MIN_VALUE) bridge(level, center, alongX, offset, lastLand, k, height);
            wet = 0;
            lastLand = k;
            height = y;
            for (int w = 0; w <= 1; w++) {
                BlockPos at = new BlockPos(x + (alongX ? 0 : w), y, z + (alongX ? w : 0));
                if (level.getBlockState(at).is(BlockTags.DIRT) && Mazanka.vegetation(level.getBlockState(at.above()))) {
                    level.setBlock(at.above(), Blocks.AIR.defaultBlockState(), 2);
                    level.setBlock(at, Blocks.DIRT_PATH.defaultBlockState(), 2);
                }
            }
        }
    }

    private static void bridge(WorldGenLevel level, BlockPos center, boolean alongX, int offset, int from, int to, int height) {
        for (int k = from; k <= to; k++) for (int w = -1; w <= 2; w++) {
            BlockPos at = new BlockPos(center.getX() + (alongX ? k : offset + w), height, center.getZ() + (alongX ? offset + w : k));
            level.setBlock(at, Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
            if (w != -1 && w != 2) continue;
            BlockState rail = Khata.sides(Blocks.SPRUCE_FENCE.defaultBlockState(), !alongX && k < to, alongX && k < to,
                    !alongX && k > from, alongX && k > from);
            level.setBlock(at.above(), rail, 2);
            if ((k - from) % 4 == 0) {
                for (int dy = 1; dy <= 6 && !level.getBlockState(at.below(dy)).getFluidState().isEmpty(); dy++) {
                    level.setBlock(at.below(dy), Blocks.SPRUCE_LOG.defaultBlockState(), 2);
                }
            }
        }
    }
}
