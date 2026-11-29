package com.sorrowmist.useless.compat.ars;

import com.hollingsworth.arsnouveau.common.entity.WildenChimera;
import com.sorrowmist.useless.InventoryTestBootstrap;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ArsChimeraForceKillTest {
    @BeforeAll static void bootstrap() { InventoryTestBootstrap.initialize(); }

    @Test
    void forceKillReleasesAllForgeChimeraDeathGates() throws ReflectiveOperationException {
        var chimera = mock(WildenChimera.class);
        var data = new SynchedEntityData(chimera);
        data.define(WildenChimera.PHASE, 1);
        data.define(WildenChimera.PHASE_SWAPPING, true);
        data.define(WildenChimera.DEFENSIVE_MODE, true);
        chimera.swapTicks = 27;
        // Ars 4.12.7 accesses this field directly; a mock has not run Entity's constructor.
        var entityData = Entity.class.getDeclaredField("entityData");
        entityData.setAccessible(true);
        entityData.set(chimera, data);
        when(chimera.getPhase()).thenCallRealMethod();
        when(chimera.getHealth()).thenReturn(0.0F);
        when(chimera.isDeadOrDying()).thenCallRealMethod();
        doCallRealMethod().when(chimera).setPhase(anyInt());
        doCallRealMethod().when(chimera).setPhaseSwapping(anyBoolean());
        doCallRealMethod().when(chimera).setDefensiveMode(anyBoolean());
        assertFalse(chimera.isDeadOrDying(), "Health zero is not yet a real death in an early phase");

        try (var forge = mockStatic(ModList.class)) {
            var mods = mock(ModList.class);
            when(mods.isLoaded(ArsCreatureTimeCompatLoader.MOD_ID)).thenReturn(true);
            forge.when(ModList::get).thenReturn(mods);
            ArsCreatureTimeCompatLoader.prepareForForceKill(chimera);
        }

        assertEquals(3, data.get(WildenChimera.PHASE).intValue());
        assertFalse(data.get(WildenChimera.PHASE_SWAPPING));
        assertFalse(data.get(WildenChimera.DEFENSIVE_MODE));
        assertEquals(0, chimera.swapTicks);
        assertTrue(chimera.isDeadOrDying(), "Native death can now proceed at zero health");
    }

    @Test
    void absentArsDoesNotResolveTheImplementationOrItsModClasses() throws Exception {
        Class<?> bridgeLoader = ArsCreatureTimeCompatLoader.class;
        String loaderName = bridgeLoader.getName();
        String implementationName = bridgeLoader.getPackageName() + ".ArsCreatureTimeCompat";
        URL[] classes = {bridgeLoader.getProtectionDomain().getCodeSource().getLocation()};
        try (var forge = mockStatic(ModList.class);
             var isolated = new URLClassLoader(classes, bridgeLoader.getClassLoader()) {
                 @Override protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                     if (name.equals(implementationName) || name.startsWith("com.hollingsworth.arsnouveau.")) {
                         throw new AssertionError("Resolved optional class without Ars Nouveau: " + name);
                     }
                     if (name.equals(loaderName)) {
                         Class<?> loaded = findLoadedClass(name);
                         if (loaded == null) loaded = findClass(name);
                         if (resolve) resolveClass(loaded);
                         return loaded;
                     }
                     return super.loadClass(name, resolve);
                 }
             }) {
            var mods = mock(ModList.class);
            forge.when(ModList::get).thenReturn(mods);
            var other = mock(LivingEntity.class);
            isolated.loadClass(loaderName).getMethod("prepareForForceKill", LivingEntity.class).invoke(null, other);
            verifyNoInteractions(other);
        }
    }
}
