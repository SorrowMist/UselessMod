package com.sorrowmist.useless.compat.ae2lt;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.KeyCounter;
import com.moakiee.ae2lt.api.crafting.IndeterminateSubmissionException;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelFastPath;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelJobContext;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.AlloyFurnaceFastPathSupport;

import java.util.UUID;
import java.util.function.BooleanSupplier;

/** Whole-batch dispatch to alloy furnaces from the AE2LT time-wheel CPU; mirrors NeoEcoAlloyFurnaceDispatch. */
record Ae2ltAlloyFurnaceFastPath(ICraftingProvider provider) implements TimeWheelFastPath {
    @Override
    public long capacity(TimeWheelJobContext job, IPatternDetails pattern, KeyCounter[] oneCopy) {
        var machine = AlloyFurnaceFastPathSupport.eligibleMachine(
                provider, pattern, job.level(), job.craftingJobId()
        );
        if (machine == null) {
            return 0L;
        }
        var target = AlloyFurnaceFastPathSupport.exactTarget(provider, machine, pattern);
        if (target != null) {
            return AlloyFurnaceFastPathSupport.exactCapacity(target, pattern, oneCopy);
        }
        long capacity = AlloyFurnaceFastPathSupport.scaledCapacity(machine, pattern, oneCopy);
        return capacity > 1L ? capacity : 0L;
    }

    @Override
    public boolean dispatch(TimeWheelJobContext job, IPatternDetails pattern, KeyCounter[] oneCopy, long copies) {
        var machine = AlloyFurnaceFastPathSupport.eligibleMachine(
                provider, pattern, job.level(), job.craftingJobId()
        );
        if (machine == null || copies <= 0L) {
            return false;
        }
        var target = AlloyFurnaceFastPathSupport.exactTarget(provider, machine, pattern);
        if (target != null) {
            var ticket = target.admitFastPath(pattern, oneCopy, copies);
            return ticket != null && transfer(job.craftingJobId(), () -> ticket.commit(oneCopy));
        }
        if (copies <= 1L || AlloyFurnaceFastPathSupport.scaledCapacity(machine, pattern, oneCopy) < copies) {
            return false;
        }
        return transfer(
                job.craftingJobId(),
                () -> AlloyFurnaceFastPathSupport.pushScaled(provider, pattern, oneCopy, copies, job.level())
        );
    }

    private static boolean transfer(UUID craftingJobId, BooleanSupplier dispatch) {
        try {
            return dispatch.getAsBoolean();
        } catch (RuntimeException | Error failure) {
            throw new IndeterminateSubmissionException(craftingJobId, failure);
        }
    }
}
