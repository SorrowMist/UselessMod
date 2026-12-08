package com.sorrowmist.useless.compat.ae2lt;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.KeyCounter;
import com.moakiee.ae2lt.api.crafting.IndeterminateSubmissionException;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelFastPath;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelJobContext;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.AlloyFurnaceFastPathSupport;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.CraftingTaskContext;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternCpuStateManager;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/** Whole-batch dispatch to alloy furnaces from the AE2LT time-wheel CPU; mirrors NeoEcoAlloyFurnaceDispatch. */
record Ae2ltAlloyFurnaceFastPath(ICraftingProvider provider) implements TimeWheelFastPath {
    @Override
    public long capacity(TimeWheelJobContext job, IPatternDetails pattern, KeyCounter[] oneCopy) {
        CraftingTaskContext machine = eligibleMachine(job, pattern);
        if (machine == null) return 0L;
        var target = AlloyFurnaceFastPathSupport.exactTarget(provider, machine, pattern);
        if (target != null) {
            long capacity = AlloyFurnaceFastPathSupport.exactCapacity(target, pattern, oneCopy);
            if (capacity > 0L) return capacity;
        }
        long capacity = AlloyFurnaceFastPathSupport.scaledCapacity(machine, pattern, oneCopy);
        return capacity > 1L ? capacity : 0L;
    }

    @Override
    public boolean dispatch(TimeWheelJobContext job, IPatternDetails pattern, KeyCounter[] oneCopy, long copies) {
        CraftingTaskContext machine = eligibleMachine(job, pattern);
        if (machine == null || copies <= 0L) return false;
        var target = AlloyFurnaceFastPathSupport.exactTarget(provider, machine, pattern);
        if (target != null && AlloyFurnaceFastPathSupport.exactCapacity(target, pattern, oneCopy) >= copies) {
            var count = BigInteger.valueOf(copies);
            var ticket = target.admit(pattern, oneCopy, count, null);
            if (ticket == null || !count.equals(ticket.count())) return false;
            return transfer(job.craftingJobId(), () -> ticket.commit(oneCopy));
        }
        if (copies <= 1L) return false;
        return transfer(job.craftingJobId(), () -> AlloyFurnaceFastPathSupport.pushScaled(
                provider, pattern, oneCopy, copies, job.level()));
    }

    private @Nullable CraftingTaskContext eligibleMachine(TimeWheelJobContext job, IPatternDetails pattern) {
        if (!DynamicPatternCpuStateManager.INSTANCE.hasAe2ltJob(job.craftingJobId()) || job.level() == null) {
            return null;
        }
        CraftingTaskContext machine = AlloyFurnaceFastPathSupport.liveMachine(provider, job.level());
        return machine != null && AlloyFurnaceFastPathSupport.isEligible(provider, machine, pattern, job.level())
                ? machine : null;
    }

    private static boolean transfer(UUID craftingJobId, BooleanSupplier dispatch) {
        try {
            return dispatch.getAsBoolean();
        } catch (RuntimeException | Error failure) {
            throw new IndeterminateSubmissionException(craftingJobId, failure);
        }
    }
}
