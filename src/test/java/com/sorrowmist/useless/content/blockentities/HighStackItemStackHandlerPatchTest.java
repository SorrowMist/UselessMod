package com.sorrowmist.useless.content.blockentities;

import com.sorrowmist.useless.InventoryTestBootstrap;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HighStackItemStackHandlerPatchTest {
    private static HolderLookup.Provider registries;

    @BeforeAll
    static void initializeMinecraft() {
        InventoryTestBootstrap.initialize();
        registries = RegistryAccess.EMPTY;
    }

    @Test
    void patchUpdatesRealCountAndRemovesEmptyEntry() {
        HighStackItemStackHandler handler = newHandler();
        handler.setStackInSlot(1, new ItemStack(Items.STONE, 1_000_000));
        CompoundTag snapshot = handler.serializeNBT(registries);

        handler.setStackInSlot(1, new ItemStack(Items.STONE, 999_936));
        assertTrue(handler.patchSerializedSlot(snapshot, 1, registries));
        assertEquals(handler.serializeNBT(registries), snapshot);

        handler.setStackInSlot(1, ItemStack.EMPTY);
        assertTrue(handler.patchSerializedSlot(snapshot, 1, registries));
        assertEquals(handler.serializeNBT(registries), snapshot);
    }

    @Test
    void patchRejectsItemComponentAndMissingEntryChanges() {
        HighStackItemStackHandler handler = newHandler();
        handler.setStackInSlot(1, new ItemStack(Items.STONE, 64));
        CompoundTag snapshot = handler.serializeNBT(registries);

        handler.setStackInSlot(1, new ItemStack(Items.DIRT, 64));
        assertFalse(handler.patchSerializedSlot(snapshot, 1, registries));

        ItemStack renamed = new ItemStack(Items.STONE, 64);
        renamed.set(DataComponents.CUSTOM_NAME, Component.literal("renamed"));
        handler.setStackInSlot(1, renamed);
        assertFalse(handler.patchSerializedSlot(snapshot, 1, registries));

        CompoundTag emptySnapshot = newHandler().serializeNBT(registries);
        assertFalse(handler.patchSerializedSlot(emptySnapshot, 1, registries));
        assertFalse(handler.patchSerializedSlot(snapshot, 99, registries));
    }

    private static HighStackItemStackHandler newHandler() {
        return new HighStackItemStackHandler(4, 3, 2, 0, 1, 1, 1,
                slot -> { }, slot -> { }, null, slot -> { });
    }
}
