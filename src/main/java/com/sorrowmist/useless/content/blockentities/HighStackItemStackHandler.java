package com.sorrowmist.useless.content.blockentities;

import com.mojang.serialization.DataResult;
import com.sorrowmist.useless.init.ModTags;
import com.sorrowmist.useless.world.inventory.ExternalInventorySlotPatcher;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.function.IntConsumer;

/**
 * 支持高堆叠数量的 ItemStackHandler
 * 允许槽位堆叠数量达到 Integer.MAX_VALUE（约21亿）
 */
public class HighStackItemStackHandler extends ItemStackHandler implements ExternalInventorySlotPatcher {
    // NBT常量
    private static final String TAG_ITEMS = "Items";
    private static final String TAG_SLOT = "Slot";
    private static final String TAG_COUNT = "RealCount";
    private static final String TAG_STACK = "Stack";

    // 槽位常量
    private final int moldSlot;
    private final int catalystSlot;
    private final int inputSlotsStart;
    private final int inputSlotsCount;
    private final int patternSlotsStart;
    private final int patternSlotsEnd;

    // 回调接口
    private final IntConsumer onChangedCallback;
    private final IntConsumer onMoldSlotChanged;
    private final IntConsumer onInputOrCatalystChanged;
    private final IntConsumer onPatternSlotChanged;

