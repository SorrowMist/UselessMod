package com.sorrowmist.useless.content.recipe;

import com.sorrowmist.useless.InventoryTestBootstrap;
import com.sorrowmist.useless.content.blockentities.multiblock.OmniversalMoldHubBlockEntity;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.CraftingTaskContext;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.StrictNBTIngredient;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MoldMatcherTest {
    @BeforeAll static void bootstrap() { InventoryTestBootstrap.initialize(); }

    @Test void aStackOrSeveralSlotsCanSupplyRepeatedRequirementsWithoutConsumption() {
        Ingredient piston = Ingredient.of(Items.PISTON);
        var requirements = List.of(piston, piston, piston);
        ItemStack stack = new ItemStack(Items.PISTON, 3);
        var prepared = MoldMatcher.prepare(Map.of(91, stack));
        assertTrue(prepared.matches(requirements));
        assertTrue(prepared.matches(requirements), "independent tasks can share the same molds");
        assertEquals(3, stack.getCount());
        assertFalse(prepared.matches(List.of(piston, piston, piston, piston)));

        assertTrue(OmniversalMoldHubBlockEntity.matchesMolds(requirements,
                List.of(new ItemStack(Items.PISTON, 2), ItemStack.EMPTY, new ItemStack(Items.PISTON))));
        assertFalse(OmniversalMoldHubBlockEntity.matchesMolds(requirements,
                List.of(new ItemStack(Items.PISTON, 2), new ItemStack(Items.ANVIL, 64))));
    }

    @Test void anOverlappingTagCanMoveToSpareCapacityAfterTheFirstOccupantFailsToMove() {
        var registry = BuiltInRegistries.ITEM;
        TagKey<Item> metal = TagKey.create(Registries.ITEM, new ResourceLocation("useless_mod_test", "molds_metals"));
        Map<TagKey<Item>, List<Holder<Item>>> original = new LinkedHashMap<>();
        registry.getTags().forEach(pair -> original.put(pair.getFirst(), pair.getSecond().stream().toList()));
        var tags = new LinkedHashMap<>(original);
        tags.put(metal, List.of(registry.wrapAsHolder(Items.IRON_BLOCK), registry.wrapAsHolder(Items.GOLD_BLOCK)));
        registry.bindTags(tags);
        try {
            Ingredient iron = Ingredient.of(Items.IRON_BLOCK);
            Ingredient anyMetal = Ingredient.of(metal);
            assertTrue(anyMetal.test(new ItemStack(Items.IRON_BLOCK)));
            assertTrue(anyMetal.test(new ItemStack(Items.GOLD_BLOCK)));
            var requirements = List.of(iron, anyMetal, iron);
            var available = new LinkedHashMap<Integer, ItemStack>();
            available.put(4, new ItemStack(Items.IRON_BLOCK, 2));
            available.put(61, new ItemStack(Items.GOLD_BLOCK));
            assertTrue(MoldMatcher.matches(requirements, available));
            assertTrue(MoldMatcher.matchesWithAnchor(requirements, available, 4));
            assertTrue(MoldMatcher.matchesWithAnchor(requirements, available, 61));
            assertFalse(MoldMatcher.matchesWithAnchor(requirements, available, 5));

            available.get(4).setCount(1);
            available.get(61).setCount(2);
            assertFalse(MoldMatcher.matches(requirements, available), "enough total items is not enough matching capacity");
        } finally {
            original.putIfAbsent(metal, List.of());
            registry.bindTags(original);
            Ingredient.invalidateAll();
        }
    }

    @Test void strictNbtRequirementsStillUseTheOriginalPredicateAndSnapshotCounts() {
        ItemStack red = new ItemStack(Items.PAPER, 2);
        red.getOrCreateTag().putString("color", "red");
        ItemStack blue = new ItemStack(Items.PAPER);
        blue.getOrCreateTag().putString("color", "blue");
        var strict = StrictNBTIngredient.of(red.copyWithCount(1));
        var requirements = List.of(Ingredient.of(Items.PAPER), strict, strict);
        var available = new LinkedHashMap<Integer, ItemStack>();
        available.put(12, red);
        available.put(29, blue);
        var prepared = MoldMatcher.prepare(available);
        assertTrue(prepared.matches(requirements));
        assertEquals("red", red.getTag().getString("color"));
        assertEquals(2, red.getCount());

        red.setCount(1);
        blue.setCount(2);
        assertTrue(prepared.matches(requirements));
        assertFalse(MoldMatcher.matches(requirements, available));
    }

    @Test void displayGroupsPredicatesByFirstOccurrenceNotByRepresentativeItem() {
        Ingredient mixed = Ingredient.of(Items.ANVIL, Items.PISTON);
        Ingredient exact = Ingredient.of(Items.ANVIL);
        TagKey<Item> tag = TagKey.create(Registries.ITEM, new ResourceLocation("useless_mod_test", "tagged_molds"));
        Ingredient tagged = Ingredient.of(tag);
        ItemStack red = new ItemStack(Items.PAPER);
        red.getOrCreateTag().putString("color", "red");
        ItemStack blue = new ItemStack(Items.PAPER);
        blue.getOrCreateTag().putString("color", "blue");
        Ingredient redOnly = StrictNBTIngredient.of(red);
        Ingredient blueOnly = StrictNBTIngredient.of(blue);
        var groups = MoldRequirementDisplay.group(List.of(mixed, exact, tagged, redOnly, blueOnly,
                Ingredient.of(Items.PISTON, Items.ANVIL), Ingredient.of(tag), StrictNBTIngredient.of(red.copy())));
        assertEquals(List.of(mixed, exact, tagged, redOnly, blueOnly),
                groups.stream().map(MoldRequirementDisplay.Group::ingredient).toList());
        assertEquals(List.of(2, 1, 2, 2, 1), groups.stream().map(MoldRequirementDisplay.Group::count).toList());
    }

    @Test void taskDetailUsesTheSameFirstOccurrenceOrderAndCounts() {
        var requirements = List.of(Ingredient.of(Items.ANVIL), Ingredient.of(Items.PISTON), Ingredient.of(Items.ANVIL));
        String anvil = new ItemStack(Items.ANVIL).getHoverName().getString();
        String piston = new ItemStack(Items.PISTON).getHoverName().getString();
        assertEquals(anvil + " ×2, " + piston, CraftingTaskContext.describeRequiredMolds(requirements));
    }
}
