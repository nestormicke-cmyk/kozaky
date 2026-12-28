package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Opens a door on the way, and closes it only after walking away with nobody else in it. */
public class Dveri extends Goal {
    private final Mob mob;
    private BlockPos door;
    private int opened;

    public Dveri(Mob mob) { this.mob = mob; }

    @Override
    public boolean canUse() { return true; }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void tick() {
        Path path = mob.getNavigation().getPath();
        if (path != null && !path.isDone()) {
            int next = path.getNextNodeIndex();
            for (int i = Math.max(0, next - 1); i < Math.min(path.getNodeCount(), next + 2); i++) {
                BlockPos pos = path.getNodePos(i);
                BlockState state = mob.level().getBlockState(pos);
                if (state.getBlock() instanceof DoorBlock block && mob.distanceToSqr(Vec3.atBottomCenterOf(pos)) < 4) {
                    if (!block.isOpen(state)) block.setOpen(mob, mob.level(), state, pos, true);
                    door = pos;
                    opened = mob.tickCount;
                }
            }
        }
        if (door == null || mob.tickCount - opened < 30 || mob.distanceToSqr(Vec3.atBottomCenterOf(door)) < 6) return;
        BlockState state = mob.level().getBlockState(door);
        if (state.getBlock() instanceof DoorBlock block && block.isOpen(state)
                && mob.level().getEntitiesOfClass(LivingEntity.class, new AABB(door).inflate(1.5)).isEmpty()) {
            block.setOpen(mob, mob.level(), state, door, false);
        }
        door = null;
    }
}
