package com.dragonqueen.client.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

/**
 * Modèle 3D complet de la Reine des Dragons (stade 5) : tête avec couronne, cheveux, oreilles et
 * ornements de chauve-souris ; armure à épaulières, cuirasse, jupe de plaques et pans violets ;
 * gantelets à griffes ; bottes hautes ; grandes ailes à os et doigts ; longue queue segmentée.
 * Généré à partir d'une description unique (géométrie + texture 256x256), puis animé ici.
 */
public class QueenModel extends EntityModel<AvatarRenderState> {
    public static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("dragonqueen", "textures/entity/queen.png");
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath("dragonqueen", "queen"), "main");

    private final ModelPart head, armL, armR, legL, legR, wingL, wingR, hairBack, tail1, tail2, tail3, tail4, tail5;

    public QueenModel(ModelPart root) {
        super(root);
        head = root.getChild("head");
        armL = root.getChild("arm_l");
        armR = root.getChild("arm_r");
        legL = root.getChild("leg_l");
        legR = root.getChild("leg_r");
        wingL = root.getChild("wing_l");
        wingR = root.getChild("wing_r");
        hairBack = head.getChild("hair_back");
        tail1 = root.getChild("tail1");
        tail2 = tail1.getChild("tail2");
        tail3 = tail2.getChild("tail3");
        tail4 = tail3.getChild("tail4");
        tail5 = tail4.getChild("tail5");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(18, 0).addBox(-5f, -10f, -5f, 10f, 10f, 10f, new CubeDeformation(0.75f))
                .texOffs(122, 0).addBox(-6.25f, -11.5f, -6.25f, 13f, 4f, 13f)
                .texOffs(82, 92).addBox(-5f, -10.25f, -6.25f, 10f, 4f, 1f)
                .texOffs(58, 0).addBox(5f, -10.25f, -3.75f, 1f, 9f, 9f)
                .texOffs(78, 0).addBox(-6f, -10.25f, -3.75f, 1f, 9f, 9f)
                .texOffs(220, 69).addBox(5f, -6f, -6.25f, 1f, 6f, 1f)
                .texOffs(224, 69).addBox(-6f, -6f, -6.25f, 1f, 6f, 1f)
                .texOffs(34, 103).addBox(-3.75f, -11.75f, -7.5f, 8f, 3f, 1f)
                .texOffs(228, 69).addBox(-1.25f, -13.5f, -8.75f, 3f, 6f, 1f)
                .texOffs(198, 32).addBox(-5f, -12.25f, -5f, 10f, 1f, 10f)
                .texOffs(0, 78).addBox(-3.75f, -13.5f, -3.75f, 8f, 1f, 6f)
                .texOffs(98, 0).addBox(-3.75f, -28.75f, -3.75f, 3f, 15f, 3f)
                .texOffs(110, 0).addBox(1.25f, -28.75f, -3.75f, 3f, 15f, 3f)
                .texOffs(94, 59).addBox(-6.25f, -21.75f, -3.75f, 1f, 8f, 1f)
                .texOffs(98, 59).addBox(5f, -21.75f, -3.75f, 1f, 8f, 1f)
                .texOffs(8, 48).addBox(-3.75f, -22.75f, 1.25f, 3f, 9f, 1f)
                .texOffs(16, 48).addBox(1.25f, -22.75f, 1.25f, 3f, 9f, 1f)
                .texOffs(56, 32).addBox(3.75f, -17.5f, -3.75f, 4f, 5f, 8f)
                .texOffs(80, 32).addBox(-7.75f, -17.5f, -3.75f, 4f, 5f, 8f)
                .texOffs(190, 0).addBox(6.25f, -14.25f, -3.75f, 3f, 8f, 8f)
                .texOffs(212, 0).addBox(-9.25f, -14.25f, -3.75f, 3f, 8f, 8f),
                PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p_hair_back = p_head.addOrReplaceChild("hair_back", CubeListBuilder.create()
                .texOffs(112, 32).addBox(-6.25f, -1.5f, -1.25f, 13f, 9f, 3f),
                PartPose.offsetAndRotation(0f, -8.75f, 6.25f, 0f, 0f, 0f));
        PartDefinition p_ear_l = p_head.addOrReplaceChild("ear_l", CubeListBuilder.create()
                .texOffs(48, 108).addBox(0f, -0.375f, -1.25f, 9f, 1f, 1f),
                PartPose.offsetAndRotation(5f, -5.625f, 0f, 0f, 0f, -0.1396f));
        PartDefinition p_ear_r = p_head.addOrReplaceChild("ear_r", CubeListBuilder.create()
                .texOffs(68, 108).addBox(-8.75f, -0.375f, -1.25f, 9f, 1f, 1f),
                PartPose.offsetAndRotation(-5f, -5.625f, 0f, 0f, 0f, 0.1396f));
        PartDefinition p_bat_l = p_head.addOrReplaceChild("bat_l", CubeListBuilder.create()
                .texOffs(80, 85).addBox(1.25f, -1.75f, -1.25f, 6f, 3f, 3f)
                .texOffs(98, 85).addBox(6.25f, -3f, -1.25f, 6f, 3f, 3f)
                .texOffs(104, 92).addBox(11.25f, -5.25f, -1.25f, 5f, 4f, 1f)
                .texOffs(116, 92).addBox(3.75f, -5.25f, -1.25f, 4f, 4f, 1f),
                PartPose.offsetAndRotation(6.25f, -8.75f, 1.25f, 0f, 0f, -0.1396f));
        PartDefinition p_bat_r = p_head.addOrReplaceChild("bat_r", CubeListBuilder.create()
                .texOffs(116, 85).addBox(-7.5f, -1.75f, -1.25f, 6f, 3f, 3f)
                .texOffs(134, 85).addBox(-12.5f, -3f, -1.25f, 6f, 3f, 3f)
                .texOffs(126, 92).addBox(-16.25f, -5.25f, -1.25f, 5f, 4f, 1f)
                .texOffs(138, 92).addBox(-7.5f, -5.25f, -1.25f, 4f, 4f, 1f),
                PartPose.offsetAndRotation(-6.25f, -8.75f, 1.25f, 0f, 0f, 0.1396f));
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-4f, 0f, -2f, 8f, 12f, 4f, new CubeDeformation(0.35f))
                .texOffs(152, 85).addBox(-4f, 11f, -2f, 8f, 2f, 4f, new CubeDeformation(0.7f))
                .texOffs(148, 92).addBox(-4f, 11f, -2f, 8f, 1f, 4f, new CubeDeformation(0.85f))
                .texOffs(176, 85).addBox(-4f, -1f, -2f, 8f, 2f, 4f, new CubeDeformation(0.75f))
                .texOffs(172, 92).addBox(-4f, -5f, 1f, 1f, 4f, 1f)
                .texOffs(28, 78).addBox(-1f, -7f, 1f, 1f, 6f, 1f)
                .texOffs(176, 92).addBox(2f, -5f, 1f, 1f, 4f, 1f)
                .texOffs(52, 103).addBox(1.5f, 1f, -3f, 4f, 3f, 1f)
                .texOffs(62, 103).addBox(-5.5f, 1f, -3f, 4f, 3f, 1f)
                .texOffs(24, 108).addBox(-1f, 7f, -4.6f, 2f, 2f, 1f),
                PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p_strap_a = p_body.addOrReplaceChild("strap_a", CubeListBuilder.create()
                .texOffs(24, 48).addBox(-1f, -4.5f, -1.4f, 2f, 9f, 1f),
                PartPose.offsetAndRotation(0f, 8.5f, -2.6f, 0f, 0f, 0.7854f));
        PartDefinition p_strap_b = p_body.addOrReplaceChild("strap_b", CubeListBuilder.create()
                .texOffs(30, 48).addBox(-1f, -4.5f, -1.4f, 2f, 9f, 1f),
                PartPose.offsetAndRotation(0f, 8.5f, -2.6f, 0f, 0f, -0.7854f));
        PartDefinition p_tas_f = p_body.addOrReplaceChild("tas_f", CubeListBuilder.create()
                .texOffs(180, 92).addBox(-5f, -0.5f, -1.2f, 3f, 4f, 1f)
                .texOffs(200, 85).addBox(-2f, -0.5f, -1.2f, 4f, 5f, 1f)
                .texOffs(188, 92).addBox(2f, -0.5f, -1.2f, 3f, 4f, 1f),
                PartPose.offsetAndRotation(0f, 11.5f, -2.8f, -0.2443f, 0f, 0f));
        PartDefinition p_tas_b = p_body.addOrReplaceChild("tas_b", CubeListBuilder.create()
                .texOffs(196, 92).addBox(-5f, -0.5f, 0.2f, 3f, 4f, 1f)
                .texOffs(210, 85).addBox(-2f, -0.5f, 0.2f, 4f, 5f, 1f)
                .texOffs(204, 92).addBox(2f, -0.5f, 0.2f, 3f, 4f, 1f),
                PartPose.offsetAndRotation(0f, 11.5f, 2.8f, 0.2443f, 0f, 0f));
        PartDefinition p_tas_l = p_body.addOrReplaceChild("tas_l", CubeListBuilder.create()
                .texOffs(36, 48).addBox(0.4f, -0.5f, -3f, 1f, 4f, 6f),
                PartPose.offsetAndRotation(4.6f, 11.5f, 0f, 0f, 0f, -0.2443f));
        PartDefinition p_tas_r = p_body.addOrReplaceChild("tas_r", CubeListBuilder.create()
                .texOffs(50, 48).addBox(-1.4f, -0.5f, -3f, 1f, 4f, 6f),
                PartPose.offsetAndRotation(-4.6f, 11.5f, 0f, 0f, 0f, 0.2443f));
        PartDefinition p_cloth_f = p_body.addOrReplaceChild("cloth_f", CubeListBuilder.create()
                .texOffs(212, 92).addBox(-1f, 0f, -1.6f, 2f, 4f, 1f),
                PartPose.offsetAndRotation(0f, 12f, -3.4f, -0.1047f, 0f, 0f));
        PartDefinition p_cloth_b = p_body.addOrReplaceChild("cloth_b", CubeListBuilder.create()
                .texOffs(218, 92).addBox(-3f, 0f, 0.6f, 6f, 4f, 1f),
                PartPose.offsetAndRotation(0f, 12f, 3.4f, 0.0873f, 0f, 0f));
        PartDefinition p_cloth_l = p_body.addOrReplaceChild("cloth_l", CubeListBuilder.create()
                .texOffs(102, 59).addBox(0.5f, 0f, -2f, 1f, 4f, 5f),
                PartPose.offsetAndRotation(5.5f, 12f, 0f, 0f, 0f, -0.1047f));
        PartDefinition p_cloth_r = p_body.addOrReplaceChild("cloth_r", CubeListBuilder.create()
                .texOffs(114, 59).addBox(-1.5f, 0f, -2f, 1f, 4f, 5f),
                PartPose.offsetAndRotation(-5.5f, 12f, 0f, 0f, 0f, 0.1047f));
        PartDefinition p_arm_l = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(64, 48).addBox(-1f, -2f, -2f, 4f, 6f, 4f, new CubeDeformation(0.35f))
                .texOffs(80, 48).addBox(-1f, 4f, -2f, 4f, 6f, 4f, new CubeDeformation(0.9f))
                .texOffs(232, 92).addBox(-1f, 4f, -2f, 4f, 1f, 4f, new CubeDeformation(0.95f))
                .texOffs(24, 69).addBox(-1f, -3f, -3f, 5f, 2f, 6f)
                .texOffs(46, 69).addBox(0f, -5f, -3f, 4f, 2f, 6f)
                .texOffs(220, 85).addBox(1f, -7f, -2f, 3f, 2f, 4f),
                PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, -0.1396f));
        PartDefinition p_arm_r = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(96, 48).addBox(-3f, -2f, -2f, 4f, 6f, 4f, new CubeDeformation(0.35f))
                .texOffs(112, 48).addBox(-3f, 4f, -2f, 4f, 6f, 4f, new CubeDeformation(0.9f))
                .texOffs(0, 98).addBox(-3f, 4f, -2f, 4f, 1f, 4f, new CubeDeformation(0.95f))
                .texOffs(66, 69).addBox(-4f, -3f, -3f, 5f, 2f, 6f)
                .texOffs(88, 69).addBox(-4f, -5f, -3f, 4f, 2f, 6f)
                .texOffs(234, 85).addBox(-4f, -7f, -2f, 3f, 2f, 4f),
                PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0.1396f));
        PartDefinition p_ps_up_l = p_arm_l.addOrReplaceChild("ps_up_l", CubeListBuilder.create()
                .texOffs(126, 59).addBox(-1f, -7f, -1f, 2f, 7f, 2f),
                PartPose.offsetAndRotation(3f, -5f, 0f, 0f, 0f, -0.6981f));
        PartDefinition p_ps_up_r = p_arm_r.addOrReplaceChild("ps_up_r", CubeListBuilder.create()
                .texOffs(134, 59).addBox(-1f, -7f, -1f, 2f, 7f, 2f),
                PartPose.offsetAndRotation(-3f, -5f, 0f, 0f, 0f, 0.6981f));
        PartDefinition p_ps_f_l = p_arm_l.addOrReplaceChild("ps_f_l", CubeListBuilder.create()
                .texOffs(108, 69).addBox(-1f, -2f, -5.5f, 2f, 2f, 6f),
                PartPose.offsetAndRotation(3f, -3f, -3.5f, -0.3491f, 0f, 0f));
        PartDefinition p_ps_f_r = p_arm_r.addOrReplaceChild("ps_f_r", CubeListBuilder.create()
                .texOffs(124, 69).addBox(-1f, -2f, -5.5f, 2f, 2f, 6f),
                PartPose.offsetAndRotation(-3f, -3f, -3.5f, -0.3491f, 0f, 0f));
        PartDefinition p_ps_b_l = p_arm_l.addOrReplaceChild("ps_b_l", CubeListBuilder.create()
                .texOffs(140, 69).addBox(-1f, -2f, -0.5f, 2f, 2f, 6f),
                PartPose.offsetAndRotation(3f, -3f, 3.5f, 0.3491f, 0f, 0f));
        PartDefinition p_ps_b_r = p_arm_r.addOrReplaceChild("ps_b_r", CubeListBuilder.create()
                .texOffs(156, 69).addBox(-1f, -2f, -0.5f, 2f, 2f, 6f),
                PartPose.offsetAndRotation(-3f, -3f, 3.5f, 0.3491f, 0f, 0f));
        PartDefinition p_cas0_l = p_arm_l.addOrReplaceChild("cas0_l", CubeListBuilder.create()
                .texOffs(144, 32).addBox(-0.5f, 0f, -0.6f, 1f, 11f, 1f),
                PartPose.offsetAndRotation(4.5f, -2f, -2.4f, 0f, 0f, -0.384f));
        PartDefinition p_cas0_r = p_arm_r.addOrReplaceChild("cas0_r", CubeListBuilder.create()
                .texOffs(148, 32).addBox(-0.5f, 0f, -0.6f, 1f, 11f, 1f),
                PartPose.offsetAndRotation(-4.5f, -2f, -2.4f, 0f, 0f, 0.384f));
        PartDefinition p_cas1_l = p_arm_l.addOrReplaceChild("cas1_l", CubeListBuilder.create()
                .texOffs(24, 32).addBox(-0.5f, 0f, 0f, 1f, 13f, 1f),
                PartPose.offsetAndRotation(4.5f, -2f, 0f, 0f, 0f, -0.4887f));
        PartDefinition p_cas1_r = p_arm_r.addOrReplaceChild("cas1_r", CubeListBuilder.create()
                .texOffs(28, 32).addBox(-0.5f, 0f, 0f, 1f, 13f, 1f),
                PartPose.offsetAndRotation(-4.5f, -2f, 0f, 0f, 0f, 0.4887f));
        PartDefinition p_cas2_l = p_arm_l.addOrReplaceChild("cas2_l", CubeListBuilder.create()
                .texOffs(152, 32).addBox(-0.5f, 0f, -0.4f, 1f, 11f, 1f),
                PartPose.offsetAndRotation(4.5f, -2f, 2.4f, 0f, 0f, -0.384f));
        PartDefinition p_cas2_r = p_arm_r.addOrReplaceChild("cas2_r", CubeListBuilder.create()
                .texOffs(156, 32).addBox(-0.5f, 0f, -0.4f, 1f, 11f, 1f),
                PartPose.offsetAndRotation(-4.5f, -2f, 2.4f, 0f, 0f, 0.384f));
        PartDefinition p_claw_l = p_arm_l.addOrReplaceChild("claw_l", CubeListBuilder.create()
                .texOffs(238, 32).addBox(-2f, -1f, -1.4f, 1f, 10f, 1f)
                .texOffs(104, 32).addBox(-0.5f, -1f, -1.4f, 1f, 12f, 1f)
                .texOffs(242, 32).addBox(1f, -1f, -1.4f, 1f, 10f, 1f)
                .texOffs(128, 48).addBox(-0.5f, -1f, 1.5f, 1f, 9f, 1f),
                PartPose.offsetAndRotation(1f, 10f, -1f, 0f, 0f, 0f));
        PartDefinition p_claw_r = p_arm_r.addOrReplaceChild("claw_r", CubeListBuilder.create()
                .texOffs(246, 32).addBox(1f, -1f, -1.4f, 1f, 10f, 1f)
                .texOffs(108, 32).addBox(-0.5f, -1f, -1.4f, 1f, 12f, 1f)
                .texOffs(250, 32).addBox(-2f, -1f, -1.4f, 1f, 10f, 1f)
                .texOffs(132, 48).addBox(-0.5f, -1f, 1.5f, 1f, 9f, 1f),
                PartPose.offsetAndRotation(-1f, 10f, -1f, 0f, 0f, 0f));
        PartDefinition p_claw_o_l = p_arm_l.addOrReplaceChild("claw_o_l", CubeListBuilder.create()
                .texOffs(136, 48).addBox(-0.5f, -1f, -1f, 1f, 9f, 1f),
                PartPose.offsetAndRotation(3f, 10f, -1f, 0f, 0f, -0.384f));
        PartDefinition p_claw_o_r = p_arm_r.addOrReplaceChild("claw_o_r", CubeListBuilder.create()
                .texOffs(140, 48).addBox(-0.5f, -1f, -1f, 1f, 9f, 1f),
                PartPose.offsetAndRotation(-3f, 10f, -1f, 0f, 0f, 0.384f));
        PartDefinition p_claw_i_l = p_arm_l.addOrReplaceChild("claw_i_l", CubeListBuilder.create()
                .texOffs(142, 59).addBox(-0.5f, -1f, -1f, 1f, 8f, 1f),
                PartPose.offsetAndRotation(-1f, 10f, -1f, 0f, 0f, 0.3142f));
        PartDefinition p_claw_i_r = p_arm_r.addOrReplaceChild("claw_i_r", CubeListBuilder.create()
                .texOffs(146, 59).addBox(-0.5f, -1f, -1f, 1f, 8f, 1f),
                PartPose.offsetAndRotation(1f, 10f, -1f, 0f, 0f, -0.3142f));
        PartDefinition p_leg_l = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(144, 48).addBox(-1.9f, 0f, -2f, 4f, 6f, 4f, new CubeDeformation(0.3f))
                .texOffs(160, 48).addBox(-1.9f, 6f, -2f, 4f, 6f, 4f, new CubeDeformation(0.9f))
                .texOffs(16, 98).addBox(-1.9f, 6f, -2f, 4f, 1f, 4f, new CubeDeformation(1.3f))
                .texOffs(32, 98).addBox(-1.9f, 11f, -2f, 4f, 1f, 4f, new CubeDeformation(1.5f))
                .texOffs(48, 98).addBox(-1.9f, 10f, -5f, 4f, 2f, 3f),
                PartPose.offsetAndRotation(1.9f, 12f, 0f, 0f, 0f, 0f));
        PartDefinition p_leg_r = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(176, 48).addBox(-2.1f, 0f, -2f, 4f, 6f, 4f, new CubeDeformation(0.3f))
                .texOffs(192, 48).addBox(-2.1f, 6f, -2f, 4f, 6f, 4f, new CubeDeformation(0.9f))
                .texOffs(62, 98).addBox(-2.1f, 6f, -2f, 4f, 1f, 4f, new CubeDeformation(1.3f))
                .texOffs(78, 98).addBox(-2.1f, 11f, -2f, 4f, 1f, 4f, new CubeDeformation(1.5f))
                .texOffs(94, 98).addBox(-2.1f, 10f, -5f, 4f, 2f, 3f),
                PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
        PartDefinition p_knee_l = p_leg_l.addOrReplaceChild("knee_l", CubeListBuilder.create()
                .texOffs(0, 92).addBox(-0.9f, -1f, -4f, 2f, 2f, 4f),
                PartPose.offsetAndRotation(0f, 6f, -3f, 0.4363f, 0f, 0f));
        PartDefinition p_knee_r = p_leg_r.addOrReplaceChild("knee_r", CubeListBuilder.create()
                .texOffs(12, 92).addBox(-1.1f, -1f, -4f, 2f, 2f, 4f),
                PartPose.offsetAndRotation(0f, 6f, -3f, 0.4363f, 0f, 0f));
        PartDefinition p_heel_l = p_leg_l.addOrReplaceChild("heel_l", CubeListBuilder.create()
                .texOffs(32, 78).addBox(-0.9f, -1f, 0f, 2f, 2f, 5f),
                PartPose.offsetAndRotation(0f, 10f, 3f, -0.5236f, 0f, 0f));
        PartDefinition p_heel_r = p_leg_r.addOrReplaceChild("heel_r", CubeListBuilder.create()
                .texOffs(46, 78).addBox(-1.1f, -1f, 0f, 2f, 2f, 5f),
                PartPose.offsetAndRotation(0f, 10f, 3f, -0.5236f, 0f, 0f));
        PartDefinition p_fin_l = p_leg_l.addOrReplaceChild("fin_l", CubeListBuilder.create()
                .texOffs(160, 32).addBox(-0.5f, -4f, -1f, 1f, 8f, 4f),
                PartPose.offsetAndRotation(2.6f, 7f, 0f, 0f, 0f, -0.2094f));
        PartDefinition p_fin_r = p_leg_r.addOrReplaceChild("fin_r", CubeListBuilder.create()
                .texOffs(170, 32).addBox(-0.5f, -4f, -1f, 1f, 8f, 4f),
                PartPose.offsetAndRotation(-2.6f, 7f, 0f, 0f, 0f, 0.2094f));
        PartDefinition p_wing_l = root.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(72, 103).addBox(0f, -0.5f, -1.2f, 11f, 2f, 2f),
                PartPose.offsetAndRotation(2f, 1.5f, 3.2f, 0f, 0f, 0f));
        PartDefinition p_wing_r = root.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(98, 103).addBox(-11f, -0.5f, -1.2f, 11f, 2f, 2f),
                PartPose.offsetAndRotation(-2f, 1.5f, 3.2f, 0f, 0f, 0f));
        PartDefinition p_wing2_l = p_wing_l.addOrReplaceChild("wing2_l", CubeListBuilder.create()
                .texOffs(124, 103).addBox(0f, -0.5f, -1.2f, 13f, 2f, 2f)
                .texOffs(60, 78).addBox(12f, -5.5f, -1.2f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(11f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p_wing2_r = p_wing_r.addOrReplaceChild("wing2_r", CubeListBuilder.create()
                .texOffs(154, 103).addBox(-13f, -0.5f, -1.2f, 13f, 2f, 2f)
                .texOffs(68, 78).addBox(-14f, -5.5f, -1.2f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(-11f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p_fing0_l = p_wing2_l.addOrReplaceChild("fing0_l", CubeListBuilder.create()
                .texOffs(88, 108).addBox(0f, -0.5f, -0.4f, 24f, 1f, 1f)
                .texOffs(208, 48).addBox(0f, 0.5f, -0.4f, 22f, 9f, 1f, new CubeDeformation(-0.3f)),
                PartPose.offsetAndRotation(13f, 0f, 0.2f, 0f, 0f, 0.3142f));
        PartDefinition p_fing0_r = p_wing2_r.addOrReplaceChild("fing0_r", CubeListBuilder.create()
                .texOffs(138, 108).addBox(-24f, -0.5f, -0.4f, 24f, 1f, 1f)
                .texOffs(0, 59).addBox(-22f, 0.5f, -0.4f, 22f, 9f, 1f, new CubeDeformation(-0.3f)),
                PartPose.offsetAndRotation(-13f, 0f, 0.2f, 0f, 0f, -0.3142f));
        PartDefinition p_fing1_l = p_wing2_l.addOrReplaceChild("fing1_l", CubeListBuilder.create()
                .texOffs(188, 108).addBox(0f, -0.5f, -0.4f, 21f, 1f, 1f)
                .texOffs(150, 59).addBox(0f, 0.5f, -0.28f, 19f, 8f, 1f, new CubeDeformation(-0.3f)),
                PartPose.offsetAndRotation(13f, 0f, 0.2f, 0f, 0f, 0.733f));
        PartDefinition p_fing1_r = p_wing2_r.addOrReplaceChild("fing1_r", CubeListBuilder.create()
                .texOffs(0, 112).addBox(-21f, -0.5f, -0.4f, 21f, 1f, 1f)
                .texOffs(190, 59).addBox(-19f, 0.5f, -0.28f, 19f, 8f, 1f, new CubeDeformation(-0.3f)),
                PartPose.offsetAndRotation(-13f, 0f, 0.2f, 0f, 0f, -0.733f));
        PartDefinition p_fing2_l = p_wing2_l.addOrReplaceChild("fing2_l", CubeListBuilder.create()
                .texOffs(44, 112).addBox(0f, -0.5f, -0.4f, 17f, 1f, 1f)
                .texOffs(76, 78).addBox(0f, 0.5f, -0.16f, 15f, 6f, 1f, new CubeDeformation(-0.3f)),
                PartPose.offsetAndRotation(13f, 0f, 0.2f, 0f, 0f, 1.1519f));
        PartDefinition p_fing2_r = p_wing2_r.addOrReplaceChild("fing2_r", CubeListBuilder.create()
                .texOffs(80, 112).addBox(-17f, -0.5f, -0.4f, 17f, 1f, 1f)
                .texOffs(108, 78).addBox(-15f, 0.5f, -0.16f, 15f, 6f, 1f, new CubeDeformation(-0.3f)),
                PartPose.offsetAndRotation(-13f, 0f, 0.2f, 0f, 0f, -1.1519f));
        PartDefinition p_fing3_l = p_wing2_l.addOrReplaceChild("fing3_l", CubeListBuilder.create()
                .texOffs(116, 112).addBox(0f, -0.5f, -0.4f, 12f, 1f, 1f)
                .texOffs(184, 103).addBox(0f, 0.5f, -0.04f, 10f, 4f, 0f, new CubeDeformation(-0.3f)),
                PartPose.offsetAndRotation(13f, 0f, 0.2f, 0f, 0f, 1.5708f));
        PartDefinition p_fing3_r = p_wing2_r.addOrReplaceChild("fing3_r", CubeListBuilder.create()
                .texOffs(142, 112).addBox(-12f, -0.5f, -0.4f, 12f, 1f, 1f)
                .texOffs(204, 103).addBox(-10f, 0.5f, -0.04f, 10f, 4f, 0f, new CubeDeformation(-0.3f)),
                PartPose.offsetAndRotation(-13f, 0f, 0.2f, 0f, 0f, -1.5708f));
        PartDefinition p_tail1 = root.addOrReplaceChild("tail1", CubeListBuilder.create()
                .texOffs(46, 59).addBox(-2f, -1.5f, -0.2f, 4f, 4f, 6f),
                PartPose.offsetAndRotation(0f, 12.5f, 2.2f, -0.1047f, 0f, 0f));
        PartDefinition p_tail2 = p_tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
                .texOffs(230, 59).addBox(-2f, -1.5f, 0f, 4f, 3f, 6f),
                PartPose.offsetAndRotation(0f, 0.5f, 5.8f, -0.1396f, 0f, 0f));
        PartDefinition p_tail3 = p_tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
                .texOffs(172, 69).addBox(-1f, -1f, 0f, 2f, 2f, 6f),
                PartPose.offsetAndRotation(0f, 0f, 6f, -0.1396f, 0f, 0f));
        PartDefinition p_tail4 = p_tail3.addOrReplaceChild("tail4", CubeListBuilder.create()
                .texOffs(140, 78).addBox(-1f, -1f, 0f, 2f, 2f, 5f),
                PartPose.offsetAndRotation(0f, 0f, 6f, -0.1396f, 0f, 0f));
        PartDefinition p_tail5 = p_tail4.addOrReplaceChild("tail5", CubeListBuilder.create()
                .texOffs(154, 78).addBox(-2f, -2f, 0f, 4f, 4f, 3f),
                PartPose.offsetAndRotation(0f, 0f, 5f, -0.1396f, 0f, 0f));
        PartDefinition p_sword = p_body.addOrReplaceChild("sword", CubeListBuilder.create()
                .texOffs(224, 103).addBox(-1.5f, -14f, -1.5f, 3f, 1f, 3f)
                .texOffs(0, 48).addBox(-1f, -13f, -1f, 2f, 9f, 2f)
                .texOffs(108, 98).addBox(-4f, -4f, -1.5f, 8f, 2f, 3f)
                .texOffs(130, 98).addBox(-6f, -6f, -1f, 2f, 3f, 2f)
                .texOffs(138, 98).addBox(4f, -6f, -1f, 2f, 3f, 2f)
                .texOffs(0, 0).addBox(-2f, -2f, -1f, 4f, 30f, 2f)
                .texOffs(250, 59).addBox(-1f, 28f, -0.5f, 2f, 8f, 1f)
                .texOffs(12, 0).addBox(-1f, 0f, 1f, 2f, 26f, 1f),
                PartPose.offsetAndRotation(0f, 0f, 4.5f, 0f, 0f, 0.4887f));
        PartDefinition p_cas3_l = p_arm_l.addOrReplaceChild("cas3_l", CubeListBuilder.create()
                .texOffs(174, 0).addBox(-0.5f, 0f, -0.5f, 1f, 16f, 1f),
                PartPose.offsetAndRotation(4.5f, -2f, -1.2f, 0f, 0f, -0.6109f));
        PartDefinition p_cas3_r = p_arm_r.addOrReplaceChild("cas3_r", CubeListBuilder.create()
                .texOffs(178, 0).addBox(-0.5f, 0f, -0.5f, 1f, 16f, 1f),
                PartPose.offsetAndRotation(-4.5f, -2f, -1.2f, 0f, 0f, 0.6109f));
        PartDefinition p_cas4_l = p_arm_l.addOrReplaceChild("cas4_l", CubeListBuilder.create()
                .texOffs(182, 0).addBox(-0.5f, 0f, -0.5f, 1f, 16f, 1f),
                PartPose.offsetAndRotation(4.5f, -2f, 1.2f, 0f, 0f, -0.6109f));
        PartDefinition p_cas4_r = p_arm_r.addOrReplaceChild("cas4_r", CubeListBuilder.create()
                .texOffs(186, 0).addBox(-0.5f, 0f, -0.5f, 1f, 16f, 1f),
                PartPose.offsetAndRotation(-4.5f, -2f, 1.2f, 0f, 0f, 0.6109f));
        PartDefinition p_band_l = p_leg_l.addOrReplaceChild("band_l", CubeListBuilder.create()
                .texOffs(146, 98).addBox(-1.9f, 1f, -2f, 4f, 1f, 4f, new CubeDeformation(0.45f))
                .texOffs(168, 112).addBox(-1.9f, 6f, -3f, 4f, 1f, 1f, new CubeDeformation(0.3f)),
                PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p_band_r = p_leg_r.addOrReplaceChild("band_r", CubeListBuilder.create()
                .texOffs(162, 98).addBox(-2.1f, 1f, -2f, 4f, 1f, 4f, new CubeDeformation(0.45f))
                .texOffs(178, 112).addBox(-2.1f, 6f, -3f, 4f, 1f, 1f, new CubeDeformation(0.3f)),
                PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p_buckle = p_body.addOrReplaceChild("buckle", CubeListBuilder.create()
                .texOffs(30, 108).addBox(-1f, -1f, -3f, 2f, 2f, 1f)
                .texOffs(236, 103).addBox(-4f, -4f, -3f, 1f, 3f, 1f)
                .texOffs(240, 103).addBox(3f, -4f, -3f, 1f, 3f, 1f),
                PartPose.offsetAndRotation(0f, 12f, 0f, 0f, 0f, 0f));
        PartDefinition p_braid_l = p_head.addOrReplaceChild("braid_l", CubeListBuilder.create()
                .texOffs(0, 69).addBox(-0.625f, 0.25f, -1.25f, 3f, 6f, 3f),
                PartPose.offsetAndRotation(5.625f, -5f, -3.75f, 0f, 0f, -0.1047f));
        PartDefinition p_braid_r = p_head.addOrReplaceChild("braid_r", CubeListBuilder.create()
                .texOffs(12, 69).addBox(-1.875f, 0.25f, -1.25f, 3f, 6f, 3f),
                PartPose.offsetAndRotation(-5.625f, -5f, -3.75f, 0f, 0f, 0.1047f));
        PartDefinition p_sp0_l = p_arm_l.addOrReplaceChild("sp0_l", CubeListBuilder.create()
                .texOffs(178, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(3.5f, -3f, -2.5f, -0.3491f, 0f, -1.2217f));
        PartDefinition p_sp0_r = p_arm_r.addOrReplaceChild("sp0_r", CubeListBuilder.create()
                .texOffs(182, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(-3.5f, -3f, -2.5f, -0.3491f, 0f, 1.2217f));
        PartDefinition p_sp1_l = p_arm_l.addOrReplaceChild("sp1_l", CubeListBuilder.create()
                .texOffs(186, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(3.5f, -3f, 2.5f, 0.3491f, 0f, -1.2217f));
        PartDefinition p_sp1_r = p_arm_r.addOrReplaceChild("sp1_r", CubeListBuilder.create()
                .texOffs(190, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(-3.5f, -3f, 2.5f, 0.3491f, 0f, 1.2217f));
        PartDefinition p_sp2_l = p_arm_l.addOrReplaceChild("sp2_l", CubeListBuilder.create()
                .texOffs(24, 92).addBox(-0.5f, -5f, -0.5f, 1f, 5f, 1f),
                PartPose.offsetAndRotation(3.5f, -4f, 0f, 0f, 0f, -0.9599f));
        PartDefinition p_sp2_r = p_arm_r.addOrReplaceChild("sp2_r", CubeListBuilder.create()
                .texOffs(28, 92).addBox(-0.5f, -5f, -0.5f, 1f, 5f, 1f),
                PartPose.offsetAndRotation(-3.5f, -4f, 0f, 0f, 0f, 0.9599f));
        PartDefinition p_sp3_l = p_arm_l.addOrReplaceChild("sp3_l", CubeListBuilder.create()
                .texOffs(194, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(3.5f, -1f, -2.5f, -0.2618f, 0f, -1.7453f));
        PartDefinition p_sp3_r = p_arm_r.addOrReplaceChild("sp3_r", CubeListBuilder.create()
                .texOffs(198, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(-3.5f, -1f, -2.5f, -0.2618f, 0f, 1.7453f));
        PartDefinition p_sp4_l = p_arm_l.addOrReplaceChild("sp4_l", CubeListBuilder.create()
                .texOffs(202, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(3.5f, -1f, 2.5f, 0.2618f, 0f, -1.7453f));
        PartDefinition p_sp4_r = p_arm_r.addOrReplaceChild("sp4_r", CubeListBuilder.create()
                .texOffs(206, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(-3.5f, -1f, 2.5f, 0.2618f, 0f, 1.7453f));
        PartDefinition p_sp5_l = p_arm_l.addOrReplaceChild("sp5_l", CubeListBuilder.create()
                .texOffs(210, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(3.5f, 0f, 0f, 0f, 0f, -2.0944f));
        PartDefinition p_sp5_r = p_arm_r.addOrReplaceChild("sp5_r", CubeListBuilder.create()
                .texOffs(214, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(-3.5f, 0f, 0f, 0f, 0f, 2.0944f));
        PartDefinition p_sp6_l = p_arm_l.addOrReplaceChild("sp6_l", CubeListBuilder.create()
                .texOffs(218, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(3.5f, -5f, -1.5f, -0.1745f, 0f, -0.5236f));
        PartDefinition p_sp6_r = p_arm_r.addOrReplaceChild("sp6_r", CubeListBuilder.create()
                .texOffs(222, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(-3.5f, -5f, -1.5f, -0.1745f, 0f, 0.5236f));
        PartDefinition p_sp7_l = p_arm_l.addOrReplaceChild("sp7_l", CubeListBuilder.create()
                .texOffs(226, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(3.5f, -5f, 1.5f, 0.1745f, 0f, -0.5236f));
        PartDefinition p_sp7_r = p_arm_r.addOrReplaceChild("sp7_r", CubeListBuilder.create()
                .texOffs(230, 98).addBox(-0.5f, -4f, -0.5f, 1f, 4f, 1f),
                PartPose.offsetAndRotation(-3.5f, -5f, 1.5f, 0.1745f, 0f, 0.5236f));
        PartDefinition p_pm0_l = p_arm_l.addOrReplaceChild("pm0_l", CubeListBuilder.create()
                .texOffs(168, 78).addBox(-0.5f, -6f, -0.5f, 1f, 6f, 1f),
                PartPose.offsetAndRotation(4f, -4f, -4.5f, -0.6981f, 0f, -0.8727f));
        PartDefinition p_pm0_r = p_arm_r.addOrReplaceChild("pm0_r", CubeListBuilder.create()
                .texOffs(172, 78).addBox(-0.5f, -6f, -0.5f, 1f, 6f, 1f),
                PartPose.offsetAndRotation(-4f, -4f, -4.5f, -0.6981f, 0f, 0.8727f));
        PartDefinition p_pm1_l = p_arm_l.addOrReplaceChild("pm1_l", CubeListBuilder.create()
                .texOffs(176, 78).addBox(-0.5f, -6f, -0.5f, 1f, 6f, 1f),
                PartPose.offsetAndRotation(4f, -4f, 4.5f, 0.6981f, 0f, -0.8727f));
        PartDefinition p_pm1_r = p_arm_r.addOrReplaceChild("pm1_r", CubeListBuilder.create()
                .texOffs(180, 78).addBox(-0.5f, -6f, -0.5f, 1f, 6f, 1f),
                PartPose.offsetAndRotation(-4f, -4f, 4.5f, 0.6981f, 0f, 0.8727f));
        PartDefinition p_pm2_l = p_arm_l.addOrReplaceChild("pm2_l", CubeListBuilder.create()
                .texOffs(32, 92).addBox(-0.5f, -5f, -0.5f, 1f, 5f, 1f),
                PartPose.offsetAndRotation(4f, -7f, -1.5f, -0.1396f, 0f, -0.1745f));
        PartDefinition p_pm2_r = p_arm_r.addOrReplaceChild("pm2_r", CubeListBuilder.create()
                .texOffs(36, 92).addBox(-0.5f, -5f, -0.5f, 1f, 5f, 1f),
                PartPose.offsetAndRotation(-4f, -7f, -1.5f, -0.1396f, 0f, 0.1745f));
        PartDefinition p_pm3_l = p_arm_l.addOrReplaceChild("pm3_l", CubeListBuilder.create()
                .texOffs(40, 92).addBox(-0.5f, -5f, -0.5f, 1f, 5f, 1f),
                PartPose.offsetAndRotation(4f, -7f, 1.5f, 0.1396f, 0f, -0.1745f));
        PartDefinition p_pm3_r = p_arm_r.addOrReplaceChild("pm3_r", CubeListBuilder.create()
                .texOffs(44, 92).addBox(-0.5f, -5f, -0.5f, 1f, 5f, 1f),
                PartPose.offsetAndRotation(-4f, -7f, 1.5f, 0.1396f, 0f, 0.1745f));
        PartDefinition p_pm4_l = p_arm_l.addOrReplaceChild("pm4_l", CubeListBuilder.create()
                .texOffs(184, 78).addBox(-0.5f, -6f, -0.5f, 1f, 6f, 1f),
                PartPose.offsetAndRotation(4f, 1f, -4f, -0.5236f, 0f, -1.9199f));
        PartDefinition p_pm4_r = p_arm_r.addOrReplaceChild("pm4_r", CubeListBuilder.create()
                .texOffs(188, 78).addBox(-0.5f, -6f, -0.5f, 1f, 6f, 1f),
                PartPose.offsetAndRotation(-4f, 1f, -4f, -0.5236f, 0f, 1.9199f));
        PartDefinition p_pm5_l = p_arm_l.addOrReplaceChild("pm5_l", CubeListBuilder.create()
                .texOffs(192, 78).addBox(-0.5f, -6f, -0.5f, 1f, 6f, 1f),
                PartPose.offsetAndRotation(4f, 1f, 4f, 0.5236f, 0f, -1.9199f));
        PartDefinition p_pm5_r = p_arm_r.addOrReplaceChild("pm5_r", CubeListBuilder.create()
                .texOffs(196, 78).addBox(-0.5f, -6f, -0.5f, 1f, 6f, 1f),
                PartPose.offsetAndRotation(-4f, 1f, 4f, 0.5236f, 0f, 1.9199f));
        PartDefinition p_pm6_l = p_arm_l.addOrReplaceChild("pm6_l", CubeListBuilder.create()
                .texOffs(200, 78).addBox(-0.5f, -6f, -0.5f, 1f, 6f, 1f),
                PartPose.offsetAndRotation(4f, 2.5f, 0f, 0f, 0f, -2.3562f));
        PartDefinition p_pm6_r = p_arm_r.addOrReplaceChild("pm6_r", CubeListBuilder.create()
                .texOffs(204, 78).addBox(-0.5f, -6f, -0.5f, 1f, 6f, 1f),
                PartPose.offsetAndRotation(-4f, 2.5f, 0f, 0f, 0f, 2.3562f));
        PartDefinition p_pm7_l = p_arm_l.addOrReplaceChild("pm7_l", CubeListBuilder.create()
                .texOffs(48, 92).addBox(-0.5f, -5f, -0.5f, 1f, 5f, 1f),
                PartPose.offsetAndRotation(4f, 3f, -3f, -0.4363f, 0f, -2.0944f));
        PartDefinition p_pm7_r = p_arm_r.addOrReplaceChild("pm7_r", CubeListBuilder.create()
                .texOffs(52, 92).addBox(-0.5f, -5f, -0.5f, 1f, 5f, 1f),
                PartPose.offsetAndRotation(-4f, 3f, -3f, -0.4363f, 0f, 2.0944f));
        PartDefinition p_pm8_l = p_arm_l.addOrReplaceChild("pm8_l", CubeListBuilder.create()
                .texOffs(56, 92).addBox(-0.5f, -5f, -0.5f, 1f, 5f, 1f),
                PartPose.offsetAndRotation(4f, 3f, 3f, 0.4363f, 0f, -2.0944f));
        PartDefinition p_pm8_r = p_arm_r.addOrReplaceChild("pm8_r", CubeListBuilder.create()
                .texOffs(60, 92).addBox(-0.5f, -5f, -0.5f, 1f, 5f, 1f),
                PartPose.offsetAndRotation(-4f, 3f, 3f, 0.4363f, 0f, 2.0944f));
        PartDefinition p_pm9_l = p_arm_l.addOrReplaceChild("pm9_l", CubeListBuilder.create()
                .texOffs(208, 78).addBox(-0.5f, -6f, -0.5f, 1f, 6f, 1f),
                PartPose.offsetAndRotation(4f, -6.5f, 0f, 0f, 0f, -0.6109f));
        PartDefinition p_pm9_r = p_arm_r.addOrReplaceChild("pm9_r", CubeListBuilder.create()
                .texOffs(212, 78).addBox(-0.5f, -6f, -0.5f, 1f, 6f, 1f),
                PartPose.offsetAndRotation(-4f, -6.5f, 0f, 0f, 0f, 0.6109f));
        PartDefinition p_drape_l = p_body.addOrReplaceChild("drape_l", CubeListBuilder.create()
                .texOffs(32, 32).addBox(0f, 0f, -2f, 1f, 9f, 5f)
                .texOffs(234, 98).addBox(0.4f, 9f, -1f, 1f, 2f, 3f),
                PartPose.offsetAndRotation(5.2f, 12f, 1f, 0f, 0f, -0.1745f));
        PartDefinition p_drape_r = p_body.addOrReplaceChild("drape_r", CubeListBuilder.create()
                .texOffs(44, 32).addBox(-1f, 0f, -2f, 1f, 9f, 5f)
                .texOffs(242, 98).addBox(-1.2f, 9f, -1f, 1f, 2f, 3f),
                PartPose.offsetAndRotation(-5.2f, 12f, 1f, 0f, 0f, 0.1745f));
        PartDefinition p_train = p_body.addOrReplaceChild("train", CubeListBuilder.create()
                .texOffs(180, 32).addBox(-4f, 0f, 0.4f, 8f, 11f, 1f)
                .texOffs(36, 108).addBox(-2.5f, 11f, 0.6f, 5f, 2f, 1f)
                .texOffs(216, 78).addBox(-5f, 0f, 1f, 1f, 6f, 1f)
                .texOffs(220, 78).addBox(4f, 0f, 1f, 1f, 6f, 1f),
                PartPose.offsetAndRotation(0f, 12f, 3.6f, 0.1396f, 0f, 0f));
        PartDefinition p_chain_l = p_body.addOrReplaceChild("chain_l", CubeListBuilder.create()
                .texOffs(188, 112).addBox(-0.2f, 8f, -0.6f, 1f, 1f, 1f)
                .texOffs(192, 112).addBox(-0.2f, 6.4f, -0.1f, 1f, 1f, 1f)
                .texOffs(196, 112).addBox(-0.2f, 4.8f, -0.6f, 1f, 1f, 1f)
                .texOffs(200, 112).addBox(-0.2f, 3.2f, -0.1f, 1f, 1f, 1f)
                .texOffs(204, 112).addBox(-0.2f, 1.6f, -0.6f, 1f, 1f, 1f)
                .texOffs(208, 112).addBox(-0.2f, 0f, -0.1f, 1f, 1f, 1f),
                PartPose.offsetAndRotation(6.6f, 12f, -1.5f, 0f, 0f, -0.1396f));
        PartDefinition p_chain_r = p_body.addOrReplaceChild("chain_r", CubeListBuilder.create()
                .texOffs(212, 112).addBox(-0.6f, 8f, -0.6f, 1f, 1f, 1f)
                .texOffs(216, 112).addBox(-0.6f, 6.4f, -0.1f, 1f, 1f, 1f)
                .texOffs(220, 112).addBox(-0.6f, 4.8f, -0.6f, 1f, 1f, 1f)
                .texOffs(224, 112).addBox(-0.6f, 3.2f, -0.1f, 1f, 1f, 1f)
                .texOffs(228, 112).addBox(-0.6f, 1.6f, -0.6f, 1f, 1f, 1f)
                .texOffs(232, 112).addBox(-0.6f, 0f, -0.1f, 1f, 1f, 1f),
                PartPose.offsetAndRotation(-6.6f, 12f, -1.5f, 0f, 0f, 0.1396f));
        PartDefinition p_kneep_l = p_leg_l.addOrReplaceChild("kneep_l", CubeListBuilder.create()
                .texOffs(244, 103).addBox(-1.6f, -1.5f, -1.2f, 3f, 3f, 1f, new CubeDeformation(0.2f))
                .texOffs(236, 112).addBox(-0.9f, -2.5f, -1.2f, 2f, 1f, 1f),
                PartPose.offsetAndRotation(0f, 6f, -2f, 0f, 0f, 0f));
        PartDefinition p_kneep_r = p_leg_r.addOrReplaceChild("kneep_r", CubeListBuilder.create()
                .texOffs(0, 108).addBox(-1.8f, -1.5f, -1.2f, 3f, 3f, 1f, new CubeDeformation(0.2f))
                .texOffs(242, 112).addBox(-1.1f, -2.5f, -1.2f, 2f, 1f, 1f),
                PartPose.offsetAndRotation(0f, 6f, -2f, 0f, 0f, 0f));
        PartDefinition p_hands = p_body.addOrReplaceChild("hands", CubeListBuilder.create()
                .texOffs(0, 103).addBox(-2f, -3f, -1.4f, 4f, 4f, 1f, new CubeDeformation(0.2f))
                .texOffs(8, 108).addBox(-3f, -2.5f, -1f, 1f, 3f, 1f)
                .texOffs(12, 108).addBox(2f, -2.5f, -1f, 1f, 3f, 1f),
                PartPose.offsetAndRotation(0f, 6f, -3f, 0f, 0f, 0f));
        PartDefinition p_collar_hi = p_body.addOrReplaceChild("collar_hi", CubeListBuilder.create()
                .texOffs(66, 59).addBox(-5f, -4f, -3f, 1f, 4f, 6f)
                .texOffs(80, 59).addBox(4f, -4f, -3f, 1f, 4f, 6f)
                .texOffs(64, 92).addBox(-4f, -5f, 2.5f, 8f, 5f, 1f),
                PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p_strand_l = p_head.addOrReplaceChild("strand_l", CubeListBuilder.create()
                .texOffs(188, 69).addBox(-0.5f, 2f, -1f, 2f, 6f, 2f)
                .texOffs(16, 108).addBox(-0.3f, 8f, -1f, 1f, 3f, 1f),
                PartPose.offsetAndRotation(5.5f, -4f, -1f, 0f, 0f, -0.0698f));
        PartDefinition p_strand_r = p_head.addOrReplaceChild("strand_r", CubeListBuilder.create()
                .texOffs(196, 69).addBox(-1f, 2f, -1f, 2f, 6f, 2f)
                .texOffs(20, 108).addBox(-0.7f, 8f, -1f, 1f, 3f, 1f),
                PartPose.offsetAndRotation(-5.5f, -4f, -1f, 0f, 0f, 0.0698f));
        PartDefinition p_pl0_l = p_arm_l.addOrReplaceChild("pl0_l", CubeListBuilder.create()
                .texOffs(224, 78).addBox(-0.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(4f, -2.5f, -3f, -0.4363f, 0f, -1.3963f));
        PartDefinition p_pl0_r = p_arm_r.addOrReplaceChild("pl0_r", CubeListBuilder.create()
                .texOffs(232, 78).addBox(-1.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(-4f, -2.5f, -3f, -0.4363f, 0f, 1.3963f));
        PartDefinition p_pl1_l = p_arm_l.addOrReplaceChild("pl1_l", CubeListBuilder.create()
                .texOffs(240, 78).addBox(-0.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(4f, -2.5f, 3f, 0.4363f, 0f, -1.3963f));
        PartDefinition p_pl1_r = p_arm_r.addOrReplaceChild("pl1_r", CubeListBuilder.create()
                .texOffs(248, 78).addBox(-1.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(-4f, -2.5f, 3f, 0.4363f, 0f, 1.3963f));
        PartDefinition p_pl2_l = p_arm_l.addOrReplaceChild("pl2_l", CubeListBuilder.create()
                .texOffs(204, 69).addBox(-0.5f, -6f, -1f, 2f, 6f, 2f),
                PartPose.offsetAndRotation(4f, -4.5f, 0f, 0f, 0f, -1.0472f));
        PartDefinition p_pl2_r = p_arm_r.addOrReplaceChild("pl2_r", CubeListBuilder.create()
                .texOffs(212, 69).addBox(-1.5f, -6f, -1f, 2f, 6f, 2f),
                PartPose.offsetAndRotation(-4f, -4.5f, 0f, 0f, 0f, 1.0472f));
        PartDefinition p_pl3_l = p_arm_l.addOrReplaceChild("pl3_l", CubeListBuilder.create()
                .texOffs(0, 85).addBox(-0.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(4f, -0.5f, -3f, -0.3491f, 0f, -1.8326f));
        PartDefinition p_pl3_r = p_arm_r.addOrReplaceChild("pl3_r", CubeListBuilder.create()
                .texOffs(8, 85).addBox(-1.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(-4f, -0.5f, -3f, -0.3491f, 0f, 1.8326f));
        PartDefinition p_pl4_l = p_arm_l.addOrReplaceChild("pl4_l", CubeListBuilder.create()
                .texOffs(16, 85).addBox(-0.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(4f, -0.5f, 3f, 0.3491f, 0f, -1.8326f));
        PartDefinition p_pl4_r = p_arm_r.addOrReplaceChild("pl4_r", CubeListBuilder.create()
                .texOffs(24, 85).addBox(-1.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(-4f, -0.5f, 3f, 0.3491f, 0f, 1.8326f));
        PartDefinition p_pl5_l = p_arm_l.addOrReplaceChild("pl5_l", CubeListBuilder.create()
                .texOffs(32, 85).addBox(-0.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(4f, 0.5f, 0f, 0f, 0f, -2.1817f));
        PartDefinition p_pl5_r = p_arm_r.addOrReplaceChild("pl5_r", CubeListBuilder.create()
                .texOffs(40, 85).addBox(-1.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(-4f, 0.5f, 0f, 0f, 0f, 2.1817f));
        PartDefinition p_pl6_l = p_arm_l.addOrReplaceChild("pl6_l", CubeListBuilder.create()
                .texOffs(48, 85).addBox(-0.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(4f, -6f, -2f, -0.2618f, 0f, -0.3491f));
        PartDefinition p_pl6_r = p_arm_r.addOrReplaceChild("pl6_r", CubeListBuilder.create()
                .texOffs(56, 85).addBox(-1.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(-4f, -6f, -2f, -0.2618f, 0f, 0.3491f));
        PartDefinition p_pl7_l = p_arm_l.addOrReplaceChild("pl7_l", CubeListBuilder.create()
                .texOffs(64, 85).addBox(-0.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(4f, -6f, 2f, 0.2618f, 0f, -0.3491f));
        PartDefinition p_pl7_r = p_arm_r.addOrReplaceChild("pl7_r", CubeListBuilder.create()
                .texOffs(72, 85).addBox(-1.5f, -5f, -1f, 2f, 5f, 2f),
                PartPose.offsetAndRotation(-4f, -6f, 2f, 0.2618f, 0f, 0.3491f));
        PartDefinition p_pl8_l = p_arm_l.addOrReplaceChild("pl8_l", CubeListBuilder.create()
                .texOffs(10, 103).addBox(-0.5f, -4f, -0.5f, 2f, 4f, 1f),
                PartPose.offsetAndRotation(4f, -1f, -4f, -0.6109f, 0f, -1.2217f));
        PartDefinition p_pl8_r = p_arm_r.addOrReplaceChild("pl8_r", CubeListBuilder.create()
                .texOffs(16, 103).addBox(-1f, -4f, -0.5f, 2f, 4f, 1f),
                PartPose.offsetAndRotation(-4f, -1f, -4f, -0.6109f, 0f, 1.2217f));
        PartDefinition p_pl9_l = p_arm_l.addOrReplaceChild("pl9_l", CubeListBuilder.create()
                .texOffs(22, 103).addBox(-0.5f, -4f, -0.5f, 2f, 4f, 1f),
                PartPose.offsetAndRotation(4f, -1f, 4f, 0.6109f, 0f, -1.2217f));
        PartDefinition p_pl9_r = p_arm_r.addOrReplaceChild("pl9_r", CubeListBuilder.create()
                .texOffs(28, 103).addBox(-1f, -4f, -0.5f, 2f, 4f, 1f),
                PartPose.offsetAndRotation(-4f, -1f, 4f, 0.6109f, 0f, 1.2217f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static final float ARM_OUT = 0.1396f; // 8 degrés : les bras s'écartent un peu du corps

    @Override
    public void setupAnim(AvatarRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float rad = (float) Math.PI / 180f;
        head.yRot = state.yRot * rad;
        head.xRot = state.xRot * rad;
        hairBack.xRot = 0.06f + (float) Math.sin(t * 0.07f) * 0.05f;

        boolean air = ClientFlightState.isAirborne(state.id);
        float pos = state.walkAnimationPos;
        float spd = Math.min(1.0f, state.walkAnimationSpeed);
        float swing = (float) Math.cos(pos * 0.6662f) * spd;
        legR.xRot = swing * 1.4f;
        legL.xRot = -swing * 1.4f;
        armR.xRot = -swing;
        armL.xRot = swing;
        armR.yRot = 0.0f;
        armL.yRot = 0.0f;
        armR.zRot = ARM_OUT;
        armL.zRot = -ARM_OUT;

        // Ailes : repliées en V dans le dos au sol, déployées et battantes en vol.
        float yaw = air ? 0.2f : 0.87f;
        float lift = air ? (float) Math.sin(t * 0.45f) * 0.55f : -0.7f + (float) Math.sin(t * 0.08f) * 0.04f;
        wingL.yRot = -yaw;
        wingR.yRot = yaw;
        wingL.zRot = lift;
        wingR.zRot = -lift;

        // Queue : ondulation en chaîne.
        float sway = (float) Math.sin(t * 0.1f) * 0.16f;
        tail1.yRot = sway * 0.6f;
        tail2.yRot = sway;
        tail3.yRot = sway * 1.2f;
        tail4.yRot = sway * 1.4f;
        tail5.yRot = sway * 1.6f;
        applyCast(state.id);
    }

    /** Pose de lancement des bras selon le pouvoir (animation visible par tous les joueurs proches). */
    private void applyCast(int entityId) {
        int power = ClientCastState.powerOf(entityId);
        if (power == 0) return;
        float k = (float) Math.sin(Math.PI * ClientCastState.progress(entityId));
        float t = ClientCastState.progress(entityId);
        switch (power) {
            case 3, 4, 7 -> {
                armR.xRot = -1.55f * k;
                armL.xRot = -1.55f * k;
            }
            case 5 -> {
                armR.zRot = ARM_OUT + 1.3f * k;
                armL.zRot = -ARM_OUT - 1.3f * k;
                wingL.yRot -= 0.5f * k;
                wingR.yRot += 0.5f * k;
            }
            case 14 -> {
                armR.xRot = -2.2f * k;
                armL.xRot = -2.2f * k;
                armR.zRot = ARM_OUT + 0.9f * k;
                armL.zRot = -ARM_OUT - 0.9f * k;
            }
            case 8 -> {
                armR.xRot = -2.7f * k;
                armL.xRot = -2.7f * k;
                armR.zRot = ARM_OUT + 0.5f * k;
                armL.zRot = -ARM_OUT - 0.5f * k;
            }
            case 13 -> {
                armR.xRot = -0.4f - 1.6f * k;
                armR.zRot = ARM_OUT + 0.9f * k;
            }
            case 10, 12 -> {
                armR.xRot = -2.5f * k;
                armL.xRot = -2.5f * k;
                armR.zRot = ARM_OUT + 0.3f * k;
                armL.zRot = -ARM_OUT - 0.3f * k;
            }
            case 6, 9 -> {
                armR.xRot = -2.2f + 2.4f * t;
                armR.zRot = ARM_OUT + 0.5f * k;
            }
            case 1 -> {
                armR.xRot = -0.9f * k;
                armL.xRot = -0.9f * k;
                armR.yRot = -0.7f * k;
                armL.yRot = 0.7f * k;
            }
            default -> { }
        }
    }
}
