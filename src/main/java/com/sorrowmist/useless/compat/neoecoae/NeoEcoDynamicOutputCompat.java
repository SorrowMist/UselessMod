package com.sorrowmist.useless.compat.neoecoae;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEKey;
import cn.dancingsnow.neoecoae.api.me.ECOCraftingCPU;
import cn.dancingsnow.neoecoae.api.me.output.ECOCraftingOutputClaimRequest;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternCpuStateManager.ExternalCandidate;

public final class NeoEcoDynamicOutputCompat {
    private NeoEcoDynamicOutputCompat() {}

    public static boolean supports(ExternalCandidate job) {
        return job.cpu() instanceof ECOCraftingCPU;
    }

    public static long claim(ExternalCandidate job, AEKey actual, long amount, Actionable mode) {
        var cpu = (ECOCraftingCPU) job.cpu();
        var request = new ECOCraftingOutputClaimRequest(
                job.craftingId(), job.exactExpectedKey(), actual, amount, mode
        );
        var result = cpu.getOutputClaimSink().claimCraftingOutput(request);
        if (!result.accepted() || result.claimedAmount() <= 0L) {
            return 0L;
        }
        if (mode == Actionable.MODULATE) {
            cpu.markDirty();
        }
        return result.claimedAmount();
    }
}
