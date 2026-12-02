package com.example.feralspruce.client.model;

import com.example.feralspruce.client.renderer.CursedOrnamentRenderer;
import net.minecraft.client.model.CubeListBuilder;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.LayerDefinition;
import net.minecraft.client.model.MeshDefinition;
import net.minecraft.client.model.PartDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.util.Mth;

public class CursedOrnamentModel extends EntityModel<CursedOrnamentRenderer.OrnamentRenderState> {
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public CursedOrnamentModel(ModelPart root) {
        super(root);
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition root = meshDefinition.getRoot();

        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -11.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        root.addOrReplaceChild("cap", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-1.5F, -13.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(2.0F, 21.0F, 0.0F));

        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(-2.0F, 21.0F, 0.0F));

        return LayerDefinition.create(meshDefinition, 32, 32);
    }

    @Override
    public void setupAnim(CursedOrnamentRenderer.OrnamentRenderState state) {
        super.setupAnim(state);
        this.leftLeg.xRot = Mth.cos(state.walkAnimationPos * 1.2F) * 1.4F * state.walkAnimationSpeed;
        this.rightLeg.xRot = Mth.cos(state.walkAnimationPos * 1.2F + (float) Math.PI) * 1.4F * state.walkAnimationSpeed;
    }
}
