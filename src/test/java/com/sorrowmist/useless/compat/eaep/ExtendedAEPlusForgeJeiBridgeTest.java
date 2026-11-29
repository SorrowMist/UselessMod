package com.sorrowmist.useless.compat.eaep;

import com.extendedae_plus.util.uploadPattern.RecipeTypeNameConfig;
import com.sorrowmist.useless.InventoryTestBootstrap;
import net.minecraftforge.fml.ModList;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExtendedAEPlusForgeJeiBridgeTest {
    @BeforeAll static void bootstrap() { InventoryTestBootstrap.initialize(); }

    @Test
    void actualForgeSearchApiStoresAndConsumesTheFurnacePreset() {
        ModList mods = mock(ModList.class);
        when(mods.isLoaded("extendedae_plus")).thenReturn(true);
        try (var modList = mockStatic(ModList.class)) {
            modList.when(ModList::get).thenReturn(mods);
            try {
                assertTrue(ExtendedAEPlusJeiCompat.presetAlloyFurnaceSearchKey());
                assertEquals("Omni Alloy Furnace", RecipeTypeNameConfig.consumeLastProviderSearchKey());
                assertNull(RecipeTypeNameConfig.consumeLastProviderSearchKey());
                when(mods.isLoaded("extendedae_plus")).thenReturn(false);
                assertFalse(ExtendedAEPlusJeiCompat.presetAlloyFurnaceSearchKey());
                assertNull(RecipeTypeNameConfig.consumeLastProviderSearchKey());
            } finally {
                RecipeTypeNameConfig.consumeLastProviderSearchKey();
            }
        }
    }

    @Test
    void absentModNeverLinksTheNativeApiAndAMissingApiDoesNotBreakTransfers() throws Exception {
        ModList mods = mock(ModList.class);
        try (var modList = mockStatic(ModList.class)) {
            modList.when(ModList::get).thenReturn(mods);
            String bridge = ExtendedAEPlusJeiCompat.class.getName();
            var nativeLookups = new AtomicInteger();
            ClassLoader isolated = new ClassLoader(getClass().getClassLoader()) {
                @Override
                protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                    if (name.startsWith("com.extendedae_plus.")) {
                        nativeLookups.incrementAndGet();
                        throw new ClassNotFoundException(name);
                    }
                    if (name.startsWith(bridge)) {
                        Class<?> loaded = findLoadedClass(name);
                        if (loaded != null) return loaded;
                        try (var input = getParent().getResourceAsStream(name.replace('.', '/') + ".class")) {
                            if (input == null) throw new ClassNotFoundException(name);
                            byte[] bytes = input.readAllBytes();
                            return defineClass(name, bytes, 0, bytes.length);
                        } catch (IOException failure) {
                            throw new ClassNotFoundException(name, failure);
                        }
                    }
                    return super.loadClass(name, resolve);
                }
            };
            var preset = isolated.loadClass(bridge).getMethod("presetAlloyFurnaceSearchKey");
            assertEquals(false, preset.invoke(null));
            assertEquals(0, nativeLookups.get(), "Absent EAEP must not be resolved at all");

            when(mods.isLoaded("extendedae_plus")).thenReturn(true);
            assertEquals(false, preset.invoke(null));
            assertTrue(nativeLookups.get() > 0, "The optional API is lazy-loaded after the mod gate");
        }
    }
}
