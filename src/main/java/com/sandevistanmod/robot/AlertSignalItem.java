package com.sandevistanmod.robot;

import com.sandevistanmod.data.Tx;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Sinal de Alerta: nao craftavel (dropa raro dos robos). Usar convoca uma raid de robos em ate 3 ondas. */
public class AlertSignalItem extends Item {
    public AlertSignalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack st = player.getItemInHand(hand);
        if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
            if (RobotRaid.start(sl, sp)) {
                if (!sp.getAbilities().instabuild) st.shrink(1);
                return InteractionResult.CONSUME;
            }
            return InteractionResult.FAIL;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Tx.t(ChatFormatting.RED, "tooltip.signal.1"));
        tooltip.accept(Tx.t(ChatFormatting.GRAY, "tooltip.signal.2"));
    }
}
