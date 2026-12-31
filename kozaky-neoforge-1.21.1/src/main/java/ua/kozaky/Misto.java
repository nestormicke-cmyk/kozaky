package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

/** A walled town and the great Sich on its island. */
public class Misto {
    // set by the test commands: build here, whatever the ground is like
    static boolean force;

    private static boolean natural(BlockState state) { return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND); }

    // most of every fourth column must be open land; a few bumps and trees are fine
    private static boolean flat(Khata.Plan p, int size) {
        if (force) return true;
        int total = 0, bad = 0;
        for (int x = -size; x <= size; x += 4) for (int z = -size; z <= size; z += 4) {
            total++;
            boolean good = !Mazanka.vegetation(p.get(x, -6, z));
            for (int y = 4; y <= 9 && good; y++) good = Mazanka.vegetation(p.get(x, y, z)) || natural(p.get(x, y, z));
            if (!good) bad++;
        }
        return bad * 10 <= total;
    }

    private static void clear(Khata.Plan p, int x, int z) {
        for (int y = -6; y <= -1; y++) if (Mazanka.vegetation(p.get(x, y, z))) p.put(x, y, z, Blocks.DIRT);
        for (int y = 1; y <= 14; y++) if (!p.get(x, y, z).isAir()) p.put(x, y, z, Blocks.AIR);
    }

    private static void later(WorldGenLevel level, BlockPos center, int x, int z, Direction front, String plan) {
        Mista.JOBS.add(() -> Plans.place(new Khata.Plan(level, center.offset(x, 0, z), Khata.facing(front)), plan));
    }

    private static void person(Khata.Plan p, int x, int z, String name, boolean soldier) {
        Chumak person = Chumak.TYPE.get().create(p.level().getLevel());
        if (person == null) return;
        BlockPos at = p.at(x, 1, z);
        person.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        person.getPersistentData().putLong("kozaky_home", at.asLong());
        if (soldier) Stosunky.arm(person, p.level().getRandom());
        if (soldier && person.getMainHandItem().isEmpty()) {
            person.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Kozaky.SHABLIA.get()));
        }
        if (name.equals("kozaky.otaman")) {
            person.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Kozaky.BULAVA.get()));
            person.setCustomNameVisible(true);
        }
        person.setCustomName(Component.translatable(name));
        person.setPersistenceRequired();
        p.level().addFreshEntity(person);
    }

    static boolean town(WorldGenLevel level, BlockPos center) {
        Khata.Plan p = new Khata.Plan(level, center, Rotation.NONE);
        int size = 60;
        if (!flat(p, size)) return false;
        for (int strip = -size; strip <= size; strip += 5) {
            int from = strip;
            Mista.JOBS.add(() -> {
                RandomSource random = level.getRandom();
                for (int x = from; x < from + 5 && x <= size; x++) for (int z = -size; z <= size; z++) {
                    clear(p, x, z);
                    int reach = Math.max(Math.abs(x), Math.abs(z));
                    boolean avenue = Math.abs(x) <= 2 || Math.abs(z) <= 2;
                    boolean paved = reach <= 17 || avenue;
                    boolean street = Math.abs(Math.abs(x) - 33) <= 1 && reach < 54 || Math.abs(Math.abs(z) - 33) <= 1 && reach < 54;
                    Block floor = paved ? (random.nextInt(4) == 0 ? Blocks.STONE_BRICKS : random.nextInt(5) == 0 ? Blocks.ANDESITE : Blocks.COBBLESTONE)
                            : street ? Blocks.DIRT_PATH : Blocks.GRASS_BLOCK;
                    p.put(x, 0, z, floor);
                    // the town wall
                    if (reach >= 56 && reach <= 57 && !(Math.abs(x) <= 6 || Math.abs(z) <= 6)) {
                        int top = 5 + Math.floorMod(x + z, 2);
                        for (int y = 1; y <= top; y++) p.put(x, y, z, Blocks.DARK_OAK_LOG);
                        p.put(x, top + 1, z, Blocks.SPRUCE_FENCE);
                    }
                }
            });
        }
        RandomSource random = level.getRandom();
        later(level, center, 0, -26, Direction.SOUTH, "ratusha");
        later(level, center, 0, 26, Direction.NORTH, "church");
        for (int x : new int[] {-31, -16, 31}) later(level, center, x, -23, Direction.SOUTH, "kamyanytsia_" + random.nextInt(4));
        later(level, center, 16, -23, Direction.SOUTH, "kuznya");
        Mista.JOBS.add(() -> {
            Maister.spawn(level, Maister.KOVAL, center.offset(14, 1, -22));
            Maister.spawn(level, Maister.ZNAKHARKA, center.offset(-13, 1, 4));
            Maister.spawn(level, Maister.SUDIA, center.offset(13, 1, 4));
            Maister.spawn(level, Maister.KOBZAR, center.offset(5, 1, 9));
            Maister.spawn(level, Maister.PIP, center.offset(0, 1, 15));
            Maister.spawn(level, Maister.VOROZHKA, center.offset(-12, 1, 12));
            Maister.spawn(level, Maister.PYSAR, center.offset(3, 1, -14));
        });
        for (int x : new int[] {-33, -20, 20, 33}) later(level, center, x, 23, Direction.NORTH, "kamyanytsia_" + random.nextInt(4));
        for (int z : new int[] {-8, 8}) {
            later(level, center, 24, z, Direction.WEST, "kamyanytsia_" + random.nextInt(4));
            later(level, center, -24, z, Direction.EAST, "kamyanytsia_" + random.nextInt(4));
        }
        for (int x : new int[] {-24, -10, 10, 24}) {
            later(level, center, x, -43, Direction.SOUTH, "kamyanytsia_" + random.nextInt(4));
            later(level, center, x, 43, Direction.NORTH, "kamyanytsia_" + random.nextInt(4));
        }
        for (int z : new int[] {-43, -20, -7, 7, 20, 43}) {
            later(level, center, 43, z, Direction.WEST, "kamyanytsia_" + random.nextInt(4));
            later(level, center, -43, z, Direction.EAST, "kamyanytsia_" + random.nextInt(4));
        }
        later(level, center, 0, -56, Direction.NORTH, "gate");
        later(level, center, 0, 56, Direction.SOUTH, "gate");
        later(level, center, 56, 0, Direction.EAST, "gate");
        later(level, center, -56, 0, Direction.WEST, "gate");
        for (int x : new int[] {-54, 54}) for (int z : new int[] {-54, 54}) later(level, center, x, z, Direction.NORTH, "vezha");
        Mista.JOBS.add(() -> {
            for (int x : new int[] {-11, 11}) for (int z : new int[] {-9, 9}) {
                Plans.place(new Khata.Plan(level, center.offset(x, 0, z), Khata.facing(z < 0 ? Direction.SOUTH : Direction.NORTH)),
                        "stall_" + level.getRandom().nextInt(3));
            }
            Plans.place(new Khata.Plan(level, center.offset(-2, 0, 0), Rotation.NONE), "well");
            for (int i = 0; i < 24; i++) person(p, random.nextInt(29) - 14, random.nextInt(13) - 6, "kozaky.selianyn", false);
            for (int gx : new int[] {-4, 4}) for (int gz : new int[] {-50, 50}) person(p, gx, gz, "kozaky.kozak", true);
        });
        return true;
    }

    static boolean sich(WorldGenLevel level, BlockPos center) {
        Khata.Plan p = new Khata.Plan(level, center, Rotation.NONE);
        int size = 50;
        if (!flat(p, size)) return false;
        for (int strip = -size; strip <= size; strip += 5) {
            int from = strip;
            Mista.JOBS.add(() -> island(p, from, Math.min(size, from + 4), size));
        }
        for (int x : new int[] {-11, 11}) {
            later(level, center, x, -27, Direction.SOUTH, "kurin");
            later(level, center, x, 27, Direction.NORTH, "kurin");
            later(level, center, 27, x, Direction.WEST, "kurin");
            later(level, center, -27, x, Direction.EAST, "kurin");
        }
        later(level, center, 0, 0, Direction.NORTH, "church");
        later(level, center, 0, -38, Direction.NORTH, "gate");
        later(level, center, 0, 38, Direction.SOUTH, "gate");
        later(level, center, 38, 0, Direction.EAST, "gate");
        later(level, center, -38, 0, Direction.WEST, "gate");
        for (int x : new int[] {-24, 24}) for (int z : new int[] {-24, 24}) later(level, center, x, z, Direction.NORTH, "vezha");
        Mista.JOBS.add(() -> garrison(p));
        return true;
    }

    private static void island(Khata.Plan p, int from, int to, int size) {
        RandomSource random = p.level().getRandom();
        for (int x = from; x <= to; x++) for (int z = -size; z <= size; z++) {
            double d = Math.sqrt(x * x + z * z);
            if (d > size) continue;
            clear(p, x, z);
            boolean road = Math.abs(x) <= 2 || Math.abs(z) <= 2;
            if (d >= 43) {
                // a wide river around the island, with four bridges
                p.put(x, -3, z, Blocks.DIRT);
                p.put(x, -2, z, Blocks.WATER);
                p.put(x, -1, z, Blocks.WATER);
                p.put(x, 0, z, road ? Blocks.SPRUCE_PLANKS : Blocks.AIR);
                if (road && (Math.abs(x) == 2 || Math.abs(z) == 2)) p.put(x, 1, z, Blocks.SPRUCE_FENCE);
                continue;
            }
            Block floor = d < 36 ? (random.nextInt(4) == 0 ? Blocks.COARSE_DIRT : random.nextInt(6) == 0 ? Blocks.PACKED_MUD : Blocks.DIRT_PATH)
                    : Blocks.GRASS_BLOCK;
            p.put(x, 0, z, road ? Blocks.DIRT_PATH : floor);
            if (road) continue;
            if (d >= 37 && d < 38.4) {
                int top = 4 + Math.floorMod(x * 7 + z * 13, 3);
                for (int y = 1; y <= top; y++) p.put(x, y, z, Blocks.DARK_OAK_LOG);
                p.put(x, top + 1, z, Blocks.SPRUCE_FENCE);
                if (Math.floorMod(x * 3 + z, 19) == 0) p.put(x, top + 2, z, Blocks.LANTERN);
            } else if (d >= 38.4 && d < 41.5) {
                int height = d < 40 ? 2 : 1;
                for (int y = 1; y <= height; y++) p.put(x, y, z, y == height ? Blocks.GRASS_BLOCK : Blocks.COARSE_DIRT);
            } else if (d >= 35.5 && d < 37) {
                p.put(x, 2, z, Blocks.SPRUCE_SLAB);
            }
        }
    }

    private static void garrison(Khata.Plan p) {
        RandomSource random = p.level().getRandom();
        p.put(-12, 1, -15, Blocks.CAMPFIRE);
        p.put(12, 1, -15, Blocks.CAMPFIRE);
        p.put(-10, 1, -15, Khata.own("kazan"));
        p.put(10, 1, -15, Khata.own("kazan"));
        p.put(-6, 1, -14, Khata.own("litavry"));
        p.put(14, 1, 14, Khata.own("mishen"));
        p.put(-14, 1, 14, Khata.own("viz"));
        for (int x : new int[] {-5, 5}) {
            for (int y = 1; y <= 10; y++) p.put(x, y, -15, Blocks.SPRUCE_FENCE);
            for (int d = 1; d <= 4; d++) {
                p.put(x + d, 10, -15, Blocks.RED_WOOL);
                p.put(x + d, 9, -15, Blocks.YELLOW_WOOL);
            }
        }
        // cannons guard the four gates
        for (int side = -7; side <= 7; side += 14) {
            cannon(p, side, -33, 180);
            cannon(p, side, 33, 0);
            cannon(p, 33, side, -90);
            cannon(p, -33, side, 90);
        }
        person(p, 0, -13, "kozaky.otaman", true);
        for (int i = 0; i < 26; i++) {
            int x = random.nextInt(31) - 15;
            int z = -20 + random.nextInt(8);
            person(p, x, i % 2 == 0 ? z : -z, "kozaky.kozak", true);
        }
    }

    private static void cannon(Khata.Plan p, int x, int z, float yaw) {
        Garmata cannon = Garmata.TYPE.get().create(p.level().getLevel());
        if (cannon == null) return;
        BlockPos at = p.at(x, 1, z);
        cannon.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0);
        p.level().addFreshEntity(cannon);
    }
}
