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

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, name), "main");
    }

    private static void add(PartDefinition part, String name, int u, int v, float x, float y, float z, int w, int h, int d) {
        part.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d), PartPose.ZERO);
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
            add(head, "moustache", 0, 32, -3, -2.5F, -4.6F, 6, 1, 1);
            add(head, "beard", 0, 32, -2, -1, -4.5F, 4, 3, 1);
            add(head, "flaps", 0, 32, -4.7F, -6, -2, 1, 6, 4);
            add(head, "flaps2", 0, 32, 3.7F, -6, -2, 1, 6, 4);
            add(head, "plume", 16, 32, -0.5F, -18, -0.5F, 1, 5, 1);
            add(body, "shield", 48, 32, -3, 1, 2.2F, 6, 6, 1);
            add(body, "boss", 0, 48, -1, 3, 3.2F, 2, 2, 1);
            add(body, "cape", 32, 48, -4, 0, 2.05F, 8, 13, 1);
            add(body, "fangs", 16, 48, -2.5F, 1, -2.6F, 5, 1, 1);
            add(mesh.getRoot().getChild("right_arm"), "pauldron", 0, 48, -3.5F, -2.6F, -2.5F, 5, 3, 5);
            add(mesh.getRoot().getChild("left_arm"), "pauldron", 0, 48, -1.5F, -2.6F, -2.5F, 5, 3, 5);
            return LayerDefinition.create(mesh, 128, 64);
        });
        event.registerLayerDefinition(CHUMAK, () -> {
            MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
            var head = mesh.getRoot().getChild("head");
            add(head, "brim", 64, 0, -6, -8, -6, 12, 1, 12);
            add(head, "crown", 64, 16, -4, -11, -4, 8, 3, 8);
            add(head, "fur", 80, 32, -4.5F, -10.5F, -4.5F, 9, 4, 9);
            add(head, "pipe", 64, 48, 1, -1.8F, -8, 1, 1, 4);
            add(head, "bowl", 16, 48, 0.5F, -3.6F, -9.5F, 2, 2, 2);
            add(head, "earring", 80, 48, 4.2F, -3, -0.5F, 1, 2, 1);
            add(mesh.getRoot().getChild("body"), "bag", 64, 32, 4, 8, -2, 2, 5, 4);
            var body = mesh.getRoot().getChild("body");
            add(head, "moustache", 0, 32, -3, -2.4F, -4.6F, 6, 1, 1);
            add(head, "whisker", 0, 32, -3.4F, -2, -4.6F, 1, 4, 1);
            add(head, "whisker2", 0, 32, 2.4F, -2, -4.6F, 1, 4, 1);
            add(head, "oseledets", 0, 32, -0.5F, -8.6F, -3, 1, 1, 6);
            add(head, "oseledets2", 0, 32, 3, -8.5F, 3, 2, 6, 1);
            add(body, "beads", 16, 32, -3, 1, -2.6F, 6, 1, 1);
            add(body, "medal", 32, 32, -1, 2, -2.7F, 2, 2, 1);
            add(body, "sash", 16, 32, -4.5F, 9, -2.5F, 9, 2, 5);
            add(body, "tassel", 16, 32, -3.5F, 11, -2.8F, 2, 5, 1);
            add(body, "flask", 48, 32, -5.5F, 9, -1.5F, 1, 4, 3);
            add(body, "lute", 48, 32, -3, 4, 2.2F, 6, 6, 2);
            add(body, "neck", 48, 32, -1, -3, 2.5F, 2, 7, 1);
            add(body, "cape", 32, 48, -4, 0, 2.05F, 8, 13, 1);
            return LayerDefinition.create(mesh, 128, 64);
        });
    }

    static class OrdaModel extends HumanoidModel<Ordynets> {
        OrdaModel(ModelPart root) { super(root); }

        @Override
        public void setupAnim(Ordynets e, float swing, float amount, float age, float yaw, float pitch) {
            super.setupAnim(e, swing, amount, age, yaw, pitch);
            int hat = Looks.pick(e, 8, 4);
            head.getChild("brim").visible = hat <= 1;
            head.getChild("top").visible = hat == 0;
            head.getChild("spike").visible = hat == 0;
            head.getChild("turban").visible = hat == 2;
            boolean archer = e.getMainHandItem().is(net.minecraft.world.item.Items.BOW);
            body.getChild("quiver").visible = archer;
            head.getChild("moustache").visible = Looks.pick(e, 12, 3) > 0;
            head.getChild("beard").visible = Looks.pick(e, 20, 3) == 0;
            head.getChild("flaps").visible = hat == 1;
            head.getChild("flaps2").visible = hat == 1;
            head.getChild("plume").visible = hat == 0 && Looks.pick(e, 28, 2) == 0;
            boolean shield = !archer && Looks.pick(e, 32, 3) == 0;
            body.getChild("shield").visible = shield;
            body.getChild("boss").visible = shield;
            body.getChild("cape").visible = !shield && !archer && Looks.pick(e, 36, 4) == 0;
            body.getChild("fangs").visible = Looks.pick(e, 40, 3) == 0;
            boolean armoured = Looks.pick(e, 44, 3) == 0;
            rightArm.getChild("pauldron").visible = armoured;
            leftArm.getChild("pauldron").visible = armoured;
        }
    }

    static class ChumakModel extends HumanoidModel<Chumak> {
        ChumakModel(ModelPart root) { super(root); }

        @Override
        public void setupAnim(Chumak e, float swing, float amount, float age, float yaw, float pitch) {
            super.setupAnim(e, swing, amount, age, yaw, pitch);
            int hat = Looks.pick(e, 8, 3);
            head.getChild("brim").visible = hat == 0;
            head.getChild("crown").visible = hat == 0;
            head.getChild("fur").visible = hat == 1;
            boolean smokes = Looks.smokes(e);
            head.getChild("pipe").visible = smokes;
            head.getChild("bowl").visible = smokes;
            head.getChild("earring").visible = Looks.pick(e, 24, 2) == 0;
            body.getChild("bag").visible = Looks.pick(e, 32, 2) == 0;
            head.getChild("moustache").visible = Looks.pick(e, 12, 4) > 0;
            boolean long_ = Looks.pick(e, 12, 4) > 1;
            head.getChild("whisker").visible = long_;
            head.getChild("whisker2").visible = long_;
            head.getChild("oseledets").visible = hat == 2;
            head.getChild("oseledets2").visible = hat == 2;
            boolean beads = Looks.pick(e, 20, 3) == 0;
            body.getChild("beads").visible = beads;
            body.getChild("medal").visible = beads || Looks.pick(e, 28, 4) == 0;
            body.getChild("sash").visible = Looks.pick(e, 36, 2) == 0;
            body.getChild("tassel").visible = Looks.pick(e, 36, 2) == 0;
            body.getChild("flask").visible = Looks.pick(e, 40, 3) == 0;
            int back = Looks.pick(e, 44, 5);
            body.getChild("lute").visible = back == 0;
            body.getChild("neck").visible = back == 0;
            body.getChild("cape").visible = back == 1;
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
        protected void scale(T entity, PoseStack pose, float partialTick) {
            float size = 0.93F + Looks.pick(entity, 4, 8) * 0.02F;
            pose.scale(size, size, size);
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "textures/entity/" + name + "_" + Looks.pick(entity, 0, looks) + ".png");
        }
    }

    static class CartRenderer extends EntityRenderer<VizCart> {
        CartRenderer(EntityRendererProvider.Context context) { super(context); }

        @Override
        public void render(VizCart cart, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
            var block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "viz"));
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-yaw));
            pose.scale(3.0F, 3.0F, 3.0F);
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
                new Dressed<>(context, new OrdaModel(context.bakeLayer(ORDA)), "ordynets", 14));
        event.registerEntityRenderer(Chumak.TYPE.get(), context ->
                new Dressed<>(context, new ChumakModel(context.bakeLayer(CHUMAK)), "chumak", 18));
        event.registerEntityRenderer(VizCart.TYPE.get(), CartRenderer::new);
    }
}
