package com.dragonqueen.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;

/** Couche de rendu : dessine les parties « dragon » selon le stade du joueur (données du serveur). */
public class DragonPartsLayer<M extends EntityModel<AvatarRenderState>> extends RenderLayer<AvatarRenderState, M> {
    private final EntityModel<AvatarRenderState>[] models = new EntityModel[6];

    public DragonPartsLayer(RenderLayerParent<AvatarRenderState, M> parent, EntityModelSet set) {
        super(parent);
        for (int s = 1; s <= 5; s++) {
            models[s] = s == 5
                    ? new QueenModel(set.bakeLayer(DragonPartsModel.layer(s)))
                    : new DragonPartsModel(set.bakeLayer(DragonPartsModel.layer(s)), s);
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
        ClientFlightState.set(state.id, !e.onGround());
        int stage = ClientStageState.get(e.getUUID());
        if (stage < 0) {
            // Humain infecté : de petites cornes à partir du stade 2 d'infection, rien de plus.
            stage = -stage >= 2 ? 1 : 0;
        }
        if (stage < 1 || stage > 5) return;
        renderColoredCutoutModel(models[stage], stage == 5 ? QueenModel.TEXTURE : DragonPartsModel.TEXTURE, poseStack, collector, lightCoords, state, -1, 1);
    }
}
