package ua.kozaky;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = Kozaky.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class OrdaClient {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "ordynets"), "main");
    static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "textures/entity/ordynets.png");

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, () -> {
            MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
            var head = mesh.getRoot().getChild("head");
            var body = mesh.getRoot().getChild("body");
            head.addOrReplaceChild("brim", CubeListBuilder.create().texOffs(64, 0).addBox(-4.5F, -10.0F, -4.5F, 9, 4, 9), PartPose.ZERO);
            head.addOrReplaceChild("top", CubeListBuilder.create().texOffs(64, 16).addBox(-3.0F, -13.0F, -3.0F, 6, 3, 6), PartPose.ZERO);
            head.addOrReplaceChild("spike", CubeListBuilder.create().texOffs(92, 16).addBox(-1.0F, -15.0F, -1.0F, 2, 2, 2), PartPose.ZERO);
            body.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(64, 32).addBox(-4.5F, 10.0F, -2.5F, 9, 5, 5), PartPose.ZERO);
            body.addOrReplaceChild("quiver", CubeListBuilder.create().texOffs(100, 32).addBox(-1.5F, -2.0F, 2.0F, 3, 11, 3),
                    PartPose.rotation(0.0F, 0.0F, 0.45F));
            return LayerDefinition.create(mesh, 128, 64);
        });
    }

    static final ModelLayerLocation CHUMAK = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "chumak"), "main");

    @SubscribeEvent
    static void chumakLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CHUMAK, () -> {
            MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
            var head = mesh.getRoot().getChild("head");
            head.addOrReplaceChild("brim", CubeListBuilder.create().texOffs(64, 0).addBox(-6.0F, -8.0F, -6.0F, 12, 1, 12), PartPose.ZERO);
            head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(64, 16).addBox(-4.0F, -11.0F, -4.0F, 8, 3, 8), PartPose.ZERO);
            mesh.getRoot().getChild("body").addOrReplaceChild("bag",
                    CubeListBuilder.create().texOffs(64, 32).addBox(4.0F, 8.0F, -2.0F, 2, 5, 4), PartPose.ZERO);
            return LayerDefinition.create(mesh, 128, 64);
        });
    }

    @SubscribeEvent
    static void chumakRenderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Chumak.TYPE.get(), context ->
                new HumanoidMobRenderer<Chumak, HumanoidModel<Chumak>>(context, new HumanoidModel<>(context.bakeLayer(CHUMAK)), 0.5F) {
                    @Override
                    public ResourceLocation getTextureLocation(Chumak entity) {
                        int look = Math.floorMod(entity.getUUID().hashCode(), 3);
                        return ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "textures/entity/chumak_" + look + ".png");
                    }
                });
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Ordynets.TYPE.get(), context ->
                new HumanoidMobRenderer<Ordynets, HumanoidModel<Ordynets>>(context, new HumanoidModel<>(context.bakeLayer(LAYER)), 0.5F) {
                    @Override
                    public ResourceLocation getTextureLocation(Ordynets entity) { return TEXTURE; }
                });
    }
}
