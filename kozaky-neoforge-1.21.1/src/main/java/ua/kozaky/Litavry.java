package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/** War drums: a signal to gather, heard far away. */
public class Litavry extends Block {
    public Litavry(Properties props) { super(props); }

    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level,
            BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext ctx) {
        return Block.box(-6, 0, 1, 22, 15, 15);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            level.playSound(null, pos, Sounds.LITAVRY.get(), SoundSource.RECORDS, 4.0F, 1.0F);
            for (Player near : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(20))) {
                near.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 0));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
