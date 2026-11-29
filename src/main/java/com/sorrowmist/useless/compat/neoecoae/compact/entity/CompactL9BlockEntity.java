package com.sorrowmist.useless.compat.neoecoae.compact.entity;

import com.sorrowmist.useless.utils.RateLimitedLogger;

import appeng.api.networking.IGridNode;
import appeng.api.orientation.BlockOrientation;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.storage.IStorageProvider;
import appeng.util.inv.AppEngInternalInventory;
import cn.dancingsnow.neoecoae.api.ECOTier;
import cn.dancingsnow.neoecoae.blocks.entity.NEBlockEntity;
import cn.dancingsnow.neoecoae.blocks.entity.storage.ECODriveBlockEntity;
import cn.dancingsnow.neoecoae.blocks.entity.storage.ECOStorageSystemBlockEntity;
import cn.dancingsnow.neoecoae.blocks.storage.ECODriveBlock;
import cn.dancingsnow.neoecoae.multiblock.calculator.NEStorageClusterCalculator;
import cn.dancingsnow.neoecoae.multiblock.cluster.NEStorageCluster;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.factory.BlockUIMenuType.BlockUIHolder;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.ui.ModularUI;
import com.sorrowmist.useless.compat.neoecoae.compact.NeoEcoCompactRegistry;
import com.sorrowmist.useless.compat.neoecoae.compact.block.CompactTicker;
import com.sorrowmist.useless.compat.neoecoae.compact.calculator.CompactHost;
import com.sorrowmist.useless.compat.neoecoae.compact.cluster.CompactStorageCluster;
import com.sorrowmist.useless.compat.neoecoae.compact.shadow.CompactCommunicationPort;
import com.sorrowmist.useless.compat.neoecoae.compact.shadow.ShadowStorageDriveBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 无用型紧凑 L9：自带锁定组件和显示驱动器的 ECO 无限存储主机。
 *
 * <p>自己不实现任何存储逻辑：容量、编解码、注入抽取全部来自 ECO 的
 * {@code ECOInfiniteStorageEngine} / {@code ECOInfiniteStorage}。</p>
 *
 * <p><b>成形方式</b>：ECO 的主机基类在构造函数里把 {@code calculator} 硬编码成了多方块计算器
 * （字段 final，无法替换），所以这里不依赖计算器，而是自己接管成形生命周期：
 * {@link #onReady()} 之后由 {@link #formCompactStructure()} 装配宿主与内置成员；
 * 同时停用 {@code updateMultiBlock} / {@code rebuildMultiBlock}，
 * 否则邻居变化时 ECO 的多方块计算器会判定结构不合法并拆除集群。</p>
 */
public class CompactL9BlockEntity extends ECOStorageSystemBlockEntity
        implements CompactHost<NEStorageCluster>, CompactTicker, IGridTickable {

    private static final Logger LOGGER = LoggerFactory.getLogger(CompactL9BlockEntity.class);

    /** 与 ECO 控制器掉落物里使用的同一个 NBT 键。 */
    private static final String DOMAIN_TAG = "neoecoae_infinite_controller_domain";
    private static final String MODE_TAG = "neoecoae_infinite_controller_mode";
    /** ECO 的 INFINITE_COMPONENT_REQUIRED。 */
    private static final int INFINITE_COMPONENTS = 64;
    private static final int DRIVE_COLUMNS = 11;
    private static final int DRIVE_ROWS = 3;
    // Forge ECO 20.5.10 has no protected built-in component hook. Its native state machine
    // and the component slot share this inventory; keep it rather than simulating another copy.
    private static final Field COMPONENTS = componentField();
    /** 自愈检查周期（tick）。 */
    private static final int MAINTAIN_INTERVAL = 20;
    /** 等待网格就绪的最大重试次数。 */
    private static final int ANNOUNCE_MAX_ATTEMPTS = 100;

    private boolean pendingStorageAnnounce = true;
    private int storageAnnounceAttempts;
    private int maintainTicker;
    private long lastCompactTick = Long.MIN_VALUE;

    private final CompactCommunicationPort<NEStorageCluster> communicationPort =
            new CompactCommunicationPort<>(this, NEStorageClusterCalculator::new);
    public CompactL9BlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState, ECOTier.L9);
        // 双保险：世界 ticker 与 AE2 网格 ticker 都会驱动本机逻辑（同一 tick 去重）。
        getMainNode().addService(IGridTickable.class, this);
    }

    // ------------------------------------------------------------- 成形生命周期

    @Override
    public void onReady() {
        super.onReady();
        formCompactStructure();
        onGridConnectableSidesChanged();
    }

    @Override
    public void updateMultiBlock(BlockPos changedPos) {
        // 紧凑方块的结构与邻居无关：ECO 的多方块计算器在这里只会误判并拆掉集群。
        if (cluster == null || cluster.isDestroyed()) {
            formCompactStructure();
        }
    }

    @Override
    public void rebuildMultiblock() {
        if (cluster == null || cluster.isDestroyed()) {
            formCompactStructure();
        }
    }

    private void formCompactStructure() {
        if (!(level instanceof ServerLevel serverLevel) || !getMainNode().isReady()) {
            return;
        }
        if (cluster != null && !cluster.isDestroyed() && formed) {
            return;
        }
        CompactStorageCluster compact = new CompactStorageCluster(worldPosition, worldPosition);
        compact.addBlockEntity(this);
        installCompactComponents(compact, serverLevel);
        linkAll(compact);

        compact.updateFormed(true);
        compact.updateStatus(true);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void linkAll(NEStorageCluster cluster) {
        cluster.getBlockEntities().forEachRemaining(blockEntity -> {
            if (blockEntity instanceof NEBlockEntity ecoEntity) {
                ecoEntity.updateCluster(cluster);
            }
        });
    }

    // ------------------------------------------------------------------ tick

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        super.tick(level, pos, state);
        if (level instanceof ServerLevel serverLevel) {
            compactServerTick(serverLevel);
        }
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(1, 10, false, false);
    }

    /** AE2 网格 ticker 通道：世界 ticker 万一没跑，存储重挂与自愈在这里兜底。 */
    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (level instanceof ServerLevel serverLevel) {
            compactServerTick(serverLevel);
        }
        return TickRateModulation.IDLE;
    }

    /** 两个 tick 来源共用；同一个游戏 tick 只处理一次。 */
    private void compactServerTick(ServerLevel serverLevel) {
        long now = serverLevel.getGameTime();
        if (now == lastCompactTick) {
            return;
        }
        lastCompactTick = now;
        communicationPort.tick();
        // 主机自己的 IStorageProvider 是在节点入网那一刻被 AE2 读取的，那时 formed 还是 false，
        // 无限存储会被跳过；所以入网后必须补一次「重挂存储」。
        if (pendingStorageAnnounce && storageAnnounceAttempts++ < ANNOUNCE_MAX_ATTEMPTS) {
            pendingStorageAnnounce = !requestStorageUpdate();
        }
        if (++maintainTicker >= MAINTAIN_INTERVAL) {
            maintainTicker = 0;
            maintainInfiniteStorage(serverLevel);
        }
    }

    @Override
    public void onMainNodeStateChanged(appeng.api.networking.IGridNodeListener.State reason) {
        super.onMainNodeStateChanged(reason);
        // 换了网格就要重新挂存储，并重新确认无限模式。
        pendingStorageAnnounce = true;
        storageAnnounceAttempts = 0;
        maintainInfiniteStorage(getLevel() instanceof ServerLevel serverLevel ? serverLevel : null);
    }

    private boolean requestStorageUpdate() {
        IGridNode node = getActionableNode();
        if (node == null || node.getGrid() == null) {
            // requestUpdate 内部不做空值判断，网格未就绪时必须等待。
            return false;
        }
        IStorageProvider.requestUpdate(getMainNode());
        return true;
    }

    /**
     * 自愈：只要方块中仍保留内建的 64 个无限组件（取出通道已由 {@link #canExtractInfiniteComponents()} 封禁），
     * 这台方块就<b>定义上</b>是无限存储主机；ECO 的状态机若被外部因素推离
     * {@code formed_infinite}，这里把它拉回来。
     */
    private void maintainInfiniteStorage(ServerLevel level) {
        if (level == null || isInfiniteMode()) {
            return;
        }
        primeInfiniteComponents();
        restoreOrCreateInfiniteDomain(level);
        requestStorageUpdate();
    }

    /**
     * 内建的 64 个无限组件不允许被玩家取出。
     *
     * <p>否则「取出 64 个 → 下一 tick 自动补满」将构成无限复制；
     * 且紧凑 L9 的设计定位是「始终处于无限存储」，不应支持退回普通模式。</p>
     */


    @Override
    public boolean canExtractInfiniteComponents() {
        return false;
    }

    @Override
    public List<ECODriveBlockEntity> getStorageUiDrives() {
        return formed && cluster != null ? cluster.getDrives() : List.of();
    }

    @Override
    public List<ECODriveBlockEntity> getStorageDrivesForIntegration() {
        return List.of();
    }

    @Override
    public Set<Direction> getGridConnectableSides(BlockOrientation orientation) {
        return formed ? EnumSet.allOf(Direction.class) : EnumSet.noneOf(Direction.class);
    }

    @Override
    public int getSelectedBuildLength() {
        return getMaxBuildLength();
    }

    @Override
    public void setSelectedBuildLength(int length) {
        // 紧凑方块没有「建造长度」概念，固定为结构上限。
    }

    /**
     * 内建的 64 个无限组件属于方块本体，不能作为掉落物被复制出去。
     *
     * <p>域本身通过 ECO 原生的 {@code applyInfiniteDomainToControllerDrop} 写进方块物品，
     * 放回来时由 {@code ECOStorageSystemBlock#setPlacedBy} 恢复，所以这里不产生额外掉落是安全的。</p>
     */
    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
    }

    // ------------------------------------------------------------- 集群装配

    @Override
    public void installCompactComponents(NEStorageCluster cluster, ServerLevel level) {
        primeInfiniteComponents();
        installBuiltInDrives(cluster);
        communicationPort.attach(cluster, level);
        restoreOrCreateInfiniteDomain(level);
    }

    private void installBuiltInDrives(NEStorageCluster cluster) {
        var drive = (ECODriveBlock) BuiltInRegistries.BLOCK.get(new ResourceLocation("neoecoae", "eco_drive"));
        var cell = NeoEcoCompactRegistry.neoEcoStack("eco_item_storage_cell_256m");
        var chunk = new ChunkPos(worldPosition);
        for (int row = 0; row < DRIVE_ROWS; row++) {
            for (int column = 0; column < DRIVE_COLUMNS; column++) {
                cluster.addBlockEntity(new ShadowStorageDriveBlockEntity(drive.getBlockEntityType(),
                        chunk.getBlockAt(column, worldPosition.getY(), row), drive.defaultBlockState(), cell.copy()));
            }
        }
    }

    private void primeInfiniteComponents() {
        try {
            var inventory = (AppEngInternalInventory) COMPONENTS.get(this);
            ItemStack current = inventory.getStackInSlot(0);
            if (!current.isEmpty()) return; // Retain the slot from existing Forge worlds.
            ItemStack stack = NeoEcoCompactRegistry.neoEcoStack("eco_infinite_cell_component");
            stack.setCount(INFINITE_COMPONENTS);
            inventory.setItemDirect(0, stack);
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("ECO infinite component inventory is inaccessible", failure);
        }
    }

    private static Field componentField() {
        try {
            Field field = ECOStorageSystemBlockEntity.class.getDeclaredField("infiniteComponentInventory");
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException failure) {
            throw new ExceptionInInitializerError(failure);
        }
    }

    /**
     * Existing controller identities retain their native recovery rules. A new block
     * gets a fresh domain, created durably before the controller enters infinite mode.
     * Coordinates are not an identity: replacing a block must not reopen an old domain.
     */
    private void restoreOrCreateInfiniteDomain(ServerLevel level) {
        if (isInfiniteMode()) return;
        ItemStack carrier = new ItemStack(NeoEcoCompactRegistry.COMPACT_L9_ITEM.get());
        applyInfiniteDomainToControllerDrop(carrier);
        CompoundTag tag = carrier.getOrCreateTag();
        if (!tag.hasUUID(DOMAIN_TAG)) {
            UUID domainId = UUID.randomUUID();
            if (!CompactInfiniteStorageDomains.create(level, domainId)) {
                RateLimitedLogger.warn(LOGGER, "Compact L9 at {} could not create its infinite domain", worldPosition);
                return;
            }
            tag.putUUID(DOMAIN_TAG, domainId);
        }
        tag.putString(MODE_TAG, "formed_infinite");
        restoreInfiniteDomainFromItem(carrier);
    }

    public static @Nullable UUID readDroppedDomain(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.hasUUID(DOMAIN_TAG) ? tag.getUUID(DOMAIN_TAG) : null;
    }

    public @Nullable ModularUI createCommunicationPortUI(BlockUIHolder holder) {
        return communicationPort.createUI(holder);
    }

    @Override
    public void saveAdditional(CompoundTag data) {
        super.saveAdditional(data);
        communicationPort.save(data);
    }

    @Override
    public void loadTag(CompoundTag data) {
        super.loadTag(data);
        communicationPort.load(data);
    }

    @Override
    public void onChunkUnloaded() {
        communicationPort.dispose();
        super.onChunkUnloaded();
    }

    @Override
    public void setRemoved() {
        communicationPort.dispose();
        super.setRemoved();
    }
}
