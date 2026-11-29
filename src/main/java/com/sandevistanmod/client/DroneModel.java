package com.sandevistanmod.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Modelo do Drone Sucateiro: corpo, olho e duas helices girando. */
public class DroneModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart rotorA;
    private final ModelPart rotorB;

    public DroneModel(ModelPart root) {
        super(root);
        this.rotorA = root.getChild("rotor_a");
        this.rotorB = root.getChild("rotor_b");
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4f, -3f, -4f, 8f, 5f, 8f), PartPose.offset(0f, 20f, 0f));
        r.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(0, 13).addBox(-1.5f, -1.5f, -5f, 3f, 3f, 1f), PartPose.offset(0f, 19f, 0f));
        r.addOrReplaceChild("rotor_a", CubeListBuilder.create().texOffs(0, 18).addBox(-6f, 0f, -1f, 12f, 1f, 2f), PartPose.offset(0f, 16f, 0f));
        r.addOrReplaceChild("rotor_b", CubeListBuilder.create().texOffs(0, 22).addBox(-1f, 0f, -6f, 2f, 1f, 12f), PartPose.offset(0f, 15f, 0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LivingEntityRenderState st) {
        super.setupAnim(st);
        rotorA.yRot = st.ageInTicks * 1.6f;
        rotorB.yRot = st.ageInTicks * 1.6f;
    }
}
