package com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.storage.MEStorage;
import appeng.api.stacks.AEItemKey;
import com.sorrowmist.useless.compat.ae2lt.Ae2ltDynamicOutputCompat;
import com.sorrowmist.useless.compat.neoecoae.NeoEcoDynamicOutputCompat;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternCpuStateManager.ExternalCandidate;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Claim dynamic outputs once per key before splitting the balance into ME storage transfers. */
public final class GridOutputTarget implements CraftingAeOutputTarget {

    private final @Nullable IGrid grid;
    private final MEStorage storage;
    private final IActionSource source;
    /** 构造时判定一次即可：模块是否加载在整个运行期不变。 */
    private final boolean ecoCompatLoaded;
    private final boolean lightningLoaded;

    public GridOutputTarget(@Nullable IGrid grid, @NotNull MEStorage storage, @NotNull IActionSource source) {
        this.grid = grid;
        this.storage = storage;
        this.source = source;
        this.ecoCompatLoaded = ModList.get().isLoaded("neoecoae");
        this.lightningLoaded = ModList.get().isLoaded("ae2lt");
    }

    @Override
    public boolean supportsClaimHoisting() {
        return ecoCompatLoaded || lightningLoaded;
    }

    @Override
    public long claim(@NotNull AEKey key, long totalAmount) {
        if (grid == null || !(key instanceof AEItemKey item) || totalAmount <= 0L) {
            return 0L;
        }

        var manager = DynamicPatternCpuStateManager.INSTANCE;
        ExternalCandidate match = null;
        long simulated = 0L;
        for (var candidate : manager.externalCandidates(grid, item.getId())) {
            long offered = Math.min(totalAmount, candidate.remainingAmount());
            long preview = claim(candidate, key, offered, Actionable.SIMULATE);
            if (preview <= 0L) {
                continue;
            }
            if (match != null || preview > offered) {
                return 0L;
            }
            match = candidate;
            simulated = preview;
        }
        if (match == null) {
            return 0L;
        }

        long accepted = claim(match, key, simulated, Actionable.MODULATE);
        if (accepted > 0L) {
            manager.claimExternalExact(match.craftingId(), match.exactExpectedKey(), accepted);
        }
        return accepted;
    }

    private long claim(ExternalCandidate candidate, AEKey actual, long amount, Actionable mode) {
        if (ecoCompatLoaded && NeoEcoDynamicOutputCompat.supports(candidate)) {
            return NeoEcoDynamicOutputCompat.claim(candidate, actual, amount, mode);
        }
        return lightningLoaded ? Ae2ltDynamicOutputCompat.claim(candidate, actual, amount, mode) : 0L;
    }

    @Override
    public long insertRaw(@NotNull AEKey key, long amount) {
        if (key == null || amount <= 0L) {
            return 0L;
        }
        return this.storage.insert(key, amount, Actionable.MODULATE, this.source);
    }

    /** 认领 + 存储插入，与拆分前的内联实现逐字等价。 */
    @Override
    public long insert(@NotNull AEKey key, long amount) {
        if (key == null || amount <= 0L) {
            return 0L;
        }
        long claimed = claim(key, amount);
        long accepted = Math.min(amount, claimed);
        long remaining = amount - accepted;
        if (remaining <= 0L) {
            return amount;
        }
        return accepted + insertRaw(key, remaining);
    }
}
