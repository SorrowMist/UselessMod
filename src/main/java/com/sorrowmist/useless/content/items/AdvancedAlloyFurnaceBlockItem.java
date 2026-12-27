package com.sorrowmist.useless.content.items;

import com.sorrowmist.useless.core.component.UComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * 高级合金炉方块物品
 * 根据保存的阶级显示不同的名字
 */
public class AdvancedAlloyFurnaceBlockItem extends BlockItem {

    public AdvancedAlloyFurnaceBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (stack.has(UComponents.FURNACE_DATA.get())) {
            tooltip.add(Component.translatable(
                            "tooltip.useless_mod.advanced_alloy_furnace.cleaning")
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
