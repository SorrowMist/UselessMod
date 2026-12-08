package com.sorrowmist.useless.compat.ae2lt;

import appeng.api.networking.IGrid;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelJobAttachment;
import com.moakiee.ae2lt.api.crafting.timewheel.TimeWheelJobContext;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternCpuStateManager;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Supplier;

/** Persists dynamic-output reservations with the AE2LT job. */
final class Ae2ltDynamicJobAttachment implements TimeWheelJobAttachment {
    private final UUID craftingJobId;
    private final Object cpu;
    private final Supplier<@Nullable IGrid> grid;

    Ae2ltDynamicJobAttachment(TimeWheelJobContext context) {
        this.craftingJobId = context.craftingJobId();
        this.cpu = context.cpu();
        this.grid = Ae2ltCompat.grid(context);
        DynamicPatternCpuStateManager.INSTANCE.ensureAe2ltJob(craftingJobId, cpu, grid);
    }

    @Override
    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = DynamicPatternCpuStateManager.INSTANCE.writeAe2ltJob(craftingJobId, registries);
        return tag == null ? new CompoundTag() : tag;
    }

    @Override
    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        if (tag.isEmpty()) {
            DynamicPatternCpuStateManager.INSTANCE.ensureAe2ltJob(craftingJobId, cpu, grid);
        } else {
            DynamicPatternCpuStateManager.INSTANCE.readAe2ltJob(craftingJobId, cpu, grid, tag, registries);
        }
    }

    @Override
    public void clear(boolean success) {
        DynamicPatternCpuStateManager.INSTANCE.clearAe2ltJob(craftingJobId);
    }
}
