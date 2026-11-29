package com.sandevistanmod.energy;

import com.sandevistanmod.data.SandevistanData;
import com.sandevistanmod.data.Tx;
import com.sandevistanmod.logic.SandevistanLogic;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.function.Consumer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Bateria: a energia guardada e (durabilidade maxima - dano). Botao direito instala no jogador; tambem expoe FE para outros mods. */
public class BatteryItem extends Item {
    private final int type;

    public BatteryItem(Properties properties, int type) {
        super(properties);
        this.type = type;
    }

    public int type() {
        return type;
    }

    public static int energyOf(ItemStack st) {
        return Math.max(0, st.getMaxDamage() - st.getDamageValue());
    }

    /** Bateria vazia do tipo (1 a 5), como sai das bancadas. */
    public static ItemStack empty(Item item) {
        ItemStack st = new ItemStack(item);
        st.setDamageValue(st.getMaxDamage());
        return st;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            ItemStack old = SandevistanLogic.swapBattery(sp, stack, type);
            if (!old.isEmpty()) {
                // a bateria antiga volta para a MAO (se a trocada acabou) ou para o inventario; nunca se perde
                if (stack.isEmpty()) {
                    player.setItemInHand(hand, old);
                    return InteractionResult.SUCCESS;
                }
                sp.getInventory().placeItemBackInInventory(old);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x33CCFF;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Tx.t(ChatFormatting.AQUA, "battery.energy", energyOf(stack), stack.getMaxDamage()));
        tooltip.accept(Tx.t(ChatFormatting.GRAY, "battery.rate", SandevistanData.BAT_RATE[type]));
        tooltip.accept(Tx.t(ChatFormatting.GRAY, "battery.use"));
    }

    /** Armazenamento FE da bateria (capacidade de item), limitado pela velocidade de carga do tipo. */
    public static final class Storage implements EnergyHandler {
        private final ItemStack stack;
        private final int rate;
        private final SnapshotJournal<Integer> journal = new SnapshotJournal<>() {
            @Override
            protected Integer createSnapshot() {
                return stack.getDamageValue();
            }

            @Override
            protected void revertToSnapshot(Integer snapshot) {
                stack.setDamageValue(snapshot);
            }
        };

        public Storage(ItemStack stack) {
            this.stack = stack;
            this.rate = stack.getItem() instanceof BatteryItem b ? SandevistanData.BAT_RATE[b.type] : 100;
        }

        @Override
        public long getAmountAsLong() {
            return energyOf(stack);
        }

        @Override
        public long getCapacityAsLong() {
            return stack.getMaxDamage();
        }

        @Override
        public int insert(int amount, TransactionContext tx) {
            int room = stack.getMaxDamage() - energyOf(stack);
            int n = Math.max(0, Math.min(Math.min(amount, rate), room));
            if (n > 0) {
                journal.updateSnapshots(tx);
                stack.setDamageValue(stack.getDamageValue() - n);
            }
            return n;
        }

        @Override
        public int extract(int amount, TransactionContext tx) {
            int n = Math.max(0, Math.min(amount, energyOf(stack)));
            if (n > 0) {
                journal.updateSnapshots(tx);
                stack.setDamageValue(stack.getDamageValue() + n);
            }
            return n;
        }
    }
}
