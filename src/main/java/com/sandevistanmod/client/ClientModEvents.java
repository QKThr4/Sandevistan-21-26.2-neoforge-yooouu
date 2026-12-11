package com.sandevistanmod.client;

import com.sandevistanmod.SandevistanMod;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = SandevistanMod.MODID, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {}

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) {
        e.registerCategory(ModKeys.CATEGORY);
        e.register(ModKeys.SCREEN);
        e.register(ModKeys.TOGGLE);
        e.register(ModKeys.EYE);
        e.register(ModKeys.XRAY);
        e.register(ModKeys.INJECTOR);
        e.register(ModKeys.SELECT);
        e.register(ModKeys.USE);
    }

    @SubscribeEvent
    public static void guiLayers(RegisterGuiLayersEvent e) {
        e.registerBelow(VanillaGuiLayers.HOTBAR,
                Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "vision"), ClientOverlay::renderVision);
        e.registerBelow(VanillaGuiLayers.HOTBAR,
                Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "psychosis"), PsychosisFx::renderTint);
        e.registerAboveAll(Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "hud"), ClientOverlay::renderHud);
        e.registerAboveAll(Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "intro_video"), IntroVideo::render);
        e.registerAboveAll(Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "low_mind"), LowMindFx::render);
        e.registerAboveAll(Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "abilities"), AbilityWheel::render);
        e.registerAboveAll(Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "psychosis_hud"),
                PsychosisFx::renderHud);
    }

    @SubscribeEvent
    public static void menus(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent e) {
        e.register(com.sandevistanmod.registry.ModRegistries.BENCH_MENU.get(), com.sandevistanmod.bench.BenchScreen::new);
        e.register(com.sandevistanmod.registry.ModRegistries.ENERGY_MENU.get(), com.sandevistanmod.energy.EnergyScreen::new);
        e.register(com.sandevistanmod.registry.ModRegistries.UPGRADE_MENU.get(), UpgradeScreen::new);
        e.register(com.sandevistanmod.registry.ModRegistries.INJECTOR_MENU.get(), InjectorScreen::new);
    }

    /** Coloca o implante nas costas dos dois modelos de jogador (wide e slim). */
    @SubscribeEvent
    public static void playerLayers(EntityRenderersEvent.AddLayers e) {
        for (var skin : e.getSkins()) {
            var renderer = e.getPlayerRenderer(skin);
            if (renderer instanceof AvatarRenderer<?> pr0) {
                @SuppressWarnings("unchecked")
                var pr = (AvatarRenderer<net.minecraft.client.player.AbstractClientPlayer>) pr0;
                pr.addLayer(new BackLayer(pr));
                pr.addLayer(new BodyLayer(pr));
                pr.addLayer(new GearLayer(pr));
                PlayerGlitch.installTremor(pr, e.getEntityModels().bakeLayer(
                        skin == net.minecraft.world.entity.player.PlayerModelType.SLIM
                                ? net.minecraft.client.model.geom.ModelLayers.PLAYER_SLIM
                                : net.minecraft.client.model.geom.ModelLayers.PLAYER),
                        skin == net.minecraft.world.entity.player.PlayerModelType.SLIM);
            }
        }
    }
}
