package com.sorrowmist.useless.compat.neoecoae.compact.entity;

import appeng.api.networking.GridHelper;
import appeng.api.networking.IManagedGridNode;
import cn.dancingsnow.neoecoae.blocks.entity.storage.ECODriveBlockEntity;
import com.sorrowmist.useless.InventoryTestBootstrap;
import com.sorrowmist.useless.compat.neoecoae.compact.shadow.ShadowStorageDriveBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CompactL9BuiltInDriveTest {
    @BeforeAll
    static void bootstrap() {
        InventoryTestBootstrap.initialize();
    }

    @Test
    void displayCellCannotBeExtractedReplacedMountedOrDropped() {
        var displayCell = new ItemStack(Items.PAPER);
        var drive = drive(displayCell);
        assertEquals(displayCell, drive.getCellStack());
        assertNotNull(drive.getCellExtractionBlockReasonText());
        assertFalse(drive.canExtractCell());
        assertNull(drive.getCellInventory());
        assertTrue(drive.HANDLER.extractItem(0, 1, false).isEmpty());
        var replacement = new ItemStack(Items.IRON_INGOT);
        assertEquals(replacement, drive.HANDLER.insertItem(0, replacement, false));
        drive.setCellStack(null);
        drive.setCellStack(replacement);
        assertEquals(displayCell, drive.getCellStack());
        var drops = new ArrayList<ItemStack>();
        drive.addAdditionalDrops(null, BlockPos.ZERO, drops);
        assertTrue(drops.isEmpty());
    }

    @Test
    void usesTheExistingForgeDomainKeyOnControllerDrops() {
        var id = UUID.randomUUID();
        var stack = new ItemStack(Items.PAPER);
        assertNull(CompactL9BlockEntity.readDroppedDomain(stack));
        stack.getOrCreateTag().putUUID("neoecoae_infinite_controller_domain", id);
        assertEquals(id, CompactL9BlockEntity.readDroppedDomain(stack));
        assertNull(CompactL9BlockEntity.readDroppedDomain(new ItemStack(Items.PAPER)));
    }

    @SuppressWarnings("unchecked")
    private static ShadowStorageDriveBlockEntity drive(ItemStack displayCell) {
        try (var grid = mockStatic(GridHelper.class)) {
            grid.when(() -> GridHelper.createManagedNode(any(), any()))
                    .thenReturn(mock(IManagedGridNode.class, RETURNS_SELF));
            BlockEntityType<ECODriveBlockEntity> type = mock(BlockEntityType.class);
            when(type.isValid(any())).thenReturn(true);
            return new ShadowStorageDriveBlockEntity(type, BlockPos.ZERO, Blocks.AIR.defaultBlockState(), displayCell);
        }
    }
}
