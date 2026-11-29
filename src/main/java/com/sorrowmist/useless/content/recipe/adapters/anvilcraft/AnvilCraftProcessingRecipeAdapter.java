package com.sorrowmist.useless.content.recipe.adapters.anvilcraft;

import com.sorrowmist.useless.api.recipe.IRecipeAdapter;
import com.sorrowmist.useless.compat.forge1201.recipe.RecipeHolder;
import com.sorrowmist.useless.content.recipe.AdapterUtils;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;
import dev.dubhe.anvilcraft.data.recipe.anvil.AnvilRecipe;
import dev.dubhe.anvilcraft.data.recipe.anvil.AnvilRecipeType;
import dev.dubhe.anvilcraft.data.recipe.anvil.RecipeOutcome;
import dev.dubhe.anvilcraft.data.recipe.anvil.outcome.SelectOne;
import dev.dubhe.anvilcraft.data.recipe.anvil.outcome.SetBlock;
import dev.dubhe.anvilcraft.data.recipe.anvil.outcome.SpawnItem;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.block.HasBlock;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.block.HasBlockIngredient;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.block.NotHasBlock;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.fluid.HasFluidCauldron;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.item.HasItem;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.item.HasItemIngredient;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.multiblock.HasMultiBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Converts the predicate/outcome recipes shipped by AnvilCraft for Forge 1.20.1. */
public final class AnvilCraftProcessingRecipeAdapter implements IRecipeAdapter<AnvilRecipe> {
    // The native tag is shared by ordinary and transparent crafting workstations.
    static final TagKey<Block> CRAFTING_TABLES = TagKey.create(Registries.BLOCK,
            new ResourceLocation("c", "player_workstations/crafting_tables"));

    @Override public String sourceId() { return RecipeSourceIds.ANVILCRAFT; }

    @Override public Class<AnvilRecipe> getRecipeClass() { return AnvilRecipe.class; }

    @Override @Nullable public ItemStack getMoldItem() { return null; }

    @Override public boolean matchesMold(@Nullable ItemStack mold) {
        return mold != null && !mold.isEmpty() && (mold.is(Items.ANVIL) || mold.is(AnvilCraftInputs.item("charger")));
    }

    @Override public List<RecipeHolder<AnvilRecipe>> getGeneratedRecipes(Level level) {
        return level == null ? List.of() : AnvilCraftGeneratedRecipes.collect(level);
    }

    @Override
    public List<AdvancedAlloyFurnaceRecipe> convertAll(RecipeHolder<AnvilRecipe> holder, Level level) {
        if (holder == null) return List.of();
        try {
            AdvancedAlloyFurnaceRecipe converted = convertProcessing(holder);
            return converted == null ? List.of() : List.of(converted);
        } catch (ArithmeticException overflow) {
            return List.of();
        }
    }

