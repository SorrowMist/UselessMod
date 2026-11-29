package com.sorrowmist.useless.content.recipe.adapters.anvilcraft;

import com.sorrowmist.useless.api.recipe.IRecipeAdapter;
import com.sorrowmist.useless.compat.forge1201.recipe.RecipeHolder;
import com.sorrowmist.useless.content.recipe.AdapterUtils;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.crafting.StrictNBTIngredient;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/** The Royal and Ember menus use vanilla transformations but preserve their template slot. */
public final class AnvilCraftSmithingRecipeAdapter implements IRecipeAdapter<SmithingTransformRecipe> {
    @Override public String sourceId() { return RecipeSourceIds.ANVILCRAFT; }

    @Override public Class<SmithingTransformRecipe> getRecipeClass() { return SmithingTransformRecipe.class; }

    @Override @Nullable public ItemStack getMoldItem() { return null; }

    @Override public boolean matchesMold(@Nullable ItemStack mold) { return false; } // Two molds required.

    @Override
    public List<AdvancedAlloyFurnaceRecipe> convertAll(RecipeHolder<SmithingTransformRecipe> holder, Level level) {
        if (holder == null || holder.value().getClass() != SmithingTransformRecipe.class) return List.of();
        Item royal = AnvilCraftInputs.item("royal_smithing_table");
        Item ember = AnvilCraftInputs.item("ember_smithing_table");
        if (royal == Items.AIR || ember == Items.AIR) return List.of();
        Ingredient tables = Ingredient.of(royal, ember);
        SmithingTransformRecipe source = holder.value();
        Ingredient template = Fields.get(Fields.TEMPLATE, source);
        Ingredient base = Fields.get(Fields.BASE, source);
        Ingredient addition = Fields.get(Fields.ADDITION, source);
        if (ForgeHooks.hasNoElements(template) || ForgeHooks.hasNoElements(base) || ForgeHooks.hasNoElements(addition)) {
            return List.of();
        }
        RegistryAccess registries = level == null ? RegistryAccess.EMPTY : level.registryAccess();
        ItemStack[] bases = base.getItems();
        List<AdvancedAlloyFurnaceRecipe> recipes = new ArrayList<>(bases.length);
        ItemStack templateStack = template.getItems()[0];
        ItemStack additionStack = addition.getItems()[0];
        for (ItemStack candidate : bases) {
            if (candidate.isEmpty() || !base.test(candidate)) continue;
            ItemStack equipment = candidate.copyWithCount(1);
            ItemStack result = source.assemble(new SimpleContainer(templateStack, equipment, additionStack), registries);
            if (result.isEmpty()) continue;
            AnvilCraftBatch batch = new AnvilCraftBatch();
            batch.input(StrictNBTIngredient.of(equipment), 1);
            batch.input(addition, 1);
            batch.mold(tables, 1);
            batch.mold(template, 1);
            batch.output(result, 1);
            ResourceLocation baseId = BuiltInRegistries.ITEM.getKey(equipment.getItem());
            ResourceLocation id = AdapterUtils.convertedId(holder.id()).withSuffix(
                    "/base/" + baseId.getNamespace() + "/" + baseId.getPath());
            AdvancedAlloyFurnaceRecipe recipe = batch.finish(id);
            if (recipe != null) recipes.add(recipe);
        }
        return List.copyOf(recipes);
    }

    private static final class Fields {
        // Vanilla does not expose these Ingredients through getIngredients(). Do not flatten
        // template/addition tags by serializing the recipe's network representation instead.
        static final Field TEMPLATE = find("template", "f_265949_");
        static final Field BASE = find("base", "f_265888_");
        static final Field ADDITION = find("addition", "f_265907_");

        private static Field find(String named, String srg) {
            try {
                Field field = SmithingTransformRecipe.class.getDeclaredField(named);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException exception) {
                return ObfuscationReflectionHelper.findField(SmithingTransformRecipe.class, srg);
            }
        }

        static Ingredient get(Field field, SmithingTransformRecipe source) {
            try {
                return (Ingredient) field.get(source);
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException("Cannot read the Forge smithing ingredient " + field.getName(), exception);
            }
        }
    }
}
