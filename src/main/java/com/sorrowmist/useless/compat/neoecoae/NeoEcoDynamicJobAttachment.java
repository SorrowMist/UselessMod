package com.sorrowmist.useless.compat.neoecoae;

import appeng.api.networking.IGrid;
import cn.dancingsnow.neoecoae.api.me.attachment.ECOCraftingJobAttachment;
import cn.dancingsnow.neoecoae.api.me.lifecycle.ECOCraftingJobContext;
import cn.dancingsnow.neoecoae.api.me.lifecycle.ECOCraftingJobResult;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternCpuStateManager;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;
import java.util.function.Supplier;

/** Persists dynamic-output reservations through NeoECOAE's public job attachment API. */
public final class NeoEcoDynamicJobAttachment implements ECOCraftingJobAttachment {
    private final UUID craftingJobId;
    private final Object cpu;
    private final Supplier<IGrid> grid;

    public NeoEcoDynamicJobAttachment(ECOCraftingJobContext context) {
        this.craftingJobId = context.craftingJobId();
        this.cpu = context.cpu();
        this.grid = NeoEcoCompat.grid(context);
        DynamicPatternCpuStateManager.INSTANCE.ensureExternalJob(craftingJobId, cpu, grid);
    }

    @Override
    public ResourceLocation id() {
        return NeoEcoCompat.DYNAMIC_OUTPUT_ATTACHMENT;
    }

    @Override
    public CompoundTag save() {
        // Forge ECO and AE2 persist native NBT without a registry lookup.
        CompoundTag tag = DynamicPatternCpuStateManager.INSTANCE.writeExternalJob(craftingJobId, RegistryAccess.EMPTY);
        return tag == null ? new CompoundTag() : tag;
    }

    @Override
    public void load(CompoundTag tag) {
        // Replace, including an empty attachment: ensureExternalJob alone would retain stale claims.
        DynamicPatternCpuStateManager.INSTANCE.readExternalJob(
                craftingJobId, cpu, grid, tag, RegistryAccess.EMPTY
        );
    }

    @Override
    public void clear(ECOCraftingJobResult result) {
        DynamicPatternCpuStateManager.INSTANCE.clearExternalJob(craftingJobId);
    }
}
