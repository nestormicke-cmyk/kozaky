package ua.kozaky;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** A shooting target that counts points. */
public class Mishen extends Block {
    public Mishen(Properties props) { super(props); }

    static void score(Level level, Player player, BlockHitResult hit) {
        Vec3 d = hit.getLocation().subtract(Vec3.atCenterOf(hit.getBlockPos()));
        Direction.Axis axis = hit.getDirection().getAxis();
        double x = axis == Direction.Axis.X ? 0 : Math.abs(d.x);
        double y = axis == Direction.Axis.Y ? 0 : Math.abs(d.y);
        double z = axis == Direction.Axis.Z ? 0 : Math.abs(d.z);
        int points = Math.max(1, 10 - (int) (Math.max(x, Math.max(y, z)) * 20));
        Zmahannia.shot(player, points);
        int distance = (int) Math.round(player.position().distanceTo(hit.getLocation()));
        player.displayClientMessage(Component.translatable("kozaky.target", points, distance), true);
        level.playSound(null, hit.getBlockPos(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.BLOCKS, 1.0F, 0.5F + points * 0.1F);
    }
}
