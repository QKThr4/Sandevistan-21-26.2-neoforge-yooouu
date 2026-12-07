package com.sandevistanmod.robot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sandevistanmod.SandevistanMod;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Estatua que impede raids de robos numa area de 150x150 blocos (raio 75). */
public class AntiRaidBlock extends Block {
    public static final int RADIUS = 75;

    public AntiRaidBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (level instanceof ServerLevel sl) Data.get(sl).add(pos);
        super.onPlace(state, level, pos, old, moved);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        Data.get(level).remove(pos);
        super.affectNeighborsAfterRemoval(state, level, pos, moved);
    }

    /** True se alguma estatua cobre a posicao (quadrado de 150x150 centrado nela). */
    public static boolean protectedAt(ServerLevel level, BlockPos p) {
        Data d = Data.get(level);
        for (long l : d.set.toLongArray()) {
            BlockPos s = BlockPos.of(l);
            if (Math.abs(s.getX() - p.getX()) <= RADIUS && Math.abs(s.getZ() - p.getZ()) <= RADIUS) return true;
        }
        return false;
    }

    public static final class Data extends SavedData {
        final LongOpenHashSet set = new LongOpenHashSet();

        public static final Codec<Data> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.LONG.listOf().optionalFieldOf("pos", List.of()).forGetter(d -> d.set.longStream().boxed().toList())
        ).apply(i, list -> {
            Data d = new Data();
            d.set.addAll(list);
            return d;
        }));

        public static final SavedDataType<Data> TYPE = new SavedDataType<>(
                Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "antiraid"), Data::new, CODEC);

        static Data get(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }

        void add(BlockPos p) {
            set.add(p.asLong());
            setDirty();
        }

        void remove(BlockPos p) {
            if (set.remove(p.asLong())) setDirty();
        }
    }
}
