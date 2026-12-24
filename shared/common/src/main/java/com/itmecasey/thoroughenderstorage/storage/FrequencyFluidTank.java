package com.itmecasey.thoroughenderstorage.storage;

import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * Shared 256,000 mB backing fluid tank for a single Tank FrequencyKey.
 * Individual tanks clamp insertion to their own StorageTier capacity.
 */
public final class FrequencyFluidTank {
    private final Runnable markDirty;
    private Fluid fluid = Fluids.EMPTY;
    private int amount = 0;
    private Object transactions;

    public FrequencyFluidTank(Runnable markDirty) {
        this.markDirty = markDirty;
    }

    /** The loader's own transaction record for this tank: one per tank, however many blocks share it. */
    @SuppressWarnings("unchecked")
    public <T> T transactions(java.util.function.Supplier<T> create) {
        if (transactions == null) transactions = create.get();
        return (T) transactions;
    }

    /** Puts back an earlier content, when a transfer is called off. */
    public void restore(Fluid fluid, int amount) {
        this.fluid = amount <= 0 ? Fluids.EMPTY : fluid;
        this.amount = Math.max(0, amount);
        markDirty.run();
    }

    public Fluid getFluid() {
        return amount <= 0 ? Fluids.EMPTY : fluid;
    }

    public int getAmount() {
        return fluid == Fluids.EMPTY ? 0 : amount;
    }

    public boolean isEmpty() {
        return getAmount() <= 0;
    }

    public float getFillRatio(StorageTier tier) {
        int cap = tier.tankMillibuckets();
        if (cap <= 0 || isEmpty()) return 0f;
        return Math.min(1.0f, (float) amount / (float) cap);
    }

    public int fill(Fluid resource, int maxFill, StorageTier tier, boolean simulate) {
        if (resource == null || resource == Fluids.EMPTY || maxFill <= 0) {
            return 0;
        }
        int cap = tier.tankMillibuckets();
        if (isEmpty()) {
            int accepted = Math.min(maxFill, cap);
            if (!simulate && accepted > 0) {
                this.fluid = resource;
                this.amount = accepted;
                markDirty.run();
            }
            return accepted;
        }
        if (this.fluid != resource) {
            return 0;
        }
        int space = Math.max(0, cap - this.amount);
        int accepted = Math.min(maxFill, space);
        if (!simulate && accepted > 0) {
            this.amount += accepted;
            markDirty.run();
        }
        return accepted;
    }

    public int drain(int maxDrain, boolean simulate) {
        if (isEmpty() || maxDrain <= 0) {
            return 0;
        }
        int drained = Math.min(maxDrain, this.amount);
        if (!simulate && drained > 0) {
            this.amount -= drained;
            if (this.amount <= 0) {
                this.amount = 0;
                this.fluid = Fluids.EMPTY;
            }
            markDirty.run();
        }
        return drained;
    }

    public int drain(Fluid resource, int maxDrain, boolean simulate) {
        if (resource == null || resource == Fluids.EMPTY || this.fluid != resource) {
            return 0;
        }
        return drain(maxDrain, simulate);
    }

    public void save(CompoundTag tag) {
        tag.putString("Fluid", VersionBridge.Holder.get().getFluidId(getFluid()));
        tag.putInt("Amount", getAmount());
    }

    public void load(CompoundTag tag) {
        VersionBridge vb = VersionBridge.Holder.get();
        String fluidId = vb.readTagString(tag, "Fluid");
        if (fluidId.isEmpty()) {
            this.fluid = Fluids.EMPTY;
            this.amount = 0;
            return;
        }
        Fluid loaded = vb.getFluidById(fluidId);
        int amt = vb.readTagInt(tag, "Amount");
        if (loaded == null || loaded == Fluids.EMPTY || amt <= 0) {
            this.fluid = Fluids.EMPTY;
            this.amount = 0;
        } else {
            this.fluid = loaded;
            this.amount = Math.min(amt, StorageTier.MAX_TANK_MILLIBUCKETS);
        }
    }
}
