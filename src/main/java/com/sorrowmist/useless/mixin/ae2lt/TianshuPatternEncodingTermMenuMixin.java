package com.sorrowmist.useless.mixin.ae2lt;

import com.moakiee.ae2lt.menu.TianshuPatternEncodingTermMenu;
import com.sorrowmist.useless.core.config.ConfigManager;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Useless Mod auto-upload for patterns authored on AE2LT's dedicated Omniversal page. */
@Pseudo
@Mixin(targets = "com.moakiee.ae2lt.menu.TianshuPatternEncodingTermMenu", remap = false)
public class TianshuPatternEncodingTermMenuMixin {
    @Redirect(method = "encodeOmniversalPatternServer(Z)V", at = @At(value = "FIELD",
            target = "Lcom/moakiee/ae2lt/menu/TianshuPatternEncodingTermMenu;triggeredUploadAck:I",
            opcode = Opcodes.PUTFIELD), remap = false)
    private void uselessMod$uploadBeforeAcknowledging(TianshuPatternEncodingTermMenu menu, int nextAck) {
        // This field write is reached only after a valid new pattern is in the result slot and
        // recorded for upload. Use the native route so its checks, undo and blank charge stay intact.
        if (ConfigManager.isOmniversalPatternAutoUploadEnabled()) {
            menu.uploadEncodedPattern();
            if (menu.uploadState == 1) { // AE2LT's synchronized success state; the slot is empty.
                return; // Do not trigger a second upload or open provider selection for this result.
            }
        }
        // Disabled or failed: retain AE2LT's normal handling of the encoded result.
        menu.triggeredUploadAck = nextAck;
    }
}
