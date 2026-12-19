package com.sorrowmist.useless.compat.ae2lt;

import appeng.api.config.Actionable;
import appeng.api.networking.crafting.ICraftingCPU;
import appeng.api.stacks.AEKey;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelCraftingApi;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternCpuStateManager.ExternalCandidate;

public final class Ae2ltDynamicOutputCompat {
    private Ae2ltDynamicOutputCompat() {}

    public static long claim(ExternalCandidate job, AEKey actual, long amount, Actionable mode) {
        if (!(job.cpu() instanceof ICraftingCPU cpu)) {
            return 0L;
        }
        return TimeWheelCraftingApi.claimOutput(cpu, job.craftingId(), job.exactExpectedKey(), actual, amount, mode);
    }
}
