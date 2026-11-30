package com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import com.sorrowmist.useless.InventoryTestBootstrap;
import com.sorrowmist.useless.core.config.ConfigManager;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdvancedAlloyFurnaceAeBatchTest {
    @BeforeAll
    static void initializeMinecraft() {
        InventoryTestBootstrap.initialize();
        ModList mods = mock(ModList.class);
        try (var modList = mockStatic(ModList.class)) {
            modList.when(ModList::get).thenReturn(mods);
            ConfigManager.getAdvancedAlloyFurnaceAeBatchRipeTicks();
        }
    }

    @Test
    void reusesPreparedInputsOnRetryAndExtendsOnlyUntilCraftLimit() {
        AEKey key = key();
        var pending = new AdvancedAlloyFurnaceAeManager.PendingAEBatch(null, 2);
        KeyCounter[] firstPush = push(key, 2);
        pending.add(firstPush);
        assertSame(firstPush, pending.prepareFirstBatch(6).inputs());

        pending.add(push(key, 3));
        var firstPair = pending.prepareFirstBatch(6);
        assertEquals(2, firstPair.pushCount());
        assertEquals(5, firstPair.inputs()[0].get(key));
        assertSame(firstPair, pending.prepareFirstBatch(6));
        pending.restoreDrainedInputs(pending.drain());
        assertSame(firstPair, pending.prepareFirstBatch(6));

        pending.add(push(key, 5));
        var fullBatch = pending.prepareFirstBatch(6);
        assertEquals(3, fullBatch.pushCount());
        assertEquals(10, fullBatch.inputs()[0].get(key));
        pending.add(push(key, 7));
        assertSame(fullBatch, pending.prepareFirstBatch(6));
        assertSame(firstPush, pending.prepareFirstBatch(2).inputs());
    }

    @Test
    void keepsAnOverflowingPushIntactAndStopsAtCumulativeOverflow() {
        AEKey key = key();
        KeyCounter[] isolated = {counter(key, Long.MAX_VALUE), counter(key, 4)};
        var first = AdvancedAlloyFurnaceAeManager.prepareFirstInputBatch(
                List.of(isolated, push(key, 1)), 1, Long.MAX_VALUE, null);
        assertEquals(1, first.pushCount());
        assertSame(isolated, first.inputs());

        var batch = AdvancedAlloyFurnaceAeManager.prepareFirstInputBatch(
                List.of(push(key, Long.MAX_VALUE - 1), push(key, 1), push(key, 1)), 1, Long.MAX_VALUE, null);
        assertEquals(2, batch.pushCount());
        assertEquals(Long.MAX_VALUE, batch.inputs()[0].get(key));
    }

    @Test
    void reparsesFirstInputWhenRetryIsAppendedBehindANewPush() {
        AEKey key = key();
        var pending = new AdvancedAlloyFurnaceAeManager.PendingAEBatch(null, 1);
        pending.add(push(key, 2));
        pending.prepareFirstBatch(1);

        var detached = pending.drain();
        KeyCounter[] newPush = push(key, 3);
        pending.add(newPush);
        pending.restoreDrainedInputs(detached);

        assertSame(newPush, pending.prepareFirstBatch(1).inputs());
        assertEquals(5, pending.prepareFirstBatch(2).inputs()[0].get(key));
    }

    @Test
    void mergesQueuedLongAmountsAndPreservesSubTaskBoundaries() {
        AEKey first = key();
        AEKey second = key();
        CraftingTaskContext context = mock(CraftingTaskContext.class);
        when(context.supportsLongAeAmounts()).thenReturn(true);
        Level level = mock(Level.class);
        when(context.getLevel()).thenReturn(level);
        when(context.getAETaskProgressMap()).thenReturn(new ConcurrentHashMap<>());
        when(context.tryOutputKeyToAE(any(AEKey.class), anyLong()))
                .thenAnswer(call -> call.getArgument(1, Long.class));

        IPatternDetails pattern = mock(IPatternDetails.class);
        when(pattern.getInputs()).thenReturn(new IPatternDetails.IInput[0]);
        when(pattern.getOutputs()).thenReturn(List.of(new GenericStack(first, Long.MAX_VALUE / 2)));
        CraftingTask task = new CraftingTask(1, pattern, new KeyCounter[0], 1, context);

        assertTrue(task.addMergedBatch(List.<KeyCounter[]>of(push(first, Long.MAX_VALUE)), 1));
        assertTrue(task.addMergedBatch(List.of(push(first, 9), push(second, 7), push(second, 11)), 1));
        var tail = task.splitLastSubTask(2);
        tail.cancel();
        var head = task.splitLastSubTask(3);
        head.cancel();

        var ordered = inOrder(context);
        ordered.verify(context).tryOutputKeyToAE(second, 18);
        ordered.verify(context).tryOutputKeyToAE(first, Long.MAX_VALUE);
        ordered.verify(context).tryOutputKeyToAE(first, 9);
        assertFalse(task.hasQueuedSubTasks());
    }

    @Test
    void invalidInputDoesNotPartiallyCommitQueuedSubTasks() {
        AEKey key = key();
        CraftingTaskContext context = mock(CraftingTaskContext.class);
        when(context.supportsLongAeAmounts()).thenReturn(true);
        IPatternDetails pattern = mock(IPatternDetails.class);
        when(pattern.getInputs()).thenReturn(new IPatternDetails.IInput[0]);
        when(pattern.getOutputs()).thenReturn(List.of(new GenericStack(key, Long.MAX_VALUE)));
        CraftingTask task = new CraftingTask(1, pattern, new KeyCounter[0], 1, context);

        assertThrows(IllegalArgumentException.class,
                () -> task.addMergedBatch(List.of(push(key, 21), push(key, -1)), 1));
        assertFalse(task.hasQueuedSubTasks());
        verify(context, never()).markChanged();
    }

    private static AEKey key() {
        AEKey key = mock(AEKey.class);
        when(key.getPrimaryKey()).thenReturn(new Object());
        return key;
    }

    private static KeyCounter[] push(AEKey key, long amount) {
        return new KeyCounter[]{counter(key, amount)};
    }

    private static KeyCounter counter(AEKey key, long amount) {
        var counter = new KeyCounter();
        counter.set(key, amount);
        return counter;
    }
}
