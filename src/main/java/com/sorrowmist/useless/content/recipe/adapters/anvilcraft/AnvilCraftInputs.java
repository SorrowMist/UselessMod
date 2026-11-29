package com.sorrowmist.useless.content.recipe.adapters.anvilcraft;

import com.sorrowmist.useless.compat.forge1201.recipe.TopLevelNbtIngredient;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.block.HasBlock.ModBlockPredicate;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.item.HasItem.ModItemPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraftforge.common.crafting.CompoundIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

final class AnvilCraftInputs {
    private AnvilCraftInputs() {}

    static ResourceLocation id(String path) {
        return new ResourceLocation(RecipeSourceIds.ANVILCRAFT, path);
    }

    static Item item(String path) {
        return BuiltInRegistries.ITEM.get(id(path));
    }

    static Ingredient mold(String path) {
        Item item = item(path);
        return item == Items.AIR ? Ingredient.EMPTY : Ingredient.of(item);
    }

    static Ingredient ingredient(ModItemPredicate predicate) {
        if (predicate.getDurability() != null || !predicate.getEnchantments().isEmpty()) return Ingredient.EMPTY;
        var tag = predicate.getTag();
        if (tag != null && BuiltInRegistries.ITEM.getTag(tag).filter(set -> set.size() > 0).isEmpty()) tag = null;
        Set<Item> items = predicate.getItems();
        var nbt = predicate.getNbt();
        if (nbt == null) {
            if (items.isEmpty()) return tag == null ? Ingredient.EMPTY : Ingredient.of(tag);
            var values = items.stream().filter(item -> item != Items.AIR)
                    .sorted(Comparator.comparing(BuiltInRegistries.ITEM::getKey))
                    .map(item -> new Ingredient.ItemValue(new ItemStack(item)));
            return Ingredient.fromValues(tag == null ? values : Stream.concat(Stream.of(new Ingredient.TagValue(tag)), values));
        }
        if (nbt.isEmpty()) return Ingredient.EMPTY; // Native empty NBT still requires a tagged stack.
        Set<Item> exactItems = new LinkedHashSet<>(items);
        if (tag != null) BuiltInRegistries.ITEM.getTagOrEmpty(tag).forEach(holder -> exactItems.add(holder.value()));
        Ingredient[] alternatives = exactItems.stream().filter(item -> item != Items.AIR)
                .sorted(Comparator.comparing(BuiltInRegistries.ITEM::getKey))
                .map(item -> {
                    ItemStack stack = new ItemStack(item);
                    stack.setTag(nbt.copy());
                    return new TopLevelNbtIngredient(stack);
                }).toArray(Ingredient[]::new);
        return alternatives.length == 0 ? Ingredient.EMPTY : CompoundIngredient.of(alternatives);
    }

    private static Set<Block> blocks(ModBlockPredicate predicate) {
        Set<Block> blocks = new LinkedHashSet<>(predicate.getBlocks());
        if (predicate.getTag() != null) {
            BuiltInRegistries.BLOCK.getTagOrEmpty(predicate.getTag()).forEach(holder -> blocks.add(holder.value()));
        }
        return blocks;
    }

    @Nullable
    static BlockMaterial blockMaterial(ModBlockPredicate predicate, boolean mold) {
        Set<Block> blocks = blocks(predicate);
        if (blocks.isEmpty()) return null;
        int quantity = 0;
        List<Item> items = new ArrayList<>(blocks.size());
        for (Block block : blocks) {
            if (!mold && block.defaultBlockState().hasBlockEntity()) return null;
            int count = placementCount(block, predicate.getProperties(), mold);
            Item item = block.asItem();
            if (item == Items.AIR || count == 0 || quantity != 0 && count != quantity) return null;
            quantity = count;
            items.add(item);
        }
        return new BlockMaterial(Ingredient.of(items.stream().distinct()
                .sorted(Comparator.comparing(BuiltInRegistries.ITEM::getKey)).toArray(Item[]::new)), quantity);
    }

    /** A placed state is only usable if it can be recreated from the corresponding item. */
    static int placementCount(Block block, @Nullable Map<String, String> state, boolean mold) {
        if (state == null || state.isEmpty()) return 1;
        int count = 1;
        for (var entry : state.entrySet()) {
            String name = entry.getKey();
            String value = entry.getValue();
            var property = block.getStateDefinition().getProperty(name);
            if (property == null || property.getValue(value).isEmpty()) return 0;
            switch (name) {
                case "facing", "axis", "half", "shape" -> { /* Placement orientation. */ }
                case "waterlogged" -> { if (!value.equals("false")) return 0; }
                case "type" -> {
                    if (!(block instanceof SlabBlock)) return 0;
                    if (value.equals(SlabType.DOUBLE.getSerializedName())) count = 2;
                }
                case "open" -> {
                    if (!mold || !(block instanceof TrapDoorBlock) || !value.equals("false")) return 0;
                }
                case "lit" -> {
                    if (!mold || !value.equals("true") || !(block instanceof CampfireBlock)
                            && !id("corrupted_beacon").equals(BuiltInRegistries.BLOCK.getKey(block))) return 0;
                }
                case "overload" -> {
                    if (!mold || !value.equals("false")
                            || !id("heater").equals(BuiltInRegistries.BLOCK.getKey(block))) return 0;
                }
                default -> { return 0; }
            }
        }
        return count;
    }

    record BlockMaterial(Ingredient ingredient, int count) {}
}
