package com.sorrowmist.useless.compat.eaep;

import com.extendedae_plus.util.uploadPattern.RecipeTypeNameConfig;
import net.minecraftforge.fml.ModList;

/** Client-side search bridge for the published ExtendedAE-Plus Forge 1.20.1 API. */
public final class ExtendedAEPlusJeiCompat {
    public static final String ALLOY_FURNACE_SEARCH_KEY = "Omni Alloy Furnace";

    private ExtendedAEPlusJeiCompat() {
    }

    /** Call only for a committed, valid alloy-furnace JEI transfer, before AE2 encodes its slots. */
    public static boolean presetAlloyFurnaceSearchKey() {
        if (!ModList.get().isLoaded("extendedae_plus")) {
            return false;
        }
        try {
            SearchApi.preset();
            return true;
        } catch (LinkageError unavailable) {
            // An incompatible optional integration must not break the AE2 transfer.
            return false;
        }
    }

    private static final class SearchApi {
        static void preset() {
            // Both Forge 1.6.3 and 1.6.4 expose this API. They already use RecipeTypeNameConfig,
            // unlike NeoForge 1.6.3. This applies aliases and EAEP consumes the preset on upload.
            RecipeTypeNameConfig.setLastProcessingName(ALLOY_FURNACE_SEARCH_KEY);
        }
    }
}
