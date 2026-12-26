package ua.kozaky;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Put an ingredient in, wait a minute, then take three servings with bowls. */
public class Brew extends Block {
    // 0 empty, 1 in progress, 2..4 ready (three servings)
    static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 4);
    private final Supplier<Item> input, output;
    private final VoxelShape shape;

    public Brew(Properties props, VoxelShape shape, Supplier<Item> input, Supplier<Item> output) {
        super(props);
        this.shape = shape;
        this.input = input;
        this.output = output;
        registerDefaultState(stateDefinition.any().setValue(STAGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(STAGE); }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return shape; }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        int stage = state.getValue(STAGE);
        boolean fill = stage == 0 && stack.is(input.get());
        boolean take = stage >= 2 && stack.is(Items.BOWL);
        if (!fill && !take) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            boolean bucket = stack.is(Items.MILK_BUCKET);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                if (bucket) give(player, new ItemStack(Items.BUCKET));
            }
            if (fill) {
                level.setBlockAndUpdate(pos, state.setValue(STAGE, 1));
                level.scheduleTick(pos, this, 1200);
            } else {
                give(player, new ItemStack(output.get()));
                level.setBlockAndUpdate(pos, state.setValue(STAGE, stage == 4 ? 0 : stage + 1));
            }
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 0.8F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            int stage = state.getValue(STAGE);
            Component text = stage == 0 ? Component.translatable("kozaky.brew.need." + net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this).getPath())
                    : Component.translatable(stage == 1 ? "kozaky.brew.wait" : "kozaky.brew.ready", output.get().getDescription());
            player.displayClientMessage(text, true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(STAGE) == 1) level.setBlockAndUpdate(pos, state.setValue(STAGE, 2));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(STAGE) > 0 && random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.WHITE_SMOKE, pos.getX() + 0.3 + random.nextDouble() * 0.4,
                    pos.getY() + shape.max(net.minecraft.core.Direction.Axis.Y), pos.getZ() + 0.3 + random.nextDouble() * 0.4,
                    0, 0.02, 0);
        }
    }
}
