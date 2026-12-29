# 更新日志

本文件记录 UselessMod 的全部版本变更，格式参考 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)，
每个条目附英文对照，分类固定为「新增 / 变更 / 修复 / 性能」四类。

## [Unreleased]

## [2.5.0.2]

### Added / 新增
- 万象合金炉新增 Roost Ultimate 鸡舍生产配方兼容：资源鸡作为可重复使用的模具，每次消耗一份符合配方要求的饲料，保留基础产物数量与数据组件，并新增配方转换开关；能耗按配方要求的最低饲料阶级计费，T1 饲料为 2000 FE，每升一阶翻倍，生产周期沿用原鸡舍配方时间。（by [@nekomiya-saku](https://github.com/nekomiya-saku) in [4326c6d6](https://github.com/SorrowMist/UselessMod/commit/4326c6d6)、[04597b54](https://github.com/SorrowMist/UselessMod/commit/04597b54)）
  - Added Roost Ultimate roost production recipe compatibility to the Omniversal Alloy Furnace. Resource chickens act as reusable molds, one matching feed item is consumed per operation, base output counts and data components are preserved, and a recipe conversion toggle is included. Energy cost is charged according to the lowest feed tier required by the recipe, starting at 2,000 FE for tier 1 and doubling per tier, and the production cycle follows the original roost recipe's duration.
- 新增万象合金炉的数据清除配方：在工作台中将万象合金炉无序合成，可清除机器数据并还原为出厂状态；内部物品、流体、能量与阶级升级会一并清除（[#69](https://github.com/SorrowMist/UselessMod/issues/69)）。（by [@C-H716](https://github.com/C-H716) in [05dfadf6](https://github.com/SorrowMist/UselessMod/commit/05dfadf6)）
  - Added a data-clearing recipe for the Omniversal Alloy Furnace: combine one furnace shapelessly in a crafting table to clear its data and restore it to factory state; stored items, fluids, energy and tier upgrades are removed ([#69](https://github.com/SorrowMist/UselessMod/issues/69)).

### Fixed / 修复
- 修复 AE2 Lightning Tech 与 NeoECOAE 在降频时快速派发任务可能卡单的问题：按降频后的可用容量接收整批任务，避免派发数量被重复降频。（by [@Yang120231](https://github.com/Yang120231) in [9c6bd33d](https://github.com/SorrowMist/UselessMod/commit/9c6bd33d)）
  - Fixed rapid dispatch jobs getting stuck in AE2 Lightning Tech and NeoECOAE when throttling was active. They now accept the full batch according to the throttled available capacity, avoiding a second reduction of the dispatch amount.
- 修复万象合金炉从输出槽大量取物时服务端明显卡顿的问题（[#68](https://github.com/SorrowMist/UselessMod/issues/68)）。（by [@C-H716](https://github.com/C-H716) in [2e896416](https://github.com/SorrowMist/UselessMod/commit/2e896416)）
  - Fixed severe server lag when extracting large amounts of items from the Omniversal Alloy Furnace output slots ([#68](https://github.com/SorrowMist/UselessMod/issues/68)).
- 修复万象合金炉将产物合并进已有输出槽后，界面与自动输出未及时刷新的问题（[#68](https://github.com/SorrowMist/UselessMod/issues/68)）。（by [@C-H716](https://github.com/C-H716) in [18a299d4](https://github.com/SorrowMist/UselessMod/commit/18a299d4)）
  - Fixed the Omniversal Alloy Furnace not refreshing its UI and auto-output promptly after produced items merged into an existing output slot ([#68](https://github.com/SorrowMist/UselessMod/issues/68)).
- 修复空万象合金炉掉落时仍保留能量数据、导致同类机器无法堆叠合并的问题（[#69](https://github.com/SorrowMist/UselessMod/issues/69)）。（by [@C-H716](https://github.com/C-H716) in [05dfadf6](https://github.com/SorrowMist/UselessMod/commit/05dfadf6)）
  - Fixed empty Omniversal Alloy Furnaces still dropping with stored energy data, which prevented identical machines from stacking ([#69](https://github.com/SorrowMist/UselessMod/issues/69)).
- 修复造化垂青之杖配方仍要求抢夺附魔的问题：下层现在只需附有精准采集的下界合金斧。（by [@C-H716](https://github.com/C-H716) in [cd67a8c2](https://github.com/SorrowMist/UselessMod/commit/cd67a8c2)）
  - Fixed the Creation Staff recipe still requiring Looting; the bottom slot now only needs a Netherite Axe enchanted with Silk Touch.

## [2.5.0.1]

### Changed / 变更
- 多台多方块万象合金炉现在可以共用同一个万象模具集散中心及其中的模具库存。（by [@C-H716](https://github.com/C-H716) in [5f713a2f](https://github.com/SorrowMist/UselessMod/commit/5f713a2f)）
  - Multiple multiblock Omniversal Alloy Furnaces can now share one Omniversal Mold Hub and its mold inventory.

## [2.5.0]

### Added / 新增
- 新增万象合金炉熵变转化：JEI 显示所需材料与操作步骤；将材料存入 ME 箱子的存储单元后，手持熵变机械臂潜行右键，可将 ME 箱子原地转化为目标方块。（by [@C-H716](https://github.com/C-H716) in [edcfc1a9](https://github.com/SorrowMist/UselessMod/commit/edcfc1a9)、[c4225ea0](https://github.com/SorrowMist/UselessMod/commit/c4225ea0)、[4f01c59f](https://github.com/SorrowMist/UselessMod/commit/4f01c59f)、[8e420659](https://github.com/SorrowMist/UselessMod/commit/8e420659)、[a24118e8](https://github.com/SorrowMist/UselessMod/commit/a24118e8)）
  - Added Entropy Transmutation for the Omniversal Alloy Furnace. JEI shows the required items and steps; store them in an ME chest's storage cell, then sneak-right-click the chest with an Entropy Manipulator to transmute it into the target block.
- 万象合金炉多方块新增维护仓、自动维护仓和消声仓。维护仓可通过校准小游戏恢复维护度，自动维护仓可保持满维护度；维护度会随运行和合成降低，低于阈值后加工减速，耗尽后停机。（by [@C-H716](https://github.com/C-H716) in [299497f5](https://github.com/SorrowMist/UselessMod/commit/299497f5)、[96922f29](https://github.com/SorrowMist/UselessMod/commit/96922f29)、[882fd348](https://github.com/SorrowMist/UselessMod/commit/882fd348)、[24febcb1](https://github.com/SorrowMist/UselessMod/commit/24febcb1)、[51f38377](https://github.com/SorrowMist/UselessMod/commit/51f38377)、[ee7714f0](https://github.com/SorrowMist/UselessMod/commit/ee7714f0)、[a72a830e](https://github.com/SorrowMist/UselessMod/commit/a72a830e)、[cecce7af](https://github.com/SorrowMist/UselessMod/commit/cecce7af)）
  - Added Maintenance, Auto-Maintenance, and Muffler Hatches to the Omniversal Alloy Furnace multiblock. The Maintenance Hatch restores maintenance through a calibration minigame, while the Auto-Maintenance Hatch keeps it full. Maintenance decreases during operation and crafting, slowing processing below the threshold and stopping the furnace when depleted.
- 消声仓会在合金炉运行时积累可由漏斗或管道抽取的灰烬；炉体界面与 Jade 会显示排烟和灰烬状态，并可配置灰烬满时停机、线圈抑制产灰及灰烬负面效果。（by [@C-H716](https://github.com/C-H716) in [0b3377f1](https://github.com/SorrowMist/UselessMod/commit/0b3377f1)、[e8b68038](https://github.com/SorrowMist/UselessMod/commit/e8b68038)、[a750e40b](https://github.com/SorrowMist/UselessMod/commit/a750e40b)、[02ffe7aa](https://github.com/SorrowMist/UselessMod/commit/02ffe7aa)、[a2aea77c](https://github.com/SorrowMist/UselessMod/commit/a2aea77c)、[9cbe4543](https://github.com/SorrowMist/UselessMod/commit/9cbe4543)、[589c7f42](https://github.com/SorrowMist/UselessMod/commit/589c7f42)、[1ca95683](https://github.com/SorrowMist/UselessMod/commit/1ca95683)、[ecbf2bfc](https://github.com/SorrowMist/UselessMod/commit/ecbf2bfc)）
  - The Muffler Hatch accumulates ash while the furnace runs, which can be extracted by hoppers or pipes. The furnace UI and Jade show exhaust and ash status; full-ash shutdown, coil ash suppression, and ash effects are configurable.

### Changed / 变更
- 调整一至九阶无用锭配方的材料与逐阶递进关系，并为一至四阶世界交互配方增加对应的万象合金炉等级限制。（by [@C-H716](https://github.com/C-H716) in [5bcff084](https://github.com/SorrowMist/UselessMod/commit/5bcff084)、[9dbfaab7](https://github.com/SorrowMist/UselessMod/commit/9dbfaab7)）
  - Revised the materials and tier progression for Useless Ingots I–IX, and added corresponding Omniversal Alloy Furnace tier requirements to world-interaction recipes for Tiers I–IV.
- JEI 现在会合并显示世界交互配方中的重复材料槽位。（by [@C-H716](https://github.com/C-H716) in [a00c38d9](https://github.com/SorrowMist/UselessMod/commit/a00c38d9)）
  - JEI now groups repeated ingredient slots in world-interaction recipes.
- 多方块万象合金炉核心的工作台配方已移除，现改由高级合金炉配方制造。（by [@C-H716](https://github.com/C-H716) in [d91e1688](https://github.com/SorrowMist/UselessMod/commit/d91e1688)）
  - Removed the workbench recipe for the Multiblock Omniversal Alloy Furnace Core; it is now crafted with an Advanced Alloy Furnace recipe.

### Fixed / 修复
- 修复从万象模具集散中心快速移出部分模具后，模具计数未刷新的问题。（by [@Yang120231](https://github.com/Yang120231) in [e3bb0727](https://github.com/SorrowMist/UselessMod/commit/e3bb0727)）
  - Fixed mold counts not refreshing after quick-moving some molds out of the Omniversal Mold Hub.

## [2.4.6.12]

### Added / 新增
- 新增 AE2 Lightning Tech 时间轮 CPU 对高级合金炉和 ME 样板装配器的批量快速派单支持，并支持动态产物登记、存档和认领。
  - Added batch fast-path dispatch from AE2 Lightning Tech time-wheel CPUs to Advanced Alloy Furnaces and ME Pattern Assemblers, with dynamic output tracking, persistence, and claiming.

### Changed / 变更
- AE2 Lightning Tech 研究笔记配方现在兼容 Pigmee addon 使用的 `pigmeecraft:research_note`，并保留对注册为 `ae2lt:research_note` 的旧版本的兼容。
  - The AE2 Lightning Tech research-note recipe now supports the Pigmee addon's `pigmeecraft:research_note` and remains compatible with older versions that register it as `ae2lt:research_note`.

### Performance / 性能
- 优化高级合金炉 AE 批次派单，复用首批计算的精确输入统计，减少重复遍历；活跃任务追加批次时按实际倍率累计处理，并在等待或重试期间保留已检查的分批边界。
  - Optimized Advanced Alloy Furnace AE batch dispatch by reusing exact input totals from the first batch and reducing repeated scans. Appended batches now accumulate according to the actual multiplier while preserving checked batch boundaries during waits and retries.

## [2.4.6.11]

### Added / 新增
- 天枢终端现已支持编码万象样板；成功自动上传后不再打开供应器选择界面。
  - Tianshu terminals can now encode Omniversal Patterns and skip the provider selection screen after a successful automatic upload.
- 新增 Mekanism 速度/能量升级数量修改开关，默认开启；关闭后使用 Mekanism 原生上限。
  - Added an enabled-by-default toggle for changing Mekanism speed and energy upgrade limits; disabling it restores Mekanism's defaults.
- 紧凑 C9、F9 和 L9 的物品提示现在会说明潜行右键打开哪个界面。
  - Compact C9, F9, and L9 tooltips now explain which screen opens on sneak-right-click.

### Changed / 变更
- 紧凑主机改用 NeoECOAE 的原生接入接口。NeoECOAE 仍为可选依赖；安装时需使用 [21.3.0](https://github.com/DancingSnow0517/NeoECOAEExtension/releases/tag/21.3.0) 或更新版本。
  - Compact hosts now use native NeoECOAE APIs. NeoECOAE remains optional, but requires [21.3.0](https://github.com/DancingSnow0517/NeoECOAEExtension/releases/tag/21.3.0) or later when installed.

### Fixed / 修复
- 修复紧凑 F9 添加或移除样板后，潜行右键打开的通讯接口仍显示旧样板列表的问题。
  - Fixed the Compact F9 interface opened by sneak-right-click showing stale patterns after additions or removals.
- 修复紧凑 F9 缺少冷却液时仍显示无限容量的问题，以及紧凑 L9 内置组件和空盘未正确计入无限存储的问题。
  - Fixed Compact F9 showing infinite capacity without coolant and Compact L9's built-in components and empty cells not being counted correctly toward infinite storage.
- 紧凑 F9 在常规派单时保留合成订单标识，并支持精确批量快速派单。
  - Compact F9 now preserves crafting job IDs during regular dispatch and supports exact-batch fast-path dispatch.
- 万象样板中的重复模具标记现在会合并显示，并标注数量。
  - Repeated mold markers on Omniversal Patterns are now grouped and display their counts.

### Performance / 性能
- 紧凑 F9 快速派单直接定位持有该样板的总线，不再逐条扫描内部总线。
  - Compact F9 fast-path dispatch now goes directly to the bus that holds the pattern instead of scanning every internal bus.

## [2.4.6.10]

### Added / 新增
- 温度调节器的物品提示现在会说明，手持造化杖，按住 Alt 并右键温度调节器可打开配置界面。
  - The Temperature Regulator item tooltip now explains that holding the Creation Staff and Alt-right-clicking the regulator opens its configuration screen.
- 合金炉配方目录的加载日志新增耗时统计，便于排查加载缓慢的配方来源。
  - Added timing information to the Alloy Furnace recipe catalog log to help identify slow recipe sources.

### Fixed / 修复
- 修复同一连接内切换维度时合金炉配方目录重复构建，导致客户端长时间卡顿的问题（[#61](https://github.com/SorrowMist/UselessMod/issues/61)）。
  - Fixed lengthy client freezes caused by rebuilding the Alloy Furnace recipe catalog when changing dimensions within the same connection ([#61](https://github.com/SorrowMist/UselessMod/issues/61)).
- 修复退出单人世界时客户端清理配方目录影响服务端目录的问题。
  - Fixed clearing the client recipe catalog on leaving a single-player world also affecting the server catalog.
- 修复进入或重连世界时客户端过早构建合金炉配方目录，可能导致配方缺失或重复加载的问题；旧万象样板的模具标签提示会在目录就绪后再尝试解析。
  - Fixed the client building the Alloy Furnace recipe catalog too early when joining or reconnecting, potentially causing missing recipes or repeated loading; the tooltip tries to resolve mold tags on older Omniversal Patterns only after the catalog is ready.
- 修复关闭 AE2 Lightning Tech 配方转换后仍加载该来源配方的问题。
  - Fixed AE2 Lightning Tech recipes still being loaded after their recipe conversion was disabled.

### Performance / 性能
- 优化铁砧工艺浮霜锻造配方转换，降低配方转换耗时。
  - Optimized AnvilCraft Frost Smithing recipe conversion to reduce conversion time.
- 优化合金炉配方目录的加载流程，减少进入世界时的重复构建，缩短兼容模组较多时的等待时间。
  - Optimized Alloy Furnace recipe catalog loading to avoid repeated builds when entering a world, reducing waiting time with many compatible mods.

## [2.4.6.9]

### Added / 新增
- 制作者皮肤玩偶新增空手右键触发的单次弹跳动画。
  - Added a single-bounce animation triggered by right-clicking the Creator Doll with an empty hand.

### Fixed / 修复
- 修复通用机械速度升级增强倍率的默认配置，默认值由 1 调整为 10。
  - Fixed the default Mekanism speed upgrade multiplier configuration, changing its default value from 1 to 10.
- 修复铁砧工艺序列加工中子辐照配方的模具映射：按辐照类型要求对应的砧子辐照器 6 个，并保留普通中子辐照器模具。
  - Fixed mold mapping for AnvilCraft procedural neutron irradiation recipes: they now require six anvilon irradiators matching the irradiation type, while retaining the regular neutron irradiator mold.
- 模具仓现在按物品堆叠数量匹配模具需求；JEI 与多方块控制器会合并显示重复模具及其数量，较长的控制器详情会自动换行。
  - Mold hubs now match mold requirements by stack count. JEI and the multiblock controller group repeated molds and show their required counts, and long controller details now wrap onto multiple lines.
- 铁砧工艺的四维多方块合成、多方块合成与多方块转换现在要求 9 个通透工作台作为模具。
  - AnvilCraft 4D multiblock crafting, multiblock crafting, and multiblock conversion recipes now require nine transparent crafting tables as molds.

## [2.4.6.8]

### Added / 新增
- 温度调节器新增铁砧工艺加热兼容，开启后按设定温度映射热等级，并加热正上方的可加热方块。
  - Added AnvilCraft heating compatibility to the Temperature Regulator. When enabled, its setpoint maps to an AnvilCraft heat tier and heats the heatable block directly above it.

### Fixed / 修复
- 修复皇家钢高温熔炼配方未转换的问题，恢复皇家钢锭和方块固定产物的转换并保留铁砧模具；依赖世界偏好和周围物品触发的皇家偏好奖励不包含在转换配方中。
  - Fixed Royal Steel super-heating recipes being omitted from conversion. Fixed ingot and block outputs are now converted with the anvil mold; the Royal Preference bonus conditioned on world preference and nearby items is not included.

## [2.4.6.7]

### Added / 新增
- 牛排工具新增飞行惯性开关，可从模式轮或客户端设置中切换；默认开启，设置保存在本机并适用于所有世界。
  - Added a flight inertia toggle to the Beef Tool mode wheel and client settings. It is enabled by default, saved on this client, and applies to all worlds.
- 新增铁砧工艺可选配方兼容，支持四维与普通多方块合成、多方块转换、方块和物品压合/粉碎、物品冲压/解包/压入方块、方块涂抹、充能、快速烹饪、流体反应、浮霜与多合一锻造、珠宝加工、质量注入、过筛、压榨及序列加工（含高温熔炼与中子辐照）；概率产物按期望值转换，无法可靠映射的特殊配方保持隔离。普通配方按处理时长以 100 FE/t 为基准计算能耗，碰撞配方按 32、128、256 速度档线性换算为 100、400、800 FE/t。
  - Added optional AnvilCraft recipe compatibility for 4D and regular multiblock crafting/conversion; block and item compression/crushing; item stamping, unpacking and injection; block smearing; charging; fast cooking; fluid reactions; Frost and multiple smithing; jewel crafting; mass injection; sieving; squeezing; and procedural processing, including high-temperature smelting and neutron irradiation. Probabilistic outputs use expected values, and recipes with unsupported semantics remain isolated. Regular recipes use a 100 FE/t baseline scaled by processing time; collision energy scales linearly with speed tiers 32, 128 and 256 to 100, 400 and 800 FE/t.

### Fixed / 修复
- 修复使用造化杖秒杀新生魔艺的荒野奇美拉时，奇美拉可能进入假死状态、无法正常结算死亡的问题。
  - Fixed Ars Nouveau's Wilden Chimera potentially entering a stuck death state instead of completing its death sequence when instantly killed with the Creation Staff.
- 修复 ExtendedAE-Plus 1.6.3 的兼容问题：通过 JEI 传输万象合金炉配方时可正常预设供应器搜索关键字，同时保留对 1.6.4 及更高版本的支持。
  - Fixed compatibility with ExtendedAE-Plus 1.6.3: transferring an Omniversal Alloy Furnace recipe through JEI can now preset the provider search keyword, while retaining support for version 1.6.4 and later.

## [2.4.6.6]

### Changed / 变更
- 万象样板的自动修复不再在进入世界时静默执行，统一由 `/uselessmod patterns repair [preview]` 命令触发；已编码的样板在载入时保持原样，不会被改写。
  - Omniversal pattern repair no longer runs silently when entering the world and is now triggered only by the `/uselessmod patterns repair [preview]` command; encoded patterns stay untouched on load.

### Fixed / 修复
- 修复重新编码后的万象样板主产物被替换为配方目录中静态代表值的问题：敌对神经网络预测产物样板不再从玩家指定的预测产物退化为通用预测产物。修复命令现在优先复用样板原有载荷重编码，保留编码时绑定的具体产物组件，仅在原有载荷无法重编码时才按当前配方的输入输出重建。
  - Fixed re-encoded omniversal patterns having their main output replaced by the recipe directory's static representative value: Hostile Neural Networks prediction patterns no longer degrade from the chosen prediction product to the generic one. The repair command now re-encodes from the pattern's existing payload first, preserving the concrete output components bound at encoding time, and only rebuilds from the current recipe's inputs and outputs when that fails.
- 万象样板的失效判定不再比较输出载荷，只比较输入槽语义（允许整张样板按同一倍数放大）。输出组件带有随重载变化的动态引用的样板不再被误判为失效而重建。
  - Staleness detection for omniversal patterns no longer compares output payloads and now compares only input slot semantics, allowing the whole pattern to be scaled by the same factor. Patterns whose output components carry dynamic references that change across reloads are no longer wrongly flagged as stale and rebuilt.

## [2.4.6.5]

### Fixed / 修复
- 修复更新检查在本地已是最新版本时仍提示更新的问题：本地版本号带 Minecraft 版本前缀（形如 1.21.1-2.4.6.4），与 CurseForge 展示的版本号格式不一致，比较时被误判为旧版本；现统一剥离前缀后再比较。
  - Fixed the update check reporting an update even when the installed version was the latest: the local version carried a Minecraft prefix (such as 1.21.1-2.4.6.4) that did not match the format shown on CurseForge and was compared as older; the prefix is now stripped from both sides before comparing.

## [2.4.6.4]

### Fixed / 修复
- 修复通用机械机器装入速度升级后耗电不增加的问题。速度升级现在按原版规则提高耗电，提高幅度为能量升级的两倍；能量升级则需装满升级槽，节电效果才会达到最大，同样与原版一致。
  - Fixed Mekanism machines not consuming extra energy after speed upgrades were installed. Speed upgrades now raise energy usage per vanilla rules, at twice the increase of energy upgrades; energy upgrades reach their full savings only when the upgrade slots are filled, also matching vanilla.
- 兼容数据能源（Data Energistics）3.4.0：配方重组器与通用样板编码终端可正常使用，请将数据能源更新至 3.4.0 或更高版本。
  - Compatible with Data Energistics 3.4.0: the recipe reassembler and universal pattern encoding terminal work as expected; please update Data Energistics to 3.4.0 or newer.
- 兼容ExtendedAE-Plus1.6.4：样板供应器内的关键字搜索恢复正常，与 JEI 之间的样板传输也重新可用。
  - Compatible with ExtendedAE-Plus 1.6.4: keyword search inside pattern providers works again, and pattern transfer with JEI is restored.

## [2.4.6.3]

### Changed / 变更
- 兼容模组发生异常时，日志仅保留一条摘要，注明涉及的模组与失败原因，不再输出完整报错信息；同一问题只记录一次。
  - When a compatibility mod fails, the log keeps a single summary naming the mod and the cause instead of a full error dump; each problem is recorded only once.

### Fixed / 修复
- 兼容模组版本不匹配时，服务器不再出现无响应或崩溃，仅停用该模组的配方转换；相关配方暂时无法用于万象合成，其余功能不受影响。
  - A mismatched compatibility mod version no longer causes the server to stop responding or crash; only that mod's recipe conversion is disabled, leaving its recipes temporarily unusable for omniversal crafting while other features remain unaffected.
- 进入世界时检查兼容模组版本。版本不匹配时，提示会指明具体模组、说明其配方转换已停用，并附反馈入口，可打开已预填版本信息的 Bug 报告表单；每个服务器会话仅提示一次。
  - Compatibility mod versions are checked when entering a world. On a mismatch, the notice names the mod, states that its recipe conversion is disabled, and includes a feedback link to the Bug report form with version details pre-filled; the notice appears once per server session.
- 转换 Re-Avaritia 工作台配方时，终焉工作台「永恒奇点」等需要多种不同奇点的配方，不再被合并为任意一种奇点即可填满全部输入槽的单一条目。
  - When converting Re-Avaritia table recipes, recipes requiring several distinct singularities — such as the Endgame Table's Eternal Singularity — are no longer merged into a single entry that any one singularity can fill every input slot with.
- `/uselessmod patterns repair` 现可修复仍能读取、但输入槽与当前配方不符的旧万象样板：按当前配方重建并原地写回，无需手动删除后重新编码；原本正确的样板不受影响。
  - `/uselessmod patterns repair` now repairs old omniversal patterns that still load but whose input slots no longer match the current recipe, rebuilding them against the current recipe and writing them back in place without manual deletion and re-encoding; patterns that are already correct are left untouched.
- 从旧存档或外部存储载入的万象样板若已过时，单方块万象炉与多方块 ME 样板总成会在载入后自动重建一次；配方尚未加载完成时，修复保持待处理状态，待加载完成后重试。
  - If omniversal patterns loaded from an old save or external storage are out of date, single-block omniversal furnaces and multiblock ME pattern assemblies rebuild them once automatically after loading; while recipes are not yet loaded, the repair stays pending and is retried afterwards.

## [2.4.6.2]

### Fixed / 修复
- 修复 NeoECOAE 21.2.11 将冷却液输入仓改为 LongFluidTank 后，加载紧凑 F9 时出现 NoSuchFieldError 并导致存档崩溃的问题；保留旧版 ECO 兼容、八台主机共享的 128,000 mB 冷却液池及原有存档数据。
  - Fixed Compact F9 crashing with NoSuchFieldError after NeoECOAE 21.2.11 changed its coolant input hatch to LongFluidTank; preserves older ECO compatibility, the shared 128,000 mB coolant pool, and existing saved fluid data.

## [2.4.6.1]

### Changed / 变更
- 紧凑型 C9、F9、L9 普通右键改为复用对应 ECO 主机的原生界面，潜行右键仍打开影子通讯接口页面
  - Right-clicking the Compact C9/F9/L9 now opens the corresponding native ECO host UI, while sneak-right-click still opens the shadow interface screen.
- 为共用方块坐标的紧凑型 C9/F9 内置硬件补齐九级面板状态，保留镜像布局与动态仪表；面板按九级层级填充状态，并在计算主机上清空显式成员字段，使 ECO 旧版解码器选用原始 L9 图集纹理
  - The built-in hardware of the Compact C9/F9, which shares block coordinates, now reports full level-nine panel state, keeping the mirrored layout and live gauges; the panel fills tier state at level nine and clears the explicit member fields on computation hosts so ECO's legacy decoder selects its original L9 atlas textures.
- 新增可选 Mixin，在 ECO 主机面板状态返回处将紧凑主机的面板改写为九级状态，旧版 ECO 缺少对应方法时自动跳过
  - Added optional Mixins that rewrite the compact hosts' panel state to level nine at the ECO host panel-state return point; they are skipped automatically when an older ECO lacks the target methods.

### Fixed / 修复
- 修复紧凑型 C9、F9、L9 打开后显示 Useless 自绘单方块界面而非 ECO 主机界面，导致硬件层级、镜像布局与动态仪表无法呈现的问题
  - Fixed the Compact C9/F9/L9 opening Useless's self-drawn single-block screen instead of the ECO host UI, which prevented the hardware tiers, mirrored layout and live gauges from showing.

## [2.4.6]

### Added / 新增
- 新增 `/uselessmod patterns repair [preview]` 命令，扫描 AE 网格上已通电的单方块万象炉与多方块 ME 样板总成，按当前配方目录重新匹配并重编码其中失效的万象样板，就地写回原槽位
  - Added the `/uselessmod patterns repair [preview]` command, which rescans powered single-block omniversal furnaces and multiblock ME pattern assemblies on the AE grid, re-matches and re-encodes their invalid omniversal patterns against the current recipe directory, and writes them back in place.
- 万象合金炉未成型时以红色线框高亮世界中最低的错误方块，并补齐缺少样板总成或模具仓时的校验盲区
  - The Omniversal Alloy Furnace now highlights the lowest mismatched block in the world with a persistent red wireframe while unformed, and validation gaps for missing pattern assemblies or die chambers are covered.

### Fixed / 修复
- 二维度多联边框不再只铺在起始列与起始行、挤在 x-/z- 一角呈 L 形，改为四条边各铺一格、在交界处合成一条两格宽的边框带
  - The 2D multi-connection border no longer bunches into an L shape at the x-/z- corner with only the starting row and column filled; each of the four sides now lays one cell, forming a two-cell-wide band at the junctions.
- 星辉魔法升级至 2.0.2.40，修复上游 jar 内部版本号恒为 2.0.1 导致前置约束校验失败、模组无法加载的问题
  - Upgraded Astral Sorcery to 2.0.2.40, fixing a load failure where the upstream jar's internal version was always 2.0.1 and failed the dependency version check.
- 适配数据能源 3.4.0 的 API 变更，并将其声明为可选依赖、锁定下限 3.4.0
  - Adapted to the Data Energistics 3.4.0 API changes, and declared it an optional dependency with a 3.4.0 lower bound.

### Performance / 性能
- 配方缓存键在构造时预先算好哈希，查缓存不再重复遍历三张输入 map
  - Recipe cache keys precompute their hash at construction, so cache lookups no longer re-traverse the three input maps.
- 构建配方缓存键时按需分配 map 并省去整份复制，同时直接取 AEItemKey/AEFluidKey 而不再经 GenericStack 中转
  - Building a recipe cache key now allocates maps on demand and skips the full copy, taking AEItemKey/AEFluidKey directly instead of routing through GenericStack.
- 合金炉输入未变时跳过重复的配方搜索，加工中的配方切换检查同样受此节流
  - The Alloy Furnace skips repeated recipe searches while its inputs are unchanged, and the in-progress recipe switch check is throttled the same way.
- 合金炉等待状态下不再逐 tick 同步 AE 任务进度，改为状态变化时立即同步、不变时每 20 tick 补发一次
  - The Alloy Furnace no longer syncs AE task progress every tick while waiting; it syncs immediately on state change and re-sends every 20 ticks otherwise.
- 合金炉自动 IO 空转时扫描间隔按 1、2、4、8、16 tick 逐级退避，封顶 20 tick，本机内容变化或切换设置时立即恢复逐 tick 扫描
  - Idle Alloy Furnace auto-IO now backs off its scan interval as 1, 2, 4, 8 and 16 ticks, capped at 20; scanning returns to every tick immediately when the local contents change or a setting is toggled.

## [2.4.5.13]

### Changed / 变更
- 重做紧凑型 ECO 单方块交互，接入单方块计算器，并为 C9/F9/L9 补齐任务持久化、样板预览、流体恢复与总览界面
  - Reworked the Compact ECO single-block interaction, wiring in the single-block calculators and adding task persistence, pattern preview, fluid restoration and an overview screen for the C9/F9/L9 compact machines.

### Fixed / 修复
- 建筑手杖的放置与破坏现在遵守 FTB Chunks 的区块保护，未安装该模组或桥接不可用时行为不变
  - The Construction Wand now respects FTB Chunks claims when placing and breaking blocks; behaviour is unchanged when the mod is absent or the bridge is unavailable.
- 合金炉配方在 JEI 中的槽位数量文本不再溢出槽位，数量经缩写后右对齐绘制
  - Alloy furnace recipe slot counts in JEI no longer overflow the slot; the count is abbreviated and right-aligned.
- 星辉魔法祭坛配方适配器不再引用已被移除的 `CountIngredient`，修复服务端 tick 崩溃；同时声明对星辉魔法 2.0.1.26 及以上的可选依赖
  - The Astral Sorcery altar recipe adapter no longer references the removed `CountIngredient`, fixing a server tick crash; an optional dependency on Astral Sorcery 2.0.1.26 or newer is now declared.

## [2.4.5.12]

### Fixed / 修复
- 造化杖挖掘苍穹核心时，容器内容物不再重复掉落
  - Fixed container contents dropping twice when the Creation Staff mines a Firmament Conversion Core.
- 造化杖挖掘集成动力线缆时，线缆不再整块消失（[#42](https://github.com/SorrowMist/UselessMod/issues/42)）。同步修复部分挖掘问题
  - Fixed Integrated Dynamics cables vanishing entirely when mined with the Creation Staff ([#42](https://github.com/SorrowMist/UselessMod/issues/42)). Also fixed several related mining issues.
- 强制挖掘不再误拆已按部件拆除的组合体
  - Fixed forced mining destroying the remaining parts of a multiblock that was already dismantled part by part.
- 战利品大爆发不再错误放大装备、工具与容器
  - Fixed Loot Burst incorrectly multiplying equipment, tools and containers.
- 样板总成槽位超过 128 时，打开样板管理终端不再掉线（[#43](https://github.com/SorrowMist/UselessMod/issues/43)）
  - Fixed a disconnect when opening the pattern access terminal with more than 128 pattern slots ([#43](https://github.com/SorrowMist/UselessMod/issues/43)).
- 无线终端的万象样板现在可以自动上传
  - Omniversal patterns from wireless terminals now upload automatically.
- 合成样板现在会正确扣除能量
  - Crafting patterns now consume energy correctly.

## [2.4.5.11]

### Changed / 变更
- 智能翻倍改写样板前先经 ECO 公开 API 判断，仅在同步确认作用域内且任务与材料向量匹配时原样保留确认计划；未安装 ECO 或旧版缺少该 API 时保持原有流程，且不新增或调整 `CraftingService` 的 Mixin
  - Smart doubling now consults the ECO public API first and preserves the confirmed plan verbatim only within the synchronous confirmation scope when the task and material vectors match; the original flow is kept when ECO is absent or an older version lacks the API, and no `CraftingService` Mixin is added or changed.
- 紧凑型 F9 的输入与输出改为八台合计的 128 B 共享流体池，各主机通过自己的影子仓引用，并保存与恢复影子主机持久状态以覆盖区块卸载与重新装配，旧存档的输入/输出流体标签继续读取
  - The Compact F9 input and output now use a shared 128 B fluid pool for all eight machines, referenced by each host's own shadow chamber; shadow host persistent state is saved and restored across chunk unload and reassembly, and legacy input/output fluid tags are still read.
- 紧凑型 F9 的聚合总线登记到 F9 集群以获得正确的样板域归属，管理库存读取真实样板槽，终端改用各底层总线自己的终端视图并固定单次会话的槽位布局
  - The Compact F9 aggregate bus is now registered to the F9 cluster for correct pattern domain membership; management inventory reads the real pattern slots, and the terminal uses each underlying bus's own terminal view with a fixed slot layout per session.

### Fixed / 修复
- 修复 ECO 确认的循环合成计划提交到 Useless 机器时，智能翻倍重建 `CraftingPlan` 导致确认阶段绑定的依赖顺序、启动种子与执行诊断脱离提交计划，任务退回旧执行路径并一直等待无法取得的输入的问题
  - Fixed ECO-confirmed cyclic crafting plans losing the dependency order, launch seed, and execution diagnostics bound during confirmation when smart doubling rebuilt the `CraftingPlan` on submission to Useless machines, which fell back to the legacy execution path and waited indefinitely for unobtainable inputs.
- 修复紧凑型 F9 等价于八台却只有第一台集群带输入/输出仓、且两个仓都沿用单台 16 B 容量导致冷却不足的问题
  - Fixed the Compact F9 cooling being insufficient because only the first cluster had input/output chambers and both used a single-machine 16 B capacity despite being equivalent to eight machines.
- 修复紧凑型 F9 的管理入口不能正确看到本机样板的问题（内部影子总线没有节点、原聚合总线没有集群归属）
  - Fixed the Compact F9 management entry not seeing local patterns correctly, since the internal shadow bus has no nodes and the original aggregate bus had no cluster membership.

## [2.4.5.10]

### Changed / 变更
- 生物捕捉写入刷怪蛋的 NBT 改为按附魔模式区分：精准模式保留完整身份 NBT（自定义名、装备、战利品表等），时运模式只写生物类型，同类生物的蛋 NBT 完全一致、必定可堆叠
  - Spawn egg NBT from creature capture is now mode-dependent: precise mode keeps the full identity NBT (custom name, equipment, loot table, etc.), while fortune mode writes only the entity type, so eggs of the same creature always share identical NBT and stack reliably.

## [2.4.5.9]

### Added / 新增
- 无线物流过滤器新增黑名单模式，白名单只搬运命中项，黑名单则跳过命中项
  - Added a blacklist mode to the Wireless Logistics filter: whitelist moves only matches, blacklist skips them.
- 无线物流的过滤条件可改用其它材料的存量控制，并按输出端与输入端分别测量
  - Wireless Logistics filter conditions can now be driven by the stock of another material, measured separately on the source and destination side.
- 生物捕捉写进刷怪蛋时保留目标完整 NBT，并可按配置精确丢弃指定键与数据附件命名空间
  - Creature capture now preserves the target's full NBT in the spawn egg, with configurable stripping of specific keys and attachment namespaces.
- 生物加速新增新生魔艺的德格米、探宝蟹与旋风精灵支持
  - Added Ars Nouveau Drygmy, Alakarkinos and Whirlisprig support to creature time acceleration.
- 温控从塑料恒温器独立为温度调节器方块，按设定温度自发光并支持 Jade 显示
  - Split temperature control out of the Plastic Thermostat into a dedicated Temperature Regulator block, with temperature-driven emission and Jade display.
- 新增杀戮光环结算间隔配置项
  - Added a configuration option for the Kill Aura settlement interval.

### Changed / 变更
- 连点模式不再限定造化杖，对其它物品同样生效
  - Auto-click mode is no longer limited to the Creation Staff and now works with other items.
- 杀戮光环不再要求主手持有造化杖，结算期间临时将杖顶到主手以满足依赖主手的逻辑
  - Kill Aura no longer requires the Creation Staff in the main hand; the staff is temporarily moved there during settlement for logic that reads the main hand.
- 优化造化杖的背包扫描逻辑
  - Optimized the Creation Staff inventory scanning logic.
- 塑料恒温器相关类、资源与网络包统一重命名为通用恒温器
  - Renamed the Plastic Thermostat classes, resources and network packets to the generic Thermostat naming.

### Performance / 性能
- 无线物流空转线路启用指数退避，降低空通道的持续开销
  - Enabled exponential backoff for idle Wireless Logistics routes to reduce the overhead of empty channels.

## [2.4.5.8]

### Added / 新增
- 为 PneumaticCraft 气动方块添加无线连接防漏气兼容
  - Added leak-proof wireless connection compatibility for PneumaticCraft pneumatic blocks.
- 玩家保护状态下追加着火免疫
  - Added fire immunity while Player Protection is active.

### Changed / 变更
- 将 Ex Deorum 相关守卫上移至调用方，并合并重复的兼容实现
  - Moved the Ex Deorum guards up to the call sites and merged the duplicated compatibility implementations.

### Fixed / 修复
- 解除 FTB 连锁的形状映射，并修复滚轮切换形状被抢占的问题
  - Removed the FTB chain shape mapping and fixed the scroll-wheel shape switch being preempted.
- 修复浅水挖掘速度被错误乘以 5 的问题
  - Fixed shallow-water mining speed being incorrectly multiplied by 5.

## [2.4.5.7]

### Added / 新增
- 无线物流兼容气动工艺气压（空气流体）
  - Added PneumaticCraft air pressure (air fluid) compatibility to Wireless Logistics.
- 造化杖 Alt 右键可编辑塑料方块的温度选项
  - The Creation Staff can now edit plastic block temperature options with Alt + right-click.

### Changed / 变更
- 更新气动工艺依赖版本
  - Updated the PneumaticCraft dependency version.
- 标注旧存档耐久迁移为可删除的临时措施
  - Documented the legacy save durability migration as a removable temporary measure.

### Fixed / 修复
- 修复造化杖在右键交互后凭空消失的问题
  - Fixed the Creation Staff vanishing after a right-click interaction.
- 修复部分情况下合成卡住的问题
  - Fixed crafting getting stuck in certain cases.

## [2.4.5.6]

### Added / 新增
- 新增造化杖与任意物品合成后为其添加不可破坏属性
  - Added Unbreakable to any item crafted together with the Creation Staff.

## [2.4.5.5]

### Added / 新增
- 造化杖提示框改为分页显示
  - The Creation Staff tooltip now displays in pages.
- 造化杖默认改为时运模式
  - The Creation Staff now defaults to Fortune mode.

### Changed / 变更
- 连锁挖掘改为直接读取 FTB 连锁键，不再自行注册键位
  - Chain mining now reads the FTB chain key directly instead of registering its own keybind.
- 造化杖被排除出 FTB 连锁，并接管其按键与形状
  - The Creation Staff is now excluded from FTB chain mining and takes over its key and shape handling.

### Fixed / 修复
- 修正应力统计页面
  - Fixed the stress statistics page.
- 修复紧凑 F9 的冷却液流体接口
  - Fixed the coolant fluid interface of the Compact F9.
- 转换配方 id 改为内容派生，消除两端下标错位
  - Changed recipe conversion ids to be content-derived, eliminating index misalignment between both sides.
- 未加载 Ex Deorum 时隐藏其专属配置分组
  - Hid the Ex Deorum exclusive config group when the mod is not loaded.

## [2.4.5.4]

### Added / 新增
- 无线物流新增应力支持
  - Added stress support to Wireless Logistics.

### Fixed / 修复
- 修复无线传输错误地与顺手收菜互斥的问题
  - Fixed wireless transmission being incorrectly mutually exclusive with Convenient Harvesting.

## [2.4.5.3]

### Fixed / 修复
- 修复部分情况下输入 AE 物品丢失的问题
  - Fixed AE items being lost on input in certain cases.

## [2.4.5.2]

### Added / 新增
- 催熟支持藤蔓和花，并新增生物加速
  - Ripening now supports vines and flowers, and mob acceleration was added.
- 短距传送支持键盘主键触发
  - Short-range teleport can now be triggered by the keyboard main key.

### Fixed / 修复
- 修复未安装 Ex Deorum 时挖方块掉落消失的问题
  - Fixed block drops disappearing when Ex Deorum is not installed.
- 未手持造化杖时不显示连锁状态面板
  - Hid the chain mining status panel when the Creation Staff is not held.

## [2.4.5]

### Added / 新增
- 新增万象样板的合金炉自动上传链路：编码后自动上传至多方块样板总成
  - Added an automatic Alloy Furnace upload chain for Omni Patterns, uploading to the multiblock Pattern Assembly after encoding.
- 万象样板上传前查重，重复时退回空白样板
  - Omni Patterns are now deduplicated before upload, falling back to a blank Pattern on duplicates.
- 万象样板按模具择优上传到对应的多方块合金炉
  - Omni Patterns are now uploaded to the matching multiblock Alloy Furnace based on their Pattern.
- 万象样板上传后提示目标位置，并支持点击传送
  - After uploading an Omni Pattern, its destination is reported and can be clicked to teleport there.
- 万象样板自动上传改为可配置项并单独成组
  - Made Omni Pattern auto-upload configurable and split it into its own config group.
- 新增植物盆作物配方转换适配器
  - Added a recipe conversion adapter for Botany Pots crops.
- Ex Deorum 新增桶、坩埚、筛子、锤子配方适配
  - Added recipe adaptation for Ex Deorum barrels, crucibles, sieves and hammers.
- 造化杖新增钩子、锤子与压缩锤模式
  - Added Hook, Hammer and Compressed Hammer modes to the Creation Staff.
- 新增造化杖杀戮光环
  - Added a kill aura to the Creation Staff.
- 新增无线物流过滤精细化控制
  - Added fine-grained filtering controls to Wireless Logistics.

### Changed / 变更
- 只读恢复槽位改用未启用样式，并取消悬停高亮
  - Read-only restore slots now use a disabled style and no longer show a hover highlight.
- 无线物流移除红石控制，并进一步优化性能
  - Removed redstone control from Wireless Logistics and further optimized its performance.
- 道路宽度默认改为 1，并随模式切换归一化
  - Changed the default road width to 1 and normalized it when switching modes.
- 迁移 spark_profile.py 出 wiki
  - Moved spark_profile.py out of the wiki.
- 迁移无线物流性能分析报告出 wiki
  - Moved the Wireless Logistics performance analysis report out of the wiki.
- 调整 eco 依赖项
  - Adjusted the eco dependency.
- 更新 eaep 版本
  - Updated the eaep version.
- 为森罗物语厨房声明 1.4.0 最低兼容版本
  - Declared a minimum compatible version of 1.4.0 for the Senluo Story Kitchen.

### Fixed / 修复
- 修复神秘农业精华合成问题
  - Fixed Mystical Agriculture essence crafting.
- 修复紧凑 F9 样板目录同步与依赖声明
  - Fixed the Compact F9 Pattern directory synchronization and dependency declaration.
- 修复紧凑 F9 聚合样板库存视图
  - Fixed the aggregated Pattern inventory view of the Compact F9.
- Ex Deorum 配置键与语言文件键名对齐
  - Aligned the Ex Deorum config keys with the language file keys.
- 修复下拉菜单和搜索高亮被物品或数字遮挡的问题
  - Fixed dropdown menus and search highlights being obscured by items or numbers.

### Performance / 性能
- 优化无线物流的性能开销
  - Optimized the performance overhead of Wireless Logistics.

## [2.4.4.1]

### Added / 新增
- 造化杖配置界面新增原版分组并重新归类模块
  - Added a vanilla group to the Creation Staff config screen and recategorized its modules.
- 新增连锁挖掘形状系统与预览高亮渲染
  - Added a chain mining shape system with preview highlight rendering.

### Fixed / 修复
- 修复打火石无法点燃 TNT、苦力怕与蜡烛蛋糕的问题
  - Fixed flint and steel failing to ignite TNT, creepers and candle cakes.
- 等价组列表空提示改为按列宽折行
  - Made the empty-state hint of the equivalence group list wrap according to column width.
- 修复容器界面输入框吞键与列表空提示压线的问题
  - Fixed the container GUI input box swallowing keystrokes and the empty list hint overlapping the border.
- 修正连锁形状扫描调用已移除的等价组 API
  - Fixed chain shape scanning calling a removed equivalence group API.

## [2.4.4]

### Added / 新增
- 无线物流新增 ME 网络的 EU 支持
  - Added EU support for ME networks to Wireless Logistics.
- 无线物流新增批量选中和编辑
  - Added batch selection and editing to Wireless Logistics.
- 无线物流新增 FTB 队伍共享支持
  - Added FTB team sharing support to Wireless Logistics.
- 造化杖连锁等价组支持在杖内 UI 编辑，并跟随杖子配置导入导出
  - Chain equivalence groups can now be edited in the staff UI and travel with the staff's config import/export.
- 无线物流支持 AE
  - Wireless Logistics now supports AE.

## [2.4.3]

### Added / 新增
- 新增样板搜索框与彩虹高亮，模式按钮与输入框改用 AE 样式
  - Added a Pattern search box with rainbow highlighting, and switched mode buttons and input boxes to AE style.
- 新增星辉魔法配方适配
  - Added Astral Sorcery recipe adaptation.
- 补上星辉魔法配方转换开关配置项
  - Added the missing config toggle for Astral Sorcery recipe conversion.
- 新增神化与 Lychee 铁砧配方转换适配
  - Added recipe conversion adaptation for Apotheosis and Lychee anvils.

### Changed / 变更
- 回退 JDTE 最低版本约束至 0.6.0
  - Reverted the JDTE minimum version constraint to 0.6.0.
- 配方目录改回同步构建并排除地图交易
  - Reverted the recipe directory to synchronous construction and excluded map trades.
- 移除温室适配器中已失效的 botanypots 集成与死代码
  - Removed the obsolete botanypots integration and dead code from the greenhouse adapter.

### Fixed / 修复
- 按类探测区分 Re-Avaritia 与 AvaritiaNeo
  - Distinguished Re-Avaritia from AvaritiaNeo through class detection.

## [2.4.2]

### Added / 新增
- 造化杖新增无线传输能力
  - Added wireless transmission support to the Creation Staff.

### Fixed / 修复
- 修复造化杖无法点出灵火的问题
  - Fixed the Creation Staff failing to ignite Spirit Fire.
- 尝试修复部分模组环境下创造模式切换回生存模式后飞行失效的问题
  - Attempted a fix for flight being disabled after switching from Creative back to Survival with certain mods installed.

## [2.4.1]

### Added / 新增
- 新增强制催熟功能
  - Added a forced ripening feature.
- 造化杖新增催熟与连点功能
  - Added ripening and auto-clicking to the Creation Staff.

### Fixed / 修复
- 尝试修复部分模组环境下创造模式切换回生存模式后飞行失效的问题
  - Attempted a fix for flight being disabled after switching from Creative back to Survival with certain mods installed.

## [2.4.0]

### Added / 新增
- 新增维度方块预览
  - Added a Dimension Block preview.
- 为四类塑料方块添加方块标签
  - Added block tags for the four plastic block types.
- 造化杖新增匠心仪式挎包模式，可从 AE 网络直接摆出整座仪式
  - Added a Crafting Ritual Satchel mode to the Creation Staff that lays out a full ritual from the AE network.
- 造化杖短距传送改为可配置组合键，默认 Shift + 鼠标右键
  - Made the Creation Staff short-range teleport a configurable key combination, defaulting to Shift + right-click.
- 造化杖新增挖掘自动熔炼开关
  - Added a toggle for automatic smelting while mining with the Creation Staff.
- 合金炉支持 Flux Networks 通量粉尘转化（黑曜石模具）
  - The Alloy Furnace now supports Flux Networks flux dust conversion using an obsidian Pattern.
- 新增 EnderIO 火焰合成配方适配器：以水为输入、打火石为模具，无限粉与可疑的种子拆分为独立配方
  - Added an EnderIO fire crafting recipe adapter using water as input and flint and steel as the Pattern, with Infinity Powder and Suspicious Seeds split into separate recipes.
- 合金炉兼容原版钓鱼战利品表与资源蜜蜂的钓鱼配方
  - The Alloy Furnace is now compatible with the vanilla fishing loot table and Resourceful Bees fishing recipes.
- 水晶科技新增水桶模具的水晶生长配方
  - Added a Crystal Growth recipe using a water bucket Pattern for Crystal Technology.
- 将 JDTE 最低版本限制为 0.6.0-pre2，避免旧版本导致服务端崩溃
  - Enforced a minimum JDTE version of 0.6.0-pre2 to prevent server crashes caused by older builds.

### Changed / 变更
- 撤销此前一轮配方加载相关改动
  - Reverted the previous round of recipe loading changes.
- 造化杖短距传送距离改由本模组配置控制
  - Moved the Creation Staff short-range teleport distance under this mod's own configuration.
- 清理代码注释中的口语化表达，统一为专业书面表述
  - Cleaned up colloquial code comments and standardized them to professional written wording.

### Fixed / 修复
- 等待配方目录就绪后再恢复合成任务，避免下单被取消
  - Recipe crafting tasks now resume only after the recipe directory is ready, preventing queued orders from being cancelled.
- 修复紧凑 F9 聚合样板库存视图
  - Fixed the compact F9 aggregated Pattern inventory view.
- 维度配置预览界面不再显示底层方块与背包
  - The dimension config preview no longer renders underlying blocks or the player inventory.
- 修复切换多联模式后维度配置与预览失效的问题
  - Fixed dimension config and preview breaking after switching the multi-link mode.
- 重试并发窗口内的炼金锅配方构建，消除条目静默缺失
  - Retried Alchemy Cauldron recipe building within the concurrency window to eliminate silently missing entries.
- 重试并发窗口内的酿造配方构建，消除目录整段缺失
  - Retried Brewing recipe building within the concurrency window to eliminate whole missing directory segments.
- 跳过藏宝图交易配方，消除配方目录随执行侧漂移
  - Skipped treasure map trade recipes to stop the recipe directory from drifting with the executing side.
- 稳定化注入配方 id 以消除重启后样板失效
  - Stabilized injection recipe ids to prevent Patterns from breaking after a restart.
- 短距传送绑定改挂非激活冲突上下文，恢复方块交互
  - Rebound short-range teleport to a non-conflicting inactive context to restore block interaction.
- 多联模式中心方块改为按填充区居中
  - The multi-link mode center block is now centered on the filled area.
- 消除合金炉在 JEI 注册路径上的渲染线程同步构建
  - Removed the synchronous render-thread build on the Alloy Furnace JEI registration path.
- 回滚合金炉配方加载优化至 2.3.9 基线
  - Rolled the Alloy Furnace recipe loading optimization back to the 2.3.9 baseline.
- 适配 JEI 19.52 新传输入口并修复模具名搜索候选恒为空
  - Adapted to the new JEI 19.52 transfer entrypoint and fixed the Pattern name search always returning empty candidates.
- 修复造化杖药水效果在副手不生效的问题
  - Fixed Creation Staff potion effects not applying when held in the offhand.

### Performance / 性能
- 移除合金炉配方目录构建的临时性能埋点
  - Removed the temporary performance instrumentation from Alloy Furnace recipe directory building.
- 合并酿造试剂集求取逻辑以加速配方构建
  - Merged the Brewing reagent-set lookup logic to speed up recipe building.

## [2.3.10]

### Added / 新增
- 造化杖新增剪刀与打火石开关
  - Added scissor and flint-and-steel toggles to the Creation Staff.
- 补齐 Just Dire Things 配方转换开关并按字母重排配置
  - Completed the Just Dire Things recipe conversion toggle and reordered the config alphabetically.

### Changed / 变更
- 尝试优化
  - Attempted performance optimizations.

### Fixed / 修复
- 修复建筑手杖不能斜对角搭建的问题
  - Fixed the Building Wand failing to place blocks diagonally.
- 修复从创造模式切换回生存模式后手杖飞行失效的问题
  - Fixed wand flight being disabled after switching from Creative back to Survival.
- 修复 Iava 引入的 Placebo 硬依赖问题
  - Fixed the hard Placebo dependency introduced by Iava.
- 修复反应堆配方 id 随重启漂移导致万象样板失效的问题
  - Fixed reactor recipe ids drifting across restarts and breaking Omni Patterns.
- 修复制图师藏宝图配方转换错误
  - Fixed incorrect Cartographer treasure map recipe conversion.

### Performance / 性能
- 优化配方目录构建
  - Optimized recipe directory building.

## [2.3.9]

### Added / 新增
- 新增维度配置导入导出并添加多联模式
  - Added dimension config import/export and a multi-link mode.

### Fixed / 修复
- 修复 Hostile Neural Networks 模型配方无法匹配的问题
  - Fixed Hostile Neural Networks model recipes failing to match.
- 兼容机械动力机械手使用配方
  - Added compatibility for Create mechanical arms using recipes.

## [2.3.8.4]

### Added / 新增
- 增加无限配置
  - Added Infinity configuration.

### Changed / 变更
- 停止同步 .workbuddy-ai 目录到远程
  - Stopped syncing the .workbuddy-ai directory to the remote.
- 移除 net 文件夹的 git 同步
  - Removed git synchronization of the net folder.

### Fixed / 修复
- 修复单总线终端无法连接的问题
  - Fixed the single bus terminal failing to connect.
- 统一范围磁力作用域
  - Unified the area magnet's working range.
- 修复造化杖无法挖掘部分矿物
  - Fixed the Creation Staff failing to mine certain ores.

### Performance / 性能
- 优化大尺寸贴图
  - Optimized large-size textures.

## [2.3.8.3]

### Changed / 变更
- 例行版本发布与内部维护
  - Routine version release and internal maintenance.

## [2.3.8.2]

### Added / 新增
- 增加整批交付 API
  - Added a batch delivery API.

### Changed / 变更
- 更新了 wiki 文件
  - Updated the wiki files.

### Fixed / 修复
- 修复模具集散中心和被动仓重新放置后绑定错误的问题
  - Fixed Pattern hub and passive storage binding errors after being replaced.

## [2.3.8]

### Added / 新增
- 造化杖连接无限频道
  - The Creation Staff can now connect to Infinity channels.
- 数据能源 3.3.0 原生 bigint 接入：单批交付超过 long，退役全部 DE mixin
  - Native bigint integration for Data Energistics 3.3.0: single-batch delivery beyond long, retiring all DE mixins.

### Changed / 变更
- 兼容旧版 DE 不报错
  - Added compatibility so older DE versions no longer throw errors.
- 优化了 bigint 下的自动降频
  - Improved automatic frequency reduction under bigint.
- 优化合成能力
  - Improved crafting capability.
- 更新 bigint 接口
  - Updated the bigint interface.

### Fixed / 修复
- 修复造化杖无法连接部分设备
  - Fixed the Creation Staff failing to connect to certain devices.
- 修复 /reload 崩溃，避免在服务端线程调用 JEI
  - Fixed a /reload crash by avoiding JEI calls on the server thread.
- 修复不读取其他模组村民配方的问题
  - Fixed recipes from other mods' villagers not being read.
- 三位一体大数合成：修复合成样板折叠与大数账目，并放开每 tick 窗口数
  - Trinity large-number crafting: fixed Pattern folding and large-number accounting, and lifted the per-tick window limit.

## [2.3.7.2]

### Added / 新增
- 增加单方块 eco
  - Added single-block eco.
- 增加右键收菜
  - Added right-click crop harvesting.
- 增加铲子锄头优先级配置
  - Added priority configuration for shovels and hoes.
- 新增被动仓单独配置倍率
  - Added a separately configurable multiplier for passive storage.
- 添加 JDTE 生命合成舱、生物工厂、温室大棚配方兼容
  - Added recipe compatibility for JDTE Life Synthesis Chambers, Bio Factories, and Greenhouses.
- 添加对原版村民、流浪者交易配方的兼容
  - Added compatibility with vanilla villager and wandering trader trade recipes.

### Fixed / 修复
- 修复建筑手杖模式放置物品时 NBT 丢失的问题
  - Fixed NBT loss when placing items in Building Wand mode.

## [2.3.7.1]

### Added / 新增
- 添加通量神化附属的聚灵配方兼容，并在该附属存在时兼容神化灌注附魔配方
  - Added spirit gathering recipe compatibility for the Flux Apotheosis addon, and Apotheosis infusion enchanting compatibility when that addon is present.
- 兼容 AE 世界交互配方
  - Added AE world interaction recipe compatibility.
- 兼容充能器配方
  - Added Charger recipe compatibility.
- 兼容水晶修复器配方
  - Added Crystal Fixer recipe compatibility.
- 适配 4096 槽位的分页界面
  - Adapted the paged interface for 4096 slots.

### Changed / 变更
- 修正了 eco 版本要求
  - Corrected the required eco version.

### Fixed / 修复
- 修复维度方块的配置问题
  - Fixed Dimension Block configuration issues.
- 修复越界问题
  - Fixed an out-of-bounds issue.

## [2.3.7]

### Added / 新增
- 万象炉与各舱室改用外置存储，并支持为每个舱室单独配置容量上限
  - The Universal Furnace and its chambers now use external storage, with configurable capacity limits for each chamber.
- 新增神秘农业（Mystical Agriculture）Omnia 兼容
  - Added Mystical Agriculture Omnia compatibility.
- 补充此前遗漏的敌对神经网络（Hostile Neural Networks）兼容配方
  - Added previously missing Hostile Neural Networks compatibility recipes.
- 砧板新增更多模组配方兼容
  - Added more mod recipe compatibility to the Cutting Board.
- 万象合金炉支持自定义合成配方，并新增 Eco 模组最低版本要求
  - The Universal Alloy Furnace now supports custom crafting recipes, and a minimum Eco mod version is now required.

### Changed / 变更
- 槽位可配置上限提升至 4096
  - The configurable slot limit has been raised to 4096.

## [2.3.6.4]

### Added / 新增
- 合金炉新增闪电科技「苍穹粉」「漂浮物质」与「研究笔记」配方
  - Added Lightning Tech Sky Powder, Floating Matter and Research Notes recipes to the Alloy Furnace.
- 万象转换器支持转化合成样板
  - The Universal Converter can now convert crafting patterns.
- 万象转换器支持绑定万象炉
  - The Universal Converter can now be bound to the Universal Furnace.
- 新增更多敌对神经网络兼容配方
  - Added more Hostile Neural Networks compatibility recipes.

### Fixed / 修复
- 修正 Mekanism 加速倍率
  - Corrected the Mekanism speed-up multiplier.

### Performance / 性能
- 优化小炉子取消任务时的退料逻辑
  - Optimized material refund logic when a Small Furnace task is cancelled.

## [2.3.6.3]

### Added / 新增
- 新增 MEK 硅岩反应兼容
  - Added MEK Naquadah reaction compatibility.
- 新增敌对神经网络配方兼容
  - Added Hostile Neural Networks recipe compatibility.

### Changed / 变更
- 内置材质包更新至版本 2.6
  - Updated the bundled resource pack to version 2.6.

### Fixed / 修复
- 修复神秘学部分配方无法生成万象样板的问题
  - Fixed some Occultism recipes failing to generate Universal Patterns.
- 修复万象样板对神秘学绑定之书需重新加载才能忽略 NBT 的问题
  - Fixed Universal Patterns requiring a reload before ignoring NBT on the Occultism binding book.
- 修复服务端崩溃
  - Fixed a server-side crash.
- 修复关闭扳手模式的造化杖无法作为模具使用的问题
  - Fixed the Creation Staff being unusable as a mold when wrench mode is disabled.

## [2.3.6.2]

### Added / 新增
- 新增斩首模式，并为精魂与觉醒粉掉落增加独立开关
  - Added a Decapitation mode and separate toggles for Soul and Awakened Powder drops.

## [2.3.6.1]

### Fixed / 修复
- 修复无尽贪婪（Avaritia）配方问题
  - Fixed Avaritia recipe issues.
- 修复界面尺寸为 4 时牛排工具配置页面显示异常的问题
  - Fixed the Steak Tool config page rendering incorrectly at GUI scale 4.
- 修复无法编码万象样板的问题
  - Fixed the inability to encode Universal Patterns.

## [2.3.6]

### Added / 新增
- 新增造化杖自定义配置界面
  - Added a custom configuration screen for the Creation Staff.
- 兼容 JDTE 高级灌注配方、EIO 灵魂瓶配方、铁魔法炼金炉配方，以及资源蜜蜂的繁殖与转化配方
  - Added compatibility for JDTE advanced infusion recipes, EIO soul vial recipes, Iron's Spells alchemy furnace recipes, and Resourceful Bees breeding and conversion recipes.
- 新增对 Mekanism 融合器与回收机配方的兼容
  - Added recipe compatibility for the Mekanism Fusion Reactor and Recycler.
- 新增对 MekMM 环境气体收集器配方的兼容
  - Added recipe compatibility for the MekMM Environmental Gas Collector.
- 在开发环境中加入全能工具
  - Added the Omni Tool in the development environment.

### Changed / 变更
- 加强无用维度的配置选项功能
  - Enhanced the configuration options for the Useless Dimension.
- 在样板编码期间阻止配方目录重建
  - Prevented recipe registry rebuilding during pattern encoding.
- 修复并加强 KubeJS 联动
  - Fixed and enhanced KubeJS integration.
- 优化强制击杀逻辑
  - Refined the forced-kill logic.
- 将基础玩家保护与高级隐身拆分为独立功能
  - Split basic Player Protection and Advanced Invisibility into separate features.
- 修改造化杖配置界面，并尝试修复玩家保护的若干漏洞
  - Reworked the Creation Staff config UI and attempted to fix several Player Protection exploits.
- 更新 KubeJS 联动，并补充 JDT 凝聚蔓延配方
  - Updated KubeJS integration and added JDT Coalescence Spread recipes.

### Fixed / 修复
- 修复 Blood Mending 静态配方组件编码问题
  - Fixed static recipe component encoding for Blood Mending.
- 修复建筑手杖模式下副手方块优先级不生效的问题
  - Fixed off-hand block priority not taking effect in Building Staff mode.
- 修复天使核心缺少放置预览的问题
  - Fixed the missing placement preview for the Angel Core.

## [2.3.5.2]

### Fixed / 修复
- 修复建筑手杖模式轮盘缺失的问题
  - Fixed the missing radial menu for Building Staff mode.

## [2.3.5.1]

### Added / 新增
- 新增万象炉各等级的配置项
  - Added configuration options for each Universal Furnace tier.

### Fixed / 修复
- 修复轮盘错位的问题
  - Fixed the radial menu being misaligned.

## [2.3.5]

### Added / 新增
- 打草有几率掉落造化杖彩蛋
  - Added an easter egg where cutting grass can drop a Creation Staff.
- 兼容灵灾的哭泣之井与召唤祭坛配方
  - Added compatibility for the Lament's Well and Summoning Altar recipes from the Calamity mod.
- 新增 KubeJS 联动
  - Added KubeJS integration.
- 新增扳手模式可选项与建筑手杖功能
  - Added selectable wrench modes and Building Staff functionality.
- 新增万象样板转换器
  - Added the Universal Pattern Converter.
- JEI 中可查看配方 ID，并新增万象炉配方阶级限制配置
  - Recipe IDs are now viewable in JEI, and a config option for Universal Furnace recipe tier limits was added.
- 造化垂青之杖新增范围伤害与击杀磁力，合金炉适配工业先锋镭射钻
  - The Creation Favor Staff gained area damage and kill magnetism, and the Alloy Furnace now supports the Industrial Foregoing Laser Drill.
- 连锁挖掘支持等价组配置
  - Chain mining now supports equivalent-group configuration.
- 造化杖支持传送，并适配旅行锚
  - The Creation Staff now supports teleportation and works with the Travel Anchor.
- AE 大礼包支持配置，并优化造化杖药水配置界面
  - The AE gift pack is now configurable, and the Creation Staff potion config screen was improved.
- 适配工业先锋更多升级精密工作台、流体工作台与灌注机
  - Added support for the Industrial Foregoing Advanced Precision Crafting Table, Fluid Crafting Table and Infuser.
- 适配工业先锋生物质炉、发酵站、流体筛分机、洗矿厂、乳胶加工机与流体提取机的配方
  - Added recipe support for the Industrial Foregoing Bioreactor, Fermentation Station, Fluid Sieving Machine, Ore Washer, Latex Processing Unit and Fluid Extractor.
- 新增森罗物语及其附属模组兼容
  - Added compatibility for Shinro Monogatari and its addons.
- 新增强制破坏黑名单，支持方块 ID、#方块标签与 * 通配符
  - Added a forced-break blacklist supporting block IDs, #block tags and * wildcards.

### Changed / 变更
- 兼容无尽贪婪重生配方，并修复 AE 大礼包问题
  - Added Infinity Reborn recipe compatibility and fixed issues with the AE gift pack.
- 调整配置文件归属
  - Adjusted config file organization.
- 更新繁体中文（zh_tw）翻译
  - Updated the Traditional Chinese (zh_tw) translation.
- 合并上游 1.21 分支更新，并移除项目测试与测试构建配置
  - Merged upstream 1.21 branch updates and removed the project's test and test-build configuration.

### Fixed / 修复
- 修复 KubeJS 联动问题
  - Fixed KubeJS integration issues.
- 修复 Mekanism 最大升级上限失效的问题
  - Fixed the Mekanism maximum upgrade limit not being enforced.
- 修复造化杖掠夺附魔不更新的问题
  - Fixed the Creation Staff's Looting enchantment not updating.
- 修复高级合金炉批量预检遗漏 AE 物品输入的问题
  - Fixed batch pre-checks on the Advanced Alloy Furnace omitting AE item inputs.
- 修复万象炉超大批次材料展开的问题
  - Fixed material expansion for very large Universal Furnace batches.
- 补全万象炉长数量配方匹配与本地回退
  - Completed long-count recipe matching and local fallback for the Universal Furnace.
- 修复工作流问题
  - Fixed workflow issues.

### Performance / 性能
- 优化合金炉配方性能
  - Optimized Alloy Furnace recipe performance.

## [2.3.4]

### Added / 新增
- 新增农夫乐事及其附属模组兼容
  - Added compatibility for Farmer's Delight and its addons.
- 新增维度白名单设置
  - Added a dimension whitelist setting.

### Changed / 变更
- 更新监工方块，并修改监工模型贴图
  - Updated the Overseer block and revised the Overseer model textures.
- 更新模组信息
  - Updated mod metadata.

## [2.3.3]

### Added / 新增
- 新增维度方块黑名单设置
  - Added a dimension block blacklist setting.
- 新增塑料连接材质及其非荧光变种
  - Added plastic connected textures and their non-glowing variants.
- 新增造化杖加速功能
  - Added a speed-up feature to the Creation Staff.
- 舱室现在会记住上次打开的页码
  - Chambers now remember the last page you had open.

### Changed / 变更
- 调整 JEI 布局
  - Adjusted the JEI layout.
- 本模组不再会被 item-obliterator 禁用
  - The mod is no longer disabled by item-obliterator.

### Fixed / 修复
- 修复沉浸工程灌装机部分配方无法转化的问题
  - Fixed some Immersive Engineering Bottling Machine recipes failing to convert.
- 修复连接材质显示异常的问题
  - Fixed connected texture display issues.

## [2.3.2]

### Changed / 变更
- 进一步加强玩家保护状态下的不可见性
  - Further strengthened invisibility while Player Protection is active.
- 开启玩家保护后将免疫负面状态
  - Enabling Player Protection now grants immunity to negative status effects.

### Fixed / 修复
- 修复动态匹配配方不支持超过 int 范围数值的问题
  - Fixed dynamic recipe matching failing on values beyond the int range.
- 修复流体数量超过 int 范围时无法合成的问题
  - Fixed crafting failing when fluid amounts exceeded the int range.
- 修复部分情况下开启玩家保护后仍会被生物索敌的问题
  - Fixed mobs still targeting the player in some cases while Player Protection was enabled.

## [2.3.1]

### Changed / 变更
- 例行版本发布与内部维护
  - Routine version release and internal maintenance.

## [2.3.0]

### Added / 新增
- 万象炉新增高炉与烟熏炉配方兼容
  - Added Blast Furnace and Smoker recipe compatibility for the Omni Furnace.
- 新增 EAEP 映射搜索兼容
  - Added EAEP mapping search compatibility.
- 新增配方兼容 API 接口，便于其他模组接入配方转换
  - Added a recipe compatibility API for other mods to hook into recipe conversion.
- 新增极限反应堆兼容
  - Added Extreme Reactors compatibility.
- 新增气动工艺兼容
  - Added PneumaticCraft compatibility.
- 新增沉浸工程兼容
  - Added Immersive Engineering compatibility.
- 新增现代工业化兼容
  - Added Modern Industrialization compatibility.
- 新增 UFO 兼容
  - Added UFO compatibility.
- 新增 Neo Vitae 兼容
  - Added Neo Vitae compatibility.
- 新增原版炼药台兼容
  - Added vanilla Brewing Stand compatibility.
- 新增奥瑞科技兼容，并支持配方转化配置
  - Added Aorui Tech compatibility together with recipe conversion configuration.

### Fixed / 修复
- 修复现代工业化中无输入的部分配方无法处理的问题
  - Fixed some Modern Industrialization recipes without inputs failing to process.
- 修复多方块万象炉线圈处理时间减免未生效的问题
  - Fixed the multiblock Omni Furnace coil time reduction not taking effect.

## [2.2.5]

### Added / 新增
- 维度方块新增配置界面 UI
  - Added a configuration screen for the Dimension Block.

### Changed / 变更
- 造化杖基础伤害现在会随万象炉样板总数变化
  - The Creation Staff's base damage now scales with the total number of Omni Furnace patterns.

### Fixed / 修复
- 修复部分样板只能生成万象样板的问题
  - Fixed some patterns only being able to produce Omni Patterns.

## [2.2.4]

### Added / 新增
- 新增机械动力兼容
  - Added Create compatibility.
- 万象炉新增 tag 匹配支持
  - Added tag matching support for the Omni Furnace.
- 万象炉新增多模具支持
  - Added multi-mold support for the Omni Furnace.
- 新增矿石生成器 UI
  - Added a UI for the Ore Generator.
- 支持三位一体按万象模具检索样板
  - Trinity now supports searching patterns by Omni mold.
- 数据能源终端支持保留万象样板模具
  - The Data Energistics terminal now retains Omni Pattern molds.
- 新增 Data Energistics 合金炉样板供应器集成，并适配 3.0.2 重组器配方 API
  - Added a Data Energistics Alloy Furnace pattern provider integration and adapted to the 3.0.2 Recombinator recipe API.
- 万象样板支持手动取消副产物
  - Omni Patterns now allow byproducts to be cancelled manually.
- 新增 Mekanism 全量兼容与禁忌与奥秘兼容
  - Added full Mekanism compatibility and Forbidden Arcanus compatibility.
- 新增 EIO 兼容
  - Added Ender IO compatibility.
- 兼容闪电科技的粉末配方
  - Added compatibility with Lightning Tech powder recipes.
- 新增静态工作台配方兼容
  - Added Static Workbench recipe compatibility.
- 补充万象样板的数据能源集成测试与样板供应器集成测试
  - Added integration tests for Omni Patterns with Data Energistics and its pattern provider.

### Changed / 变更
- 更新 Data Energistics 依赖至 3.0.2
  - Updated the Data Energistics dependency to 3.0.2.
- 优化强制击杀逻辑
  - Reworked the forced-kill logic.
- 常规更新维护
  - Routine update and maintenance.

### Fixed / 修复
- 修复 Mekanism 更新导致氧化机配方无法编码为万象样板的问题
  - Fixed Mekanism updates causing Oxidizer recipes to fail when encoded as Omni Patterns.
- 修复 ECO 部分转化配方丢失的问题
  - Fixed some ECO conversion recipes being lost.
- 修复神秘学部分配方无法生成万象样板的问题
  - Fixed some Occultism recipes failing to generate Omni Patterns.
- 修复神秘学部分生物无工作的问题
  - Fixed some Occultism creatures not performing work.
- 修复转化配方部分失败导致 JEI 配方全部丢失的问题
  - Fixed a single conversion recipe failure wiping all JEI recipes.
- 修复玩家保护可能引起的内存溢出
  - Fixed a potential memory overflow caused by Player Protection.
- 修复样板管理终端查看样板总成时卡顿的问题
  - Fixed lag when viewing pattern assemblies in the Pattern Management Terminal.
- 修复裂变堆流体输入逻辑错误的问题
  - Fixed incorrect fluid input logic in the Fission Reactor.
- 修复 Mekanism 升级配置失效的问题
  - Fixed Mekanism upgrade configuration not taking effect.
- 修复万象样板解析导致的卡顿问题
  - Fixed lag caused by Omni Pattern parsing.
- 修复单方块万象炉样板加载时机的问题
  - Fixed the pattern loading timing of the single-block Omni Furnace.
- 修复神秘学矿工无法生成万象样板的问题
  - Fixed Occultism miners failing to generate Omni Patterns.

### Performance / 性能
- 优化配方加载卡顿
  - Reduced stutter when loading recipes.

## [2.2.3]

### Added / 新增
- 新增灵灾兼容
  - Added Lingzai compatibility.
- 新增神秘学兼容
  - Added Occultism compatibility.
- 新增自然灵气兼容
  - Added Nature's Aura compatibility.
- 新增 ECO 兼容
  - Added ECO compatibility.
- 新增单方块 UI 界面右键回退
  - Added right-click rollback in the single-block UI.
- 造化杖新增捕捉生物刷怪蛋功能
  - The Creation Staff can now capture creatures into spawn eggs.
- 造化杖新增掉落觉醒粉与精魂的功能
  - The Creation Staff can now drop Awakening Powder and Souls.
- 新增被动合成仓
  - Added the Passive Crafting Chamber.
- 初步构造多方块万象炉
  - Added the initial multiblock Omni Furnace.
- 舱室被挖掘后保留内容物
  - Chambers now keep their contents when mined.

### Changed / 变更
- 更新万象样板材质与有用线圈材质，并新增多方块材质
  - Updated Omni Pattern and Useful Coil textures and added multiblock textures.
- 将智能倍增改为自我实现
  - Reimplemented smart doubling as a self-contained implementation.
- 加强多方块线圈能力
  - Strengthened multiblock coil capabilities.
- 补充上次提交遗漏的内容
  - Followed up on changes missed in the previous commit.

### Fixed / 修复
- 修复未安装资源蜜蜂时生物捕捉功能崩溃的问题
  - Fixed creature capture crashing when Resourceful Bees was not installed.
- 修复某些情况下关闭玩家保护后玩家仍然无敌的问题
  - Fixed the player staying invincible in some cases after disabling Player Protection.
- 修复 ECO 导致智能翻倍失效的问题
  - Fixed ECO breaking smart doubling.
- 修复造化杖长按左键错误触发强制效果的问题
  - Fixed holding left-click with the Creation Staff incorrectly triggering the forced effect.
- 修复被动仓远超 int 并行时卡死的问题
  - Fixed freezes when the Passive Chamber ran far beyond int-range parallelism.
- 修复神秘学随机召唤的问题
  - Fixed random summoning in Occultism.
- 修复多方块合金炉无法合成九阶的问题
  - Fixed the multiblock Alloy Furnace failing to craft tier nine.
- 修复卡死问题与单方块偷鸡问题
  - Fixed freeze issues and single-block exploits.
- 修复多方块 UI 问题
  - Fixed multiblock UI issues.
- 修复 XY 右键绑定冲突
  - Fixed a right-click key binding conflict on the X and Y keys.
- 修复数字格式显示错误
  - Fixed incorrect number formatting.
- 修复超 int 数值导致卡死的问题
  - Fixed freezes caused by values beyond the int range.
- 修复 EAEP 中键下单冲突
  - Fixed a middle-click ordering conflict with EAEP.

### Performance / 性能
- 优化被动仓性能表现
  - Improved Passive Chamber performance.

## [2.2.2]

### Added / 新增
- 新增 Powah 与合成拓展兼容
  - Added Powah and Crafting Expansion compatibility.
- 新增龙之进化支持
  - Added Draconic Evolution support.
- 支持有用锭将能量上限提升至 long 范围
  - Useful Ingots can now raise the energy cap to the long range.
- 合金炉新增资源蜜蜂支持
  - Added Resourceful Bees support for the Alloy Furnace.

### Changed / 变更
- 更新繁体中文（zh_tw）翻译
  - Updated the Traditional Chinese (zh_tw) translation.

### Fixed / 修复
- 修复部分情况下龙之进化无法识别的问题
  - Fixed Draconic Evolution not being detected in some cases.
- 修复部分情况下下单会崩溃的问题
  - Fixed crashes when placing orders in some cases.
- 修复龙之进化合成、右键拆卸访问点以及无法挖掘萤石等物品的问题
  - Fixed Draconic Evolution crafting, right-click access point removal, and the inability to mine blocks such as Glowstone.

## [2.2.1]

### Added / 新增
- 万象炉新增 AE 网络抽电，可自动抽取 AppFlux 通量储电，并可选择抽取 AE 原生能量
  - The Omni Furnace can now draw power from the AE network, automatically pulling AppFlux flux storage with an option to draw native AE energy.
- 新增牛排工具飞行速度配置项，可在 0.01 到 1.0 之间调整，默认 0.05
  - Added a flight speed option for the Steak Tool, adjustable from 0.01 to 1.0 with a default of 0.05.
- 新增玩家保护开关选项
  - Added a toggle option for Player Protection.
- 新增无线终端依赖
  - Added the Wireless Terminal dependency.
- 新增造化杖强制击杀与触及距离配置
  - Added configuration for the Creation Staff's forced kill and reach distance.
- 造化杖放在背包内时玩家获得无敌
  - The player is now invincible while the Creation Staff is in their inventory.

### Changed / 变更
- 更新翻译文件
  - Updated translation files.
- 强化造化杖无敌效果并进一步加强无敌表现
  - Strengthened the Creation Staff invincibility and further reinforced overall invincibility.
- 简化挖掘相关代码，经验值改为直接吸收
  - Simplified the mining code so experience is absorbed directly.
- 移除调试（dbg）文件
  - Removed debug (dbg) files.

### Fixed / 修复
- 修复合金炉配方识别问题与部分配方不识别的问题
  - Fixed Alloy Furnace recipe detection and some recipes not being recognized.
- 修复串配方与挖掘红石的问题
  - Fixed cross-recipe issues and Redstone mining problems.
- 修复无线终端依赖
  - Fixed the Wireless Terminal dependency.
- 修复万象炉 AE 任务材料丢失或复制、能耗结算错误以及超大批量合成失败的问题
  - Fixed AE task material loss or duplication, incorrect energy accounting, and failed very large batch crafts in the Omni Furnace.

## [2.2.0]

### Added / 新增
- 万象炉新增 Mekanism 锇压缩机、粉碎机、锯木厂与闪电科技苍穹转换核心的配方支持
  - Added recipe support for the Mekanism Osmium Compressor, Crusher, Sawmill, and the Lightning Tech Sky Conversion Core in the Omni Furnace.

### Changed / 变更
- 移除速度升级 time() 的硬截断下限，改用 isFinite 防御 NaN/Infinity
  - Removed the hard truncation floor of time() in speed upgrades and switched to isFinite to guard against NaN/Infinity.

### Fixed / 修复
- 修复强制挖掘被削弱的问题
  - Fixed forced mining being weakened.
- 修复 R 键强制挖掘导致 AE2 系列母岩与陨石方块退化的问题，新增降级掉落检测并在触发时回退为掉落方块本身
  - Fixed R-key forced mining degrading AE2 bedrock and meteorite blocks, adding downgraded-drop detection that falls back to dropping the block itself.

## [2.1.0]

### Added / 新增
- 合金炉 GUI 新增「取消 AE 任务」与「产物回送 AE」按钮，并调整能量条与红石按钮位置
  - Added "Cancel AE Task" and "Return Output to AE" buttons to the Alloy Furnace GUI and repositioned the energy bar and Redstone button.
- 适配 EAP 智能翻倍
  - Added EAP smart doubling support.
- 万象炉新增 tooltips 提示，且使用有用锭时不再产生额外能量消耗
  - Added tooltips to the Omni Furnace and stopped Useful Ingots from causing extra energy consumption.
- 新增红石控制功能
  - Added Redstone control.
- 新增输入输出配置功能
  - Added input/output configuration.
- 新增 bedrock_at_bottom 配置项，可设置基岩层是否固定生成在世界最底层，并补充中英文翻译
  - Added the bedrock_at_bottom option to control whether the bedrock layer always generates at the bottom of the world, with Chinese and English translations.
- 合金炉支持重命名
  - The Alloy Furnace can now be renamed.
- 添加 data-energistics 支持并调整 UI 布局
  - Added Data Energistics support and adjusted the UI layout.
- 万象合金炉新增神秘农业、新生魔艺、闪电科技与水晶科技的配方支持
  - Added Mystical Agriculture, Ars Nouveau, Lightning Tech, and Crystal Tech recipe support for the Omni Alloy Furnace.
- 添加样板槽专用物品处理类，仅允许放置 AE 编码样板
  - Added a dedicated handler for pattern slots that only accepts AE encoded patterns.
- 新增 AE 网络集成，高级合金炉可接入 AE 网络自动合成
  - Added AE network integration so the Advanced Alloy Furnace can autocraft through the AE network.
- 新增 AE2 大礼包物品，仅在加载 AE2 时注册，并补充材质、模型与中英文本地化
  - Added the AE2 Gift Pack item, registered only when AE2 is loaded, with textures, models, and Chinese/English localization.
- 牛排工具新增 buff、飞行、按键绑定与专用 Component
  - Added buffs, flight, key bindings, and a dedicated Component for the Steak Tool.
- 创造模式物品栏新增自带附魔的牛排工具
  - Added an enchanted Steak Tool to the creative inventory.
- 牛排工具新增挖掘模式与功能选择轮盘（G 键轮盘）
  - Added a mining mode and a function selection wheel (G-key wheel) to the Steak Tool.
- 牛排工具新增当前工具模式的 tooltips 显示
  - The Steak Tool now shows its current tool mode in its tooltip.
- 新增各种锭物品与自有稀有度
  - Added various ingot items and a custom rarity.
- 使用 datagen 生成 tag、loot 与配方
  - Added datagen output for tags, loot, and recipes.
- 新增 config 用于配置牛排效果与飞行的启用关闭
  - Added config options to enable or disable steak effects and flight.
- 连锁挖掘新增显示界面与相关数据
  - Added a display overlay and supporting data for chain mining.
- 完成 AE 存储优先功能并完善 AE 存储功能
  - Completed AE storage priority and improved AE storage.
- 完善牛排功能切换的网络包
  - Improved the network packets for switching steak functions.
- 使用 POI 系统重构传送方块的传送逻辑（参考 AllTheModium 实现）
  - Reworked the Teleport Block's teleport logic around the POI system, following the AllTheModium approach.
- 支持自定义战利品大爆发的概率
  - Added configuration for the loot explosion chance.
- 支持自定义牛排杖的药水效果与挖掘速度
  - Added configuration for the Steak Staff's potion effects and mining speed.
- 维度支持全部太阳能功能
  - Dimensions now support all solar power features.
- 新增两个闪电产出配方
  - Added two lightning production recipes.
- 完善牛排工具对 GT 工具的支持与选择功能，未安装 GTCEu 时不显示工具选择轮盘
  - Improved Steak Tool support and selection for GT tools, hiding the tool wheel when GTCEu is not installed.
- 补全牛排工具相关 tag 与工具功能
  - Completed the tags and tool functions related to the Steak Tool.
- 同步配置文件为 1.20 版本，牛排工具附魔同步 1.20 使用 config 配置
  - Synced the configuration files with the 1.20 version and moved Steak Tool enchantments to 1.20-style config.
- 新增 R 键强制挖掘功能
  - Added R-key forced mining.
- 新增节日彩蛋内容
  - Added holiday easter egg content.
- 植物盆栽新增渲染开启开关与版本限制
  - Added a render toggle and version restriction to the Plant Pot.
- 新增熔炉内容与初步配方，并整理包结构
  - Added the initial furnace content and recipes and reorganized the package structure.
- 新增原版熔炉配方、AE 压印器适配、EAE 电路切片器与水晶装配器配方、Mekanism 富集仓与冶金灌注机配方、IF 溶解成型机配方
  - Added vanilla furnace recipes plus AE Inscriber, EAE Circuit Slicer and Crystal Assembler, Mekanism Enrichment Chamber and Metallurgic Infuser, and IF Dissolution Chamber recipe support.
- 实用拓展充能台与原子再构机配方支持
  - Added Actually Additions Charging Station and Atomic Reconstructor recipe support.
- 熔炼支持高堆叠并完善渲染
  - Added high-stack smelting support and improved its rendering.
- 熔炼配方需要熔炉作为标志物
  - Smelting recipes now require a furnace as a catalyst.

### Changed / 变更
- 全面重构合金炉逻辑、配方匹配逻辑与主类结构
  - Fully reworked the Alloy Furnace logic, recipe matching, and main class structure.
- 重构催化剂系统，并调整高级合金炉处理时间与并行计算逻辑以对齐新配方系统
  - Reworked the catalyst system and adjusted the Advanced Alloy Furnace processing time and parallelism to match the new recipe system.
- CraftingTask 持久化 progress 与运行时字段，重载后从原进度继续；空闲线程时拆分队列后部子任务并行运行
  - CraftingTask now persists progress and runtime fields so crafting resumes after reload, and tail subtasks are split off to run in parallel when threads are idle.
- 熔炉支持自动输出，可用扳手设置固定输出面，并修正 JEI 显示
  - Furnaces now auto-output with a wrench-set fixed output face, and JEI display was corrected.
- 新增熔炉升级机制与锭并行合成机制，并完善熔炉相关内容
  - Added furnace upgrade and ingot parallel crafting mechanics and fleshed out furnace content.
- 熔炉相关内容改用翻译键并调整翻译键，补充玻璃相关内容
  - Moved furnace content to translation keys, adjusted keys, and added glass content.
- 任务数量与熔炉等级挂钩，并调整代码结构
  - Task count now scales with furnace tier, with a code structure cleanup.
- 调整维度时间与荧光塑料配方
  - Adjusted dimension time and the Fluorescent Plastic recipe.
- 拆分模组配置类型并完善牛排工具飞行开关逻辑
  - Split mod configuration types and improved the Steak Tool flight toggle logic.
- 去除飞行与水中挖掘惩罚
  - Removed flight and underwater mining penalties.
- 调整锭配方与 1.20 版本保持一致
  - Adjusted ingot recipes to match the 1.20 version.
- 更新材质并内置新材质包
  - Updated textures and bundled a new resource pack.
- 更新依赖文件，将 Mekanism 依赖调整为第一个正式版本
  - Updated dependency files and moved the Mekanism dependency to its first release version.
- 资源文件移植调整与搬迁，并修改牛排工具相关模型
  - Ported, adjusted, and relocated resource files and revised the Steak Tool models.
- 牛排工具适配全能工具，并更换普通挖掘的处理方式
  - Adapted the Steak Tool to the Omni Tool and changed how normal mining is handled.
- 修正自定义挖掘速度逻辑
  - Fixed the custom mining speed logic.
- 调整万象合金炉代码结构
  - Adjusted the Omni Alloy Furnace code structure.
- 调整传送方块的搜索逻辑
  - Adjusted the Teleport Block search logic.
- 将 VS Code 配置目录 .vscode 加入 git 忽略列表，并修正 git 同步文件
  - Added the .vscode directory to the git ignore list and fixed the git sync files.
- 更新维度相关内容并优化相关逻辑
  - Updated dimension content and optimized its logic.
- 修改 UI 布局与按键绑定逻辑
  - Modified the UI layout and key binding logic.
- 调整牛排工具功能选择轮盘及相关数据包，初步完成 G 键轮盘
  - Adjusted the Steak Tool function wheel and its data pack, delivering an initial G-key wheel.
- 调整混沌水晶相关处理
  - Adjusted Chaos Crystal handling.
- 修改工具提示界面样式
  - Restyled the tooltip interface.
- 补充牛排工具提示
  - Expanded the Steak Tool tooltip.

### Fixed / 修复
- 修复合金炉样板槽位不显示产物图标的问题
  - Fixed Alloy Furnace pattern slots not showing output icons.
- 修复部分塑料方块配方冲突的问题
  - Fixed recipe conflicts for some plastic blocks.
- 修复药水效果无法添加的问题
  - Fixed potion effects failing to apply.
- 补充万象合金炉的 JEI 提示与 Jade 插件配置中英文翻译，并修复重载资源失败
  - Added Chinese and English translations for the Omni Alloy Furnace JEI tooltips and Jade plugin config and fixed resource reload failures.
- 修复牛排工具挖掘逻辑与 FTB 连锁交互 bug 及其它挖掘逻辑问题
  - Fixed Steak Tool mining logic, FTB chain interaction bugs, and other mining issues.
- 修复牛排工具破坏异界树时掉落普通橡木的问题
  - Fixed the Steak Tool dropping plain Oak Wood when breaking Otherworld trees.
- 修复合金炉中 AE 样板存储问题
  - Fixed AE pattern storage in the Alloy Furnace.
- 修复万象合金炉无法被样板管理终端识别的问题
  - Fixed the Omni Alloy Furnace not being recognized by the Pattern Management Terminal.
- 修复维度平台层数生成错误的问题
  - Fixed incorrect layer generation for dimension platforms.
- 修复 Mekanism 速度升级崩溃与升级配置失效的问题
  - Fixed Mekanism speed upgrade crashes and upgrade configuration not taking effect.
- 修复 Mekanism 机器速度倍率显示问题
  - Fixed incorrect speed multiplier display on Mekanism machines.
- 修复与 Mekanism: Empowered 冲突的问题
  - Fixed conflicts with Mekanism: Empowered.
- 修复某些情况下打开菜单崩溃的问题
  - Fixed crashes when opening menus in some cases.
- 修复牛排切换到万能工具模式时创造飞行失效的问题
  - Fixed creative flight breaking when the Steak Tool switched to Omni Tool mode.
- 修复转换后的 omni_wrench 无法飞行的问题
  - Fixed the converted omni_wrench being unable to fly.
- 修复 Mekanism 能量升级问题
  - Fixed Mekanism energy upgrades.
- 修正 IF 溶解罐配方耗电，并修正 IF 溶解成型机与 Mekanism 冶金灌注机配方适配
  - Corrected IF Dissolution Chamber energy usage and fixed recipe adaptation for the IF Dissolution Chamber and the Mekanism Metallurgic Infuser.
- 修正 AE 系列压印器内容
  - Corrected AE Inscriber content.
- 尝试修复线程死锁导致游戏卡死的问题，并修复取消任务后流体不返回的问题
  - Attempted to fix a thread deadlock that froze the game and fixed fluids not being returned when a task is cancelled.
- 修复上次修复导致的部分配方失效与部分魔改配方不生效的问题
  - Fixed recipes broken by the previous fix and some modified recipes not taking effect.
- 修复并行被限制为 100 万上限的问题
  - Fixed parallelism being capped at one million.
- 修复 AE 任务有时无法完成的问题
  - Fixed AE tasks sometimes failing to complete.
- 修复部分配方无法运行、闪退与卡死的问题
  - Fixed some recipes failing to run, crashing, or freezing.
- 修复区块生成崩溃的问题
  - Fixed crashes during chunk generation.
- 修复硬依赖植物盆的问题
  - Fixed a hard dependency on the Plant Pot.
- 修复闪电科技配方不使用闪电的问题
  - Fixed Lightning Tech recipes not consuming lightning.
- 修复服务器端崩溃相关内容
  - Fixed server-side crash issues.

### Performance / 性能
- 优化配方查找机制
  - Optimized the recipe lookup mechanism.
- 连锁挖掘性能优化并添加缓存机制，同时优化工具切换
  - Improved chain mining performance with a caching mechanism and optimized tool switching.

## [2.0.0]

### Added / 新增
- 初步移植牛排工具，包含扳手、模型切换、磁力与附魔相关功能
  - Ported the Steak Tool for the first time, including wrench, model switching, magnetism, and enchantment features.
- 新增矿物生成器
  - Added the Ore Generator.
- 新增植物盆栽及其依赖
  - Added the Plant Pot and its dependencies.
- 新增维度与维度传送方块相关内容
  - Added dimensions and Dimension Teleport Block content.
- 新增塑料方块及相关资源文件与 init 注册类
  - Added plastic blocks with their resources and init registration classes.
- 新增 EAE 与 Mekanism 的 Mixin 兼容
  - Added EAE and Mekanism Mixin compatibility.
- 新增配置类与工具类
  - Added configuration and utility classes.

### Changed / 变更
- 调整资源文件
  - Adjusted resource files.

### Fixed / 修复
- 修复植物盆弹出逻辑
  - Fixed the Plant Pot ejection logic.
