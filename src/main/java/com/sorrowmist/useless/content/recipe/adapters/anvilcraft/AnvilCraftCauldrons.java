package com.sorrowmist.useless.content.recipe.adapters.anvilcraft;

import dev.dubhe.anvilcraft.data.recipe.anvil.predicate.block.HasBlock.ModBlockPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

final class AnvilCraftCauldrons {
    private AnvilCraftCauldrons() {}

    static void apply(AnvilCraftBatch batch, Fill input, Fill output) {
        batch.mold(Ingredient.of(Items.CAULDRON), 1);
        if (input.content() == Content.WATER || output.content() == Content.WATER) {
            batch.fluidLayers(Fluids.WATER, input.layers(Content.WATER), output.layers(Content.WATER));
        }
        if (input.content() == Content.LAVA || output.content() == Content.LAVA) {
            batch.fluidLayers(Fluids.LAVA, input.layers(Content.LAVA), output.layers(Content.LAVA));
        }
        if (input.content() == Content.POWDER_SNOW || output.content() == Content.POWDER_SNOW) {
            batch.powderSnow(input.layers(Content.POWDER_SNOW), output.layers(Content.POWDER_SNOW));
        }
    }

    @Nullable static Fill fromBlock(ModBlockPredicate predicate) {
        if (predicate.getTag() != null || predicate.getBlocks().size() != 1) return null;
        Block block = predicate.getBlocks().iterator().next();
        var properties = predicate.getProperties();
        Content content = content(block);
        if (content == null) return null;
        if (properties.isEmpty()) {
            if (block == Blocks.CAULDRON) return Fill.EMPTY;
            if (block == Blocks.LAVA_CAULDRON) return new Fill(Content.LAVA, 3);
            // A plain filled-cauldron predicate does not identify how much fluid was present.
            return null;
        }
        String level = properties.size() == 1 ? properties.get("level") : null;
        if (!(block instanceof LayeredCauldronBlock) || level == null || level.length() != 1) return null;
        int layers = level.charAt(0) - '0';
        return layers >= 1 && layers <= 3 ? new Fill(content, layers) : null;
    }

    @Nullable static Fill fromState(BlockState state) {
        Block block = state.getBlock();
        Content content = content(block);
        if (content == null) return null;
        if (block == Blocks.CAULDRON) return Fill.EMPTY;
        if (block == Blocks.LAVA_CAULDRON) return new Fill(content, 3);
        return new Fill(content, state.getValue(LayeredCauldronBlock.LEVEL));
    }

    @Nullable static Content content(Block block) {
        if (block == Blocks.CAULDRON) return Content.EMPTY;
        if (block == Blocks.WATER_CAULDRON) return Content.WATER;
        if (block == Blocks.POWDER_SNOW_CAULDRON) return Content.POWDER_SNOW;
        if (block == Blocks.LAVA_CAULDRON
                || (block instanceof LayeredCauldronBlock
                && AnvilCraftInputs.id("lava_cauldron").equals(BuiltInRegistries.BLOCK.getKey(block)))) return Content.LAVA;
        return null;
    }

    enum Content { EMPTY, WATER, LAVA, POWDER_SNOW }

    record Fill(Content content, int layers) {
        static final Fill EMPTY = new Fill(Content.EMPTY, 0);

        int layers(Content fluid) {
            return content == fluid ? layers : 0;
        }
    }
}
