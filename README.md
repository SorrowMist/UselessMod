# Useless Mod

A Minecraft mod featuring various utilities and enhancements.

## Forge 1.20.1

Version `20.2.5.3` targets Minecraft 1.20.1, Forge 47.3.10+ (compiled against 47.4.10), Java 17,
AE2 15.4.8+, Mekanism 10.4.15+ (compiled against 10.4.16.80),
Mekanism Extras 1.5.0+ and the Create 2 Mekanism: Sky Edition 2 integration profile.
Build with `./gradlew build` (Windows: `gradlew.bat build`); Python 3 is used by
release-bytecode and outline regression checks. Dependencies resolve from public Maven repositories.
The `portBridgeTest` suite also runs as part of `check` and is not shipped in the mod jar.

The EMI/JEMI bridge preserves custom AE keys and long quantities when filling native
processing patterns, including Applied Mekanistics chemicals. Native JEI types and
current quantities are retained for chemical tooltips and ghost dragging.

Stored omniversal patterns are no longer rewritten on login. Run
`/uselessmod patterns repair preview` to inspect stale patterns without changing
slots or refreshing providers, then `/uselessmod patterns repair` to rebuild them.
Repair keeps the original concrete outputs, including Hostile Neural Networks
predictions, when they still match the recipe. The mold hub counts individual items
across stacks without consuming them; JEI and the core show repeated mold counts.

The alloy furnace recipe catalog follows recipe sync and reloads rather than
dimension changes. AE2 Lightning Tech 2.1.3+ supports encoding on the Tianshu
terminal's dedicated omniversal page. Successful auto-upload bypasses provider
selection; a failed upload leaves the encoded pattern available. The common
`advanced_alloy_furnace.recipe_conversion.ae.enable_ae2lt_recipe_conversion` setting
controls conversion of AE2 Lightning Tech recipes independently of encoding.
Changes to the conversion switch take effect after restart.

The Endless Beef tool's client-side `beef_tool.cancel_flight_inertia` setting
is also on its mode wheel. Mekanism's server-side
`mekanism_upgrade.enable_upgrade_count_modification` setting restores the native
speed/energy caps when off without disabling the configured speed multiplier.
Remove upgrades above the native caps before turning it off; Mekanism clamps
counts during loading.

Right-click the Creator Doll with an empty hand to make it bounce.

The compact machines use the native NeoECOAE panels and are optional. If NeoECOAE
is installed, use `20.5.10` or a compatible 20.x version with Forge `47.4.10+`
and AE2 `15.4.10+`. NeoECOAE's recipe plugin requires EMI `1.1.24+` when used
with EMI. Sneak-right-click a compact C9/F9/L9 to open its native machine
interface. Compact F9 refreshes its pattern list after slot changes, reports
finite capacity without enough coolant, and uses native batch dispatch. Its
shared 128,000 mB coolant tank preserves existing fluid NBT.
Compact L9 reports the built-in infinite storage without exposing extractable
cells. Creative-mode breaking still preserves machine data through the loot path.

Forge, Minecraft and AE2 are required. Every compiled mod integration declares a
minimum and compatible version range in `src/main/resources/META-INF/mods.toml`;
these integrations remain optional, so an absent integration does not prevent startup.
Runtime minima and compile pins are separate: for example, Mekanism accepts
`10.4.15+` while this build compiles against `10.4.16.80`. Botany Pots is accepted
from `13.0.0`; Mekanism Extras starts at `1.5.0` and uses its plural
`registries`/`genregistries` API for the Naquadah reactor adapter. Ore Generator
samples accept Forge's `ores` and `raw_materials` item tags, plus the equivalent
`c:` datapack tags.

Optional integrations without a Forge implementation are excluded explicitly in
`gradle/forge1201-pack-profile.json`; this is not a universal backport of every
NeoForge integration. Extended Crafting compiles against official 6.0.10; the
pack's unofficial tier-5/11x11 extension is supported through its native recipe
contract and registry lookup without bundling or replacing the pack's jar.
Missing optional adapter classes are skipped quietly at debug level. Bad recipe
rows are isolated; structural adapter failures disable only the affected operation
and are reported at login with an issue link. Occultism ritual recipes, spirit eggs
and the ritual-satchel tool bridge are now included for the audited native release.

The AnvilCraft integration uses the AnvilCraft Forge build
`1.4.1+pre-release.2` or a compatible 1.4.x version. It converts supported static
anvil processing, cauldron, smithing, jewel and classic multiblock recipes.
An enabled temperature regulator heats compatible blocks directly above it to
native Forge tiers. NeoForge-only machines and recipes with world, entity or
fluid states that have no Forge equivalent are not converted.

### Upgrading and resource generation

Back up saves before upgrading: existing multiblocks need maintenance and muffler
parts. Both sides must use the same build (`17-migration-3` network protocol).

Picking up an Omniversal Furnace Casing unlocks the maintenance and muffler hatch
recipes, including in worlds that enable `doLimitedCrafting`. The maintenance
hatch takes the Endless Beef Multi-tool in Mallet mode and returns the tool.

Productive Bees supports static centrifuge recipes only. Extra Delight uses an
**unofficial Forge port**. Data Energistics and integrations without a compatible
Forge release or native machine remain excluded. Runtime dependencies are selected
by the modpack, not bundled or installed by this mod.

Generate resources with `./gradlew runData -PmigrationData --console=plain`.
Output is staged in `build/migration-datagen/resources`; review and adopt changes
selectively rather than overwriting published resources.

## Features

- Endless Beaf Tool with multiple modes and functionalities
- Enhanced Mekanism upgrades and integrations
- Thermal mod integrations and enhancements
- Various utilities and tools

## Wiki

- [KubeJS 万象合金炉配方指南](wiki/KUBEJS_ALLOY_FURNACE_GUIDE_CN.md)
- [KubeJS Advanced Alloy Furnace Recipe Guide](wiki/KUBEJS_ALLOY_FURNACE_GUIDE.md)
- [万象合金炉 BigInteger 发配 API 使用指南](wiki/ALLOY_FURNACE_BIGINT_API_ZH_CN.md)
- [Multiblock Alloy Furnace BigInteger Dispatch API Guide](wiki/ALLOY_FURNACE_BIGINT_API.md)

## License

The original Useless Mod code is licensed under the MIT License. Third-party
adaptations remain under their respective licenses described below.

### Third-party Code

This mod includes code from several open-source projects under their respective licenses:

- **Mekanism** - Copyright (c) 2017-2025 Aidan C. Brady
- **Mekanism Upgrades: Reborn** - Copyright (c) Y_Xiao233
- **PersonalSpace** - Portions of the configurable boundary, road, and
  center-marker generation model are adapted from
  [GT New Horizons/PersonalSpace](https://github.com/GTNewHorizons/PersonalSpace),
  licensed under the GNU LGPL v3.0. The Useless Mod interface, persistence,
  networking, and platform-specific extensions are original code. See the
  scoped notices in the affected generator/configuration files and
  `LICENSES/PersonalSpace-LGPL-3.0.txt`.

## Contributing

Contributions are welcome! Please feel free to submit pull requests or open issues.
