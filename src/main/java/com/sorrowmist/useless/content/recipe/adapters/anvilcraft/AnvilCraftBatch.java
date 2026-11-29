package com.sorrowmist.useless.content.recipe.adapters.anvilcraft;

import com.sorrowmist.useless.api.enums.AlloyFurnaceMode;
import com.sorrowmist.useless.compat.forge1201.fluid.FluidIngredient;
import com.sorrowmist.useless.content.recipe.AdapterUtils;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.content.recipe.CountedIngredient;
import com.sorrowmist.useless.content.recipe.ExpectedOutputScaler;
import com.sorrowmist.useless.content.recipe.LongSizedFluidIngredient;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Input and output totals for one native processing action. */
final class AnvilCraftBatch {
    private final Map<Ingredient, Long> items = new LinkedHashMap<>();
    private final List<Ingredient> molds = new ArrayList<>();
    private final List<ExpectedOutputScaler.WeightedItemOutput> outputs = new ArrayList<>();
    private final Map<Fluid, FluidLevels> fluids = new LinkedHashMap<>();
    private int powderSnowIn;
    private int powderSnowOut;

    void input(Ingredient ingredient, long amount) {
        AdapterUtils.mergeIngredient(items, ingredient, amount);
    }

    void mold(Ingredient ingredient, int count) {
        for (int i = 0; i < count; i++) molds.add(ingredient);
    }

    void fluidLayers(Fluid fluid, int input, int output) {
        fluids.merge(fluid, new FluidLevels(input, output), (left, right) -> new FluidLevels(
                Math.addExact(left.in(), right.in()), Math.addExact(left.out(), right.out())));
    }

    void powderSnow(int inputLayers, int outputLayers) {
        powderSnowIn = Math.addExact(powderSnowIn, inputLayers);
        powderSnowOut = Math.addExact(powderSnowOut, outputLayers);
    }

    boolean output(ItemStack stack, double chance) {
        if (stack.isEmpty() || !validChance(chance)) return false;
        if (chance > 0) {
            outputs.add(new ExpectedOutputScaler.WeightedItemOutput(stack, stack.getCount(), stack.getCount(), chance));
        }
        return true;
    }

    static boolean validChance(double chance) {
        return Double.isFinite(chance) && chance >= 0.0 && chance <= 1.0;
    }

    @Nullable AdvancedAlloyFurnaceRecipe finish(ResourceLocation id) {
        if (molds.isEmpty() || molds.stream().anyMatch(AdapterUtils::isIngredientEmpty)) return null;
        var scaled = ExpectedOutputScaler.scale(outputs);
        if (scaled.isEmpty()) return null;
        int initialOperations = scaled.get().operations();
        // Each native layer is exactly one third of a bucket. Batch partial layers instead
        // of rounding Forge millibuckets or inventing a powder-snow fluid.
        int multiple = initialOperations % 3 != 0 && (hasPartialBucket(powderSnowIn, powderSnowOut)
                || fluids.values().stream().anyMatch(level -> hasPartialBucket(level.in(), level.out()))) ? 3 : 1;
        int operations = Math.multiplyExact(initialOperations, multiple);
        int time = Math.multiplyExact(AdapterUtils.DEFAULT_PROCESS_TIME, operations);
        List<ItemStack> itemOutputs = new ArrayList<>(scaled.get().outputs().size());
        for (var stack : scaled.get().outputs()) {
            itemOutputs.add(multiple == 1 ? stack : stack.copyWithCount(Math.multiplyExact(stack.getCount(), multiple)));
        }
        var inputs = new LinkedHashMap<Ingredient, Long>();
        items.forEach((ingredient, count) -> inputs.put(ingredient, Math.multiplyExact(count, operations)));
        if (powderSnowIn > 0 || powderSnowOut > 0) {
            long bucketsIn = (long) powderSnowIn * operations / 3;
            long bucketsOut = (long) powderSnowOut * operations / 3;
            if (bucketsIn > 0) AdapterUtils.mergeIngredient(inputs, Ingredient.of(Items.POWDER_SNOW_BUCKET), bucketsIn);
            if (bucketsOut > bucketsIn) AdapterUtils.mergeIngredient(inputs, Ingredient.of(Items.BUCKET), bucketsOut - bucketsIn);
            if (bucketsOut > 0) addOutput(itemOutputs, new ItemStack(Items.POWDER_SNOW_BUCKET, Math.toIntExact(bucketsOut)));
            if (bucketsIn > bucketsOut) addOutput(itemOutputs, new ItemStack(Items.BUCKET, Math.toIntExact(bucketsIn - bucketsOut)));
        }
        List<LongSizedFluidIngredient> fluidInputs = new ArrayList<>(fluids.size());
        List<FluidStack> fluidOutputs = new ArrayList<>(fluids.size());
        for (var entry : fluids.entrySet()) {
            Fluid fluid = entry.getKey();
            FluidLevels levels = entry.getValue();
            if (levels.in() > 0) {
                // A cauldron stores no fluid NBT; don't silently destroy the tags of a returned fluid.
                fluidInputs.add(new LongSizedFluidIngredient(FluidIngredient.nbt(true, new FluidStack(fluid, 1)),
                        millibuckets(levels.in(), operations)));
            }
            if (levels.out() > 0) {
                fluidOutputs.add(new FluidStack(fluid, Math.toIntExact(millibuckets(levels.out(), operations))));
            }
        }
        if (inputs.isEmpty() && fluidInputs.isEmpty() || itemOutputs.isEmpty() && fluidOutputs.isEmpty()) return null;
        return new AdvancedAlloyFurnaceRecipe(id, inputs.entrySet().stream()
                .map(entry -> new CountedIngredient(entry.getKey(), entry.getValue())).toList(),
                fluidInputs, List.of(), itemOutputs, fluidOutputs, List.of(),
                AdapterUtils.energyForProcessTime(time), time, Ingredient.EMPTY, 0, molds, AlloyFurnaceMode.NORMAL);
    }

    private static void addOutput(List<ItemStack> outputs, ItemStack stack) {
        for (ItemStack other : outputs) {
            if (ItemStack.isSameItemSameTags(other, stack)) {
                other.setCount(Math.addExact(other.getCount(), stack.getCount()));
                return;
            }
        }
        outputs.add(stack);
    }

    private static boolean hasPartialBucket(int input, int output) {
        return input % 3 != 0 || output % 3 != 0;
    }

    private static long millibuckets(int layers, int operations) {
        return Math.multiplyExact((long) layers * operations / 3, 1_000);
    }

    private record FluidLevels(int in, int out) {}
}
