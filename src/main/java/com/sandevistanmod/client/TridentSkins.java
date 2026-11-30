package com.sandevistanmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sandevistanmod.SandevistanMod;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ThrownTridentRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;

/** Tridentes de Aco/Ciber arremessados: a textura do tridente vanilla recebe uma tinta (aco claro / Ciber escuro). */
public final class TridentSkins {
    private TridentSkins() {}

    public static final Map<UUID, Integer> KIND = new ConcurrentHashMap<>();
    private static final Identifier ACO = Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "textures/entity/trident_aco.png");
    private static final Identifier CIBER = Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "textures/entity/trident_ciber.png");

    private static Identifier tex(int kind) {
        return kind == 1 ? ACO : CIBER;
    }

    public static class State extends ThrownTridentRenderState {
        public int kind;
    }

    public static class Renderer extends EntityRenderer<ThrownTrident, State> {
        private final TridentModel model;

        public Renderer(EntityRendererProvider.Context ctx) {
            super(ctx);
            this.model = new TridentModel(ctx.bakeLayer(ModelLayers.TRIDENT));
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(ThrownTrident e, State s, float pt) {
            super.extractRenderState(e, s, pt);
            s.yRot = e.getYRot(pt);
            s.xRot = e.getXRot(pt);
            s.isFoil = e.isFoil();
            Integer k = KIND.get(e.getUUID());
            s.kind = k == null ? 0 : k;
        }

        @Override
        public void submit(State s, PoseStack ps, SubmitNodeCollector collector, CameraRenderState camera) {
            ps.pushPose();
            ps.mulPose(Axis.YP.rotationDegrees(s.yRot - 90.0f));
            ps.mulPose(Axis.ZP.rotationDegrees(s.xRot + 90.0f));
            Identifier t = s.kind == 0 ? TridentModel.TEXTURE : tex(s.kind);
            collector.submitModel(model, Unit.INSTANCE, ps, RenderTypes.entityCutout(t), s.lightCoords,
                    OverlayTexture.NO_OVERLAY, s.outlineColor, null, 0, null);
            ps.popPose();
            super.submit(s, ps, collector, camera);
        }
    }
}
