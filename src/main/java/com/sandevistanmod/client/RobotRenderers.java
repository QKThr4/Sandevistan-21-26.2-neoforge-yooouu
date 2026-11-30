package com.sandevistanmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sandevistanmod.SandevistanMod;
import com.sandevistanmod.registry.ModRegistries;
import com.sandevistanmod.robot.RoboCreeper;
import com.sandevistanmod.robot.RoboDog;
import com.sandevistanmod.robot.RoboDrone;
import com.sandevistanmod.robot.RoboSecurity;
import com.sandevistanmod.robot.RoboSkeleton;
import com.sandevistanmod.robot.RoboZombie;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Renderizadores dos robos: modelos do jogo com texturas de metal proprias. */
@EventBusSubscriber(modid = SandevistanMod.MODID, value = Dist.CLIENT)
public final class RobotRenderers {
    private RobotRenderers() {}

    private static Identifier tex(String name) {
        return Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "textures/entity/" + name + ".png");
    }

    static final ModelLayerLocation DOG = new ModelLayerLocation(Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "robo_cao"), "main");
    static final ModelLayerLocation DRONE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "robo_drone"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(DOG, () -> DogModel.create());
        e.registerLayerDefinition(DRONE, DroneModel::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(net.minecraft.world.entity.EntityType.TRIDENT, TridentSkins.Renderer::new);
        e.registerEntityRenderer(ModRegistries.TNT_ROCKET.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        e.registerEntityRenderer(ModRegistries.ROBO_ZUMBI.get(), ctx -> new ZombieRenderer(ctx) {
            @Override
            public Identifier getTextureLocation(ZombieRenderState z) {
                return tex("robo_zumbi");
            }
        });
        e.registerEntityRenderer(ModRegistries.ROBO_CREEPER.get(), ctx -> new CreeperRenderer(ctx) {
            @Override
            public Identifier getTextureLocation(CreeperRenderState c) {
                return tex("robo_creeper");
            }
        });
        e.registerEntityRenderer(ModRegistries.ROBO_ESQUELETO.get(), ctx -> new HumanoidMobRenderer<RoboSkeleton, net.minecraft.client.renderer.entity.state.SkeletonRenderState, SkeletonModel<net.minecraft.client.renderer.entity.state.SkeletonRenderState>>(
                ctx, new SkeletonModel<net.minecraft.client.renderer.entity.state.SkeletonRenderState>(ctx.bakeLayer(ModelLayers.SKELETON)), 0.5f) {
            @Override
            public net.minecraft.client.renderer.entity.state.SkeletonRenderState createRenderState() {
                return new net.minecraft.client.renderer.entity.state.SkeletonRenderState();
            }

            @Override
            public Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.SkeletonRenderState s) {
                return tex("robo_esqueleto");
            }
        });
        e.registerEntityRenderer(ModRegistries.ROBO_SEGURANCA.get(), ctx -> new HumanoidMobRenderer<RoboSecurity, HumanoidRenderState, HumanoidModel<HumanoidRenderState>>(
                ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.7f) {
            @Override
            public net.minecraft.client.renderer.entity.state.SkeletonRenderState createRenderState() {
                return new net.minecraft.client.renderer.entity.state.SkeletonRenderState();
            }

            @Override
            public Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.SkeletonRenderState s) {
                return tex("robo_seguranca");
            }

            @Override
            protected void scale(HumanoidRenderState s, PoseStack ps) {
                ps.scale(1.25f, 1.25f, 1.25f);
            }
        });
        e.registerEntityRenderer(ModRegistries.ROBO_CAO.get(), ctx -> new MobRenderer<RoboDog, LivingEntityRenderState, DogModel>(
                ctx, new DogModel(ctx.bakeLayer(DOG)), 0.4f) {
            @Override
            public LivingEntityRenderState createRenderState() {
                return new LivingEntityRenderState();
            }

            @Override
            public Identifier getTextureLocation(LivingEntityRenderState d) {
                return tex("robo_cao");
            }

            @Override
            protected void scale(LivingEntityRenderState d, PoseStack ps) {
                ps.scale(0.8f, 0.8f, 0.8f);
            }
        });
        e.registerEntityRenderer(ModRegistries.ROBO_DRONE.get(), ctx -> new MobRenderer<RoboDrone, LivingEntityRenderState, DroneModel>(
                ctx, new DroneModel(ctx.bakeLayer(DRONE)), 0.3f) {
            @Override
            public LivingEntityRenderState createRenderState() {
                return new LivingEntityRenderState();
            }

            @Override
            public Identifier getTextureLocation(LivingEntityRenderState d) {
                return tex("robo_drone");
            }
        });
        e.registerEntityRenderer(ModRegistries.ELECTRIC_BOLT.get(), NoopRenderer::new);
    }
}
