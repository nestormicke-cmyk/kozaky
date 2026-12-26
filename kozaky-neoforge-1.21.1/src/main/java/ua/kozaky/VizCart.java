package ua.kozaky;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;

/** The big chumak cart, drawn three times the size of the cart block. */
public class VizCart extends Entity {
    static final DeferredHolder<EntityType<?>, EntityType<VizCart>> TYPE = Ordynets.TYPES.register("viz_cart",
            () -> EntityType.Builder.<VizCart>of(VizCart::new, MobCategory.MISC).sized(3.2F, 2.6F)
                    .clientTrackingRange(10).build("viz_cart"));

    public VizCart(EntityType<? extends VizCart> type, Level level) { super(type, level); }

    // the model is much longer than the hitbox
    @Override
    public net.minecraft.world.phys.AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(3, 1, 3); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public boolean canBeCollidedWith() { return true; }

    @Override
    public boolean isPickable() { return true; }
}
