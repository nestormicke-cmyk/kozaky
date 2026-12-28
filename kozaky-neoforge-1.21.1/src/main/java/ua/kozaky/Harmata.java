package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** A cannon: gunpowder, then a ball (kuli), then fire. It shoots where you look. */
public class Harmata extends Block {
    static final IntegerProperty LOAD = IntegerProperty.create("load", 0, 2);

    public Harmata(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(LOAD, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LOAD, BlockStateProperties.HORIZONTAL_FACING);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        int load = state.getValue(LOAD);
        boolean powder = load == 0 && stack.is(Items.GUNPOWDER);
        boolean ball = load == 1 && stack.is(Kozaky.KULI.get());
        boolean fire = load == 2 && stack.is(Items.FLINT_AND_STEEL);
        if (!powder && !ball && !fire) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level instanceof ServerLevel server) {
            BlockState turned = state.setValue(BlockStateProperties.HORIZONTAL_FACING, player.getDirection());
            if (fire) {
                shoot(server, pos, player);
                stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                level.setBlockAndUpdate(pos, turned.setValue(LOAD, 0));
            } else {
                if (!player.getAbilities().instabuild) stack.shrink(1);
                level.setBlockAndUpdate(pos, turned.setValue(LOAD, load + 1));
                level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.BLOCKS, 1.0F, 0.6F);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void shoot(ServerLevel level, BlockPos pos, Player player) {
        var hit = ProjectileUtil.getHitResultOnViewVector(player, e -> !e.isSpectator() && e.isPickable(), 80);
        Vec3 target = hit.getLocation();
        Vec3 muzzle = Vec3.atCenterOf(pos).add(player.getLookAngle().scale(1.6));
        level.sendParticles(ParticleTypes.LARGE_SMOKE, muzzle.x, muzzle.y, muzzle.z, 60, 0.4, 0.3, 0.4, 0.04);
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 4.0F, 0.6F);
        // hurts creatures but leaves buildings whole
        level.explode(player, target.x, target.y, target.z, 4.5F, Level.ExplosionInteraction.NONE);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) player.displayClientMessage(Component.translatable("kozaky.cannon." + state.getValue(LOAD)), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
