package ua.kozaky;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;

/** A strelets: everything a raider does, but with a heavy gun or a berdysh. */
public class Moskovyt extends Ordynets {
    static final DeferredHolder<EntityType<?>, EntityType<Moskovyt>> TYPE = Ordynets.TYPES.register("moskovyt",
            () -> EntityType.Builder.<Moskovyt>of(Moskovyt::new, MobCategory.MONSTER).sized(0.6F, 1.95F).build("moskovyt"));

    public Moskovyt(EntityType<? extends Moskovyt> type, Level level) { super(type, level); }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new RangedAttackGoal(this, 0.9, 70, 22.0F) {
            @Override
            public boolean canUse() { return getMainHandItem().is(Kozaky.MUSHKET.get()) && super.canUse(); }
        });
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        if (!(level() instanceof net.minecraft.server.level.ServerLevel server)) return;
        swing(InteractionHand.MAIN_HAND);
        var muzzle = getEyePosition().add(getLookAngle());
        server.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, muzzle.x, muzzle.y - 0.2, muzzle.z, 20, 0.1, 0.1, 0.1, 0.02);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 1.6F);
        if (random.nextInt(3) != 0) target.hurt(damageSources().mobAttack(this), 8.0F);
    }
}
