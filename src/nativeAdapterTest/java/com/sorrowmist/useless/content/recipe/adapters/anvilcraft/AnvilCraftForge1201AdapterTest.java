package com.sorrowmist.useless.content.recipe.adapters.anvilcraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.sorrowmist.useless.InventoryTestBootstrap;
import com.sorrowmist.useless.compat.forge1201.recipe.RecipeHolder;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;
import dev.dubhe.anvilcraft.data.recipe.anvil.AnvilRecipe;
import dev.dubhe.anvilcraft.data.recipe.anvil.AnvilRecipeType;
import dev.dubhe.anvilcraft.data.recipe.anvil.outcome.SelectOne;
import dev.dubhe.anvilcraft.data.recipe.anvil.outcome.SetBlock;
import dev.dubhe.anvilcraft.data.recipe.anvil.outcome.SpawnItem;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.block.HasBlock;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.fluid.HasFluidCauldron;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.item.HasItem;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.item.HasItemIngredient;
import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.multiblock.HasMultiBlock;
import dev.dubhe.anvilcraft.data.recipe.jewel.JewelCraftingRecipe;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.crafting.StrictNBTIngredient;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistry;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

/** Uses native recipe types and published AnvilCraft recipes on the Forge 1.20.1 test classpath. */
class AnvilCraftForge1201AdapterTest {
    private static final AnvilCraftProcessingRecipeAdapter PROCESSING = new AnvilCraftProcessingRecipeAdapter();
    private static final Vec3 BELOW = new Vec3(0, -1, 0);
    private static Item heater;
    private static Item steel;
    private static Item limePowder;
    private static Item giantAnvil;
    private static Item jewelTable;
    private static Block transparentTable;
    private static Item royalTable;
    private static Item emberTable;
    private static Item charger;
    private static Item magnet;
    private static Item magnetTool;
    private static Item emptyCapacitor;
    private static Item capacitor;
    private static Item royalTemplate;
    private static Item royalPick;

    @BeforeAll
    static void bootstrap() {
        InventoryTestBootstrap.initialize();
        AnvilRecipe.init();
        heater = registerBlockItem("heater", HeaterFixture::new).asItem();
        steel = registerItem("royal_steel_ingot");
        limePowder = registerItem("lime_powder");
        giantAnvil = registerItem("giant_anvil");
        jewelTable = registerItem("jewelcrafting_table");
        transparentTable = registerBlockItem("transparent_crafting_table", () -> new Block(BlockBehaviour.Properties.of()));
        royalTable = registerItem("royal_smithing_table");
        emberTable = registerItem("ember_smithing_table");
        charger = registerItem("charger");
        magnet = registerItem("magnet_ingot");
        magnetTool = InventoryTestBootstrap.registerItem(id("magnet"), () -> new Item(new Item.Properties().durability(255)));
        emptyCapacitor = registerItem("capacitor_empty");
        capacitor = registerItem("capacitor");
        royalTemplate = registerItem("royal_steel_upgrade_smithing_template");
        royalPick = registerItem("royal_steel_pickaxe");
    }

    @Test
    void royalSteelPreservesTheNativeIngredientsAndHeaterMold() {
        var tag = TagKey.create(Registries.ITEM, id("gems"));
        withTag(BuiltInRegistries.ITEM, tag, List.of(Items.EMERALD), () -> {
            var recipe = shipped("heating/iron_ingot_diamond_amethyst_shard_anvilcraft_gems_to_royal_steel_ingot");
            assertEquals(3, inputs(recipe, Items.IRON_INGOT));
            assertEquals(1, inputs(recipe, Items.DIAMOND));
            assertEquals(1, inputs(recipe, Items.AMETHYST_SHARD));
            assertEquals(1, inputs(recipe, Items.EMERALD));
            assertEquals(1, outputs(recipe, steel));
            assertEquals(3, recipe.molds().size());
            assertEquals(1, molds(recipe, heater));
            assertEquals(1, molds(recipe, Items.ANVIL));
            assertEquals(1, molds(recipe, Items.CAULDRON));
            assertEquals(20, recipe.processTime());
            assertEquals(2_000, recipe.energy());
            assertEquals(RecipeSourceIds.ANVILCRAFT, PROCESSING.sourceId());
        });
    }

