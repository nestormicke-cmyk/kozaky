package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/** The squad banner: right click changes colours; near it friends fight harder. */
public class Prapor extends Block {
    static final IntegerProperty COLOUR = IntegerProperty.create("colour", 0, 3);

    public Prapor(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(COLOUR, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(COLOUR); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) level.setBlockAndUpdate(pos, state.cycle(COLOUR));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        level.scheduleTick(pos, this, 80);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        AABB area = new AABB(pos).inflate(16);
        for (Player player : level.getEntitiesOfClass(Player.class, area)) {
            if (Stosunky.fame(player) >= 0) player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 0, true, false));
        }
        for (Chumak friend : level.getEntitiesOfClass(Chumak.class, area)) {
            friend.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0, true, false));
        }
        level.scheduleTick(pos, this, 80);
    }
}
