package com.sorrowmist.useless.compat.neoecoae.compact.shadow;

import appeng.api.orientation.BlockOrientation;
import cn.dancingsnow.neoecoae.blocks.entity.ECOMachineInterfaceBlockEntity;
import cn.dancingsnow.neoecoae.blocks.entity.NEBlockEntity;
import cn.dancingsnow.neoecoae.multiblock.calculator.NEClusterCalculator;
import cn.dancingsnow.neoecoae.multiblock.cluster.NECluster;
import cn.dancingsnow.neoecoae.platform.sync.NEManagedBlockEntity;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.factory.BlockUIMenuType.BlockUIHolder;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib.syncdata.rpc.RPCSender;
import com.sorrowmist.useless.compat.neoecoae.compact.CompactMachineClassMap;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/** Attaches ECO's native computation or storage interface without placing another block in the world. */
public final class CompactCommunicationPort<C extends NECluster<C>> {
    private static final String PORT_TAG = "useless_compact_interface";

    private final NEBlockEntity<C, ?> host;
    private final NEClusterCalculator.Factory<C> calculator;
    private final ShadowNodeLink link;
    private Port<C> port;
    private C attachedCluster;
    private CompoundTag persisted;

    public CompactCommunicationPort(NEBlockEntity<C, ?> host, NEClusterCalculator.Factory<C> calculator) {
        this.host = host;
        this.calculator = calculator;
        this.link = new ShadowNodeLink(host);
    }

    public static void registerGridLookup() {
        CompactMachineClassMap.register(Port.class, ECOMachineInterfaceBlockEntity.class);
    }

    public void attach(C cluster, ServerLevel level) {
        if (attachedCluster == cluster) return;
        var target = port();
        cluster.addBlockEntity(target);
        target.updateCluster(cluster);
        if (attachedCluster == null) link.attach(target.getMainNode(), level, host.getMainNode());
        attachedCluster = cluster;
    }

    public void tick() {
        link.tick();
    }

    public @Nullable ModularUI createUI(BlockUIHolder holder) {
        if (!holder.player.level().isClientSide && attachedCluster == null) return null;
        return port().createUI(holder);
    }

    public void setFuzzyPlanningFilter(RPCSender sender, int slot, ItemStack stack) {
        if (attachedCluster != null) port.setFuzzyPlanningFilter(sender, slot, stack);
    }

    public void load(CompoundTag tag) {
        if (!tag.contains(PORT_TAG, Tag.TAG_COMPOUND)) return;
        var data = tag.getCompound(PORT_TAG);
        if (port == null) persisted = data.copy();
        else port.loadManagedPersistentData(data);
    }

    public void save(CompoundTag tag) {
        if (port != null) {
            var data = new CompoundTag();
            port.saveManagedPersistentData(data, false);
            tag.put(PORT_TAG, data);
        } else if (persisted != null) {
            tag.put(PORT_TAG, persisted.copy());
        }
    }

    public void dispose() {
        if (port != null) {
            persisted = new CompoundTag();
            port.saveManagedPersistentData(persisted, false);
            port.updateCluster(null);
            link.detach();
            port = null;
        }
        attachedCluster = null;
    }

    private Port<C> port() {
        if (port == null) {
            port = new Port<>(host, calculator);
            if (persisted != null) {
                port.loadManagedPersistentData(persisted);
                persisted = null;
            }
        }
        port.setLevel(host.getLevel());
        return port;
    }

    private static final class Port<C extends NECluster<C>> extends ECOMachineInterfaceBlockEntity<C> {
        private final NEBlockEntity<C, ?> host;

        private Port(NEBlockEntity<C, ?> host, NEClusterCalculator.Factory<C> calculator) {
            super(host.getType(), host.getBlockPos(), host.getBlockState(), calculator);
            this.host = host;
            getMainNode().setFlags();
            getMainNode().setInWorldNode(false);
        }

        @Override
        public void rpcToServer(String method, Object... args) {
            if ("setFuzzyPlanningFilter".equals(method) && host instanceof NEManagedBlockEntity managed) {
                managed.rpcToServer(method, args);
            }
        }

        @Override
        public void onReady() {}

        @Override
        public void updateMultiBlock(net.minecraft.core.BlockPos changedPos) {}

        @Override
        public void rebuildMultiblock() {}

        @Override
        public void updateState(boolean updateExposed) {}

        @Override
        public void setChanged() {
            if (host != null) host.setChanged();
        }

        @Override
        public void markForUpdate() {}

        @Override
        public Set<Direction> getGridConnectableSides(BlockOrientation orientation) {
            return Set.of();
        }
    }
}