    @Test
    void shippedGravelSievingUsesTheSmallestWholeExpectedBatch() {
        var recipe = shipped("sieving/gravel");
        assertEquals(20, inputs(recipe, Items.GRAVEL));
        assertEquals(10, outputs(recipe, Items.GRAVEL));
        assertEquals(5, outputs(recipe, Items.FLINT));
        assertEquals(1, outputs(recipe, Items.IRON_NUGGET));
        assertEquals(1, molds(recipe, Items.SCAFFOLDING));
        assertEquals(1, molds(recipe, Items.ANVIL));
        assertEquals(400, recipe.processTime());
        assertEquals(40_000, recipe.energy());
    }

    @Test
    void selectOneUsesRelativeWeightsAndScalesGuaranteedOutputsToo() {
        var source = new AnvilRecipe(id("test/weights"), new ItemStack(Items.STONE))
                .addPredicates(consumed(Items.STONE))
                .addOutcomes(new SpawnItem(Vec3.ZERO, 1, new ItemStack(Items.AMETHYST_SHARD, 4)),
                        new SelectOne(0.5)
                                .add(new SpawnItem(Vec3.ZERO, 1, new ItemStack(Items.EMERALD)))
                                .add(new SpawnItem(Vec3.ZERO, 3, new ItemStack(Items.DIAMOND))));
        var recipe = PROCESSING.convert(RecipeHolder.of(source), null);
        assertNotNull(recipe);
        assertEquals(8, inputs(recipe, Items.STONE));
        assertEquals(32, outputs(recipe, Items.AMETHYST_SHARD));
        assertEquals(1, outputs(recipe, Items.EMERALD));
        assertEquals(3, outputs(recipe, Items.DIAMOND));
        assertEquals(16_000, recipe.energy());
    }

    @Test
    void blockReplacementConsumesTheTargetButDoesNotConsumeTheDaubingMold() {
        var inject = shipped("item_inject/nether_gold_ore");
        assertEquals(2, inputs(inject, Items.GOLD_INGOT));
        assertEquals(1, inputs(inject, Items.NETHERRACK));
        assertEquals(1, outputs(inject, Items.NETHER_GOLD_ORE));
        assertEquals(1, inject.molds().size());
        var compaction = shipped("smash_block/basalt_and_basalt_2_blackstone");
        assertEquals(2, inputs(compaction, Items.BASALT));
        assertEquals(1, outputs(compaction, Items.BLACKSTONE));
        var daub = shipped("daub/waxed_copper_block");
        assertEquals(1, inputs(daub, Items.COPPER_BLOCK));
        assertEquals(0, inputs(daub, Items.HONEYCOMB_BLOCK));
        assertEquals(1, molds(daub, Items.HONEYCOMB_BLOCK));
        assertEquals(1, outputs(daub, Items.WAXED_COPPER_BLOCK));
    }

    @Test
    void probabilisticBlockReplacementReturnsUnchangedBlocksOnFailure() {
        var source = new AnvilRecipe(id("test/in_place"), new ItemStack(Items.GRAVEL))
                .addPredicates(new HasBlock(BELOW, new HasBlock.ModBlockPredicate().block(Blocks.COBBLESTONE)))
                .addOutcomes(new SetBlock(BELOW, 0.25, Blocks.GRAVEL.defaultBlockState()));
        var recipe = PROCESSING.convert(RecipeHolder.of(source), null);
        assertNotNull(recipe);
        assertEquals(4, inputs(recipe, Items.COBBLESTONE));
        assertEquals(3, outputs(recipe, Items.COBBLESTONE));
        assertEquals(1, outputs(recipe, Items.GRAVEL));
    }

