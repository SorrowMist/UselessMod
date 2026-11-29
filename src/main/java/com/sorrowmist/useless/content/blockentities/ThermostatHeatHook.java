package com.sorrowmist.useless.content.blockentities;

import com.sorrowmist.useless.UselessMod;
import com.sorrowmist.useless.compat.forge1201.OptionalIntegration;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/** Dispatches server ticks to optional heat integrations without linking an absent mod. */
public final class ThermostatHeatHook {

    @Nullable
    private static volatile HeatDriver mekanismDriver;

    private ThermostatHeatHook() {
    }

    public static void registerMekanismDriver(HeatDriver driver) {
        mekanismDriver = driver;
    }

    public static void tick(ServerLevel level, BlockPos pos, ThermostatBlockEntity thermostat) {
        HeatDriver mekanism = mekanismDriver;
        if (mekanism != null) mekanism.tick(level, pos, thermostat);
        AnvilCraftDriver.tick(level, pos, thermostat);
    }

    private static final class AnvilCraftDriver {
        // Resolve the optional bridge once, on the first enabled server tick after startup.
        @Nullable
        private static HeatDriver driver = OptionalIntegration.call("anvilcraft",
                "com.sorrowmist.useless.compat.anvilcraft.AnvilCraftThermostatCompat",
                "createDriver", HeatDriver.class, null, new Class<?>[0]);

        private static void tick(ServerLevel level, BlockPos pos, ThermostatBlockEntity thermostat) {
            HeatDriver current = driver;
            if (current == null) return;
            try {
                current.tick(level, pos, thermostat);
            } catch (LinkageError | RuntimeException exception) {
                driver = null;
                UselessMod.LOGGER.warn("Disabling AnvilCraft thermostat heat compatibility", exception);
            }
        }
    }

    /** 一次服务端 tick 的热驱动。 */
    @FunctionalInterface
    public interface HeatDriver {
        void tick(ServerLevel level, BlockPos pos, ThermostatBlockEntity thermostat);
    }
}
