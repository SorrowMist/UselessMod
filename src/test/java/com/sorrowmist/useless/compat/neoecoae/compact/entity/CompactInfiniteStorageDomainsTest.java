package com.sorrowmist.useless.compat.neoecoae.compact.entity;

import cn.dancingsnow.neoecoae.storage.infinite.ECOInfiniteStorageDomains;
import cn.dancingsnow.neoecoae.storage.infinite.ECOInfiniteStorageEngine;
import com.sorrowmist.useless.InventoryTestBootstrap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Exercises durable keyed domain creation through Forge ECO's native API. */
class CompactInfiniteStorageDomainsTest {
    @BeforeAll
    static void bootstrap() {
        InventoryTestBootstrap.initialize();
    }

    @Test
    void commitsHealthyNativeDomainAndReleasesIt() {
        assertCreation(true, true);
    }

    @Test
    void rejectsFailedNativeCommitAndReleasesIt() {
        assertCreation(true, false);
    }

    @Test
    void releasesUnhealthyNativeDomainWithoutCommitting() {
        assertCreation(false, false);
    }

    private void assertCreation(boolean healthy, boolean committed) {
        var engine = mock(ECOInfiniteStorageEngine.class, RETURNS_DEEP_STUBS);
        when(engine.isHealthy()).thenReturn(healthy);
        when(engine.commit().successful()).thenReturn(committed);
        clearInvocations(engine);
        var level = mock(ServerLevel.class);
        var server = mock(MinecraftServer.class);
        when(level.getServer()).thenReturn(server);
        UUID id = UUID.randomUUID();
        try (var nativeDomains = mockStatic(ECOInfiniteStorageDomains.class)) {
            nativeDomains.when(() -> ECOInfiniteStorageDomains.acquire(level, id)).thenReturn(engine);
            assertEquals(healthy && committed, CompactInfiniteStorageDomains.create(level, id));
            nativeDomains.verify(() -> ECOInfiniteStorageDomains.acquire(level, id));
            nativeDomains.verify(() -> ECOInfiniteStorageDomains.release(server, id));
            verify(engine, times(healthy ? 1 : 0)).commit();
        }
    }
}
