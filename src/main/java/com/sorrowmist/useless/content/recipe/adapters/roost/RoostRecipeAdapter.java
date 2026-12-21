package com.sorrowmist.useless.content.recipe.adapters.roost;

import com.sorrowmist.useless.api.recipe.AlloyFurnaceRecipeBuilder;
import com.sorrowmist.useless.api.recipe.IRecipeAdapter;
import com.sorrowmist.useless.content.recipe.AdapterUtils;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.tarantel.chickenroost.item.base.ChickenItemBase;
import net.tarantel.chickenroost.recipes.ModRecipes;
import net.tarantel.chickenroost.recipes.RoostRecipe;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 鸡舍生产：资源鸡作为模具，每次消耗一份饲料，按原配方产出，不计算鸡的等级和经验。 */
public final class RoostRecipeAdapter implements IRecipeAdapter<RoostRecipe> {
    @Override
    public String sourceId() {
        return RecipeSourceIds.CHICKEN_ROOST;
    }

    @Override
    public Class<RoostRecipe> getRecipeClass() {
        return RoostRecipe.class;
    }

    @Override
    public @Nullable ItemStack getMoldItem() {
        return null; // 每条鸡舍配方独立指定鸡的种类。
    }

    @Override
    public boolean matchesMold(@Nullable ItemStack mold) {
        return mold != null && !mold.isEmpty() && mold.getItem() instanceof ChickenItemBase;
    }

    @Override
    public @Nullable AdvancedAlloyFurnaceRecipe convert(RecipeHolder<RoostRecipe> holder, Level level) {
        RoostRecipe recipe = holder.value();
        if (recipe.ingredient0().isEmpty() || recipe.ingredient1().isEmpty() || recipe.output().isEmpty()) {
            return null;
        }
        return AlloyFurnaceRecipeBuilder.create()
                .input(recipe.ingredient0(), 1L)
                .mold(recipe.ingredient1())
                .output(recipe.output())
                .energy(AdapterUtils.DEFAULT_ENERGY)
                .processTime(AdapterUtils.DEFAULT_PROCESS_TIME)
                .build(AdapterUtils.convertedId(holder.id()));
    }

    @Override
    public List<RecipeHolder<RoostRecipe>> findMatchingRecipes(
            Level level, Map<Ingredient, Long> mergedInputs, Map<FluidStack, Long> mergedFluids,
            @Nullable ItemStack mold) {
        if (!matchesMold(mold) || mergedInputs.isEmpty()) return List.of();

        // 鸡舍自身可配置为免饲料，合金炉始终按配方的饲料条件匹配。
        List<RecipeHolder<RoostRecipe>> matches = new ArrayList<>();
        for (var holder : level.getRecipeManager().getAllRecipesFor(ModRecipes.ROOST_TYPE.get())) {
            RoostRecipe recipe = holder.value();
            if (recipe.ingredient1().test(mold) && AdapterUtils.hasMatchingIngredient(mergedInputs, recipe.ingredient0())) {
                matches.add(holder);
            }
        }
        return matches;
    }
}
