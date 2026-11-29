package com.sorrowmist.useless.command;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.AEKeyTypes;
import appeng.api.stacks.GenericStack;
import com.sorrowmist.useless.InventoryTestBootstrap;
import com.sorrowmist.useless.compat.AE2Compat;
import com.sorrowmist.useless.compat.forge1201.component.ComponentAccess;
import com.sorrowmist.useless.compat.forge1201.recipe.NativeProcessingPatterns;
import com.sorrowmist.useless.compat.forge1201.registry.DeferredHolder;
import com.sorrowmist.useless.content.blockentities.AdvancedAlloyFurnaceBlockEntity;
import com.sorrowmist.useless.content.blockentities.multiblock.MePatternAssemblyBlockEntity;
import com.sorrowmist.useless.content.blockentities.multiblock.MultiblockAlloyFurnaceCoreBlockEntity;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.OmniversalPatternDetails;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.OmniversalPatternEncoding;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.OmniversalPatternRepair;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeCatalog;
import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeIdentity;
import com.sorrowmist.useless.content.recipe.CountedIngredient;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;
import com.sorrowmist.useless.core.component.OmniversalPatternData;
import com.sorrowmist.useless.core.component.UComponents;
import com.sorrowmist.useless.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class Origin121FixA2A3PatternRepairTest {
    private static final ResourceLocation ID = new ResourceLocation("test", "eternal_singularity");
    private Object registryObject;
    private Object oldItem;
    private Field value;
    @BeforeAll static void bootstrap() throws ClassNotFoundException {
        InventoryTestBootstrap.initialize();
        try (var mods = mockStatic(ModList.class)) {
            mods.when(ModList::get).thenReturn(mock(ModList.class));
            Class.forName(ModItems.class.getName());
        }
    }

    @BeforeEach void bindPatternItemWithoutForgeRegistration() throws Exception {
        var delegate = DeferredHolder.class.getDeclaredField("delegate");
        delegate.setAccessible(true);
        registryObject = delegate.get(ModItems.OMNIVERSAL_PATTERN);
        value = registryObject.getClass().getDeclaredField("value");
        value.setAccessible(true);
        oldItem = value.get(registryObject);
        value.set(registryObject, Items.PAPER);
    }

    @AfterEach void restoreRegistration() throws Exception {
        if (value != null) value.set(registryObject, oldItem);
    }

    private static ItemStack pattern() {
        var stack = new ItemStack(Items.PAPER);
        NativeProcessingPatterns.write(stack,
                List.of(new GenericStack(AEItemKey.of(Items.IRON_INGOT), 3_000_000_007L)),
                List.of(new GenericStack(AEItemKey.of(Items.DIAMOND), 1)));
        ComponentAccess.set(stack, UComponents.OMNIVERSAL_PATTERN_DATA.get(), new OmniversalPatternData(
                OmniversalPatternData.CURRENT_VERSION, ID, "old", "avaritia", false,
                Optional.empty(), List.of(), List.of(), List.of(), List.of(), List.of(0), List.of()));
        return stack;
    }

    @Test void decodableButSemanticallyStalePatternsNeedRepairToo() {
        var level = mock(Level.class);
        var stack = pattern();
        try (var decode = mockStatic(PatternDetailsHelper.class);
             var encoding = mockStatic(OmniversalPatternEncoding.class)) {
            decode.when(() -> PatternDetailsHelper.decodePattern(stack, level)).thenReturn(mock(OmniversalPatternDetails.class));
            encoding.when(() -> OmniversalPatternEncoding.isStale(stack, level)).thenReturn(true);
            assertTrue(OmniversalPatternRepair.needsRepair(stack, level));
            encoding.when(() -> OmniversalPatternEncoding.isStale(stack, level)).thenReturn(false);
            assertFalse(OmniversalPatternRepair.needsRepair(stack, level));
            decode.when(() -> PatternDetailsHelper.decodePattern(stack, level)).thenThrow(new IllegalArgumentException("old"));
            assertTrue(OmniversalPatternRepair.needsRepair(stack, level));
            assertFalse(OmniversalPatternRepair.needsRepair(new ItemStack(Items.DIAMOND), level));
            assertFalse(OmniversalPatternRepair.needsRepair(null, level));
        }
    }

    @Test void stableRecipeIdRebuildsEvenABrokenOldPayloadAndPreservesStackCount() {
        var level = mock(Level.class);
        var stack = pattern();
        stack.setCount(2);
        stack.getTag().remove("in");
        var snapshot = stack.getTag().copy();
        var current = new AlloyFurnaceRecipeCatalog.Entry(new AlloyFurnaceRecipeIdentity(ID, "new"),
                mock(AdvancedAlloyFurnaceRecipe.class), "avaritia");
        var rebuilt = pattern();
        rebuilt.getOrCreateTag().putBoolean("rebuilt", true);
        try (var catalog = mockStatic(AlloyFurnaceRecipeCatalog.class);
             var encoding = mockStatic(OmniversalPatternEncoding.class, CALLS_REAL_METHODS)) {
            catalog.when(() -> AlloyFurnaceRecipeCatalog.entries(level, "avaritia")).thenReturn(List.of(current));
            encoding.when(() -> OmniversalPatternEncoding.reencodeFromRecipe(current, level)).thenReturn(rebuilt);
            var result = OmniversalPatternRepair.rebuild(stack, level);
            assertSame(rebuilt, result);
            assertEquals(2, result.getCount());
            assertEquals(snapshot, stack.getTag());
            catalog.verify(() -> AlloyFurnaceRecipeCatalog.findPatternScale(any(), anyString(), any(), any()), never());
            encoding.when(() -> OmniversalPatternEncoding.reencodeFromRecipe(current, level))
                    .thenThrow(new IllegalArgumentException("unencodable"));
            assertTrue(OmniversalPatternRepair.rebuild(stack, level).isEmpty());
            assertEquals(snapshot, stack.getTag());
        }
    }

    @Test void recipeIdRepairPrefersTheSavedPredictionPayloadWhenItStillMatches() {
        var level = mock(Level.class);
        var stack = pattern();
        var prediction = new ItemStack(Items.DIAMOND);
        prediction.getOrCreateTagElement("data_model").putString("id", "hostilenetworks:zombie");
        NativeProcessingPatterns.write(stack,
                List.of(new GenericStack(AEItemKey.of(Items.IRON_INGOT), 3_000_000_007L)),
                List.of(new GenericStack(AEItemKey.of(prediction), 1)));
        ComponentAccess.set(stack, UComponents.OMNIVERSAL_PATTERN_DATA.get(), new OmniversalPatternData(
                OmniversalPatternData.CURRENT_VERSION, ID, "old", RecipeSourceIds.HOSTILE_NETWORKS, false,
                Optional.empty(), List.of(), List.of(), List.of(), List.of(), List.of(0), List.of()));
        var snapshot = stack.getTag().copy();

        var recipe = mock(AdvancedAlloyFurnaceRecipe.class);
        when(recipe.inputs()).thenReturn(List.of(new CountedIngredient(Ingredient.of(Items.IRON_INGOT), 3_000_000_007L)));
        when(recipe.outputs()).thenReturn(List.of(new ItemStack(Items.EMERALD), prediction));
        var current = new AlloyFurnaceRecipeCatalog.Entry(new AlloyFurnaceRecipeIdentity(ID, "new"),
                recipe, RecipeSourceIds.HOSTILE_NETWORKS);
        try (var types = mockStatic(AEKeyTypes.class);
             var catalog = mockStatic(AlloyFurnaceRecipeCatalog.class, invocation -> {
                 if (invocation.getMethod().getName().equals("entries")) return List.of(current);
                 return invocation.callRealMethod();
             }); var ae2 = mockStatic(PatternDetailsHelper.class)) {
            types.when(() -> AEKeyTypes.get(AEKeyType.items().getId())).thenReturn(AEKeyType.items());

            var repaired = OmniversalPatternRepair.rebuild(stack, level);

            assertFalse(repaired.isEmpty());
            assertEquals(snapshot.get("in"), repaired.getTag().get("in"));
            assertEquals(snapshot.get("out"), repaired.getTag().get("out"));
            assertEquals(current.identity(), ComponentAccess.get(repaired, UComponents.OMNIVERSAL_PATTERN_DATA.get()).identity());
            assertEquals(snapshot, stack.getTag());
        }
    }

    @Test void genuinelyIncompatibleInputFallsBackToTheCurrentRecipe() {
        var level = mock(Level.class);
        var stack = pattern();
        var recipe = mock(AdvancedAlloyFurnaceRecipe.class);
        var current = new AlloyFurnaceRecipeCatalog.Entry(new AlloyFurnaceRecipeIdentity(ID, "new"), recipe, "avaritia");
        var repaired = pattern();
        NativeProcessingPatterns.write(repaired,
                List.of(new GenericStack(AEItemKey.of(Items.COPPER_INGOT), 1)),
                List.of(new GenericStack(AEItemKey.of(Items.DIAMOND), 1)));
        try (var types = mockStatic(AEKeyTypes.class); var catalog = mockStatic(AlloyFurnaceRecipeCatalog.class);
             var encoding = mockStatic(OmniversalPatternEncoding.class, CALLS_REAL_METHODS)) {
            types.when(() -> AEKeyTypes.get(AEKeyType.items().getId())).thenReturn(AEKeyType.items());
            catalog.when(() -> AlloyFurnaceRecipeCatalog.entries(level, "avaritia")).thenReturn(List.of(current));
            catalog.when(() -> AlloyFurnaceRecipeCatalog.findPatternScale(eq(level), eq("avaritia"), eq(recipe), any()))
                    .thenReturn(OptionalLong.empty());
            encoding.when(() -> OmniversalPatternEncoding.reencodeFromRecipe(current, level)).thenReturn(repaired);

            assertSame(repaired, OmniversalPatternRepair.rebuild(stack, level));
            catalog.verify(() -> AlloyFurnaceRecipeCatalog.findPatternScale(eq(level), eq("avaritia"), eq(recipe), any()));
        }
    }

    @Test void identityFallbackReusesNativePayloadWithoutNarrowingLongCounts() {
        var level = mock(Level.class);
        var stack = pattern();
        var current = new AlloyFurnaceRecipeCatalog.Entry(new AlloyFurnaceRecipeIdentity(ID, "new"),
                mock(AdvancedAlloyFurnaceRecipe.class), "avaritia");
        try (var types = mockStatic(AEKeyTypes.class); var catalog = mockStatic(AlloyFurnaceRecipeCatalog.class)) {
            types.when(() -> AEKeyTypes.get(AEKeyType.items().getId())).thenReturn(AEKeyType.items());
            catalog.when(() -> AlloyFurnaceRecipeCatalog.resolvePattern(eq(level), eq("avaritia"), any(), any()))
                    .thenAnswer(call -> {
                        var source = (appeng.crafting.pattern.AEProcessingPattern) call.getArgument(3);
                        assertEquals(3_000_000_007L, source.getInputs()[0].getMultiplier());
                        return Optional.of(current);
                    });
            catalog.when(() -> AlloyFurnaceRecipeCatalog.findPatternScale(eq(level), eq("avaritia"), eq(current.recipe()), any()))
                    .thenReturn(OptionalLong.of(1));
            var repaired = OmniversalPatternRepair.rebuild(stack, level);
            assertFalse(repaired.isEmpty());
            assertEquals(stack.getTag().get("in"), repaired.getTag().get("in"));
            assertEquals(stack.getTag().get("out"), repaired.getTag().get("out"));
        }
    }

    @Test void commandPreviewReportsRepairsWithoutWritingSlotsOrRefreshingProviders() {
        var level = mock(ServerLevel.class);
        var player = mock(ServerPlayer.class);
        var inventory = new Inventory(player);
        var linkedTool = new ItemStack(Items.BOOK);
        ComponentAccess.set(linkedTool, UComponents.WIRELESS_LINK_TARGET.get(), GlobalPos.of(Level.OVERWORLD, BlockPos.ZERO));
        inventory.items.set(0, linkedTool);
        when(player.getInventory()).thenReturn(inventory);
        when(player.level()).thenReturn(level);

        var grid = mock(IGrid.class);
        var machine = mock(AdvancedAlloyFurnaceBlockEntity.class);
        var slots = mock(InternalInventory.class);
        when(grid.getMachineClasses()).thenReturn(List.of(AdvancedAlloyFurnaceBlockEntity.class));
        when(grid.getActiveMachines(AdvancedAlloyFurnaceBlockEntity.class)).thenReturn(Set.of(machine));
        when(machine.getTerminalPatternInventory()).thenReturn(slots);
        var stale = pattern();
        var identical = pattern();
        var unresolved = pattern();
        var fixed = stale.copy();
        fixed.getOrCreateTag().putBoolean("rebuilt", true);
        var snapshot = stale.getTag().copy();
        when(slots.size()).thenReturn(3);
        when(slots.getStackInSlot(0)).thenReturn(stale);
        when(slots.getStackInSlot(1)).thenReturn(identical);
        when(slots.getStackInSlot(2)).thenReturn(unresolved);

        try (var mods = mockStatic(ModList.class); var access = mockStatic(AE2Compat.class);
             var repair = mockStatic(OmniversalPatternRepair.class)) {
            mods.when(ModList::get).thenReturn(mock(ModList.class));
            access.when(() -> AE2Compat.resolveLinkedGrid(linkedTool, player)).thenReturn(new AE2Compat.LinkedGridAccess(grid, null));
            repair.when(() -> OmniversalPatternRepair.needsRepair(any(), eq(level))).thenReturn(true);
            repair.when(() -> OmniversalPatternRepair.rebuild(stale, level)).thenReturn(fixed);
            repair.when(() -> OmniversalPatternRepair.rebuild(identical, level)).thenReturn(identical.copy());
            repair.when(() -> OmniversalPatternRepair.rebuild(unresolved, level)).thenReturn(ItemStack.EMPTY);

            var preview = OmniversalPatternRepairService.repair(player, true);
            var expected = new OmniversalPatternRepairService.RepairReport(3, 3, 1, 1, 0);
            assertEquals(expected, preview.report());
            assertEquals(snapshot, stale.getTag());
            verify(slots, never()).setItemDirect(anyInt(), any());
            verify(machine, never()).onPatternsRebuilt();

            assertEquals(expected, OmniversalPatternRepairService.repair(player, false).report());
            verify(slots).setItemDirect(0, fixed);
            verify(slots, never()).setItemDirect(eq(1), any());
            verify(slots, never()).setItemDirect(eq(2), any());
            verify(slots, never()).getStackInSlot(3);
            verify(machine).onPatternsRebuilt();
        }
    }

    @Test void machineLifecycleAndProviderPathsDoNotCallRepair() throws Exception {
        var repairOwner = Type.getInternalName(OmniversalPatternRepair.class);
        var commandOwner = Type.getInternalName(OmniversalPatternRepairService.class);
        var encodingOwner = Type.getInternalName(OmniversalPatternEncoding.class);
        for (Class<?> machine : List.of(AdvancedAlloyFurnaceBlockEntity.class,
                MePatternAssemblyBlockEntity.class, MultiblockAlloyFurnaceCoreBlockEntity.class)) {
            var code = new ClassNode();
            try (var input = machine.getResourceAsStream("/" + Type.getInternalName(machine) + ".class")) {
                assertNotNull(input);
                new ClassReader(input).accept(code, 0);
            }
            for (var method : code.methods) {
                for (var instruction : method.instructions) {
                    if (!(instruction instanceof MethodInsnNode call)) continue;
                    assertFalse(call.owner.equals(repairOwner) || call.owner.equals(commandOwner)
                            || call.owner.equals(encodingOwner) && call.name.startsWith("reencode"),
                            () -> machine.getSimpleName() + "." + method.name + " calls " + call.name);
                }
            }
        }
    }
}
