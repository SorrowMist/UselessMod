package com.sorrowmist.useless.init;

import appeng.api.stacks.AEItemKey;
import appeng.crafting.pattern.AEProcessingPattern;
import com.sorrowmist.useless.UselessMod;
import com.sorrowmist.useless.api.enums.EnumColor;
import com.sorrowmist.useless.client.gui.AdvancedAlloyFurnaceScreen;
import com.sorrowmist.useless.client.gui.PatternAssemblyScreen;
import com.sorrowmist.useless.client.gui.MoldHubScreen;
import com.sorrowmist.useless.client.gui.MaintenanceHatchScreen;
import com.sorrowmist.useless.client.gui.MufflerHatchScreen;
import com.sorrowmist.useless.client.gui.MultiblockAlloyFurnaceScreen;
import com.sorrowmist.useless.client.gui.PassiveCraftingHatchScreen;
import com.sorrowmist.useless.client.gui.OreGeneratorScreen;
import com.sorrowmist.useless.client.gui.DimensionConfigScreen;
import com.sorrowmist.useless.client.gui.StaffLinkScreen;
import com.sorrowmist.useless.client.render.ctm.CtmModelRegistrar;
import com.sorrowmist.useless.client.render.supervisor.SupervisorModelLoader;
import com.sorrowmist.useless.compat.jei.JEIPlugin;
import com.sorrowmist.useless.content.blockentities.ThermostatBlockEntity;
import com.sorrowmist.useless.content.blocks.GlowPlasticBlock;
import com.sorrowmist.useless.content.blocks.TemperatureRegulatorBlock;
import com.sorrowmist.useless.content.items.EndlessBeafItem;
import com.sorrowmist.useless.client.gui.PatternConverterScreen;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.OmniversalPatternEncoding;
import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeCatalog;
import com.sorrowmist.useless.core.component.OmniversalPatternData;
import com.sorrowmist.useless.core.component.UComponents;
import com.sorrowmist.useless.utils.TemperatureColors;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@EventBusSubscriber(modid = UselessMod.MODID, value = Dist.CLIENT)
public class ClientSetup {
    private static final ClientRecipeCatalogState RECIPE_CATALOG_STATE = new ClientRecipeCatalogState();
    private static RecipeManager observedClientRecipeManager;

    @SubscribeEvent
    public static void modifyBakedModels(ModelEvent.ModifyBakingResult event) {
        CtmModelRegistrar.modifyBakingResult(event);
    }

