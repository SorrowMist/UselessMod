package com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.crafting.pattern.AEProcessingPattern;
import com.sorrowmist.useless.compat.forge1201.component.ComponentAccess;
import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeCatalog;
import com.sorrowmist.useless.core.component.OmniversalPatternData;
import com.sorrowmist.useless.core.component.UComponents;
import com.sorrowmist.useless.init.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/** Rebuilds a single stored pattern only on request from the repair command. */
public final class OmniversalPatternRepair {
    private OmniversalPatternRepair() {
    }

    public static boolean needsRepair(ItemStack stack, Level level) {
        if (stack == null || stack.isEmpty() || level == null
                || !stack.is(ModItems.OMNIVERSAL_PATTERN.get())) {
            return false;
        }
        try {
            if (!(PatternDetailsHelper.decodePattern(stack, level) instanceof OmniversalPatternDetails)) {
                return true;
            }
        } catch (RuntimeException exception) {
            return true;
        }
        return OmniversalPatternEncoding.isStale(stack, level);
    }

    /** Try the saved inputs and concrete outputs first; only replace them if no longer usable. */
    public static ItemStack rebuild(ItemStack stack, Level level) {
        if (stack == null || stack.isEmpty() || level == null
                || !stack.is(ModItems.OMNIVERSAL_PATTERN.get())) {
            return ItemStack.EMPTY;
        }
        OmniversalPatternData data = ComponentAccess.get(stack, UComponents.OMNIVERSAL_PATTERN_DATA.get());
        if (data == null) return ItemStack.EMPTY;

        try {
            AEProcessingPattern source = OmniversalPatternEncoding.readProcessingPayload(stack);
            AlloyFurnaceRecipeCatalog.Entry current = resolveEntryByRecipeId(level, data);
            ItemStack rebuilt = ItemStack.EMPTY;
            if (current != null) {
                // The stored outputs may include a concrete prediction or another player-selected subtype.
                rebuilt = OmniversalPatternEncoding.reencodeExisting(stack, source, current, level);
                if (rebuilt.isEmpty()) rebuilt = OmniversalPatternEncoding.reencodeFromRecipe(current, level);
            }
            if (rebuilt.isEmpty() && source != null) {
                var fallback = resolveEntry(data, source, level).orElse(null);
                if (fallback != null && fallback != current) {
                    rebuilt = OmniversalPatternEncoding.reencodeExisting(stack, source, fallback, level);
                }
            }
            if (!rebuilt.isEmpty()) rebuilt.setCount(stack.getCount());
            return rebuilt;
        } catch (RuntimeException exception) {
            // One malformed or unencodable pattern must not abort a whole grid scan.
            return ItemStack.EMPTY;
        }
    }

    /** Prefer a unique match in the recorded source; only look globally if that source has none. */
    static AlloyFurnaceRecipeCatalog.Entry resolveEntryByRecipeId(Level level, OmniversalPatternData data) {
        var recipeId = data.recipeId();
        AlloyFurnaceRecipeCatalog.Entry match = null;
        for (var entry : AlloyFurnaceRecipeCatalog.entries(level, data.sourceId())) {
            if (!recipeId.equals(entry.identity().recipeId())) continue;
            if (match != null) return null;
            match = entry;
        }
        if (match != null) return match;
        for (var entry : AlloyFurnaceRecipeCatalog.entries(level)) {
            if (!recipeId.equals(entry.identity().recipeId())) continue;
            if (match != null) return null;
            match = entry;
        }
        return match;
    }

    private static Optional<AlloyFurnaceRecipeCatalog.Entry> resolveEntry(
            OmniversalPatternData data, AEProcessingPattern source, Level level) {
        Optional<AlloyFurnaceRecipeCatalog.Entry> entry =
                data.version() < OmniversalPatternData.TAG_INPUT_VERSION
                        ? AlloyFurnaceRecipeCatalog.resolveLegacyPattern(
                                level, data.sourceId(), data.identity(), source, data.version())
                        : AlloyFurnaceRecipeCatalog.resolvePattern(
                                level, data.sourceId(), data.identity(), source);
        if (entry.isPresent()) return entry;

        entry = AlloyFurnaceRecipeCatalog.resolve(level, data.sourceId(), data.identity());
        if (entry.isPresent()) return entry;

        entry = AlloyFurnaceRecipeCatalog.resolve(level, data.identity());
        if (entry.isPresent()) return entry;

        // Content fallback also allows a legacy pattern to omit secondary outputs.
        return selectBest(AlloyFurnaceRecipeCatalog.findPatternCandidates(level, source, true));
    }

    /** Prefer more molds, then sort by recipe id for a deterministic tie-break. */
    private static Optional<AlloyFurnaceRecipeCatalog.Entry> selectBest(
            List<AlloyFurnaceRecipeCatalog.Entry> candidates) {
        AlloyFurnaceRecipeCatalog.Entry best = null;
        for (var candidate : candidates) {
            if (candidate == null || candidate.recipe() == null) continue;
            if (best == null || compareEntries(candidate, best) < 0) best = candidate;
        }
        return Optional.ofNullable(best);
    }

    private static int compareEntries(AlloyFurnaceRecipeCatalog.Entry left,
                                      AlloyFurnaceRecipeCatalog.Entry right) {
        int molds = Integer.compare(right.recipe().molds().size(), left.recipe().molds().size());
        if (molds != 0) return molds;
        return left.identity().recipeId().compareTo(right.identity().recipeId());
    }
}
