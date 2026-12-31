package ua.kozaky;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = Kozaky.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class OrdaClient {
    static final ModelLayerLocation ORDA = layer("ordynets");
    static final ModelLayerLocation CHUMAK = layer("chumak");
    static final ModelLayerLocation MOSK = layer("moskovyt");

    @SubscribeEvent
    static void moskLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MOSK, () -> {
            MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
            var head = mesh.getRoot().getChild("head");
            add(head, "band", 64, 0, -4.5F, -9.5F, -4.5F, 9, 3, 9);
            add(head, "cap", 64, 16, -3.5F, -13.5F, -3.5F, 7, 4, 7);
            add(mesh.getRoot().getChild("body"), "skirt", 64, 32, -4.5F, 10, -2.5F, 9, 7, 5);
            return LayerDefinition.create(mesh, 128, 64);
        });
    }

    @SubscribeEvent
    static void moskRenderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Moskovyt.TYPE.get(), context ->
                new Dressed<>(context, new HumanoidModel<Moskovyt>(context.bakeLayer(MOSK)), "moskovyt", 3));
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, name), "main");
    }

    private static void add(PartDefinition part, String name, int u, int v, float x, float y, float z, int w, int h, int d) {
        part.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d), PartPose.ZERO);
    }

    // a number that stays the same for one creature
    private static int pick(Entity entity, int salt, int count) {
        return Math.floorMod((int) (entity.getUUID().getLeastSignificantBits() >>> salt), count);
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ORDA, () -> {
            MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
            var head = mesh.getRoot().getChild("head");
            var body = mesh.getRoot().getChild("body");
            add(head, "brim", 64, 0, -4.5F, -10, -4.5F, 9, 4, 9);
            add(head, "top", 64, 16, -3, -13, -3, 6, 3, 6);
            add(head, "spike", 92, 16, -1, -15, -1, 2, 2, 2);
            add(head, "turban", 64, 48, -4.5F, -9.5F, -4.5F, 9, 3, 9);
            add(body, "skirt", 64, 32, -4.5F, 10, -2.5F, 9, 5, 5);
            add(body, "quiver", 100, 32, -1.5F, -1, 2, 3, 11, 3);
            return LayerDefinition.create(mesh, 128, 64);
        });
        event.registerLayerDefinition(CHUMAK, () -> {
            MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
            var head = mesh.getRoot().getChild("head");
            add(head, "brim", 64, 0, -6, -8, -6, 12, 1, 12);
            add(head, "crown", 64, 16, -4, -11, -4, 8, 3, 8);
            add(head, "fur", 80, 32, -4.5F, -10.5F, -4.5F, 9, 4, 9);
            add(head, "pipe", 64, 48, 1, -2, -7, 1, 1, 3);
            add(head, "bowl", 74, 48, 1, -3.5F, -8, 1, 2, 1);
            add(head, "earring", 80, 48, 4.2F, -3, -0.5F, 1, 2, 1);
            add(mesh.getRoot().getChild("body"), "bag", 64, 32, 4, 8, -2, 2, 5, 4);
            return LayerDefinition.create(mesh, 128, 64);
        });
    }

    static class OrdaModel extends HumanoidModel<Ordynets> {
        OrdaModel(ModelPart root) { super(root); }

        @Override
        public void setupAnim(Ordynets e, float swing, float amount, float age, float yaw, float pitch) {
            super.setupAnim(e, swing, amount, age, yaw, pitch);
            int hat = pick(e, 8, 4);
            head.getChild("brim").visible = hat <= 1;
            head.getChild("top").visible = hat == 0;
            head.getChild("spike").visible = hat == 0;
            head.getChild("turban").visible = hat == 2;
            body.getChild("quiver").visible = e.getMainHandItem().is(net.minecraft.world.item.Items.BOW);
        }
    }

    static class ChumakModel extends HumanoidModel<Chumak> {
        ChumakModel(ModelPart root) { super(root); }

        @Override
        public void setupAnim(Chumak e, float swing, float amount, float age, float yaw, float pitch) {
            riding = e.isSitting();
            super.setupAnim(e, swing, amount, age, yaw, pitch);
            int hat = pick(e, 8, 3);
            head.getChild("brim").visible = hat == 0;
            head.getChild("crown").visible = hat == 0;
            head.getChild("fur").visible = hat == 1;
            boolean smokes = pick(e, 16, 3) == 0;
            head.getChild("pipe").visible = smokes;
            head.getChild("bowl").visible = smokes;
            head.getChild("earring").visible = pick(e, 24, 2) == 0;
            body.getChild("bag").visible = pick(e, 32, 2) == 0;
        }
    }

    static class Dressed<T extends Mob> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
        private final String name;
        private final int looks;

        Dressed(EntityRendererProvider.Context context, HumanoidModel<T> model, String name, int looks) {
            super(context, model, 0.5F);
            this.name = name;
            this.looks = looks;
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "textures/entity/" + name + "_" + pick(entity, 0, looks) + ".png");
        }
    }

    static class CannonRenderer extends EntityRenderer<Garmata> {
        CannonRenderer(EntityRendererProvider.Context context) { super(context); }

        private static void part(String name, PoseStack pose, MultiBufferSource buffer, int light) {
            var block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, name));
            pose.pushPose();
            pose.translate(-0.5F, 0.0F, -0.5F);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(block.defaultBlockState(), pose, buffer, light,
                    OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }

        @Override
        public void render(Garmata cannon, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
            var gunner = cannon.getFirstPassenger();
            float turn = gunner != null ? gunner.getViewYRot(partialTick) : cannon.getYRot();
            float pitch = gunner != null ? Garmata.elevation(gunner.getViewXRot(partialTick)) : cannon.getXRot();
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(180.0F - turn));
            pose.scale(1.25F, 1.25F, 1.25F);
            part("harmata", pose, buffer, light);
            // the barrel tilts on its axle
            pose.translate(0.0F, 0.5625F, 0.0625F);
            pose.mulPose(Axis.XP.rotationDegrees(-pitch));
            pose.translate(0.0F, -0.5625F, -0.0625F);
            part("harmata_stvol", pose, buffer, light);
            pose.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(Garmata cannon) { return InventoryMenu.BLOCK_ATLAS; }
    }

    static class BoatModel extends EntityRenderer<Chaika> {
        BoatModel(EntityRendererProvider.Context context) { super(context); }

        @Override
        public void render(Chaika boat, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
            var block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "chaika_model"));
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
            pose.scale(1.5F, 1.5F, 1.5F);
            pose.translate(-0.5F, -0.1F, -0.5F);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(block.defaultBlockState(), pose, buffer, light,
                    OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(Chaika boat) { return InventoryMenu.BLOCK_ATLAS; }
    }

    static class CartRenderer extends EntityRenderer<VizCart> {
        CartRenderer(EntityRendererProvider.Context context) { super(context); }

        @Override
        public void render(VizCart cart, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
            var block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "viz"));
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-yaw));
            pose.scale(2.0F, 2.0F, 2.0F);
            pose.translate(-0.69F, 0.0F, -0.5F);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(block.defaultBlockState(), pose, buffer, light,
                    OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(VizCart cart) { return InventoryMenu.BLOCK_ATLAS; }
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Ordynets.TYPE.get(), context ->
                new Dressed<>(context, new OrdaModel(context.bakeLayer(ORDA)), "ordynets", 5));
        event.registerEntityRenderer(Chumak.TYPE.get(), context ->
                new Dressed<Chumak>(context, new ChumakModel(context.bakeLayer(CHUMAK)), "chumak", 6) {
                    // sitting lowers the body to the ground
                    @Override
                    public net.minecraft.world.phys.Vec3 getRenderOffset(Chumak entity, float partialTick) {
                        return entity.isSitting() ? new net.minecraft.world.phys.Vec3(0, -0.6, 0) : super.getRenderOffset(entity, partialTick);
                    }
                });
        event.registerEntityRenderer(VizCart.TYPE.get(), CartRenderer::new);
        for (var type : java.util.List.of(Maister.KOVAL, Maister.ZNAKHARKA, Maister.SUDIA, Maister.KOBZAR, Maister.PIP,
                    Maister.VOROZHKA, Maister.PYSAR)) {
            event.registerEntityRenderer(type.get(), context -> {
                var model = new HumanoidModel<Maister>(context.bakeLayer(CHUMAK));
                for (String part : new String[] {"brim", "crown", "fur", "pipe", "bowl", "earring"}) {
                    model.head.getChild(part).visible = false;
                }
                model.body.getChild("bag").visible = type == Maister.ZNAKHARKA;
                return new Dressed<Maister>(context, model, type.getId().getPath(), 1);
            });
        }
        event.registerEntityRenderer(Garmata.TYPE.get(), CannonRenderer::new);
        event.registerEntityRenderer(Chaika.TYPE.get(), BoatModel::new);
        event.registerEntityRenderer(Yadro.TYPE.get(), context ->
                new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(context, 2.2F, false));
    }
}
