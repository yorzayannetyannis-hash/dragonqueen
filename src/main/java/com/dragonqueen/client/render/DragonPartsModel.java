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
 * Parties « dragon » ajoutées au joueur : cornes, queue, ailes, couronne, cape.
 * Il y a un modèle par stade (1 à 5) : chaque stade ne contient que ses propres pièces,
 * ce qui évite de partager un état entre joueurs pendant le rendu.
 */
public class DragonPartsModel extends EntityModel<AvatarRenderState> {
    public static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("dragonqueen", "textures/entity/dragon_parts.png");

    public static ModelLayerLocation layer(int stage) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath("dragonqueen", "dragon_parts_" + stage), "main");
    }

    private final int stage;
    private final ModelPart head;
    private final ModelPart wingL;
    private final ModelPart wingR;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart cape;
    private final ModelPart hair;
    private final ModelPart armR;
    private final ModelPart armL;
    private final ModelPart legR;
    private final ModelPart legL;

    public DragonPartsModel(ModelPart root, int stage) {
        super(root);
        this.stage = stage;
        this.head = root.getChild("head");
        this.wingL = stage >= 3 ? root.getChild("wing_l") : null;
        this.wingR = stage >= 3 ? root.getChild("wing_r") : null;
        this.tail1 = stage >= 2 ? root.getChild("tail1") : null;
        this.tail2 = stage >= 2 ? root.getChild("tail2") : null;
        this.cape = stage >= 5 ? root.getChild("cape") : null;
        this.hair = stage >= 5 ? root.getChild("hair") : null;
        this.armR = stage >= 5 ? root.getChild("arm_r") : null;
        this.armL = stage >= 5 ? root.getChild("arm_l") : null;
        this.legR = stage >= 5 ? root.getChild("leg_r") : null;
        this.legL = stage >= 5 ? root.getChild("leg_l") : null;
    }

    public static LayerDefinition createLayer(int stage) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Tête : cornes (+ couronne au stade 5). Le pivot est le sommet du cou, comme la tête du joueur.
        int hornH = stage >= 4 ? 5 : (stage >= 2 ? 4 : 2);
        CubeListBuilder headCubes = CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0f, -8.0f - hornH, -1.0f, 1.0f, hornH, 1.0f)
                .addBox(3.0f, -8.0f - hornH, -1.0f, 1.0f, hornH, 1.0f);
        if (stage >= 4) {
            headCubes.addBox(-5.0f, -10.0f, 0.0f, 1.0f, 3.0f, 1.0f)
                    .addBox(4.0f, -10.0f, 0.0f, 1.0f, 3.0f, 1.0f);
        }
        if (stage >= 5) {
            // Visage : boîte légèrement plus grande que la tête pour cacher entièrement le skin de base.
            headCubes.texOffs(64, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, new CubeDeformation(0.6f));
            // Couronne de hautes pointes noires (comme sur la référence), gemme violette au centre.
            headCubes.texOffs(0, 0)
                    .addBox(-0.5f, -17.0f, -3.0f, 1.0f, 9.0f, 1.0f)
                    .addBox(-2.5f, -15.0f, -3.0f, 1.0f, 7.0f, 1.0f)
                    .addBox(1.5f, -15.0f, -3.0f, 1.0f, 7.0f, 1.0f)
                    .addBox(-4.0f, -12.0f, -3.0f, 1.0f, 4.0f, 1.0f)
                    .addBox(3.0f, -12.0f, -3.0f, 1.0f, 4.0f, 1.0f)
                    .texOffs(32, 0)
                    .addBox(-4.8f, -9.0f, -4.9f, 9.6f, 1.0f, 1.0f)
                    .texOffs(0, 56)
                    .addBox(-0.8f, -10.2f, -4.8f, 1.6f, 2.4f, 1.0f)
                    // Petites ailes de chauve-souris sur les côtés de la tête.
                    .texOffs(0, 0)
                    .addBox(4.0f, -8.0f, 0.0f, 4.0f, 1.0f, 3.0f)
                    .addBox(7.0f, -9.0f, 1.0f, 2.0f, 1.0f, 2.0f)
                    .addBox(-8.0f, -8.0f, 0.0f, 4.0f, 1.0f, 3.0f)
                    .addBox(-9.0f, -9.0f, 1.0f, 2.0f, 1.0f, 2.0f)
                    // Oreilles pointues.
                    .texOffs(11, 56)
                    .addBox(4.0f, -4.5f, -0.5f, 3.0f, 1.0f, 1.0f)
                    .addBox(-7.0f, -4.5f, -0.5f, 3.0f, 1.0f, 1.0f)
                    // Cheveux : frange épaisse, mèches latérales et longues mèches qui encadrent le visage.
                    .texOffs(22, 50)
                    .addBox(-4.8f, -9.0f, -4.9f, 9.6f, 2.6f, 1.5f)
                    .addBox(-5.4f, -8.6f, -4.6f, 1.7f, 8.0f, 2.2f)
                    .addBox(3.7f, -8.6f, -4.6f, 1.7f, 8.0f, 2.2f)
                    .addBox(-5.6f, -6.5f, -2.2f, 1.6f, 13.0f, 3.6f)
                    .addBox(4.0f, -6.5f, -2.2f, 1.6f, 13.0f, 3.6f)
                    .addBox(-5.0f, -8.0f, 3.6f, 10.0f, 11.0f, 1.8f)
                    // Cercle d'armure noir et cornes recourbées vers l'arrière.
                    .texOffs(0, 64)
                    .addBox(-5.1f, -9.3f, -5.1f, 10.2f, 1.4f, 10.2f)
                    .texOffs(0, 0)
                    .addBox(2.6f, -11.0f, 1.0f, 1.5f, 1.5f, 5.0f)
                    .addBox(2.8f, -10.0f, 5.5f, 1.2f, 1.2f, 4.0f)
                    .addBox(-4.1f, -11.0f, 1.0f, 1.5f, 1.5f, 5.0f)
                    .addBox(-4.0f, -10.0f, 5.5f, 1.2f, 1.2f, 4.0f)
;
        }
        root.addOrReplaceChild("head", headCubes, PartPose.ZERO);

        if (stage >= 2) {
            int len = stage >= 4 ? 8 : 6;
            root.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 0)
                    .addBox(-1.5f, 0.0f, 0.0f, 3.0f, 3.0f, len), PartPose.offset(0.0f, 9.0f, 2.0f));
            root.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(0, 0)
                    .addBox(-1.0f, 0.0f, 0.0f, 2.0f, 2.0f, len), PartPose.offset(0.0f, 9.5f, 2.0f + len));
        }

        if (stage >= 3) {
            wing(root, "wing_r", 1, stage);
            wing(root, "wing_l", -1, stage);
        }

        if (stage >= 5) {
            // Corps complet : recouvre le skin de base (tronc, bras, jambes), animé par la marche.
            CubeDeformation def = new CubeDeformation(0.6f);
            PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(64, 16)
                    .addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, def), PartPose.ZERO);
            PartDefinition armRDef = root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(96, 16)
                    .addBox(-3.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, def), PartPose.offset(-5.0f, 2.0f, 0.0f));
            PartDefinition armLDef = root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(96, 32)
                    .addBox(-1.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, def), PartPose.offset(5.0f, 2.0f, 0.0f));
            PartDefinition legRDef = root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(64, 32)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, def), PartPose.offset(-1.9f, 12.0f, 0.0f));
            PartDefinition legLDef = root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(80, 32)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, def), PartPose.offset(1.9f, 12.0f, 0.0f));
            // Volume : armure détaillée accrochée au tronc, aux bras et aux jambes.
            torsoArmor(torso);
            pauldron(torso, -1);
            pauldron(torso, 1);
            gauntlet(armRDef, -1.0f);
            gauntlet(armLDef, 1.0f);
            boot(legRDef);
            boot(legLDef);
            backSword(torso);
        }

        if (stage >= 5) {
            root.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(0, 36)
                    .addBox(-5.0f, 0.0f, 0.0f, 10.0f, 18.0f, 1.0f), PartPose.offset(0.0f, 0.5f, 2.3f));
            // Longs cheveux, séparés de la tête pour onduler seuls.
            root.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(22, 50)
                    .addBox(-4.5f, 0.0f, 0.0f, 9.0f, 12.0f, 1.0f), PartPose.offset(0.0f, -7.0f, 4.0f));
        }
        return LayerDefinition.create(mesh, 128, 192);
    }

    // ------------------------------------------------------------------ armure du stade 5

    /** Position x d'une boîte du côté `side` (+1 gauche, -1 droite) : lo = distance au centre, w = largeur. */
    private static float bx(int side, float lo, float w) {
        return side > 0 ? lo : -(lo + w);
    }

    /** Aile : bandes de membrane en escalier (silhouette de chauve-souris), os principal, doigts et griffe. */
    private static void wing(PartDefinition root, String name, int side, int stage) {
        int span = stage >= 5 ? 26 : (stage >= 4 ? 19 : 10);
        int h = stage >= 5 ? 24 : (stage >= 4 ? 16 : 9);
        float h1 = h * 0.30f, h2 = h * 0.35f, h3 = h * 0.35f;
        CubeListBuilder b = CubeListBuilder.create().texOffs(0, 16)
                .addBox(bx(side, 0.0f, span), -2.0f, 0.0f, span, h1, 1.0f)
                .addBox(bx(side, 0.0f, span * 0.78f), -2.0f + h1, 0.0f, span * 0.78f, h2, 1.0f)
                .addBox(bx(side, 0.0f, span * 0.50f), -2.0f + h1 + h2, 0.0f, span * 0.50f, h3, 1.0f);
        if (stage >= 4) {
            // Os principal épais le long du bord supérieur + griffe au bout.
            b.texOffs(64, 96)
                    .addBox(bx(side, 0.0f, span + 2.0f), -2.8f, -0.8f, span + 2.0f, 2.2f, 2.6f)
                    .addBox(bx(side, span + 1.0f, 3.0f), -3.6f, -0.4f, 3.0f, 1.6f, 1.8f);
        }
        PartDefinition wing = root.addOrReplaceChild(name, b,
                PartPose.offset(side * 1.5f, 1.0f, 2.5f));
        if (stage >= 5) {
            // Doigts : longs os qui s'écartent en éventail sous l'os principal.
            float[] len = {span * 0.92f, span * 0.80f, span * 0.62f};
            float[] ang = {0.30f, 0.62f, 0.95f};
            for (int i = 0; i < 3; i++) {
                wing.addOrReplaceChild(name + "_f" + i, CubeListBuilder.create().texOffs(64, 96)
                                .addBox(bx(side, 0.0f, len[i]), -0.6f, -0.4f, len[i], 1.3f, 1.8f)
                                .addBox(bx(side, len[i] - 0.5f, 2.2f), -0.3f, -0.2f, 2.2f, 0.9f, 1.4f),
                        PartPose.offsetAndRotation(side * 2.0f, -1.0f, 0.0f, 0.0f, 0.0f, side * ang[i]));
            }
        }
    }

    /** Cuirasse, bretelles croisées, col à pointes, ceinture dorée, jupe de plaques et pans de tissu violet. */
    private static void torsoArmor(PartDefinition torso) {
        torso.addOrReplaceChild("cuirass", CubeListBuilder.create().texOffs(0, 64)
                .addBox(-4.4f, 0.2f, -3.0f, 8.8f, 3.4f, 1.0f)
                .addBox(-4.1f, 3.6f, -2.9f, 8.2f, 4.0f, 0.8f)
                .addBox(-4.6f, -1.6f, -2.8f, 9.2f, 1.8f, 5.6f)
                .addBox(-4.6f, -3.2f, 2.0f, 2.0f, 3.0f, 1.2f)
                .addBox(2.6f, -3.2f, 2.0f, 2.0f, 3.0f, 1.2f), PartPose.ZERO);
        for (int i = 0; i < 2; i++) {
            float sign = i == 0 ? 1 : -1;
            torso.addOrReplaceChild("strap" + i, CubeListBuilder.create().texOffs(0, 64)
                    .addBox(-0.9f, -5.0f, -0.5f, 1.8f, 10.0f, 1.2f),
                    PartPose.offsetAndRotation(0.0f, 5.6f, -3.1f, 0.0f, 0.0f, sign * 0.85f));
        }
        torso.addOrReplaceChild("core", CubeListBuilder.create().texOffs(96, 128)
                .addBox(-1.1f, 3.4f, -3.9f, 2.2f, 2.6f, 1.2f), PartPose.ZERO);
        torso.addOrReplaceChild("belt", CubeListBuilder.create().texOffs(64, 128)
                .addBox(-4.4f, 9.6f, -2.6f, 8.8f, 1.5f, 5.2f, new CubeDeformation(0.7f)), PartPose.ZERO);
        // Jupe : plaques pointues devant, derrière et sur les côtés, pans de tissu violet au centre.
        float[] xs = {-3.2f, 0.0f, 3.2f};
        for (int i = 0; i < 3; i++) {
            float len = i == 1 ? 12.0f : 10.0f;
            torso.addOrReplaceChild("tf" + i, CubeListBuilder.create().texOffs(0, 64)
                    .addBox(-1.5f, 0.0f, -0.5f, 3.0f, len, 1.0f)
                    .addBox(-0.9f, len, -0.5f, 1.8f, 4.0f, 1.0f),
                    PartPose.offsetAndRotation(xs[i], 11.0f, -3.4f, -0.22f, 0.0f, 0.0f));
            torso.addOrReplaceChild("tb" + i, CubeListBuilder.create().texOffs(0, 64)
                    .addBox(-1.5f, 0.0f, -0.5f, 3.0f, len + 2.0f, 1.0f)
                    .addBox(-0.9f, len + 2.0f, -0.5f, 1.8f, 4.0f, 1.0f),
                    PartPose.offsetAndRotation(xs[i], 11.0f, 3.4f, 0.22f, 0.0f, 0.0f));
        }
        for (int side = -1; side <= 1; side += 2) {
            torso.addOrReplaceChild("ts" + side, CubeListBuilder.create().texOffs(0, 64)
                    .addBox(-0.5f, 0.0f, -2.4f, 1.0f, 11.0f, 4.8f)
                    .addBox(-0.5f, 11.0f, -1.2f, 1.0f, 4.0f, 2.4f),
                    PartPose.offsetAndRotation(side * 4.9f, 11.0f, 0.0f, 0.0f, 0.0f, side * -0.20f));
            // Pans de tissu violet qui flottent de chaque côté.
            torso.addOrReplaceChild("cl" + side, CubeListBuilder.create().texOffs(64, 64)
                    .addBox(-2.2f, 0.0f, -0.4f, 4.4f, 19.0f, 0.8f),
                    PartPose.offsetAndRotation(side * 2.6f, 11.0f, -3.9f, -0.12f, 0.0f, side * -0.10f));
            torso.addOrReplaceChild("cb" + side, CubeListBuilder.create().texOffs(64, 64)
                    .addBox(-2.6f, 0.0f, -0.4f, 5.2f, 21.0f, 0.8f),
                    PartPose.offsetAndRotation(side * 2.2f, 11.0f, 3.9f, 0.14f, 0.0f, side * -0.08f));
        }
    }

    /** Épaulière à trois étages + pointes (haut, avant, arrière). side : +1 gauche, -1 droite. */
    private static void pauldron(PartDefinition torso, int side) {
        String n = "pauld" + side;
        torso.addOrReplaceChild(n, CubeListBuilder.create().texOffs(0, 64)
                .addBox(bx(side, 3.6f, 6.2f), -3.6f, -3.9f, 6.2f, 2.6f, 7.8f)
                .addBox(bx(side, 4.4f, 5.0f), -5.6f, -3.2f, 5.0f, 2.2f, 6.4f)
                .addBox(bx(side, 5.2f, 3.8f), -7.2f, -2.5f, 3.8f, 1.8f, 5.0f), PartPose.ZERO);
        torso.addOrReplaceChild(n + "u", CubeListBuilder.create().texOffs(64, 96)
                .addBox(-0.9f, -10.0f, -0.9f, 1.8f, 10.0f, 1.8f),
                PartPose.offsetAndRotation(side * 7.0f, -6.0f, 0.0f, 0.0f, 0.0f, side * 0.28f));
        torso.addOrReplaceChild(n + "f", CubeListBuilder.create().texOffs(64, 96)
                .addBox(-0.7f, -7.0f, -0.7f, 1.4f, 7.0f, 1.4f),
                PartPose.offsetAndRotation(side * 7.2f, -3.4f, -4.0f, -0.65f, 0.0f, side * 0.30f));
        torso.addOrReplaceChild(n + "b", CubeListBuilder.create().texOffs(64, 96)
                .addBox(-0.7f, -7.0f, -0.7f, 1.4f, 7.0f, 1.4f),
                PartPose.offsetAndRotation(side * 7.2f, -3.4f, 4.0f, 0.65f, 0.0f, side * 0.30f));
        torso.addOrReplaceChild(n + "s", CubeListBuilder.create().texOffs(64, 96)
                .addBox(-0.7f, -5.0f, -0.7f, 1.4f, 5.0f, 1.4f),
                PartPose.offsetAndRotation(side * 10.0f, -2.8f, 0.0f, 0.0f, 0.0f, side * 1.0f));
    }

    /** Gantelet : manchon de plaques, bague, trois pointes dans le dos de l'avant-bras et griffes aux doigts. */
    private static void gauntlet(PartDefinition arm, float cx) {
        arm.addOrReplaceChild("gaunt", CubeListBuilder.create().texOffs(0, 64)
                .addBox(cx - 2.0f, 4.5f, -2.0f, 4.0f, 5.5f, 4.0f, new CubeDeformation(1.25f))
                .addBox(cx - 2.0f, 3.2f, -2.0f, 4.0f, 1.4f, 4.0f, new CubeDeformation(1.7f))
                .addBox(cx - 2.0f, -2.0f, -2.0f, 4.0f, 2.2f, 4.0f, new CubeDeformation(1.1f)), PartPose.ZERO);
        for (int i = 0; i < 3; i++) {
            arm.addOrReplaceChild("gs" + i, CubeListBuilder.create().texOffs(64, 96)
                    .addBox(-0.6f, 0.0f, -0.6f, 1.2f, 7.0f - i, 1.2f),
                    PartPose.offsetAndRotation(cx + (i - 1) * 1.5f, 4.8f + i * 1.3f, 3.5f, 0.8f, 0.0f, 0.0f));
        }
        for (int i = 0; i < 3; i++) {
            arm.addOrReplaceChild("gc" + i, CubeListBuilder.create().texOffs(64, 96)
                    .addBox(-0.4f, 0.0f, -0.4f, 0.8f, 3.2f, 0.8f),
                    PartPose.offsetAndRotation(cx + (i - 1) * 1.3f, 10.8f, -2.9f, -0.5f, 0.0f, 0.0f));
        }
    }

    /** Botte haute : cuissarde sombre, grande jambière, semelle, pointe de pied, pointe de genou et de talon. */
    private static void boot(PartDefinition leg) {
        leg.addOrReplaceChild("boot", CubeListBuilder.create().texOffs(64, 32)
                .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 5.5f, 4.0f, new CubeDeformation(1.0f))
                .texOffs(0, 64)
                .addBox(-2.0f, 5.0f, -2.0f, 4.0f, 7.0f, 4.0f, new CubeDeformation(1.25f))
                .addBox(-2.0f, 10.6f, -2.0f, 4.0f, 1.4f, 4.0f, new CubeDeformation(1.7f))
                .addBox(-1.8f, 10.2f, -5.6f, 3.6f, 1.8f, 3.2f), PartPose.ZERO);
        leg.addOrReplaceChild("knee", CubeListBuilder.create().texOffs(64, 96)
                .addBox(-0.8f, -0.8f, -3.0f, 1.6f, 1.6f, 4.2f),
                PartPose.offsetAndRotation(0.0f, 5.2f, -3.2f, 0.35f, 0.0f, 0.0f));
        leg.addOrReplaceChild("heel", CubeListBuilder.create().texOffs(64, 96)
                .addBox(-0.6f, 0.0f, -0.6f, 1.2f, 4.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 10.0f, 3.2f, 0.7f, 0.0f, 0.0f));
        leg.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(64, 96)
                .addBox(-0.5f, 0.0f, -1.0f, 1.0f, 5.0f, 2.0f),
                PartPose.offsetAndRotation(3.2f, 6.0f, 0.0f, 0.0f, 0.0f, -0.25f));
        leg.addOrReplaceChild("fin2", CubeListBuilder.create().texOffs(64, 96)
                .addBox(-0.5f, 0.0f, -1.0f, 1.0f, 5.0f, 2.0f),
                PartPose.offsetAndRotation(-3.2f, 6.0f, 0.0f, 0.0f, 0.0f, 0.25f));
    }

    /** Immense épée noire de la Reine, portée en diagonale dans le dos (comme sur les références). */
    private static void backSword(PartDefinition torso) {
        torso.addOrReplaceChild("backsword", CubeListBuilder.create().texOffs(0, 128)
                .addBox(-1.7f, -8.0f, -0.6f, 3.4f, 18.0f, 1.2f)
                .addBox(-1.4f, 10.0f, -0.6f, 2.8f, 14.0f, 1.2f)
                .addBox(-0.8f, 24.0f, -0.5f, 1.6f, 6.0f, 1.0f)
                .addBox(-0.6f, 30.0f, -0.4f, 1.2f, 3.0f, 0.8f)
                .texOffs(64, 128)
                .addBox(-4.4f, -9.8f, -1.3f, 8.8f, 1.8f, 2.6f)
                .addBox(-6.0f, -12.0f, -0.9f, 2.0f, 3.2f, 1.8f)
                .addBox(4.0f, -12.0f, -0.9f, 2.0f, 3.2f, 1.8f)
                .addBox(-1.4f, -20.0f, -1.4f, 2.8f, 2.4f, 2.8f)
                .texOffs(64, 96)
                .addBox(-0.8f, -18.0f, -0.8f, 1.6f, 8.2f, 1.6f)
                .texOffs(96, 128)
                .addBox(-0.7f, -9.6f, 1.2f, 1.4f, 1.4f, 0.5f),
                PartPose.offsetAndRotation(1.0f, 3.0f, 4.6f, 0.0f, 0.0f, 0.62f));
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        head.yRot = state.yRot * ((float) Math.PI / 180f);
        head.xRot = state.xRot * ((float) Math.PI / 180f);
        if (tail1 != null) {
            float sway = (float) Math.sin(t * 0.12f) * 0.18f;
            tail1.yRot = sway;
            tail1.xRot = 0.35f;
            tail2.yRot = sway * 1.6f;
            tail2.xRot = 0.15f;
            // La seconde partie suit la première.
            tail2.x = (float) Math.sin(sway) * 6.0f;
        }
        if (wingR != null) {
            boolean air = ClientFlightState.isAirborne(state.id);
            float flap = air ? 0.35f + (float) Math.sin(t * 0.45f) * 0.55f
                    : 0.55f + (float) Math.sin(t * 0.10f) * 0.22f;
            wingR.yRot = flap;
            wingL.yRot = -flap;
            wingR.zRot = 0.15f;
            wingL.zRot = -0.15f;
        }
        if (armR != null) {
            // Balancement de marche + coup porté (même formules que le joueur de base).
            float pos = state.walkAnimationPos;
            float spd = Math.min(1.0f, state.walkAnimationSpeed);
            float swing = (float) Math.cos(pos * 0.6662f) * spd;
            legR.xRot = swing * 1.4f;
            legL.xRot = -swing * 1.4f;
            armR.xRot = -swing * 1.0f;
            armL.xRot = swing * 1.0f;
            armR.zRot = 0.08f;
            armL.zRot = -0.08f;
            applyCast(state.id);
        }
        if (cape != null) {
            cape.xRot = 0.12f + (float) Math.sin(t * 0.08f) * 0.05f;
            hair.xRot = 0.08f + (float) Math.sin(t * 0.07f + 1.0f) * 0.06f;
        }
    }

    /** Pose de lancement des bras selon le pouvoir (animation visible par tous les joueurs proches). */
    private void applyCast(int entityId) {
        int power = ClientCastState.powerOf(entityId);
        if (power == 0) return;
        float k = (float) Math.sin(Math.PI * ClientCastState.progress(entityId));
        float t = ClientCastState.progress(entityId);
        switch (power) {
            case 3, 4, 7 -> {            // souffle, flammes, explosion : bras tendus devant
                armR.xRot = -1.55f * k;
                armL.xRot = -1.55f * k;
            }
            case 5 -> {                  // rugissement : bras écartés, ailes grandes ouvertes
                armR.zRot = 1.3f * k;
                armL.zRot = -1.3f * k;
                if (wingR != null) {
                    wingR.yRot += 0.6f * k;
                    wingL.yRot -= 0.6f * k;
                }
            }
            case 14 -> {                 // invocation : bras levés, paumes vers le ciel
                armR.xRot = -2.2f * k;
                armL.xRot = -2.2f * k;
                armR.zRot = 0.9f * k;
                armL.zRot = -0.9f * k;
            }
            case 8 -> {                  // aura : bras levés
                armR.xRot = -2.7f * k;
                armL.xRot = -2.7f * k;
                armR.zRot = 0.5f * k;
                armL.zRot = -0.5f * k;
            }
            case 13 -> {                 // dégainer / ranger : main qui part en arrière puis revient
                armR.xRot = -0.4f - 1.6f * k;
                armR.zRot = 0.9f * k;
            }
            case 10, 12 -> {             // lame chargée / ultime : lame brandie à deux mains
                armR.xRot = -2.5f * k;
                armL.xRot = -2.5f * k;
                armR.zRot = 0.3f * k;
                armL.zRot = -0.3f * k;
            }
            case 6, 9 -> {               // griffes / lame : grand coup du bras droit
                armR.xRot = -2.2f + 2.4f * t;
                armR.zRot = 0.5f * k;
            }
            case 1 -> {                  // téléportation : bras croisés
                armR.xRot = -0.9f * k;
                armL.xRot = -0.9f * k;
                armR.yRot = -0.7f * k;
                armL.yRot = 0.7f * k;
            }
            default -> { }
        }
    }
}
