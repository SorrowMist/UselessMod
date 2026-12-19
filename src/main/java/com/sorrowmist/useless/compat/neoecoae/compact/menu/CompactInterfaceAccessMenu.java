package com.sorrowmist.useless.compat.neoecoae.compact.menu;

import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.factory.BlockUIMenuType;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.factory.BlockUIMenuType.BlockUIHolder;
import com.lowdragmc.lowdraglib.gui.factory.UIFactory;
import com.sorrowmist.useless.UselessMod;
import com.sorrowmist.useless.compat.neoecoae.compact.entity.CompactC9BlockEntity;
import com.sorrowmist.useless.compat.neoecoae.compact.entity.CompactF9BlockEntity;
import com.sorrowmist.useless.compat.neoecoae.compact.entity.CompactL9BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Separate LDLib factory for the alternate ECO interface, with no change to world block states. */
public final class CompactInterfaceAccessMenu {
    private static final UIFactory<BlockUIHolder> FACTORY = new UIFactory<>(
            new ResourceLocation(UselessMod.MODID, "compact_communication_interface")) {
        @Override
        protected com.lowdragmc.lowdraglib.gui.modular.ModularUI createUITemplate(BlockUIHolder holder, Player player) {
            var host = player.level().getBlockEntity(holder.pos);
            if (!canAccess(player, host)) return null;
            var ui = host instanceof CompactC9BlockEntity c9 ? c9.createCommunicationPortUI(holder)
                    : host instanceof CompactL9BlockEntity l9 ? l9.createCommunicationPortUI(holder) : null;
            return ui == null ? null : ui.nativeUI(holder);
        }

        @Override
        protected BlockUIHolder readHolderFromSyncData(FriendlyByteBuf buffer) {
            return BlockUIHolder.readFromSyncData(net.minecraft.client.Minecraft.getInstance().player, buffer);
        }

        @Override
        protected void writeHolderToSyncData(FriendlyByteBuf buffer, BlockUIHolder holder) {
            holder.writeToSyncData(buffer);
        }
    };

    private CompactInterfaceAccessMenu() {}

    public static void register() {
        UIFactory.register(FACTORY);
    }

    public static void open(ServerPlayer player, BlockEntity host) {
        if (!canAccess(player, host)) {
            return;
        }
        if (host instanceof CompactF9BlockEntity f9) {
            var delegate = f9.getCraftingPatternMenuInterface();
            if (delegate != null) {
                BlockUIMenuType.openCraftingPatternInterface(player, delegate);
            }
            return;
        }
        FACTORY.openUI(new BlockUIHolder(player, host.getBlockPos()), player);
    }

    static boolean canAccess(Player player, BlockEntity host) {
        if (host == null) return false;
        BlockPos pos = host.getBlockPos();
        return !host.isRemoved() && host.getLevel() == player.level()
                && player.level().hasChunkAt(pos)
                && player.level().getBlockEntity(pos) == host
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }
}
