package com.sorrowmist.useless.init;

import net.minecraft.world.item.crafting.RecipeManager;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientRecipeCatalogStateTest {
    private final ClientRecipeCatalogState state = new ClientRecipeCatalogState();
    private final RecipeManager manager = new RecipeManager();

    @Test
    void landingInAnotherDimensionDoesNotRebuildForTheSameRecipeManager() {
        state.onRecipesReceived(manager, false);
        assertFalse(state.canBuild(manager));
        assertFalse(state.takeRefresh(manager));
        state.onTagsReceived();
        assertTrue(state.canBuild(manager));
        assertTrue(state.takeRefresh(manager));
        assertFalse(state.takeRefresh(manager));
        state.onRecipesReceived(manager, false);
        assertTrue(state.takeRefresh(manager));
    }

    @Test
    void reconnectDoesNotUseAnEarlierConnectionsSyncState() {
        state.onRecipesReceived(manager, true);
        assertTrue(state.takeRefresh(manager));
        assertSame(manager, state.disconnect());
        RecipeManager next = new RecipeManager();
        state.onTagsReceived();
        for (int i = 0; i <= ClientRecipeCatalogState.TAG_WAIT_TICKS; i++) {
            assertFalse(state.takeRefresh(next));
        }
        assertFalse(state.canBuild(next));
        state.onRecipesReceived(next, false);
        assertFalse(state.takeRefresh(manager));
        assertTrue(state.takeRefresh(next));
    }

    @Test
    void aLateTagPacketRefreshesTheFallbackBuiltFromSyncedRecipes() {
        state.onRecipesReceived(manager, false);
        for (int i = 1; i < ClientRecipeCatalogState.TAG_WAIT_TICKS; i++) {
            assertFalse(state.takeRefresh(manager));
        }
        assertTrue(state.takeRefresh(manager));
        assertTrue(state.canBuild(manager));
        assertFalse(state.takeRefresh(manager));
        state.onTagsReceived();
        assertTrue(state.takeRefresh(manager));
    }
}
