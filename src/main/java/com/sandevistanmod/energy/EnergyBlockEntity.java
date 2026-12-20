package com.sandevistanmod.energy;

import com.sandevistanmod.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

/** Guarda a energia dos blocos de energia, gera (geradores), empurra FE para os vizinhos e carrega a bateria (carregador). */
public class EnergyBlockEntity extends BlockEntity {
    public static final int BUFFER = 20000;
    public static final int MAX_BURN = 40000;

    public static int buffer(int tier) {
        return BUFFER * Math.max(1, tier);
    }

    public static int chargerIn(int tier) {
        return CHARGER_IN * Math.max(1, tier);
    }

    public int tier() {
        return Math.max(1, EnergyBlock.chargerTier(kind));
    }

    public boolean isCharger() {
        return EnergyBlock.isCharger(kind);
    }

    private int cap() {
        return buffer(tier());
    }

    private final int kind;
    private int energy;
    private int burn;
    private int gen;
    private ItemStack battery = ItemStack.EMPTY;
    private int burnMax;
    private int flow;

    public EnergyBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistries.ENERGY_BE.get(), pos, state);
        this.kind = state.getBlock() instanceof EnergyBlock b ? b.kind() : 0;
    }

    public int energy() {
        return energy;
    }

    public int burn() {
        return burn;
    }

    public int generating() {
        return gen;
    }

    public int burnMax() {
        return burnMax;
    }

    public int flow() {
        return flow;
    }

    public ItemStack battery() {
        return battery;
    }

    public void setBattery(ItemStack st) {
        battery = st;
        setChanged();
    }

    public void addBurn(int t) {
        burn += t;
        setChanged();
    }

    /** O carregador aceita no maximo 5 FE por tick (somando todos os geradores ligados a ele). */
    public static final int CHARGER_IN = 5;

    private long inTick = -1L;
    private int inTaken;
    private int intake;
    private int burnAcc;

    public int intake() {
        return intake;
    }

    /** FE por tick que este gerador PODERIA gerar agora (nao inclui o combustivel; ver combustao em serverTick). */
    private int potential() {
        Level lv = level;
        BlockPos pos = getBlockPos();
        switch (kind) {
            case EnergyBlock.SOLAR:
                if (!lv.isBrightOutside() || !lv.canSeeSky(pos.above())) return 0;
                return lv.isRaining() ? 4 : 10;
            case EnergyBlock.WIND:
                if (!lv.canSeeSky(pos.above())) return 0;
                int g = 3 + Math.min(17, Math.max(0, pos.getY() - 60) / 5);
                return lv.isRaining() ? g + g / 3 : g;
            case EnergyBlock.THERMAL:
                int n = 0;
                for (Direction d : Direction.values()) {
                    if (lv.getFluidState(pos.relative(d)).is(FluidTags.LAVA)) n++;
                }
                return n * 15;
            default:
                return 0;
        }
    }

    /** Quickhack de Interacao: o carregador fica desligado ate este tick de jogo. */
    public long hackedUntil;

    public void serverTick() {
        if (level == null) return;
        int beforeGen = gen;
        int beforeFlow = flow;
        if (isCharger()) {
            long t = level.getGameTime();
            intake = inTick >= t - 1L ? inTaken : 0;
            if (battery.isEmpty() || energy <= 0 || hackedUntil > t) {
                flow = 0;
            } else {
                if (battery.getItem() instanceof BatteryItem) {
                    int acc = 0;
                    for (int i = 0; i < tier() && energy - acc > 0; i++) acc += FeStore.give(new BatteryItem.Storage(battery), energy - acc, false);
                    flow = acc;
                    if (acc > 0) {
                        energy -= acc;
                        setChanged();
                    }
                }
            }
            if (tier() >= 2 && energy > 0 && hackedUntil <= t && level.getGameTime() % 5 == 0 && level instanceof net.minecraft.server.level.ServerLevel sl) {
                for (net.minecraft.server.level.ServerPlayer sp : sl.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class,
                        new net.minecraft.world.phys.AABB(getBlockPos()).inflate(3.0))) {
                    if (energy <= 0) break;
                    if (sp.distanceToSqr(getBlockPos().getX() + 0.5, getBlockPos().getY() + 0.5, getBlockPos().getZ() + 0.5) > 9.0) continue;
                    int moved = com.sandevistanmod.logic.SandevistanLogic.chargeBatteryOnly(sp, Math.min(energy, chargerIn(tier()) * 5));
                    if (moved > 0) {
                        energy -= moved;
                        flow += moved / 5;
                        setChanged();
                    }
                }
            }
        } else if (kind == EnergyBlock.COMBUSTION) {
            // a combustao so queima o combustivel enquanto ha um carregador ligado que aceita a energia
            if (burn <= 0 && !battery.isEmpty() && push(1, true) > 0) {
                int t = level instanceof ServerLevel sl ? sl.fuelValues().burnDuration(battery) : 0;
                if (t > 0) {
                    ItemStack rest = battery.is(Items.LAVA_BUCKET) ? new ItemStack(Items.BUCKET) : ItemStack.EMPTY;
                    battery.shrink(1);
                    if (battery.isEmpty()) battery = rest;
                    burn += t;
                    burnMax = t;
                    setChanged();
                }
            }
            gen = burn > 0 ? 20 : 0;
            flow = gen > 0 ? push(gen, false) : 0;
            // cada tick de combustivel rende 20 FE: queima proporcional ao que foi entregue
            burnAcc += flow;
            while (burnAcc >= 20 && burn > 0) {
                burnAcc -= 20;
                burn--;
                setChanged();
            }
            if (burn <= 0) burnAcc = 0;
        } else {
            gen = potential();
            flow = gen > 0 ? push(gen, false) : 0;
        }
        if (beforeGen != gen || beforeFlow != flow) setChanged();
    }

    /** Retira ate 'max' FE do buffer do carregador (usado pelo implante de inducao). Devolve o que saiu. */
    public int drawForInduction(int max) {
        if (level != null && hackedUntil > level.getGameTime()) return 0;
        int n = Math.max(0, Math.min(max, energy));
        if (n > 0) {
            energy -= n;
            setChanged();
        }
        return n;
    }

    /** Entrega energia aos vizinhos que aceitam (carregadores, ou blocos de outros mods). Devolve quanto foi aceito. */
    private int push(int amount, boolean simulate) {
        int left = amount;
        for (Direction d : Direction.values()) {
            if (left <= 0) break;
            BlockPos np = getBlockPos().relative(d);
            EnergyHandler target = level.getCapability(Capabilities.Energy.BLOCK, np, d.getOpposite());
            if (target == null) continue;
            left -= FeStore.give(target, left, simulate);
        }
        return amount - left;
    }

    /** Capacidade de energia vista pelos blocos vizinhos e por outros mods. So o carregador guarda energia. */
    public EnergyHandler storage() {
        return storage;
    }

    private final EnergyHandler storage = new FeStore() {
        @Override
        protected int get() {
            return isCharger() ? energy : 0;
        }

        @Override
        protected void set(int v) {
            energy = v;
            setChanged();
        }

        @Override
        protected int cap() {
            return isCharger() ? EnergyBlockEntity.this.cap() : 0;
        }

        @Override
        protected int maxIn() {
            if (!isCharger() || level == null) return 0;
            long t = level.getGameTime();
            if (t != inTick) {
                inTick = t;
                inTaken = 0;
            }
            return Math.max(0, chargerIn(tier()) - inTaken);
        }

        @Override
        protected void accepted(int n) {
            inTaken += n;
        }
    };

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !battery.isEmpty()) {
            net.minecraft.world.level.block.Block.popResource(level, pos, battery);
            battery = ItemStack.EMPTY;
        }
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("energy", energy);
        out.putInt("burn", burn);
        out.putInt("burnMax", burnMax);
        if (!battery.isEmpty()) out.store("bat", ItemStack.OPTIONAL_CODEC, battery);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        energy = isCharger() ? Math.max(0, Math.min(cap(), in.getIntOr("energy", 0))) : 0;
        burn = Math.max(0, Math.min(MAX_BURN, in.getIntOr("burn", 0)));
        burnMax = Math.max(0, in.getIntOr("burnMax", 0));
        battery = in.read("bat", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
    }
}
