package com.dragonqueen.client.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

/**
 * Modèle du dragon personnel : corps, cou, tête à cornes et yeux lumineux, quatre pattes,
 * queue articulée en trois segments, grandes ailes (os + membrane hexagonale violette) qui battent.
 */
public class PersonalDragonModel extends EntityModel<PersonalDragonRenderState> {
    public static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("dragonqueen", "textures/entity/dragon_mount.png");
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath("dragonqueen", "personal_dragon"), "main");

    private final ModelPart head;
    private final ModelPart neck;
    private final ModelPart wingR;
    private final ModelPart wingL;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;
    private final ModelPart[] legs = new ModelPart[4];

    public PersonalDragonModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.neck = root.getChild("neck");
        this.wingR = root.getChild("wing_r");
        this.wingL = root.getChild("wing_l");
        this.tail1 = root.getChild("tail1");
        this.tail2 = root.getChild("tail2");
        this.tail3 = root.getChild("tail3");
        for (int i = 0; i < 4; i++) legs[i] = root.getChild("leg" + i);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-9.0f, -7.0f, -16.0f, 18.0f, 14.0f, 32.0f), PartPose.offset(0.0f, 10.0f, 0.0f));
        // Crêtes dorsales
        root.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1.0f, -3.0f, -14.0f, 2.0f, 3.0f, 3.0f)
                .addBox(-1.0f, -3.0f, -8.0f, 2.0f, 3.0f, 3.0f)
                .addBox(-1.0f, -3.0f, -2.0f, 2.0f, 3.0f, 3.0f)
                .addBox(-1.0f, -3.0f, 4.0f, 2.0f, 3.0f, 3.0f)
                .addBox(-1.0f, -3.0f, 10.0f, 2.0f, 3.0f, 3.0f), PartPose.offset(0.0f, 3.0f, 0.0f));
        root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0f, -4.0f, -12.0f, 8.0f, 8.0f, 12.0f), PartPose.offset(0.0f, 6.0f, -15.0f));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-5.0f, -4.0f, -12.0f, 10.0f, 8.0f, 12.0f)
                .addBox(-3.0f, 0.0f, -18.0f, 6.0f, 4.0f, 6.0f)
                .texOffs(128, 16)
                .addBox(-5.0f, -9.0f, -3.0f, 2.0f, 6.0f, 2.0f)
                .addBox(3.0f, -9.0f, -3.0f, 2.0f, 6.0f, 2.0f)
                .addBox(-2.0f, -6.0f, -9.0f, 4.0f, 3.0f, 2.0f)
                .texOffs(128, 0)
                .addBox(-5.2f, -2.0f, -9.0f, 1.0f, 2.0f, 3.0f)
                .addBox(4.2f, -2.0f, -9.0f, 1.0f, 2.0f, 3.0f), PartPose.offset(0.0f, 2.0f, -26.0f));

        for (int i = 0; i < 4; i++) {
            float x = (i % 2 == 0) ? -7.0f : 7.0f;
            float z = (i < 2) ? -10.0f : 10.0f;
            root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(0, 0)
                    .addBox(-2.5f, 0.0f, -2.5f, 5.0f, 9.0f, 5.0f)
                    .texOffs(0, 192)
                    .addBox(-2.5f, 9.0f, -4.0f, 5.0f, 2.0f, 6.0f), PartPose.offset(x, 14.0f, z));
        }

        root.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-6.0f, -4.0f, 0.0f, 12.0f, 9.0f, 14.0f), PartPose.offset(0.0f, 9.0f, 15.0f));
        root.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0f, -3.0f, 0.0f, 8.0f, 6.0f, 14.0f), PartPose.offset(0.0f, 9.0f, 29.0f));
        root.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-2.0f, -2.0f, 0.0f, 4.0f, 4.0f, 12.0f)
                .texOffs(128, 16)
                .addBox(-3.0f, -3.0f, 11.0f, 6.0f, 6.0f, 3.0f), PartPose.offset(0.0f, 9.0f, 43.0f));

        // Ailes : un os épais et une membrane à alvéoles hexagonales
        root.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 192)
                .addBox(0.0f, -1.5f, -1.5f, 34.0f, 3.0f, 3.0f)
                .texOffs(0, 128)
                .addBox(0.0f, -0.5f, 0.0f, 34.0f, 1.0f, 18.0f), PartPose.offset(8.0f, 4.0f, -8.0f));
        root.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 192)
                .addBox(-34.0f, -1.5f, -1.5f, 34.0f, 3.0f, 3.0f)
                .texOffs(0, 128)
                .addBox(-34.0f, -0.5f, 0.0f, 34.0f, 1.0f, 18.0f), PartPose.offset(-8.0f, 4.0f, -8.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(PersonalDragonRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float rad = (float) Math.PI / 180f;
        head.yRot = state.yRot * rad * 0.7f;
        head.xRot = state.xRot * rad * 0.7f;
        neck.yRot = state.yRot * rad * 0.3f;
        neck.xRot = state.xRot * rad * 0.3f - 0.25f;
        float flap = -0.2f + (float) Math.sin(t * 0.28f) * 0.6f;
        wingR.zRot = flap;
        wingL.zRot = -flap;
        wingR.yRot = 0.2f + (float) Math.sin(t * 0.28f) * 0.1f;
        wingL.yRot = -wingR.yRot;
        float sway = (float) Math.sin(t * 0.1f) * 0.18f;
        tail1.yRot = sway;
        tail2.yRot = sway * 1.4f;
        tail3.yRot = sway * 1.8f;
        tail1.xRot = -0.05f;
        tail2.xRot = -0.1f;
        tail3.xRot = -0.15f;
        for (int i = 0; i < 4; i++) legs[i].xRot = (i < 2 ? 0.7f : -0.4f) + (float) Math.sin(t * 0.14f + i) * 0.06f;
    }
}
