package com.sorrowmist.useless.content.blocks;

import com.sorrowmist.useless.content.blockentities.CreatorDollBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class CreatorDollBlock extends Block implements EntityBlock {
    public static final BooleanProperty BOUNCING = BooleanProperty.create("bouncing");
    public static final int BOUNCE_TICKS = 10;
    private static final VoxelShape SHAPE = Shapes.or(
            box(3, 0, 3, 13, 1, 13), box(5, 1, 6, 11, 9, 10), box(4, 9, 4, 12, 16, 12));

    public CreatorDollBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(BOUNCING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BOUNCING);
    }

    @Override
    public CreatorDollBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CreatorDollBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return state.getValue(BOUNCING) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty() || player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && !state.getValue(BOUNCING)) {
            level.setBlock(pos, state.setValue(BOUNCING, true), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, this, BOUNCE_TICKS);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(BOUNCING)) {
            level.setBlock(pos, state.setValue(BOUNCING, false), Block.UPDATE_CLIENTS);
        }
    }
}
