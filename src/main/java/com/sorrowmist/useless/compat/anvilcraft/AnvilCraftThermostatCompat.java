package com.sorrowmist.useless.compat.anvilcraft;

import com.sorrowmist.useless.content.blockentities.ThermostatBlockEntity;
import com.sorrowmist.useless.content.blockentities.ThermostatHeatHook;
import com.sorrowmist.useless.content.blocks.TemperatureRegulatorBlock;
import dev.dubhe.anvilcraft.api.chargecollector.HeatedBlockRecorder;
import dev.dubhe.anvilcraft.api.heatable.HeatableBlockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.IdentityHashMap;
import java.util.Map;

/** Adapts AnvilCraft Forge's in-world heated block variants, not the NeoForge producer API. */
public final class AnvilCraftThermostatCompat {
    private static final String MOD_ID = "anvilcraft";
    private static final int REDHOT = 2;
    private static final int INCANDESCENT = 4;

    private final Map<Block, Variant> variants = new IdentityHashMap<>();

    private AnvilCraftThermostatCompat() {
        registerFamily(Blocks.NETHERITE_BLOCK, "netherite");
        registerFamily(block("tungsten_block"), "tungsten");
    }

    // Invoked via OptionalIntegration after AnvilCraft and its blocks have loaded.
    public static ThermostatHeatHook.HeatDriver createDriver() {
        return new AnvilCraftThermostatCompat()::heat;
    }

    private void heat(ServerLevel level, BlockPos pos, ThermostatBlockEntity thermostat) {
        // NORMAL (500 K) is the unchanged variant; HEATED starts at 1000 K.
        int tier = (int) Math.max(0L, Math.min(INCANDESCENT,
                thermostat.getTemperature() / TemperatureRegulatorBlock.LIGHT_START_KELVIN - 1L));
        if (tier == 0) return;

        BlockPos above = pos.above();
        if (level.isOutsideBuildHeight(above) || !level.isLoaded(above)) return;
        var state = level.getBlockState(above);
        if (state.isAir() || state.hasBlockEntity()) return;

        Block target;
        Variant variant = variants.get(state.getBlock());
        if (variant != null) {
            if (variant.tier() >= tier) return;
            // Active heliostats rewrite any state transition of these families. Yield to them
            // instead of trying the same transition each tick and causing a block-update loop.
            if (HeatedBlockRecorder.getInstance(level).requireLightLevel(above, 2)) return;
            target = variant.family()[tier];
        } else {
            // The native fountain uses this registry for contact heating. Other registered
            // blocks support this one red-hot transition, not the built-in metal families' tiers.
            if (tier < REDHOT) return;
            target = HeatableBlockManager.getHotBlock(state.getBlock());
        }
        if (target == null || target == state.getBlock()) return;
        var heated = target.defaultBlockState();
        if (!heated.hasBlockEntity()) level.setBlockAndUpdate(above, heated);
    }

    private void registerFamily(Block cold, String material) {
        // These are the five native blocks in each metal family used by AnvilCraft's light
        // recorder and thermoelectric cooling. Forge 1.20.1 has no overheated variant.
        Block[] family = {
                cold,
                block("heated_" + material + "_block"),
                block("redhot_" + material + "_block"),
                block("glowing_" + material + "_block"),
                block("incandescent_" + material + "_block")
        };
        for (int tier = 0; tier < family.length; tier++) {
            variants.put(family[tier], new Variant(family, tier));
        }
    }

    private static Block block(String path) {
        var id = new ResourceLocation(MOD_ID, path);
        return BuiltInRegistries.BLOCK.getOptional(id)
                .orElseThrow(() -> new IllegalStateException("Missing AnvilCraft heat block " + id));
    }

    private record Variant(Block[] family, int tier) {
    }
}
