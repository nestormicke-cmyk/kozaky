package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Big places of the steppe: khutir, Sich, raider camp and windmill. */
public class Sporudy extends Feature<NoneFeatureConfiguration> {
    static final String[] NAMES = {"khutir", "sich", "stan", "mlyn"};

    static {
        for (String name : NAMES) Mazanka.FEATURES.register(name, () -> new Sporudy(name));
    }

    static void load() {}

    private final String kind;

    private Sporudy(String kind) {
        super(NoneFeatureConfiguration.CODEC);
        this.kind = kind;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return build(kind, context.level(), context.origin().below());
    }

    static boolean build(String kind, WorldGenLevel level, BlockPos o) {
        return switch (kind) {
            case "khutir" -> Mista.build(level, o, 1);
            case "sich" -> Krasa.sich(level, o);
            case "stan" -> stan(level, o);
            default -> mlyn(level, o);
        };
    }

    private static BlockState own(String name) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, name)).defaultBlockState();
    }

    private static void set(WorldGenLevel level, BlockPos o, int x, int y, int z, BlockState state) {
        level.setBlock(o.offset(x, y, z), state, 2);
    }

    private static void set(WorldGenLevel level, BlockPos o, int x, int y, int z, Block block) {
        set(level, o, x, y, z, block.defaultBlockState());
    }

    // refuses water and steep ground, then levels the site
    private static boolean prepare(WorldGenLevel level, BlockPos o, int x0, int x1, int z0, int z1) {
        for (int x : new int[] {x0, 0, x1}) for (int z : new int[] {z0, 0, z1}) {
            if (!level.getBlockState(o.offset(x, 0, z)).getFluidState().isEmpty()) return false;
            if (level.getBlockState(o.offset(x, -3, z)).isAir() || level.getBlockState(o.offset(x, 4, z)).isSolid()) return false;
        }
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            for (int y = -2; y <= -1; y++) {
                if (level.getBlockState(o.offset(x, y, z)).canBeReplaced()) set(level, o, x, y, z, Blocks.DIRT);
            }
            set(level, o, x, 0, z, Blocks.GRASS_BLOCK);
            for (int y = 1; y <= 9; y++) set(level, o, x, y, z, Blocks.AIR);
        }
        return true;
    }

    private static Mob spawn(WorldGenLevel level, BlockPos at, Mob mob, String name) {
        if (mob == null) return null;
        mob.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        mob.setCustomName(Component.translatable(name));
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
        return mob;
    }

    private static void person(WorldGenLevel level, BlockPos at, String name, net.minecraft.world.item.Item held, String tag) {
        Chumak chumak = Chumak.TYPE.get().create(level.getLevel());
        if (chumak == null) return;
        chumak.getPersistentData().putLong("kozaky_home", at.asLong());
        if (held != null) chumak.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(held));
        if (tag != null) chumak.addTag(tag);
        spawn(level, at, chumak, name);
    }

    private static void loot(WorldGenLevel level, BlockPos at, int ducats, net.minecraft.world.item.Item prize) {
        level.setBlock(at, own("skrynia"), 2);
        if (level.getBlockEntity(at) instanceof Torba.Store chest) {
            chest.setItem(3, new ItemStack(Kozaky.DUKAT.get(), ducats));
            chest.setItem(13, new ItemStack(prize));
            chest.setItem(20, new ItemStack(Kozaky.KULI.get(), 12));
            Skarby.fill(chest, level.getRandom());
        }
    }

    // a well with a sweep
    private static void well(WorldGenLevel level, BlockPos o, int x, int z) {
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            if (dx != 0 || dz != 0) set(level, o, x + dx, 1, z + dz, Blocks.STRIPPED_OAK_LOG);
        }
        set(level, o, x, 0, z, Blocks.WATER);
        for (int y = 1; y <= 4; y++) set(level, o, x + 3, y, z, Blocks.OAK_LOG);
        BlockState beam = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        for (int dx = 0; dx <= 5; dx++) set(level, o, x + dx, 5, z, beam);
        set(level, o, x, 4, z, Blocks.CHAIN);
        set(level, o, x, 3, z, Blocks.CHAIN);
    }

    private static boolean khutir(WorldGenLevel level, BlockPos o) {
        if (!prepare(level, o, -16, 16, -15, 11)) return false;
        Mazanka.build(level, o.offset(-13, 0, 0));
        if (level.getRandom().nextInt(3) != 0) Mazanka.build(level, o.offset(3, 0, 0));
        well(level, o, -4, -10);
        var crops = java.util.List.of(Blocks.WHEAT, Blocks.CARROTS, Blocks.BEETROOTS, Blocks.POTATOES);
        int shift = level.getRandom().nextInt(16);
        for (int x = 4; x <= 14; x++) for (int z = -14; z <= -8; z++) {
            if (z == -11) {
                set(level, o, x, 0, z, Blocks.WATER);
                continue;
            }
            set(level, o, x, 0, z, Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7));
            Block crop = crops.get((x + shift) / 4 % crops.size());
            set(level, o, x, 1, z, crop);
        }
        for (int i = 0; i < 4; i++) {
            person(level, o.offset(i < 2 ? -8 : 8, 1, i % 2 == 0 ? 2 : -3), "kozaky.selianyn", null, null);
        }
        return true;
    }

    private static boolean sich(WorldGenLevel level, BlockPos o) {
        int r = 14;
        if (!prepare(level, o, -r, r, -r, r)) return false;
        Block log = Mazanka.pick(level.getRandom(), java.util.List.of(Blocks.SPRUCE_LOG, Blocks.OAK_LOG, Blocks.DARK_OAK_LOG));
        Block flag = Mazanka.pick(level.getRandom(), java.util.List.of(Blocks.RED_WOOL, Blocks.BLUE_WOOL, Blocks.BLACK_WOOL, Blocks.GREEN_WOOL));
        // palisade with a gate to the north
        for (int i = -r; i <= r; i++) {
            for (int[] p : new int[][] {{i, -r}, {i, r}, {-r, i}, {r, i}}) {
                if (p[1] == -r && Math.abs(p[0]) <= 2) continue;
                int top = Math.floorMod(i, 2) == 0 ? 4 : 3;
                for (int y = 1; y <= top; y++) set(level, o, p[0], y, p[1], log);
            }
        }
        // earth rampart outside and a walk for the guards inside
        for (int i = -r - 2; i <= r + 2; i++) for (int k = 1; k <= 2; k++) {
            for (int[] p : new int[][] {{i, -r - k}, {i, r + k}, {-r - k, i}, {r + k, i}}) {
                if (p[1] < -r && Math.abs(p[0]) <= 2) continue;
                for (int y = 1; y <= 3 - k; y++) set(level, o, p[0], y, p[1], y == 3 - k ? Blocks.GRASS_BLOCK : Blocks.COARSE_DIRT);
            }
        }
        for (int i = -r + 4; i <= r - 4; i++) {
            set(level, o, i, 2, r - 1, Blocks.SPRUCE_SLAB);
            set(level, o, -r + 1, 2, i, Blocks.SPRUCE_SLAB);
            set(level, o, r - 1, 2, i, Blocks.SPRUCE_SLAB);
        }
        // gate tower
        for (int x : new int[] {-3, 3}) for (int y = 1; y <= 7; y++) set(level, o, x, y, -r, log);
        for (int x = -3; x <= 3; x++) for (int z = -r - 1; z <= -r + 1; z++) {
            set(level, o, x, 5, z, Blocks.SPRUCE_PLANKS);
            set(level, o, x, 8, z, Blocks.DARK_OAK_PLANKS);
        }
        for (int x = -2; x <= 2; x++) set(level, o, x, 9, -r, Blocks.DARK_OAK_PLANKS);
        set(level, o, 0, 10, -r, flag);
        set(level, o, -2, 4, -r - 1, Blocks.LANTERN);
        set(level, o, 2, 4, -r - 1, Blocks.LANTERN);
        // watchtowers in the corners
        for (int sx : new int[] {-1, 1}) for (int sz : new int[] {-1, 1}) {
            int cx = sx * (r - 2), cz = sz * (r - 2);
            for (int dx = -1; dx <= 1; dx += 2) for (int dz = -1; dz <= 1; dz += 2) {
                for (int y = 1; y <= 8; y++) set(level, o, cx + dx, y, cz + dz, Blocks.SPRUCE_LOG);
            }
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                set(level, o, cx + dx, 6, cz + dz, Blocks.SPRUCE_PLANKS);
                set(level, o, cx + dx, 9, cz + dz, Blocks.SPRUCE_SLAB);
            }
            for (int y = 1; y <= 6; y++) {
                set(level, o, cx, y, cz, Blocks.LADDER.defaultBlockState()
                        .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
                set(level, o, cx - 1, y, cz, Blocks.SPRUCE_PLANKS);
            }
        }
        // three long barracks (kurin)
        kurin(level, o, -11, -5);
        kurin(level, o, 5, -5);
        kurin(level, o, -3, 6);
        // the square
        for (int y = 1; y <= 8; y++) set(level, o, 0, y, 2, Blocks.SPRUCE_FENCE);
        for (int x = 1; x <= 4; x++) for (int y = 6; y <= 8; y++) set(level, o, x, y, 2, y == 7 ? Blocks.YELLOW_WOOL : flag);
        set(level, o, 0, 1, -3, Blocks.CAMPFIRE);
        set(level, o, 3, 1, -3, own("kazan"));
        set(level, o, -3, 1, -3, own("litavry"));
        set(level, o, 9, 1, 8, own("mishen"));
        set(level, o, -9, 1, 8, own("bochka"));
        loot(level, o.offset(0, 1, 11), 20, Kozaky.BULAVA.get());
        person(level, o.offset(0, 1, 0), "kozaky.otaman", Kozaky.BULAVA.get(), null);
        for (int i = 0; i < 7; i++) {
            person(level, o.offset(-6 + i * 2, 1, i % 2 == 0 ? 1 : -1), "kozaky.kozak",
                    i % 3 == 0 ? Kozaky.MUSHKET.get() : i % 3 == 1 ? Kozaky.SHABLIA.get() : Kozaky.SPYS.get(), null);
        }
        return true;
    }

    private static void kurin(WorldGenLevel level, BlockPos o, int x0, int z0) {
        for (int x = 0; x <= 6; x++) for (int z = 0; z <= 5; z++) {
            boolean edge = x == 0 || x == 6 || z == 0 || z == 5;
            set(level, o, x0 + x, 0, z0 + z, Blocks.SPRUCE_PLANKS);
            for (int y = 1; y <= 3; y++) if (edge) set(level, o, x0 + x, y, z0 + z, Blocks.CALCITE);
        }
        for (int step = 0; step <= 3; step++) for (int x = -1; x <= 7; x++) {
            set(level, o, x0 + x, 4 + step, z0 - 1 + step, Blocks.HAY_BLOCK);
            set(level, o, x0 + x, 4 + step, z0 + 6 - step, Blocks.HAY_BLOCK);
        }
        for (int y = 1; y <= 2; y++) set(level, o, x0 + 3, y, z0, Blocks.AIR);
        set(level, o, x0 + 1, 2, z0, Blocks.GLASS);
        set(level, o, x0 + 5, 2, z0, Blocks.GLASS);
        set(level, o, x0 + 3, 1, z0 + 4, own("kahanets").setValue(BlockStateProperties.LIT, true));
        set(level, o, x0 + 1, 1, z0 + 4, own("lava"));
        set(level, o, x0 + 5, 1, z0 + 4, own("lava"));
    }

    private static boolean stan(WorldGenLevel level, BlockPos o) {
        if (!prepare(level, o, -13, 13, -13, 13)) return false;
        int[][] tents = {{-8, -7}, {8, -7}, {-8, 7}, {8, 7}};
        int first = level.getRandom().nextInt(4);
        for (int i = 0; i < 4; i++) {
            // every door looks towards the fire
            Plans.place(new Khata.Plan(level, o.offset(tents[i][0], 0, tents[i][1]),
                    tents[i][1] < 0 ? Rotation.NONE : Rotation.CLOCKWISE_180), "shatro_" + (first + i) % 4);
        }
        set(level, o, 0, 1, 0, Blocks.CAMPFIRE);
        set(level, o, 3, 1, 0, own("kazan"));
        loot(level, o.offset(-8, 1, -7), 25, Kozaky.PERNACH.get());
        loot(level, o.offset(8, 1, 7), 15, Kozaky.PISTOL.get());
        // the cage with captives
        for (int x = -2; x <= 2; x++) for (int z = 8; z <= 11; z++) {
            boolean edge = x == -2 || x == 2 || z == 8 || z == 11;
            for (int y = 1; y <= 2; y++) {
                if (!edge) continue;
                boolean alongX = z == 8 || z == 11;
                set(level, o, x, y, z, Blocks.IRON_BARS.defaultBlockState()
                        .setValue(BlockStateProperties.EAST, alongX && x < 2).setValue(BlockStateProperties.WEST, alongX && x > -2)
                        .setValue(BlockStateProperties.SOUTH, (x == -2 || x == 2) && z < 11)
                        .setValue(BlockStateProperties.NORTH, (x == -2 || x == 2) && z > 8));
            }
            set(level, o, x, 3, z, Blocks.SPRUCE_SLAB);
        }
        person(level, o.offset(-1, 1, 9), "kozaky.branets", null, "kozaky_captive");
        person(level, o.offset(1, 1, 10), "kozaky.branets", null, "kozaky_captive");
        boolean muscovites = level.getRandom().nextInt(3) == 0;
        for (int i = 0, guards = 5 + level.getRandom().nextInt(4); i < guards; i++) {
            Ordynets guard = muscovites ? Moskovyt.TYPE.get().create(level.getLevel()) : Ordynets.TYPE.get().create(level.getLevel());
            if (guard != null) {
                guard.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(
                        muscovites ? (i % 2 == 0 ? Kozaky.MUSHKET.get() : Kozaky.BERDYSH.get())
                                : (i % 2 == 0 ? net.minecraft.world.item.Items.BOW : Kozaky.YATAGAN.get())));
                guard.addTag("kozaky_orda");
                spawn(level, o.offset((i % 4) * 3 - 5, 1, i < 4 ? -3 : 3), guard, muscovites ? "kozaky.mosk" : "kozaky.orda");
                if (!muscovites && i < 2) Orda.mount(level, guard);
            }
        }
        return true;
    }

    private static boolean mlyn(WorldGenLevel level, BlockPos o) {
        if (!prepare(level, o, -8, 8, -6, 5)) return false;
        Plans.place(new Khata.Plan(level, o, Rotation.NONE), "mlyn");
        person(level, o.offset(0, 1, 0), "kozaky.melnyk", null, null);
        return true;
    }
}
