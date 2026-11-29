package com.sorrowmist.useless.content.recipe.adapters.anvilcraft;

import com.sorrowmist.useless.compat.forge1201.recipe.RecipeHolder;
import dev.dubhe.anvilcraft.api.recipe.AnvilRecipeManager;
import dev.dubhe.anvilcraft.data.recipe.anvil.AnvilRecipe;
import dev.dubhe.anvilcraft.data.recipe.anvil.outcome.SpawnItem;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.item.HasItem;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.item.HasItemIngredient;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class AnvilCraftGeneratedRecipes {
    private AnvilCraftGeneratedRecipes() {}

    static List<RecipeHolder<AnvilRecipe>> collect(Level level) {
        RecipeManager manager = level.getRecipeManager();
        var registries = level.registryAccess();
        List<RecipeHolder<AnvilRecipe>> generated = chargingRecipes();
        // Reconstruct the same generated recipes against the level's manager on both sides.
        // Native AnvilRecipeManager populates its global list on server events only.
        for (var recipe : manager.getAllRecipesFor(RecipeType.CAMPFIRE_COOKING)) {
            add(generated, AnvilRecipe.of(recipe, registries));
        }
        Set<Item> alreadyCooked = new HashSet<>();
        for (var recipe : manager.getAllRecipesFor(RecipeType.SMOKING)) {
            alreadyCooked.add(recipe.getResultItem(registries).getItem());
            add(generated, AnvilRecipe.of(recipe, registries));
        }
        for (var recipe : manager.getAllRecipesFor(RecipeType.BLASTING)) {
            alreadyCooked.add(recipe.getResultItem(registries).getItem());
            add(generated, AnvilRecipe.of(recipe, registries));
        }
        for (var recipe : manager.getAllRecipesFor(RecipeType.SMELTING)) {
            if (!alreadyCooked.contains(recipe.getResultItem(registries).getItem())) {
                add(generated, AnvilRecipe.of(recipe, registries));
            }
        }
        for (var recipe : manager.getAllRecipesFor(RecipeType.CRAFTING)) {
            add(generated, AnvilRecipe.of(recipe, registries));
        }
        if (!level.isClientSide()) {
            // Native script extensions can install recipes outside the synchronized recipe manager.
            Set<ResourceLocation> ids = new HashSet<>();
            for (var holder : generated) ids.add(holder.id());
            for (AnvilRecipe recipe : AnvilRecipeManager.getAnvilRecipeList()) {
                if (!ids.contains(recipe.getId()) && manager.byKey(recipe.getId()).isEmpty()) add(generated, recipe);
            }
        }
        return List.copyOf(generated);
    }

    private static void add(List<RecipeHolder<AnvilRecipe>> recipes, AnvilRecipe recipe) {
        if (recipe != null) recipes.add(RecipeHolder.of(recipe));
    }

    static List<RecipeHolder<AnvilRecipe>> chargingRecipes() {
        List<RecipeHolder<AnvilRecipe>> recipes = new ArrayList<>(3);
        if (AnvilCraftInputs.item("charger") == Items.AIR) return recipes;
        addCharging(recipes, "magnet_ingot", Items.IRON_INGOT, AnvilCraftInputs.item("magnet_ingot"));
        addCharging(recipes, "capacitor", AnvilCraftInputs.item("capacitor_empty"), AnvilCraftInputs.item("capacitor"));
        Item magnet = AnvilCraftInputs.item("magnet");
        addCharging(recipes, "magnet", magnet, magnet);
        return recipes;
    }

    private static void addCharging(List<RecipeHolder<AnvilRecipe>> recipes, String path, Item input, Item output) {
        if (input != Items.AIR && output != Items.AIR) {
            add(recipes, new Charging(AnvilCraftInputs.id("charging/" + path), input, output));
        }
    }

    /** The old charger has fixed, state-independent outputs, not a recipe serializer. */
    static final class Charging extends AnvilRecipe {
        private Charging(ResourceLocation id, Item input, Item output) {
            super(id, new ItemStack(output));
            addPredicates(new HasItemIngredient(Vec3.ZERO,
                    HasItem.ModItemPredicate.of(input).withCount(MinMaxBounds.Ints.atLeast(1))));
            addOutcomes(new SpawnItem(Vec3.ZERO, 1.0, new ItemStack(output)));
        }
    }
}
