package com.sorrowmist.useless.init;

import appeng.api.stacks.AEItemKey;
import appeng.crafting.pattern.AEProcessingPattern;
import com.sorrowmist.useless.UselessMod;
import com.sorrowmist.useless.api.enums.EnumColor;
import com.sorrowmist.useless.client.gui.AdvancedAlloyFurnaceScreen;
import com.sorrowmist.useless.client.gui.PatternAssemblyScreen;
import com.sorrowmist.useless.client.gui.MaintenanceHatchScreen;
import com.sorrowmist.useless.client.gui.MufflerHatchScreen;
import com.sorrowmist.useless.client.gui.MoldHubScreen;
import com.sorrowmist.useless.client.gui.MultiblockAlloyFurnaceScreen;
import com.sorrowmist.useless.client.gui.PassiveCraftingHatchScreen;
import com.sorrowmist.useless.client.gui.OreGeneratorScreen;
import com.sorrowmist.useless.client.gui.DimensionConfigScreen;
import com.sorrowmist.useless.client.gui.StaffLinkScreen;
import com.sorrowmist.useless.client.render.CreatorDollBounceRenderer;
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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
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
import java.util.Set;

@EventBusSubscriber(modid = UselessMod.MODID, value = Dist.CLIENT)
public class ClientSetup {
    private static final ClientRecipeCatalogState RECIPE_CATALOG_STATE = new ClientRecipeCatalogState();

    public static void modifyBakedModels(ModelEvent.ModifyBakingResult event) {
        CtmModelRegistrar.modifyBakingResult(event);
    }

