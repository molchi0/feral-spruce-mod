package com.example.feralspruce.client.renderer;

import com.example.feralspruce.FeralSpruceClient;
import com.example.feralspruce.FeralSpruceMod;
import com.example.feralspruce.client.model.FeralSpruceModel;
import com.example.feralspruce.entity.FeralSpruceEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class FeralSpruceRenderer extends MobRenderer<FeralSpruceEntity, FeralSpruceRenderer.SpruceRenderState, FeralSpruceModel> {
    private static final Identifier PHASE_1_TEXTURE =
            Identifier.fromNamespaceAndPath(FeralSpruceMod.MOD_ID, "textures/entity/feral_spruce.png");
    private static final Identifier PHASE_2_TEXTURE =
            Identifier.fromNamespaceAndPath(FeralSpruceMod.MOD_ID, "textures/entity/feral_spruce_phase2.png");

    public FeralSpruceRenderer(EntityRendererProvider.Context context) {
        super(context, new FeralSpruceModel(context.bakeLayer(FeralSpruceClient.FERAL_SPRUCE_LAYER)), 1.1f);
    }

    @Override
    public SpruceRenderState createRenderState() {
        return new SpruceRenderState();
    }

    @Override
    public void extractRenderState(FeralSpruceEntity entity, SpruceRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.secondPhase = entity.isSecondPhase();
    }

    @Override
    public Identifier getTextureLocation(SpruceRenderState state) {
        return state.secondPhase ? PHASE_2_TEXTURE : PHASE_1_TEXTURE;
    }

    public static class SpruceRenderState extends LivingEntityRenderState {
        public boolean secondPhase;
    }
}
