package ua.kozaky;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import java.util.EnumSet;

/** Cossacks dance while somebody plays the bandura nearby. */
public class Hopak extends Goal {
    private final Chumak dancer;

    public Hopak(Chumak dancer) {
        this.dancer = dancer;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (dancer.getTarget() != null) return false;
        for (Player player : dancer.level().players()) {
            if (player.distanceToSqr(dancer) < 144
                    && player.getPersistentData().getLong("kozaky_until") > dancer.level().getGameTime()) return true;
        }
        return false;
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void start() { dancer.getNavigation().stop(); }

    @Override
    public void tick() {
        float turn = dancer.getYRot() + 18;
        dancer.setYRot(turn);
        dancer.setYBodyRot(turn);
        dancer.setYHeadRot(turn);
        if (dancer.tickCount % 12 == 0 && dancer.onGround()) dancer.getJumpControl().jump();
        if (dancer.tickCount % 8 == 0) dancer.swing(dancer.tickCount % 16 == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
        if (dancer.tickCount % 20 == 0 && dancer.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.NOTE, dancer.getX(), dancer.getY() + 2.2, dancer.getZ(), 1, 0.2, 0, 0.2, 1);
        }
    }
}
