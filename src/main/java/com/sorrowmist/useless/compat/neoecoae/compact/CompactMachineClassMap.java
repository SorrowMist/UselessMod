package com.sorrowmist.useless.compat.neoecoae.compact;

import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Forge ECO 20.5.10 still looks for its exact bus and interface classes in the pattern preview
 * and fuzzy planning paths. Alias only those virtual owners; host discovery uses NEMachineLookup.
 * The AE2 mixin must remain loadable even when NeoECOAE is absent.
 */
public final class CompactMachineClassMap {

    private static final Map<Class<?>, Class<?>> PRESENTED = new ConcurrentHashMap<>();

    private CompactMachineClassMap() {}

    /** 注册「子类在网格里应该以哪个父类的身份出现」。 */
    public static void register(Class<?> compactClass, Class<?> presentedClass) {
        PRESENTED.put(compactClass, presentedClass);
    }

    /**
     * @param ownerClass {@code node.getOwner().getClass()}
     * @return 该宿主在 AE2 机器索引里应该使用的 key（非紧凑方块原样返回）
     */
    public static Class<?> presentedClass(@Nullable Class<?> ownerClass) {
        if (ownerClass == null || PRESENTED.isEmpty()) {
            return ownerClass;
        }
        Class<?> presented = PRESENTED.get(ownerClass);
        return presented == null ? ownerClass : presented;
    }
}
