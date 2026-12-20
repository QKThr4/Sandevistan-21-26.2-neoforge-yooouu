package com.sandevistanmod.logic;

import com.sandevistanmod.data.SandevistanData;
import com.sandevistanmod.data.Tx;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Implante extra (botas, jetpack, XP, scanner, olhos): so o Ripperdoc instala. */
public class ExtItem extends Item {
    private final int slot;
    private final int tier;
    private final int eyeType;
    private final String tip;
    private final Object[] tipArgs;

    public ExtItem(Properties properties, int slot, int tier, int eyeType, String tip, Object... tipArgs) {
        super(properties);
        this.slot = slot;
        this.tier = tier;
        this.eyeType = eyeType;
        this.tip = tip;
        this.tipArgs = tipArgs;
    }

    // Lamina Mantis: o reparo na bigorna usa a tag do tier (repairable em ModRegistries.extTiers)

    /** O texto do que o implante faz (usado no item e na aba de efeitos). */
    public Component tipComponent() {
        return Tx.t(ChatFormatting.AQUA, tip, tipArgs);
    }

    public int slot() {
        return slot;
    }

    public int tier() {
        return tier;
    }

    public int eyeType() {
        return eyeType;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) player.sendOverlayMessage(Tx.t(ChatFormatting.YELLOW, "ext.toDoctor"));
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Tx.t(ChatFormatting.GREEN, "tooltip.1"));
        tooltip.accept(tipComponent());
        boolean energy = slot <= SandevistanData.EXT_XRAY || (slot == SandevistanData.EXT_EYE && eyeType >= 2);
        tooltip.accept(Tx.t(ChatFormatting.GRAY, energy ? "tooltip.ext.energy" : "tooltip.ext.noenergy"));
        tooltip.accept(Tx.t(ChatFormatting.GRAY, "tooltip.ext.load", Math.round(SandevistanData.extLoad(slot, tier, eyeType))));
        tooltip.accept(Tx.t(ChatFormatting.GRAY, "tooltip.ext.use"));
        if (SandevistanData.extNeedsNeural(slot)) tooltip.accept(Tx.t(ChatFormatting.AQUA, "tooltip.needneural"));
        if (slot == SandevistanData.EXT_TENDON) tooltip.accept(Tx.t(ChatFormatting.RED, "tooltip.ext.tendon.2"));
    }
}
