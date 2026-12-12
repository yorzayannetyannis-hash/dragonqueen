package com.dragonqueen.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;

/** Couche de rendu : dessine les parties « dragon » selon le stade du joueur (données du serveur). */
public class DragonPartsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private final DragonPartsModel[] models = new DragonPartsModel[6];

    public DragonPartsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityModelSet set) {
        super(parent);
        for (int s = 1; s <= 5; s++) {
            models[s] = new DragonPartsModel(set.bakeLayer(DragonPartsModel.layer(s)), s);
        }
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
                       AvatarRenderState state, float yRot, float xRot) {
        if (state.isInvisible) return;
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        Entity e = level.getEntity(state.id);
        if (e == null) return;
        int stage = ClientStageState.get(e.getUUID());
        if (stage < 1 || stage > 5) return;
        renderColoredCutoutModel(models[stage], DragonPartsModel.TEXTURE, poseStack, collector, lightCoords, state, -1, 1);
    }
}
