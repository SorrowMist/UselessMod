package com.sorrowmist.useless.content.recipe.adapters.roost;

import appeng.api.stacks.GenericStack;
import com.mojang.logging.LogUtils;
import com.sorrowmist.useless.content.blockentities.AdvancedAlloyFurnaceBlockEntity;
import com.sorrowmist.useless.content.recipe.AdapterUtils;
import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeCatalog;
import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeManager;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;
import com.sorrowmist.useless.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.tarantel.chickenroost.recipes.ModRecipes;
import net.tarantel.chickenroost.recipes.RoostRecipe;
import net.tarantel.chickenroost.util.ModDataComponents;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.sorrowmist.useless.content.machines.advanced_alloy_furnace.layout.AdvancedAlloyFurnaceLayout.INPUT_SLOTS_START;
import static com.sorrowmist.useless.content.machines.advanced_alloy_furnace.layout.AdvancedAlloyFurnaceLayout.MOLD_SLOT;
import static com.sorrowmist.useless.content.machines.advanced_alloy_furnace.layout.AdvancedAlloyFurnaceLayout.OUTPUT_SLOTS_START;

@GameTestHolder("useless_mod")
@PrefixGameTestTemplate(false)
public final class RoostRecipeGameTest {
    private static ItemStack roost(String path) {
        var id = ResourceLocation.fromNamespaceAndPath(RecipeSourceIds.CHICKEN_ROOST, path);
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(id).orElseThrow());
    }

    private static void check(boolean valid, String message) {
        if (!valid) throw new AssertionError(message);
    }

    @GameTest(template = "empty")
    public static void catalogMirrorsLoadedProductionRecipes(GameTestHelper helper) {
        var level = helper.getLevel();
        var source = level.getRecipeManager().getAllRecipesFor(ModRecipes.ROOST_TYPE.get());
        var entries = AlloyFurnaceRecipeCatalog.entries(level, RecipeSourceIds.CHICKEN_ROOST);
        var converted = entries.stream().collect(Collectors.toMap(e -> e.recipe().id(), AlloyFurnaceRecipeCatalog.Entry::recipe));
        int expected = 0;
        for (var holder : source) {
            var r = holder.value();
            if (r.ingredient0().isEmpty() || r.ingredient1().isEmpty() || r.output().isEmpty()) continue;
            expected++;
            var result = converted.get(AdapterUtils.convertedId(holder.id()));
            check(result != null, "Missing conversion for " + holder.id());
            check(result.inputs().size() == 1 && result.inputs().getFirst().count() == 1
                    && result.inputs().getFirst().ingredient().equals(r.ingredient0()), "Feed mismatch " + holder.id());
            check(result.molds().size() == 1 && result.mold().equals(r.ingredient1()), "Mold mismatch " + holder.id());
            check(result.outputs().size() == 1 && ItemStack.matches(result.outputs().getFirst(), r.output()),
                    "Output mismatch " + holder.id());
        }
        check(expected > 0 && converted.size() == expected, "Unexpected catalog size " + converted.size());
        LogUtils.getLogger().info("Roost Ultimate 鸡舍配方转换覆盖：{}/{}", expected, source.size());
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void allLoadedChickenAndFeedPairs(GameTestHelper helper) {
        var level = helper.getLevel();
        var source = level.getRecipeManager().getAllRecipesFor(ModRecipes.ROOST_TYPE.get());
        var manager = AlloyFurnaceRecipeManager.getInstance();
        int pairs = 0;
        for (var holder : source) {
            var r = holder.value();
            if (r.ingredient0().isEmpty() || r.ingredient1().isEmpty() || r.output().isEmpty()) continue;
            for (var chicken : r.ingredient1().getItems()) {
                for (var food : r.ingredient0().getItems()) {
                    var match = manager.findRecipeForCrafting(level, List.of(food), List.of(), List.of(), chicken,
                            List.of(GenericStack.fromItemStack(r.output())), 1L);
                    check(match != null && match.outputs().size() == 1 && ItemStack.matches(match.outputs().getFirst(), r.output()),
                            "Production lookup failed for " + holder.id() + " with " + food + " and " + chicken);
                    pairs++;
                }
            }
        }
        check(pairs > 0, "No feed pairs checked");
        LogUtils.getLogger().info("Roost Ultimate 资源鸡与饲料组合验证通过：{}", pairs);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void enforceFeedTierAndMold(GameTestHelper helper) {
        var level = helper.getLevel();
        var manager = AlloyFurnaceRecipeManager.getInstance();
        var diamond = roost("c_diamond");
        var iron = roost("c_iron");
        var tier3 = roost("chicken_food_tier_3");
        var tier4 = roost("chicken_food_tier_4");
        var tier9 = roost("chicken_food_tier_9");
        check(manager.findRecipe(level, List.of(tier3), List.of(), diamond) == null, "Under-tier feed accepted");
        check(manager.findRecipe(level, List.of(), List.of(), diamond) == null, "Free production");
        var adapter = new RoostRecipeAdapter();
        check(!adapter.matchesMold(ItemStack.EMPTY), "Missing mold accepted");
        check(!adapter.matchesMold(new ItemStack(Items.CHICKEN)), "Non-resource chicken accepted");
        var valid = manager.findRecipe(level, List.of(tier4), List.of(), diamond);
        check(valid != null && valid.outputs().getFirst().is(Items.DIAMOND), "Tier 4 diamond production failed");
        var higher = manager.findRecipe(level, List.of(tier9), List.of(), iron);
        check(higher != null && higher.outputs().getFirst().is(Items.IRON_INGOT), "Wrong output with iron chicken");
        var ae = manager.findRecipe(level, List.of(), List.of(), List.of(GenericStack.fromItemStack(tier9)), diamond);
        check(ae != null && ae.id().equals(valid.id()), "AE item input did not match the same recipe");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void customOutputKeepsComponentsAndCount(GameTestHelper helper) {
        var output = new ItemStack(Items.APPLE, 7);
        output.set(DataComponents.CUSTOM_NAME, Component.literal("Test fruit"));
        var id = ResourceLocation.fromNamespaceAndPath("test", "fruit");
        var feed = Ingredient.of(roost("chicken_food_tier_2"));
        var source = new RoostRecipe(output, feed, Ingredient.of(roost("c_iron")), 11);
        var adapter = new RoostRecipeAdapter();
        var converted = adapter.convert(new RecipeHolder<>(id, source), helper.getLevel());
        check(converted != null && ItemStack.matches(output, converted.outputs().getFirst()), "Lost output data");
        check(converted.outputs().getFirst() != output, "Aliased source stack");
        check(adapter.findMatchingRecipes(helper.getLevel(), Map.of(feed, 0L), Map.of(), roost("c_iron")).isEmpty(),
                "Zero feed count was accepted");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void furnaceConsumesOnlyFeed(GameTestHelper helper) {
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.ADVANCED_ALLOY_FURNACE_BLOCK.get());
        var furnace = (AdvancedAlloyFurnaceBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        var mold = roost("c_diamond");
        mold.set(ModDataComponents.CHICKENLEVEL.get(), 32);
        mold.set(ModDataComponents.CHICKENXP.get(), 17);
        var original = mold.copy();
        furnace.setItemInSlot(MOLD_SLOT, mold);
        furnace.setItemInSlot(INPUT_SLOTS_START, roost("chicken_food_tier_4").copyWithCount(3));
        furnace.setEnergy(furnace.getMaxEnergy());
        helper.runAfterDelay(180, () -> {
            var inventory = furnace.getItemHandler();
            var result = inventory.getStackInSlot(OUTPUT_SLOTS_START);
            check(result.is(Items.DIAMOND) && result.getCount() == 3, "Expected three diamonds, got " + result);
            check(inventory.getStackInSlot(INPUT_SLOTS_START).isEmpty(), "Unconsumed feed");
            check(ItemStack.matches(original, inventory.getStackInSlot(MOLD_SLOT)), "Mold or chicken stats changed");
            helper.succeed();
        });
    }
}
