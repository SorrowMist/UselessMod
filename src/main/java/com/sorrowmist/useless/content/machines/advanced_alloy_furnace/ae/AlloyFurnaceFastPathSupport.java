package com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import appeng.blockentity.crafting.IMolecularAssemblerSupportedPattern;
import com.sorrowmist.useless.api.crafting.bigint.AlloyFurnaceBigIntegerTarget;
import com.sorrowmist.useless.content.blockentities.AdvancedAlloyFurnaceBlockEntity;
import com.sorrowmist.useless.content.blockentities.multiblock.MePatternAssemblyBlockEntity;
import com.sorrowmist.useless.content.blockentities.multiblock.MultiblockAlloyFurnaceCoreBlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.HashSet;

/** CPU-neutral whole-batch helpers shared by the NeoECOAE and AE2LT fast paths. */
public final class AlloyFurnaceFastPathSupport {
    private AlloyFurnaceFastPathSupport() {
    }

    /** The machine behind {@code provider} when it is loaded, active and on {@code level}. */
    public static @Nullable CraftingTaskContext liveMachine(ICraftingProvider provider, @Nullable Level level) {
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

    /** Patterns this provider serves whose inputs are all consumed (no reusable tools). */
    public static boolean isEligible(ICraftingProvider provider, CraftingTaskContext machine,
                                     IPatternDetails pattern, Level level) {
        IPatternDetails original = SmartDoublingPatterns.unwrap(pattern);
        return !provider.isBusy() && machine.isTaskExecutionEnabled()
                && provider.getAvailablePatterns().contains(original)
                && SmartDoublingPatterns.reusableInputSlots(original, level).isEmpty();
    }

    /** Multiblock bigint target for raw patterns without dynamic outputs, otherwise {@code null}. */
    public static @Nullable OmniversalBigIntegerTarget exactTarget(ICraftingProvider provider,
                                                                  CraftingTaskContext machine,
                                                                  IPatternDetails pattern) {
        var dynamic = DynamicPatternExecution.resolve(pattern);
        if (!(provider instanceof MePatternAssemblyBlockEntity assembly)
                || !(machine instanceof MultiblockAlloyFurnaceCoreBlockEntity core)
                || SmartDoublingPatterns.unwrap(pattern) != pattern
                || (dynamic != null && dynamic.pattern().usesDynamicOutputs())) return null;
        return assembly.getController() == core ? core.bigIntegerTarget() : null;
    }

    public static long exactCapacity(AlloyFurnaceBigIntegerTarget target, IPatternDetails pattern,
                                     KeyCounter[] prototype) {
        return target.capacity(pattern, prototype, BigInteger.valueOf(Long.MAX_VALUE))
                .accepted().longValueExact();
    }

    /** How many copies one scaled push may carry; {@code <= 1} means scaling does not help. */
    public static long scaledCapacity(CraftingTaskContext machine, IPatternDetails pattern, KeyCounter[] prototype) {
        if (!SmartDoublingPatterns.canScale(pattern)) return 0L;
        long maximum = AlloyFurnaceBatchScaling.maximumBatchCount(pattern, prototype, dynamicOutputLimit(pattern));
        var capacity = AlloyFurnaceBatchScaling.recipeCapacity(machine, pattern, prototype, maximum);
        if (SmartDoublingPatterns.unwrap(pattern) instanceof IMolecularAssemblerSupportedPattern) {
            return Math.min(capacity.logicalMaximum(), machine.getCraftingPatternCapacity());
        }
        return Math.min(capacity.logicalMaximum(), capacity.singleThreadMaximum());
    }

    /** Pushes {@code count} copies as one scaled pattern. */
    public static boolean pushScaled(ICraftingProvider provider, IPatternDetails pattern, KeyCounter[] prototype,
                                     long count, Level level) {
        var scaled = SmartDoublingPatterns.scale(pattern, count, level);
        var inputs = AlloyFurnaceBatchScaling.scaleInputs(prototype, count);
        return provider.pushPattern(scaled, inputs);
    }

    private static long dynamicOutputLimit(IPatternDetails pattern) {
        var dynamic = DynamicPatternExecution.resolve(pattern);
        if (dynamic == null || !dynamic.pattern().usesDynamicOutputs()) return Long.MAX_VALUE;
        var outputs = dynamic.pattern().getOutputs();
        var itemIds = new HashSet<ResourceLocation>();
        long limit = Long.MAX_VALUE / dynamic.copies();
        for (int slot = 0; slot < outputs.size(); slot++) {
            if (!dynamic.pattern().isItemIdOutput(slot)) continue;
            var output = outputs.get(slot);
            if (!(output.what() instanceof AEItemKey key) || !itemIds.add(key.getId()) || output.amount() <= 0L) {
                return 0L;
            }
            limit = Math.min(limit, Long.MAX_VALUE / dynamic.copies() / output.amount());
        }
        return limit;
    }
}
