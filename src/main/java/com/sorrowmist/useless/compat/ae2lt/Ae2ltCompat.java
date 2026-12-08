package com.sorrowmist.useless.compat.ae2lt;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.ICraftingProvider;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelCraftingApi;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelCraftingListener;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelJobContext;
import com.sorrowmist.useless.content.blockentities.AdvancedAlloyFurnaceBlockEntity;
import com.sorrowmist.useless.content.blockentities.multiblock.MePatternAssemblyBlockEntity;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternCpuStateManager;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternExecution;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/** AE2LT time-wheel CPU integration for dynamic Useless Mod outputs; the counterpart of NeoEcoCompat. */
public final class Ae2ltCompat {
    public static final ResourceLocation DYNAMIC_OUTPUT_ATTACHMENT =
            ResourceLocation.fromNamespaceAndPath("useless_mod", "dynamic_component_outputs");
    private static final String API_CLASS = "com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelCraftingApi";

    private static boolean initialized;
    private static volatile boolean active;

    private Ae2ltCompat() {
    }

    /** No-op on AE2LT releases without the time-wheel API; those keep the generic Thunderbolt path. */
    public static synchronized void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;
        try {
            Class.forName(API_CLASS, false, Ae2ltCompat.class.getClassLoader());
        } catch (ClassNotFoundException unavailable) {
            return;
        }
        Registration.register();
        active = true;
    }

    /** True once the AE2LT time-wheel API is present and registered; gates all API class loading. */
    public static boolean isActive() {
        return active;
    }

    static Supplier<@Nullable IGrid> grid(TimeWheelJobContext job) {
        return job::grid;
    }

    static boolean isUselessProvider(ICraftingProvider provider) {
        return provider instanceof AdvancedAlloyFurnaceBlockEntity
                || provider instanceof MePatternAssemblyBlockEntity;
    }

    /** Separate class so AE2LT API types are only loaded after the presence check above. */
    private static final class Registration {
        static void register() {
            TimeWheelCraftingApi.registerJobAttachment(DYNAMIC_OUTPUT_ATTACHMENT, Ae2ltDynamicJobAttachment::new);
            TimeWheelCraftingApi.registerListener(new Lifecycle());
            TimeWheelCraftingApi.registerDispatchPolicy((job, provider) -> !isUselessProvider(provider)
                    || !DynamicPatternCpuStateManager.INSTANCE.hasAe2ltPendingOnGrid(job.grid()));
            TimeWheelCraftingApi.registerFastPath(AdvancedAlloyFurnaceBlockEntity.class, Ae2ltAlloyFurnaceFastPath::new);
            TimeWheelCraftingApi.registerFastPath(MePatternAssemblyBlockEntity.class, Ae2ltAlloyFurnaceFastPath::new);
        }
    }

    private static final class Lifecycle implements TimeWheelCraftingListener {
        @Override
        public void onJobStarted(TimeWheelJobContext job) {
            DynamicPatternCpuStateManager.INSTANCE.ensureAe2ltJob(job.craftingJobId(), job.cpu(), grid(job));
        }

        @Override
        public void onPatternDispatched(TimeWheelJobContext job, IPatternDetails pattern,
                                        ICraftingProvider provider, long copies) {
            if (!isUselessProvider(provider)) return;
            DynamicPatternExecution.Resolved resolved = DynamicPatternExecution.resolve(pattern);
            if (resolved == null || !resolved.pattern().usesDynamicOutputs()) {
                return;
            }
            DynamicPatternCpuStateManager.INSTANCE.registerAe2ltDispatch(
                    job.craftingJobId(),
                    resolved.pattern(),
                    job.finalOutput() == null ? null : job.finalOutput().what(),
                    Math.multiplyExact(resolved.copies(), copies));
        }

        @Override
        public void onJobFinished(TimeWheelJobContext job, boolean success) {
            DynamicPatternCpuStateManager.INSTANCE.clearAe2ltJob(job.craftingJobId());
        }
    }
}
