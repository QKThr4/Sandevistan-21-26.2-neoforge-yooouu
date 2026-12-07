package com.sandevistanmod.client;

import com.sandevistanmod.SandevistanMod;
import com.sandevistanmod.data.Tx;
import com.sandevistanmod.tool.ToolMods;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Tooltip dos modulos das ferramentas (as tintas das ferramentas agora ficam em assets/sandevistan/items/*.json). */
public final class ToolClient {
    private ToolClient() {}

    @EventBusSubscriber(modid = SandevistanMod.MODID, value = Dist.CLIENT)
    public static final class Tips {
        @SubscribeEvent
        public static void tip(ItemTooltipEvent e) {
            ItemStack st = e.getItemStack();
            if (st.is(com.sandevistanmod.registry.ModRegistries.ESTATUA_ANTIRAID_ITEM.get())) {
                e.getToolTip().add(Tx.t(ChatFormatting.GRAY, "tooltip.estatua_antiraid"));
                return;
            }
            if (!ToolMods.isModTool(st)) return;
            int used = 0;
            for (int m : ToolMods.getMods(st)) if (m > 0) used++;
            e.getToolTip().add(Tx.t(ChatFormatting.AQUA, "multi.slots", used, ToolMods.SLOTS));
            for (int t = 1; t <= 9; t++) {
                int n = t >= ToolMods.FREEZE ? ToolMods.maxTier(st, t) : ToolMods.power(st, t);
                if (n > 0) e.getToolTip().add(Tx.t(ChatFormatting.GREEN, "tool.mod." + t, n));
            }
            for (ToolMods.Mod m : ToolMods.getModsFull(st)) {
                if (ToolMods.isEnchCode(m.code())) {
                    net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.parse(m.e());
                    e.getToolTip().add(net.minecraft.network.chat.Component.translatable("enchantment." + id.getNamespace() + "." + id.getPath().replace('/', '.'))
                            .append(" ").append(net.minecraft.network.chat.Component.translatable("enchantment.level." + m.l()))
                            .withStyle(ChatFormatting.LIGHT_PURPLE));
                }
            }
        }
    }
}
