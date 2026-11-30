package com.sandevistanmod.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.sandevistanmod.SandevistanMod;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

/** Linhas que aparecem atras de paredes (sem teste de profundidade), usadas pelo Scanner e pelos olhos. */
public final class XrayRender {
    private XrayRender() {}

    private static final RenderPipeline LINES_PIPE = (
            RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "pipeline/xray_lines"))
                    .withDepthStencilState(new com.mojang.blaze3d.pipeline.DepthStencilState(CompareOp.ALWAYS_PASS, false))
                    .build());

    public static final RenderType LINES = RenderType.create("sandevistan_xray", RenderSetup.builder(LINES_PIPE).createRenderSetup());
}
