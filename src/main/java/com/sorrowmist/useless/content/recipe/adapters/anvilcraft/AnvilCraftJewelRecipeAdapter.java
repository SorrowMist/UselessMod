package com.sorrowmist.useless.content.recipe.adapters.anvilcraft;

import com.sorrowmist.useless.api.recipe.IRecipeAdapter;
import com.sorrowmist.useless.compat.forge1201.recipe.DataComponentIngredient;
import com.sorrowmist.useless.compat.forge1201.recipe.RecipeHolder;
import com.sorrowmist.useless.content.recipe.AdapterUtils;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;
import dev.dubhe.anvilcraft.data.recipe.jewel.JewelCraftingRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeHooks;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Copies the native jewel menu's fixed result and Curse of Vanishing, using its sample as a mold. */
public final class AnvilCraftJewelRecipeAdapter implements IRecipeAdapter<JewelCraftingRecipe> {
    @Override public String sourceId() { return RecipeSourceIds.ANVILCRAFT; }

    @Override public Class<JewelCraftingRecipe> getRecipeClass() { return JewelCraftingRecipe.class; }

    @Override @Nullable public ItemStack getMoldItem() { return null; }

    @Override public boolean matchesMold(@Nullable ItemStack mold) { return false; } // Two molds required.

    @Override
    public List<AdvancedAlloyFurnaceRecipe> convertAll(RecipeHolder<JewelCraftingRecipe> holder, Level level) {
        if (holder == null || holder.value().getClass() != JewelCraftingRecipe.class) return List.of();
        JewelCraftingRecipe source = holder.value();
        ItemStack result = source.getResult().copy();
        Ingredient table = AnvilCraftInputs.mold("jewelcrafting_table");
        if (result.isEmpty() || table.isEmpty() || source.getIngredients().isEmpty()) return List.of();
        AnvilCraftBatch batch = new AnvilCraftBatch();
        for (Ingredient material : source.getIngredients()) {
            if (ForgeHooks.hasNoElements(material)) return List.of();
            batch.input(material, 1);
        }
        batch.mold(table, 1);
        batch.mold(DataComponentIngredient.of(true, result), 1);
        result.enchant(Enchantments.VANISHING_CURSE, 1);
        batch.output(result, 1);
        AdvancedAlloyFurnaceRecipe recipe = batch.finish(AdapterUtils.convertedId(holder.id()));
        return recipe == null ? List.of() : List.of(recipe);
    }
}
