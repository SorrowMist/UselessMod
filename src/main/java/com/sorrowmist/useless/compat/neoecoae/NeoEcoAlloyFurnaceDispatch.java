package com.sorrowmist.useless.compat.neoecoae;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import appeng.blockentity.crafting.IMolecularAssemblerSupportedPattern;
import cn.dancingsnow.neoecoae.api.me.provider.ECOBatchDispatchContext;
import cn.dancingsnow.neoecoae.api.me.provider.ECOFastPathDispatchProvider;
import cn.dancingsnow.neoecoae.api.me.provider.ECOIndeterminateBatchException;
import com.sorrowmist.useless.api.crafting.bigint.AlloyFurnaceBigIntegerBatch;
import com.sorrowmist.useless.api.crafting.bigint.AlloyFurnaceBigIntegerTarget;
import com.sorrowmist.useless.content.blockentities.AdvancedAlloyFurnaceBlockEntity;
import com.sorrowmist.useless.content.blockentities.multiblock.MePatternAssemblyBlockEntity;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.AlloyFurnaceBatchScaling;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.CraftingTaskContext;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternCpuStateManager;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternExecution;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.SmartDoublingPatterns;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.function.BooleanSupplier;

/** Native ECO synchronous acceptance. The CPU owns debiting and rolling back all inputs. */
record NeoEcoAlloyFurnaceDispatch(ICraftingProvider provider) implements ECOFastPathDispatchProvider {
    @Override
    public @Nullable Preparation eco$prepareFastPath(ECOBatchDispatchContext context) {
        var machine = eligibleMachine(context);
        if (machine == null) return null;
        var pattern = context.pattern();
        var prototype = context.inputCounters();
        var target = exactTarget(pattern);
        if (target != null) {
            long capacity = target.capacity(pattern, prototype, BigInteger.valueOf(Long.MAX_VALUE))
                    .accepted().longValueExact();
            if (capacity > 0) {
                return new Preparation(capacity, null, false, batch -> liveMachine(context) == machine
                        && !provider.isBusy()
                        && commitWholeBatch(target, pattern, prototype, BigInteger.valueOf(batch.craftCount())), true);
            }
        }
        if (!SmartDoublingPatterns.canScale(pattern)) return null;
        long maximum = AlloyFurnaceBatchScaling.maximumBatchCount(pattern, prototype, dynamicOutputLimit(pattern));
        var limit = AlloyFurnaceBatchScaling.recipeCapacity(machine, pattern, prototype, maximum);
        long capacity = Math.min(limit.logicalMaximum(),
                SmartDoublingPatterns.unwrap(pattern) instanceof IMolecularAssemblerSupportedPattern
                        ? machine.getCraftingPatternCapacity() : limit.singleThreadMaximum());
        if (capacity <= 1) return null;
        return new Preparation(capacity, null, false, batch -> {
            if (liveMachine(context) != machine || provider.isBusy() || batch.craftCount() <= 1) return false;
            var scaled = SmartDoublingPatterns.scale(pattern, batch.craftCount(), context.level());
            var inputs = AlloyFurnaceBatchScaling.scaleInputs(prototype, batch.craftCount());
            return transfer(() -> provider.pushPattern(scaled, inputs));
        });
    }

    @Override
    public @Nullable ExactPreparation eco$prepareExactFastPath(ECOBatchDispatchContext context, BigInteger requested) {
        if (requested.signum() <= 0) return null;
        var machine = eligibleMachine(context);
        if (machine == null) return null;
        var target = exactTarget(context.pattern());
        if (target == null) return null;
        var prototype = context.inputCounters();
        var ticket = target.admit(context.pattern(), prototype, requested, null);
        return ticket == null ? null : new ExactPreparation(ticket.count(), () -> liveMachine(context) == machine
                && !provider.isBusy() && commit(ticket, prototype));
    }

    private @Nullable CraftingTaskContext eligibleMachine(ECOBatchDispatchContext context) {
        // Non-ECO CPU jobs must never take the native ECO dynamic-output dispatch path.
        if (!DynamicPatternCpuStateManager.INSTANCE.hasEcoJob(context.craftingJobId())
                || !context.containerItems().isEmpty()) return null;
        var machine = liveMachine(context);
        var original = SmartDoublingPatterns.unwrap(context.pattern());
        return machine != null && !provider.isBusy() && machine.isTaskExecutionEnabled()
                && provider.getAvailablePatterns().contains(original)
                && SmartDoublingPatterns.reusableInputSlots(original, context.level()).isEmpty() ? machine : null;
    }

    private @Nullable CraftingTaskContext liveMachine(ECOBatchDispatchContext context) {
        var level = context.level();
        if (level == null || level.isClientSide) return null;
        if (provider instanceof AdvancedAlloyFurnaceBlockEntity furnace) {
            return furnace.getLevel() == level && !furnace.isRemoved() && furnace.getMainNode().isActive()
                    ? furnace : null;
        }
        if (provider instanceof MePatternAssemblyBlockEntity assembly) {
            return assembly.getLevel() == level && !assembly.isRemoved() && assembly.getMainNode().isActive()
                    ? assembly.getController() : null;
        }
        return null;
    }

    private @Nullable AlloyFurnaceBigIntegerTarget exactTarget(IPatternDetails pattern) {
        if (!(provider instanceof MePatternAssemblyBlockEntity assembly)
                || SmartDoublingPatterns.unwrap(pattern) != pattern) return null;
        var dynamic = DynamicPatternExecution.resolve(pattern);
        return dynamic != null && dynamic.pattern().usesDynamicOutputs() ? null : assembly.bigIntegerTarget();
    }

    private static long dynamicOutputLimit(IPatternDetails pattern) {
        var dynamic = DynamicPatternExecution.resolve(pattern);
        if (dynamic == null || !dynamic.pattern().usesDynamicOutputs()) return Long.MAX_VALUE;
        var outputs = dynamic.pattern().getOutputs();
        var itemIds = new HashSet<ResourceLocation>();
        long limit = Long.MAX_VALUE / dynamic.copies();
        for (int slot = 0; slot < outputs.length; slot++) {
            if (!dynamic.pattern().isItemIdOutput(slot)) continue;
            var output = outputs[slot];
            if (!(output.what() instanceof AEItemKey key) || !itemIds.add(key.getId()) || output.amount() <= 0) return 0;
            limit = Math.min(limit, Long.MAX_VALUE / dynamic.copies() / output.amount());
        }
        return limit;
    }

    static boolean commitWholeBatch(AlloyFurnaceBigIntegerTarget target, IPatternDetails pattern,
            KeyCounter[] prototype, BigInteger count) {
        var ticket = target.admit(pattern, prototype, count, null);
        return ticket != null && count.equals(ticket.count()) && commit(ticket, prototype);
    }

    private static boolean commit(AlloyFurnaceBigIntegerBatch ticket, KeyCounter[] prototype) {
        return transfer(() -> ticket.commit(prototype));
    }

    private static boolean transfer(BooleanSupplier dispatch) {
        try {
            return dispatch.getAsBoolean();
        } catch (RuntimeException | Error failure) {
            throw new ECOIndeterminateBatchException("Alloy furnace batch acceptance is uncertain", failure);
        }
    }
}
