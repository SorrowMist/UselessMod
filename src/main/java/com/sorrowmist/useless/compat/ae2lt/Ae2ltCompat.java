package com.sorrowmist.useless.compat.ae2lt;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelCraftingApi;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelCraftingListener;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelJobContext;
import com.sorrowmist.useless.content.blockentities.AdvancedAlloyFurnaceBlockEntity;
import com.sorrowmist.useless.content.blockentities.multiblock.MePatternAssemblyBlockEntity;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.AlloyFurnaceFastPathSupport;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternCpuStateManager;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternExecution;
import net.minecraft.resources.ResourceLocation;

/** AE2LT time-wheel CPU integration for dynamic Useless Mod outputs; the counterpart of NeoEcoCompat. */
public final class Ae2ltCompat {
    public static final ResourceLocation DYNAMIC_OUTPUT_ATTACHMENT =
            new ResourceLocation("useless_mod", "dynamic_component_outputs");

    private static boolean initialized;

    private Ae2ltCompat() {}

    public static synchronized void initialize() {
        if (initialized) {
            return;
        }

        TimeWheelCraftingApi.registerJobAttachment(DYNAMIC_OUTPUT_ATTACHMENT, Ae2ltDynamicJobAttachment::new);
        TimeWheelCraftingApi.registerListener(new Lifecycle());
        TimeWheelCraftingApi.registerDispatchPolicy((job, provider) ->
                !AlloyFurnaceFastPathSupport.isProvider(provider)
                        || !DynamicPatternCpuStateManager.INSTANCE.hasExternalPendingOnGrid(job.grid())
        );
        TimeWheelCraftingApi.registerFastPath(AdvancedAlloyFurnaceBlockEntity.class, Ae2ltAlloyFurnaceFastPath::new);
        TimeWheelCraftingApi.registerFastPath(MePatternAssemblyBlockEntity.class, Ae2ltAlloyFurnaceFastPath::new);
        initialized = true;
    }

    private static final class Lifecycle implements TimeWheelCraftingListener {
        @Override
        public void onJobStarted(TimeWheelJobContext job) {
            DynamicPatternCpuStateManager.INSTANCE.ensureExternalJob(job.craftingJobId(), job.cpu(), job::grid);
        }

        @Override
        public void onPatternDispatched(
                TimeWheelJobContext job,
                IPatternDetails pattern,
                ICraftingProvider provider,
                long copies
        ) {
            if (!AlloyFurnaceFastPathSupport.isProvider(provider)) {
                return;
            }
            var resolved = DynamicPatternExecution.resolve(pattern);
            if (resolved == null || !resolved.pattern().usesDynamicOutputs()) {
                return;
            }
            DynamicPatternCpuStateManager.INSTANCE.bindExternalDispatch(
                    job.craftingJobId(), job.cpu(), job::grid,
                    resolved.pattern(),
                    job.finalOutput() == null ? null : job.finalOutput().what(),
                    Math.multiplyExact(resolved.copies(), copies)
            );
        }

        @Override
        public void onJobFinished(TimeWheelJobContext job, boolean success) {
            DynamicPatternCpuStateManager.INSTANCE.clearExternalJob(job.craftingJobId());
        }
    }
}