    @Test
    void cauldronReactionsPreserveFillLevelsAndUseWholePowderSnowBuckets() {
        var squeeze = shipped("squeeze/wet_sponge_water_cauldron_3");
        assertEquals(2_000, squeeze.inputFluids().get(0).amount());
        assertTrue(squeeze.inputFluids().get(0).ingredient().test(squeeze.outputFluids().get(0)));
        assertSame(Fluids.WATER, squeeze.outputFluids().get(0).getFluid());
        assertEquals(3_000, squeeze.outputFluids().get(0).getAmount());
        assertEquals(3, inputs(squeeze, Items.WET_SPONGE));
        assertEquals(3, outputs(squeeze, Items.SPONGE));
        assertEquals(1, molds(squeeze, Items.CAULDRON));
        var fillFromDry = shipped("squeeze/wet_sponge_water_cauldron_1");
        assertTrue(fillFromDry.inputFluids().isEmpty());
        assertEquals(1_000, fillFromDry.outputFluids().get(0).getAmount());
        var snow = shipped("squeeze/snow_block_powder_snow_cauldron_1");
        assertTrue(snow.outputFluids().isEmpty());
        assertEquals(3, inputs(snow, Items.SNOW_BLOCK));
        assertEquals(1, inputs(snow, Items.BUCKET));
        assertEquals(1, outputs(snow, Items.POWDER_SNOW_BUCKET));
        assertEquals(3, outputs(snow, Items.ICE));
        assertEquals(6_000, snow.energy());
    }

    @Test
    void highHeatCanProduceForgeLavaWithoutAnItemOutput() {
        var recipe = shipped("heating/cobblestone_lime_powder_to_lava_cauldron");
        assertEquals(4, inputs(recipe, Items.COBBLESTONE));
        assertEquals(1, inputs(recipe, limePowder));
        assertEquals(1, molds(recipe, heater));
        assertEquals(1, molds(recipe, Items.CAULDRON));
        assertTrue(recipe.outputs().isEmpty());
        assertSame(Fluids.LAVA, recipe.outputFluids().get(0).getFluid());
        assertEquals(1_000, recipe.outputFluids().get(0).getAmount());
        assertEquals(2_000, recipe.energy());
    }

    @Test
    void catalysedWaterIsReturnedAndVanillaContainersAreNotLost() {
        var source = new AnvilRecipe(id("test/boil"), new ItemStack(Items.COOKIE))
                .addPredicates(new HasFluidCauldron(BELOW, Blocks.WATER_CAULDRON, 0), consumed(Items.MILK_BUCKET))
                .addOutcomes(new SpawnItem(Vec3.ZERO, 1, new ItemStack(Items.COOKIE)));
        var recipe = PROCESSING.convert(RecipeHolder.of(source), null);
        assertNotNull(recipe);
        assertEquals(1_000, recipe.inputFluids().get(0).amount());
        assertEquals(1_000, recipe.outputFluids().get(0).getAmount());
        assertEquals(3, inputs(recipe, Items.MILK_BUCKET));
        assertEquals(3, outputs(recipe, Items.BUCKET));
    }

    @Test
    void nativeMultiblockCountsFourWorkstationsAndTwoSlabsPerDoubleSlab() {
        withTag(BuiltInRegistries.BLOCK, AnvilCraftProcessingRecipeAdapter.CRAFTING_TABLES,
                List.of(Blocks.CRAFTING_TABLE, transparentTable), () -> {
            var pattern = HasMultiBlock.builder().layer("   ", " S ", "   ")
                    .layer("   ", " S ", "   ").layer("   ", "   ", "   ")
                    .define(' ', Blocks.AIR).define('S', Blocks.STONE_SLAB, Map.entry(SlabBlock.TYPE, SlabType.DOUBLE))
                    .build();
            var source = new AnvilRecipe(id("test/multiblock"), new ItemStack(Items.IRON_BLOCK))
                    .setAnvilRecipeType(AnvilRecipeType.MULTIBLOCK_CRAFTING)
                    .addPredicates(pattern).addOutcomes(new SpawnItem(Vec3.ZERO, 1, new ItemStack(Items.IRON_BLOCK)));
            var recipe = PROCESSING.convert(RecipeHolder.of(source), null);
            assertNotNull(recipe);
            assertEquals(4, inputs(recipe, Items.STONE_SLAB));
            assertEquals(4, molds(recipe, Items.CRAFTING_TABLE));
            assertEquals(4, molds(recipe, transparentTable.asItem()));
            assertEquals(1, molds(recipe, giantAnvil));
            assertEquals(0, molds(recipe, Items.ANVIL));
        });
    }

