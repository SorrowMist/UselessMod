package com.sorrowmist.useless.compat.neoecoae.compact.ui;

import com.sorrowmist.useless.compat.neoecoae.compact.entity.CompactF9BlockEntity;
import cn.dancingsnow.neoecoae.api.me.network.CraftingCapabilitySnapshot;
import cn.dancingsnow.neoecoae.gui.computation.ComputationControllerPanelState;
import cn.dancingsnow.neoecoae.gui.crafting.CraftingControllerPanelState;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CompactHostPanelStateTest {
    @Test
    void craftingArtworkShowsL9CoresWithoutLosingRuntimeOverlays() {
        var original = new CraftingControllerPanelState(true, 2, (1 << 11) - 1,
                0, 0, true, true, 573, 821);

        var result = CompactHostPanelState.levelNine(original);

        assertEquals(original.fxCells(), result.fxCells());
        assertEquals(3, result.hostTier());
        for (int cell = 0; cell < 11; cell++) {
            assertEquals(3, result.upperTier(cell));
            assertEquals(3, result.lowerTier(cell));
        }
        assertTrue(result.coolantOverlay());
        assertTrue(result.switchOverlay());
        assertEquals(573, result.queuePermille());
        assertEquals(821, result.energyPermille());
    }

    @Test
    void computationArtworkRestoresExplicitMembersAndPreservesMirroredCells() {
        int mirrored = (1 << 9) | (1 << 10);
        var original = new ComputationControllerPanelState(true, 2, mirrored, 0, 0, 0,
                List.of(), List.of(), List.of());

        var result = CompactHostPanelState.levelNine(original);

        assertEquals(mirrored, result.cells());
        assertEquals(3, result.hostTier());
        for (int cell = 0; cell < 11; cell++) {
            boolean present = cell >= 9;
            for (var member : List.of(result.upperMember(cell), result.coreMember(cell), result.lowerMember(cell))) {
                assertEquals(present, member.present());
                assertEquals(present ? 3 : 0, member.tier());
                assertNull(member.texture());
            }
        }
    }

    @Test
    void unformedPanelStaysUnformed() {
        var unformed = CraftingControllerPanelState.UNFORMED;
        assertSame(unformed, CompactHostPanelState.levelNine(unformed));
        assertSame(ComputationControllerPanelState.UNFORMED,
                CompactHostPanelState.levelNine(ComputationControllerPanelState.UNFORMED));
    }

    @Test
    void dryF9ProjectsOrdinaryCapacityWithoutChangingTheNativeVirtualTopology() throws Exception {
        var coolant = new CraftingCapabilitySnapshot.CoolantState(true, 0, 128_000, 0);
        var virtual = CraftingCapabilitySnapshot.calculate(new CraftingCapabilitySnapshot.Input(
                88, 80, 0, 8, CraftingCapabilitySnapshot.F9_OVERCLOCKED_BATCH_PER_FX, 176, 12,
                true, true, 1, true, coolant));

        var host = org.mockito.Mockito.mock(CompactF9BlockEntity.class, org.mockito.Mockito.CALLS_REAL_METHODS);
        var displayMode = CompactF9BlockEntity.class.getDeclaredMethod(
                "isCraftingPanelVirtualMode", CraftingCapabilitySnapshot.class
        );
        displayMode.setAccessible(true);
        org.mockito.Mockito.doReturn(false).when(host).hasBufferedVirtualCraftingCoolant();
        assertTrue(virtual.virtualMode());
        assertTrue(virtual.totalBatchCapacity().unlimited());
        assertFalse((boolean) displayMode.invoke(host, virtual));
        org.mockito.Mockito.doReturn(true).when(host).hasBufferedVirtualCraftingCoolant();
        assertTrue((boolean) displayMode.invoke(host, virtual));
    }
}
