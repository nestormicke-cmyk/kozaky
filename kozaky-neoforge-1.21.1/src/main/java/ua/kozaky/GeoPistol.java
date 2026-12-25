package ua.kozaky;

import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Animated flintlock, used by both the pistol and the musket. */
public class GeoPistol extends Gun implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public GeoPistol(Properties props, float damage, double range, int cooldown) {
        super(props, damage, range, cooldown);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 0, state -> {
            var view = state.getData(DataTickets.ITEM_RENDER_PERSPECTIVE);
            boolean reloading = view != null && view.firstPerson() && Client.reloading(this);
            return state.setAndContinue(reloading
                    ? RawAnimation.begin().thenPlayAndHold("shot")
                    : RawAnimation.begin().thenLoop("idle"));
        }));
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
