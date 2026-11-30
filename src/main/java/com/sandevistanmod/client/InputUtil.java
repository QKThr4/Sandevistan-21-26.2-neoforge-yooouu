package com.sandevistanmod.client;

import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

/** Mexe no movimento do jogador (frente, lado, pulo) no formato novo de entrada. */
final class InputUtil {
    private InputUtil() {}

    private static final java.lang.reflect.Field MV = field();

    private static java.lang.reflect.Field field() {
        try {
            java.lang.reflect.Field f = ClientInput.class.getDeclaredField("moveVector");
            f.setAccessible(true);
            return f;
        } catch (Throwable t) {
            return null;
        }
    }

    static void set(ClientInput in, float forward, float left, boolean jump) {
        try { if (MV != null) MV.set(in, new Vec2(left, forward)); } catch (Throwable ignored) {}
        Input k = in.keyPresses;
        in.keyPresses = new Input(forward > 0f, forward < 0f, left > 0f, left < 0f, jump, k.shift(), k.sprint());
    }

    static void setJump(ClientInput in, boolean jump) {
        Input k = in.keyPresses;
        in.keyPresses = new Input(k.forward(), k.backward(), k.left(), k.right(), jump, k.shift(), k.sprint());
    }
}
