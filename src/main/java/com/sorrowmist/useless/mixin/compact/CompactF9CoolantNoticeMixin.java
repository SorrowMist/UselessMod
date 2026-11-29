package com.sorrowmist.useless.mixin.compact;

import com.sorrowmist.useless.compat.neoecoae.compact.entity.CompactF9BlockEntity;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Forge ECO's notice method is package-private, not the NeoForge overridable hook. */
@Pseudo
@Mixin(targets = "cn.dancingsnow.neoecoae.blocks.entity.crafting.ECOCraftingSystemBlockEntity", remap = false)
public abstract class CompactF9CoolantNoticeMixin {
    @Inject(method = "getVirtualCraftingBlockedNotice", at = @At("HEAD"), cancellable = true)
    private void useless$noticeBufferShortage(CallbackInfoReturnable<Component> callback) {
        if ((Object) this instanceof CompactF9BlockEntity host && host.isFullVirtualCraftingMode()
                && !host.hasBufferedVirtualCraftingCoolant()) {
            callback.setReturnValue(Component.translatable("gui.neoecoae.crafting.virtual_blocked.coolant"));
        }
    }
}
