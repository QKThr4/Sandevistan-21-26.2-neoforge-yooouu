package com.sandevistanmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sandevistanmod.SandevistanMod;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

/** Desenha o implante Sandevistan (coluna verde) nas costas do jogador, permanentemente enquanto estiver implantado. */
public class BackLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier[] TEX = {
            Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "textures/entity/sandevistan_back.png"),
            Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "textures/entity/sandevistan_back_falcon.png"),
            Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "textures/entity/sandevistan_back_dynalar.png"),
            Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "textures/entity/sandevistan_back_zetatech.png"),
            Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "textures/entity/sandevistan_back_qiant.png")};

    private static final String[] MESH = {"sandevistan", "falcon", "dynalar", "zetatech", "qiant"};

    public BackLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, AvatarRenderState state,
                       float yRot, float xRot) {
        AbstractClientPlayer player = RS.player(state);
        if (player == null) return;
        int code = ClientState.get(player.getUUID());
        if ((code & 1) == 0 || player.isInvisible() || player.isSpectator()) return;

        int variant = Math.min(TEX.length - 1, (code >> 14) & 7);
        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        MeshModel mesh = MeshModel.get("sandevistan_back_" + MESH[variant]);
        if (mesh.isLoaded()) {
            // modelo 3D de cada Sandevistan; com peitoral ele sobe um pouco para ficar por cima da armadura
            if (!player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) poseStack.translate(0f, 0f, 0.9f / 16.0f);
            mesh.render(poseStack, collector, (code & 2) != 0 ? LightCoordsUtil.FULL_BRIGHT : packedLight);
            poseStack.popPose();
            return;
        }
        // a placa de peito do armor chega a z = 3: sem armor fica colada no corpo, com armor fica por cima
        float z = (player.getItemBySlot(EquipmentSlot.CHEST).isEmpty() ? 2.45f : 3.1f) / 16.0f;
        int light = (code & 2) != 0 ? LightCoordsUtil.FULL_BRIGHT : packedLight;
        float s = 1.0f / 16.0f;
        // mesma textura do item (16x16): quadrado de 13 px centrado no corpo (a coluna ocupa o meio da imagem)
        float h = 6.5f * s;
        float top = -0.5f * s;
        float bottom = 12.5f * s;
        collector.submitCustomGeometry(poseStack,
                RenderTypes.entityCutout(TEX[variant]), (pose, vc) -> {
                    vertex(vc, pose, h, top, z, 0f, 0f, light);
                    vertex(vc, pose, -h, top, z, 1f, 0f, light);
                    vertex(vc, pose, -h, bottom, z, 1f, 1f, light);
                    vertex(vc, pose, h, bottom, z, 0f, 1f, light);
                });
        poseStack.popPose();
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float u, float v,
                               int light) {
        vc.addVertex(pose, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0.0f, 0.0f, 1.0f);
    }
}
