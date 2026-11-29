package com.sorrowmist.useless.compat.neoecoae.compact.exposed;

import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.crafting.ICraftingService;
import cn.dancingsnow.neoecoae.blocks.entity.crafting.ECOCraftingPatternBusBlockEntity;
import com.sorrowmist.useless.InventoryTestBootstrap;
import com.sorrowmist.useless.compat.neoecoae.compact.provider.CombinedPatternInventory;
import com.sorrowmist.useless.compat.neoecoae.compact.cluster.CompactCraftingCluster;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExposedPatternBusBlockEntityTest {
    @BeforeAll
    static void bootstrap() {
        InventoryTestBootstrap.initialize();
    }

    @Test
    void domainMembershipKeepsDispatchOnTheHost() {
        var bus = createBus(mock(IManagedGridNode.class, RETURNS_SELF));
        var owner = new CompactCraftingCluster(BlockPos.ZERO, BlockPos.ZERO);
        bus.joinPatternDomain(owner);

        assertSame(owner, bus.getCluster());
        assertTrue(owner.getPatternBuses().contains(bus));
        assertTrue(owner.getPatternDomainBuses().contains(bus));
        assertTrue(bus.isBusy());
        assertTrue(bus.getAvailablePatterns().isEmpty());
    }

    @Test
    void advertisedPatternChangesRequestAHostProviderRefresh() {
        var node = mock(IManagedGridNode.class);
        var gridNode = mock(IGridNode.class);
        var grid = mock(IGrid.class);
        var service = mock(ICraftingService.class);
        when(node.getGrid()).thenReturn(grid);
        when(node.getNode()).thenReturn(gridNode);
        when(gridNode.getGrid()).thenReturn(grid);
        when(grid.getCraftingService()).thenReturn(service);
        var bus = createBus(node);

        bus.refreshAdvertisedPatterns();

        verify(service).refreshNodeCraftingProvider(gridNode);
    }

    @Test
    void nativePreviewNotificationUsesTheOwningBusAndLocalIndexAfterResize() {
        var first = mock(ECOCraftingPatternBusBlockEntity.class);
        var second = mock(ECOCraftingPatternBusBlockEntity.class);
        var firstInventory = mock(InternalInventory.class);
        var secondInventory = mock(InternalInventory.class);
        when(first.getPatternSlotCount()).thenReturn(504);
        when(second.getPatternSlotCount()).thenReturn(504);
        when(first.getPatternSlotInventory()).thenReturn(firstInventory);
        when(second.getPatternSlotInventory()).thenReturn(secondInventory);
        var bus = createBus(mock(IManagedGridNode.class, RETURNS_SELF));
        bus.bind(List.of(first, second), mock(IManagedGridNode.class));

        bus.onChangeInventory(bus.getPatternSlotInventory(), 504);
        verify(second).onChangeInventory(secondInventory, 0);
        verify(first, never()).onChangeInventory(any(), anyInt());

        when(first.getPatternSlotCount()).thenReturn(630);
        bus.onChangeInventory(bus.getPatternSlotInventory(), 629);
        bus.onChangeInventory(bus.getPatternSlotInventory(), 637);
        verify(first).onChangeInventory(firstInventory, 629);
        verify(second).onChangeInventory(secondInventory, 7);
    }

    @Test
    void terminalViewRefreshesIfAnyBusResizesBeforeTheNextServerTick() {
        var first = mock(ECOCraftingPatternBusBlockEntity.class);
        var second = mock(ECOCraftingPatternBusBlockEntity.class);
        var originalFirst = mock(InternalInventory.class);
        var resizedFirst = mock(InternalInventory.class);
        var secondInventory = mock(InternalInventory.class);
        when(originalFirst.size()).thenReturn(504);
        when(resizedFirst.size()).thenReturn(630);
        when(secondInventory.size()).thenReturn(504);
        when(first.getPatternSlotCount()).thenReturn(504);
        when(second.getPatternSlotCount()).thenReturn(504);
        when(first.getTerminalPatternInventory()).thenReturn(originalFirst);
        when(second.getTerminalPatternInventory()).thenReturn(secondInventory);
        var bus = createBus(mock(IManagedGridNode.class, RETURNS_SELF));
        bus.bind(List.of(first, second), mock(IManagedGridNode.class));
        var original = bus.getTerminalPatternInventory();
        assertSame(original, bus.getTerminalPatternInventory());
        assertEquals(1008, original.size());

        when(first.getPatternSlotCount()).thenReturn(630);
        when(first.getTerminalPatternInventory()).thenReturn(resizedFirst);

        var resized = bus.getTerminalPatternInventory();
        assertNotSame(original, resized);
        assertEquals(1008, original.size());
        assertEquals(1134, resized.size());
    }

    @Test
    void wholePreviewNotificationReachesEachRealCatalogWithoutAnAggregateIndex() {
        var first = mock(ECOCraftingPatternBusBlockEntity.class);
        var second = mock(ECOCraftingPatternBusBlockEntity.class);
        var firstInventory = mock(InternalInventory.class);
        var secondInventory = mock(InternalInventory.class);
        when(first.getPatternSlotCount()).thenReturn(504);
        when(second.getPatternSlotCount()).thenReturn(504);
        when(first.getPatternSlotInventory()).thenReturn(firstInventory);
        when(second.getPatternSlotInventory()).thenReturn(secondInventory);
        var bus = createBus(mock(IManagedGridNode.class, RETURNS_SELF));
        bus.bind(List.of(first, second), mock(IManagedGridNode.class));

        bus.onChangeInventory(bus.getPatternSlotInventory(), -1);
        bus.onChangeInventory(bus.getPatternSlotInventory(), 1008);

        verify(first).onChangeInventory(firstInventory, -1);
        verify(second).onChangeInventory(secondInventory, -1);
        verify(first, never()).onChangeInventory(any(), intThat(slot -> slot >= 0));
        verify(second, never()).onChangeInventory(any(), intThat(slot -> slot >= 0));
    }

    private static ExposedPatternBusBlockEntity createBus(IManagedGridNode node) {
        var bus = mock(ExposedPatternBusBlockEntity.class, CALLS_REAL_METHODS);
        setField(bus, "mergedPatternInventory", new CombinedPatternInventory());
        setField(bus, "buses", new ArrayList<>());
        bus.bind(List.of(), node);
        return bus;
    }

    private static void setField(Object target, String name, Object value) {
        try {
            var field = ExposedPatternBusBlockEntity.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
