package com.sandevistanmod.logic;

import com.sandevistanmod.data.SandevistanVariant;
import com.sandevistanmod.data.Tx;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Os implantes Sandevistan (Apogee, Falcon, Dynalar, Zetatech, QianT): so se instalam com o Ripperdoc. */
public class SandevistanItem extends Item {
    private final int variant;
    private final int tier;

    public SandevistanItem(Properties properties, int variant, int tier) {
        super(properties);
        this.variant = variant;
        this.tier = tier;
    }

    public int tier() {
        return tier;
    }

    public int variant() {
        return variant;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            sp.sendSystemMessage(Tx.t(ChatFormatting.AQUA, "clinic.hint"));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        SandevistanVariant v = SandevistanVariant.of(variant);
        tooltip.accept(Tx.t(ChatFormatting.GREEN, "tooltip.1"));
        tooltip.accept(Tx.t(ChatFormatting.AQUA, tier <= 2 ? "tooltip.sand.reflex" : "tooltip.sand.bar",
                (int) com.sandevistanmod.data.SandevistanData.BAR_SECONDS[tier - 1],
                (int) (com.sandevistanmod.data.SandevistanData.BAR_SECONDS[Math.max(2, tier - 1)] * 3f)));
        if (tier <= 2) tooltip.accept(Tx.t(ChatFormatting.GRAY, "tooltip.sand.cd", (int) com.sandevistanmod.data.SandevistanData.REFLEX_COOLDOWN[tier - 1]));
        if (variant == 0) {
            tooltip.accept(Tx.t(ChatFormatting.GRAY, "implant.tip.1"));
            tooltip.accept(Tx.t(ChatFormatting.GRAY, "implant.tip.2"));
            tooltip.accept(Tx.t(ChatFormatting.GRAY, "implant.tip.3"));
            tooltip.accept(Tx.t(ChatFormatting.RED, "implant.tip.4"));
        } else {
            tooltip.accept(Tx.t(ChatFormatting.GRAY, "variant.tip.slow", v.slow));
            tooltip.accept(Tx.t(ChatFormatting.GRAY, "variant.tip.dodge", Math.round(v.dodge * 100f)));
            if (variant == 3) tooltip.accept(Tx.t(ChatFormatting.YELLOW, "variant.tip.zetatech"));
            if (variant == 4) tooltip.accept(Tx.t(ChatFormatting.GOLD, "variant.tip.qiant"));
            tooltip.accept(Tx.t(ChatFormatting.RED, "implant.tip.4"));
        }
        tooltip.accept(Tx.t(ChatFormatting.GOLD, "tooltip.load", Math.round(com.sandevistanmod.data.SandevistanData.sandLoad(variant, tier))));
        tooltip.accept(Tx.t(ChatFormatting.AQUA, "tooltip.needneural"));
    }
}
