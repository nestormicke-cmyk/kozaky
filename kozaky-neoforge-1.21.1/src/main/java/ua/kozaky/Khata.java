package ua.kozaky;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/** Houses and farmsteads. Plans are drawn facing north and turned as a whole. */
public class Khata {
    private static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    static Rotation facing(Direction front) {
        for (Rotation rotation : Rotation.values()) if (rotation.rotate(Direction.NORTH) == front) return rotation;
        return Rotation.NONE;
    }

    /** Local coordinates around a centre, y = 0 is the floor. */
    record Plan(WorldGenLevel level, BlockPos center, Rotation turn) {
        BlockPos at(int x, int y, int z) { return center.offset(new BlockPos(x, y, z).rotate(turn)); }

        BlockState get(int x, int y, int z) { return level.getBlockState(at(x, y, z)); }

        void put(int x, int y, int z, BlockState state) {
            BlockState turned = state.rotate(turn);
            if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                turned = turned.setValue(BlockStateProperties.HORIZONTAL_FACING,
                        turn.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
            }
            for (Direction side : SIDES) {
                BooleanProperty from = side(side), to = side(turn.rotate(side));
                if (state.hasProperty(from) && turned.hasProperty(to)) turned = turned.setValue(to, state.getValue(from));
            }
            level.setBlock(at(x, y, z), turned, 2);
        }

        void put(int x, int y, int z, Block block) { put(x, y, z, block.defaultBlockState()); }

