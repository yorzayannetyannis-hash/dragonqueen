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
            int span = stage >= 5 ? 20 : (stage >= 4 ? 16 : 9);
            int h = stage >= 5 ? 18 : (stage >= 4 ? 14 : 8);
            root.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 16)
                    .addBox(0.0f, -2.0f, 0.0f, span, h, 1.0f), PartPose.offset(1.5f, 1.0f, 2.5f));
            root.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 16).mirror()
                    .addBox(-span, -2.0f, 0.0f, span, h, 1.0f), PartPose.offset(-1.5f, 1.0f, 2.5f));
        }

        if (stage >= 5) {
            // Corps complet : recouvre le skin de base (tronc, bras, jambes), animé par la marche.
            CubeDeformation def = new CubeDeformation(0.6f);
            root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(64, 16)
                    .addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, def), PartPose.ZERO);
            root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(96, 16)
                    .addBox(-3.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, def), PartPose.offset(-5.0f, 2.0f, 0.0f));
            root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(96, 32)
                    .addBox(-1.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, def), PartPose.offset(5.0f, 2.0f, 0.0f));
            root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(64, 32)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, def), PartPose.offset(-1.9f, 12.0f, 0.0f));
            root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(80, 32)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, def), PartPose.offset(1.9f, 12.0f, 0.0f));
        }

        if (stage >= 5) {
            root.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(0, 36)
                    .addBox(-5.0f, 0.0f, 0.0f, 10.0f, 18.0f, 1.0f), PartPose.offset(0.0f, 0.5f, 2.3f));
            // Armure de la Reine : épaulières, plastron, ceinture dorée, jupe d'armure.
            root.addOrReplaceChild("armor", CubeListBuilder.create().texOffs(22, 36)
                    .addBox(4.0f, -2.8f, -3.0f, 5.0f, 3.0f, 6.0f)
                    .addBox(-9.0f, -2.8f, -3.0f, 5.0f, 3.0f, 6.0f)
                    .addBox(-4.5f, 0.5f, -2.9f, 9.0f, 6.0f, 1.0f)
                    .addBox(-5.0f, 11.0f, -3.0f, 10.0f, 7.0f, 6.0f)
                    .texOffs(32, 0)
                    .addBox(-4.5f, 10.0f, -2.6f, 9.0f, 1.0f, 5.2f)
                    .texOffs(22, 36)
                    // Pointes d'épaulières.
                    .addBox(5.0f, -5.5f, -0.5f, 1.0f, 3.0f, 1.0f)
                    .addBox(7.0f, -5.0f, -2.0f, 1.0f, 2.0f, 1.0f)
                    .addBox(7.0f, -5.0f, 1.0f, 1.0f, 2.0f, 1.0f)
                    .addBox(-6.0f, -5.5f, -0.5f, 1.0f, 3.0f, 1.0f)
                    .addBox(-8.0f, -5.0f, -2.0f, 1.0f, 2.0f, 1.0f)
                    .addBox(-8.0f, -5.0f, 1.0f, 1.0f, 2.0f, 1.0f)
                    // Pétales de jupe violets.
                    .texOffs(42, 50)
                    .addBox(-5.0f, 12.0f, -3.5f, 3.0f, 8.0f, 1.0f)
                    .addBox(-1.5f, 12.0f, -3.5f, 3.0f, 9.0f, 1.0f)
                    .addBox(2.0f, 12.0f, -3.5f, 3.0f, 8.0f, 1.0f)
                    .addBox(-5.5f, 12.0f, -1.5f, 1.0f, 7.0f, 3.0f)
                    .addBox(4.5f, 12.0f, -1.5f, 1.0f, 7.0f, 3.0f)
                    .texOffs(32, 0)
                    .addBox(-0.7f, 2.5f, -3.1f, 1.4f, 1.4f, 0.4f)
                    .addBox(4.5f, -3.6f, -0.5f, 1.0f, 1.0f, 1.0f)
                    .addBox(-5.5f, -3.6f, -0.5f, 1.0f, 1.0f, 1.0f), PartPose.ZERO);
            // Longs cheveux, séparés de la tête pour onduler seuls.
            root.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(22, 50)
                    .addBox(-4.5f, 0.0f, 0.0f, 9.0f, 12.0f, 1.0f), PartPose.offset(0.0f, -7.0f, 4.0f));
        }
        return LayerDefinition.create(mesh, 128, 128);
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
