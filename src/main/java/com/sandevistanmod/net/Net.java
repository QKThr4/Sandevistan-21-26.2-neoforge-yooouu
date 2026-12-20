package com.sandevistanmod.net;

import com.sandevistanmod.SandevistanMod;
import com.sandevistanmod.data.SandevistanData;
import com.sandevistanmod.logic.SandevistanLogic;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Registro dos payloads (comum). Os handlers dos pacotes para o cliente ficam em ClientNet (evento so do cliente). */
@EventBusSubscriber(modid = SandevistanMod.MODID)
public final class Net {
    private Net() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar reg = event.registrar("1");
        reg.playToClient(SyncPayload.TYPE, SyncPayload.CODEC);
        reg.playToClient(StatePayload.TYPE, StatePayload.CODEC);
        reg.playToClient(OpenDoctorPayload.TYPE, OpenDoctorPayload.CODEC);
        reg.playToClient(IntroPayload.TYPE, IntroPayload.CODEC);
        reg.playToClient(TridentSkinPayload.TYPE, TridentSkinPayload.CODEC);
        reg.playToClient(ShopStockPayload.TYPE, ShopStockPayload.CODEC);
        // os handlers do servidor ja rodam na thread principal
        reg.playToServer(DoctorActionPayload.TYPE, DoctorActionPayload.CODEC,
                (payload, ctx) -> {
                    if (ctx.player() instanceof ServerPlayer sp) {
                        SandevistanLogic.doctorAction(sp, payload.action());
                    }
                });
        reg.playToServer(ShopBuyPayload.TYPE, ShopBuyPayload.CODEC,
                (payload, ctx) -> {
                    if (ctx.player() instanceof ServerPlayer sp) {
                        com.sandevistanmod.logic.ImplantCatalog.buy(sp, payload.slot());
                    }
                });
        reg.playToServer(BenchFillPayload.TYPE, BenchFillPayload.CODEC,
                (payload, ctx) -> {
                    if (ctx.player().containerMenu instanceof com.sandevistanmod.bench.BenchMenu m) {
                        m.fill(ctx.player(), payload.index());
                    }
                });
        reg.playToServer(ActionPayload.TYPE, ActionPayload.CODEC,
                (payload, ctx) -> {
                    if (ctx.player() instanceof ServerPlayer sp) {
                        SandevistanLogic.handleAction(sp, payload.action());
                    }
                });
        reg.playToServer(RecyclePayload.TYPE, RecyclePayload.CODEC,
                (payload, ctx) -> {
                    if (ctx.player().containerMenu instanceof com.sandevistanmod.bench.BenchMenu m) {
                        m.recycle(ctx.player(), payload.slot(), payload.all());
                    }
                });
        reg.playToServer(InductionPayload.TYPE, InductionPayload.CODEC,
                (payload, ctx) -> {
                    if (ctx.player() instanceof ServerPlayer sp) {
                        com.sandevistanmod.logic.ExtLogic.setInduction(sp, payload.pos(), payload.on());
                    }
                });
    }

    public static void sync(ServerPlayer sp) {
        SandevistanData d = SandevistanData.get(sp);
        PacketDistributor.sendToPlayer(sp, new SyncPayload(d.serializeNBT(sp.level().registryAccess())));
    }
}
