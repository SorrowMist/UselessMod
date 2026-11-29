package com.sorrowmist.useless.content.recipe;

import com.sorrowmist.useless.utils.RateLimitedLogger;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.google.common.base.Stopwatch;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.AdvancedAlloyFurnacePatternResolver;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicComponentPattern;
import com.sorrowmist.useless.core.component.OmniversalPatternData;
import com.sorrowmist.useless.core.config.ConfigManager;
import com.sorrowmist.useless.content.recipe.adapters.RecipeAdapterCompatRegistry;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import com.sorrowmist.useless.compat.forge1201.recipe.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;

/** Server/client recipe directory used by JEI, the encoder and pattern validation. */
public final class AlloyFurnaceRecipeCatalog {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<Object, Snapshot> CACHE = java.util.Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Object> BUILD_LOCKS = java.util.Collections.synchronizedMap(new WeakHashMap<>());
    /**
     * Client and integrated-server levels live in the same JVM but have different recipe managers.
     * Their cache generations must therefore be independent: a client recipe update must not make
     * the server catalog look stale while a pattern is being encoded.
     */
    private static final Map<Object, Long> GENERATIONS = new WeakHashMap<>();
    private static final AtomicInteger CURRENT_RECIPE_COUNT = new AtomicInteger();
    private static final AtomicLong GENERATION = new AtomicLong();
    /**
     * 直接枚举结果、不走 {@code convertAll} 的合成型适配器。
     *
     * <p>以前用两个完整的类名字符串比较，后来改成按类名清单匹配：清单只存字符串，不持有类引用，
     * 所以对应模组缺失时也不会触发链接错误。</p>
     */
    private static final Set<String> SYNTHETIC_ADAPTER_CLASSES = Set.of(
            "com.sorrowmist.useless.content.recipe.adapters.mysticalagriculture.SeedEssenceRecipeAdapter",
            "com.sorrowmist.useless.content.recipe.adapters.ae.ae2cs.CrystalGrowthRecipeAdapter");

    private AlloyFurnaceRecipeCatalog() {
    }

    public record Entry(AlloyFurnaceRecipeIdentity identity, AdvancedAlloyFurnaceRecipe recipe, String sourceId) {
        public Entry {
            sourceId = RecipeSourceIds.normalize(sourceId);
        }

        public Entry(AlloyFurnaceRecipeIdentity identity, AdvancedAlloyFurnaceRecipe recipe) {
            this(identity, recipe, RecipeSourceIds.UNKNOWN);
        }
    }

    public static List<Entry> entries(Level level) {
        Snapshot snapshot = snapshotForQuery(level);
        return snapshot == null ? List.of() : snapshot.entries;
    }

    public static List<Entry> entries(Level level, String sourceId) {
        Snapshot snapshot = snapshotForQuery(level);
        return snapshot == null ? List.of()
                : snapshot.bySource.getOrDefault(RecipeSourceIds.normalize(sourceId), List.of());
    }

    /** Builds and publishes the immutable current-generation snapshot synchronously. */
    public static void prewarm(Level level) {
        if (level != null) snapshot(level);
    }

    /**
     * 返回当前世代快照是否已构建完成、可供查询。
     *
     * <p>供调用方判断「此刻能否安全消费目录」——例如客户端要在目录就绪后再刷新 JEI 展示，
     * 以及延迟任务要在目录就绪后再解码样板，避免在构建完成前读到空列表。</p>
     */
    public static boolean isReady(Level level) {
        return level != null && snapshotIfReady(level) != null;
    }

    public static List<AdvancedAlloyFurnaceRecipe> recipes(Level level) {
        return entries(level).stream().map(Entry::recipe).toList();
    }

    /** Returns the number of unique recipes in the most recently built catalog snapshot. */
    public static int currentRecipeCount() {
        return CURRENT_RECIPE_COUNT.get();
    }

    /**
     * Returns whether the stack is used as a mold by any recipe currently
     * exposed through the shared alloy-furnace recipe directory.
     */
    public static boolean isKnownMold(Level level, ItemStack stack) {
        if (level == null || stack == null || stack.isEmpty()) return false;

        Snapshot snapshot = snapshotForQuery(level);
        if (snapshot == null) return false;
        AEItemKey key = AEItemKey.of(stack);
        if (key == null) return false;
        Boolean cached = snapshot.knownMoldCache.get(key);
        if (cached != null) return cached;

        boolean result = isKnownMoldInEntries(stack, snapshot.entries);
        snapshot.knownMoldCache.put(key, result);
        return result;
    }

    private static boolean isKnownMoldInEntries(ItemStack stack, List<Entry> entries) {
        for (Entry entry : entries) {
            AdvancedAlloyFurnaceRecipe recipe = entry.recipe();
            if (recipe == null) continue;
            for (var mold : recipe.molds()) {
                if (mold != null && !mold.isEmpty() && AdapterUtils.matchesMold(mold, stack)) {
                    return true;
                }
            }
        }
        return false;
    }

