package ua.kozaky;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

/** The cossack boat: four aboard. */
public class Chaika extends Boat {
    static final DeferredHolder<EntityType<?>, EntityType<Chaika>> TYPE = Ordynets.TYPES.register("chaika",
            () -> EntityType.Builder.<Chaika>of(Chaika::new, MobCategory.MISC).sized(2.0F, 0.6F).clientTrackingRange(10).build("chaika"));

    public Chaika(EntityType<? extends Chaika> type, Level level) { super(type, level); }

    @Override
    public Item getDropItem() { return Kozaky.CHAIKA.get(); }

    @Override
    protected int getMaxPassengers() { return 4; }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        int seat = Math.max(0, getPassengers().indexOf(passenger));
        double[] along = {1.1, 0.3, -0.5, -1.3};
        return new Vec3(0, 0.2, along[seat % 4]).yRot(-getYRot() * ((float) Math.PI / 180F));
    }
}
