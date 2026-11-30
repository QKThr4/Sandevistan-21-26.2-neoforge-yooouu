package com.sandevistanmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sandevistanmod.SandevistanMod;
import com.sandevistanmod.data.SandevistanVariant;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/**
 * Afterimages do Sandevistan: silhuetas translucidas do jogador que ficam paradas no lugar por onde ele passou
 * e vao sumindo. Funciona para qualquer jogador com o Sandevistan ligado, em tempo real (nao depende dos ticks).
 */
@EventBusSubscriber(modid = SandevistanMod.MODID, value = Dist.CLIENT)
public final class Afterimages {
    private Afterimages() {}

    private static final Identifier TEX =
            Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "textures/entity/afterimage.png");
    /** Quanto tempo (ms) cada silhueta dura e de quanto em quanto tempo nasce uma nova. */
    private static final long LIFE_MS = 5000L;
    private static final long SPAWN_MS = 90L;
    /** Ao desligar: cada silhueta vira branca e some em sequencia, na ordem do caminho (rastro rapido). */
    /** Duracao (ms) das silhuetas dos modelos que nao sao o Apogee. */
    private static final long FAST_LIFE_MS = 1000L;
    private static final long SWEEP_STEP_MS = 14L;
    private static final long SWEEP_MAX_MS = 450L;
    private static final long SWEEP_FADE_MS = 70L;
    /** Distancia minima entre silhuetas (blocos), para nao empilhar quando parado. */
    private static final double MIN_DIST_SQ = 0.12 * 0.12;
    private static final int MAX_GHOSTS = 500;

    /** 'parts' guarda a pose congelada de cada parte do corpo (x, y, z, rotX, rotY, rotZ) no instante do snapshot. */
    private record Ghost(double x, double y, double z, float bodyYaw, FrozenModel model, AvatarRenderState state, long born) {}

    /** Modelo do jogador ja na pose do instante do snapshot; o setupAnim do desenho adiado nao muda mais nada. */
    private static final class FrozenModel extends PlayerModel {
        private boolean frozen;

        FrozenModel(ModelPart root, boolean slim) {
            super(root, slim);
        }

        void pose(AvatarRenderState st) {
            super.setupAnim(st);
            frozen = true;
        }

        @Override
        public void setupAnim(AvatarRenderState state) {
            if (!frozen) super.setupAnim(state);
        }
    }

    /** offAt: instante em que o Sandevistan desligou (0 = ainda ligado). */
    private static final class Trail {
        final ArrayDeque<Ghost> q = new ArrayDeque<>();
        long offAt;
    }

    private static final Map<UUID, Trail> GHOSTS = new HashMap<>();
    public static void clear() {
        GHOSTS.clear();
    }

    @SubscribeEvent
    public static void render(SubmitCustomGeometryEvent e) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;
        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        long now = System.currentTimeMillis();
        Vec3 cam = mc.gameRenderer.getMainCamera().position();

        // 1) novas silhuetas de quem esta com o Sandevistan ligado
        for (UUID id : ClientState.activeIds()) {
            Player pl = level.getPlayerByUUID(id);
            if (pl instanceof AbstractClientPlayer ap && ap.isAlive() && !ap.isSpectator()) {
                snapshot(ap, pt, now);
            }
        }

        // 2) desenha e descarta as velhas
        if (GHOSTS.isEmpty()) return;
        var type = RenderTypes.entityTranslucent(TEX);
        var collector = e.getSubmitNodeCollector();
        PoseStack ps = e.getPoseStack();

        Iterator<Map.Entry<UUID, Trail>> it = GHOSTS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Trail> en = it.next();
            Player pl = level.getPlayerByUUID(en.getKey());
            Trail tr = en.getValue();
            ArrayDeque<Ghost> q = tr.q;
            // ligado: ficam todas paradas; desligou: varre o rastro em branco e some tudo
            boolean on = ClientState.active(en.getKey());
            // so o Apogee tem silhuetas coloridas e o feixe branco; os outros modelos tem silhuetas de uma cor que somem em 1 s
            int var = ClientState.variant(en.getKey());
            boolean fast = var != 0;
            if (fast) {
                while (!q.isEmpty() && now - q.peekFirst().born() > FAST_LIFE_MS) q.pollFirst();
            } else if (on) {
                tr.offAt = 0L;
            } else if (tr.offAt == 0L) {
                tr.offAt = now;
            }
            int total = q.size();
            long step = total == 0 ? SWEEP_STEP_MS : Math.min(SWEEP_STEP_MS, SWEEP_MAX_MS / Math.max(1, total));
            if (!on && !fast) {
                long elapsed = now - tr.offAt;
                int gone = (int) Math.min(total, elapsed / Math.max(1L, step));
                for (int i = 0; i < gone; i++) q.pollFirst();
            }
            if (q.isEmpty()) {
                if (!on || !fast) it.remove();
                continue;
            }
            if (!(pl instanceof AbstractClientPlayer ap)) {
                if (pl == null) it.remove();
                continue;
            }
            int index = 0;
            for (Ghost g : q) {
                index++;
                double dx = g.x() - cam.x;
                double dy = g.y() - cam.y;
                double dz = g.z() - cam.z;
                // nao desenha silhuetas coladas na camera (tapariam a visao)
                if (dx * dx + dz * dz < 1.0 && Math.abs(dy) < 2.0) continue;
                int color;
                if (fast) {
                    float fade = Mth.clamp(1f - (now - g.born()) / (float) FAST_LIFE_MS, 0f, 1f);
                    color = ((int) (fade * 0x90) << 24) | SandevistanVariant.of(var).ghost;
                } else if (on) {
                    // ligado: colorida e sem desvanecer
                    color = (0x80 << 24) | rainbow(g.born(), now);
                } else {
                    // desligado: feixe branco que some bem rapido, do comeco do caminho ao fim
                    long left = (now - tr.offAt) - (long) (total - q.size() + index) * step;
                    float fade = Mth.clamp(1f + left / (float) SWEEP_FADE_MS, 0f, 1f);
                    color = ((int) (fade * 0xB0) << 24) | 0xFFFFFF;
                }

                ps.pushPose();
                ps.translate(dx, dy, dz);
                ps.mulPose(Axis.YP.rotationDegrees(180.0f - g.bodyYaw()));
                ps.scale(-1.0f, -1.0f, 1.0f);
                ps.scale(0.9375f, 0.9375f, 0.9375f);
                ps.translate(0.0f, -1.501f, 0.0f);
                collector.submitModel(g.model(), g.state(), ps, type, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                        color, null, 0, null);
                ps.popPose();
            }
        }
    }

    /** Cores da silhueta: verde, azul e roxo, com mistura suave entre elas. */
    private static final int[] STOPS = {0x30FF70, 0x2F8CFF, 0xA23CFF};
    /** Tempo (ms) de um ciclo completo verde -> azul -> roxo -> verde. */
    private static final float CYCLE_MS = 4500f;

    /** A cor depende de quando a silhueta nasceu (formando um rastro degrade) e muda aos poucos enquanto ela dura. */
    private static int rainbow(long born, long now) {
        float t = (born % (long) CYCLE_MS) / CYCLE_MS + (now - born) / (LIFE_MS * 2.5f);
        t = t - (float) Math.floor(t);
        float scaled = t * STOPS.length;
        int i = (int) scaled;
        float f = scaled - i;
        f = f * f * (3f - 2f * f);
        int a = STOPS[i % STOPS.length];
        int b = STOPS[(i + 1) % STOPS.length];
        int r = (int) Mth.lerp(f, (a >> 16) & 0xFF, (b >> 16) & 0xFF);
        int gr = (int) Mth.lerp(f, (a >> 8) & 0xFF, (b >> 8) & 0xFF);
        int bl = (int) Mth.lerp(f, a & 0xFF, b & 0xFF);
        return (r << 16) | (gr << 8) | bl;
    }

    private static void snapshot(AbstractClientPlayer ap, float pt, long now) {
        Pose pose = ap.getPose();
        if (pose != Pose.STANDING && pose != Pose.CROUCHING) return;
        Trail tr = GHOSTS.computeIfAbsent(ap.getUUID(), k -> new Trail());
        tr.offAt = 0L;
        ArrayDeque<Ghost> q = tr.q;
        Vec3 pos = ap.getPosition(pt);
        Ghost last = q.peekLast();
        if (last != null) {
            if (now - last.born() < SPAWN_MS) return;
            double dx = pos.x - last.x();
            double dy = pos.y - last.y();
            double dz = pos.z - last.z();
            if (dx * dx + dy * dy + dz * dz < MIN_DIST_SQ) return;
        }
        float bodyYaw = Mth.rotLerp(pt, ap.yBodyRotO, ap.yBodyRot);
        boolean isSlim = ap.getSkin().model() == net.minecraft.world.entity.player.PlayerModelType.SLIM;
        // monta a pose AGORA com o estado do jogador e congela; depois a silhueta nunca mais se mexe
        Minecraft mc = Minecraft.getInstance();
        @SuppressWarnings("unchecked")
        AvatarRenderer<AbstractClientPlayer> r = (AvatarRenderer<AbstractClientPlayer>) (Object) mc.getEntityRenderDispatcher().getRenderer(ap);
        AvatarRenderState st = r.createRenderState();
        r.extractRenderState(ap, st, pt);
        FrozenModel m = new FrozenModel(mc.getEntityModels().bakeLayer(isSlim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), isSlim);
        m.pose(st);
        q.addLast(new Ghost(pos.x, pos.y, pos.z, bodyYaw, m, st, now));
        while (q.size() > MAX_GHOSTS) q.pollFirst();
    }
}
