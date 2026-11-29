# Useless Mod

Tools, wireless logistics, and omniversal alloy furnaces for Minecraft.

## Forge 1.20.1

Requires Java 17, Forge 47.3.10+, and Applied Energistics 2 15.4.8+.
Build with `./gradlew build` (`gradlew.bat build` on Windows). The release checks
also use Python 3.

### Installation and compatibility

Use the same build on the server and client. Back up saves before upgrading
older furnaces that lack maintenance and muffler hatches. Picking up an
Omniversal Furnace Casing unlocks both hatch recipes. The maintenance hatch
requires the Endless Beef Multi-tool in Mallet mode and returns the tool.

Optional dependency ranges are listed in [mods.toml](src/main/resources/META-INF/mods.toml).
The [Forge profile](gradle/forge1201-pack-profile.json) lists integrations not
available on this branch.

- Compact C9/F9/L9: NeoECOAE 20.5.10+, Forge 47.4.10+, and AE2 15.4.10+.
  Use EMI 1.1.24+ if it's installed. Sneak-right-click to open the native panel.
- Tianshu encoding: AE2 Lightning Tech 2.1.3+. The common config option
  `advanced_alloy_furnace.recipe_conversion.ae.enable_ae2lt_recipe_conversion`
  controls recipe conversion, not encoding; it takes effect after restart.
- AnvilCraft: use Forge 1.4.1+pre-release.2 or a compatible 1.4.x version.
  NeoForge-only machines and recipe states are not converted.
- Mekanism: remove excess upgrades before turning off
  `mekanism_upgrade.enable_upgrade_count_modification`. Mekanism clamps counts
  above the native caps on load.

### Pattern repair

Inspect stale omniversal patterns with `/uselessmod patterns repair preview`.
Run `/uselessmod patterns repair` to rebuild them. Existing concrete outputs are
kept when they still match the recipe.

### Resource generation

Generate resources with `./gradlew runData -PmigrationData --console=plain`.
Output is staged in `build/migration-datagen/resources`; review and adopt changes
selectively rather than overwriting published resources.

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