        void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
            for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) put(x, y, z, state);
        }

        // untouched ground: nothing but earth and plants
        boolean free(int r) {
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                BlockState floor = get(x, 0, z);
                if (!floor.getFluidState().isEmpty()) return false;
                if (!floor.is(BlockTags.DIRT) && !floor.is(BlockTags.SAND) && !Mazanka.vegetation(floor)) return false;
                if (Mazanka.vegetation(floor) && Mazanka.vegetation(get(x, -2, z))) return false;
                if (!Mazanka.vegetation(get(x, 1, z)) && !get(x, 1, z).is(BlockTags.DIRT)) return false;
                for (int y = 2; y <= 6; y++) if (!Mazanka.vegetation(get(x, y, z))) return false;
            }
            return true;
        }

        void level(int r) {
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                if (Mazanka.vegetation(get(x, -1, z))) put(x, -1, z, Blocks.DIRT);
                put(x, 0, z, Blocks.GRASS_BLOCK);
                for (int y = 1; y <= 7; y++) if (!get(x, y, z).isAir()) put(x, y, z, Blocks.AIR);
            }
        }
    }

    private static BooleanProperty side(Direction direction) {
        return switch (direction) {
            case NORTH -> BlockStateProperties.NORTH;
            case EAST -> BlockStateProperties.EAST;
            case SOUTH -> BlockStateProperties.SOUTH;
            default -> BlockStateProperties.WEST;
        };
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, T value) {
        return state.hasProperty(property) ? state.setValue(property, value) : state;
    }

    private static BlockState sides(BlockState state, boolean n, boolean e, boolean s, boolean w) {
        state = with(state, BlockStateProperties.NORTH, n);
        state = with(state, BlockStateProperties.EAST, e);
        state = with(state, BlockStateProperties.SOUTH, s);
        return with(state, BlockStateProperties.WEST, w);
    }

    private static BlockState turned(Block block, Direction direction) {
        return with(block.defaultBlockState(), BlockStateProperties.HORIZONTAL_FACING, direction);
    }

    private static Block find(String namespace, String name, Block otherwise) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, name);
        return BuiltInRegistries.BLOCK.containsKey(id) ? BuiltInRegistries.BLOCK.get(id) : otherwise;
    }

    private static Block own(String name) { return find(Kozaky.ID, name, Blocks.AIR); }

    private static <T> T pick(RandomSource random, List<T> list) { return Mazanka.pick(random, list); }

    static boolean house(WorldGenLevel level, BlockPos center, Rotation turn) {
        Plan p = new Plan(level, center, turn);
        if (!p.free(8)) return false;
        p.level(8);
        RandomSource random = level.getRandom();

        Block wall = find("mazanka", "mazankablock", Blocks.CALCITE);
        String colour = pick(random, List.of("lightblue", "yellow", "red", "blue", "green", "cyan", "orange", "pink"));
        Block corner = random.nextBoolean() ? find("mazanka", colour + "mazankablock", Blocks.STRIPPED_OAK_LOG) : wall;
        boolean dark = random.nextBoolean();
        Block stairs = find("mazanka", dark ? "darckocheretstair" : "ocheretstair", dark ? Blocks.DARK_OAK_STAIRS : Blocks.SPRUCE_STAIRS);
        Block slab = find("mazanka", dark ? "darckocheretslab" : "ocheretslab", dark ? Blocks.DARK_OAK_SLAB : Blocks.SPRUCE_SLAB);
        Block window = find("mazanka", "smallwindow", Blocks.GLASS_PANE);
        Block shutter = pick(random, List.of(Blocks.WARPED_TRAPDOOR, Blocks.OAK_TRAPDOOR, Blocks.SPRUCE_TRAPDOOR, Blocks.MANGROVE_TRAPDOOR));
        Block door = pick(random, List.of(Blocks.SPRUCE_DOOR, Blocks.OAK_DOOR, Blocks.DARK_OAK_DOOR, Blocks.MANGROVE_DOOR));
        Block floor = pick(random, List.of(Blocks.SPRUCE_PLANKS, Blocks.OAK_PLANKS, Blocks.PACKED_MUD));
        Block base = pick(random, List.of(Blocks.MUD_BRICK_SLAB, Blocks.BRICK_SLAB, Blocks.SMOOTH_SANDSTONE_SLAB));
        boolean porch = random.nextInt(3) != 0;

        // walls, floor, ceiling
        for (int x = -5; x <= 5; x++) for (int z = -3; z <= 4; z++) {
            boolean edgeX = Math.abs(x) == 5, edgeZ = z == -3 || z == 4;
            p.put(x, 0, z, edgeX || edgeZ ? Blocks.MUD_BRICKS : floor);
            for (int y = 1; y <= 3; y++) {
                p.put(x, y, z, edgeX && edgeZ ? corner.defaultBlockState()
                        : edgeX || edgeZ ? wall.defaultBlockState() : Blocks.AIR.defaultBlockState());
            }
            p.put(x, 4, z, Blocks.SPRUCE_PLANKS);
        }
        // the earth bench around the house (pryzba)
        for (int x = -6; x <= 6; x++) {
            if (Math.abs(x) > 1) p.put(x, 1, -4, base);
            p.put(x, 1, 5, base);
        }
        for (int z = -3; z <= 4; z++) {
            p.put(-6, 1, z, base);
            p.put(6, 1, z, base);
        }
        // hip roof with wide eaves
        for (int k = 0; k <= 4; k++) {
            int x0 = -6 + k, x1 = 6 - k, z0 = -4 + k, z1 = 5 - k, y = 4 + k;
            for (int x = x0 + 1; x < x1; x++) {
                p.put(x, y, z0, turned(stairs, Direction.SOUTH));
                p.put(x, y, z1, turned(stairs, Direction.NORTH));
            }
            for (int z = z0 + 1; z < z1; z++) {
                p.put(x0, y, z, turned(stairs, Direction.EAST));
                p.put(x1, y, z, turned(stairs, Direction.WEST));
            }
            var shape = BlockStateProperties.STAIRS_SHAPE;
            p.put(x0, y, z0, with(turned(stairs, Direction.SOUTH), shape, StairsShape.OUTER_LEFT));
            p.put(x1, y, z0, with(turned(stairs, Direction.SOUTH), shape, StairsShape.OUTER_RIGHT));
            p.put(x0, y, z1, with(turned(stairs, Direction.NORTH), shape, StairsShape.OUTER_RIGHT));
            p.put(x1, y, z1, with(turned(stairs, Direction.NORTH), shape, StairsShape.OUTER_LEFT));
        }
        for (int x = -1; x <= 1; x++) for (int z = 0; z <= 1; z++) p.put(x, 9, z, slab);
        // chimney
        int chimney = random.nextBoolean() ? 3 : -3;
        for (int y = 5; y <= 9; y++) p.put(chimney, y, 2, Blocks.BRICKS);
        p.put(chimney, 10, 2, Blocks.BRICK_WALL);
        p.put(chimney, 11, 2, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.SIGNAL_FIRE, false));
        // windows with shutters
        for (int x : new int[] {-3, 3}) {
            p.put(x, 2, -3, sides(window.defaultBlockState(), false, true, false, true));
            p.put(x, 2, 4, sides(window.defaultBlockState(), false, true, false, true));
            for (int d : new int[] {-1, 1}) {
                p.put(x + d, 2, -4, turned(shutter, Direction.NORTH).setValue(BlockStateProperties.OPEN, true));
            }
        }
        for (int x : new int[] {-5, 5}) p.put(x, 2, 0, sides(window.defaultBlockState(), true, false, true, false));
        BlockState leaf = turned(door, Direction.SOUTH);
        p.put(0, 1, -3, leaf.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
        p.put(0, 2, -3, leaf.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
        if (porch) {
            for (int y = 1; y <= 3; y++) {
                p.put(-2, y, -6, Blocks.OAK_FENCE);
                p.put(2, y, -6, Blocks.OAK_FENCE);
            }
            for (int x = -2; x <= 2; x++) for (int z = -6; z <= -5; z++) p.put(x, 4, z, slab);
            p.put(0, 3, -5, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        }
        interior(p, random);
        yard(p, random);
        return true;
    }

    // m mirrors the room, so the oven can stand on either side
    private static void interior(Plan p, RandomSource random) {
        int m = random.nextBoolean() ? 1 : -1;
        int oven = m > 0 ? 3 : -4;
        p.put(oven, 1, 3, turned(own("pich"), Direction.NORTH));
        p.put(4 * m, 1, 1, own(pick(random, List.of("bochka", "glechyk", "kazan"))));
        if (random.nextBoolean()) p.put(4 * m, 1, 0, own(pick(random, List.of("bochka", "glechyk", "zhorna"))));
        // table with benches by the far wall
        int table = -3 * m;
        List<String> food = List.of("borshch", "varenyky", "kulish", "halushky", "holubtsi", "pampushky", "palianytsia",
                "salo", "kvas", "ryazhanka", "uzvar");
        p.put(table, 1, -1, own("stil"));
        p.put(table, 2, -1, own(pick(random, food)));
        if (random.nextBoolean()) {
            p.put(table, 1, 0, own("stil"));
            p.put(table, 2, 0, random.nextBoolean() ? own("kahanets").defaultBlockState().setValue(BlockStateProperties.LIT, true)
                    : own(pick(random, food)).defaultBlockState());
        }
        p.put(-4 * m, 1, -1, turned(own("lava"), m > 0 ? Direction.EAST : Direction.WEST));
        // bed along the back wall
        Block bed = pick(random, List.of(Blocks.RED_BED, Blocks.WHITE_BED, Blocks.GREEN_BED, Blocks.BROWN_BED, Blocks.BLUE_BED));
        Direction head = m > 0 ? Direction.WEST : Direction.EAST;
        p.put(-3 * m, 1, 3, turned(bed, head).setValue(BlockStateProperties.BED_PART, BedPart.FOOT));
        p.put(-4 * m, 1, 3, turned(bed, head).setValue(BlockStateProperties.BED_PART, BedPart.HEAD));
        p.put(random.nextBoolean() ? 0 : -m, 1, 3, own("skrynia"));
        if (p.level().getBlockEntity(p.at(0, 1, 3)) instanceof Torba.Store chest) fillChest(chest, random);
        if (p.level().getBlockEntity(p.at(-m, 1, 3)) instanceof Torba.Store chest) fillChest(chest, random);
        // wall cloth, shelf and a runner on the floor
        Block banner = pick(random, List.of(Blocks.RED_WALL_BANNER, Blocks.WHITE_WALL_BANNER, Blocks.BLACK_WALL_BANNER));
        p.put(-4 * m, 3, 1, turned(banner, m > 0 ? Direction.EAST : Direction.WEST));
        p.put(4 * m, 2, -1, turned(Blocks.SPRUCE_TRAPDOOR, m > 0 ? Direction.WEST : Direction.EAST)
                .setValue(BlockStateProperties.HALF, Half.TOP));
        p.put(4 * m, 3, -1, pick(random, List.of(Blocks.POTTED_POPPY, Blocks.POTTED_CORNFLOWER, Blocks.POTTED_DANDELION,
                Blocks.POTTED_OXEYE_DAISY, Blocks.POTTED_RED_TULIP)));
        Block rug = pick(random, List.of(Blocks.RED_CARPET, Blocks.GREEN_CARPET, Blocks.BROWN_CARPET, Blocks.YELLOW_CARPET));
        for (int z = -2; z <= 1; z++) p.put(0, 1, z, rug);
        p.put(2 * m, 3, 0, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
    }

    private static void fillChest(Torba.Store chest, RandomSource random) {
        List<ItemStack> loot = List.of(new ItemStack(Kozaky.DUKAT.get(), 1 + random.nextInt(5)), new ItemStack(Kozaky.SIL.get(), 3),
                new ItemStack(Kozaky.TARANYA.get(), 2), new ItemStack(Kozaky.SALO.get()), new ItemStack(Kozaky.KHREST.get()),
                new ItemStack(Kozaky.NAMYSTO.get()), new ItemStack(Kozaky.LIULKA.get()), new ItemStack(Kozaky.KULI.get(), 6));
        for (int i = 0; i < 3; i++) chest.setItem(random.nextInt(27), pick(random, loot).copy());
    }

    private static void yard(Plan p, RandomSource random) {
        Block fence = random.nextBoolean() ? find("mazanka", "parkan", Blocks.OAK_FENCE) : own("tyn");
        for (int x = -8; x <= 8; x++) {
            if (Math.abs(x) > 1) p.put(x, 1, -8, sides(fence.defaultBlockState(), false, x < 8 && x != -2, false, x > -8 && x != 2));
            p.put(x, 1, 8, sides(fence.defaultBlockState(), false, x < 8, false, x > -8));
        }
        for (int z = -7; z <= 7; z++) {
            p.put(-8, 1, z, sides(fence.defaultBlockState(), true, false, true, false));
            p.put(8, 1, z, sides(fence.defaultBlockState(), true, false, true, false));
        }
        // pots drying on the fence
        for (int x : new int[] {-6, -4, 5}) if (random.nextBoolean()) p.put(x, 2, -8, own("glechyk"));
        for (int z = -8; z <= -4; z++) p.put(0, 0, z, Blocks.DIRT_PATH);
        // flowers under the front windows
        List<Block> flowers = List.of(Blocks.POPPY, Blocks.CORNFLOWER, Blocks.DANDELION, Blocks.OXEYE_DAISY, Blocks.PINK_TULIP,
                Blocks.ALLIUM, Blocks.AZURE_BLUET);
        for (int x = -6; x <= 6; x++) {
            if (Math.abs(x) <= 2) continue;
            if (random.nextInt(4) != 0) p.put(x, 1, -5, pick(random, flowers));
        }
        for (int x : new int[] {-7, 7}) if (random.nextBoolean()) {
            BlockState tall = pick(random, List.of(Blocks.SUNFLOWER, Blocks.ROSE_BUSH, Blocks.PEONY, Blocks.LILAC)).defaultBlockState();
            p.put(x, 1, -6, tall.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
            p.put(x, 2, -6, tall.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
        }
        // different things behind and beside the house
        if (random.nextBoolean()) {
            BlockState log = Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z);
            p.fill(-7, 1, 6, -5, 1, 7, log);
            p.fill(-7, 2, 6, -6, 2, 7, log);
        } else {
            p.fill(-7, 1, 6, -5, 2, 7, Blocks.HAY_BLOCK.defaultBlockState());
            p.put(-6, 3, 7, Blocks.HAY_BLOCK);
        }
        if (random.nextBoolean()) {
            tree(p, 5, 7, random);
        } else {
            for (int x = 2; x <= 7; x++) {
                p.put(x, 0, 7, Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7));
                p.put(x, 1, 7, random.nextBoolean() ? Blocks.CARROTS : Blocks.BEETROOTS);
            }
        }
        if (random.nextBoolean()) p.put(-7, 1, 1, turned(own("lava"), Direction.EAST));
        p.put(7, 1, random.nextInt(5) - 2, own(pick(random, List.of("bochka", "kazan", "viz", "glechyk"))));
        for (int i = random.nextInt(4); i > 0; i--) animal(p, EntityType.CHICKEN, -7, -4 + i);
    }

    private static void tree(Plan p, int x, int z, RandomSource random) {
        boolean cherry = random.nextInt(3) != 0;
        BlockState leaves = (cherry ? Blocks.CHERRY_LEAVES : Blocks.OAK_LEAVES).defaultBlockState()
                .setValue(BlockStateProperties.PERSISTENT, true);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int y = 3; y <= 5; y++) {
            if (Math.abs(dx) + Math.abs(dz) + Math.abs(y - 4) <= 3) p.put(x + dx, y, z + dz, leaves);
        }
        p.fill(x, 1, z, x, 4, z, (cherry ? Blocks.CHERRY_LOG : Blocks.OAK_LOG).defaultBlockState());
    }

    private static void animal(Plan p, EntityType<? extends Mob> type, int x, int z) {
        Mob mob = type.create(p.level().getLevel());
        if (mob == null) return;
        BlockPos at = p.at(x, 1, z);
        mob.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        mob.setPersistenceRequired();
        p.level().addFreshEntity(mob);
    }

    private static void villager(Plan p, int x, int z) {
        Chumak chumak = Chumak.TYPE.get().create(p.level().getLevel());
        if (chumak == null) return;
        BlockPos at = p.at(x, 1, z);
        chumak.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        chumak.getPersistentData().putLong("kozaky_home", at.asLong());
        chumak.setCustomName(Component.translatable("kozaky.selianyn"));
        chumak.setPersistenceRequired();
        p.level().addFreshEntity(chumak);
    }

    /** A square with houses around it, doors to the middle, and farm lots in the corners. */
    static boolean khutir(WorldGenLevel level, BlockPos center) {
        RandomSource random = level.getRandom();
        Plan middle = new Plan(level, center, Rotation.NONE);
        if (!middle.free(8)) return false;
        int built = 0;
        List<Direction> spots = new ArrayList<>(List.of(SIDES));
        for (Direction side : spots) {
            BlockPos at = center.relative(side, 19);
            if (house(level, at, facing(side.getOpposite()))) {
                built++;
                Plan home = new Plan(level, at, facing(side.getOpposite()));
                villager(home, 0, -1);
                if (random.nextBoolean()) villager(home, 1, -7);
                for (int i = 9; i <= 11; i++) level.setBlock(center.relative(side, i), Blocks.DIRT_PATH.defaultBlockState(), 2);
            }
        }
        if (built < 2) return false;
        middle.level(8);
        for (int x = -8; x <= 8; x++) {
            middle.put(x, 0, 0, Blocks.DIRT_PATH);
            middle.put(0, 0, x, Blocks.DIRT_PATH);
        }
        well(middle, 3, 3);
        tree(middle, -5, -5, random);
        middle.put(-3, 1, -5, turned(own("lava"), Direction.EAST));
        middle.put(-5, 1, -3, turned(own("lava"), Direction.SOUTH));
        middle.put(4, 1, -4, own("litavry"));
        middle.put(-4, 1, 4, own("viz"));
        // corner lots: stable, field, orchard, apiary
        List<Integer> kinds = new ArrayList<>(List.of(0, 1, 2, 3));
        for (int dx : new int[] {-18, 18}) for (int dz : new int[] {-18, 18}) {
            int kind = kinds.remove(random.nextInt(kinds.size()));
            Plan lot = new Plan(level, center.offset(dx, 0, dz), Rotation.NONE);
            if (!lot.free(7)) continue;
            lot.level(7);
            switch (kind) {
                case 0 -> stable(lot, random);
                case 1 -> field(lot, random);
                case 2 -> {
                    for (int x : new int[] {-4, 3}) for (int z : new int[] {-4, 3}) tree(lot, x, z, random);
                    animal(lot, EntityType.SHEEP, 0, 0);
                    animal(lot, EntityType.SHEEP, 1, 1);
                }
                default -> {
                    for (int x = -5; x <= 5; x += 3) for (int z = -3; z <= 3; z += 6) {
                        lot.put(x, 1, z, Blocks.OAK_FENCE);
                        lot.put(x, 2, z, Blocks.BEEHIVE);
                    }
                    for (int i = 0; i < 24; i++) {
                        lot.put(random.nextInt(13) - 6, 1, random.nextInt(5) - 2, random.nextBoolean() ? Blocks.CORNFLOWER : Blocks.DANDELION);
                    }
                }
            }
        }
        return true;
    }

    private static void well(Plan p, int x, int z) {
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            if (dx != 0 || dz != 0) p.put(x + dx, 1, z + dz, Blocks.STRIPPED_OAK_LOG);
        }
        p.put(x, 0, z, Blocks.WATER);
        p.fill(x + 3, 1, z, x + 3, 4, z, Blocks.OAK_LOG.defaultBlockState());
        p.fill(x, 5, z, x + 4, 5, z, sides(Blocks.OAK_FENCE.defaultBlockState(), false, true, false, true));
        p.put(x, 4, z, Blocks.CHAIN);
        p.put(x, 3, z, Blocks.CHAIN);
    }

    private static void stable(Plan p, RandomSource random) {
        for (int x : new int[] {-5, 0, 5}) for (int z : new int[] {0, 5}) p.fill(x, 1, z, x, 3, z, Blocks.OAK_LOG.defaultBlockState());
        for (int x = -6; x <= 6; x++) {
            for (int z = -1; z <= 6; z++) p.put(x, z < 1 || z > 4 ? 4 : 5, z, Blocks.SPRUCE_SLAB);
            if (Math.abs(x) <= 5) p.put(x, 1, 5, sides(Blocks.OAK_FENCE.defaultBlockState(), false, x < 5, false, x > -5));
        }
        p.fill(-4, 1, 4, -3, 1, 4, Blocks.HAY_BLOCK.defaultBlockState());
        p.put(3, 1, 4, Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3));
        for (int x = -6; x <= 6; x++) {
            if (Math.abs(x) > 1) p.put(x, 1, -6, sides(Blocks.OAK_FENCE.defaultBlockState(), false, x < 6 && x != -2, false, x > -6 && x != 2));
        }
        animal(p, EntityType.HORSE, -2, 2);
        animal(p, EntityType.HORSE, 2, 2);
        animal(p, random.nextBoolean() ? EntityType.COW : EntityType.PIG, 0, -2);
    }

    private static void field(Plan p, RandomSource random) {
        Block crop = pick(random, List.of(Blocks.WHEAT, Blocks.CARROTS, Blocks.BEETROOTS, Blocks.POTATOES));
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
            if (z % 4 == 0) {
                p.put(x, 0, z, Blocks.WATER);
                continue;
            }
            p.put(x, 0, z, Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7));
            p.put(x, 1, z, crop);
        }
        // scarecrow
        p.put(0, 0, 2, Blocks.DIRT);
        p.put(0, 1, 2, Blocks.OAK_FENCE);
        p.put(0, 2, 2, Blocks.HAY_BLOCK);
        p.put(0, 3, 2, Blocks.CARVED_PUMPKIN);
    }
}
