package ua.kozaky;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.registries.DeferredHolder;

/** A cannonball: flies in an arc and breaks what it hits. */
public class Yadro extends ThrowableItemProjectile {
    static final DeferredHolder<EntityType<?>, EntityType<Yadro>> TYPE = Ordynets.TYPES.register("yadro",
            () -> EntityType.Builder.<Yadro>of(Yadro::new, MobCategory.MISC).sized(0.5F, 0.5F)
                    .clientTrackingRange(10).updateInterval(2).build("yadro"));

    public Yadro(EntityType<? extends Yadro> type, Level level) { super(type, level); }

    public Yadro(Level level, LivingEntity owner) { super(TYPE.get(), owner, level); }

    @Override
    protected Item getDefaultItem() { return Kozaky.KULI.get(); }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide) {
            level().explode(this, getX(), getY(), getZ(), 3.2F, Level.ExplosionInteraction.TNT);
            discard();
        }
    }
}
