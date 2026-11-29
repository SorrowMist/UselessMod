package com.sorrowmist.useless.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sorrowmist.useless.content.blockentities.CreatorDollBlockEntity;
import com.sorrowmist.useless.content.blocks.CreatorDollBlock;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

public final class CreatorDollBounceRenderer implements BlockEntityRenderer<CreatorDollBlockEntity> {
    private final BlockRenderDispatcher blocks;

    public CreatorDollBounceRenderer(BlockEntityRendererProvider.Context context) {
        blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(CreatorDollBlockEntity doll, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        BlockState state = doll.getBlockState();
        if (!state.getValue(CreatorDollBlock.BOUNCING)) return;
        float squash = doll.squash(partialTick);
        pose.pushPose();
        pose.translate(0.5, 0.08F * squash, 0.5);
        pose.scale(1 + 0.18F * squash, 1 - 0.27F * squash, 1 + 0.12F * squash);
        pose.translate(-0.5, 0, -0.5);
        blocks.renderSingleBlock(state.setValue(CreatorDollBlock.BOUNCING, false),
                pose, buffers, light, overlay, ModelData.EMPTY, null);
        pose.popPose();
    }
}
