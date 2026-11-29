package com.sorrowmist.useless.content.blockentities;

import com.sorrowmist.useless.content.blocks.CreatorDollBlock;
import com.sorrowmist.useless.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class CreatorDollBlockEntity extends BlockEntity {
    private long bounceStartedAt = -1;

    public CreatorDollBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CREATOR_DOLL.get(), pos, state);
    }

    @Override
    public void setBlockState(BlockState state) {
        if (level != null && level.isClientSide && state.is(getBlockState().getBlock())
                && state.getValue(CreatorDollBlock.BOUNCING) != getBlockState().getValue(CreatorDollBlock.BOUNCING)) {
            bounceStartedAt = state.getValue(CreatorDollBlock.BOUNCING) ? level.getGameTime() : -1;
        }
        super.setBlockState(state);
    }

    public float squash(float partialTick) {
        if (level == null || bounceStartedAt < 0) return 0;
        double progress = (level.getGameTime() - bounceStartedAt + partialTick) / CreatorDollBlock.BOUNCE_TICKS;
        return progress >= 0 && progress < 1 ? (float) ((1 - Math.cos(2 * Math.PI * progress)) * 0.5) : 0;
    }
}
