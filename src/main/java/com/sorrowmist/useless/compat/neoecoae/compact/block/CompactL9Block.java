package com.sorrowmist.useless.compat.neoecoae.compact.block;

import cn.dancingsnow.neoecoae.blocks.storage.ECOStorageSystemBlock;
import com.sorrowmist.useless.compat.neoecoae.compact.entity.CompactL9BlockEntity;
import com.sorrowmist.useless.compat.neoecoae.compact.menu.CompactInterfaceAccessMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 无用型紧凑 L9 的方块形态。
 *
 * <p>直接继承 ECO 的存储系统主机方块，复用 ECO 20.5.x 的界面与无限域掉落物链路。</p>
 */
public class CompactL9Block extends ECOStorageSystemBlock {

    public CompactL9Block(Properties properties) {
        super(properties);
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        CompactMachineDrops.dropForCreativePlayer(level, pos, state, player);
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!player.isShiftKeyDown()) return super.useWithoutItem(state, level, pos, player, hit);
        if (!isPlayerCloseEnough(level, pos, player)) return InteractionResult.FAIL;
        if (player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof CompactL9BlockEntity host) {
            CompactInterfaceAccessMenu.open(serverPlayer, host);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
