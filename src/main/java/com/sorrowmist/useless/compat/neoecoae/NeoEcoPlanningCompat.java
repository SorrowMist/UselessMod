package com.sorrowmist.useless.compat.neoecoae;

import appeng.api.networking.crafting.ICraftingPlan;
import cn.dancingsnow.neoecoae.api.me.planning.ECOPlanningResultRegistry;
import net.minecraftforge.fml.ModList;

public final class NeoEcoPlanningCompat {
    private NeoEcoPlanningCompat() {}

    public static boolean shouldPreserveSubmissionPlan(ICraftingPlan plan) {
        var mods = ModList.get();
        return plan != null && mods != null && mods.isLoaded("neoecoae")
                && ECOPlanningResultRegistry.shouldPreserveSubmissionPlan(plan);
    }
}
