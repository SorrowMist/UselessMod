package com.sorrowmist.useless.compat.neoecoae;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.IManagedGridNode;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import cn.dancingsnow.neoecoae.api.me.ECOFastPathFacade;
import cn.dancingsnow.neoecoae.api.me.provider.ECOBatchDispatchContext;
import cn.dancingsnow.neoecoae.api.me.provider.ECOIndeterminateBatchException;
import com.sorrowmist.useless.InventoryTestBootstrap;
import com.sorrowmist.useless.api.crafting.bigint.AlloyFurnaceBigIntegerBatch;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.OmniversalBigIntegerTarget;
import com.sorrowmist.useless.content.blockentities.multiblock.MePatternAssemblyBlockEntity;
import com.sorrowmist.useless.content.blockentities.multiblock.MultiblockAlloyFurnaceCoreBlockEntity;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.AlloyFurnaceBatchScaling;
import com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.DynamicPatternCpuStateManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NeoEcoAlloyFurnaceDispatchTest {
    @BeforeAll
    static void bootstrap() {
        InventoryTestBootstrap.initialize();
        NeoEcoCompat.initialize();
    }

    @Test
    void nativeExactPreparationRequiresEcoJobAndCommitsTheSameUnscaledPrototype() {
        var level = mock(ServerLevel.class);
        var assembly = mock(MePatternAssemblyBlockEntity.class);
        var core = mock(MultiblockAlloyFurnaceCoreBlockEntity.class);
        var node = mock(IManagedGridNode.class);
        var target = mock(OmniversalBigIntegerTarget.class);
        var pattern = pattern();
        when(assembly.getLevel()).thenReturn(level);
        when(assembly.getController()).thenReturn(core);
        when(assembly.getAvailablePatterns()).thenReturn(List.of(pattern));
        when(assembly.getMainNode()).thenReturn(node);
        when(node.isActive()).thenReturn(true);
        when(core.isTaskExecutionEnabled()).thenReturn(true);
        when(core.bigIntegerTarget()).thenReturn(target);

        var jobId = UUID.randomUUID();
        var key = AEItemKey.of(Items.IRON_INGOT);
        var context = new ECOBatchDispatchContext(pattern, List.of(List.of(new GenericStack(key, 7))),
                List.of(), List.of(), level, jobId);
        var provider = ECOFastPathFacade.resolveProvider(assembly);
        assertNotNull(provider);
        var count = BigInteger.ONE.shiftLeft(90);
        assertNull(provider.eco$prepareExactFastPath(context, count));
        verifyNoInteractions(target);

        var ticket = mock(AlloyFurnaceBigIntegerBatch.class);
        when(ticket.count()).thenReturn(count);
        var admitted = new AtomicReference<KeyCounter[]>();
        when(target.admit(same(pattern), any(KeyCounter[].class), eq(count), isNull())).thenAnswer(call -> {
            KeyCounter[] unit = call.getArgument(1);
            assertEquals(7, unit[0].get(key));
            admitted.set(unit);
            return ticket;
        });
        when(ticket.commit(any(KeyCounter[].class))).thenAnswer(call -> {
            assertSame(admitted.get(), call.getArgument(0));
            assertEquals(7, admitted.get()[0].get(key));
            return true;
        });

        var states = DynamicPatternCpuStateManager.INSTANCE;
        states.ensureExternalJob(jobId, new Object(), () -> null);
        try {
            var prepared = provider.eco$prepareExactFastPath(context, count);
            assertNotNull(prepared);
            assertEquals(count, prepared.craftCount());
            verify(ticket, never()).commit(any());
            assertTrue(prepared.dispatch().getAsBoolean());
            verify(ticket).commit(same(admitted.get()));
            verify(assembly, never()).pushPattern(any(), any());
        } finally {
            states.clearExternalJob(jobId);
        }
    }

    @Test
    void atomicWholeBatchDoesNotCommitLesserCountsAndFlagsUncertainAcceptance() {
        var target = mock(OmniversalBigIntegerTarget.class);
        var ticket = mock(AlloyFurnaceBigIntegerBatch.class);
        var pattern = pattern();
        var prototype = new KeyCounter[0];
        var request = BigInteger.valueOf(5);
        when(target.admitFastPath(pattern, prototype, 5L)).thenReturn(ticket);
        when(ticket.count()).thenReturn(BigInteger.ONE);
        assertFalse(NeoEcoAlloyFurnaceDispatch.commitWholeBatch(target, pattern, prototype, 5L));
        verify(ticket, never()).commit(any());

        when(ticket.count()).thenReturn(request);
        var failure = new IllegalStateException("uncertain");
        when(ticket.commit(prototype)).thenThrow(failure);
        var nativeFailure = assertThrows(ECOIndeterminateBatchException.class,
                () -> NeoEcoAlloyFurnaceDispatch.commitWholeBatch(target, pattern, prototype, 5L));
        assertSame(failure, nativeFailure.getCause());
    }

    @Test
    void sharedLongScalingLimitsInputsAndDoesNotChangeTheCpuPrototype() {
        var key = AEItemKey.of(Items.IRON_INGOT);
        var inputs = new KeyCounter[]{new KeyCounter()};
        inputs[0].add(key, Long.MAX_VALUE / 2);
        assertEquals(2, AlloyFurnaceBatchScaling.maximumBatchCount(pattern(), inputs, Long.MAX_VALUE));
        var scaled = AlloyFurnaceBatchScaling.scaleInputs(inputs, 2);
        assertEquals(Long.MAX_VALUE - 1, scaled[0].get(key));
        assertEquals(Long.MAX_VALUE / 2, inputs[0].get(key));
        assertNotSame(inputs[0], scaled[0]);
    }

    private static IPatternDetails pattern() {
        var pattern = mock(IPatternDetails.class);
        when(pattern.getInputs()).thenReturn(new IPatternDetails.IInput[0]);
        when(pattern.getOutputs()).thenReturn(new GenericStack[0]);
        return pattern;
    }
}