    public static void registerGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register("supervisor", SupervisorModelLoader.INSTANCE);
    }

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

    public static void registerScreens(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
        MenuScreens.register(ModMenuType.ADVANCED_ALLOY_FURNACE_MENU.get(), AdvancedAlloyFurnaceScreen::new);
        MenuScreens.register(ModMenuType.ME_PATTERN_ASSEMBLY_MENU.get(), PatternAssemblyScreen::new);
        MenuScreens.register(ModMenuType.OMNIVERSAL_MOLD_HUB_MENU.get(), MoldHubScreen::new);
        MenuScreens.register(ModMenuType.MULTIBLOCK_ALLOY_FURNACE_MENU.get(), MultiblockAlloyFurnaceScreen::new);
        MenuScreens.register(ModMenuType.PASSIVE_CRAFTING_HATCH_MENU.get(), PassiveCraftingHatchScreen::new);
        MenuScreens.register(ModMenuType.MAINTENANCE_HATCH_MENU.get(), MaintenanceHatchScreen::new);
        MenuScreens.register(ModMenuType.MUFFLER_HATCH_MENU.get(), MufflerHatchScreen::new);
        MenuScreens.register(ModMenuType.ORE_GENERATOR_MENU.get(), OreGeneratorScreen::new);
        MenuScreens.register(ModMenuType.DIMENSION_CONFIG_MENU.get(), DimensionConfigScreen::new);
        MenuScreens.register(ModMenuType.PATTERN_CONVERTER_MENU.get(), PatternConverterScreen::new);
        MenuScreens.register(ModMenuType.STAFF_LINK_MENU.get(), StaffLinkScreen::new);
        });
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRecipesUpdated(RecipesUpdatedEvent event) {
        RecipeManager manager = event.getRecipeManager();
        AlloyFurnaceRecipeCatalog.discardSnapshot(manager);
        // Forge shares static tag data between its integrated server and client.
        RECIPE_CATALOG_STATE.onRecipesReceived(manager, Minecraft.getInstance().hasSingleplayerServer());
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RecipeManager previous = RECIPE_CATALOG_STATE.disconnect();
        if (previous != null) AlloyFurnaceRecipeCatalog.discardSnapshot(previous);
    }

    /** JEMI imports a snapshot at registration time, after EMI's recipe and tag sync gate. */
    public static boolean prepareRecipeCatalogForViewer(Level level) {
        if (level == null || !RECIPE_CATALOG_STATE.canBuild(level.getRecipeManager())) return false;
        AlloyFurnaceRecipeCatalog.prewarm(level);
        return true;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        com.sorrowmist.useless.client.gui.FurnaceScreenScaler.update();
        Level level = Minecraft.getInstance().level;
        if (level == null || !RECIPE_CATALOG_STATE.takeRefresh(level.getRecipeManager())) return;
        AlloyFurnaceRecipeCatalog.prewarm(level);
        onRecipeCatalogReady();
    }

    /** 目录已就绪：在客户端线程刷新依赖它的 JEI 展示与物品属性。 */
    private static void onRecipeCatalogReady() {
        if (net.minecraftforge.fml.ModList.get().isLoaded("jei")) {
            JEIPlugin.refreshAlloyFurnaceRecipes();
        }
        if (Minecraft.getInstance().player != null) {
            EndlessBeafItem.refreshAttackDamage(Minecraft.getInstance().player);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        // The integrated server already bound its shared static tags before sending recipes.
        if (event.getUpdateCause() != TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED
                || !event.shouldUpdateStaticData()) return;
        Level level = Minecraft.getInstance().level;
        if (level != null) AlloyFurnaceRecipeCatalog.discardSnapshot(level.getRecipeManager());
        RECIPE_CATALOG_STATE.onTagsReceived();
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!event.getItemStack().is(ModItems.OMNIVERSAL_PATTERN.get())) return;
        var data = com.sorrowmist.useless.compat.forge1201.component.ComponentAccess.get(event.getItemStack(), UComponents.OMNIVERSAL_PATTERN_DATA.get());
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
            for (var mold : moldCounts.entrySet()) {
                appendMoldTooltip(event, mold.getKey().getDisplayName(), mold.getValue());
            }
            appendMoldTagTooltips(event, moldTags);
        } else if (!moldTags.isEmpty()) {
            appendMoldTagTooltips(event, moldTags);
        } else {
            Component mold = data.displayMold().<Component>map(key -> key.getDisplayName())
                    .orElseGet(() -> Component.translatable("tooltip.useless_mod.omniversal_pattern.unknown_mold"));
            event.getToolTip().add(Component.translatable(
                    "tooltip.useless_mod.omniversal_pattern.mold", mold).withStyle(ChatFormatting.GOLD));
        }
    }

    private static void appendMoldTagTooltips(
            ItemTooltipEvent event, List<OmniversalPatternData.MoldTagInputSlot> moldTags) {
        if (moldTags.isEmpty()) return;
        Map<ResourceLocation, Integer> tagCounts = new LinkedHashMap<>();
        for (var moldTag : moldTags) {
            tagCounts.merge(moldTag.tag().location(), 1, Integer::sum);
        }
        for (var tag : tagCounts.entrySet()) {
            appendMoldTooltip(event, Component.literal("#" + tag.getKey()), tag.getValue());
        }
    }

    private static void appendMoldTooltip(ItemTooltipEvent event, Component mold, int amount) {
        var line = amount == 1
                ? Component.translatable("tooltip.useless_mod.omniversal_pattern.mold", mold)
                : Component.translatable("tooltip.useless_mod.omniversal_pattern.mold_count", mold, amount);
        event.getToolTip().add(line.withStyle(ChatFormatting.GOLD));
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
                    entry = java.util.Optional.of(byId.get(0));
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
    @EventBusSubscriber(modid = UselessMod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        @SubscribeEvent public static void modifyBakedModels(ModelEvent.ModifyBakingResult event) { ClientSetup.modifyBakedModels(event); }
        @SubscribeEvent public static void bakingCompleted(ModelEvent.BakingCompleted event) { CtmModelRegistrar.bakingCompleted(event); }
        @SubscribeEvent public static void registerGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) { ClientSetup.registerGeometryLoaders(event); }
        @SubscribeEvent public static void onItemColor(RegisterColorHandlersEvent.Item event) { ClientSetup.onItemColor(event); }
        @SubscribeEvent public static void onBlockColor(RegisterColorHandlersEvent.Block event) { ClientSetup.onBlockColor(event); }
        @SubscribeEvent public static void registerScreens(FMLClientSetupEvent event) { ClientSetup.registerScreens(event); }
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(ModBlockEntities.CREATOR_DOLL.get(), CreatorDollBounceRenderer::new);
        }
    }
}
