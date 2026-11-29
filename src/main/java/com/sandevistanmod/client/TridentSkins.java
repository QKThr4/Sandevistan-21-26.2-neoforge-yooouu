package com.sandevistanmod.client;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownTridentRenderer;

/**
 * Tridentes de Aco/Ciber arremessados. No 26.2 a textura do tridente em voo e fixa no renderizador do jogo, entao
 * o tridente arremessado usa a textura normal (o item na mao/inventario continua com a tinta propria).
 */
public final class TridentSkins {
    private TridentSkins() {}

    public static final Map<UUID, Integer> KIND = new ConcurrentHashMap<>();

    public static class Renderer extends ThrownTridentRenderer {
        public Renderer(EntityRendererProvider.Context ctx) {
            super(ctx);
        }
    }
}
