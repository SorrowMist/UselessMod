package com.sorrowmist.useless.mixin.mek;

import com.sorrowmist.useless.utils.MekUtils;
import mekanism.api.Upgrade;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin to modify Mekanism upgrade limits.
 */
@Mixin(value = Upgrade.class, priority = 2000)
public abstract class UpgradeMixin {
    /**
     * Override on read rather than changing the enum field at construction: Forge loads
     * the world's (or remote server's) config after Mekanism can initialize this enum.
     */
    @Inject(method = "getMax", at = @At("HEAD"), cancellable = true, remap = false)
    private void useless$getMax(CallbackInfoReturnable<Integer> cir) {
        Upgrade self = (Upgrade) (Object) this;
        if (self == Upgrade.SPEED || self == Upgrade.ENERGY) {
            int override = MekUtils.getMaxUpgradeOverride();
            if (override > 0) {
                cir.setReturnValue(override);
            }
        }
    }

    /**
     * NBT loading reads maxStack directly. Let it use the same effective limit as installation.
     */
    @Redirect(
            method = "buildMap",
            at = @At(
                    value = "FIELD",
                    target = "Lmekanism/api/Upgrade;maxStack:I",
                    opcode = Opcodes.GETFIELD
            ),
            remap = false
    )
    private static int useless$nbtLoadMax(Upgrade upgrade) {
        return upgrade.getMax();
    }

}
