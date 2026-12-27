package com.sorrowmist.useless.world.inventory;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/**
 * 允许物品栏实现以增量方式更新已序列化的库存快照。
 * <p>
 * 完整序列化会遍历全部槽位；当一次变化只涉及单个槽位时，实现可仅改写该槽位对应的记录，
 * 避免重复序列化未变化的槽位。实现必须保证增量结果与完整序列化一致，否则应返回
 * {@code false} 交由调用方完整保存。
 */
public interface ExternalInventorySlotPatcher {

    /**
     * 将单个槽位的当前状态写入已序列化的库存快照。
     *
     * @param serialized 由该物品栏 {@code serializeNBT} 产生的快照，方法内直接修改
     * @param slot       发生变化的槽位索引
     * @param registries 注册表访问器
     * @return {@code true} 表示快照已与当前槽位一致；{@code false} 表示无法增量更新
     */
    boolean patchSerializedSlot(CompoundTag serialized, int slot, HolderLookup.Provider registries);
}
