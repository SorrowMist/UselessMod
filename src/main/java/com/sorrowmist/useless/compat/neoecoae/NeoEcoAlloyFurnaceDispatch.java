package com.sorrowmist.useless.compat.neoecoae;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.KeyCounter;
import cn.dancingsnow.neoecoae.api.me.provider.ECOBatchDispatchContext;
import cn.dancingsnow.neoecoae.api.me.provider.ECOFastPathDispatchProvider;
import cn.dancingsnow.neoecoae.api.me.provider.ECOIndeterminateBatchException;
import com.sorrowmist.useless.api.crafting.bigint.AlloyFurnaceBigIntegerBatch;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.AlloyFurnaceFastPathSupport;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.CraftingTaskContext;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.OmniversalBigIntegerTarget;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.function.BooleanSupplier;

record NeoEcoAlloyFurnaceDispatch(ICraftingProvider provider) implements ECOFastPathDispatchProvider {
    @Override
    public @Nullable Preparation eco$prepareFastPath(ECOBatchDispatchContext context) {
        CraftingTaskContext machine = eligibleMachine(context);
        if (machine == null) {
            return null;
        }
        var pattern = context.pattern();
        KeyCounter[] prototype = context.inputCounters();
        var target = AlloyFurnaceFastPathSupport.exactTarget(provider, machine, pattern);
        if (target != null) {
            long capacity = AlloyFurnaceFastPathSupport.exactCapacity(target, pattern, prototype);
            if (capacity <= 0L) {
                return null;
            }
            return Preparation.exactInputs(capacity, batch -> {
                if (liveMachine(context) != machine || provider.isBusy()) {
                    return false;
                }
                return commitWholeBatch(target, pattern, prototype, batch.craftCount());
            });
        }

        long capacity = AlloyFurnaceFastPathSupport.scaledCapacity(machine, pattern, prototype);
        if (capacity <= 1L) {
            return null;
        }
        return Preparation.stateless(capacity, batch -> {
            long count = batch.craftCount();
            if (liveMachine(context) != machine || provider.isBusy() || count <= 1L
                    || AlloyFurnaceFastPathSupport.scaledCapacity(machine, pattern, prototype) < count) {
                return false;
            }
            return transfer(
                    () -> AlloyFurnaceFastPathSupport.pushScaled(provider, pattern, prototype, count, context.level())
            );
        });
    }

    @Override
    public @Nullable ExactPreparation eco$prepareExactFastPath(ECOBatchDispatchContext context, BigInteger requested) {
        CraftingTaskContext machine = eligibleMachine(context);
        if (machine == null || requested.signum() <= 0) {
            return null;
        }
        var target = AlloyFurnaceFastPathSupport.exactTarget(provider, machine, context.pattern());
        if (target == null) {
            return null;
        }
        KeyCounter[] prototype = context.inputCounters();
        var ticket = target.admit(context.pattern(), prototype, requested, null);
        if (ticket == null) {
            return null;
        }
        return new ExactPreparation(
                ticket.count(),
                () -> liveMachine(context) == machine && !provider.isBusy() && commit(ticket, prototype)
        );
    }

    private @Nullable CraftingTaskContext eligibleMachine(ECOBatchDispatchContext context) {
        if (!context.containerItems().isEmpty()) {
            return null;
        }
        return AlloyFurnaceFastPathSupport.eligibleMachine(
                provider, context.pattern(), context.level(), context.craftingJobId()
        );
    }

    private @Nullable CraftingTaskContext liveMachine(ECOBatchDispatchContext context) {
        return AlloyFurnaceFastPathSupport.liveMachine(provider, context.level());
    }

    private static boolean commit(AlloyFurnaceBigIntegerBatch ticket, KeyCounter[] prototype) {
        return transfer(() -> ticket.commit(prototype));
    }

    static boolean commitWholeBatch(
            OmniversalBigIntegerTarget target,
            IPatternDetails pattern,
            KeyCounter[] prototype,
            long count
    ) {
        var ticket = target.admitFastPath(pattern, prototype, count);
        return ticket != null && ticket.count().longValueExact() == count && commit(ticket, prototype);
    }

    private static boolean transfer(BooleanSupplier dispatch) {
        try {
            return dispatch.getAsBoolean();
        } catch (RuntimeException | Error failure) {
            throw new ECOIndeterminateBatchException("Alloy furnace batch acceptance is uncertain", failure);
        }
    }
}