    @Nullable
    private static AdvancedAlloyFurnaceRecipe convertProcessing(RecipeHolder<AnvilRecipe> holder) {
        AnvilRecipe source = holder.value();
        AnvilCraftBatch batch = new AnvilCraftBatch();
        if (source instanceof AnvilCraftGeneratedRecipes.Charging) {
            batch.mold(AnvilCraftInputs.mold("charger"), 1);
        } else if (source.getAnvilRecipeType() != AnvilRecipeType.MULTIBLOCK_CRAFTING) {
            batch.mold(Ingredient.of(Items.ANVIL), 1);
        }
        Map<BlockPos, HasBlock> blocks = new LinkedHashMap<>();
        Map<BlockPos, HasFluidCauldron> fluids = new LinkedHashMap<>();
        List<NotHasBlock> absent = new ArrayList<>();
        boolean multiblock = false;
        for (var predicate : source.getPredicates()) {
            Class<?> type = predicate.getClass();
            if (type == HasItemIngredient.class || type == HasItem.class) {
                if (!readItem((HasItem) predicate, batch)) return null;
            } else if (type == NotHasBlock.class) {
                absent.add((NotHasBlock) predicate);
            } else if (type == HasBlock.class || type == HasBlockIngredient.class) {
                HasBlock block = (HasBlock) predicate;
                if (blocks.putIfAbsent(position(block.getOffset()), block) != null) return null;
            } else if (type == HasFluidCauldron.class) {
                HasFluidCauldron condition = (HasFluidCauldron) predicate;
                if (fluids.putIfAbsent(position(condition.getOffset()), condition) != null) return null;
            } else if (type == HasMultiBlock.class) {
                if (multiblock || !readMultiblock((HasMultiBlock) predicate, batch)) return null;
                multiblock = true;
            } else {
                // These include world loot (leaves) and inventories/entities (shulker injection).
                return null;
            }
        }
        if (multiblock != (source.getAnvilRecipeType() == AnvilRecipeType.MULTIBLOCK_CRAFTING)) return null;
        for (NotHasBlock condition : absent) {
            // An otherwise empty workspace meets the native no-heater/campfire rule. Do not
            // reinterpret arbitrary negative predicates or contradict another positional requirement.
            BlockPos pos = position(condition.getOffset());
            var match = condition.getMatchBlock();
            var tag = match.getTag();
            if (multiblock || blocks.containsKey(pos) || fluids.containsKey(pos) || tag == null
                    || !tag.location().equals(AnvilCraftInputs.id("under_cauldron"))
                    || !match.getBlocks().isEmpty() || !match.getProperties().isEmpty()
                    || Blocks.AIR.defaultBlockState().is(tag)) return null;
        }

        Map<BlockPos, SetBlock> changes = new LinkedHashMap<>();
        for (RecipeOutcome outcome : source.getOutcomes()) {
            if (outcome.getClass() == SetBlock.class) {
                SetBlock change = (SetBlock) outcome;
                if (!AnvilCraftBatch.validChance(change.getChance())
                        || changes.putIfAbsent(position(change.getOffset()), change) != null) return null;
            } else if (!readItemOutcome(outcome, batch, outcome.getChance(), 0)) {
                return null;
            }
        }
        for (var entry : fluids.entrySet()) {
            // The native layered predicate itself accounts for consumption; two predicates or
            // an additional replacement here could instead refer to different amounts or states.
            BlockPos pos = entry.getKey();
            if (blocks.containsKey(pos) || changes.containsKey(pos) || !readFluid(entry.getValue(), batch)) return null;
        }
        for (var entry : blocks.entrySet()) {
            HasBlock match = entry.getValue();
            SetBlock change = changes.remove(entry.getKey());
            if (!readBlock(match, change, batch)) return null;
        }
        for (var entry : changes.entrySet()) {
            BlockPos pos = entry.getKey();
            SetBlock change = entry.getValue();
            // Only the remembered multiblock region is known to have been cleared by predicates.
            if (!multiblock || Math.abs((long) pos.getX()) > 1 || Math.abs((long) pos.getZ()) > 1
                    || pos.getY() < -4 || pos.getY() > -2 || !addBlockOutput(change, batch)) return null;
        }
        return batch.finish(AdapterUtils.convertedId(holder.id()));
    }

    private static boolean readItem(HasItem condition, AnvilCraftBatch batch) {
        var encoded = condition.toJson().getAsJsonObject();
        if (encoded.has("has_tag") || encoded.has("not_has_tag")) return false;
        var predicate = condition.getMatchItem();
        var bounds = predicate.getCount();
        if (bounds == null && condition instanceof HasItemIngredient) return false;
        int count = bounds != null && bounds.getMin() != null ? bounds.getMin() : 1;
        if (count <= 0 || bounds != null && !bounds.matches(count)) return false;
        Ingredient ingredient = AnvilCraftInputs.ingredient(predicate);
        if (ForgeHooks.hasNoElements(ingredient)) return false;
        if (!(condition instanceof HasItemIngredient)) {
            // Reusable item predicates become repeated mold requirements, not consumed items.
            if (count > 64) return false;
            batch.mold(ingredient, count);
            return true;
        }
        Item remainder = null;
        for (ItemStack item : ingredient.getItems()) {
            if (item.isEmpty()) continue;
            Item candidate = item.getItem().getCraftingRemainingItem();
            if (candidate == null) candidate = Items.AIR;
            if (remainder != null && candidate != remainder) return false;
            remainder = candidate;
        }
        if (remainder == null) return false;
        batch.input(ingredient, count);
        return remainder == Items.AIR || batch.output(new ItemStack(remainder, count), 1);
    }

