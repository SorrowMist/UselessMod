# 更新日志

## [Unreleased]

## [20.2.5.7]

### Added / 新增
- 合金炉现可通过闪电科技的时间轮和 ECO 批量接收合成任务，并按任务分配动态产物。（by [@Yang120231](https://github.com/Yang120231) in [d55955f9](https://github.com/SorrowMist/UselessMod/commit/d55955f9)）
  - Alloy furnaces can now accept crafting batches from AE2 Lightning Tech’s Time Wheel and ECO. Outputs that vary by recipe are tracked separately for each job.

### Changed / 变更
- 紧凑主机改用 ECO 的合成计算和无限存储管理方式。（by [@Yang120231](https://github.com/Yang120231) in [a9a64870](https://github.com/SorrowMist/UselessMod/commit/a9a64870)）
  - Compact hosts now use ECO’s native crafting planner and infinite storage management.

### Fixed / 修复
- 修复从 JEI 向天枢样板编码终端填充万象合金炉配方的问题。（by [@Yang120231](https://github.com/Yang120231) in [18808283](https://github.com/SorrowMist/UselessMod/commit/18808283)）
  - Fixed transferring Omniversal Alloy Furnace recipes from JEI to the Tianshu Pattern Encoding Terminal.
- 修复 JEI 中部分物品的数量角标重叠问题，保留耐久条和其他物品标记。（by [@Yang120231](https://github.com/Yang120231) in [47871ff1](https://github.com/SorrowMist/UselessMod/commit/47871ff1)）
  - Fixed overlapping item counts in JEI while keeping durability bars and other item overlays visible.
- 修复连接纹理加载时机过早的问题。（by [@Yang120231](https://github.com/Yang120231) in [3d701d6a](https://github.com/SorrowMist/UselessMod/commit/3d701d6a)）
  - Fixed connected textures being loaded too early.
- 修复闪电科技研究笔记的识别问题。找不到研究笔记时会跳过相关配方。（by [@Yang120231](https://github.com/Yang120231) in [e2eb458d](https://github.com/SorrowMist/UselessMod/commit/e2eb458d)）
  - Fixed detection of AE2 Lightning Tech research notes. Recipes that require them are skipped when the notes are unavailable.