    static boolean isKnownMold(ItemStack stack, Iterable<AdvancedAlloyFurnaceRecipe> recipes) {
        if (stack == null || stack.isEmpty() || recipes == null) return false;
        for (AdvancedAlloyFurnaceRecipe recipe : recipes) {
            if (recipe == null) continue;
            for (var mold : recipe.molds()) {
                if (mold != null && !mold.isEmpty() && AdapterUtils.matchesMold(mold, stack)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static Optional<Entry> resolve(Level level, AlloyFurnaceRecipeIdentity identity) {
        if (level == null || identity == null) return Optional.empty();
        Snapshot snapshot = snapshotIfReady(level);
        if (snapshot == null) return Optional.empty();
        Entry resolved = snapshot.byIdentity.get(identity);
        return Optional.ofNullable(resolved);
    }

    /** Resolves by source first, retaining the all-source path for old metadata and unknown sources. */
    public static Optional<Entry> resolve(
            Level level, String sourceId, AlloyFurnaceRecipeIdentity identity) {
        if (level == null || identity == null) return Optional.empty();
        String normalizedSource = RecipeSourceIds.normalize(sourceId);
        if (RecipeSourceIds.UNKNOWN.equals(normalizedSource)) return resolve(level, identity);
        Snapshot snapshot = snapshotIfReady(level);
        if (snapshot == null) return Optional.empty();
        Entry resolved = snapshot.bySourceAndRecipeId
                .getOrDefault(new SourceRecipeKey(normalizedSource, identity.recipeId()), List.of())
                .stream()
                .filter(entry -> entry.identity().equals(identity))
                .findFirst()
                .orElse(null);
        return resolved == null ? resolve(level, identity) : Optional.of(resolved);
    }

    /**
     * Resolves a pattern binding when the stored fingerprint differs across the client/server
     * boundary but the recipe id and encoded processing contents identify exactly one current recipe.
     * The exact identity remains the first choice; the fallback is deliberately unique-only so two
     * recipes sharing a pattern cannot silently acquire the wrong mold.
     */
    public static Optional<Entry> resolvePattern(
            Level level, AlloyFurnaceRecipeIdentity identity, IPatternDetails pattern) {
        if (level == null || identity == null || pattern == null) return Optional.empty();

        Optional<Entry> exact = resolve(level, identity);
        if (exact.isPresent()) return exact;

        Snapshot snapshot = snapshotIfReady(level);
        if (snapshot == null) return Optional.empty();
        Set<Integer> componentAgnosticOutputs = componentAgnosticOutputSlots(pattern, level, null);
        List<Entry> candidates = snapshot.byRecipeId
                .getOrDefault(identity.recipeId(), List.of())
                .stream()
                .filter(entry -> matchesPattern(
                        entry.recipe(), pattern, componentAgnosticOutputs, true))
                .toList();
        if (candidates.size() != 1) {
            // A pattern encoded on the other side of a client/server boundary can carry the same
            // item output with a different component patch (or a legacy encoder can omit a
            // secondary output). The recipe id is already bound by the JEI selection, so use a
            // component-insensitive shape check only when the normal exact candidate search found
            // none. This still refuses ambiguous ids and never turns an unrelated pattern into a
            // recipe binding.
            if (!candidates.isEmpty()) {
                return Optional.empty();
            }
            List<Entry> shapeCandidates = snapshot.byRecipeId
                    .getOrDefault(identity.recipeId(), List.of())
                    .stream()
                    .filter(entry -> ignoresItemOutputComponents(entry.recipe(), componentAgnosticOutputs)
                            && matchesPatternShape(entry.recipe(), pattern))
                    .toList();
            candidates = shapeCandidates;
        }
        if (candidates.size() != 1) return Optional.empty();

        Entry compatible = candidates.get(0);
        snapshot.compatibilityAliases.putIfAbsent(identity, compatible);
        return Optional.of(compatible);
    }

    public static Optional<Entry> resolvePattern(
            Level level, String sourceId, AlloyFurnaceRecipeIdentity identity, IPatternDetails pattern) {
        if (level == null || identity == null || pattern == null) return Optional.empty();
        String normalizedSource = RecipeSourceIds.normalize(sourceId);
        if (RecipeSourceIds.UNKNOWN.equals(normalizedSource)) {
            return resolvePattern(level, identity, pattern);
        }
        Optional<Entry> exact = resolve(level, normalizedSource, identity);
        if (exact.isPresent()) return exact;
        Snapshot snapshot = snapshotIfReady(level);
        if (snapshot == null) return Optional.empty();
        Set<Integer> componentAgnosticOutputs = componentAgnosticOutputSlots(pattern, level, normalizedSource);
        List<Entry> candidates = snapshot.bySourceAndRecipeId
                .getOrDefault(new SourceRecipeKey(normalizedSource, identity.recipeId()), List.of())
                .stream()
                .filter(entry -> matchesPattern(
                        entry.recipe(), pattern, componentAgnosticOutputs, true))
                .toList();
        if (candidates.size() == 1) return Optional.of(candidates.get(0));
        return resolvePattern(level, identity, pattern);
    }

    /**
     * Version-one patterns used representation-sensitive fingerprints. Accept
     * them only when their recipe id and encoded processing contents identify
     * exactly one current recipe, then cache that old identity as an alias.
     */
    public static Optional<Entry> resolveLegacyPattern(
            Level level, AlloyFurnaceRecipeIdentity legacyIdentity, IPatternDetails pattern) {
        return resolveLegacyPattern(level, legacyIdentity, pattern, 1);
    }

    public static Optional<Entry> resolveLegacyPattern(
            Level level, AlloyFurnaceRecipeIdentity legacyIdentity, IPatternDetails pattern, int version) {
        if (level == null || legacyIdentity == null || pattern == null) return Optional.empty();
        Snapshot snapshot = snapshotIfReady(level);
        if (snapshot == null) return Optional.empty();
        Entry cached = snapshot.byIdentity.get(legacyIdentity);
        if (cached != null) return Optional.of(cached);
        cached = snapshot.compatibilityAliases.get(legacyIdentity);
        if (cached != null) return Optional.of(cached);
        if (snapshot.legacyMisses.contains(legacyIdentity)) return Optional.empty();

        Entry match = null;
        for (Entry entry : snapshot.byRecipeId.getOrDefault(legacyIdentity.recipeId(), List.of())) {
            boolean validLegacyIdentity = level.isClientSide
                    ? matchesPattern(entry.recipe, pattern)
                    : legacyFingerprint(entry.recipe, level, version)
                            .equals(legacyIdentity.fingerprint());
            if (!validLegacyIdentity) continue;
            if (match != null) {
                snapshot.legacyMisses.add(legacyIdentity);
                return Optional.empty();
            }
            match = entry;
        }
        if (match == null) {
            snapshot.legacyMisses.add(legacyIdentity);
            return Optional.empty();
        }
        Entry existing = snapshot.compatibilityAliases.putIfAbsent(legacyIdentity, match);
        return Optional.of(existing == null ? match : existing);
    }

    public static Optional<Entry> resolveLegacyPattern(
            Level level, String sourceId, AlloyFurnaceRecipeIdentity legacyIdentity,
            IPatternDetails pattern, int version) {
        if (level == null || legacyIdentity == null || pattern == null) return Optional.empty();
        String normalizedSource = RecipeSourceIds.normalize(sourceId);
        if (RecipeSourceIds.UNKNOWN.equals(normalizedSource)) {
            return resolveLegacyPattern(level, legacyIdentity, pattern, version);
        }
        Snapshot snapshot = snapshotIfReady(level);
        if (snapshot == null) return Optional.empty();
        Entry match = null;
        for (Entry entry : snapshot.bySourceAndRecipeId
                .getOrDefault(new SourceRecipeKey(normalizedSource, legacyIdentity.recipeId()), List.of())) {
            boolean valid = level.isClientSide
                    ? matchesPattern(entry.recipe(), pattern)
                    : legacyFingerprint(entry.recipe(), level, version).equals(legacyIdentity.fingerprint());
            if (!valid) continue;
            if (match != null) return resolveLegacyPattern(level, legacyIdentity, pattern, version);
            match = entry;
        }
        return match == null
                ? resolveLegacyPattern(level, legacyIdentity, pattern, version)
                : Optional.of(match);
    }

    private static String legacyFingerprint(
            AdvancedAlloyFurnaceRecipe recipe, Level level, int version) {
        return version >= OmniversalPatternData.SEMANTIC_FINGERPRINT_VERSION
                ? AlloyFurnaceRecipeFingerprint.createLegacySemantic(recipe, level.registryAccess())
                : AlloyFurnaceRecipeFingerprint.createLegacy(recipe, level.registryAccess());
    }

    public static List<Entry> findPatternCandidates(Level level, IPatternDetails pattern) {
        return findPatternCandidates(level, pattern, false);
    }

    /**
     * Finds recipes represented by a processing pattern.
     *
     * <p>When {@code allowMissingOutputs} is true, the pattern may omit any recipe outputs, but it
     * must still contain at least one valid output. This mode is intended for the omniversal
     * pattern converter; the strict mode remains the default for normal recipe lookup.
     */
    public static List<Entry> findPatternCandidates(
            Level level, IPatternDetails pattern, boolean allowMissingOutputs) {
        if (level == null || pattern == null) return List.of();
        PatternContents contents = PatternContents.read(pattern);
        if (contents == null) return List.of();
        // Resolved once per lookup: identifying dynamic slots scans every fusion recipe, and the
        // answer depends only on the pattern, not on the candidate being tested.
        Set<Integer> componentAgnosticOutputs = componentAgnosticOutputSlots(pattern, level);
        return entries(level).stream()
                .filter(entry -> findPatternScale(
                        entry.recipe, pattern, contents,
                        componentAgnosticOutputs, allowMissingOutputs).isPresent())
                .sorted(Comparator.comparing(entry -> entry.identity.recipeId().toString()))
                .toList();
    }

    /**
     * Resolves an encoded processing pattern to a single recipe that has a reusable mold. This is
     * used only as a conservative fallback when the JEI selection packet and AE2's encoding update
     * arrive in the opposite order. Recipes without molds are intentionally excluded because a
     * plain processing pattern is already the correct representation for them.
     */
    public static Optional<Entry> findUniqueMoldPatternCandidate(Level level, IPatternDetails pattern) {
        List<Entry> candidates = findPatternCandidates(level, pattern).stream()
                .filter(entry -> entry.recipe() != null && !entry.recipe().molds().isEmpty())
                .toList();
        return candidates.size() == 1 ? Optional.of(candidates.get(0)) : Optional.empty();
    }

    /**
     * Whether the encoded contents of {@code pattern} describe {@code recipe}.
     *
     * <p>Used when the recipe is already known — the player picked it in JEI — so the only remaining
     * question is whether the slots AE2 filled actually correspond to it. Unlike
     * {@link #findPatternCandidates}, this never searches, so a recipe that shares its inputs and
     * outputs with another one is still accepted: ambiguity was resolved by the player's click.
     */
    public static boolean matchesRecipe(Level level, AdvancedAlloyFurnaceRecipe recipe, IPatternDetails pattern) {
        return matchesRecipe(level, null, recipe, pattern);
    }

    public static boolean matchesRecipe(
            Level level, String sourceId, AdvancedAlloyFurnaceRecipe recipe, IPatternDetails pattern) {
        if (level == null || recipe == null || pattern == null) return false;
        return matchesPattern(recipe, pattern,
                componentAgnosticOutputSlots(pattern, level, sourceId), true);
    }

    /**
     * Returns the positive integer number of base recipe operations represented by a pattern.
     * The same proportional matcher used for recipe resolution is used here so callers can
     * normalize a manually multiplied pattern without accepting a non-proportional edit.
     */
    public static OptionalLong findPatternScale(
            Level level, AdvancedAlloyFurnaceRecipe recipe, IPatternDetails pattern) {
        return findPatternScale(level, null, recipe, pattern);
    }

    public static OptionalLong findPatternScale(
            Level level, String sourceId, AdvancedAlloyFurnaceRecipe recipe, IPatternDetails pattern) {
        if (level == null || recipe == null || pattern == null) return OptionalLong.empty();
        return findPatternScale(recipe, pattern,
                componentAgnosticOutputSlots(pattern, level, sourceId), true);
    }

    /**
     * Output slots whose components must be ignored when matching a pattern against a recipe.
     *
     * <p>Draconic Evolution fusion recipes copy components from the catalyst onto the result
     * ({@code IFusionDataTransfer}), so the encoded pattern carries components that the catalogued
     * recipe — built from the recipe's static result — cannot have. Those slots are exactly the ones
     * the resolver already marks as item-id-only, so reuse that decision instead of relaxing every
     * output (which would collapse recipes differing only by an output component, e.g. Productive
     * Bees honeycomb {@code bee_type}).
     */
    private static Set<Integer> componentAgnosticOutputSlots(IPatternDetails pattern, Level level) {
        return componentAgnosticOutputSlots(pattern, level, null);
    }

    private static Set<Integer> componentAgnosticOutputSlots(
            IPatternDetails pattern, Level level, String sourceId) {
        IPatternDetails resolved = AdvancedAlloyFurnacePatternResolver.resolve(pattern, level, sourceId);
        if (!(resolved instanceof DynamicComponentPattern dynamic)) {

            return Set.of();
        }

        Set<Integer> slots = new LinkedHashSet<>();
        List<GenericStack> outputs = java.util.Arrays.asList(resolved.getOutputs());
        for (int slot = 0; slot < outputs.size(); slot++) {
            if (dynamic.isItemIdOutput(slot)) slots.add(slot);
        }

        return slots;
    }

    /** Invalidates every recipe-manager catalog, used when no level-specific owner is available. */
    public static void invalidate() {
        synchronized (CACHE) {
            CACHE.clear();
            GENERATIONS.replaceAll((ignored, generation) -> generation + 1L);
        }
        CURRENT_RECIPE_COUNT.set(0);
        GENERATION.incrementAndGet();
    }

    /** Invalidates only the catalog owned by {@code level}. */
    public static void invalidate(Level level) {
        if (level == null) {
            invalidate();
            return;
        }

        discardSnapshot(level.getRecipeManager());
        CURRENT_RECIPE_COUNT.set(0);
        GENERATION.incrementAndGet();
    }

    /** Discards only this owner; client logout must not invalidate integrated-server recipes. */
    public static void discardSnapshot(RecipeManager recipeManager) {
        synchronized (CACHE) {
            GENERATIONS.put(recipeManager, currentGenerationLocked(recipeManager) + 1L);
            CACHE.remove(recipeManager);
        }
    }

    /** Returns the global invalidation count retained for diagnostics and compatibility. */
    public static long generation() {
        return GENERATION.get();
    }

    private static Snapshot snapshotForQuery(Level level) {
        if (level == null) return null;
        return level.isClientSide ? snapshotIfReady(level) : snapshot(level);
    }

    private static Snapshot snapshot(Level level) {
        Object cacheKey = level.getRecipeManager();
        while (true) {
            long generation;
            Snapshot cached;
            synchronized (CACHE) {
                generation = currentGenerationLocked(cacheKey);
                cached = CACHE.get(cacheKey);
            }
            if (cached != null && cached.generation == generation) {
                return cached;
            }

            Object buildLock = buildLock(cacheKey);
            synchronized (buildLock) {
                synchronized (CACHE) {
                    generation = currentGenerationLocked(cacheKey);
                    cached = CACHE.get(cacheKey);
                    if (cached != null && cached.generation == generation) {
                        return cached;
                    }
                }
                // 构建过程会间接触达所有已注册适配器及其兼容模组的类。任何一个适配器在
                // 版本错配下抛出的 LinkageError 若冒泡，会在服务器启动或数据重载时终止 tick。
                // 此处整段兜底：失败时发布一份空目录，模具识别与 JEI 展示暂时降级，
                // 但服务器与其它配方来源仍可正常工作。
                long buildGeneration = generation;
                Snapshot built = AdapterGuards.guard("alloy-furnace recipe catalog build",
                        () -> build(level, buildGeneration), emptySnapshot(buildGeneration));
                synchronized (CACHE) {
                    if (currentGenerationLocked(cacheKey) != generation) continue;
                    cached = CACHE.get(cacheKey);
                    if (cached != null && cached.generation == generation) {
                        return cached;
                    }
                    CACHE.put(cacheKey, built);
                    return built;
                }
            }
        }
    }

    /**
     * Returns the current catalog without doing work. Pattern decoding can run on the server
     * thread, so a cache miss here must not turn into a synchronous scan of every adapter recipe.
     */
    private static Snapshot snapshotIfReady(Level level) {
        if (level == null) return null;
        Object cacheKey = level.getRecipeManager();
        synchronized (CACHE) {
            long generation = currentGenerationLocked(cacheKey);
            Snapshot cached = CACHE.get(cacheKey);
            return cached != null && cached.generation == generation ? cached : null;
        }
    }

    private static long currentGenerationLocked(Object cacheKey) {
        return GENERATIONS.computeIfAbsent(cacheKey, ignored -> 0L);
    }

    /**
     * 构建失败时发布空目录。
     *
     * <p>仍带上当前世代号，使这份空快照被正常缓存：失败通常源自兼容模组版本错配，
     * 同一世代内重试不会得到不同结果，反复重建只会拖慢每次查询。世代在配方重载后
     * 自增，届时会重新尝试构建。</p>
     */
    private static Snapshot emptySnapshot(long generation) {
        return new Snapshot(List.of(), Map.of(), Map.of(), Map.of(), Map.of(), generation,
                new ConcurrentHashMap<>(), new ConcurrentHashMap<>(),
                ConcurrentHashMap.newKeySet());
    }

    private static Object buildLock(Object cacheKey) {
        synchronized (BUILD_LOCKS) {
            return BUILD_LOCKS.computeIfAbsent(cacheKey, ignored -> new Object());
        }
    }

    private static Snapshot build(Level level, long generation) {
        long startedAt = System.nanoTime();
        Map<String, Stopwatch> sourceTimers = new HashMap<>();
        Stopwatch coreTimer = startSourceTimer(sourceTimers, RecipeSourceIds.CORE);
        List<CollectedRecipe> recipes = new ArrayList<>();
        RecipeManager recipeManager = level.getRecipeManager();
        for (AdvancedAlloyFurnaceRecipe recipe : recipeManager.getAllRecipesFor(AdvancedAlloyFurnaceRecipe.TYPE)) {
            recipes.add(new CollectedRecipe(recipe, RecipeSourceIds.CORE));
        }
        coreTimer.stop();
        // 先把 adapter 分成「合成配方」与「转换配方」两类。转换类只在这里登记，稍后对全表做单次遍历，
        // 避免每个 adapter 都把整张配方表扫一遍（adapter 数量 × 全服配方数）。
        List<AdapterSource> converting = new ArrayList<>();
        for (com.sorrowmist.useless.api.recipe.IRecipeAdapter<?> adapter : AlloyFurnaceRecipeManager.getInstance().getRegisteredAdapters()) {
            if (adapter.getClass().getPackageName().contains(".ae.ae2lt")) continue;
            String sourceId = AlloyFurnaceRecipeManager.getInstance().getAdapterSourceId(adapter);
            Stopwatch timer = startSourceTimer(sourceTimers, sourceId);
            // 合成型适配器直接枚举结果，不经过 convertAll；同样可能因兼容模组版本错配抛
            // LinkageError，统一走守卫降级为空列表。
            if (SYNTHETIC_ADAPTER_CLASSES.contains(adapter.getClass().getName())) {
                collectSynthetic(adapter, sourceId, recipes);
                timer.stop();
                continue;
            }
            collectGenerated(adapter, sourceId, level, recipes);
            timer.stop();
            converting.add(new AdapterSource(adapter, sourceId, timer));
        }

        collectConverted(converting, com.sorrowmist.useless.compat.forge1201.recipe.RecipeManagerAccess.getRecipes(level.getRecipeManager()), level, recipes);
        if (RecipeAdapterCompatRegistry.isLoaded(RecipeAdapterCompatRegistry.AE2LT)
                && ConfigManager.isRecipeConversionEnabled(RecipeSourceIds.AE2LT)) {
            Stopwatch timer = startSourceTimer(sourceTimers, RecipeSourceIds.AE2LT);
            // 该加载器把反射调用中的 LinkageError 包装成 IllegalStateException，只影响 AE2LT
            // 一个来源。此处单独降级，避免它拖垮整张目录。
            List<?> optional = AdapterGuards.guard("AE2LT JEI recipes",
                    () -> com.sorrowmist.useless.compat.forge1201.OptionalIntegration.call("ae2lt",
                            "com.sorrowmist.useless.content.recipe.adapters.ae.ae2lt.AELightningTechCompatLoader",
                            "getJeiRecipes", List.class, List.of(),
                            new Class<?>[]{net.minecraft.world.item.crafting.RecipeManager.class, Level.class},
                            level.getRecipeManager(), level),
                    List.of());
            for (Object recipe : optional) {
                if (recipe instanceof AdvancedAlloyFurnaceRecipe alloyRecipe) {
                    recipes.add(new CollectedRecipe(alloyRecipe, RecipeSourceIds.AE2LT));
                }
            }
            timer.stop();
        }
        long collectedAt = System.nanoTime();
        // 指纹计算是纯 CPU 密集操作（codec 整条编码 + 成分规范化 + canonicalize + SHA-256），
        // 数万条配方时它占据了目录构建剩余耗时的绝大部分。这里并行计算指纹，再按原有先后
        // 顺序合并：putIfAbsent 的次序与串行版本完全一致，去重结果因此保持不变。
        // 每条配方各自创建序列化上下文（create 内部完成），故并行不存在共享可变状态。
        List<FingerprintedRecipe> fingerprinted = recipes.parallelStream()
                .map(collected -> fingerprint(collected, level))
                .filter(Objects::nonNull)
                .toList();
        long fingerprintedAt = System.nanoTime();
        Map<AlloyFurnaceRecipeIdentity, Entry> unique = new LinkedHashMap<>();
        for (FingerprintedRecipe item : fingerprinted) {
            unique.putIfAbsent(item.identity(), new Entry(item.identity(), item.recipe(), item.sourceId()));
        }
        List<Entry> ordered = unique.values().stream()
                .sorted(Comparator.comparing((Entry entry) -> entry.identity.recipeId().toString())
                        .thenComparing(entry -> entry.identity.fingerprint()))
                .toList();
        CURRENT_RECIPE_COUNT.set(ordered.size());
        Map<ResourceLocation, List<Entry>> byRecipeId = new LinkedHashMap<>();
        for (Entry entry : ordered) {
            byRecipeId.computeIfAbsent(entry.identity.recipeId(), ignored -> new ArrayList<>()).add(entry);
        }
        byRecipeId.replaceAll((ignored, entries) -> List.copyOf(entries));
        Map<String, List<Entry>> bySource = new LinkedHashMap<>();
        Map<SourceRecipeKey, List<Entry>> bySourceAndRecipeId = new LinkedHashMap<>();
        for (Entry entry : ordered) {
            bySource.computeIfAbsent(entry.sourceId(), ignored -> new ArrayList<>()).add(entry);
            bySourceAndRecipeId.computeIfAbsent(
                    new SourceRecipeKey(entry.sourceId(), entry.identity().recipeId()),
                    ignored -> new ArrayList<>()).add(entry);
        }
        bySource.replaceAll((ignored, entries) -> List.copyOf(entries));
        bySourceAndRecipeId.replaceAll((ignored, entries) -> List.copyOf(entries));
        logBuild(generation, ordered.size(), bySource.size(), sourceTimers, startedAt, collectedAt, fingerprintedAt);
        return new Snapshot(ordered, Map.copyOf(unique), Map.copyOf(byRecipeId),
                Map.copyOf(bySource), Map.copyOf(bySourceAndRecipeId), generation,
                new ConcurrentHashMap<>(), new ConcurrentHashMap<>(),
                ConcurrentHashMap.newKeySet());
    }

    private static Stopwatch startSourceTimer(Map<String, Stopwatch> timers, String sourceId) {
        return timers.computeIfAbsent(sourceId, ignored -> Stopwatch.createUnstarted()).start();
    }

    private static void logBuild(long generation, int recipes, int sources, Map<String, Stopwatch> timers,
                                 long startedAt, long collectedAt, long fingerprintedAt) {
        long elapsed = System.nanoTime() - startedAt;
        if (!LOGGER.isInfoEnabled()) return;
        List<String> slowest = timers.entrySet().stream()
                .sorted(Comparator.comparingLong((Map.Entry<String, Stopwatch> entry) ->
                        entry.getValue().elapsed(TimeUnit.NANOSECONDS)).reversed().thenComparing(Map.Entry::getKey))
                .limit(5)
                .map(entry -> entry.getKey() + '=' + entry.getValue().elapsed(TimeUnit.MILLISECONDS) + " ms")
                .toList();
        LOGGER.info("Built alloy-furnace recipe catalog: generation={}, recipes={}, sources={}, elapsed={} ms "
                        + "(collect={} ms, fingerprint={} ms, index={} ms), slowest sources: {}",
                generation, recipes, sources, TimeUnit.NANOSECONDS.toMillis(elapsed),
                TimeUnit.NANOSECONDS.toMillis(collectedAt - startedAt),
                TimeUnit.NANOSECONDS.toMillis(fingerprintedAt - collectedAt),
                TimeUnit.NANOSECONDS.toMillis(elapsed - (fingerprintedAt - startedAt)), slowest);
    }

    /** 一个待做配方转换的 adapter 及其来源标识。 */
    private record AdapterSource(com.sorrowmist.useless.api.recipe.IRecipeAdapter<?> adapter,
                                 String sourceId, Stopwatch timer) {
    }

    /** 已完成指纹计算的配方，用于在并行计算后按原顺序合并。 */
    private record FingerprintedRecipe(
            AlloyFurnaceRecipeIdentity identity, AdvancedAlloyFurnaceRecipe recipe, String sourceId) {
    }

    /**
     * 为单条配方计算身份指纹。无法编码时返回 {@code null}，通过限流告警保留原因，
     * 避免坏配方在并行扫描时刷出大量重复日志。
     *
     * <p>本方法被并行调用，因此只读取入参、不触碰任何可变共享状态。</p>
     */
    private static FingerprintedRecipe fingerprint(CollectedRecipe collected, Level level) {
        AdvancedAlloyFurnaceRecipe recipe = collected.recipe();
        if (recipe == null) return null;
        try {
            AlloyFurnaceRecipeIdentity identity = new AlloyFurnaceRecipeIdentity(
                    recipe.id(), AlloyFurnaceRecipeFingerprint.create(recipe, level.registryAccess()));
            return new FingerprintedRecipe(identity, recipe, collected.sourceId());
        } catch (RuntimeException | LinkageError exception) {
            if (exception instanceof LinkageError) AdapterGuards.recordModFailure(collected.sourceId());
            RateLimitedLogger.warn(LOGGER, "Skipping alloy-furnace recipe with an unencodable identity: {} ({})",
                    recipe.id(), AdapterGuards.describe(exception));

            return null;
        }
    }

    /**
     * 单次遍历全部源配方，按配方类分派给对应的 adapter。
     *
     * <p>这里刻意反过来组织循环：外层是配方、内层是按类索引的 adapter 列表。原先每个 adapter 都
     * 自己扫一遍 {@code holders}，复杂度是 adapter 数 × 全服配方数；整合包里 adapter 有数十个、
     * 配方上万条时这一项会主导整个目录构建耗时。</p>
     */
    private static void collectConverted(List<AdapterSource> sources, Collection<RecipeHolder<?>> holders,
                                         Level level, List<CollectedRecipe> output) {
        if (sources.isEmpty() || holders.isEmpty()) return;

        // 同一个具体配方类只需解析一次「哪些 adapter 能处理它」。配方类型数远小于配方条数，
        // 因此类型判断的总次数从「配方条数 × adapter 数」降到「配方类型数 × adapter 数」。
        Map<Class<?>, List<AdapterSource>> resolvedByRecipeClass = new HashMap<>();
        for (RecipeHolder<?> holder : holders) {
            Object value = holder.value();
            if (value == null) continue;
            List<AdapterSource> matched = resolvedByRecipeClass.computeIfAbsent(
                    value.getClass(), recipeClass -> resolveAdapters(sources, recipeClass));
            if (matched.isEmpty()) continue;
            convertWith(matched, holder, level, output);
        }
    }

    /**
     * 返回所有能处理 {@code recipeClass} 的 adapter。
     *
     * <p>按 {@code sources} 的注册顺序返回，与原先「每个 adapter 各扫一遍全表」时的执行次序一致；
     * 同一个配方被多个 adapter 命中时，转换结果的先后顺序因此保持不变。</p>
     */
    private static List<AdapterSource> resolveAdapters(List<AdapterSource> sources, Class<?> recipeClass) {
        List<AdapterSource> matched = new ArrayList<>();
        for (AdapterSource source : sources) {
            // getRecipeClass 会解析兼容模组的配方类。版本错配时抛 LinkageError，此处不拦截会让
            // 整个配方目录构建失败、服务器 tick 中断，因此统一交给守卫降级为该适配器不参与分派。
            Class<?> declared = AdapterGuards.call(source.adapter(), "getRecipeClass",
                    source.adapter()::getRecipeClass, null);
            // adapter 声明的源配方类可能是抽象基类，实际配方是其子类，所以要按可赋值方向判断。
            if (declared != null && declared.isAssignableFrom(recipeClass)) {
                matched.add(source);
            }
        }
        return List.copyOf(matched);
    }

    /**
     * 收集由适配器直接枚举结果的合成型配方。
     *
     * <p>这类适配器不经过 {@code convertAll}，但枚举过程同样会触达兼容模组的类与静态字段；
     * 版本错配抛出的 {@link LinkageError} 若冒泡会中断整次目录构建。统一交给守卫降级为空列表，
     * 代价只是该来源的配方暂时缺席。</p>
     */
    @SuppressWarnings("unchecked")
    private static void collectSynthetic(
            com.sorrowmist.useless.api.recipe.IRecipeAdapter<?> adapter, String sourceId,
            List<CollectedRecipe> output) {
        List<AdvancedAlloyFurnaceRecipe> collected = AdapterGuards.call(adapter, "getAllRecipes",
                () -> {
                    try {
                        return (List<AdvancedAlloyFurnaceRecipe>) adapter.getClass()
                                .getMethod("getAllRecipes").invoke(adapter);
                    } catch (ReflectiveOperationException exception) {
                        throw new IllegalStateException("Cannot enumerate installed synthetic adapter "
                                + adapter.getClass().getName(), exception);
                    }
                }, null);
        if (collected == null) return;
        for (AdvancedAlloyFurnaceRecipe recipe : collected) {
            if (recipe != null) output.add(new CollectedRecipe(recipe, sourceId));
        }
    }

    private static void convertWith(List<AdapterSource> sources, RecipeHolder<?> holder, Level level,
                                    List<CollectedRecipe> output) {
        for (AdapterSource source : sources) {
            source.timer().start();
            RecipeConversionUtils.convertAll(source.adapter(), holder, level)
                    .forEach(recipe -> output.add(new CollectedRecipe(recipe, source.sourceId())));
            source.timer().stop();
        }
    }

    private static void collectGenerated(com.sorrowmist.useless.api.recipe.IRecipeAdapter<?> adapter, String sourceId, Level level,
                                         List<CollectedRecipe> output) {
        // 合成配方枚举同样会触达兼容模组的类与方法；版本错配抛 LinkageError 时降级为空列表，
        // 不中断整次目录构建。
        List<? extends RecipeHolder<?>> generated = AdapterGuards.call(adapter, "getGeneratedRecipes",
                () -> adapter.getGeneratedRecipes(level), null);
        if (generated == null) return;
        for (RecipeHolder<?> holder : generated) {
            RecipeConversionUtils.convertAll(adapter, holder, level)
                    .forEach(recipe -> output.add(new CollectedRecipe(recipe, sourceId)));
        }
    }

    // Package-private for regression testing of component-exact output matching.
    static boolean matchesPattern(AdvancedAlloyFurnaceRecipe recipe, IPatternDetails pattern) {
        return matchesPattern(recipe, pattern, Set.of(), false);
    }

    private static boolean matchesPattern(AdvancedAlloyFurnaceRecipe recipe, IPatternDetails pattern,
                                          Set<Integer> componentAgnosticOutputs,
                                          boolean allowMissingOutputs) {
        return findPatternScale(recipe, pattern, componentAgnosticOutputs, allowMissingOutputs).isPresent();
    }

    private static OptionalLong findPatternScale(
            AdvancedAlloyFurnaceRecipe recipe, IPatternDetails pattern,
            Set<Integer> componentAgnosticOutputs, boolean allowMissingOutputs) {
        return findPatternScale(recipe, pattern, PatternContents.read(pattern),
                componentAgnosticOutputs, allowMissingOutputs);
    }

    private static OptionalLong findPatternScale(
            AdvancedAlloyFurnaceRecipe recipe, IPatternDetails pattern,
            PatternContents contents, Set<Integer> componentAgnosticOutputs,
            boolean allowMissingOutputs) {
        if (contents == null) return OptionalLong.empty();

        List<GenericStack> expectedOutputs = new ArrayList<>();
        recipe.outputs().stream().map(GenericStack::fromItemStack).forEach(expectedOutputs::add);
        recipe.outputFluids().stream().map(GenericStack::fromFluidStack).forEach(expectedOutputs::add);
        expectedOutputs.addAll(recipe.keyOutputs());

        // A manually multiplied AE processing pattern still represents the same recipe. Try only
        // positive integer ratios derived from its outputs, then validate every input/output at
        // that same ratio. This deliberately rejects division and arbitrary additions/removals.
        for (long operations : candidatePatternScales(
                java.util.Arrays.asList(pattern.getOutputs()), expectedOutputs, componentAgnosticOutputs)) {
            if (!matchesScaledInputs(recipe, contents, operations)) continue;

            // Outputs match component-exactly by default, mirroring the server-side identity built
            // by AlloyFurnaceRecipeFingerprint.encodeExactOutput. Relaxing item components
            // everywhere would collapse recipes that differ only by an output component, so only
            // resolver-marked item-id-only slots ignore components.
            boolean outputsMatch = allowMissingOutputs
                    ? matchesGenericSubset(
                            java.util.Arrays.asList(pattern.getOutputs()), expectedOutputs, componentAgnosticOutputs, operations)
                    : componentAgnosticOutputs.isEmpty()
                            ? sameGenericScaled(java.util.Arrays.asList(pattern.getOutputs()), expectedOutputs, operations)
                            : sameGenericIgnoringSlotComponents(
                                    java.util.Arrays.asList(pattern.getOutputs()), expectedOutputs,
                                    componentAgnosticOutputs, operations);
            if (outputsMatch) return OptionalLong.of(operations);
        }
        return OptionalLong.empty();
    }

    /**
     * Compatibility matcher for a pattern made by a different recipe-directory representation.
     * Inputs, fluids, keys, counts, and item identities remain strict; only item output components
     * are ignored. The exact matcher above remains the first choice so recipes distinguished by
     * output components cannot become ambiguous during normal resolution.
     */
    private static boolean matchesPatternShape(
            AdvancedAlloyFurnaceRecipe recipe, IPatternDetails pattern) {
        PatternContents contents = PatternContents.read(pattern);
        if (contents == null) return false;

        List<GenericStack> expectedOutputs = new ArrayList<>();
        recipe.outputs().stream().map(GenericStack::fromItemStack).forEach(expectedOutputs::add);
        recipe.outputFluids().stream().map(GenericStack::fromFluidStack).forEach(expectedOutputs::add);
        expectedOutputs.addAll(recipe.keyOutputs());
        for (long operations : candidatePatternScales(java.util.Arrays.asList(pattern.getOutputs()), expectedOutputs, Set.of())) {
            if (matchesScaledInputs(recipe, contents, operations)
                    && matchesGenericSubsetIgnoringItemComponents(
                            java.util.Arrays.asList(pattern.getOutputs()), expectedOutputs, operations)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesScaledInputs(
            AdvancedAlloyFurnaceRecipe recipe, PatternContents contents, long operations) {
        long requiredItemCount = multiplyAmount(sumItemRequirements(recipe.inputs()), operations);
        long actualItemCount = sumGenericAmounts(contents.items);
        return requiredItemCount >= 0L
                && actualItemCount >= 0L
                && requiredItemCount == actualItemCount
                && ItemIngredientAllocator.matches(recipe.inputs(), List.of(), contents.items, operations)
                && matchesFluidIngredients(contents.fluids, recipe.inputFluids(), operations)
                && sameGenericScaled(contents.keys, recipe.keyInputs(), operations);
    }

    private static List<Long> candidatePatternScales(
            List<GenericStack> actual, List<GenericStack> expected, Set<Integer> componentAgnosticSlots) {
        if (actual == null || actual.isEmpty() || expected == null || expected.isEmpty()) {
            return List.of();
        }

        LinkedHashSet<Long> candidates = new LinkedHashSet<>();
        for (int actualSlot = 0; actualSlot < actual.size(); actualSlot++) {
            GenericStack actualStack = actual.get(actualSlot);
            if (actualStack == null || actualStack.what() == null || actualStack.amount() <= 0L) continue;

            long matchingAmount = 0L;
            for (GenericStack expectedStack : expected) {
                if (expectedStack == null || expectedStack.what() == null || expectedStack.amount() <= 0L) {
                    continue;
                }
                boolean matches = componentAgnosticSlots.contains(actualSlot)
                        ? matchesItemId(actualStack.what(), expectedStack.what())
                        : actualStack.what().equals(expectedStack.what());
                if (!matches) continue;

                if (actualStack.amount() % expectedStack.amount() == 0L) {
                    candidates.add(actualStack.amount() / expectedStack.amount());
                }
                matchingAmount = addAmount(matchingAmount, expectedStack.amount());
            }
            if (matchingAmount > 0L && actualStack.amount() % matchingAmount == 0L) {
                candidates.add(actualStack.amount() / matchingAmount);
            }
        }
        return candidates.stream().filter(scale -> scale > 0L).toList();
    }

    private static long sumItemRequirements(List<CountedIngredient> requirements) {
        long result = 0L;
        if (requirements == null) return result;
        for (CountedIngredient requirement : requirements) {
            if (requirement == null || requirement.count() <= 0L) continue;
            if (requirement.count() > Long.MAX_VALUE - result) return -1L;
            result += requirement.count();
        }
        return result;
    }

    private static long sumGenericAmounts(List<GenericStack> stacks) {
        long result = 0L;
        if (stacks == null) return result;
        for (GenericStack stack : stacks) {
            if (stack == null || stack.amount() <= 0L) return -1L;
            if (stack.amount() > Long.MAX_VALUE - result) return -1L;
            result += stack.amount();
        }
        return result;
    }

    private static long multiplyAmount(long amount, long multiplier) {
        if (amount < 0L || multiplier <= 0L || amount > Long.MAX_VALUE / multiplier) return -1L;
        return amount * multiplier;
    }

    private static boolean hasComponentSensitiveItemOutputs(AdvancedAlloyFurnaceRecipe recipe) {
        for (ItemStack output : recipe.outputs()) {
            if (output != null && !output.isEmpty() && (output.hasTag() || output.serializeNBT().contains("ForgeCaps"))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether the shape fallback may ignore this recipe's item output components.
     *
     * <p>A component-bearing output is only safe to compare by shape when every such output slot is
     * already excluded from component comparison, i.e. the resolver marked it item-id-only.
     * Blanket-refusing every component-bearing output also refused precisely the dynamic recipes that
     * depend on this fallback - miner spirits, repair and upgrade variants all carry runtime generated
     * components on their result - so their slot provenance is checked instead.
     */
    private static boolean ignoresItemOutputComponents(
            AdvancedAlloyFurnaceRecipe recipe, Set<Integer> componentAgnosticOutputs) {
        if (!hasComponentSensitiveItemOutputs(recipe)) return true;
        if (componentAgnosticOutputs == null || componentAgnosticOutputs.isEmpty()) return false;
        List<ItemStack> outputs = recipe.outputs();
        for (int slot = 0; slot < outputs.size(); slot++) {
            ItemStack output = outputs.get(slot);
            if (output != null && !output.isEmpty() && (output.hasTag() || output.serializeNBT().contains("ForgeCaps"))
                    && !componentAgnosticOutputs.contains(slot)) {
                return false;
            }
        }
        return true;
    }


    private static boolean matchesGenericSubsetIgnoringItemComponents(
            List<GenericStack> actual, List<GenericStack> expected, long operations) {
        if (actual == null || actual.isEmpty() || expected == null || actual.size() > expected.size()) {
            return false;
        }

        boolean[] matched = new boolean[expected.size()];
        for (GenericStack actualStack : actual) {
            if (actualStack == null || actualStack.what() == null || actualStack.amount() <= 0L) {
                return false;
            }
            int matchedSlot = -1;
            for (int expectedSlot = 0; expectedSlot < expected.size(); expectedSlot++) {
                if (matched[expectedSlot]) continue;
                GenericStack expectedStack = expected.get(expectedSlot);
                long expectedAmount = expectedStack == null
                        ? -1L : multiplyAmount(expectedStack.amount(), operations);
                if (expectedStack == null || expectedStack.what() == null
                        || expectedAmount < 0L || expectedAmount != actualStack.amount()
                        || !sameKeyIgnoringItemComponents(actualStack.what(), expectedStack.what())) {
                    continue;
                }
                matchedSlot = expectedSlot;
                break;
            }
            if (matchedSlot < 0) return false;
            matched[matchedSlot] = true;
        }
        // At least one output was validated above. The retained output may be any recipe output;
        // this also supports a pattern that intentionally keeps only a secondary product as a
        // converter fallback.
        return true;
    }

    private static boolean sameKeyIgnoringItemComponents(AEKey left, AEKey right) {
        if (left instanceof AEItemKey leftItem && right instanceof AEItemKey rightItem) {
            return leftItem.getItem() == rightItem.getItem();
        }
        return left.equals(right);
    }

    /**
     * Matches the outputs retained by a known recipe-bound pattern. The encoder may omit any
     * outputs, but every retained stack must still match one complete recipe output.
     */
    private static boolean matchesGenericSubset(
            List<GenericStack> actual, List<GenericStack> expected,
            Set<Integer> componentAgnosticSlots, long operations) {
        if (actual == null || actual.isEmpty() || expected == null || actual.size() > expected.size()) {
            return false;
        }

        boolean[] matched = new boolean[expected.size()];
        for (int actualSlot = 0; actualSlot < actual.size(); actualSlot++) {
            GenericStack actualOutput = actual.get(actualSlot);
            if (actualOutput == null || actualOutput.what() == null || actualOutput.amount() <= 0L) {
                return false;
            }

            int matchedSlot = -1;
            for (int expectedSlot = 0; expectedSlot < expected.size(); expectedSlot++) {
                if (matched[expectedSlot]) {
                    continue;
                }
                GenericStack expectedOutput = expected.get(expectedSlot);
                long expectedAmount = expectedOutput == null
                        ? -1L : multiplyAmount(expectedOutput.amount(), operations);
                if (expectedOutput == null || expectedOutput.what() == null
                        || expectedAmount < 0L || expectedAmount != actualOutput.amount()) {
                    continue;
                }

                boolean matches = componentAgnosticSlots.contains(actualSlot)
                        ? matchesItemId(actualOutput.what(), expectedOutput.what())
                        : actualOutput.what().equals(expectedOutput.what());
                if (matches) {
                    matchedSlot = expectedSlot;
                    break;
                }
            }
            if (matchedSlot < 0) {
                return false;
            }
            matched[matchedSlot] = true;
        }
        // At least one output was validated above. Any recipe output can be the retained fallback
        // when the original primary output was removed from the pattern.
        return true;
    }

    private static boolean matchesItemId(AEKey actual, AEKey expected) {
        return actual instanceof AEItemKey actualItem
                && expected instanceof AEItemKey expectedItem
                && actualItem.getItem() == expectedItem.getItem();
    }

    /**
     * Compares outputs slot-by-slot, ignoring item components in the given slots. Slot indices are
     * positional, so this cannot use the order-insensitive multiset comparison.
     */
    private static boolean sameGenericIgnoringSlotComponents(
            List<GenericStack> patternOutputs, List<GenericStack> recipeOutputs,
            Set<Integer> ignoredSlots, long operations) {
        if (patternOutputs.size() != recipeOutputs.size()) return false;
        for (int slot = 0; slot < patternOutputs.size(); slot++) {
            GenericStack left = patternOutputs.get(slot);
            GenericStack right = recipeOutputs.get(slot);
            long expectedAmount = right == null ? -1L : multiplyAmount(right.amount(), operations);
            if (left == null || right == null || expectedAmount < 0L
                    || left.amount() != expectedAmount) return false;
            if (!ignoredSlots.contains(slot)) {
                if (!left.what().equals(right.what())) return false;
            } else if (!(left.what() instanceof AEItemKey leftItem)
                    || !(right.what() instanceof AEItemKey rightItem)
                    || leftItem.getItem() != rightItem.getItem()) {
                return false;
            }
        }
        return true;
    }

    private static boolean sameAmounts(List<FluidStack> left, List<FluidStack> right) {
        Map<AEKey, Long> leftMap = new LinkedHashMap<>();
        for (FluidStack stack : left) leftMap.merge(AEFluidKey.of(stack), (long) stack.getAmount(), Long::sum);
        Map<AEKey, Long> rightMap = new LinkedHashMap<>();
        for (FluidStack stack : right) rightMap.merge(AEFluidKey.of(stack), (long) stack.getAmount(), Long::sum);
        return leftMap.equals(rightMap);
    }

    private static boolean matchesFluidIngredients(
            List<PatternFluidInput> actual,
            List<LongSizedFluidIngredient> required, long operations) {
        long actualAmount = 0L;
        if (actual != null) {
            for (PatternFluidInput input : actual) {
                if (input != null && input.amount() > 0) {
                    actualAmount = addAmount(actualAmount, input.amount());
                }
            }
        }
        long requiredAmount = 0L;
        if (required != null) {
            for (var ingredient : required) {
                if (ingredient != null) requiredAmount = addAmount(requiredAmount, ingredient.amount());
            }
        }
        requiredAmount = multiplyAmount(requiredAmount, operations);
        if (requiredAmount < 0L) return false;
        if (actualAmount != requiredAmount) return false;
        return matchesFluidCandidates(actual, required, operations, 0, new ArrayList<>());
    }

    private static boolean matchesFluidCandidates(
            List<PatternFluidInput> actual,
            List<LongSizedFluidIngredient> required,
            long operations, int index, List<GenericStack> selected) {
        if (index >= actual.size()) {
            return FluidIngredientAllocator.matchesLong(required, List.of(), selected, operations);
        }
        PatternFluidInput input = actual.get(index);
        if (input == null || input.candidates().isEmpty()) return false;
        for (GenericStack candidate : input.candidates()) {
            if (candidate == null || candidate.what() == null || candidate.amount() <= 0L) continue;
            selected.add(candidate);
            if (matchesFluidCandidates(actual, required, operations, index + 1, selected)) return true;
            selected.remove(selected.size()-1);
        }
        return false;
    }

    private static long addAmount(long left, long right) {
        return right > 0 && left > Long.MAX_VALUE - right ? Long.MAX_VALUE : left + right;
    }

    private static boolean sameGeneric(List<GenericStack> left, List<GenericStack> right) {
        Map<AEKey, Long> leftMap = genericMap(left);
        Map<AEKey, Long> rightMap = genericMap(right);
        return leftMap.equals(rightMap);
    }

    private static boolean sameGenericScaled(
            List<GenericStack> actual, List<GenericStack> expected, long operations) {
        if (operations <= 0L) return false;

        Map<AEKey, Long> actualMap = genericMap(actual);
        Map<AEKey, Long> expectedMap = new LinkedHashMap<>();
        if (expected != null) {
            for (GenericStack stack : expected) {
                if (stack == null || stack.what() == null || stack.amount() <= 0L) return false;
                long amount = multiplyAmount(stack.amount(), operations);
                if (amount < 0L) return false;
                Long previous = expectedMap.putIfAbsent(stack.what(), amount);
                if (previous != null) {
                    if (amount > Long.MAX_VALUE - previous) return false;
                    expectedMap.put(stack.what(), previous + amount);
                }
            }
        }
        return actualMap.equals(expectedMap);
    }

    private static Map<AEKey, Long> genericMap(List<GenericStack> stacks) {
        Map<AEKey, Long> result = new LinkedHashMap<>();
        for (GenericStack stack : stacks) {
            if (stack == null || stack.what() == null || stack.amount() <= 0) continue;
            result.merge(stack.what(), stack.amount(), Long::sum);
        }
        return result;
    }

    private record Snapshot(
            List<Entry> entries,
            Map<AlloyFurnaceRecipeIdentity, Entry> byIdentity,
            Map<ResourceLocation, List<Entry>> byRecipeId,
            Map<String, List<Entry>> bySource,
            Map<SourceRecipeKey, List<Entry>> bySourceAndRecipeId,
            long generation,
            Map<AEItemKey, Boolean> knownMoldCache,
            Map<AlloyFurnaceRecipeIdentity, Entry> compatibilityAliases,
            Set<AlloyFurnaceRecipeIdentity> legacyMisses) {
    }

    private record CollectedRecipe(AdvancedAlloyFurnaceRecipe recipe, String sourceId) {
        private CollectedRecipe {
            sourceId = RecipeSourceIds.normalize(sourceId);
        }
    }

    private record SourceRecipeKey(String sourceId, ResourceLocation recipeId) {
        private SourceRecipeKey {
            sourceId = RecipeSourceIds.normalize(sourceId);
        }
    }

    private record PatternContents(List<GenericStack> items, List<PatternFluidInput> fluids,
                                   List<GenericStack> keys) {
        private static PatternContents read(IPatternDetails pattern) {
            List<GenericStack> items = new ArrayList<>();
            List<PatternFluidInput> fluids = new ArrayList<>();
            List<GenericStack> keys = new ArrayList<>();
            for (IPatternDetails.IInput input : pattern.getInputs()) {
                if (input == null) return null;
                GenericStack[] possible = input.getPossibleInputs();
                long amount = input.getMultiplier();
                if (possible.length == 0 || amount <= 0) return null;

                List<GenericStack> fluidCandidates = new ArrayList<>();
                boolean hasNonFluidCandidate = false;
                for (GenericStack candidate : possible) {
                    if (candidate == null || candidate.what() == null) continue;
                    if (candidate.what() instanceof AEFluidKey fluidKey) {
                        GenericStack fluid = new GenericStack(fluidKey, amount);
                        if (fluidCandidates.stream().noneMatch(existing ->
                                existing.what().equals(fluid.what()))) {
                            fluidCandidates.add(fluid);
                        }
                    } else {
                        hasNonFluidCandidate = true;
                    }
                }
                // A processing slot cannot be represented faithfully when its encoded candidates
                // cross the item/fluid boundary. Keep the pattern invalid rather than silently
                // discarding one side of the slot.
                if (!fluidCandidates.isEmpty() && hasNonFluidCandidate) return null;
                if (!fluidCandidates.isEmpty()) {
                    fluids.add(new PatternFluidInput(List.copyOf(fluidCandidates), amount));
                    continue;
                }

                GenericStack first = java.util.Arrays.stream(possible)
                        .filter(candidate -> candidate != null && candidate.what() != null)
                        .findFirst().orElse(null);
                if (first == null) return null;
                AEKey key = first.what();
                if (key instanceof AEItemKey itemKey) items.add(new GenericStack(itemKey, amount));
                else keys.add(new GenericStack(key, amount));
            }
            return new PatternContents(items, fluids, keys);
        }
    }

    private record PatternFluidInput(List<GenericStack> candidates, long amount) {
    }
}
