package ua.kozaky;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;

/** In the evening cossacks gather at a campfire and sit down around it. */
public class Vatra extends Goal {
    private final Chumak cossack;
    private BlockPos fire;
    private int wait;

    public Vatra(Chumak cossack) {
        this.cossack = cossack;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean evening() {
        long time = cossack.level().getDayTime() % 24000;
        return time > 11500 && time < 15500;
    }

    @Override
    public boolean canUse() {
        if (cossack.getTarget() != null || !evening() || wait-- > 0) return false;
        wait = 100;
        fire = BlockPos.findClosestMatch(cossack.blockPosition(), 12, 3,
                pos -> cossack.level().getBlockState(pos).is(Blocks.CAMPFIRE)).orElse(null);
        return fire != null;
    }

    @Override
    public boolean canContinueToUse() {
        return cossack.getTarget() == null && cossack.hurtTime == 0 && evening()
                && cossack.level().getBlockState(fire).is(Blocks.CAMPFIRE);
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void tick() {
        double distance = cossack.distanceToSqr(fire.getX() + 0.5, fire.getY(), fire.getZ() + 0.5);
        if (distance > 9) {
            cossack.setSitting(false);
            if (cossack.tickCount % 20 == 0) {
                cossack.getNavigation().moveTo(fire.getX() + 0.5, fire.getY(), fire.getZ() + 0.5, 0.45);
            }
            return;
        }
        cossack.getNavigation().stop();
        cossack.setSitting(true);
        cossack.getLookControl().setLookAt(fire.getX() + 0.5, fire.getY() + 0.3, fire.getZ() + 0.5);
        float yaw = (float) (Math.atan2(fire.getZ() + 0.5 - cossack.getZ(), fire.getX() + 0.5 - cossack.getX()) * 180 / Math.PI) - 90;
        cossack.setYRot(yaw);
        cossack.setYBodyRot(yaw);
        // somebody always lights a pipe
        if (cossack.tickCount % 90 == 0 && cossack.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.WHITE_SMOKE, cossack.getX(), cossack.getY() + 1.1, cossack.getZ(), 4, 0.1, 0.1, 0.1, 0.01);
        }
    }

    @Override
    public void stop() { cossack.setSitting(false); }
}
