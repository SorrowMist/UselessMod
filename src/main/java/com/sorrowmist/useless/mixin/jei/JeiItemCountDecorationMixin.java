package com.sorrowmist.useless.mixin.jei;

import com.sorrowmist.useless.compat.jei.ItemStackCountRenderer;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** JEI 15.75 decorates custom renderers too. Only replace its vanilla count pass on slots with custom counts. */
@Pseudo
@Mixin(targets = "mezz.jei.common.ingredients.DecoratingIngredientRenderer", remap = false)
public abstract class JeiItemCountDecorationMixin {
    @Shadow @Final private IIngredientRenderer<?> delegate;

    @Inject(method = "renderDecoration", at = @At("HEAD"), cancellable = true, require = 0)
    private void useless$keepCustomCount(
            GuiGraphics graphics,
            @Coerce Object decorator,
            Object ingredient,
            int x,
            int y,
            @Coerce Object context,
            CallbackInfo callback
    ) {
        if (!(delegate instanceof ItemStackCountRenderer renderer)
                || !(ingredient instanceof ItemStack stack)
                || stack.getCount() <= 1
                || !decorator.getClass().getName().equals("mezz.jei.library.render.ItemStackDecorator")) {
            return;
        }

        // An empty label hides the vanilla count while keeping durability and Forge decorators.
        var font = renderer.getFontRenderer(Minecraft.getInstance(), stack);
        graphics.renderItemDecorations(font, stack, x, y, "");
        callback.cancel();
    }
}
