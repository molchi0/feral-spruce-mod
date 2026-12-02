package com.example.feralspruce.client.renderer;

import com.example.feralspruce.FeralSpruceMod;
import com.example.feralspruce.entity.PineNeedleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class PineNeedleRenderer extends EntityRenderer<PineNeedleEntity, EntityRenderState> {
    public static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(FeralSpruceMod.MOD_ID, "textures/entity/pine_needle.png");

    public PineNeedleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void render(EntityRenderState state, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(state, poseStack, bufferSource, packedLight);
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
        poseStack.scale(0.35F, 0.35F, 0.35F);

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        PoseStack.Pose pose = poseStack.last();
        consumer.addVertex(pose, -0.5F, -0.5F, 0.0F).setColor(255, 255, 255, 255)
                .setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, 0.0F, 0.0F, 1.0F);
        consumer.addVertex(pose, 0.5F, -0.5F, 0.0F).setColor(255, 255, 255, 255)
                .setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, 0.0F, 0.0F, 1.0F);
        consumer.addVertex(pose, 0.5F, 0.5F, 0.0F).setColor(255, 255, 255, 255)
                .setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, 0.0F, 0.0F, 1.0F);
        consumer.addVertex(pose, -0.5F, 0.5F, 0.0F).setColor(255, 255, 255, 255)
                .setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, 0.0F, 0.0F, 1.0F);

        poseStack.popPose();
    }
}
