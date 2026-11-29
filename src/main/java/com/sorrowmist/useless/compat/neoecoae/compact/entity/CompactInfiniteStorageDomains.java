package com.sorrowmist.useless.compat.neoecoae.compact.entity;

import cn.dancingsnow.neoecoae.storage.infinite.ECOInfiniteStorageDomains;
import net.minecraft.server.level.ServerLevel;

import java.util.UUID;

/** Creates a new keyed domain before permitting the controller to advertise it. */
final class CompactInfiniteStorageDomains {

    private CompactInfiniteStorageDomains() {
    }

    static boolean create(ServerLevel level, UUID domainId) {
        var engine = ECOInfiniteStorageDomains.acquire(level, domainId);
        try {
            return engine.isHealthy() && engine.commit().successful();
        } finally {
            ECOInfiniteStorageDomains.release(level.getServer(), domainId);
        }
    }
}