    private static boolean readItemOutcome(RecipeOutcome outcome, AnvilCraftBatch batch, double chance, int depth) {
        if (outcome.getClass() == SpawnItem.class) {
            SpawnItem spawn = (SpawnItem) outcome;
            return spawn.getPath() == null && batch.output(spawn.getResult(), chance);
        }
        if (outcome.getClass() != SelectOne.class || depth >= 16 || !AnvilCraftBatch.validChance(chance)) return false;
        var alternatives = ((SelectOne) outcome).getOutcomes();
        double weight = 0;
        for (RecipeOutcome child : alternatives) {
            double childWeight = child.getChance();
            if (!Double.isFinite(childWeight) || childWeight < 0) return false;
            weight += childWeight;
        }
        if (!(weight > 0) || !Double.isFinite(weight)) return false;
        for (RecipeOutcome child : alternatives) {
            // SelectOne executes the child directly: its chance is a weight, not a second roll.
            if (!readItemOutcome(child, batch, chance * (child.getChance() / weight), depth + 1)) return false;
        }
        return true;
    }

    private static boolean readFluid(HasFluidCauldron condition, AnvilCraftBatch batch) {
        var content = AnvilCraftCauldrons.content(condition.getMatchBlock());
        int deplete = condition.getDeplete();
        // Native lava's special branch is not the general layer-depletion implementation.
        if (content != AnvilCraftCauldrons.Content.WATER && content != AnvilCraftCauldrons.Content.POWDER_SNOW
                || deplete < 0 || deplete > 3) return false;
        int required = Math.max(1, deplete);
        AnvilCraftCauldrons.apply(batch, new AnvilCraftCauldrons.Fill(content, required),
                new AnvilCraftCauldrons.Fill(content, required - deplete));
        return true;
    }

    private static boolean readBlock(HasBlock condition, @Nullable SetBlock change, AnvilCraftBatch batch) {
        var match = condition.getMatchBlock();
        boolean consumed = condition instanceof HasBlockIngredient;
        var fill = AnvilCraftCauldrons.fromBlock(match);
        if (fill != null) {
            if (change == null) {
                // Empty cauldrons are molds and are not destroyed unless the native predicate says so.
                if (consumed && fill.content() == AnvilCraftCauldrons.Content.EMPTY) {
                    batch.input(Ingredient.of(Items.CAULDRON), 1);
                    return true;
                }
                if (consumed) return false;
                AnvilCraftCauldrons.apply(batch, fill, fill);
                return true;
            }
            if (consumed || change.getChance() != 1.0) return false;
            var output = AnvilCraftCauldrons.fromState(change.getResult());
            if (output == null) return false;
            AnvilCraftCauldrons.apply(batch, fill, output);
            return true;
        }
        if (!consumed && change == null && match.getTag() == null && match.getBlocks().equals(Set.of(Blocks.AIR))
                && match.getProperties().isEmpty()) return true;
        var material = AnvilCraftInputs.blockMaterial(match, !consumed && change == null);
        if (material == null) return false;
        if (change == null && !consumed) {
            batch.mold(material.ingredient(), material.count());
            return true;
        }
        batch.input(material.ingredient(), material.count());
        if (change == null) return true;
        if (!addBlockOutput(change, batch)) return false;
        if (!consumed && change.getChance() < 1.0) {
            // An in-place conversion leaves the original block untouched if the outcome fails.
            ItemStack[] originals = material.ingredient().getItems();
            return originals.length == 1 && batch.output(originals[0].copyWithCount(material.count()), 1.0 - change.getChance());
        }
        return true;
    }

    private static boolean addBlockOutput(SetBlock change, AnvilCraftBatch batch) {
        BlockState state = change.getResult();
        Block block = state.getBlock();
        if (state.isAir()) return true;
        Item item = block.asItem();
        if (item == Items.AIR) return false;
        // A placement orientation on an input can be satisfied by arranging the block, but an
        // output other than the normal item state would lose data.
        return state == block.defaultBlockState() && batch.output(new ItemStack(item), change.getChance());
    }

