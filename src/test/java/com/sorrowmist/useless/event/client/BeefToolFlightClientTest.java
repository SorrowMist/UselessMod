package com.sorrowmist.useless.event.client;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.sorrowmist.useless.InventoryTestBootstrap;
import com.sorrowmist.useless.core.config.ConfigManager;
import com.sorrowmist.useless.data.BeefToolLayout;
import com.sorrowmist.useless.data.BeefToolModuleRegistry;
import com.sorrowmist.useless.utils.UselessItemUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.fml.ModList;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.nio.file.Path;
import java.util.List;

import static com.sorrowmist.useless.data.BeefToolModuleRegistry.BEEF_AUTO_CLICK;
import static com.sorrowmist.useless.data.BeefToolModuleRegistry.BEEF_CANCEL_FLIGHT_INERTIA;
import static com.sorrowmist.useless.data.BeefToolModuleRegistry.BEEF_INVULNERABILITY;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BeefToolFlightClientTest {
    @BeforeAll static void bootstrap() throws ClassNotFoundException {
        InventoryTestBootstrap.initialize();
        try (var mods = mockStatic(ModList.class)) {
            var modList = mock(ModList.class);
            mods.when(ModList::get).thenReturn(modList);
            Class.forName(ConfigManager.class.getName());
        }
    }

    enum Flight {
        STAFF, EARLY_TICK, NONLOCAL, CREATIVE, SPECTATOR, GROUNDED, NO_FLY_ABILITY,
        FORWARD, STRAFING, NO_STAFF, CLIENT_DISABLED, SERVER_FLIGHT_DISABLED, VERTICAL_ONLY
    }

    @ParameterizedTest
    @EnumSource(Flight.class)
    void onlyIdleStaffFlightDampsHorizontalVelocity(Flight flight) {
        var minecraft = mock(Minecraft.class);
        var player = mock(LocalPlayer.class);
        minecraft.player = flight == Flight.NONLOCAL ? mock(LocalPlayer.class) : player;
        var abilities = new Abilities();
        abilities.mayfly = flight != Flight.NO_FLY_ABILITY;
        abilities.flying = flight != Flight.GROUNDED;
        when(player.getAbilities()).thenReturn(abilities);
        when(player.isCreative()).thenReturn(flight == Flight.CREATIVE);
        when(player.isSpectator()).thenReturn(flight == Flight.SPECTATOR);
        Vec3 initialVelocity = flight == Flight.VERTICAL_ONLY ? new Vec3(0.0, 3.0, 0.0) : new Vec3(8.0, 3.0, -4.0);
        when(player.getDeltaMovement()).thenCallRealMethod();
        doCallRealMethod().when(player).setDeltaMovement(any(Vec3.class));
        doCallRealMethod().when(player).setDeltaMovement(anyDouble(), anyDouble(), anyDouble());
        player.setDeltaMovement(initialVelocity);
        player.xxa = flight == Flight.STRAFING ? 1.0F : 0.0F;
        player.zza = flight == Flight.FORWARD ? -1.0F : 0.0F;

        try (var mc = mockStatic(Minecraft.class);
             var config = mockStatic(ConfigManager.class);
             var tools = mockStatic(UselessItemUtils.class)) {
            mc.when(Minecraft::getInstance).thenReturn(minecraft);
            config.when(ConfigManager::isBeefFlightInertiaCancellationEnabled).thenReturn(flight != Flight.CLIENT_DISABLED);
            config.when(ConfigManager::shouldEnableFlightEffect).thenReturn(flight != Flight.SERVER_FLIGHT_DISABLED);
            tools.when(() -> UselessItemUtils.hasTargetToolInInventory(player)).thenReturn(flight != Flight.NO_STAFF);

            var phase = flight == Flight.EARLY_TICK ? Phase.START : Phase.END;
            BeefToolFlightClient.onPlayerTick(new PlayerTickEvent(phase, player));
        }

        if (flight == Flight.STAFF) {
            assertEquals(new Vec3(4.0, 3.0, -2.0), player.getDeltaMovement());
        } else {
            assertSame(initialVelocity, player.getDeltaMovement());
        }
    }

    @Test
    void clientInertiaSettingDefaultsOnAndPersistsAfterReload(@TempDir Path directory) {
        var spec = ConfigManager.CLIENT_SPEC;
        assertFalse(spec.isLoaded());
        Path path = directory.resolve("useless_mod-client.toml");
        try (var config = CommentedFileConfig.builder(path).sync().build()) {
            config.load();
            spec.correct(config);
            spec.setConfig(config);
            assertTrue(ConfigManager.isBeefFlightInertiaCancellationEnabled());

            ConfigManager.setBeefFlightInertiaCancellationEnabled(false);
            assertFalse(ConfigManager.isBeefFlightInertiaCancellationEnabled());
        } finally {
            spec.setConfig(null);
        }
        try (var config = CommentedFileConfig.builder(path).sync().build()) {
            config.load();
            spec.setConfig(config);
            assertFalse(ConfigManager.isBeefFlightInertiaCancellationEnabled());
        } finally {
            spec.setConfig(null);
        }
    }

    @Test
    void oldWheelLayoutGetsTheNewButtonWithoutChangingItsCustomOrder() throws Exception {
        try (var mods = mockStatic(ModList.class)) {
            var modList = mock(ModList.class);
            mods.when(ModList::get).thenReturn(modList);
            assertTrue(BeefToolModuleRegistry.defaultLayout().containsModule(BEEF_CANCEL_FLIGHT_INERTIA));
            var group = new BeefToolLayout.Group("My Utilities", List.of(BEEF_INVULNERABILITY, BEEF_AUTO_CLICK));
            var page = new BeefToolLayout.Page("Custom", List.of(group));
            var stored = new BeefToolLayout(0, List.of(page), List.of()).toNbt();
            var layout = BeefToolLayout.fromNbt(stored);
            var target = new ItemStack(Items.STICK);

            BeefToolModuleRegistry.addMissingAvailableModules(layout, target);
            BeefToolModuleRegistry.addMissingAvailableModules(layout, target);

            var loadedGroup = layout.pages().get(0).groups().get(0);
            assertEquals("My Utilities", loadedGroup.name());
            assertEquals(List.of(BEEF_INVULNERABILITY, BEEF_AUTO_CLICK, BEEF_CANCEL_FLIGHT_INERTIA), loadedGroup.modules());
        }
    }
}
