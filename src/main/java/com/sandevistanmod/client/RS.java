package com.sandevistanmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** Ajuda para as camadas: acha o jogador a partir do estado de renderizacao (que so guarda o id da entidade). */
final class RS {
    private RS() {}

    static AbstractClientPlayer player(AvatarRenderState st) {
        var lv = Minecraft.getInstance().level;
        return lv != null && lv.getEntity(st.id) instanceof AbstractClientPlayer p ? p : null;
    }
}
