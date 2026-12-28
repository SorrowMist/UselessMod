package com.sorrowmist.useless.content.machines.advanced_alloy_furnace.io;

import appeng.api.stacks.AEKey;
import com.sorrowmist.useless.InventoryTestBootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FurnaceOutputPortTest {
    @BeforeAll
    static void initializeMinecraft() {
        InventoryTestBootstrap.initialize();
    }

    @Test
    void mergingIntoExistingOutputSlotNotifiesHandler() {
        RecordingHandler handler = new RecordingHandler(1);
        handler.setStackInSlot(0, new ItemStack(Items.STONE, 10));
        handler.changedSlots.clear();

        FurnaceOutputPort.outputItem(new ItemStack(Items.STONE, 5), rejectingOutput(), handler, 0, 1);

        assertEquals(15, handler.getStackInSlot(0).getCount());
        assertEquals(List.of(0), handler.changedSlots);
    }

    private static FurnaceOutputPort.AeOutput rejectingOutput() {
        return new FurnaceOutputPort.AeOutput() {
            @Override
            public long insertItem(ItemStack stack) {
                return 0L;
            }

            @Override
            public long insertFluid(FluidStack stack) {
                return 0L;
            }

            @Override
            public long insertKey(AEKey key, long amount) {
                return 0L;
            }
        };
    }

    private static final class RecordingHandler extends ItemStackHandler {
        private final List<Integer> changedSlots = new ArrayList<>();

        private RecordingHandler(int size) {
            super(size);
        }

        @Override
        protected void onContentsChanged(int slot) {
            changedSlots.add(slot);
        }
    }
}
