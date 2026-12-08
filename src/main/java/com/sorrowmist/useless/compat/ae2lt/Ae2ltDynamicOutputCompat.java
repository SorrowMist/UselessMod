package com.sorrowmist.useless.compat.ae2lt;

import appeng.api.config.Actionable;
import appeng.api.networking.crafting.ICraftingCPU;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelCraftingApi;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternCpuStateManager;
import org.jetbrains.annotations.Nullable;

/** Routes dynamic item outputs to the AE2LT job that registered them, mirroring NeoEcoDynamicOutputCompat. */
public final class Ae2ltDynamicOutputCompat {
    private Ae2ltDynamicOutputCompat() {
    }

    public static long claim(@Nullable Object grid, AEKey actualKey, long amount) {
        if (grid == null || !(actualKey instanceof AEItemKey itemKey) || amount <= 0L) {
            return 0L;
        }

        DynamicPatternCpuStateManager manager = DynamicPatternCpuStateManager.INSTANCE;
        DynamicPatternCpuStateManager.EcoCandidate match = null;
        long simulatedAmount = 0L;
        for (var candidate : manager.ae2ltCandidates(grid, itemKey.getId())) {
            if (!(candidate.cpu() instanceof ICraftingCPU cpu)) {
                continue;
            }
            long preview = TimeWheelCraftingApi.claimOutput(cpu, candidate.craftingId(),
                    candidate.exactExpectedKey(), actualKey,
                    Math.min(amount, candidate.remainingAmount()), Actionable.SIMULATE);
            if (preview <= 0L) {
                continue;
            }
            if (match != null) {
                // Two jobs want the same item id: an ambiguous owner must not be guessed.
                return 0L;
            }
            match = candidate;
            simulatedAmount = preview;
        }
        if (match == null) {
            return 0L;
        }

        long committed = TimeWheelCraftingApi.claimOutput((ICraftingCPU) match.cpu(), match.craftingId(),
                match.exactExpectedKey(), actualKey, simulatedAmount, Actionable.MODULATE);
        if (committed <= 0L) {
            return 0L;
        }
        manager.claimAe2ltExact(match.craftingId(), match.exactExpectedKey(), committed);
        return committed;
    }
}
