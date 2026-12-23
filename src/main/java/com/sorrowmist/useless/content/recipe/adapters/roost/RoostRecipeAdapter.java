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
import net.tarantel.chickenroost.item.base.ChickenSeedBase;
import net.tarantel.chickenroost.recipes.ModRecipes;
import net.tarantel.chickenroost.recipes.RoostRecipe;
import net.tarantel.chickenroost.util.Config;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** 鸡舍生产：资源鸡作为模具，每次消耗一份饲料，按原配方产出，不计算鸡的等级和经验。 */
public final class RoostRecipeAdapter implements IRecipeAdapter<RoostRecipe> {
    private static final long BASE_ENERGY = 2_000L;
    private static final Pattern FEED_TIER = Pattern.compile("c:seeds/tier([0-9]{1,9})(?:orup)?");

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
        // 与 RoostTile 的生产周期一致，保留数据包对单条配方时间的修改。
        long ticks = (long) recipe.time() * Config.roost_speed_tick.get();
        return AlloyFurnaceRecipeBuilder.create()
                .input(recipe.ingredient0(), 1L)
                .mold(recipe.ingredient1())
                .output(recipe.output())
                .energy(feedEnergy(recipe.ingredient0()))
                .processTime(Math.clamp(ticks, 1, Integer.MAX_VALUE))
                .build(AdapterUtils.convertedId(holder.id()));
    }

    /** 按配方要求的最低饲料阶级计费，T1 为 2000 FE，每升一阶翻倍。 */
    static long feedEnergy(Ingredient feed) {
        int index = minimumFeedTierIndex(feed);
        return index >= Long.numberOfLeadingZeros(BASE_ENERGY) ? Long.MAX_VALUE : BASE_ENERGY << index;
    }

    private static int minimumFeedTierIndex(Ingredient feed) {
        var tag = AdapterUtils.directItemTag(feed);
        if (tag.isPresent()) {
            var match = FEED_TIER.matcher(tag.get().location().toString());
            if (match.matches()) return Math.max(0, Integer.parseInt(match.group(1)) - 1);
        }

        // 配方同步后标签可能已展开。Roost 的 getCurrentMaxXp() 返回从 0 开始的饲料阶级索引。
        int lowest = Integer.MAX_VALUE;
        for (ItemStack stack : feed.getItems()) {
            if (stack.getItem() instanceof ChickenSeedBase seed) {
                lowest = Math.min(lowest, seed.getCurrentMaxXp());
            }
        }
        return lowest == Integer.MAX_VALUE ? 0 : Math.max(0, lowest);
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
