package com.example.feralspruce;

import com.example.feralspruce.client.model.CursedOrnamentModel;
import com.example.feralspruce.client.model.FeralSpruceModel;
import com.example.feralspruce.client.renderer.CursedOrnamentRenderer;
import com.example.feralspruce.client.renderer.FeralSpruceRenderer;
import com.example.feralspruce.client.renderer.PineNeedleRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

public class FeralSpruceClient implements ClientModInitializer {
    public static final ModelLayerLocation FERAL_SPRUCE_LAYER =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(FeralSpruceMod.MOD_ID, "feral_spruce"), "main");
    public static final ModelLayerLocation CURSED_ORNAMENT_LAYER =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(FeralSpruceMod.MOD_ID, "cursed_ornament"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(FERAL_SPRUCE_LAYER, FeralSpruceModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(CURSED_ORNAMENT_LAYER, CursedOrnamentModel::createBodyLayer);

        EntityRendererRegistry.register(FeralSpruceMod.FERAL_SPRUCE, FeralSpruceRenderer::new);
        EntityRendererRegistry.register(FeralSpruceMod.CURSED_ORNAMENT, CursedOrnamentRenderer::new);
        EntityRendererRegistry.register(FeralSpruceMod.PINE_NEEDLE, PineNeedleRenderer::new);
    }
}
