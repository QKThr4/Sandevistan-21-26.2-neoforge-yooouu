package com.sandevistanmod.tool;

import com.sandevistanmod.data.Tx;
import com.sandevistanmod.registry.ModRegistries;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sandevistanmod.SandevistanMod;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Extrator de latex: botao direito num tronco DESCASCADO rende 2 latex; o tronco volta a render apos 1 dia do Minecraft. */
public class LatexExtractor extends Item {
    private static final long RECOVER_TICKS = 24000L;

    public LatexExtractor(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        BlockPos pos = ctx.getClickedPos();
        BlockState state = ctx.getLevel().getBlockState(pos);
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        boolean stripped = path.startsWith("stripped_") && (state.is(BlockTags.LOGS) || path.endsWith("_wood") || path.endsWith("_stem") || path.endsWith("_hyphae"));
        if (!stripped) return InteractionResult.PASS;
        if (!(ctx.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        Player p = ctx.getPlayer();
        Data data = Data.get(level);
        long now = level.getGameTime();
        long last = data.map.getOrDefault(pos.asLong(), -RECOVER_TICKS - 1L);
        if (now - last < RECOVER_TICKS) {
            if (p != null) p.sendOverlayMessage(Tx.t(ChatFormatting.YELLOW, "latex.wait"));
            return InteractionResult.CONSUME;
        }
        data.map.put(pos.asLong(), now);
        data.setDirty();
        ItemStack out = new ItemStack(ModRegistries.LATEX.get(), 2);
        if (p == null || !p.getInventory().add(out)) {
            net.minecraft.world.entity.item.ItemEntity ie = new net.minecraft.world.entity.item.ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, out);
            level.addFreshEntity(ie);
        }
        level.playSound(null, pos, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 1.0f, 1.0f);
        if (p != null) ctx.getItemInHand().hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, TooltipDisplay display, Consumer<Component> tip, TooltipFlag flag) {
        tip.accept(Tx.t(ChatFormatting.GRAY, "tooltip.latex_extractor"));
    }

    public static final class Data extends SavedData {
        final Long2LongOpenHashMap map = new Long2LongOpenHashMap();

        public static final Codec<Data> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.LONG.listOf().optionalFieldOf("k", List.of()).forGetter(d -> new ArrayList<>(d.map.keySet())),
                Codec.LONG.listOf().optionalFieldOf("v", List.of()).forGetter(d -> new ArrayList<>(d.map.values()))
        ).apply(i, (k, v) -> {
            Data d = new Data();
            for (int n = 0; n < Math.min(k.size(), v.size()); n++) d.map.put(k.get(n).longValue(), v.get(n).longValue());
            return d;
        }));

        public static final SavedDataType<Data> TYPE = new SavedDataType<>(
                Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "latex"), Data::new, CODEC);

        static Data get(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }
    }
}
