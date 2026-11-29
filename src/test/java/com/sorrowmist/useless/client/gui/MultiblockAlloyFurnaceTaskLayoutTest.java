package com.sorrowmist.useless.client.gui;

import com.sorrowmist.useless.network.AETaskProgressPacket.TaskProgressData;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MultiblockAlloyFurnaceTaskLayoutTest {
    @Test void longMoldDetailWrapsIntoPageSizedRowsWithoutDroppingAnyLines() {
        var font = mock(Font.class);
        var detail = "Irradiator ×4, Translucent Crafting Table ×12";
        var task = new TaskProgressData("Block", 0, 100, 1, 1,
                "gui.useless_mod.advanced_alloy_furnace.ae_task_status.waiting_missing_mold", detail);
        List<FormattedCharSequence> lines = IntStream.range(0, 13)
                .mapToObj(index -> FormattedCharSequence.forward("wrapped line " + index, Style.EMPTY)).toList();
        when(font.split(argThat(text -> text.getString().endsWith(detail)), eq(140))).thenReturn(lines);

        var pages = MultiblockAlloyFurnaceScreen.layoutTaskPages(List.of(task), font);
        assertEquals(3, pages.size());
        assertTrue(pages.stream().allMatch(page -> page.size() == 1 && page.get(0).task() == task));
        assertEquals(lines, pages.stream().flatMap(List::stream).flatMap(row -> row.statusLines().stream()).toList());
        assertTrue(pages.stream().allMatch(page -> page.stream().mapToInt(row -> row.height()).sum() <= 78));
    }

    @Test void processingTasksKeepTheirThreeRowPagesAndSortOrder() {
        var font = mock(Font.class);
        var tasks = List.of(new TaskProgressData("d", 80, 100, 1, 1), new TaskProgressData("a", 50, 100, 1, 1),
                new TaskProgressData("c", 60, 100, 1, 1), new TaskProgressData("b", 70, 100, 1, 1));
        var pages = MultiblockAlloyFurnaceScreen.layoutTaskPages(tasks, font);
        assertEquals(List.of(3, 1), pages.stream().map(List::size).toList());
        assertEquals(List.of("a", "b", "c", "d"), pages.stream().flatMap(List::stream)
                .map(row -> row.task().productName).toList());
        verifyNoInteractions(font);
    }
}
