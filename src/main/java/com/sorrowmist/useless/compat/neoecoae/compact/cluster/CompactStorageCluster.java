package com.sorrowmist.useless.compat.neoecoae.compact.cluster;

import cn.dancingsnow.neoecoae.multiblock.cluster.NEStorageCluster;
import net.minecraft.core.BlockPos;

/** Single-block ECO domain with a native communication port and display-only built-in cells. */
public class CompactStorageCluster extends NEStorageCluster {

    public CompactStorageCluster(BlockPos boundMin, BlockPos boundMax) {
        super(boundMin, boundMax);
    }
}
