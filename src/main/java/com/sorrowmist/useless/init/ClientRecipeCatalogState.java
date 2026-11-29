package com.sorrowmist.useless.init;

import net.minecraft.world.item.crafting.RecipeManager;

/** Recipe sync belongs to the connection's manager, not to any of its dimension levels. */
final class ClientRecipeCatalogState {
    static final int TAG_WAIT_TICKS = 100;

    private RecipeManager syncedManager;
    private boolean tagsReceived;
    private boolean dirty;
    private int waitTicks;

    synchronized void onRecipesReceived(RecipeManager manager, boolean sharedServerTags) {
        syncedManager = manager;
        tagsReceived |= sharedServerTags;
        dirty = true;
    }

    synchronized void onTagsReceived() {
        tagsReceived = true;
        dirty = true;
    }

    synchronized boolean canBuild(RecipeManager manager) {
        return syncedManager == manager && (tagsReceived || waitTicks >= TAG_WAIT_TICKS);
    }

    synchronized boolean takeRefresh(RecipeManager manager) {
        if (syncedManager != manager || !dirty) return false;
        if (!tagsReceived && waitTicks < TAG_WAIT_TICKS && ++waitTicks < TAG_WAIT_TICKS) return false;
        dirty = false;
        return true;
    }

    synchronized RecipeManager disconnect() {
        RecipeManager previous = syncedManager;
        syncedManager = null;
        tagsReceived = false;
        dirty = false;
        waitTicks = 0;
        return previous;
    }
}