    @Test
    void nativeSmithingUsesEitherTableAndKeepsTemplateAsReusableMold() {
        var tag = TagKey.create(Registries.ITEM, id("royal_steel_pickaxe_base"));
        withTag(BuiltInRegistries.ITEM, tag, List.of(Items.DIAMOND_PICKAXE), () -> {
            var nativeRecipe = RecipeSerializer.SMITHING_TRANSFORM.fromJson(id("smithing/royal_steel_pickaxe"),
                    json("smithing/royal_steel_pickaxe"));
            var recipe = new AnvilCraftSmithingRecipeAdapter().convert(RecipeHolder.of(nativeRecipe), null);
            assertNotNull(recipe);
            assertEquals(2, recipe.molds().size());
            assertEquals(1, molds(recipe, royalTable));
            assertEquals(1, molds(recipe, emberTable));
            assertEquals(1, molds(recipe, royalTemplate));
            assertEquals(0, inputs(recipe, royalTemplate));
            assertEquals(1, inputs(recipe, steel));
            assertEquals(1, outputs(recipe, royalPick));
            var damaged = new ItemStack(Items.DIAMOND_PICKAXE);
            damaged.setDamageValue(1);
            var exactBase = recipe.inputs().stream().map(input -> input.ingredient())
                    .filter(StrictNBTIngredient.class::isInstance).findFirst().orElseThrow();
            assertTrue(exactBase.test(new ItemStack(Items.DIAMOND_PICKAXE)));
            assertFalse(exactBase.test(damaged));
        });
    }

    @Test
    void jewelCloningKeepsItsSampleAndAddsTheNativeCurse() {
        var json = json("elytra");
        var result = ItemStack.CODEC.parse(JsonOps.INSTANCE, json.get("result"))
                .getOrThrow(false, message -> fail(message));
        var materials = json.getAsJsonArray("ingredients");
        var membrane = materials.get(0);
        var ingredient = Ingredient.fromJson(membrane);
        NonNullList<Ingredient> ingredients = NonNullList.create();
        // Duplicate the published membrane slots. Reusing this Ingredient avoids the native
        // constructor's access-widened comparison of distinct Ingredients outside a Forge launch.
        for (var slot : materials) if (slot.equals(membrane)) ingredients.add(ingredient);
        var nativeRecipe = new JewelCraftingRecipe(ingredients, result, id("elytra"));
        var recipe = new AnvilCraftJewelRecipeAdapter().convert(RecipeHolder.of(nativeRecipe), null);
        assertNotNull(recipe);
        assertEquals(1, molds(recipe, jewelTable));
        assertEquals(1, molds(recipe, Items.ELYTRA));
        assertEquals(8, inputs(recipe, Items.PHANTOM_MEMBRANE));
        assertEquals(1, EnchantmentHelper.getItemEnchantmentLevel(Enchantments.VANISHING_CURSE, recipe.outputs().get(0)));
        assertFalse(recipe.molds().get(1).test(recipe.outputs().get(0)));
        var damagedSample = new ItemStack(Items.ELYTRA);
        damagedSample.setDamageValue(1);
        assertFalse(recipe.molds().get(1).test(damagedSample));
        assertEquals(0, EnchantmentHelper.getItemEnchantmentLevel(Enchantments.VANISHING_CURSE, nativeRecipe.getResult()));
    }

    @Test
    void chargerConvertsItsNativeChargingActionsIncludingMagnetRestoration() {
        var sources = AnvilCraftGeneratedRecipes.chargingRecipes();
        assertEquals(3, sources.size());
        var magnetRecipe = PROCESSING.convert(sources.get(0), null);
        var capacitorRecipe = PROCESSING.convert(sources.get(1), null);
        var repairRecipe = PROCESSING.convert(sources.get(2), null);
        assertNotNull(magnetRecipe);
        assertNotNull(capacitorRecipe);
        assertNotNull(repairRecipe);
        assertEquals(1, molds(magnetRecipe, charger));
        assertEquals(0, molds(magnetRecipe, Items.ANVIL));
        assertEquals(1, inputs(magnetRecipe, Items.IRON_INGOT));
        assertEquals(1, outputs(magnetRecipe, magnet));
        assertEquals(1, inputs(capacitorRecipe, emptyCapacitor));
        assertEquals(1, outputs(capacitorRecipe, capacitor));
        assertEquals(2_000, capacitorRecipe.energy());
        var damagedMagnet = new ItemStack(magnetTool);
        damagedMagnet.setDamageValue(32);
        assertTrue(repairRecipe.inputs().get(0).ingredient().test(damagedMagnet));
        assertSame(magnetTool, repairRecipe.outputs().get(0).getItem());
        assertEquals(0, repairRecipe.outputs().get(0).getDamageValue());
    }

