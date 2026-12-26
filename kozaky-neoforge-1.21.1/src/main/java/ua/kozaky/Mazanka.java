package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredRegister;

/** A white clay house with a straw roof, a yard and furniture. */
public class Mazanka extends Feature<NoneFeatureConfiguration> {
    static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, Kozaky.ID);
    static {
        FEATURES.register("mazanka", Mazanka::new);
    }

    public Mazanka() { super(NoneFeatureConfiguration.CODEC); }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return build(context.level(), context.origin().below().offset(-5, 0, -3));
    }

    static boolean vegetation(BlockState state) {
        return state.getFluidState().isEmpty() && (state.canBeReplaced() || state.is(net.minecraft.tags.BlockTags.FLOWERS)
                || state.getBlock() instanceof BushBlock && !(state.getBlock() instanceof CropBlock));
    }

    private static boolean clearable(BlockState state, int y) {
        return vegetation(state) || y <= 1 && state.is(net.minecraft.tags.BlockTags.DIRT);
    }

    static <T> T pick(net.minecraft.util.RandomSource random, java.util.List<T> list) {
        return list.get(random.nextInt(list.size()));
    }

    private static BlockState own(String name) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, name)).defaultBlockState();
    }

    private static void set(WorldGenLevel level, BlockPos origin, int x, int y, int z, BlockState state) {
        level.setBlock(origin.offset(x, y, z), state, 2);
    }

    // origin is the north-west corner of the floor; the door looks north
    static boolean build(WorldGenLevel level, BlockPos origin) {
        boolean hasMod = BuiltInRegistries.BLOCK.containsKey(ResourceLocation.fromNamespaceAndPath("mazanka", "mazankablock"));
        return hasMod ? buildRich(level, origin) : buildPlain(level, origin);
    }

    // blocks of the Mazanka mod by Mr. Strateg, used by id when it is installed
    private static BlockState mod(String name) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("mazanka", name)).defaultBlockState();
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state,
            net.minecraft.world.level.block.state.properties.Property<T> property, T value) {
        return state.hasProperty(property) ? state.setValue(property, value) : state;
    }

    private static BlockState sides(BlockState state, boolean north, boolean east, boolean south, boolean west) {
        state = with(state, BlockStateProperties.NORTH, north);
        state = with(state, BlockStateProperties.EAST, east);
        state = with(state, BlockStateProperties.SOUTH, south);
        return with(state, BlockStateProperties.WEST, west);
    }

    private static BlockState stair(String name, Direction facing, net.minecraft.world.level.block.state.properties.StairsShape shape) {
        BlockState state = with(mod(name), BlockStateProperties.HORIZONTAL_FACING, facing);
        return with(state, BlockStateProperties.STAIRS_SHAPE, shape);
    }

    private static void plant(WorldGenLevel level, BlockPos at, Block block) {
        if (!level.getBlockState(at).canBeReplaced() || !level.getBlockState(at.below()).is(net.minecraft.tags.BlockTags.DIRT)) return;
        level.setBlock(at, with(block.defaultBlockState(), BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER), 2);
        level.setBlock(at.above(), with(block.defaultBlockState(), BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), 2);
    }

    private static boolean buildRich(WorldGenLevel level, BlockPos origin) {
        for (int x = 0; x <= 10; x++) for (int z = 0; z <= 7; z++) {
            if (!level.getBlockState(origin.offset(x, 0, z)).getFluidState().isEmpty()) return false;
            for (int y = 1; y <= 3; y++) if (!clearable(level.getBlockState(origin.offset(x, y, z)), y)) return false;
        }
        for (int x : new int[] {0, 10}) for (int z : new int[] {0, 7}) {
            if (level.getBlockState(origin.offset(x, -1, z)).canBeReplaced()) return false;
        }
        var random = level.getRandom();
        String pattern = pick(random, java.util.List.of("lightblue", "yellow", "red", "blue", "green", "cyan", "orange", "pink")) + "mazankablock";
        int roof = random.nextInt(3);
        Block doorBlock = pick(random, java.util.List.of(Blocks.SPRUCE_DOOR, Blocks.OAK_DOOR, Blocks.DARK_OAK_DOOR));
        String fenceName = random.nextBoolean() ? "parkan" : "pletenyyparkan";
        Block left1 = pick(random, java.util.List.of(Blocks.ROSE_BUSH, Blocks.PEONY, Blocks.LILAC, Blocks.SUNFLOWER));
        Block right1 = pick(random, java.util.List.of(Blocks.ROSE_BUSH, Blocks.PEONY, Blocks.LILAC, Blocks.SUNFLOWER));
        Block bush = pick(random, java.util.List.of(Blocks.FLOWERING_AZALEA, Blocks.AZALEA, Blocks.AIR));
        String dish = pick(random, java.util.List.of("borshch", "varenyky", "kulish", "halushky", "holubtsi", "pampushky", "palianytsia"));
        for (int x = 0; x <= 10; x++) for (int z = 0; z <= 7; z++) {
            boolean edge = x == 0 || x == 10 || z == 0 || z == 7;
            boolean corner = (x == 0 || x == 10) && (z == 0 || z == 7);
            set(level, origin, x, 0, z, (edge ? Blocks.MUD_BRICKS : Blocks.SPRUCE_PLANKS).defaultBlockState());
            for (int y = 1; y <= 3; y++) {
                set(level, origin, x, y, z, corner ? mod(pattern)
                        : edge ? mod("mazankablock") : Blocks.AIR.defaultBlockState());
            }
            set(level, origin, x, 4, z, Blocks.SPRUCE_PLANKS.defaultBlockState());
        }
        // hip roof: brown reed below, dark reed above
        var straight = net.minecraft.world.level.block.state.properties.StairsShape.STRAIGHT;
        var left = net.minecraft.world.level.block.state.properties.StairsShape.OUTER_LEFT;
        var right = net.minecraft.world.level.block.state.properties.StairsShape.OUTER_RIGHT;
        for (int step = 0; step <= 4; step++) {
            String name = roof == 0 && step < 2 || roof == 1 ? "ocheretstair" : "darckocheretstair";
            int x0 = -1 + step, x1 = 11 - step, z0 = -1 + step, z1 = 8 - step, y = 4 + step;
            for (int x = x0 + 1; x < x1; x++) {
                set(level, origin, x, y, z0, stair(name, Direction.SOUTH, straight));
                set(level, origin, x, y, z1, stair(name, Direction.NORTH, straight));
            }
            for (int z = z0 + 1; z < z1; z++) {
                set(level, origin, x0, y, z, stair(name, Direction.EAST, straight));
                set(level, origin, x1, y, z, stair(name, Direction.WEST, straight));
            }
            set(level, origin, x0, y, z0, stair(name, Direction.SOUTH, left));
            set(level, origin, x1, y, z0, stair(name, Direction.SOUTH, right));
            set(level, origin, x0, y, z1, stair(name, Direction.NORTH, right));
            set(level, origin, x1, y, z1, stair(name, Direction.NORTH, left));
        }
        for (int x = 4; x <= 6; x++) for (int z = 3; z <= 4; z++) set(level, origin, x, 9, z, mod(roof == 1 ? "ocheretslab" : "darckocheretslab"));
        // windows
        for (int x : new int[] {2, 8}) {
            set(level, origin, x, 2, 0, sides(mod("smallwindow"), false, true, false, true));
            set(level, origin, x, 2, 7, sides(mod("smallwindow"), false, true, false, true));
        }
        for (int x : new int[] {0, 10}) set(level, origin, x, 2, 3, sides(mod("smallwindow"), true, false, true, false));
        BlockState door = doorBlock.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
        set(level, origin, 5, 1, 0, door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
        set(level, origin, 5, 2, 0, door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
        // furniture, the big oven takes two blocks
        set(level, origin, 7, 1, 6, own("pich"));
        set(level, origin, 6, 1, 6, own("glechyk"));
        set(level, origin, 4, 1, 6, own("bochka"));
        set(level, origin, 1, 1, 6, own("skrynia"));
        for (int x = 2; x <= 3; x++) {
            set(level, origin, x, 1, 4, own("stil"));
            set(level, origin, x, 1, 3, own("lava"));
        }
        set(level, origin, 2, 2, 4, own("kahanets").setValue(BlockStateProperties.LIT, true));
        set(level, origin, 3, 2, 4, own(dish));
        if (level.getBlockEntity(origin.offset(1, 1, 6)) instanceof Torba.Store chest) {
            chest.setItem(4, new ItemStack(Kozaky.DUKAT.get(), 3 + level.getRandom().nextInt(8)));
            chest.setItem(12, new ItemStack(Kozaky.SALO.get(), 2));
            chest.setItem(14, new ItemStack(Kozaky.KHREST.get()));
        }
        // yard
        for (int x = -3; x <= 13; x++) for (int z = -5; z <= 10; z++) {
            boolean west = x == -3, east = x == 13, front = z == -5, back = z == 10;
            if (!(west || east || front || back) || front && x >= 4 && x <= 6) continue;
            BlockPos at = origin.offset(x, 1, z);
            if (!vegetation(level.getBlockState(at)) || vegetation(level.getBlockState(at.below()))) continue;
            boolean row = front || back;
            level.setBlock(at, sides(mod(fenceName),
                    !row && !front, row && !east && !(front && x == 3),
                    !row && !back || front && (west || east), row && !west && !(front && x == 7)), 2);
            if (front && (x == 3 || x == 7)) level.setBlock(at.above(), Blocks.LANTERN.defaultBlockState(), 2);
        }
        for (int z = -5; z <= -1; z++) {
            BlockPos at = origin.offset(5, 0, z);
            if (level.getBlockState(at).is(net.minecraft.tags.BlockTags.DIRT)) level.setBlock(at, Blocks.DIRT_PATH.defaultBlockState(), 2);
        }
        plant(level, origin.offset(4, 1, -1), left1);
        plant(level, origin.offset(6, 1, -1), right1);
        for (int x : new int[] {-2, 12}) plant(level, origin.offset(x, 1, -3), Blocks.SUNFLOWER);
        for (int x : new int[] {1, 2, 3, 7, 8, 9}) {
            BlockPos at = origin.offset(x, 1, -1);
            if (level.getBlockState(at).canBeReplaced() && level.getBlockState(at.below()).is(net.minecraft.tags.BlockTags.DIRT)) {
                level.setBlock(at, bush.defaultBlockState(), 2);
            }
        }
        return true;
    }

    private static boolean buildPlain(WorldGenLevel level, BlockPos origin) {
        for (int x = 0; x <= 8; x++) for (int z = 0; z <= 6; z++) {
            if (!level.getBlockState(origin.offset(x, 0, z)).getFluidState().isEmpty()) return false;
            for (int y = 1; y <= 3; y++) if (!clearable(level.getBlockState(origin.offset(x, y, z)), y)) return false;
        }
        for (int x : new int[] {0, 8}) for (int z : new int[] {0, 6}) {
            if (level.getBlockState(origin.offset(x, -1, z)).canBeReplaced()) return false;
        }
        BlockState wall = Blocks.CALCITE.defaultBlockState();
        for (int x = 0; x <= 8; x++) for (int z = 0; z <= 6; z++) {
            boolean edge = x == 0 || x == 8 || z == 0 || z == 6;
            set(level, origin, x, 0, z, (edge ? Blocks.MUD_BRICKS : Blocks.PACKED_MUD).defaultBlockState());
            for (int y = 1; y <= 3; y++) set(level, origin, x, y, z, edge ? wall : Blocks.AIR.defaultBlockState());
            set(level, origin, x, 4, z, Blocks.SPRUCE_PLANKS.defaultBlockState());
        }
        // straw roof
        for (int step = 0; step <= 4; step++) {
            int low = -1 + step, high = 7 - step;
            for (int x = -1; x <= 9; x++) {
                set(level, origin, x, 4 + step, low, Blocks.HAY_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
                set(level, origin, x, 4 + step, high, Blocks.HAY_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
            }
            if (step > 0) for (int z = low + 1; z < high; z++) {
                set(level, origin, 0, 4 + step, z, wall);
                set(level, origin, 8, 4 + step, z, wall);
            }
        }
        // windows with blue shutters
        BlockState pane = Blocks.GLASS_PANE.defaultBlockState()
                .setValue(BlockStateProperties.EAST, true).setValue(BlockStateProperties.WEST, true);
        for (int x : new int[] {2, 6}) {
            set(level, origin, x, 2, 0, pane);
            set(level, origin, x, 2, 6, pane);
            for (int side : new int[] {-1, 1}) {
                set(level, origin, x + side, 2, -1, Blocks.WARPED_TRAPDOOR.defaultBlockState()
                        .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH).setValue(BlockStateProperties.OPEN, true));
            }
        }
        BlockState door = Blocks.SPRUCE_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
        set(level, origin, 4, 1, 0, door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
        set(level, origin, 4, 2, 0, door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
        // furniture
        set(level, origin, 7, 1, 5, own("pich"));
        set(level, origin, 6, 1, 5, own("glechyk"));
        set(level, origin, 5, 1, 5, own("bochka"));
        set(level, origin, 2, 1, 4, own("stil"));
        set(level, origin, 2, 2, 4, own("kahanets").setValue(BlockStateProperties.LIT, true));
        set(level, origin, 2, 1, 3, own("lava"));
        set(level, origin, 1, 1, 5, own("skrynia"));
        if (level.getBlockEntity(origin.offset(1, 1, 5)) instanceof Torba.Store chest) {
            chest.setItem(4, new ItemStack(Kozaky.DUKAT.get(), 3 + level.getRandom().nextInt(8)));
            chest.setItem(12, new ItemStack(Kozaky.SALO.get(), 2));
            chest.setItem(14, new ItemStack(Kozaky.KHREST.get()));
        }
        // wattle fence and sunflowers
        for (int x = -3; x <= 11; x++) for (int z = -4; z <= 9; z++) {
            if (x != -3 && x != 11 && z != -4 && z != 9 || z == -4 && x >= 3 && x <= 5) continue;
            BlockPos at = origin.offset(x, 1, z);
            if (level.getBlockState(at).canBeReplaced() && !level.getBlockState(at.below()).canBeReplaced()) {
                BlockState fence = own("tyn");
                if (z == -4 || z == 9) fence = fence.setValue(BlockStateProperties.EAST, x != 11 && !(z == -4 && x == 2))
                        .setValue(BlockStateProperties.WEST, x != -3 && !(z == -4 && x == 6));
                else fence = fence.setValue(BlockStateProperties.NORTH, true).setValue(BlockStateProperties.SOUTH, true);
                level.setBlock(at, fence, 2);
            }
        }
        for (int x : new int[] {0, 8}) {
            BlockPos at = origin.offset(x, 1, -2);
            if (level.getBlockState(at).canBeReplaced() && level.getBlockState(at.below()).is(net.minecraft.tags.BlockTags.DIRT)) {
                BlockState flower = Blocks.SUNFLOWER.defaultBlockState();
                level.setBlock(at, flower.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER), 2);
                level.setBlock(at.above(), flower.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), 2);
            }
        }
        return true;
    }

    /** A drawing that turns into a house where it is used. */
    public static class Plan extends Item {
        public Plan(Properties props) { super(props); }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            if (context.getLevel() instanceof net.minecraft.server.level.ServerLevel level) {
                BlockPos ground = context.getClickedPos();
                while (vegetation(level.getBlockState(ground)) && ground.getY() > context.getClickedPos().getY() - 4) ground = ground.below();
                if (build(level, ground.offset(-5, 0, 7))) {
                    if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) context.getItemInHand().shrink(1);
                } else if (context.getPlayer() != null) {
                    context.getPlayer().displayClientMessage(Component.translatable("kozaky.mazanka.nospace"), true);
                }
            }
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
    }
}
