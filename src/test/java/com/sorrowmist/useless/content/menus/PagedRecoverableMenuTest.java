package com.sorrowmist.useless.content.menus;

import com.sorrowmist.useless.InventoryTestBootstrap;
import com.sorrowmist.useless.content.blockentities.RecoverableItemStackHandler;
import com.sorrowmist.useless.content.recipe.MoldMatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PagedRecoverableMenuTest {
    @Test
    void partialQuickMoveRefreshesMoldCountsWithoutRemovingOtherMolds() {
        InventoryTestBootstrap.initialize();
        var player = mock(Player.class);
        when(player.level()).thenReturn(mock(Level.class));
        var inventory = new Inventory(player);
        for (int slot = 0; slot < 36; slot++) inventory.setItem(slot, new ItemStack(Items.END_STONE, 64));
        inventory.getItem(0).shrink(1);
        var changes = new AtomicInteger();
        var handler = new RecoverableItemStackHandler(90, 90, () -> 90, stack -> true, changes::incrementAndGet);
        handler.setStackInSlot(3, new ItemStack(Items.END_STONE, 2));
        handler.setStackInSlot(67, new ItemStack(Items.IRON_BLOCK));
        var menu = new PagedRecoverableMenu(null, 1, inventory, handler, BlockPos.ZERO);
        changes.set(0);
        menu.quickMoveStack(player, 3);
        assertEquals(1, handler.getStackInSlot(3).getCount());
        assertEquals(1, changes.get());
        var molds = MoldMatcher.prepare(Map.of(3, handler.getStackInSlot(3), 67, handler.getStackInSlot(67)));
        var stone = Ingredient.of(Items.END_STONE);
        var shared = Ingredient.of(Items.IRON_BLOCK);
        assertTrue(molds.matches(List.of(stone, shared)));
        assertFalse(molds.matches(List.of(stone, stone)));
    }
}
