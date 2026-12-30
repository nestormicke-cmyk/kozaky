package ua.kozaky;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

@EventBusSubscriber(modid = Kozaky.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class Client {
    static float aim, lastAim;

    static boolean reloading(Item item) {
        var player = Minecraft.getInstance().player;
        return player != null && player.getCooldowns().isOnCooldown(item);
    }

    static boolean aiming(LocalPlayer player) {
        return player.isUsingItem() && player.getUseItem().getItem() instanceof Gun
                && !player.getCooldowns().isOnCooldown(player.getUseItem().getItem());
    }

    @SubscribeEvent
    static void register(RegisterClientExtensionsEvent event) {
        event.registerItem(gun("pistol", 35), Kozaky.PISTOL.get());
        event.registerItem(gun("mushket", 20), Kozaky.MUSHKET.get());
        event.registerItem(new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                    float partialTick, float equip, float swing) {
                int side = arm == HumanoidArm.RIGHT ? 1 : -1;
                float p = 0;
                if (player.isUsingItem() && player.getUseItem() == stack) {
                    float left = player.getUseItemRemainingTicks() - partialTick;
                    p = Mth.clamp(Math.min((45 - left) / 12F, left / 7F), 0, 1);
                    p = p * p * (3 - 2 * p);
                }
                pose.translate(side * Mth.lerp(p, 0.56F, 0.12F), Mth.lerp(p, -0.52F, -0.27F) - equip * 0.6F,
                        Mth.lerp(p, -0.72F, -0.48F));
                pose.mulPose(Axis.YP.rotationDegrees(side * p * 45));
                return true;
            }
        }, Kozaky.LIULKA.get());
    }

    @SubscribeEvent
    static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        top.theillusivec4.curios.api.client.CuriosRendererRegistry.register(Kozaky.LIULKA.get(), PipeRenderer::new);
        worn(Kozaky.OBEREH_KULI.get(), false, 0.08F, 0.24F, -0.23F, 0, 0, 0, 0.35F);
        worn(Kozaky.OBEREH_BII.get(), false, -0.09F, 0.24F, -0.235F, 0, 0, 0, 0.35F);
        worn(Kozaky.OBEREH_KIN.get(), false, 0.0F, 0.4F, -0.24F, 0, 0, 0, 0.35F);
        // head, x, y, z, roll, pitch, yaw, scale
        // head, x, y, z, roll, pitch, yaw, scale (clothes reach 0.19 from the middle of the body)
        worn(Kozaky.NAMYSTO.get(), false, 0.0F, 0.14F, -0.22F, 0, 0, 0, 0.45F);
        worn(Kozaky.KHREST.get(), false, 0.0F, 0.3F, -0.23F, 0, 0, 0, 0.35F);
        worn(Kozaky.POIAS.get(), false, 0.0F, 0.66F, 0.0F, 0, 0, 0, 1.0F);
        worn(Kozaky.KYSET.get(), false, 0.17F, 0.8F, -0.23F, 0, 0, 0, 0.4F);
        worn(Kozaky.POROKHIVNYTSIA.get(), false, -0.16F, 0.76F, -0.23F, 20, 0, 0, 0.4F);
        worn(Kozaky.SULIIA.get(), false, -0.02F, 0.82F, -0.24F, 0, 0, 0, 0.4F);
        worn(Kozaky.TORBA.get(), false, 0.0F, 0.42F, 0.3F, 0, 0, 180, 0.6F);
        worn(Kozaky.SEREZHKA.get(), true, 0.32F, -0.1F, 0.0F, 0, 0, 90, 0.3F);
        worn(Kozaky.BRYL.get(), true, 0.0F, -0.5F, 0.0F, 0, 0, 0, 1.0F);
        worn(Kozaky.VINOK.get(), true, 0.0F, -0.47F, 0.0F, 0, 0, 0, 1.0F);
        worn(Kozaky.PERSTEN.get(), false, -0.2F, 0.56F, -0.06F, 0, 0, 90, 0.25F);
        worn(Kozaky.SHABLIA.get(), false, 0.33F, 0.82F, 0.08F, 0, 40, 90, 0.75F);
        worn(Kozaky.MUSHKET.get(), false, 0.0F, 0.34F, 0.24F, 40, 90, 0, 0.75F);
        worn(Kozaky.BANDURA.get(), false, 0.0F, 0.38F, 0.25F, 30, 0, 0, 0.75F);
    }

    static void worn(Item item, boolean head, float x, float y, float z, float roll, float pitch, float yaw, float scale) {
        top.theillusivec4.curios.api.client.CuriosRendererRegistry.register(item,
                () -> new WornRenderer(head, x, y, z, roll, pitch, yaw, scale));
    }

    static class GunRenderer extends GeoItemRenderer<GeoPistol> {
        GunRenderer(String name) {
            super(new DefaultedItemGeoModel<GeoPistol>(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, name)));
        }

        // separate animation state for the hand and for the hotbar icon
        @Override
        public long getInstanceId(GeoPistol animatable) {
            return this.renderPerspective.firstPerson() ? -7L : -8L;
        }
    }

    static IClientItemExtensions gun(String name, float tilt) {
        return new IClientItemExtensions() {
            private GunRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new GunRenderer(name);
                return renderer;
            }

            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return HumanoidModel.ArmPose.CROSSBOW_HOLD;
            }

            @Override
            public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                    float partialTick, float equip, float swing) {
                int side = arm == HumanoidArm.RIGHT ? 1 : -1;
                float a = Mth.lerp(partialTick, lastAim, aim);
                float left = player.getCooldowns().getCooldownPercent(stack.getItem(), partialTick);
                float kick = 0, reload = 0;
                if (left > 0) {
                    float t = 1 - left;
                    kick = Math.max(0, 1 - t * 10);
                    reload = Mth.clamp(Math.min((t - 0.08F) * 7, (1 - t) * 7), 0, 1);
                }
                pose.translate(side * Mth.lerp(a, 0.55F, 0.0F) - side * reload * 0.2F,
                        Mth.lerp(a, -0.6F, name.equals("pistol") ? -0.2595F : -0.2905F) - equip * 0.6F - reload * 0.2F,
                        Mth.lerp(a, -0.75F, -0.65F) + kick * 0.25F + reload * (35 - tilt) * 0.015F);
                pose.mulPose(Axis.XP.rotationDegrees(kick * 18 + reload * tilt));
                pose.mulPose(Axis.ZP.rotationDegrees(side * reload * 25));
                return true;
            }
        };
    }

    @EventBusSubscriber(modid = Kozaky.ID, value = Dist.CLIENT)
    public static class Controls {
        private static boolean wasDown;

        @SubscribeEvent
        static void tick(ClientTickEvent.Pre event) {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (player == null) return;
            lastAim = aim;
            aim = Mth.clamp(aim + (aiming(player) ? 0.34F : -0.34F), 0, 1);
            boolean down = mc.options.keyAttack.isDown();
            if (player.getVehicle() instanceof Garmata cannon && player.tickCount % 3 == 0) trajectory(cannon, player);
            if (down && !wasDown && mc.screen == null
                    && (player.getVehicle() instanceof Garmata || player.getMainHandItem().getItem() instanceof Gun)) {
                PacketDistributor.sendToServer(new Shoot());
            }
            wasDown = down;
        }

        // the dotted arc shows where the ball will land
        private static void trajectory(Garmata cannon, LocalPlayer player) {
            var level = player.clientLevel;
            var velocity = net.minecraft.world.phys.Vec3.directionFromRotation(
                    Garmata.elevation(player.getXRot()), player.getYRot()).scale(Garmata.SPEED);
            var pos = cannon.muzzle(velocity.normalize());
            for (int i = 0; i < 100; i++) {
                var next = pos.add(velocity);
                var hit = level.clip(new net.minecraft.world.level.ClipContext(pos, next,
                        net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.ANY, player));
                if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
                    for (int k = 0; k < 6; k++) level.addParticle(net.minecraft.core.particles.ParticleTypes.FLAME, true,
                            hit.getLocation().x, hit.getLocation().y + 0.2 + k * 0.4, hit.getLocation().z, 0, 0, 0);
                    return;
                }
                if (i % 2 == 1) level.addParticle(net.minecraft.core.particles.ParticleTypes.CRIT, true, next.x, next.y, next.z, 0, 0, 0);
                pos = next;
                velocity = velocity.scale(0.99).add(0, -0.03, 0);
            }
        }

        // left click fires the gun instead of punching or breaking blocks
        @SubscribeEvent
        static void attack(InputEvent.InteractionKeyMappingTriggered event) {
            var player = Minecraft.getInstance().player;
            if (event.isAttack() && player != null
                    && (player.getVehicle() instanceof Garmata || player.getMainHandItem().getItem() instanceof Gun)) {
                event.setSwingHand(false);
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        static void crosshair(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre event) {
            if (aim > 0 && event.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.CROSSHAIR)) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        static void zoom(ComputeFovModifierEvent event) {
            if (event.getPlayer() instanceof LocalPlayer player && aiming(player)) {
                event.setNewFovModifier(event.getNewFovModifier() * 0.7F);
            }
        }
    }
}
