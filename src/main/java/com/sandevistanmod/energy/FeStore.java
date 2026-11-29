package com.sandevistanmod.energy;

import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Base simples de EnergyHandler (FE em int) com rollback por transacao. */
public abstract class FeStore implements EnergyHandler {
    private final SnapshotJournal<Integer> journal = new SnapshotJournal<>() {
        @Override
        protected Integer createSnapshot() {
            return get();
        }

        @Override
        protected void revertToSnapshot(Integer snapshot) {
            set(snapshot);
        }
    };

    protected abstract int get();

    protected abstract void set(int v);

    protected abstract int cap();

    /** Maximo aceito por chamada (0 = nao aceita). */
    protected int maxIn() {
        return 0;
    }

    /** Maximo entregue por chamada (0 = nao entrega). */
    protected int maxOut() {
        return 0;
    }

    /** Chamado depois de aplicar uma entrada. */
    protected void accepted(int n) {}

    @Override
    public long getAmountAsLong() {
        return get();
    }

    @Override
    public long getCapacityAsLong() {
        return cap();
    }

    @Override
    public int insert(int amount, TransactionContext tx) {
        int n = Math.max(0, Math.min(Math.min(amount, maxIn()), cap() - get()));
        if (n > 0) {
            journal.updateSnapshots(tx);
            set(get() + n);
            accepted(n);
        }
        return n;
    }

    @Override
    public int extract(int amount, TransactionContext tx) {
        int n = Math.max(0, Math.min(Math.min(amount, maxOut()), get()));
        if (n > 0) {
            journal.updateSnapshots(tx);
            set(get() - n);
        }
        return n;
    }

    /** Insere de verdade (ou so simula) abrindo uma transacao propria. */
    public static int give(EnergyHandler h, int amount, boolean simulate) {
        try (Transaction tx = Transaction.openRoot()) {
            int n = h.insert(amount, tx);
            if (!simulate) tx.commit();
            return n;
        }
    }

    /** Insere dentro de uma transacao ja aberta. */
    public static int giveIn(EnergyHandler h, int amount, TransactionContext tx) {
        return h.insert(amount, tx);
    }
}
