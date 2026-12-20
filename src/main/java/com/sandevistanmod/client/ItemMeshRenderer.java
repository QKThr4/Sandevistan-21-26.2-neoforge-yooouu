package com.sandevistanmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sandevistanmod.SandevistanMod;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * Jetpack e Lamina Mantis como item: o mesmo modelo 3D que aparece no corpo (nao um icone 2D).
 * Usado pelos arquivos assets/sandevistan/items/*.json com {"type":"sandevistan:mesh","mesh":"jetpack"|"mantis_r"}.
 */
@EventBusSubscriber(modid = SandevistanMod.MODID, value = Dist.CLIENT)
public final class ItemMeshRenderer implements SpecialModelRenderer<Void> {
    private final String mesh;

    private ItemMeshRenderer(String mesh) {
        this.mesh = mesh;
    }

    @Override
    public void submit(@Nullable Void arg, PoseStack ps, SubmitNodeCollector collector, int light,
                       int overlay, boolean foil, int outline) {
        if (mesh.startsWith("sandevistan_item")) {
            // Sandevistan: malha gerada do .bbmodel original (cubos com a rotacao exata), ja em espaco [0,1] do item
            MeshModel.get(mesh).render(ps, collector, net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
            return;
        }
        boolean jet = mesh.startsWith("jetpack");
        ps.pushPose();
        // o item chega com a origem no canto do cubo [0,1]: centraliza, e vira o modelo (no corpo o eixo y aponta para baixo)
        ps.translate(0.5f, 0.5f, 0.5f);
        ps.mulPose(Axis.ZP.rotationDegrees(180f));
        if (jet) {
            ps.translate(0f, -6.5f / 16f, -3.4f / 16f);
            MeshModel.get("jetpack").render(ps, collector, light);
        } else {
            ps.scale(0.8f, 0.8f, 0.8f);
            ps.translate(4.35f / 16f, -11.45f / 16f, 0f);
            MeshModel.get("mantis_r").render(ps, collector, light);
        }
        ps.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> out) {
        out.accept(new org.joml.Vector3f(0f, 0f, 0f));
        out.accept(new org.joml.Vector3f(1f, 1f, 1f));
    }

    @Override
    public @Nullable Void extractArgument(ItemStack stack) {
        return null;
    }

    public record Unbaked(String mesh) implements SpecialModelRenderer.Unbaked<Void> {
        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                com.mojang.serialization.Codec.STRING.fieldOf("mesh").forGetter(Unbaked::mesh)).apply(i, Unbaked::new));

        @Override
        public @Nullable SpecialModelRenderer<Void> bake(SpecialModelRenderer.BakingContext ctx) {
            return new ItemMeshRenderer(mesh);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }

    @SubscribeEvent
    public static void register(RegisterSpecialModelRendererEvent e) {
        e.register(Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "mesh"), Unbaked.CODEC);
    }
}
