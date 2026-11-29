package com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.blockentity.crafting.IMolecularAssemblerSupportedPattern;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/** Bounds and material scaling shared by counted furnace dispatchers. */
public final class AlloyFurnaceBatchScaling {
    private static final BigInteger LONG_MAX = BigInteger.valueOf(Long.MAX_VALUE);

    private AlloyFurnaceBatchScaling() {}

    public static long maximumBatchCount(IPatternDetails pattern, KeyCounter[] prototype, long requested) {
        if (requested <= 0) return 0;
        var execution = SmartDoublingPatterns.resolve(pattern);
        long maximum = Math.min(requested,
                SmartDoublingPatterns.maximumSafeMultiplier(execution.pattern()) / execution.operationsPerPush());
        for (KeyCounter counter : prototype) {
            for (var entry : counter) {
                long amount = entry.getLongValue();
                if (amount < 0) throw new IllegalArgumentException("Crafting input amounts must not be negative");
                if (amount > 0) maximum = Math.min(maximum, Long.MAX_VALUE / amount);
            }
        }
        return maximum;
    }

    public static KeyCounter[] scaleInputs(KeyCounter[] prototype, long count) {
        if (count <= 0) throw new IllegalArgumentException("Crafting batch size must be positive");
        var scaled = new KeyCounter[prototype.length];
        for (int slot = 0; slot < prototype.length; slot++) {
            var target = new KeyCounter();
            for (var entry : prototype[slot]) {
                long amount = entry.getLongValue();
                if (amount < 0) throw new IllegalArgumentException("Crafting input amounts must not be negative");
                target.add(entry.getKey(), Math.multiplyExact(amount, count));
            }
            scaled[slot] = target;
        }
        return scaled;
    }

    public static CapacityLimits recipeCapacity(@Nullable CraftingTaskContext machine,
            IPatternDetails pattern, KeyCounter[] prototype, long arithmeticMaximum) {
        if (arithmeticMaximum <= 0) return CapacityLimits.EMPTY;
        var execution = SmartDoublingPatterns.resolve(pattern);
        IPatternDetails original = execution.pattern();
        if (original instanceof IMolecularAssemblerSupportedPattern || machine == null) {
            return new CapacityLimits(arithmeticMaximum, arithmeticMaximum);
        }
        var recipe = machine.resolveTaskRecipe(pattern, List.of(), List.of(), compactInputs(prototype),
                execution.operationsPerPush());
        if (recipe == null) return CapacityLimits.EMPTY;
        if (original instanceof OmniversalPatternDetails && AlloyFurnaceBigIntegerCrafting.supports(machine)) {
            if (!machine.isTaskRecipeAvailable(recipe)) return CapacityLimits.EMPTY;
            var energy = AlloyFurnaceBigIntegerCrafting.maximumCountForEnergy(machine, recipe);
            if (energy != null && energy.signum() <= 0) return CapacityLimits.EMPTY;
        }
        long manualOperations = SmartDoublingPatterns.manualOperationsPerPattern(recipe, original);
        if (manualOperations <= 0) return CapacityLimits.EMPTY;
        var wrapperOperations = BigInteger.valueOf(execution.operationsPerPush());
        var operations = wrapperOperations.multiply(BigInteger.valueOf(manualOperations));
        var totals = new Object2ObjectLinkedOpenHashMap<AEKey, BigInteger>();
        long maximum;
        if (original instanceof OmniversalPatternDetails
                || original instanceof DynamicComponentPattern dynamic && dynamic.usesDynamicOutputs()) {
            recipe.outputs().forEach(output -> mergeOutput(totals, GenericStack.fromItemStack(output)));
            recipe.outputFluids().forEach(output -> mergeOutput(totals, GenericStack.fromFluidStack(output)));
            recipe.keyOutputs().forEach(output -> mergeOutput(totals, output));
            maximum = limitByOutputs(arithmeticMaximum, totals, operations);
        } else {
            var declared = original.getOutputs();
            for (var output : declared) mergeOutput(totals, output);
            maximum = limitByOutputs(arithmeticMaximum, totals, wrapperOperations);
            if (maximum == 0) return CapacityLimits.EMPTY;
            totals.clear();
            for (var output : recipe.keyOutputs()) {
                boolean alreadyDeclared = false;
                for (var stack : declared) {
                    if (output.what().equals(stack.what())) {
                        alreadyDeclared = true;
                        break;
                    }
                }
                if (!alreadyDeclared) mergeOutput(totals, output);
            }
            maximum = limitByOutputs(maximum, totals, operations);
        }
        if (maximum == 0) return CapacityLimits.EMPTY;
        long parallel = Math.max(1, machine.getTaskParallel(recipe, machine.resolveTaskEffect(recipe)));
        long singleThreadMaximum = BigInteger.valueOf(parallel).divide(operations).longValueExact();
        return singleThreadMaximum == 0 ? CapacityLimits.EMPTY : new CapacityLimits(maximum, singleThreadMaximum);
    }

    private static long limitByOutputs(long maximum, Object2ObjectLinkedOpenHashMap<AEKey, BigInteger> outputs,
            BigInteger operations) {
        for (var amount : outputs.values()) {
            var perCraft = amount.multiply(operations);
            if (perCraft.compareTo(LONG_MAX) > 0) return 0;
            maximum = Math.min(maximum, LONG_MAX.divide(perCraft).longValueExact());
        }
        return maximum;
    }

    private static List<GenericStack> compactInputs(KeyCounter[] prototype) {
        var inputs = new Object2ObjectLinkedOpenHashMap<AEKey, BigInteger>();
        for (KeyCounter counter : prototype) {
            for (var entry : counter) {
                if (entry.getLongValue() > 0) {
                    inputs.merge(entry.getKey(), BigInteger.valueOf(entry.getLongValue()), BigInteger::add);
                }
            }
        }
        var result = new ArrayList<GenericStack>(inputs.size());
        for (var entry : inputs.object2ObjectEntrySet()) {
            var remaining = entry.getValue();
            while (remaining.compareTo(LONG_MAX) > 0) {
                result.add(new GenericStack(entry.getKey(), Long.MAX_VALUE));
                remaining = remaining.subtract(LONG_MAX);
            }
            result.add(new GenericStack(entry.getKey(), remaining.longValueExact()));
        }
        return result;
    }

    private static void mergeOutput(Object2ObjectLinkedOpenHashMap<AEKey, BigInteger> outputs,
            @Nullable GenericStack output) {
        if (output != null && output.amount() > 0) {
            outputs.merge(output.what(), BigInteger.valueOf(output.amount()), BigInteger::add);
        }
    }

    public record CapacityLimits(long logicalMaximum, long singleThreadMaximum) {
        private static final CapacityLimits EMPTY = new CapacityLimits(0, 0);
    }
}
