package com.sorrowmist.useless.content.recipe;

import com.sorrowmist.useless.InventoryTestBootstrap;
import com.sorrowmist.useless.api.enums.AlloyFurnaceMode;
import com.sorrowmist.useless.api.recipe.IRecipeAdapter;
import com.sorrowmist.useless.compat.forge1201.recipe.RecipeHolder;
import com.sorrowmist.useless.event.RecipeAdapterNoticeEvents;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.ModList;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdapterCatalogMigrationTest {
    @BeforeAll static void bootstrap() { InventoryTestBootstrap.initialize(); }
    @BeforeEach @AfterEach void reset() { AdapterGuards.clearFailures(); }

    @Test void explicitRegistrationSourceIsNotOverwrittenOrRequeriedThroughAdapterCode() throws Exception {
        var manager = manager();
        var adapter = new ExplicitSource();
        manager.registerAdapter(adapter, "naturesaura");
        assertEquals(List.of(adapter), manager.getRegisteredAdapters());
        assertEquals("naturesaura", manager.getAdapterSourceId(adapter));
        assertFalse(AdapterGuards.isDisabled(adapter, "sourceId"));
    }

    @Test void aMoldLinkageFailureIsAttributedBeforeTheAdapterIsSkipped() throws Exception {
        var manager = manager();
        manager.registerAdapter(new BrokenMold(), "immersiveengineering");
        assertTrue(manager.getRegisteredAdapters().isEmpty());
        assertEquals(List.of("immersiveengineering"), AdapterGuards.disabledMods());
    }

    @Test void catalogDispatchKeepsOtherAdaptersAndLaterRecipesAfterEnumerationAndRowFailures() throws Exception {
        var broken = new BrokenClass();
        var badRow = new OneBadRow();
        var healthy = new Good();
        var manager = manager();
        for (IRecipeAdapter<?> adapter : List.of(broken, badRow, healthy)) {
            manager.registerAdapter(adapter, "testmod");
        }
        RecipeManager recipes = mock(RecipeManager.class);
        var bad = mock(SmeltingRecipe.class);
        when(bad.getId()).thenReturn(id("bad"));
        var good = mock(SmeltingRecipe.class);
        when(good.getId()).thenReturn(id("good"));
        when(recipes.getRecipes()).thenReturn(List.of(bad, good));
        Level level = mock(Level.class);
        when(level.getRecipeManager()).thenReturn(recipes);
        when(level.registryAccess()).thenReturn(RegistryAccess.EMPTY);
        try (var registry = mockStatic(AlloyFurnaceRecipeManager.class);
             var mods = mockStatic(ModList.class)) {
            mods.when(ModList::get).thenReturn(mock(ModList.class));
            registry.when(AlloyFurnaceRecipeManager::getInstance).thenReturn(manager);
            var ids = AlloyFurnaceRecipeCatalog.entries(level).stream()
                    .map(entry -> entry.identity().recipeId()).toList();
            assertEquals(List.of(id("external_good"), id("healthy_bad"), id("healthy_good")), ids);
        } finally {
            AlloyFurnaceRecipeCatalog.discardSnapshot(recipes);
        }
        assertTrue(AdapterGuards.isDisabled(broken, "getRecipeClass"));
        assertFalse(AdapterGuards.isDisabled(badRow, "convertAll"));
        assertEquals(1, AdapterGuards.skippedItems(badRow, "convertAll"));
    }

    @Test void droppingAClientCatalogKeepsTheIntegratedServersCatalogReady() {
        var clientManager = new RecipeManager();
        var serverManager = new RecipeManager();
        Level client = mock(Level.class);
        Level server = mock(Level.class);
        when(client.getRecipeManager()).thenReturn(clientManager);
        when(server.getRecipeManager()).thenReturn(serverManager);
        try (var mods = mockStatic(ModList.class)) {
            mods.when(ModList::get).thenReturn(mock(ModList.class));
            AlloyFurnaceRecipeCatalog.prewarm(server);
            AlloyFurnaceRecipeCatalog.prewarm(client);
            AlloyFurnaceRecipeCatalog.discardSnapshot(clientManager);
            assertFalse(AlloyFurnaceRecipeCatalog.isReady(client));
            assertTrue(AlloyFurnaceRecipeCatalog.isReady(server));
        } finally {
            AlloyFurnaceRecipeCatalog.discardSnapshot(serverManager);
        }
    }

    @Test void fingerprintLinkageFailureSkipsOneRecipeWithoutAbandoningTheCatalog() throws Exception {
        Class<?> collectedClass = Class.forName(AlloyFurnaceRecipeCatalog.class.getName() + "$CollectedRecipe");
        var ctor = collectedClass.getDeclaredConstructor(AdvancedAlloyFurnaceRecipe.class, String.class); ctor.setAccessible(true);
        var method = AlloyFurnaceRecipeCatalog.class.getDeclaredMethod("fingerprint", collectedClass, Level.class);
        method.setAccessible(true);
        var recipe = converted();
        var level = mock(Level.class); when(level.registryAccess()).thenReturn(RegistryAccess.EMPTY);
        try (var fingerprints = mockStatic(AlloyFurnaceRecipeFingerprint.class)) {
            fingerprints.when(() -> AlloyFurnaceRecipeFingerprint.create(recipe, RegistryAccess.EMPTY))
                    .thenThrow(new NoSuchMethodError("foreign ingredient serializer"));
            assertNull(method.invoke(null, ctor.newInstance(recipe, "pneumaticcraft"), level));
            assertEquals(List.of("pneumaticcraft"), AdapterGuards.disabledMods());
            fingerprints.when(() -> AlloyFurnaceRecipeFingerprint.create(recipe, RegistryAccess.EMPTY)).thenReturn("valid");
            assertNotNull(method.invoke(null, ctor.newInstance(recipe, "pneumaticcraft"), level));
        }
    }

    @Test void loginReportsDisabledSourcesOnceAndIncludesAnActualClickableIssueLink() {
        var player = mock(ServerPlayer.class);
        var event = new PlayerEvent.PlayerLoggedInEvent(player);
        RecipeAdapterNoticeEvents.onLogin(event);
        verify(player, never()).sendSystemMessage(any());
        AdapterGuards.recordModFailure("pneumaticcraft");
        RecipeAdapterNoticeEvents.onLogin(event);
        var messages = ArgumentCaptor.forClass(Component.class);
        verify(player, times(2)).sendSystemMessage(messages.capture());
        var click = messages.getAllValues().get(1).getStyle().getClickEvent();
        assertNotNull(click);
        assertEquals(ClickEvent.Action.OPEN_URL, click.getAction());
        assertEquals("https://github.com/SorrowMist/UselessMod/issues/new", click.getValue());
    }

    private static class Good implements IRecipeAdapter<SmeltingRecipe> {
        @Override public Class<SmeltingRecipe> getRecipeClass() { return SmeltingRecipe.class; }
        @Override public ItemStack getMoldItem() { return new ItemStack(Items.STONE); }
        @Override public List<AdvancedAlloyFurnaceRecipe> convertAll(RecipeHolder<SmeltingRecipe> holder, Level level) {
            return List.of(converted(id("healthy_" + holder.id().getPath())));
        }
    }
    private static final class ExplicitSource extends Good {
        @Override public String sourceId() { throw new NoSuchMethodError("must not query explicit registration"); }
    }
    private static final class BrokenMold extends Good {
        @Override public ItemStack getMoldItem() { throw new NoSuchMethodError("mold API"); }
    }
    private static final class BrokenClass extends Good {
        @Override public Class<SmeltingRecipe> getRecipeClass() { throw new NoSuchMethodError("recipe API"); }
    }
    private static final class OneBadRow extends Good {
        @Override public List<AdvancedAlloyFurnaceRecipe> convertAll(RecipeHolder<SmeltingRecipe> holder, Level level) {
            if (holder.id().getPath().equals("bad")) throw new IllegalArgumentException("bad external row");
            return List.of(converted(id("external_" + holder.id().getPath())));
        }
    }
    private static AlloyFurnaceRecipeManager manager() throws Exception {
        var ctor = AlloyFurnaceRecipeManager.class.getDeclaredConstructor(); ctor.setAccessible(true); return ctor.newInstance();
    }
    private static ResourceLocation id(String path) { return new ResourceLocation("test", path); }
    private static AdvancedAlloyFurnaceRecipe converted() {
        return converted(id("converted"));
    }
    private static AdvancedAlloyFurnaceRecipe converted(ResourceLocation recipeId) {
        return new AdvancedAlloyFurnaceRecipe(recipeId, List.of(new CountedIngredient(Ingredient.of(Items.IRON_INGOT), 1)),
                List.of(), List.of(new ItemStack(Items.GOLD_INGOT)), List.of(), 10, 20, Ingredient.EMPTY, 0,
                Ingredient.of(Items.STONE), AlloyFurnaceMode.NORMAL);
    }
}
