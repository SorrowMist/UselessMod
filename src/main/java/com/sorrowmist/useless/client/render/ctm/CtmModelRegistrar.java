package com.sorrowmist.useless.client.render.ctm;

import com.sorrowmist.useless.UselessMod;
import com.sorrowmist.useless.content.blocks.GlowPlasticBlock;
import com.sorrowmist.useless.content.blocks.multiblock.UselessCoilBlock;
import com.sorrowmist.useless.init.ModBlocks;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.event.ModelEvent;

import java.util.Map;

public final class CtmModelRegistrar {
    private static final String FURNACE_TEXTURE_ROOT =
            "block/multiblock_alloy_furnace/";
    private static final String COIL_TEXTURE_ROOT = FURNACE_TEXTURE_ROOT + "coils/";
    private static final String PLASTIC_TEXTURE = "block/plastic_glow_block";
    private static final String PLASTIC_CTM_TEXTURE = "block/plastic_glow_block_ctm";

    private CtmModelRegistrar() {
    }

    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        ResourceLocation furnaceBase = sprite(FURNACE_TEXTURE_ROOT + "furnace_casing");
        ResourceLocation furnaceCtm = sprite(FURNACE_TEXTURE_ROOT + "furnace_casing_ctm");
        ResourceLocation uselessCoilActive = sprite(COIL_TEXTURE_ROOT + "useless_coil_active");
        ResourceLocation uselessCoilActiveCtm = sprite(COIL_TEXTURE_ROOT + "useless_coil_active_ctm");
        ResourceLocation usefulCoilActive = sprite(COIL_TEXTURE_ROOT + "useful_coil_active");
        ResourceLocation usefulCoilActiveCtm = sprite(COIL_TEXTURE_ROOT + "useful_coil_active_ctm");

        wrapBlock(event.getModels(), ModBlocks.MULTIBLOCK_ALLOY_FURNACE_CORE.get(),
                furnaceBase, furnaceCtm);
        wrapBlock(event.getModels(), ModBlocks.OMNIVERSAL_FURNACE_CASING.get(),
                furnaceBase, furnaceCtm);
        wrapBlock(event.getModels(), ModBlocks.ME_PATTERN_ASSEMBLY.get(),
                furnaceBase, furnaceCtm);
        wrapBlock(event.getModels(), ModBlocks.OMNIVERSAL_MOLD_HUB.get(),
                furnaceBase, furnaceCtm);
        wrapBlock(event.getModels(), ModBlocks.PASSIVE_CRAFTING_HATCH.get(),
                furnaceBase, furnaceCtm);
        wrapBlock(event.getModels(), ModBlocks.MAINTENANCE_HATCH.get(), furnaceBase, furnaceCtm);
        wrapBlock(event.getModels(), ModBlocks.AUTO_MAINTENANCE_HATCH.get(), furnaceBase, furnaceCtm);
        wrapBlock(event.getModels(), ModBlocks.MUFFLER_HATCH.get(), furnaceBase, furnaceCtm);

        ModBlocks.USELESS_COILS.forEach((tier, holder) -> {
            String name = UselessCoilBlock.registryName(tier);
            boolean useful = tier == UselessCoilBlock.USEFUL_TIER;
            wrapBlock(event.getModels(), holder.get(),
                    sprite(COIL_TEXTURE_ROOT + name),
                    sprite(COIL_TEXTURE_ROOT + name + "_ctm"),
                    useful ? usefulCoilActive : uselessCoilActive,
                    useful ? usefulCoilActiveCtm : uselessCoilActiveCtm);
        });

        ResourceLocation plasticBase = sprite(PLASTIC_TEXTURE);
        ResourceLocation plasticCtm = sprite(PLASTIC_CTM_TEXTURE);
        GlowPlasticBlock.PLASTIC_CTM_BLOCKS.values().forEach(block ->
                wrapBlock(event.getModels(), block.get(), plasticBase, plasticCtm));
        GlowPlasticBlock.GLOW_PLASTIC_CTM_BLOCKS.values().forEach(block ->
                wrapBlock(event.getModels(), block.get(), plasticBase, plasticCtm));
    }

    private static ResourceLocation sprite(String path) {
        return new ResourceLocation(UselessMod.MODID, path);
    }

    private static void wrapBlock(
            Map<ResourceLocation, BakedModel> models, Block block,
            ResourceLocation baseSprite, ResourceLocation ctmSprite) {
        wrapBlock(models, block, baseSprite, ctmSprite, null, null);
    }

    private static void wrapBlock(
            Map<ResourceLocation, BakedModel> models, Block block,
            ResourceLocation baseSprite, ResourceLocation ctmSprite,
            ResourceLocation overlayBaseSprite, ResourceLocation overlayCtmSprite) {
        for (var state : block.getStateDefinition().getPossibleStates()) {
            ModelResourceLocation location = BlockModelShaper.stateToModelLocation(state);
            models.computeIfPresent(location, (ignored, model) ->
                    model instanceof CtmBakedModel
                            ? model
                            : new CtmBakedModel(model, baseSprite, ctmSprite,
                                    overlayBaseSprite, overlayCtmSprite));
        }
    }
}