    /**
     * 创建高堆叠物品处理器
     *
     * @param size                   槽位数量
     * @param moldSlot               模具槽位索引
     * @param catalystSlot           催化剂槽位索引
     * @param inputSlotsStart        输入槽位起始索引
     * @param inputSlotsCount        输入槽位数量
     * @param patternSlotsStart      样板槽位起始索引
     * @param patternSlotsEnd        样板槽位结束索引
     * @param onChangedCallback      数据变化回调
     * @param onMoldSlotChanged      模具槽位变化回调
     * @param onInputOrCatalystChanged 输入或催化剂槽位变化回调
     * @param onPatternSlotChanged   样板槽位变化回调
     */
    public HighStackItemStackHandler(int size, int moldSlot, int catalystSlot,
                                     int inputSlotsStart, int inputSlotsCount,
                                     int patternSlotsStart, int patternSlotsEnd,
                                     IntConsumer onChangedCallback,
                                     IntConsumer onMoldSlotChanged,
                                     IntConsumer onInputOrCatalystChanged,
                                     IntConsumer onPatternSlotChanged) {
        super(size);
        this.moldSlot = moldSlot;
        this.catalystSlot = catalystSlot;
        this.inputSlotsStart = inputSlotsStart;
        this.inputSlotsCount = inputSlotsCount;
        this.patternSlotsStart = patternSlotsStart;
        this.patternSlotsEnd = patternSlotsEnd;
        this.onChangedCallback = onChangedCallback;
        this.onMoldSlotChanged = onMoldSlotChanged;
        this.onInputOrCatalystChanged = onInputOrCatalystChanged;
        this.onPatternSlotChanged = onPatternSlotChanged;
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        // 处理模具重定向
        if (stack.is(ModTags.MOLDS) && slot != moldSlot) {
            ItemStack moldSlotStack = this.getStackInSlot(moldSlot);
            if (moldSlotStack.isEmpty()) {
                return this.insertItem(moldSlot, stack, simulate);
            }
        }

        // 验证槽位和物品有效性
        if (slot < 0 || slot >= this.stacks.size() || !this.isItemValid(slot, stack)) {
            return stack;
        }

        ItemStack existing = this.stacks.get(slot);
        int limit = this.getSlotLimit(slot);

        // 检查是否可以合并
        if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, stack)) {
            return stack;
        }

        // 计算可以插入的数量（不受物品默认maxStackSize限制）
        int currentCount = existing.isEmpty() ? 0 : existing.getCount();
        int canInsert = limit - currentCount;

        if (canInsert <= 0) {
            return stack;
        }

        int toInsert = Math.min(stack.getCount(), canInsert);

        if (!simulate) {
            if (existing.isEmpty()) {
                this.stacks.set(slot, stack.copyWithCount(currentCount + toInsert));
            } else {
                existing.grow(toInsert);
            }
            this.onContentsChanged(slot);
        }

        if (toInsert >= stack.getCount()) {
            return ItemStack.EMPTY;
        }

        return stack.copyWithCount(stack.getCount() - toInsert);
    }

    @Override
    public int getSlotLimit(int slot) {
        return slot == moldSlot ? 1 : Integer.MAX_VALUE;
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return slot == catalystSlot ? stack.is(ModTags.CATALYSTS) : super.isItemValid(slot, stack);
    }

    /**
     * 自定义序列化方法，支持超过99的堆叠数量
     */
    @Override
    public @NotNull CompoundTag serializeNBT(HolderLookup.@NotNull Provider provider) {
        CompoundTag nbt = new CompoundTag();
        ListTag itemsTag = new ListTag();

        for (int i = 0; i < this.stacks.size(); i++) {
            ItemStack stack = this.stacks.get(i);
            if (!stack.isEmpty()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putByte(TAG_SLOT, (byte) i);
                itemTag.put(TAG_STACK, stack.copyWithCount(1).save(provider));
                itemTag.putInt(TAG_COUNT, stack.getCount());

                itemsTag.add(itemTag);
            }
        }

        nbt.put(TAG_ITEMS, itemsTag);
        return nbt;
    }

    /**
     * 自定义反序列化方法，支持超过99的堆叠数量
     */
    @Override
    public void deserializeNBT(HolderLookup.@NotNull Provider provider, CompoundTag nbt) {
        if (!nbt.contains(TAG_ITEMS)) {
            return;
        }

        ListTag itemsTag = nbt.getList(TAG_ITEMS, Tag.TAG_COMPOUND);

        // 清空当前槽位
        Collections.fill(this.stacks, ItemStack.EMPTY);

        for (int i = 0; i < itemsTag.size(); i++) {
            CompoundTag itemTag = itemsTag.getCompound(i);
            int slot = itemTag.getByte(TAG_SLOT) & 255;

            if (slot >= 0 && slot < this.stacks.size()) {
                ItemStack stack = this.deserializeStack(provider, itemTag);
                if (!stack.isEmpty()) {
                    this.stacks.set(slot, stack);
                }
            }
        }

        this.onLoad();
    }

    private ItemStack deserializeStack(HolderLookup.Provider provider, CompoundTag itemTag) {
        ItemStack stack = ItemStack.EMPTY;
        if (itemTag.contains(TAG_STACK)) {
            stack = ItemStack.parseOptional(provider, itemTag.getCompound(TAG_STACK));
        } else if (itemTag.contains("id")) {
            String itemId = itemTag.getString("id");
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemId));
            if (item != Items.AIR) {
                stack = new ItemStack(item);
                if (itemTag.contains("components")) {
                    DataResult<DataComponentPatch> result = DataComponentPatch.CODEC.parse(
                            NbtOps.INSTANCE, itemTag.get("components"));
                    result.ifSuccess(stack::applyComponents);
                }
            }
        }

        if (!stack.isEmpty()) {
            stack.setCount(itemTag.contains(TAG_COUNT) ? itemTag.getInt(TAG_COUNT) : 1);
        }
        return stack;
    }

    /**
     * 以增量方式把单个槽位的当前状态写入已序列化的库存快照。
     * <p>
     * 快照格式与本类的 {@link #serializeNBT(HolderLookup.Provider)} 一致：仅当快照中该槽位的
     * 物品与组件未变化时改写 {@code RealCount}，槽位为空时移除对应条目。条目缺失或物品、组件
     * 不匹配时返回 {@code false}，由调用方回退到完整序列化。
     *
     * @param serialized 已序列化的库存快照，方法内直接修改
     * @param slot       发生变化的槽位索引
     * @param provider   注册表访问器
     * @return {@code true} 表示快照已与当前槽位一致；{@code false} 表示无法增量更新
     */
    @Override
    public boolean patchSerializedSlot(CompoundTag serialized, int slot, HolderLookup.Provider provider) {
        if (slot < 0 || slot >= this.stacks.size()) {
            return false;
        }

        ListTag itemsTag = serialized.getList(TAG_ITEMS, Tag.TAG_COMPOUND);
        int entryIndex = -1;
        for (int i = 0; i < itemsTag.size(); i++) {
            if ((itemsTag.getCompound(i).getByte(TAG_SLOT) & 255) == slot) {
                entryIndex = i;
                break;
            }
        }

        ItemStack stack = this.stacks.get(slot);
        if (stack.isEmpty()) {
            if (entryIndex >= 0) {
                itemsTag.remove(entryIndex);
            }
            return true;
        }

        if (entryIndex < 0) {
            return false;
        }

        CompoundTag entry = itemsTag.getCompound(entryIndex);
        if (!entry.getCompound(TAG_STACK).equals(stack.copyWithCount(1).save(provider))) {
            return false;
        }
        entry.putInt(TAG_COUNT, stack.getCount());
        return true;
    }

    @Override
    protected void onContentsChanged(int slot) {
        if (onChangedCallback != null) {
            onChangedCallback.accept(slot);
        }
        
        if (slot == moldSlot && onMoldSlotChanged != null) {
            onMoldSlotChanged.accept(slot);
        }
        
        boolean isInputSlot = slot >= inputSlotsStart && slot < inputSlotsStart + inputSlotsCount;
        boolean isRecipeAffectingSlot = isInputSlot || slot == moldSlot || slot == catalystSlot;
        if (isRecipeAffectingSlot && onInputOrCatalystChanged != null) {
            onInputOrCatalystChanged.accept(slot);
        }
        
        // 当样板槽位变化时，更新样板列表
        if (slot >= patternSlotsStart && slot <= patternSlotsEnd && onPatternSlotChanged != null) {
            onPatternSlotChanged.accept(slot);
        }
    }
}
