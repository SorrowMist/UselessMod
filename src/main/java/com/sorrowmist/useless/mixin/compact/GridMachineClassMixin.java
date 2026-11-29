package com.sorrowmist.useless.mixin.compact;

import appeng.api.networking.IGridNode;
import com.google.common.collect.SetMultimap;
import com.sorrowmist.useless.compat.neoecoae.compact.CompactMachineClassMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Indexes only Forge ECO's virtual pattern endpoints by their native class. */
@Mixin(targets = "appeng.me.Grid", remap = false)
public abstract class GridMachineClassMixin {

    @Redirect(
            method = "add",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/google/common/collect/SetMultimap;put(Ljava/lang/Object;Ljava/lang/Object;)Z",
                    remap = false))
    private boolean uselessMod$indexByPresentedClass(SetMultimap<Class<?>, IGridNode> machines,
                                                     Object ownerClass,
                                                     Object node) {
        return machines.put(CompactMachineClassMap.presentedClass((Class<?>) ownerClass), (IGridNode) node);
    }

    @Redirect(
            method = "remove",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/google/common/collect/SetMultimap;remove(Ljava/lang/Object;Ljava/lang/Object;)Z",
                    remap = false))
    private boolean uselessMod$removeByPresentedClass(SetMultimap<Class<?>, IGridNode> machines,
                                                     Object ownerClass,
                                                     Object node) {
        Class<?> owner = (Class<?>) ownerClass;
        return machines.remove(CompactMachineClassMap.presentedClass((Class<?>) ownerClass), node);
    }
}
