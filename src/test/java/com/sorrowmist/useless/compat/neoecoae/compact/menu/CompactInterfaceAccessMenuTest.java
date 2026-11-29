package com.sorrowmist.useless.compat.neoecoae.compact.menu;

import com.sorrowmist.useless.InventoryTestBootstrap;
import com.sorrowmist.useless.compat.neoecoae.compact.entity.CompactC9BlockEntity;
import com.sorrowmist.useless.compat.neoecoae.compact.entity.CompactF9BlockEntity;
import com.sorrowmist.useless.compat.neoecoae.compact.entity.CompactL9BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CompactInterfaceAccessMenuTest {
    @BeforeAll
    static void bootstrap() {
        InventoryTestBootstrap.initialize();
    }

    private record Fixture(Player player, Level level, BlockEntity host, BlockPos pos) {}

    private static Fixture fixture(double distanceSquared) {
        return fixture(mock(CompactF9BlockEntity.class), distanceSquared);
    }

    private static Fixture fixture(BlockEntity host, double distanceSquared) {
        var player = mock(Player.class);
        var level = mock(Level.class);
        var pos = new BlockPos(10, 64, 20);
        when(player.level()).thenReturn(level);
        when(host.getLevel()).thenReturn(level);
        when(host.getBlockPos()).thenReturn(pos);
        when(level.hasChunkAt(pos)).thenReturn(true);
        when(level.getBlockEntity(pos)).thenReturn(host);
        when(player.distanceToSqr(10.5, 64.5, 20.5)).thenReturn(distanceSquared);
        return new Fixture(player, level, host, pos);
    }

    @Test
    void allowsTheOriginalHostAtTheNativeEightBlockBoundary() {
        var f = fixture(64.0);
        assertTrue(CompactInterfaceAccessMenu.canAccess(f.player(), f.host()));
    }

    @Test
    void computationAndStorageUseTheSameWorldBoundHolder() {
        var computation = fixture(mock(CompactC9BlockEntity.class), 1);
        var storage = fixture(mock(CompactL9BlockEntity.class), 1);
        assertTrue(CompactInterfaceAccessMenu.canAccess(computation.player(), computation.host()));
        assertTrue(CompactInterfaceAccessMenu.canAccess(storage.player(), storage.host()));
        assertFalse(CompactInterfaceAccessMenu.canAccess(computation.player(), storage.host()));
    }

    @Test
    void rejectsAnOutOfRangeViewer() {
        var f = fixture(64.001);
        assertFalse(CompactInterfaceAccessMenu.canAccess(f.player(), f.host()));
    }

    @Test
    void rejectsAReplacedOrRemovedHost() {
        var f = fixture(1.0);
        when(f.level().getBlockEntity(f.pos())).thenReturn(mock(CompactF9BlockEntity.class));
        assertFalse(CompactInterfaceAccessMenu.canAccess(f.player(), f.host()));
        when(f.level().getBlockEntity(f.pos())).thenReturn(f.host());
        when(f.host().isRemoved()).thenReturn(true);
        assertFalse(CompactInterfaceAccessMenu.canAccess(f.player(), f.host()));
    }

    @Test
    void rejectsADifferentDimensionOrUnloadedChunk() {
        var f = fixture(1.0);
        when(f.host().getLevel()).thenReturn(mock(Level.class));
        assertFalse(CompactInterfaceAccessMenu.canAccess(f.player(), f.host()));
        when(f.host().getLevel()).thenReturn(f.level());
        when(f.level().hasChunkAt(f.pos())).thenReturn(false);
        assertFalse(CompactInterfaceAccessMenu.canAccess(f.player(), f.host()));
    }
}