    @Test
    void dynamicDropsAndSourceDataNeverBecomeUnconditionalOutputs() {
        assertTrue(PROCESSING.convertAll(source("sieving/leaves"), null).isEmpty());
        var source = new AnvilRecipe(id("test/copy"), new ItemStack(Items.STONE))
                .addPredicates(consumed(Items.STONE).saveItemData("original"))
                .addOutcomes(new SpawnItem(Vec3.ZERO, 1, new ItemStack(Items.SAND)).loadItemData("original"));
        assertTrue(PROCESSING.convertAll(RecipeHolder.of(source), null).isEmpty());
    }

    private static HasItemIngredient consumed(Item item) {
        return new HasItemIngredient(Vec3.ZERO, HasItem.ModItemPredicate.of(item).withCount(MinMaxBounds.Ints.atLeast(1)));
    }

    private static AdvancedAlloyFurnaceRecipe shipped(String path) {
        var recipe = PROCESSING.convert(source(path), null);
        assertNotNull(recipe, path);
        return recipe;
    }

    private static RecipeHolder<AnvilRecipe> source(String path) {
        return RecipeHolder.of(AnvilRecipe.Serializer.INSTANCE.fromJson(id(path), json(path)));
    }

    private static JsonObject json(String path) {
        String resource = "/data/anvilcraft/recipes/" + path + ".json";
        try (var stream = AnvilRecipe.class.getResourceAsStream(resource)) {
            assertNotNull(stream, "Missing published recipe " + resource);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static ResourceLocation id(String path) { return new ResourceLocation("anvilcraft", path); }

    private static Item registerItem(String path) {
        return InventoryTestBootstrap.registerItem(id(path), () -> new Item(new Item.Properties()));
    }

    private static Block registerBlockItem(String path, Supplier<Block> factory) {
        var registry = (ForgeRegistry<Block>) ForgeRegistries.BLOCKS;
        var wrapper = (MappedRegistry<Block>) BuiltInRegistries.BLOCK;
        boolean locked = registry.isLocked();
        registry.unfreeze();
        wrapper.unfreeze();
        Block block;
        try {
            block = factory.get();
            registry.register(id(path), block);
        } finally {
            wrapper.freeze();
            if (locked) registry.freeze();
        }
        InventoryTestBootstrap.registerItem(id(path), () -> new BlockItem(block, new Item.Properties()));
        return block;
    }

    private static long inputs(AdvancedAlloyFurnaceRecipe recipe, Item item) {
        ItemStack stack = new ItemStack(item);
        return recipe.inputs().stream().filter(input -> input.ingredient().test(stack)).mapToLong(input -> input.count()).sum();
    }

    private static long outputs(AdvancedAlloyFurnaceRecipe recipe, Item item) {
        return recipe.outputs().stream().filter(stack -> stack.is(item)).mapToLong(ItemStack::getCount).sum();
    }

    private static long molds(AdvancedAlloyFurnaceRecipe recipe, Item item) {
        ItemStack stack = new ItemStack(item);
        return recipe.molds().stream().filter(mold -> mold.test(stack)).count();
    }

    private static <T> void withTag(Registry<T> registry, TagKey<T> tag, List<T> items, Runnable test) {
        Map<TagKey<T>, List<Holder<T>>> original = new LinkedHashMap<>();
        registry.getTags().forEach(pair -> original.put(pair.getFirst(), pair.getSecond().stream().toList()));
        var bindings = new LinkedHashMap<>(original);
        bindings.put(tag, items.stream().map(registry::wrapAsHolder).toList());
        try {
            registry.bindTags(bindings);
            Ingredient.invalidateAll();
            test.run();
        } finally {
            original.putIfAbsent(tag, List.of());
            registry.bindTags(original);
            Ingredient.invalidateAll();
        }
    }

    private static final class HeaterFixture extends Block {
        private static final BooleanProperty OVERLOAD = BooleanProperty.create("overload");

        private HeaterFixture() { super(BlockBehaviour.Properties.of()); }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(OVERLOAD);
        }
    }
}
