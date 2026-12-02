package com.example.feralspruce.client.renderer;

import com.example.feralspruce.FeralSpruceClient;
import com.example.feralspruce.FeralSpruceMod;
import com.example.feralspruce.client.model.CursedOrnamentModel;
import com.example.feralspruce.entity.CursedOrnamentEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;

public class CursedOrnamentRenderer extends MobRenderer<CursedOrnamentEntity, CursedOrnamentRenderer.OrnamentRenderState, CursedOrnamentModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(FeralSpruceMod.MOD_ID, "textures/entity/cursed_ornament.png");

    public CursedOrnamentRenderer(EntityRendererProvider.Context context) {
        super(context, new CursedOrnamentModel(context.bakeLayer(FeralSpruceClient.CURSED_ORNAMENT_LAYER)), 0.35f);
    }

    @Override
    public OrnamentRenderState createRenderState() {
        return new OrnamentRenderState();
    }

    @Override
    public void extractRenderState(CursedOrnamentEntity entity, OrnamentRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.color = entity.getColor();
    }

    @Override
    protected int getModelTint(OrnamentRenderState state) {
        return state.color.getTextureDiffuseColor();
    }

    @Override
    public Identifier getTextureLocation(OrnamentRenderState state) {
        return TEXTURE;
    }

    public static class OrnamentRenderState extends LivingEntityRenderState {
        public DyeColor color = DyeColor.RED;
    }
}