    @SubscribeEvent
    public static void registerGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register(UselessMod.id("supervisor"), SupervisorModelLoader.INSTANCE);
    }

    @SubscribeEvent
    public static void onItemColor(RegisterColorHandlersEvent.Item event) {
        for (var itemMap : GlowPlasticBlock.ALL_BLOCK_ITEM_MAPS) {
            for (EnumColor color : EnumColor.valuesInOrder()) {
                var item = itemMap.get(color).get();
                event.register((stack, tintIndex) -> tintIndex == 0 ? color.getRgb() : 0xFFFFFFFF,
                        item);
            }
        }
        // 温度调节器物品：无 BE，固定按默认温度（300K = 白色）着色。
        event.register((stack, tintIndex) -> tintIndex == 0
                        ? TemperatureColors.forTemperature(ThermostatBlockEntity.DEFAULT_TEMPERATURE)
                        : 0xFFFFFFFF,
                ModItems.TEMPERATURE_REGULATOR.get());
    }

    @SubscribeEvent
    public static void onBlockColor(RegisterColorHandlersEvent.Block event) {
        for (var blockMap : GlowPlasticBlock.ALL_BLOCK_MAPS) {
            for (EnumColor color : EnumColor.valuesInOrder()) {
                var block = blockMap.get(color).get();
                event.register((state, world, pos, tintIndex) -> tintIndex == 0 ? color.getRgb() : 0xFFFFFFFF,
                        block);
            }
        }
        // 温度调节器：内板（tintindex 0）按温度染色，公式移植自气动工艺压缩铁块。
        //
        // \u26d4 \u8fd9\u91cc\u53ea\u80fd\u8bfb BlockState\uff0c**\u4e0d\u80fd\u53bb\u67e5 BlockEntity**\uff1a
        // \u533a\u5757\u7f51\u683c\u662f\u5728 RenderChunkRegion \u4e0a\u70d8\u7119\u7684\uff0c\u5b83\u7684 getBlockEntity \u6052\u4e3a null\uff0c
        // \u5728\u8fd9\u91cc\u67e5 BE \u53ea\u4f1a\u6c38\u8fdc\u843d\u5230\u9ed8\u8ba4\u6e29\u5ea6\uff08\u75c7\u72b6\uff1a\u4e0d\u7ba1\u8bbe\u591a\u5c11\u5ea6\u989c\u8272\u90fd\u4e00\u6837\uff09\u3002
        // \u6e29\u5ea6\u5df2\u7531 ThermostatBlockEntity \u91cf\u5316\u6210\u6863\u4f4d\u5199\u8fdb\u72b6\u6001\u3002
        event.register((state, world, pos, tintIndex) -> {
            if (tintIndex != 0 || !state.getValue(TemperatureRegulatorBlock.ENABLED)) {
                // \u672a\u5f00\u542f\uff1a\u4e0d\u7740\u8272\uff0c\u4fdd\u7559\u8d34\u56fe\u539f\u8272\u3002
                return 0xFFFFFFFF;
            }
            long kelvin = TemperatureRegulatorBlock.temperatureForLevel(
                    state.getValue(TemperatureRegulatorBlock.TEMPERATURE_LEVEL));
            return TemperatureColors.forTemperature(kelvin);
        }, ModBlocks.TEMPERATURE_REGULATOR.get());
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuType.ADVANCED_ALLOY_FURNACE_MENU.get(), AdvancedAlloyFurnaceScreen::new);
        event.register(ModMenuType.ME_PATTERN_ASSEMBLY_MENU.get(), PatternAssemblyScreen::new);
        event.register(ModMenuType.OMNIVERSAL_MOLD_HUB_MENU.get(), MoldHubScreen::new);
        event.register(ModMenuType.MULTIBLOCK_ALLOY_FURNACE_MENU.get(), MultiblockAlloyFurnaceScreen::new);
        event.register(ModMenuType.PASSIVE_CRAFTING_HATCH_MENU.get(), PassiveCraftingHatchScreen::new);
        event.register(ModMenuType.ORE_GENERATOR_MENU.get(), OreGeneratorScreen::new);
        event.register(ModMenuType.MUFFLER_HATCH_MENU.get(), MufflerHatchScreen::new);
        event.register(ModMenuType.MAINTENANCE_HATCH_MENU.get(), MaintenanceHatchScreen::new);
        event.register(ModMenuType.DIMENSION_CONFIG_MENU.get(), DimensionConfigScreen::new);
        event.register(ModMenuType.PATTERN_CONVERTER_MENU.get(), PatternConverterScreen::new);
        event.register(ModMenuType.STAFF_LINK_MENU.get(), StaffLinkScreen::new);
    }

    @SubscribeEvent
    public static void onRecipesUpdated(RecipesUpdatedEvent event) {
        // 只登记待刷新，不在此处直接重建：登录路径中本事件、标签包事件与首次进入世界会在极短时间内
        // 连续触发；若分别执行重建，会重复完整构建同一份目录。
        RECIPE_CATALOG_STATE.onClientRecipesReceived();
    }

    @SubscribeEvent
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RECIPE_CATALOG_STATE.resetConnection();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        // 同一连接内切换维度时沿用配方管理器。连接退出或更换时仅清理原客户端目录。
        RecipeManager recipeManager = level == null ? null : level.getRecipeManager();
        if (observedClientRecipeManager != recipeManager) {
            if (observedClientRecipeManager != null) {
                AlloyFurnaceRecipeCatalog.discardSnapshot(observedClientRecipeManager);
            }
            observedClientRecipeManager = recipeManager;
        }
        RECIPE_CATALOG_STATE.observeWorld(level != null);

        if (level == null) {
            return;
        }

        // 合并点：无论脏标记来自登录、标签包还是数据包重载，都在这里统一重建一次。
        if (RECIPE_CATALOG_STATE.beginRebuildWhenReady()) {
            beginRecipeCatalogRebuild(level);
        }

        // 目录构建已在 beginRecipeCatalogRebuild 中同步完成，此处只负责在客户端线程
        // 刷新依赖目录的 JEI 展示与物品属性。
        if (RECIPE_CATALOG_STATE.isAwaitingCatalogRefresh() && AlloyFurnaceRecipeCatalog.isReady(level)) {
            RECIPE_CATALOG_STATE.finishCatalogRefresh();
            onRecipeCatalogReady();
        }
    }

    /**
     * 失效目录并同步重建；客户端目录状态对象记录待执行的 JEI 刷新。
     *
     * <p>失效与构建之间不插入读取：构建按当时读到的 RecipeManager 内容产出快照，若中间有人触发
     * 同步构建，就会白算一份。</p>
     */
    private static void beginRecipeCatalogRebuild(Level level) {
        AlloyFurnaceRecipeCatalog.invalidate(level);
        AlloyFurnaceRecipeCatalog.prewarm(level);
    }

    /** 目录已就绪：在客户端线程刷新依赖它的 JEI 展示与物品属性。 */
    private static void onRecipeCatalogReady() {
        JEIPlugin.refreshAlloyFurnaceRecipes();
        if (Minecraft.getInstance().player != null) {
            EndlessBeafItem.refreshAttackDamage(Minecraft.getInstance().player);
        }
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        // Only react to the tag packet the client actually received. The integrated server also
        // fires this event on its own thread for data-pack loads (including /reload); touching the
        // client recipe catalog or JEI from there fails the reload.
        if (event.getUpdateCause() != TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED) return;

        // Optional recipe adapters may read synced item tags. Recipes are updated before the
        // clientbound tag packet in some login paths, so refresh the catalog after those tags bind.
        //
        // 先置位「标签已到达」再登记重建：onClientTick 的合并点据此放行，避免在标签缺失时
        // 建出一份依赖标签的 adapter 全空的残缺目录。
        RECIPE_CATALOG_STATE.onClientTagsReceived();
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!event.getItemStack().is(ModItems.OMNIVERSAL_PATTERN.get())) return;
        var data = event.getItemStack().get(UComponents.OMNIVERSAL_PATTERN_DATA.get());
        if (data == null) return;
        List<OmniversalPatternData.MoldTagInputSlot> moldTags =
                resolveMoldTagInputs(event.getItemStack(), data);
        event.getToolTip().add(createRecipeTooltip(data.recipeId()));
        if (!data.requiresMold()) {
            event.getToolTip().add(Component.translatable(
                    "tooltip.useless_mod.omniversal_pattern.mold",
                    Component.translatable("tooltip.useless_mod.omniversal_pattern.no_mold"))
                    .withStyle(ChatFormatting.GOLD));
        } else if (!data.displayMolds().isEmpty()) {
            Set<Integer> tagMoldSlots = new HashSet<>();
            for (var moldTag : moldTags) {
                tagMoldSlots.add(moldTag.moldSlot());
            }
            Map<AEItemKey, Integer> moldCounts = new LinkedHashMap<>();
            for (int moldSlot = 0; moldSlot < data.displayMolds().size(); moldSlot++) {
                // Older metadata stored one representative item for every mold slot. A tag-backed
                // mold must be shown by its tag instead of that arbitrary representative.
                if (tagMoldSlots.contains(moldSlot)) continue;
                moldCounts.merge(data.displayMolds().get(moldSlot), 1, Integer::sum);
            }
            moldCounts.forEach((mold, count) ->
                    event.getToolTip().add(createMoldTooltip(mold.getDisplayName(), count)));
            appendMoldTagTooltips(event, moldTags);
        } else if (!moldTags.isEmpty()) {
            appendMoldTagTooltips(event, moldTags);
        } else {
            Component mold = data.displayMold().<Component>map(key -> key.getDisplayName())
                    .orElseGet(() -> Component.translatable("tooltip.useless_mod.omniversal_pattern.unknown_mold"));
            event.getToolTip().add(createMoldTooltip(mold, 1));
        }
    }

    private static void appendMoldTagTooltips(
            ItemTooltipEvent event, List<OmniversalPatternData.MoldTagInputSlot> moldTags) {
        Map<ResourceLocation, Integer> tagCounts = new LinkedHashMap<>();
        for (var moldTag : moldTags) {
            tagCounts.merge(moldTag.tag().location(), 1, Integer::sum);
        }
        tagCounts.forEach((tag, count) -> event.getToolTip().add(
                createMoldTooltip(Component.literal("#" + tag), count)));
    }

    private static Component createMoldTooltip(Component mold, int count) {
        String translationKey = count > 1
                ? "tooltip.useless_mod.omniversal_pattern.mold_count"
                : "tooltip.useless_mod.omniversal_pattern.mold";
        return count > 1
                ? Component.translatable(translationKey, mold, count).withStyle(ChatFormatting.GOLD)
                : Component.translatable(translationKey, mold).withStyle(ChatFormatting.GOLD);
    }

    /**
     * Reconstructs mold tags for old metadata that predates the mold-tag field. This also makes
     * an already encoded pattern update its tooltip without requiring the player to encode it
     * again, while the bound recipe remains the source of truth for execution.
     */
    private static List<OmniversalPatternData.MoldTagInputSlot> resolveMoldTagInputs(
            ItemStack pattern, OmniversalPatternData data) {
        if (!data.requiresMold()) return List.of();
        if (!data.moldTagInputSlots().isEmpty()) {
            return data.moldTagInputSlots();
        }
        var level = Minecraft.getInstance().level;
        if (!AlloyFurnaceRecipeCatalog.isReady(level)) return List.of();
        try {
            var entry = AlloyFurnaceRecipeCatalog.resolve(level, data.identity());
            if (entry.isEmpty() && pattern != null && !pattern.isEmpty()) {
                AEItemKey definition = AEItemKey.of(pattern);
                if (definition != null) {
                    entry = AlloyFurnaceRecipeCatalog.resolvePattern(
                            level, data.identity(), new AEProcessingPattern(definition));
                }
            }
            if (entry.isEmpty()) {
                List<AlloyFurnaceRecipeCatalog.Entry> byId =
                        AlloyFurnaceRecipeCatalog.entries(level).stream()
                                .filter(candidate -> candidate.identity().recipeId().equals(data.recipeId()))
                                .toList();
                if (byId.size() == 1) {
                    entry = Optional.of(byId.getFirst());
                }
            }
            return entry.map(candidate ->
                            OmniversalPatternEncoding.resolveMoldTagInputSlots(candidate.recipe()))
                    .orElse(List.of());
        } catch (RuntimeException ignored) {
            // Tooltips must remain safe while the client recipe catalog is still loading.
            return List.of();
        }
    }

    static Component createRecipeTooltip(ResourceLocation recipeId) {
        return Component.translatable(
                "tooltip.useless_mod.omniversal_pattern.recipe", recipeId.toString())
                .withStyle(ChatFormatting.DARK_GRAY);
    }
}
