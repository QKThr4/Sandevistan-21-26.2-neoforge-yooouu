package com.sandevistanmod.logic;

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

/** Chip de Quickhack: botao direito com o Deck de Quickhack implantado instala o hack (ele aparece na roleta de habilidades). */
public class QuickhackItem extends Item {
    private final int hack;

    public QuickhackItem(Properties properties, int hack) {
        super(properties);
        this.hack = hack;
    }

    public int hack() {
        return hack;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack st = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            if (player.isShiftKeyDown()) {
                if (Quickhack.remove(sp, hack)) st.grow(1);
            } else if (Quickhack.install(sp, hack)) {
                st.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tip, TooltipFlag flag) {
        tip.accept(Tx.t(ChatFormatting.AQUA, "tooltip.quickhack." + Quickhack.KEYS[hack]));
        tip.accept(Tx.t(ChatFormatting.GRAY, "tooltip.quickhack.stats", Quickhack.COST[hack], (int) Quickhack.CD[hack], Quickhack.MIN_TIER[hack]));
        tip.accept(Tx.t(ChatFormatting.DARK_GRAY, "tooltip.quickhack.use"));
    }
}
