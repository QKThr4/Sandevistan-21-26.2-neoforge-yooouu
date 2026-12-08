package com.sandevistanmod.net;

import com.sandevistanmod.SandevistanMod;
import com.sandevistanmod.client.ClientData;
import com.sandevistanmod.client.ClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

/** Handlers dos pacotes servidor -> cliente (registrados so no cliente fisico; rodam na thread principal). */
@EventBusSubscriber(modid = SandevistanMod.MODID, value = Dist.CLIENT)
public final class ClientNet {
    private ClientNet() {}

    @SubscribeEvent
    public static void register(RegisterClientPayloadHandlersEvent event) {
        event.register(SyncPayload.TYPE, (payload, ctx) -> handleSync(payload));
        event.register(StatePayload.TYPE, (payload, ctx) -> ClientState.set(payload.uuid(), payload.code()));
        event.register(OpenDoctorPayload.TYPE, (payload, ctx) -> openDoctor());
        event.register(IntroPayload.TYPE, (payload, ctx) -> com.sandevistanmod.client.IntroVideo.start());
        event.register(TridentSkinPayload.TYPE,
                (payload, ctx) -> com.sandevistanmod.client.TridentSkins.KIND.put(payload.uuid(), payload.kind()));
        event.register(ShopStockPayload.TYPE, (payload, ctx) -> shopStock(payload));
    }

    public static void openDoctor() {
        Minecraft.getInstance().gui.setScreen(new com.sandevistanmod.client.DoctorScreen());
    }

    public static void shopStock(ShopStockPayload p) {
        com.sandevistanmod.client.DoctorScreen.setStock(new int[] {p.a(), p.b(), p.c()}, p.mask(), p.days());
    }

    public static void handleSync(SyncPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        HolderLookup.Provider provider = mc.level != null ? mc.level.registryAccess() : RegistryAccess.EMPTY;
        ClientData.DATA.deserializeNBT(provider, payload.tag());
    }
}
