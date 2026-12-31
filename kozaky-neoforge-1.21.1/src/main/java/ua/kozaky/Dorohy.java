package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Finding the ground and showing the way. */
public class Dorohy {
    // own scan: height maps are not reliable in every world
    static BlockPos ground(Level level, int x, int y, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y + 20, z);
        for (int i = 0; i < 44; i++, pos.move(0, -1, 0)) {
            var state = level.getBlockState(pos);
            if (!state.isAir() && !Mazanka.vegetation(state)) return pos.above().immutable();
        }
        return new BlockPos(x, y, z);
    }

    // an arrow relative to where the player looks, and the distance
    static String arrow(Player player, BlockPos to) {
        double angle = Math.toDegrees(Math.atan2(to.getZ() + 0.5 - player.getZ(), to.getX() + 0.5 - player.getX())) - 90 - player.getYRot();
        int eighth = Math.floorMod((int) Math.round(angle / 45), 8);
        int distance = (int) Math.sqrt(player.blockPosition().distSqr(to));
        return new String[] {"⬆", "⬈", "➡", "⬊", "⬇", "⬋", "⬅", "⬉"}[eighth] + " " + distance + " м";
    }
}
