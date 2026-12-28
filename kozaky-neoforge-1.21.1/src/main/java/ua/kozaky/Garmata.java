package ua.kozaky;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

/** A real cannon: load it, sit behind it, aim with the mouse, fire with the left button. */
public class Garmata extends Entity {
    static final DeferredHolder<EntityType<?>, EntityType<Garmata>> TYPE = Ordynets.TYPES.register("garmata",
            () -> EntityType.Builder.<Garmata>of(Garmata::new, MobCategory.MISC).sized(1.6F, 1.2F).clientTrackingRange(10).build("garmata"));
    private static final EntityDataAccessor<Integer> LOAD = SynchedEntityData.defineId(Garmata.class, EntityDataSerializers.INT);
    static final float SPEED = 2.8F;

    public Garmata(EntityType<? extends Garmata> type, Level level) { super(type, level); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) { builder.define(LOAD, 0); }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) { entityData.set(LOAD, tag.getInt("load")); }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) { tag.putInt("load", entityData.get(LOAD)); }

    @Override
    public boolean isPickable() { return !isRemoved(); }

    @Override
    public boolean canBeCollidedWith() { return true; }

    static float elevation(float pitch) { return Mth.clamp(pitch, -45.0F, 12.0F); }

    private void tell(Player player, String key) { player.displayClientMessage(Component.translatable(key), true); }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int load = entityData.get(LOAD);
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (load == 0 && stack.is(Items.GUNPOWDER) || load == 1 && stack.is(Kozaky.KULI.get())) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            entityData.set(LOAD, load + 1);
            playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.0F, 0.6F);
            tell(player, "kozaky.cannon." + (load + 1));
        } else if (player.isShiftKeyDown()) {
            spawnAtLocation(Kozaky.HARMATA.get());
            discard();
        } else if (!isVehicle()) {
            player.startRiding(this);
            tell(player, "kozaky.cannon." + load);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || isVehicle() || !(source.getEntity() instanceof Player player)) return false;
        if (!player.getAbilities().instabuild) spawnAtLocation(Kozaky.HARMATA.get());
        discard();
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (getFirstPassenger() instanceof Player gunner) {
            setYRot(gunner.getYRot());
            setXRot(elevation(gunner.getXRot()));
        }
        if (!level().isClientSide) {
            setDeltaMovement(0, onGround() ? -0.01 : getDeltaMovement().y - 0.06, 0);
            move(MoverType.SELF, getDeltaMovement());
        }
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        return new Vec3(0, 0.4, -1.7).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    Vec3 muzzle(Vec3 direction) { return position().add(0, 0.9, 0).add(direction.scale(2.0)); }

    void fire(Player gunner) {
        if (!(level() instanceof ServerLevel server)) return;
        if (entityData.get(LOAD) < 2) {
            tell(gunner, "kozaky.cannon." + entityData.get(LOAD));
            return;
        }
        Vec3 direction = Vec3.directionFromRotation(elevation(gunner.getXRot()), gunner.getYRot());
        Vec3 mouth = muzzle(direction);
        Yadro ball = new Yadro(server, gunner);
        ball.setPos(mouth.x, mouth.y, mouth.z);
        ball.shoot(direction.x, direction.y, direction.z, SPEED, 0.3F);
        server.addFreshEntity(ball);
        server.sendParticles(ParticleTypes.FLASH, mouth.x, mouth.y, mouth.z, 1, 0, 0, 0, 0);
        server.sendParticles(ParticleTypes.LARGE_SMOKE, mouth.x, mouth.y, mouth.z, 80, 0.4, 0.3, 0.4, 0.08);
        server.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 6.0F, 0.6F);
        entityData.set(LOAD, 0);
    }
}
