package com.sorrowmist.useless.compat.anvilcraft;

import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeManager;
import com.sorrowmist.useless.content.recipe.adapters.anvilcraft.AnvilCraftProcessingRecipeAdapter;
import com.sorrowmist.useless.content.recipe.adapters.anvilcraft.AnvilCraftSmithingRecipeAdapter;
import com.sorrowmist.useless.content.recipe.adapters.anvilcraft.AnvilCraftJewelRecipeAdapter;

public final class AnvilCraftRecipeCompatLoader {
    private AnvilCraftRecipeCompatLoader() {}

    public static void register() {
        var manager = AlloyFurnaceRecipeManager.getInstance();
        manager.registerAdapter(new AnvilCraftProcessingRecipeAdapter());
        manager.registerAdapter(new AnvilCraftSmithingRecipeAdapter());
        manager.registerAdapter(new AnvilCraftJewelRecipeAdapter());
    }
}