    private static boolean readMultiblock(HasMultiBlock condition, AnvilCraftBatch batch) {
        // The native 1.20.1 predicate does not expose its layers/key as Java fields; use its public codec projection.
        var pattern = condition.toJson().getAsJsonObject();
        var key = pattern.getAsJsonObject("key");
        var materials = new LinkedHashMap<Character, AnvilCraftInputs.BlockMaterial>();
        for (var entry : key.entrySet()) {
            char symbol = entry.getKey().charAt(0);
            var definition = entry.getValue();
            ResourceLocation blockId;
            Map<String, String> state = null;
            if (definition.isJsonPrimitive()) {
                blockId = ResourceLocation.tryParse(definition.getAsString());
            } else {
                var object = definition.getAsJsonObject();
                blockId = ResourceLocation.tryParse(object.get("isBlock").getAsString());
                var properties = object.getAsJsonObject("statePredicate");
                if (properties != null) {
                    state = new LinkedHashMap<>();
                    for (var property : properties.entrySet()) state.put(property.getKey(), property.getValue().getAsString());
                }
            }
            if (blockId == null || !BuiltInRegistries.BLOCK.containsKey(blockId)) return false;
            Block block = BuiltInRegistries.BLOCK.get(blockId);
            if (block == Blocks.AIR && (state == null || state.isEmpty())) {
                materials.put(symbol, null);
                continue;
            }
            int count = AnvilCraftInputs.placementCount(block, state, false);
            Item item = block.asItem();
            if (item == Items.AIR || count == 0 || block.defaultBlockState().hasBlockEntity()) return false;
            materials.put(symbol, new AnvilCraftInputs.BlockMaterial(Ingredient.of(item), count));
        }
        for (var layer : pattern.getAsJsonArray("layers")) {
            for (var element : layer.getAsJsonArray()) {
                String row = element.getAsString();
                for (int i = 0; i < row.length(); i++) {
                    char symbol = row.charAt(i);
                    if (!materials.containsKey(symbol)) return false;
                    var material = materials.get(symbol);
                    if (material != null) batch.input(material.ingredient(), material.count());
                }
            }
        }
        var tables = AnvilCraftInputs.blockMaterial(new HasBlock.ModBlockPredicate()
                .block(CRAFTING_TABLES), true);
        if (tables == null) return false;
        batch.mold(AnvilCraftInputs.mold("giant_anvil"), 1);
        // This Forge release checks a 2×2 layer of crafting workstations over the 3×3 recipe.
        batch.mold(tables.ingredient(), 4);
        return true;
    }

    private static BlockPos position(Vec3 offset) {
        // Native predicates and outcomes add the offset to the center of the falling anvil's block.
        return BlockPos.containing(offset.x + 0.5, offset.y + 0.5, offset.z + 0.5);
    }

    @Override
    public List<RecipeHolder<AnvilRecipe>> findMatchingRecipes(Level level, Map<Ingredient, Long> mergedInputs,
            Map<FluidStack, Long> mergedFluids, @Nullable ItemStack mold) {
        if (level == null || mergedInputs == null || mergedInputs.isEmpty() || !matchesMold(mold)) return List.of();
        List<RecipeHolder<AnvilRecipe>> matches = new ArrayList<>();
        if (mold.is(Items.ANVIL)) {
            for (AnvilRecipe source : level.getRecipeManager().getAllRecipesFor(AnvilRecipe.Type.INSTANCE)) {
                if (source.getAnvilRecipeType() == AnvilRecipeType.MULTIBLOCK_CRAFTING) continue;
                addIfMatches(RecipeHolder.of(source), level, mergedInputs, mold, matches);
            }
        } else {
            for (var source : AnvilCraftGeneratedRecipes.chargingRecipes()) addIfMatches(source, level, mergedInputs, mold, matches);
        }
        return List.copyOf(matches);
    }

    private void addIfMatches(RecipeHolder<AnvilRecipe> source, Level level, Map<Ingredient, Long> mergedInputs,
            ItemStack mold, List<RecipeHolder<AnvilRecipe>> matches) {
        AdvancedAlloyFurnaceRecipe recipe = convert(source, level);
        if (recipe == null || recipe.molds().size() != 1 || !recipe.inputFluids().isEmpty()
                || !AdapterUtils.matchesMold(recipe.mold(), mold)) return;
        Map<Ingredient, Long> required = new LinkedHashMap<>();
        recipe.inputs().forEach(input -> AdapterUtils.mergeIngredient(required, input.ingredient(), input.count()));
        if (AdapterUtils.matchesRequired(mergedInputs, required)) matches.add(source);
    }
}
