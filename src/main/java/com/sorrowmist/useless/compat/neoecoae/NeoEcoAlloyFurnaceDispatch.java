package com.sorrowmist.useless.compat.neoecoae;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.KeyCounter;
import cn.dancingsnow.neoecoae.api.me.provider.ECOBatchDispatchContext;
import cn.dancingsnow.neoecoae.api.me.provider.ECOFastPathDispatchProvider;
import cn.dancingsnow.neoecoae.api.me.provider.ECOIndeterminateBatchException;
import com.sorrowmist.useless.api.crafting.bigint.AlloyFurnaceBigIntegerBatch;
import com.sorrowmist.useless.api.crafting.bigint.AlloyFurnaceBigIntegerTarget;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.AlloyFurnaceFastPathSupport;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.CraftingTaskContext;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternCpuStateManager;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.function.BooleanSupplier;

record NeoEcoAlloyFurnaceDispatch(ICraftingProvider provider) implements ECOFastPathDispatchProvider {
    @Override
    public @Nullable Preparation eco$prepareFastPath(ECOBatchDispatchContext context) {
        CraftingTaskContext machine = eligibleMachine(context);
        if (machine == null) return null;
        var pattern = context.pattern();
        KeyCounter[] prototype = context.inputCounters();
        var target = AlloyFurnaceFastPathSupport.exactTarget(provider, machine, pattern);
        if (target != null) {
            long capacity = AlloyFurnaceFastPathSupport.exactCapacity(target, pattern, prototype);
            if (capacity > 0L) {
                return new Preparation(capacity, null, false, batch -> {
                    if (liveMachine(context) != machine || provider.isBusy()) return false;
                    BigInteger count = BigInteger.valueOf(batch.craftCount());
                    return commitWholeBatch(target, pattern, prototype, count);
                }, true);
            }
        }

        long capacity = AlloyFurnaceFastPathSupport.scaledCapacity(machine, pattern, prototype);
        if (capacity <= 1L) return null;
        return new Preparation(capacity, null, false, batch -> {
            if (liveMachine(context) != machine || provider.isBusy()) return false;
            long count = batch.craftCount();
            if (count <= 1L) return false;
            return transfer(() -> AlloyFurnaceFastPathSupport.pushScaled(
                    provider, pattern, prototype, count, context.level()));
        });
    }

    @Override
    public @Nullable ExactPreparation eco$prepareExactFastPath(ECOBatchDispatchContext context, BigInteger requested) {
        CraftingTaskContext machine = eligibleMachine(context);
        if (machine == null || requested.signum() <= 0) return null;
        var target = AlloyFurnaceFastPathSupport.exactTarget(provider, machine, context.pattern());
        if (target == null) return null;
        KeyCounter[] prototype = context.inputCounters();
        var ticket = target.admit(context.pattern(), prototype, requested, null);
        if (ticket == null) return null;
        return new ExactPreparation(ticket.count(), () -> liveMachine(context) == machine
                && !provider.isBusy() && commit(ticket, prototype));
    }

    private @Nullable CraftingTaskContext eligibleMachine(ECOBatchDispatchContext context) {
        if (!DynamicPatternCpuStateManager.INSTANCE.hasEcoJob(context.craftingJobId())
                || !context.containerItems().isEmpty()) return null;
        CraftingTaskContext machine = liveMachine(context);
        return machine != null && AlloyFurnaceFastPathSupport.isEligible(
                provider, machine, context.pattern(), context.level()) ? machine : null;
    }

    private @Nullable CraftingTaskContext liveMachine(ECOBatchDispatchContext context) {
        return AlloyFurnaceFastPathSupport.liveMachine(provider, context.level());
    }

    private static boolean commit(AlloyFurnaceBigIntegerBatch ticket, KeyCounter[] prototype) {
        return transfer(() -> ticket.commit(prototype));
    }

    static boolean commitWholeBatch(AlloyFurnaceBigIntegerTarget target, IPatternDetails pattern,
            KeyCounter[] prototype, BigInteger count) {
        var ticket = target.admit(pattern, prototype, count, null);
        return ticket != null && count.equals(ticket.count()) && commit(ticket, prototype);
    }

    private static boolean transfer(BooleanSupplier dispatch) {
        try {
            return dispatch.getAsBoolean();
        } catch (RuntimeException | Error failure) {
            throw new ECOIndeterminateBatchException("Alloy furnace batch acceptance is uncertain", failure);
        }
    }
}
