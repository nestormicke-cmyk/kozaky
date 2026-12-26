package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** A dish on the table: four helpings, eaten like a cake. */
public class Food extends Block {
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Kozaky.ID);
    static final IntegerProperty BITES = IntegerProperty.create("bites", 0, 3);
    private final int nutrition;
    private final float saturation;

    public Food(Properties props, int nutrition, float saturation) {
        super(props);
        this.nutrition = nutrition;
        this.saturation = saturation;
        registerDefaultState(stateDefinition.any().setValue(BITES, 0));
    }

    static DeferredBlock<Food> register(String name, int nutrition, float saturation) {
        return BLOCKS.register(name, () -> new Food(BlockBehaviour.Properties.of().strength(0.3F)
                .sound(SoundType.DECORATED_POT).noOcclusion(), nutrition, saturation));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(BITES); }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Block.box(2, 0, 2, 14, 6, 14);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.canEat(false)) return InteractionResult.PASS;
        // one bite at a time, even if the button is held down
        var data = player.getPersistentData();
        if (!level.isClientSide && level.getGameTime() - data.getLong("kozaky_bite") >= 20) {
            data.putLong("kozaky_bite", level.getGameTime());
            ((ServerLevel) level).sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(this)),
                    pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, 8, 0.15, 0.05, 0.15, 0.03);
            player.getFoodData().eat(Math.max(1, nutrition / 2), saturation);
            level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 1.0F, 1.0F);
            int bites = state.getValue(BITES);
            if (bites < 3) level.setBlockAndUpdate(pos, state.setValue(BITES, bites + 1));
            else level.removeBlock(pos, false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
