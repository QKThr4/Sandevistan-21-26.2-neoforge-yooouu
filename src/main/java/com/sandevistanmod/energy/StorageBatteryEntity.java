package com.sandevistanmod.energy;

import com.sandevistanmod.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

/** Guarda ate 10.000 FE. Recebe dos geradores e cabos (ate 400 FE/t) e entrega ate 100 FE/t aos carregadores. */
public class StorageBatteryEntity extends BlockEntity {
    public static final int CAP = 10000;
    private static final int IN = 400;
    private static final int OUT = 100;
    private int energy;

    public StorageBatteryEntity(BlockPos pos, BlockState state) {
        super(ModRegistries.STORAGE_BE.get(), pos, state);
    }

    public int energy() {
        return energy;
    }

    public void serverTick() {
        if (level == null || energy <= 0) return;
        int left = Math.min(energy, OUT);
        CableBlock.fromBattery = true;
        try {
            for (Direction d : Direction.values()) {
                if (left <= 0) break;
                BlockPos np = worldPosition.relative(d);
                if (!level.isLoaded(np) || level.getBlockState(np).getBlock() instanceof StorageBatteryBlock) continue;
                EnergyHandler t = level.getCapability(Capabilities.Energy.BLOCK, np, d.getOpposite());
                if (t == null) continue;
                left -= FeStore.give(t, left, false);
            }
        } finally {
            CableBlock.fromBattery = false;
        }
        int sent = Math.min(energy, OUT) - left;
        if (sent > 0) {
            energy -= sent;
            setChanged();
        }
    }

    public final EnergyHandler storage = new FeStore() {
        @Override
        protected int get() {
            return energy;
        }

        @Override
        protected void set(int v) {
            energy = v;
            setChanged();
        }

        @Override
        protected int cap() {
            return CAP;
        }

        @Override
        protected int maxIn() {
            return IN;
        }
    };

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("energy", energy);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        energy = Math.max(0, Math.min(CAP, in.getIntOr("energy", 0)));
    }
}
