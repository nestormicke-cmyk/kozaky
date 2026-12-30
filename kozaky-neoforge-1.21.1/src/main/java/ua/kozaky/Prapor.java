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
    static final IntegerProperty HOUSES = IntegerProperty.create("houses", 0, 4);
    static final IntegerProperty COLOUR = IntegerProperty.create("colour", 0, 3);

    public Prapor(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(COLOUR, 0).setValue(HOUSES, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(COLOUR, HOUSES); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) level.setBlockAndUpdate(pos, state.cycle(COLOUR));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // thirty ducats hire builders: up to four houses around the banner
    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state,
            Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Kozaky.DUKAT.get()) || stack.getCount() < 30) {
            return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel server) {
            int houses = state.getValue(HOUSES);
            var sides = net.minecraft.core.Direction.Plane.HORIZONTAL.stream().toList();
            boolean built = false;
            if (houses < 4) {
                var side = sides.get(houses);
                BlockPos at = pos.below().relative(side, 18);
                var turn = Khata.facing(side.getOpposite());
                if (Khata.house(server, at, turn)) {
                    Khata.villager(new Khata.Plan(server, at, turn), 0, -1);
                    if (!player.getAbilities().instabuild) stack.shrink(30);
                    server.setBlockAndUpdate(pos, state.setValue(HOUSES, houses + 1));
                    built = true;
                }
            }
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    built ? "kozaky.found" : "kozaky.found.no"), false);
        }
        return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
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
        // the settlement pays its founder once a day
        int houses = state.getValue(HOUSES);
        long day = level.getDayTime() / 24000 + 1;
        for (Player player : level.getEntitiesOfClass(Player.class, area)) {
            var data = Stosunky.data(player);
            if (houses > 0 && data.getLong("kozaky_income") != day) {
                data.putLong("kozaky_income", day);
                var money = new net.minecraft.world.item.ItemStack(Kozaky.DUKAT.get(), houses * 3);
                if (!player.getInventory().add(money)) player.drop(money, false);
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable("kozaky.income", houses * 3), false);
            }
        }
        level.scheduleTick(pos, this, 80);
    }
}
