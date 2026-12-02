package com.example.feralspruce.client.model;

import com.example.feralspruce.client.renderer.FeralSpruceRenderer;
import net.minecraft.client.model.CubeListBuilder;
import net.minecraft.client.model.LayerDefinition;
import net.minecraft.client.model.MeshDefinition;
import net.minecraft.client.model.PartDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.EntityModel;

public class FeralSpruceModel extends EntityModel<FeralSpruceRenderer.SpruceRenderState> {
    public FeralSpruceModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition root = meshDefinition.getRoot();

        root.addOrReplaceChild("trunk", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        root.addOrReplaceChild("bottom_leaves", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-14.0F, -24.0F, -14.0F, 28.0F, 14.0F, 28.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        root.addOrReplaceChild("middle_leaves", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-10.0F, -38.0F, -10.0F, 20.0F, 14.0F, 20.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        root.addOrReplaceChild("top_leaves", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-6.0F, -50.0F, -6.0F, 12.0F, 12.0F, 12.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        return LayerDefinition.create(meshDefinition, 128, 128);
    }
}
