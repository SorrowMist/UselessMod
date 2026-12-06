package com.sorrowmist.useless.core.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ConfigManager {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ForgeConfigSpec SERVER_SPEC;
    private static final ForgeConfigSpec.Builder COMMON_BUILDER = new ForgeConfigSpec.Builder();
    private static final ForgeConfigSpec.Builder CLIENT_BUILDER = new ForgeConfigSpec.Builder();
    private static final ForgeConfigSpec.Builder SERVER_BUILDER = new ForgeConfigSpec.Builder();
    // 植物盆生长速度配置
    private static final ForgeConfigSpec.IntValue BOTANY_POT_GROWTH_MULTIPLIER;
    // 植物盆渲染配置
    private static final ForgeConfigSpec.BooleanValue ENABLE_BOTANY_POT_RENDERING;
    // 造化杖连点模式：每个客户端 tick 触发多少次右键（客户端行为，放 CLIENT 配置）
    private static final ForgeConfigSpec.IntValue BEEF_AUTOCLICK_CLICKS_PER_TICK;
    private static final ForgeConfigSpec.BooleanValue BEEF_CANCEL_FLIGHT_INERTIA;
    private static final ForgeConfigSpec.BooleanValue ENABLE_UPDATE_CHECKER;

    // 矩阵样板数量配置
    private static final ForgeConfigSpec.IntValue MATRIX_PATTERN_COUNT;

    // 药水效果配置
    private static final ForgeConfigSpec.BooleanValue ENABLE_POTION_EFFECTS;
    private static final ForgeConfigSpec.BooleanValue ENABLE_FLIGHT_EFFECT;

    // 自定义药水效果配置 - 每个列表条目格式: "modid:effect_name,amplifier"
    // 持续时间固定为20000 tick, 等级从1开始计算
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> CUSTOM_POTION_EFFECTS;

    // 牛排工具连锁挖掘配置
    private static final ForgeConfigSpec.IntValue CHAIN_MINING_RANGE_X;
    private static final ForgeConfigSpec.IntValue CHAIN_MINING_RANGE_Y;
    private static final ForgeConfigSpec.IntValue CHAIN_MINING_RANGE_Z;
    private static final ForgeConfigSpec.IntValue CHAIN_MINING_MAX_BLOCKS;
    private static final ForgeConfigSpec.DoubleValue BEEF_TOOL_FLIGHT_SPEED;
    // 牛排工具附魔等级配置
    private static final ForgeConfigSpec.IntValue FORTUNE_LEVEL;
    private static final ForgeConfigSpec.IntValue LOOTING_LEVEL;
    // 牛排工具挖掘速度配置
    private static final ForgeConfigSpec.DoubleValue BEEF_TOOL_MINING_SPEED;
    private static final ForgeConfigSpec.BooleanValue BEEF_TOOL_IGNORES_TOOL_TIER;
    private static final ForgeConfigSpec.DoubleValue BEEF_TOOL_PSEUDO_HARDNESS;
    private static final ForgeConfigSpec.DoubleValue BEEF_TOOL_ENTITY_INTERACTION_RANGE;
    private static final ForgeConfigSpec.DoubleValue BEEF_TOOL_BLOCK_INTERACTION_RANGE;
    // 造化杖短距闪现的最大距离
    private static final ForgeConfigSpec.IntValue BEEF_SHORT_TELEPORT_RANGE;
    private static final ForgeConfigSpec.IntValue BEEF_CONSTRUCTION_WAND_BUILD_LIMIT;
    private static final ForgeConfigSpec.IntValue BEEF_CONSTRUCTION_WAND_ANGEL_LIMIT;
    private static final ForgeConfigSpec.IntValue BEEF_CONSTRUCTION_WAND_DESTRUCTION_LIMIT;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> BEEF_TOOL_FORCE_MINING_BLACKLIST;
    private static final ForgeConfigSpec.ConfigValue<String> BEEF_TOOL_FORCE_KILL_BLACKLIST;
    private static final ForgeConfigSpec.ConfigValue<String> BEEF_TOOL_FORCE_KILL_NON_LIVING_WHITELIST;
    // 生物捕捉：写进刷怪蛋前额外丢弃的 NBT 键路径（`容器.子键`）与数据附件命名空间。
    // 默认只列「已知每只都不同的运行时数值」；未知条目一律保留，避免误伤其它整合包。
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> BEEF_CAPTURE_STRIP_KEYS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> BEEF_CAPTURE_STRIP_ATTACHMENT_NAMESPACES;
    // 牛排工具范围伤害配置（半径）
    private static final ForgeConfigSpec.IntValue BEEF_AOE_DAMAGE_RANGE_X;
    private static final ForgeConfigSpec.IntValue BEEF_AOE_DAMAGE_RANGE_Y;
    private static final ForgeConfigSpec.IntValue BEEF_AOE_DAMAGE_RANGE_Z;
    private static final ForgeConfigSpec.IntValue BEEF_AOE_DAMAGE_MAX_TARGETS;
    // 杀戮光环：每隔多少 tick 结算一次（服务端玩法行为）
    private static final ForgeConfigSpec.IntValue BEEF_KILL_AURA_INTERVAL;
    // 牛排工具范围磁力吸附配置（半径）
    private static final ForgeConfigSpec.IntValue BEEF_MAGNET_RANGE_X;
    private static final ForgeConfigSpec.IntValue BEEF_MAGNET_RANGE_Y;
    private static final ForgeConfigSpec.IntValue BEEF_MAGNET_RANGE_Z;

    // 战利品大爆发触发概率配置 (百分比)
    private static final ForgeConfigSpec.IntValue FESTIVE_DROP_CHANCE;

    // 打草掉落造化杖彩蛋配置
    private static final ForgeConfigSpec.BooleanValue ENABLE_GRASS_WAND_DROP;
    private static final ForgeConfigSpec.DoubleValue GRASS_WAND_DROP_PROBABILITY;

    // Mekanism 升级配置
    private static final ForgeConfigSpec.IntValue TIME_MULTIPLIER;
    private static final ForgeConfigSpec.IntValue ELECTRICITY_MULTIPLIER;
    private static final ForgeConfigSpec.IntValue CAPACITY_MULTIPLIER;
    private static final ForgeConfigSpec.BooleanValue ENABLE_UPGRADE_COUNT_MODIFICATION;
    private static final ForgeConfigSpec.IntValue MAX_UPGRADE;

    // 万象炉从AE网络抽取能量配置
    private static final ForgeConfigSpec.BooleanValue FURNACE_DRAW_APPFLUX_ENERGY;
    private static final ForgeConfigSpec.BooleanValue FURNACE_DRAW_AE_ENERGY;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> FURNACE_RECIPE_TIER_RULES;
    // 万象炉 AE 批次成熟等待窗口
    private static final ForgeConfigSpec.IntValue FURNACE_AE_BATCH_RIPE_TICKS;
    // 万象炉产物回网每 tick 时间预算
    private static final ForgeConfigSpec.IntValue FURNACE_AE_OUTPUT_RETURN_BUDGET_MILLIS;
    // 万象炉是否解除「材料窗口」对单批规模的限制
    private static final ForgeConfigSpec.BooleanValue FURNACE_AE_UNLIMITED_BIGINT_PARALLELISM;
    private static final ForgeConfigSpec.IntValue[] FURNACE_TIER_THREADS =
            new ForgeConfigSpec.IntValue[11];
    private static final ForgeConfigSpec.IntValue[] CATALYST_TIER_PARALLEL =
            new ForgeConfigSpec.IntValue[10];
    private static final ForgeConfigSpec.IntValue[] CATALYST_TIER_ENERGY_DIVISOR =
            new ForgeConfigSpec.IntValue[10];
    private static final ForgeConfigSpec.DoubleValue[] CATALYST_TIER_TIME_MULTIPLIER =
            new ForgeConfigSpec.DoubleValue[10];

    // 无线物流：空闲退避开关与倍率上限
    private static final ForgeConfigSpec.BooleanValue STAFFLINK_IDLE_BACKOFF_ENABLED;
    private static final ForgeConfigSpec.IntValue STAFFLINK_IDLE_BACKOFF_CAP;

    // 万象炉配方转换配置
    private static final ForgeConfigSpec.BooleanValue ENABLE_THERMAL_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_BLOOD_MAGIC_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_EMBERS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_LEGACY_METALLURGIC_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_CRAFTING_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_SMELTING_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_BREWING_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_FISHING_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_VILLAGER_TRADE_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_FARMERS_DELIGHT_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_EXTRA_DELIGHT_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_CRABBERS_DELIGHT_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_CASUALNESS_DELIGHT_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_EXPANDED_DELIGHT_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_BREWIN_AND_CHEWIN_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_NOMADS_DELIGHT_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_UBES_DELIGHT_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_BARBEQUES_DELIGHT_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_YOUKAI_HOMECOMING_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_KALEIDOSCOPE_COOKERY_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_KALEIDOSCOPE_GRILLING_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_KALEIDOSCOPE_TAVERN_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_EXTENDED_AE_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_ADVANCED_AE_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_MEKANISM_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_MEKANISM_GENERATORS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_APP_MEK_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_AE2_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_AE2CS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_INDUSTRIAL_FOREGOING_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_ACTUALLY_ADDITIONS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_ARS_NOUVEAU_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_MYSTICAL_AGRICULTURE_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_AE2LT_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_DATA_ENERGISTICS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_PRODUCTIVE_BEES_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_DRACONIC_EVOLUTION_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_POWAH_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_EXTENDED_CRAFTING_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_AVARITIA_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_NEO_ECO_AE_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_NATURES_AURA_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_FORBIDDEN_ARCANUS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_OCCULTISM_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_SUMMONING_RITUALS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_MALUM_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_ENDER_IO_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_CREATE_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_TCONSTRUCT_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_ORITECH_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_NEOVITAE_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_UFO_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_MODERN_INDUSTRIALIZATION_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_IMMERSIVE_ENGINEERING_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_PNEUMATICCRAFT_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_BIG_REACTORS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_IRONS_SPELLBOOKS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_HOSTILE_NETWORKS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_APOTHIC_FLUX_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_FLUX_NETWORKS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_APOTHEOSIS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_LYCHEE_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_ASTRAL_SORCERY_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_BOTANY_POTS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_EX_DEORUM_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_ANVILCRAFT_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_JUSTDIRETHINGS_RECIPE_CONVERSION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_JDTE_RECIPE_CONVERSION;
    private static final Map<String, ForgeConfigSpec.BooleanValue> RECIPE_CONVERSION_OPTIONS;

    private static final ForgeConfigSpec.IntValue OMNIVERSAL_PATTERN_SLOTS;
    private static final ForgeConfigSpec.IntValue OMNIVERSAL_MOLD_SLOTS;
    private static final ForgeConfigSpec.IntValue OMNIVERSAL_PASSIVE_PATTERN_SLOTS;
    private static final ForgeConfigSpec.IntValue OMNIVERSAL_DECODE_CACHE_CAPACITY;
    private static final ForgeConfigSpec.BooleanValue OMNIVERSAL_PATTERN_AUTO_UPLOAD;
    private static final ForgeConfigSpec.IntValue[] OMNIVERSAL_COIL_TIER_THREADS =
            new ForgeConfigSpec.IntValue[9];
    private static final ForgeConfigSpec.LongValue[] OMNIVERSAL_COIL_TIER_PARALLEL =
            new ForgeConfigSpec.LongValue[9];
    private static final ForgeConfigSpec.IntValue[] OMNIVERSAL_COIL_TIER_ENERGY_DIVISOR =
            new ForgeConfigSpec.IntValue[9];
    private static final ForgeConfigSpec.DoubleValue[] OMNIVERSAL_COIL_TIER_TIME_MULTIPLIER =
            new ForgeConfigSpec.DoubleValue[9];
    private static final ForgeConfigSpec.IntValue OMNIVERSAL_USEFUL_TIER_THREADS;
    private static final ForgeConfigSpec.IntValue[] OMNIVERSAL_COIL_TIER_ASH_SUPPRESSION =
            new ForgeConfigSpec.IntValue[9];
    private static final ForgeConfigSpec.IntValue OMNIVERSAL_USEFUL_TIER_ASH_SUPPRESSION;
    private static final ForgeConfigSpec.BooleanValue OMNIVERSAL_ASH_FULL_BLOCKS_WORK;
    private static final ForgeConfigSpec.BooleanValue OMNIVERSAL_ASH_TOXIC_ENABLED;
    private static final ForgeConfigSpec.IntValue OMNIVERSAL_ASH_TOXIC_MAX_CHANCE;
    private static final ForgeConfigSpec.DoubleValue OMNIVERSAL_ASH_TOXIC_RADIUS;
    private static final ForgeConfigSpec.IntValue OMNIVERSAL_ASH_TOXIC_DURATION;
    private static final ForgeConfigSpec.IntValue ORE_GENERATOR_SLOTS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>>
            USELESS_DIMENSION_FLOOR_BLOCK_BLACKLIST;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>>
            USELESS_DIMENSION_FLOOR_BLOCK_WHITELIST;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>>
            AE2_GIFT_PACKAGE_ITEMS;
    private static final String DIMENSION_FLOOR_BLACKLIST_NAME = "Useless Dimension floor block blacklist";
    private static final String DIMENSION_FLOOR_WHITELIST_NAME = "Useless Dimension floor block whitelist";
    private static volatile List<String> cachedUselessDimensionFloorBlockBlacklist = List.of();
    private static volatile BlockBlacklistMatcher uselessDimensionFloorBlockBlacklistMatcher =
            BlockBlacklistMatcher.empty(DIMENSION_FLOOR_BLACKLIST_NAME);
    private static volatile List<String> cachedUselessDimensionFloorBlockWhitelist = List.of();
    private static volatile BlockBlacklistMatcher uselessDimensionFloorBlockWhitelistMatcher =
            BlockBlacklistMatcher.empty(DIMENSION_FLOOR_WHITELIST_NAME);
    private static volatile List<String> cachedBeefToolForceMiningBlacklist = List.of();
    private static volatile BlockBlacklistMatcher beefToolForceMiningBlacklistMatcher =
            BlockBlacklistMatcher.empty("beef tool force mining blacklist");

    static {
        // Server config: these values change world or machine behavior.
        SERVER_BUILDER.translation("useless_mod.configuration.game_mechanics").push("game_mechanics");
        BOTANY_POT_GROWTH_MULTIPLIER = SERVER_BUILDER
                .comment("植物盆生长倍率 - 1.0为原版速度, 2.0为2倍速度")
                .translation("useless_mod.configuration.botany_pot_growth_multiplier")
                .defineInRange("botany_pot_growth_multiplier", 1, 1, Integer.MAX_VALUE);

        MATRIX_PATTERN_COUNT = SERVER_BUILDER
                .comment("矩阵样板槽位倍数 - 新放置的矩阵样板方块生效；已放置的方块保持原有容量",
                        "减少数量时请保持槽位空！否则可能会造成样板丢失")
                .translation("useless_mod.configuration.matrix_pattern_count")
                .defineInRange("matrix_pattern_count", 1, 1, 100);
        SERVER_BUILDER.pop();

        // Client config: rendering-only options must never affect server behavior.
        CLIENT_BUILDER.translation("useless_mod.configuration.game_mechanics").push("game_mechanics");
        ENABLE_BOTANY_POT_RENDERING = CLIENT_BUILDER
                .comment("是否启用植物盆作物渲染")
                .translation("useless_mod.configuration.enable_botany_pot_rendering")
                .define("enable_botany_pot_rendering", true);
        CLIENT_BUILDER.pop();

        CLIENT_BUILDER.translation("useless_mod.configuration.updates").push("updates");
        ENABLE_UPDATE_CHECKER = CLIENT_BUILDER
                .comment("Check CurseForge for compatible Minecraft 1.20.1 Forge releases after joining a world")
                .translation("useless_mod.configuration.enable_update_checker")
                .define("enable_update_checker", true);
        CLIENT_BUILDER.pop();
        CLIENT_BUILDER.translation("useless_mod.configuration.beef_tool").push("beef_tool");
        BEEF_AUTOCLICK_CLICKS_PER_TICK = CLIENT_BUILDER
                .comment("造化杖连点模式每个客户端 tick 触发多少次右键",
                        "调大 = 更快（默认 4 约等于 80 次/秒），调小 = 降低服务端压力",
                        "仅在客户端生效，无需服务端同意")
                .translation("useless_mod.configuration.beef_autoclick_clicks_per_tick")
                .defineInRange("beef_autoclick_clicks_per_tick", 4, 1, 20);
        BEEF_CANCEL_FLIGHT_INERTIA = CLIENT_BUILDER
                .comment("Brake horizontal drift without movement input during staff-granted flight only.")
                .translation("useless_mod.configuration.beef_cancel_flight_inertia")
                .define("cancel_flight_inertia", true);
        CLIENT_BUILDER.pop();

        SERVER_BUILDER.translation("useless_mod.configuration.omniversal_multiblock_alloy_furnace")
                .push("omniversal_multiblock_alloy_furnace");
        OMNIVERSAL_PATTERN_SLOTS = SERVER_BUILDER
                .comment("ME pattern assembly slots. Values are normalized to pages of 27.")
                .translation("useless_mod.configuration.pattern_slots")
                .defineInRange("pattern_slots", 108, 27, 4096);
        OMNIVERSAL_MOLD_SLOTS = SERVER_BUILDER
                .comment("Omniversal mold hub slots. Values are normalized to pages of 27.")
                .translation("useless_mod.configuration.mold_slots")
                .defineInRange("mold_slots", 108, 27, 4096);
        OMNIVERSAL_PASSIVE_PATTERN_SLOTS = SERVER_BUILDER
                .comment("Passive crafting hatch slots. Higher coil tiers unlock this capacity gradually.")
                .translation("useless_mod.configuration.passive_pattern_slots")
                .defineInRange("passive_pattern_slots", 30, 1, 4096);
        OMNIVERSAL_DECODE_CACHE_CAPACITY = SERVER_BUILDER
                .comment("Maximum decoded omniversal pattern entries kept per level. Takes effect after restart.")
                .translation("useless_mod.configuration.decode_cache_capacity")
                .defineInRange("decode_cache_capacity", 2048, 64, 16384);
        for (int tier = 1; tier <= 9; tier++) {
            int index = tier - 1;
            String keyPrefix = "coil_tier_" + tier + "_";
            OMNIVERSAL_COIL_TIER_THREADS[index] = SERVER_BUILDER
                    .comment("普通线圈 " + tier + " 阶的最大AE任务数")
                    .translation("useless_mod.configuration." + keyPrefix + "threads")
                    .defineInRange(keyPrefix + "threads", tier + 1, 1, Integer.MAX_VALUE);
            OMNIVERSAL_COIL_TIER_PARALLEL[index] = SERVER_BUILDER
                    .comment("普通线圈 " + tier + " 阶的单任务最大并行数")
                    .translation("useless_mod.configuration." + keyPrefix + "single_task_parallel")
                    .defineInRange(keyPrefix + "single_task_parallel",
                            1L << (tier * 2), 1L, Long.MAX_VALUE);
            OMNIVERSAL_COIL_TIER_ENERGY_DIVISOR[index] = SERVER_BUILDER
                    .comment("普通线圈 " + tier + " 阶的能耗除数")
                    .translation("useless_mod.configuration." + keyPrefix + "energy_divisor")
                    .defineInRange(keyPrefix + "energy_divisor", 1 << tier, 1, Integer.MAX_VALUE);
            OMNIVERSAL_COIL_TIER_TIME_MULTIPLIER[index] = SERVER_BUILDER
                    .comment("普通线圈 " + tier + " 阶的处理时间倍率")
                    .translation("useless_mod.configuration." + keyPrefix + "time_multiplier")
                    .defineInRange(keyPrefix + "time_multiplier",
                            1.0 / (1L << tier), 0.0, 1.0);
            OMNIVERSAL_COIL_TIER_ASH_SUPPRESSION[index] = SERVER_BUILDER
                    .comment("Coil tier " + tier + " ash suppression percentage")
                    .translation("useless_mod.configuration." + keyPrefix + "ash_suppression")
                    .defineInRange(keyPrefix + "ash_suppression", tier * 10, 0, 100);
        }
        OMNIVERSAL_USEFUL_TIER_THREADS = SERVER_BUILDER
                .comment("有用级线圈的最大AE任务数")
                .translation("useless_mod.configuration.useful_tier_threads")
                .defineInRange("useful_tier_threads", 11, 1, Integer.MAX_VALUE);
        OMNIVERSAL_USEFUL_TIER_ASH_SUPPRESSION = SERVER_BUILDER
                .comment("Useful coil ash suppression percentage")
                .translation("useless_mod.configuration.useful_tier_ash_suppression")
                .defineInRange("useful_tier_ash_suppression", 100, 0, 100);
        OMNIVERSAL_ASH_FULL_BLOCKS_WORK = SERVER_BUILDER
                .comment("Stop processing until a full muffler ash slot is emptied")
                .translation("useless_mod.configuration.ash_full_blocks_work")
                .define("ash_full_blocks_work", true);
        OMNIVERSAL_ASH_TOXIC_ENABLED = SERVER_BUILDER
                .comment("Accumulated ash can apply negative effects to nearby living entities")
                .translation("useless_mod.configuration.ash_toxic_enabled")
                .define("ash_toxic_enabled", true);
        OMNIVERSAL_ASH_TOXIC_MAX_CHANCE = SERVER_BUILDER
                .comment("Maximum per-second effect chance at full ash (1000 = 100%)")
                .translation("useless_mod.configuration.ash_toxic_max_chance")
                .defineInRange("ash_toxic_max_chance", 300, 0, 1000);
        OMNIVERSAL_ASH_TOXIC_RADIUS = SERVER_BUILDER
                .translation("useless_mod.configuration.ash_toxic_radius")
                .defineInRange("ash_toxic_radius", 4.0, 0.5, 32.0);
        OMNIVERSAL_ASH_TOXIC_DURATION = SERVER_BUILDER
                .comment("Ash effect duration in seconds")
                .translation("useless_mod.configuration.ash_toxic_duration")
                .defineInRange("ash_toxic_duration", 5, 1, 60);
        SERVER_BUILDER.pop();

        // 万象样板自动上传：单独成组，便于只开关上传行为，
        // 而不必连带改动多方块结构自身的容量与线圈参数。
        SERVER_BUILDER.translation("useless_mod.configuration.omniversal_pattern_upload")
                .push("omniversal_pattern_upload");
        OMNIVERSAL_PATTERN_AUTO_UPLOAD = SERVER_BUILDER
                .comment("Whether a freshly encoded omniversal pattern is uploaded to a pattern assembly",
                        "on the same AE grid. When disabled, the pattern stays in the encoding terminal",
                        "and the player moves it manually, as before.")
                .translation("useless_mod.configuration.omniversal_pattern_auto_upload")
                .define("omniversal_pattern_auto_upload", true);
        SERVER_BUILDER.pop();

        SERVER_BUILDER.translation("useless_mod.configuration.ore_generator")
                .push("ore_generator");
        ORE_GENERATOR_SLOTS = SERVER_BUILDER
                .comment("Ore generator sample slots. Slots above this value remain recovery-only.")
                .translation("useless_mod.configuration.ore_generator_slots")
                .defineInRange("ore_generator_slots", 9, 1, 540);
        SERVER_BUILDER.pop();

        SERVER_BUILDER.translation("useless_mod.configuration.ae2_gift_package")
                .push("ae2_gift_package");
        AE2_GIFT_PACKAGE_ITEMS = SERVER_BUILDER
                .comment("Items granted by the AE2 gift package. Format: modid:item_id,count.",
                        "Missing items and entries with invalid quantities are skipped.")
                .translation("useless_mod.configuration.ae2_gift_package.items")
                .defineListAllowEmpty("items", defaultAE2GiftPackageItems(),
                        ConfigManager::isValidAE2GiftPackageEntry);
        SERVER_BUILDER.pop();

        SERVER_BUILDER.translation("useless_mod.configuration.beef_tool")
                .push("beef_tool");
        CUSTOM_POTION_EFFECTS = SERVER_BUILDER
                .comment("Custom potion effects. Format: modid:effect_id,amplifier.",
                        "Use one effect per list entry. Missing effects and invalid levels are skipped.")
                .translation("useless_mod.configuration.custom_potion_effects")
                .defineListAllowEmpty("custom_potion_effects", defaultCustomPotionEffects(),
                        ConfigManager::isValidCustomPotionEffectEntry);
        SERVER_BUILDER.pop();

        SERVER_BUILDER.translation("useless_mod.configuration.useless_dimension")
                .push("useless_dimension");
        USELESS_DIMENSION_FLOOR_BLOCK_BLACKLIST = SERVER_BUILDER
                .comment("Blocks that cannot be used for Useless Dimension layers, borders, fills, roads, or center markers",
                        "A block matching this list remains blocked even if it matches the whitelist",
                        "Use exact block IDs, #block tags, or * wildcard patterns")
                .translation("useless_mod.configuration.useless_dimension_floor_block_blacklist")
                .defineListAllowEmpty("floor_block_blacklist", List.<String>of(),
                        entry -> entry instanceof String);
        USELESS_DIMENSION_FLOOR_BLOCK_WHITELIST = SERVER_BUILDER
                .comment("When non-empty, only matching blocks can be used for Useless Dimension layers, borders, fills, roads, or center markers",
                        "Leave empty to allow every block that is not on the blacklist",
                        "Use exact block IDs, #block tags, or * wildcard patterns")
                .translation("useless_mod.configuration.useless_dimension_floor_block_whitelist")
                .defineListAllowEmpty("floor_block_whitelist", List.<String>of(),
                        entry -> entry instanceof String);
        SERVER_BUILDER.pop();

        SERVER_BUILDER.translation("useless_mod.configuration.stafflink")
                .push("stafflink");
        STAFFLINK_IDLE_BACKOFF_ENABLED = SERVER_BUILDER
                .comment("无线物流：空转的线路是否启用指数退避",
                        "开启（默认）：某一轮搬运量为 0 时把下一轮间隔逐次翻倍，最多放大到「周期 × stafflink_idle_backoff_cap」，",
                        "搬动一次立即恢复。这样可以避免大量空通道每 tick 白跑一遍（实测能占引擎开销的九成以上）",
                        "关闭：无论搬动与否都严格按线路配置的周期运行，搬运响应最及时，代价是空通道持续产生开销")
                .translation("useless_mod.configuration.stafflink_idle_backoff_enabled")
                .define("stafflink_idle_backoff_enabled", true);

        STAFFLINK_IDLE_BACKOFF_CAP = SERVER_BUILDER
                .comment("无线物流：空转退避的倍率上限（下一轮间隔最多放大到 配置周期 × 本值）",
                        "本值取 2 的幂（如 1/2/4/8/16/32/64）：内部按 log2 换算成翻倍次数，非 2 的幂会向下取整",
                        "设为 1 表示不放大（等同关闭退避）。默认 32 折合约 32 分钟封顶（周期上限 1200 tick）",
                        "仅在 stafflink_idle_backoff_enabled 开启时生效")
                .translation("useless_mod.configuration.stafflink_idle_backoff_cap")
                .defineInRange("stafflink_idle_backoff_cap", 32, 1, 1024);
        SERVER_BUILDER.pop();

        // 牛排工具连锁挖掘配置
        // Server config: gameplay options are authoritative on the logical server.
        SERVER_BUILDER.translation("useless_mod.configuration.beef_tool").push("beef_tool");
        ENABLE_POTION_EFFECTS = SERVER_BUILDER
                .comment("是否启用药水效果")
                .translation("useless_mod.configuration.enable_potion_effects")
                .define("enable_potion_effects", true);

        ENABLE_FLIGHT_EFFECT = SERVER_BUILDER
                .comment("是否启用飞行效果")
                .translation("useless_mod.configuration.enable_flight_effect")
                .define("enable_flight_effect", true);

        BEEF_TOOL_FLIGHT_SPEED = SERVER_BUILDER
                .comment("牛排工具飞行速度")
                .translation("useless_mod.configuration.beef_tool_flight_speed")
                .defineInRange("beef_tool_flight_speed", 0.05, 0.01, 1.0);

        CHAIN_MINING_RANGE_X = SERVER_BUILDER
                .comment("连锁挖掘的X轴范围半径")
                .translation("useless_mod.configuration.chain_mining_range_x")
                .defineInRange("chain_mining_range_x", 8, 1, 32);

        CHAIN_MINING_RANGE_Y = SERVER_BUILDER
                .comment("连锁挖掘的Y轴范围半径")
                .translation("useless_mod.configuration.chain_mining_range_y")
                .defineInRange("chain_mining_range_y", 8, 1, 255);

        CHAIN_MINING_RANGE_Z = SERVER_BUILDER
                .comment("连锁挖掘的Z轴范围半径")
                .translation("useless_mod.configuration.chain_mining_range_z")
                .defineInRange("chain_mining_range_z", 8, 1, 32);

        BEEF_AOE_DAMAGE_RANGE_X = SERVER_BUILDER
                .comment("范围伤害的X轴范围半径")
                .translation("useless_mod.configuration.beef_aoe_damage_range_x")
                .defineInRange("beef_aoe_damage_range_x", 5, 1, 64);

        BEEF_AOE_DAMAGE_RANGE_Y = SERVER_BUILDER
                .comment("范围伤害的Y轴范围半径")
                .translation("useless_mod.configuration.beef_aoe_damage_range_y")
                .defineInRange("beef_aoe_damage_range_y", 3, 1, 64);

        BEEF_AOE_DAMAGE_RANGE_Z = SERVER_BUILDER
                .comment("范围伤害的Z轴范围半径")
                .translation("useless_mod.configuration.beef_aoe_damage_range_z")
                .defineInRange("beef_aoe_damage_range_z", 5, 1, 64);

        BEEF_AOE_DAMAGE_MAX_TARGETS = SERVER_BUILDER
                .comment("范围伤害单次最多命中的实体数量")
                .translation("useless_mod.configuration.beef_aoe_damage_max_targets")
                .defineInRange("beef_aoe_damage_max_targets", 64, 1, 1024);

        BEEF_KILL_AURA_INTERVAL = SERVER_BUILDER
                .comment("杀戮光环每隔多少 tick 结算一次（20 tick = 1 秒）",
                        "调小 = 更快，但服务端实体查询压力会线性上升")
                .translation("useless_mod.configuration.beef_kill_aura_interval")
                .defineInRange("beef_kill_aura_interval", 20, 1, 1200);

        BEEF_MAGNET_RANGE_X = SERVER_BUILDER
                .comment("击杀后范围磁力吸附的X轴范围半径")
                .translation("useless_mod.configuration.beef_magnet_range_x")
                .defineInRange("beef_magnet_range_x", 5, 1, 64);

        BEEF_MAGNET_RANGE_Y = SERVER_BUILDER
                .comment("击杀后范围磁力吸附的Y轴范围半径")
                .translation("useless_mod.configuration.beef_magnet_range_y")
                .defineInRange("beef_magnet_range_y", 3, 1, 64);

        BEEF_MAGNET_RANGE_Z = SERVER_BUILDER
                .comment("击杀后范围磁力吸附的Z轴范围半径")
                .translation("useless_mod.configuration.beef_magnet_range_z")
                .defineInRange("beef_magnet_range_z", 5, 1, 64);

        CHAIN_MINING_MAX_BLOCKS = SERVER_BUILDER
                .comment("连锁挖掘的最大方块数量")
                .translation("useless_mod.configuration.chain_mining_max_blocks")
                .defineInRange("chain_mining_max_blocks", 1000, 1, 1000000);

        // 牛排工具附魔等级配置
        FORTUNE_LEVEL = SERVER_BUILDER
                .comment("牛排工具时运附魔等级")
                .translation("useless_mod.configuration.fortune_level")
                .defineInRange("fortune_level", 10, 1, 127);

        LOOTING_LEVEL = SERVER_BUILDER
                .comment("牛排工具抢夺附魔等级")
                .translation("useless_mod.configuration.looting_level")
                .defineInRange("looting_level", 10, 1, 127);

        // 战利品大爆发触发概率配置
        FESTIVE_DROP_CHANCE = SERVER_BUILDER
                .comment("战利品大爆发触发概率 (百分比, 1-100%)")
                .translation("useless_mod.configuration.festive_drop_chance")
                .defineInRange("festive_drop_chance", 5, 1, 100);

        ENABLE_GRASS_WAND_DROP = SERVER_BUILDER
                .comment("是否启用打草掉落造化杖彩蛋")
                .translation("useless_mod.configuration.enable_grass_wand_drop")
                .define("enable_grass_wand_drop", true);

        GRASS_WAND_DROP_PROBABILITY = SERVER_BUILDER
                .comment("打草掉落造化杖的概率，0.00001为十万分之一")
                .translation("useless_mod.configuration.grass_wand_drop_probability")
                .defineInRange("grass_wand_drop_probability", 0.00001, 0.0, 1.0);

        // 牛排工具挖掘速度配置
        BEEF_TOOL_MINING_SPEED = SERVER_BUILDER
                .comment("牛排工具基础挖掘速度")
                .translation("useless_mod.configuration.beef_tool_mining_speed")
                .defineInRange("beef_tool_mining_speed", 10.0, 1.0, 1000.0);

        // 造化杖是否无视工具挖掘等级（含其它模组自定义的等级）
        BEEF_TOOL_IGNORES_TOOL_TIER = SERVER_BUILDER
                .comment("造化杖是否无视所有工具挖掘等级限制（含其它模组自定义的等级）",
                        "开启：可正常挖掘任何需要特定工具等级的方块；关闭：回到下界合金层级的原版语义",
                        "无论开关如何，useless_mod:beef_tool_tier_locked 标签内的方块始终按等级判定")
                .translation("useless_mod.configuration.beef_tool_ignores_tool_tier")
                .define("beef_tool_ignores_tool_tier", true);

        // 「伪不可破坏」方块（hardness = -1）的名义硬度：speed = baseSpeed × 本值
        BEEF_TOOL_PSEUDO_HARDNESS = SERVER_BUILDER
                .comment("牛排工具挖掘「伪不可破坏」方块（hardness = -1）时使用的名义硬度",
                        "这类方块原版层面不可破坏，靠自写 getDestroyProgress 决定进度，其进度除数远大于普通方块",
                        "（如 AllTheModium 的三矿与远古石用 250，而普通方块相当于硬度x30），",
                        "所以需要更大的挖掘速度才能手感一致：speed = beef_tool_mining_speed × 本值",
                        "15 约等于挖普通方块的手感；调大 = 更快")
                .translation("useless_mod.configuration.beef_tool_pseudo_hardness")
                .defineInRange("beef_tool_pseudo_hardness", 15.0, 1.0, 1000.0);

        BEEF_TOOL_ENTITY_INTERACTION_RANGE = SERVER_BUILDER
                .comment("牛排工具实体触及范围加成, 重启游戏生效")
                .translation("useless_mod.configuration.beef_tool_entity_interaction_range")
                .defineInRange("beef_tool_entity_interaction_range", 8.0, 0.0, 1024.0);

        BEEF_TOOL_BLOCK_INTERACTION_RANGE = SERVER_BUILDER
                .comment("牛排工具方块触及范围加成, 重启游戏生效")
                .translation("useless_mod.configuration.beef_tool_block_interaction_range")
                .defineInRange("beef_tool_block_interaction_range", 8.0, 0.0, 1024.0);

        BEEF_SHORT_TELEPORT_RANGE = SERVER_BUILDER
                .comment("造化杖短距闪现的最大距离（格）",
                        "该值为上限而非保证距离：准星方向若在中途命中方块或缺少可站立空间，落点会相应前移",
                        "未命中任何方块时按该距离取最远落点")
                .translation("useless_mod.configuration.beef_short_teleport_range")
                .defineInRange("beef_short_teleport_range", 24, 4, 512);

        BEEF_CONSTRUCTION_WAND_BUILD_LIMIT = SERVER_BUILDER
                .comment("牛排工具建筑手杖普通建造单次最大方块数")
                .translation("useless_mod.configuration.beef_construction_wand_build_limit")
                .defineInRange("construction_wand_build_limit", 1024, 1, 1_000_000);

        BEEF_CONSTRUCTION_WAND_ANGEL_LIMIT = SERVER_BUILDER
                .comment("牛排工具建筑手杖天使核心单次最大方块数")
                .translation("useless_mod.configuration.beef_construction_wand_angel_limit")
                .defineInRange("construction_wand_angel_limit", 16, 1, 1_000_000);

        BEEF_CONSTRUCTION_WAND_DESTRUCTION_LIMIT = SERVER_BUILDER
                .comment("牛排工具建筑手杖破坏核心单次最大方块数")
                .translation("useless_mod.configuration.beef_construction_wand_destruction_limit")
                .defineInRange("construction_wand_destruction_limit", 81, 1, 1_000_000);

        BEEF_TOOL_FORCE_MINING_BLACKLIST = SERVER_BUILDER
                .comment("牛排工具强制挖掘黑名单，不会被强制挖掘的方块",
                        "支持精确方块ID、#方块标签和*通配符")
                .translation("useless_mod.configuration.beef_tool_force_mining_blacklist")
                .defineListAllowEmpty("beef_tool_force_mining_blacklist", List.<String>of(),
                        entry -> entry instanceof String);

        BEEF_TOOL_FORCE_KILL_BLACKLIST = SERVER_BUILDER
                .comment("牛排工具强制击杀黑名单, 多个实体ID用分号分隔, 例如 minecraft:wither;modid:boss")
                .translation("useless_mod.configuration.beef_tool_force_kill_blacklist")
                .define("beef_tool_force_kill_blacklist", "");

        BEEF_TOOL_FORCE_KILL_NON_LIVING_WHITELIST = SERVER_BUILDER
                .comment("牛排工具非生物实体强制击杀白名单, 多个实体ID用分号分隔")
                .translation("useless_mod.configuration.beef_tool_force_kill_non_living_whitelist")
                .define("beef_tool_force_kill_non_living_whitelist", "draconicevolution:guardian_crystal");

        BEEF_CAPTURE_STRIP_KEYS = SERVER_BUILDER
                .comment("生物捕捉：写进刷怪蛋前额外丢弃的 NBT 键路径，格式为 容器.子键（不含点则视为顶层键）",
                        "默认只列「每只都不同」的运行时数值；未知键一律保留，避免误伤其它整合包",
                        "例：NeoForgeData.naturesaura:time_alive  KubeJSPersistentData.senescence")
                .translation("useless_mod.configuration.beef_capture_strip_keys")
                .defineListAllowEmpty("beef_capture_strip_keys", defaultBeefCaptureStripKeys(),
                        entry -> entry instanceof String);

        BEEF_CAPTURE_STRIP_ATTACHMENT_NAMESPACES = SERVER_BUILDER
                .comment("生物捕捉：写进刷怪蛋前额外丢弃的数据附件命名空间（该命名空间下所有附件都丢）",
                        "默认只列「已知只装运行时数值」的模组；其余（含未知模组）一律保留",
                        "例：cold_sweat  malum")
                .translation("useless_mod.configuration.beef_capture_strip_attachment_namespaces")
                .defineListAllowEmpty("beef_capture_strip_attachment_namespaces",
                        defaultBeefCaptureStripAttachmentNamespaces(),
                        entry -> entry instanceof String);
        SERVER_BUILDER.pop();

        SERVER_BUILDER.translation("useless_mod.configuration.mekanism_upgrade").push("mekanism_upgrade");
        TIME_MULTIPLIER = SERVER_BUILDER
                .comment("速度升级增强倍率")
                .translation("useless_mod.configuration.time_multiplier")
                .defineInRange("time_multiplier", 10, 1, Integer.MAX_VALUE);

        ELECTRICITY_MULTIPLIER = SERVER_BUILDER
                .comment("能量升级节电增强倍率")
                .translation("useless_mod.configuration.electricity_multiplier")
                .defineInRange("electricity_multiplier", 1, 1, Integer.MAX_VALUE);

        CAPACITY_MULTIPLIER = SERVER_BUILDER
                .comment("能量升级储电增强倍率")
                .translation("useless_mod.configuration.capacity_multiplier")
                .defineInRange("capacity_multiplier", 1, 1, Integer.MAX_VALUE);

        ENABLE_UPGRADE_COUNT_MODIFICATION = SERVER_BUILDER
                .comment("Override Mekanism's native speed and energy upgrade count limits.")
                .translation("useless_mod.configuration.enable_upgrade_count_modification")
                .define("enable_upgrade_count_modification", true);

        MAX_UPGRADE = SERVER_BUILDER
                .comment("速度/能量升级数量上限，仅启用数量修改时生效")
                .translation("useless_mod.configuration.max_upgrade")
                .defineInRange("max_upgrade", 16, 1, 64);
        SERVER_BUILDER.pop();

        SERVER_BUILDER.translation("useless_mod.configuration.advanced_alloy_furnace")
                .push("advanced_alloy_furnace");
        FURNACE_DRAW_APPFLUX_ENERGY = SERVER_BUILDER
                .comment("万象炉是否自动从所在AE网络抽取AppliedFlux(应用通量)存储的FE能量",
                        "需要安装AppliedFlux且网络中有通量元件, 每tick抽取量受熔炉最大输入速率限制")
                .translation("useless_mod.configuration.draw_appflux_energy")
                .define("draw_appflux_energy", true);

        FURNACE_DRAW_AE_ENERGY = SERVER_BUILDER
                .comment("万象炉是否直接抽取AE网络自身的能量(按 1 AE = 2 FE 折算)",
                        "警告: 会与网络中其他设备争抢供电, 网络储能不足时可能导致设备频繁掉线",
                        "在AppliedFlux抽取之后作为补充, 每tick总抽取量受熔炉最大输入速率限制")
                .translation("useless_mod.configuration.draw_ae_energy")
                .define("draw_ae_energy", false);

        FURNACE_AE_BATCH_RIPE_TICKS = SERVER_BUILDER
                .comment("万象炉收到 AE 推送的批次后，先等待多少个 tick 再投入执行",
                        "这个窗口用于把连续推送合并成一个任务，等待期间 GUI 显示为「排队」",
                        "设为 0 表示推送即刻投入执行；机器完全空闲（无任何运行中任务）时会跳过该窗口")
                .translation("useless_mod.configuration.ae_batch_ripe_ticks")
                .defineInRange("ae_batch_ripe_ticks", 10, 0, 200);

        FURNACE_AE_UNLIMITED_BIGINT_PARALLELISM = SERVER_BUILDER
                .comment("是否解除「材料窗口」对单批规模的限制（即去掉 线程数 × Long.MAX 这道闸）",
                        "开启后单批规模只由「产物交付能力」决定，可以一次吃下任意大的份数，",
                        "不必再靠堆线程数来抬高单批上限",
                        "代价：单次准入可能吃下极大量材料（由调用方自己的 BigInteger 账本扣除）；",
                        "低档线圈会转而受「能量」闸限制，有用线圈无能量闸、不受影响")
                .translation("useless_mod.configuration.ae_unlimited_bigint_parallelism")
                .define("ae_unlimited_bigint_parallelism", false);

        FURNACE_AE_OUTPUT_RETURN_BUDGET_MILLIS = SERVER_BUILDER
                .comment("万象炉每 tick 最多花多少毫秒把产物写回 ME 网络",
                        "这个值直接决定「可持续合成速度」：AE2 存储接口单次只能写一个 long 分段，",
                        "产物必须逐段插入，所以每 tick 能插多少次就决定了能跑多快",
                        "调大 = 合成更快，但单 tick 更重（可能掉 TPS）；调小 = 更省 tick，但合成变慢",
                        "机器或服务端过载时，本预算还会被全局降频系数按比例收窄（下限 250 微秒）",
                        "全局降频基准会跟随本值放大（= 本值×2，下限 10 毫秒），所以调大本值确实能生效")
                .translation("useless_mod.configuration.ae_output_return_budget_millis")
                .defineInRange("ae_output_return_budget_millis", 8, 1, 200);

        for (int tier = 0; tier <= 10; tier++) {
            String key = "furnace_tier_" + tier + "_threads";
            FURNACE_TIER_THREADS[tier] = SERVER_BUILDER
                    .comment("单方块熔炉 " + tier + " 阶的最大AE任务数")
                    .translation("useless_mod.configuration." + key)
                    .defineInRange(key, tier + 1, 1, Integer.MAX_VALUE);
        }
        for (int tier = 0; tier <= 9; tier++) {
            String keyPrefix = "catalyst_tier_" + tier + "_";
            CATALYST_TIER_PARALLEL[tier] = SERVER_BUILDER
                    .comment("催化剂 " + tier + " 阶的普通配方并行数")
                    .translation("useless_mod.configuration." + keyPrefix + "parallel")
                    .defineInRange(keyPrefix + "parallel", 1 << tier, 1, Integer.MAX_VALUE);
            CATALYST_TIER_ENERGY_DIVISOR[tier] = SERVER_BUILDER
                    .comment("催化剂 " + tier + " 阶的能耗除数")
                    .translation("useless_mod.configuration." + keyPrefix + "energy_divisor")
                    .defineInRange(keyPrefix + "energy_divisor", 1, 1, Integer.MAX_VALUE);
            CATALYST_TIER_TIME_MULTIPLIER[tier] = SERVER_BUILDER
                    .comment("催化剂 " + tier + " 阶的处理时间倍率")
                    .translation("useless_mod.configuration." + keyPrefix + "time_multiplier")
                    .defineInRange(keyPrefix + "time_multiplier",
                            Math.max(0.1, 1.0 - tier * 0.1), 0.0, 1.0);
        }

        FURNACE_RECIPE_TIER_RULES = SERVER_BUILDER
                .comment("万象炉配方等级限制，格式为 配方ID通配符,等级",
                        "*可匹配任意字符；精确配方ID优先于通配符，匹配具体度相同时后面的规则覆盖前面的规则",
                        "等级范围为0-10；未匹配规则的配方不受限制")
                .translation("useless_mod.configuration.advanced_alloy_furnace.recipe_tier_rules")
                .defineListAllowEmpty("recipe_tier_rules", List.<String>of(),
                        ConfigManager::isValidFurnaceRecipeTierRuleEntry);
        SERVER_BUILDER.pop();

        // Common config: adapter registration happens during common setup on both physical sides.
        COMMON_BUILDER.translation("useless_mod.configuration.advanced_alloy_furnace")
                .push("advanced_alloy_furnace");
        COMMON_BUILDER.translation("useless_mod.configuration.advanced_alloy_furnace.recipe_conversion")
                .push("recipe_conversion");
        COMMON_BUILDER.translation("useless_mod.configuration.advanced_alloy_furnace.recipe_conversion.ae")
                .push("ae");
        ENABLE_ADVANCED_AE_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_advanced_ae_recipe_conversion", true);
        ENABLE_AE2_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_ae2_recipe_conversion", true);
        ENABLE_AE2CS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_ae2cs_recipe_conversion", true);
        ENABLE_AE2LT_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_ae2lt_recipe_conversion", true);
        ENABLE_DATA_ENERGISTICS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_data_energistics_recipe_conversion", true);
        ENABLE_EXTENDED_AE_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_extendedae_recipe_conversion", true);
        ENABLE_NEO_ECO_AE_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_neo_eco_ae_recipe_conversion", true);
        COMMON_BUILDER.pop();

        COMMON_BUILDER.translation("useless_mod.configuration.advanced_alloy_furnace.recipe_conversion.farmers_delight")
                .push("farmers_delight");
        ENABLE_BARBEQUES_DELIGHT_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_barbequesdelight_recipe_conversion", true);
        ENABLE_BREWIN_AND_CHEWIN_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_brewinandchewin_recipe_conversion", true);
        ENABLE_CASUALNESS_DELIGHT_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_casualnessdelight_recipe_conversion", true);
        ENABLE_CRABBERS_DELIGHT_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_crabbersdelight_recipe_conversion", true);
        ENABLE_EXPANDED_DELIGHT_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_expandeddelight_recipe_conversion", true);
        ENABLE_EXTRA_DELIGHT_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_extradelight_recipe_conversion", true);
        ENABLE_FARMERS_DELIGHT_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_farmersdelight_recipe_conversion", true);
        ENABLE_NOMADS_DELIGHT_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_nomadsdelight_recipe_conversion", true);
        ENABLE_UBES_DELIGHT_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_ubesdelight_recipe_conversion", true);
        ENABLE_YOUKAI_HOMECOMING_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_youkaishomecoming_recipe_conversion", true);
        COMMON_BUILDER.pop();

        // Just Dire Things 及其附属独立成组，与 AE、Mekanism 的分组方式保持一致
        COMMON_BUILDER.translation("useless_mod.configuration.advanced_alloy_furnace.recipe_conversion.justdirethings")
                .push("justdirethings");
        ENABLE_JDTE_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_jdte_recipe_conversion", true);
        ENABLE_JUSTDIRETHINGS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_justdirethings_recipe_conversion", true);
        COMMON_BUILDER.pop();

        COMMON_BUILDER.translation("useless_mod.configuration.advanced_alloy_furnace.recipe_conversion.kaleidoscope")
                .push("kaleidoscope");
        ENABLE_KALEIDOSCOPE_COOKERY_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_kaleidoscope_cookery_recipe_conversion", true);
        ENABLE_KALEIDOSCOPE_GRILLING_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_kaleidoscope_grilling_recipe_conversion", true);
        ENABLE_KALEIDOSCOPE_TAVERN_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_kaleidoscope_tavern_recipe_conversion", true);
        COMMON_BUILDER.pop();

        COMMON_BUILDER.translation("useless_mod.configuration.advanced_alloy_furnace.recipe_conversion.mekanism")
                .push("mekanism");
        // AppMek 属 Mekanism 家族：其配方转换开关归入本分组，避免落在 AE 分组下造成误导
        ENABLE_APP_MEK_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_appmek_recipe_conversion", true);
        ENABLE_MEKANISM_GENERATORS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_mekanism_generators_recipe_conversion", true);
        ENABLE_LEGACY_METALLURGIC_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_legacy_metallurgic_item_recipe_conversion", false);
        ENABLE_MEKANISM_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_mekanism_recipe_conversion", true);
        COMMON_BUILDER.pop();

        COMMON_BUILDER.translation("useless_mod.configuration.advanced_alloy_furnace.recipe_conversion.minecraft")
                .push("minecraft");
        ENABLE_BREWING_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_brewing_recipe_conversion", true);
        ENABLE_CRAFTING_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_crafting_recipe_conversion", false);
        ENABLE_FISHING_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_fishing_recipe_conversion", true);
        ENABLE_SMELTING_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_smelting_recipe_conversion", true);
        ENABLE_VILLAGER_TRADE_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_villager_trade_recipe_conversion", true);
        COMMON_BUILDER.pop();

        COMMON_BUILDER.translation("useless_mod.configuration.advanced_alloy_furnace.recipe_conversion.other")
                .push("other");
        ENABLE_ACTUALLY_ADDITIONS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_actually_additions_recipe_conversion", true);
        ENABLE_APOTHIC_FLUX_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_apothic_flux_recipe_conversion", true);
        ENABLE_FLUX_NETWORKS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_fluxnetworks_recipe_conversion", true);
        ENABLE_APOTHEOSIS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_apotheosis_recipe_conversion", true);
        ENABLE_LYCHEE_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_lychee_recipe_conversion", true);
        ENABLE_ASTRAL_SORCERY_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_astralsorcery_recipe_conversion", true);
        ENABLE_ARS_NOUVEAU_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_ars_nouveau_recipe_conversion", true);
        ENABLE_BOTANY_POTS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_botany_pots_recipe_conversion", true);
        ENABLE_EX_DEORUM_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_exdeorum_recipe_conversion", true);
        ENABLE_ANVILCRAFT_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_anvilcraft_recipe_conversion", true);
        ENABLE_AVARITIA_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_avaritia_recipe_conversion", true);
        ENABLE_BIG_REACTORS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_bigreactors_recipe_conversion", true);
        ENABLE_CREATE_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_create_recipe_conversion", true);
        ENABLE_TCONSTRUCT_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_tconstruct_recipe_conversion", true);
        ENABLE_DRACONIC_EVOLUTION_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_draconic_evolution_recipe_conversion", true);
        ENABLE_ENDER_IO_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_ender_io_recipe_conversion", true);
        ENABLE_EXTENDED_CRAFTING_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_extended_crafting_recipe_conversion", true);
        ENABLE_FORBIDDEN_ARCANUS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_forbidden_arcanus_recipe_conversion", true);
        ENABLE_HOSTILE_NETWORKS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_hostilenetworks_recipe_conversion", true);
        ENABLE_IMMERSIVE_ENGINEERING_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_immersiveengineering_recipe_conversion", true);
        ENABLE_THERMAL_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_thermal_recipe_conversion", true);
        ENABLE_BLOOD_MAGIC_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_blood_magic_recipe_conversion", true);
        ENABLE_EMBERS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_embers_recipe_conversion", true);
        ENABLE_INDUSTRIAL_FOREGOING_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_industrial_foregoing_recipe_conversion", true);
        ENABLE_IRONS_SPELLBOOKS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_irons_spellbooks_recipe_conversion", true);
        ENABLE_MALUM_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_malum_recipe_conversion", true);
        ENABLE_MODERN_INDUSTRIALIZATION_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_modern_industrialization_recipe_conversion", true);
        ENABLE_MYSTICAL_AGRICULTURE_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_mystical_agriculture_recipe_conversion", true);
        ENABLE_NATURES_AURA_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_natures_aura_recipe_conversion", true);
        ENABLE_NEOVITAE_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_neovitae_recipe_conversion", true);
        ENABLE_OCCULTISM_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_occultism_recipe_conversion", true);
        ENABLE_ORITECH_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_oritech_recipe_conversion", true);
        ENABLE_PNEUMATICCRAFT_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_pneumaticcraft_recipe_conversion", true);
        ENABLE_POWAH_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_powah_recipe_conversion", true);
        ENABLE_PRODUCTIVE_BEES_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_productive_bees_recipe_conversion", true);
        ENABLE_SUMMONING_RITUALS_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_summoningrituals_recipe_conversion", true);
        ENABLE_UFO_RECIPE_CONVERSION = defineRecipeConversionOption(
                "enable_ufo_recipe_conversion", true);
        COMMON_BUILDER.pop();

        // Options for adapters excluded by gradle/forge1201-pack-profile.json stay in the
        // spec for cross-pack config compatibility; the registry skips their absent classes.
        RECIPE_CONVERSION_OPTIONS = Map.ofEntries(
                Map.entry("thermal", ENABLE_THERMAL_RECIPE_CONVERSION),
                Map.entry("bloodmagic", ENABLE_BLOOD_MAGIC_RECIPE_CONVERSION),
                Map.entry("embers", ENABLE_EMBERS_RECIPE_CONVERSION),
                Map.entry("mekanism_legacy_items", ENABLE_LEGACY_METALLURGIC_RECIPE_CONVERSION),
                Map.entry("actuallyadditions", ENABLE_ACTUALLY_ADDITIONS_RECIPE_CONVERSION),
                Map.entry("advanced_ae", ENABLE_ADVANCED_AE_RECIPE_CONVERSION),
                Map.entry("ae2", ENABLE_AE2_RECIPE_CONVERSION),
                Map.entry("ae2cs", ENABLE_AE2CS_RECIPE_CONVERSION),
                Map.entry("ae2lt", ENABLE_AE2LT_RECIPE_CONVERSION),
                Map.entry("apotheosis", ENABLE_APOTHEOSIS_RECIPE_CONVERSION),
                Map.entry("apothic_flux", ENABLE_APOTHIC_FLUX_RECIPE_CONVERSION),
                Map.entry("appmek", ENABLE_APP_MEK_RECIPE_CONVERSION),
                Map.entry("ars_nouveau", ENABLE_ARS_NOUVEAU_RECIPE_CONVERSION),
                Map.entry("astralsorcery", ENABLE_ASTRAL_SORCERY_RECIPE_CONVERSION),
                Map.entry("avaritia", ENABLE_AVARITIA_RECIPE_CONVERSION),
                Map.entry("barbequesdelight", ENABLE_BARBEQUES_DELIGHT_RECIPE_CONVERSION),
                Map.entry("bigreactors", ENABLE_BIG_REACTORS_RECIPE_CONVERSION),
                Map.entry("botanypots", ENABLE_BOTANY_POTS_RECIPE_CONVERSION),
                Map.entry("exdeorum", ENABLE_EX_DEORUM_RECIPE_CONVERSION),
                Map.entry("anvilcraft", ENABLE_ANVILCRAFT_RECIPE_CONVERSION),
                Map.entry("brewinandchewin", ENABLE_BREWIN_AND_CHEWIN_RECIPE_CONVERSION),
                Map.entry("casualnessdelight", ENABLE_CASUALNESS_DELIGHT_RECIPE_CONVERSION),
                Map.entry("casualness_delight", ENABLE_CASUALNESS_DELIGHT_RECIPE_CONVERSION),
                Map.entry("crabbersdelight", ENABLE_CRABBERS_DELIGHT_RECIPE_CONVERSION),
                Map.entry("create", ENABLE_CREATE_RECIPE_CONVERSION),
                Map.entry("tconstruct", ENABLE_TCONSTRUCT_RECIPE_CONVERSION),
                Map.entry("data_energistics", ENABLE_DATA_ENERGISTICS_RECIPE_CONVERSION),
                Map.entry("draconicevolution", ENABLE_DRACONIC_EVOLUTION_RECIPE_CONVERSION),
                Map.entry("enderio", ENABLE_ENDER_IO_RECIPE_CONVERSION),
                Map.entry("expandeddelight", ENABLE_EXPANDED_DELIGHT_RECIPE_CONVERSION),
                Map.entry("expatternprovider", ENABLE_EXTENDED_AE_RECIPE_CONVERSION),
                Map.entry("extendedcrafting", ENABLE_EXTENDED_CRAFTING_RECIPE_CONVERSION),
                Map.entry("extradelight", ENABLE_EXTRA_DELIGHT_RECIPE_CONVERSION),
                Map.entry("farmersdelight", ENABLE_FARMERS_DELIGHT_RECIPE_CONVERSION),
                Map.entry("forbidden_arcanus", ENABLE_FORBIDDEN_ARCANUS_RECIPE_CONVERSION),
                Map.entry("fluxnetworks", ENABLE_FLUX_NETWORKS_RECIPE_CONVERSION),
                Map.entry("hostilenetworks", ENABLE_HOSTILE_NETWORKS_RECIPE_CONVERSION),
                Map.entry("immersiveengineering", ENABLE_IMMERSIVE_ENGINEERING_RECIPE_CONVERSION),
                Map.entry("industrialforegoing", ENABLE_INDUSTRIAL_FOREGOING_RECIPE_CONVERSION),
                Map.entry("irons_spellbooks", ENABLE_IRONS_SPELLBOOKS_RECIPE_CONVERSION),
                Map.entry("jdte", ENABLE_JDTE_RECIPE_CONVERSION),
                Map.entry("justdirethings", ENABLE_JUSTDIRETHINGS_RECIPE_CONVERSION),
                Map.entry("kaleidoscope_cookery", ENABLE_KALEIDOSCOPE_COOKERY_RECIPE_CONVERSION),
                Map.entry("kaleidoscope_grilling", ENABLE_KALEIDOSCOPE_GRILLING_RECIPE_CONVERSION),
                Map.entry("kaleidoscope_tavern", ENABLE_KALEIDOSCOPE_TAVERN_RECIPE_CONVERSION),
                Map.entry("lychee", ENABLE_LYCHEE_RECIPE_CONVERSION),
                Map.entry("malum", ENABLE_MALUM_RECIPE_CONVERSION),
                Map.entry("mekanism", ENABLE_MEKANISM_RECIPE_CONVERSION),
                Map.entry("mekanismgenerators", ENABLE_MEKANISM_GENERATORS_RECIPE_CONVERSION),
                Map.entry("minecraft_fishing", ENABLE_FISHING_RECIPE_CONVERSION),
                Map.entry("modern_industrialization", ENABLE_MODERN_INDUSTRIALIZATION_RECIPE_CONVERSION),
                Map.entry("mysticalagriculture", ENABLE_MYSTICAL_AGRICULTURE_RECIPE_CONVERSION),
                Map.entry("naturesaura", ENABLE_NATURES_AURA_RECIPE_CONVERSION),
                Map.entry("neoecoae", ENABLE_NEO_ECO_AE_RECIPE_CONVERSION),
                Map.entry("neovitae", ENABLE_NEOVITAE_RECIPE_CONVERSION),
                Map.entry("nomads_delight", ENABLE_NOMADS_DELIGHT_RECIPE_CONVERSION),
                Map.entry("nomadsdelight", ENABLE_NOMADS_DELIGHT_RECIPE_CONVERSION),
                Map.entry("occultism", ENABLE_OCCULTISM_RECIPE_CONVERSION),
                Map.entry("oritech", ENABLE_ORITECH_RECIPE_CONVERSION),
                Map.entry("pneumaticcraft", ENABLE_PNEUMATICCRAFT_RECIPE_CONVERSION),
                Map.entry("powah", ENABLE_POWAH_RECIPE_CONVERSION),
                Map.entry("productivebees", ENABLE_PRODUCTIVE_BEES_RECIPE_CONVERSION),
                Map.entry("summoningrituals", ENABLE_SUMMONING_RITUALS_RECIPE_CONVERSION),
                Map.entry("ubesdelight", ENABLE_UBES_DELIGHT_RECIPE_CONVERSION),
                Map.entry("ufo", ENABLE_UFO_RECIPE_CONVERSION),
                Map.entry("youkaisfeasts", ENABLE_YOUKAI_HOMECOMING_RECIPE_CONVERSION),
                Map.entry("youkaishomecoming", ENABLE_YOUKAI_HOMECOMING_RECIPE_CONVERSION));
        COMMON_BUILDER.pop();
        COMMON_BUILDER.pop();

        com.sorrowmist.useless.core.config.ThermalConfig.define(COMMON_BUILDER);
        COMMON_SPEC = COMMON_BUILDER.build();
        CLIENT_SPEC = CLIENT_BUILDER.build();
        SERVER_SPEC = SERVER_BUILDER.build();
    }

    private static ForgeConfigSpec.BooleanValue defineRecipeConversionOption(
            String key, boolean defaultValue) {
        return COMMON_BUILDER
                .comment("是否启用该配方来源的配方转换", "修改后重启游戏生效")
                .translation("useless_mod.configuration." + key)
                .define(key, defaultValue);
    }

    // 获取配置值方法
    private static List<String> defaultCustomPotionEffects() {
        return List.of(
                "minecraft:saturation,1",
                "minecraft:regeneration,6",
                "minecraft:night_vision,1",
                "minecraft:fire_resistance,1",
                "minecraft:water_breathing,1",
                "minecraft:resistance,6"
        );
    }

    private static List<String> defaultBeefCaptureStripKeys() {
        return List.of(
                "NeoForgeData.Temperature",
                "NeoForgeData.naturesaura:time_alive",
                "NeoForgeData.BalmData",
                "KubeJSPersistentData.senescence",
                "KubeJSPersistentData.isSenescent",
                "KubeJSPersistentData.original_max_health"
        );
    }

    private static List<String> defaultBeefCaptureStripAttachmentNamespaces() {
        return List.of("cold_sweat", "malum", "blueflame");
    }

    private static boolean isValidCustomPotionEffectEntry(Object entry) {
        if (!(entry instanceof String value)) {
            return false;
        }

        String[] parts = value.split(",", -1);
        if (parts.length != 2 || ResourceLocation.tryParse(parts[0].trim()) == null) {
            return false;
        }

        try {
            return Integer.parseInt(parts[1].trim()) > 0;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    private static boolean isValidFurnaceRecipeTierRuleEntry(Object entry) {
        return AlloyFurnaceTierRules.isValidEntry(entry);
    }

    private static List<String> defaultAE2GiftPackageItems() {
        List<String> items = new ArrayList<>();
        items.add("ae2:creative_energy_cell,1");
        items.add("ae2:fluix_covered_cable,64");
        items.add("ae2:wireless_access_point,1");
        items.add("ae2:wireless_booster,64");
        items.add("ae2:wireless_crafting_terminal,1");
        items.add("ae2:crafting_terminal,1");

        if (ModList.get().isLoaded("extendedae_plus")) {
            items.add("extendedae_plus:infinity_biginteger_cell,1");
        } else {
            items.add("ae2:item_storage_cell_256k,8");
        }

        if (ModList.get().isLoaded("expatternprovider")) {
            items.add("expatternprovider:ex_drive,1");
        } else {
            items.add("ae2:drive,1");
        }

        if (ModList.get().isLoaded("ae2wtlib")) {
            items.add("ae2wtlib:quantum_bridge_card,1");
            items.add("ae2:quantum_ring,8");
            items.add("ae2:quantum_link,1");
            items.add("ae2:quantum_entangled_singularity,2");
        }

        return List.copyOf(items);
    }

    private static boolean isValidAE2GiftPackageEntry(Object entry) {
        if (!(entry instanceof String value)) {
            return false;
        }

        String[] parts = value.split(",", -1);
        if (parts.length != 2 || ResourceLocation.tryParse(parts[0].trim()) == null) {
            return false;
        }

        try {
            return Integer.parseInt(parts[1].trim()) > 0;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    public static int getBotanyPotGrowthMultiplier() {
        return getConfigValue(BOTANY_POT_GROWTH_MULTIPLIER);
    }

    public static boolean shouldEnableBotanyPotRendering() {
        return getConfigValue(ENABLE_BOTANY_POT_RENDERING);
    }

    public static int getMatrixPatternCount() {
        return getConfigValue(MATRIX_PATTERN_COUNT);
    }

    public static int getTimeMultiplier() {
        return getConfigValue(TIME_MULTIPLIER);
    }

    public static int getElectricityMultiplier() {
        return getConfigValue(ELECTRICITY_MULTIPLIER);
    }

    public static int getChainMiningMaxBlocks() {
        return getConfigValue(CHAIN_MINING_MAX_BLOCKS);
    }

    public static int getCapacityMultiplier() {
        return getConfigValue(CAPACITY_MULTIPLIER);
    }

    public static boolean isUpgradeCountModificationEnabled() {
        return getConfigValue(ENABLE_UPGRADE_COUNT_MODIFICATION);
    }

    public static int getMaxUpgrade() {
        return getConfigValue(MAX_UPGRADE);
    }

    /** Returns the loaded max_upgrade, or null while the server config is not available yet. */
    public static Integer getLoadedMaxUpgrade() {
        return SERVER_SPEC.isLoaded() ? MAX_UPGRADE.get() : null;
    }

    // 万象炉AE网络抽电配置
    public static boolean isFurnaceDrawAppfluxEnergyEnabled() {
        return getConfigValue(FURNACE_DRAW_APPFLUX_ENERGY);
    }

    public static boolean isFurnaceDrawAeEnergyEnabled() {
        return getConfigValue(FURNACE_DRAW_AE_ENERGY);
    }

    public static List<String> getFurnaceRecipeTierRules() {
        return readConfigList(FURNACE_RECIPE_TIER_RULES);
    }

    public static int getAdvancedAlloyFurnaceTierThreads(int tier) {
        return getConfigValue(FURNACE_TIER_THREADS[Math.max(0, Math.min(10, tier))]);
    }

    /** 万象炉 AE 批次成熟等待窗口（tick）；0 表示推送即刻投入执行 */
    public static int getAdvancedAlloyFurnaceAeBatchRipeTicks() {
        return Math.max(0, getConfigValue(FURNACE_AE_BATCH_RIPE_TICKS));
    }

    /**
     * 万象炉每 tick 的产物回网时间预算（毫秒）。
     *
     * <p>它直接决定可持续合成速度：AE2 存储接口单次只能写一个 long 分段，产物必须逐段插入，
     * 所以每 tick 能插多少次就决定了能跑多快。</p>
     */
    public static int getAdvancedAlloyFurnaceAeOutputReturnBudgetMillis() {
        return Math.max(1, getConfigValue(FURNACE_AE_OUTPUT_RETURN_BUDGET_MILLIS));
    }

    /**
     * 是否解除「材料窗口」对单批规模的限制。
     *
     * <p>开启后 {@code maximumWindowedCount} 返回哨兵值，单批规模只受产物交付能力约束。</p>
     */
    public static boolean isFurnaceAeUnlimitedBigintParallelism() {
        return getConfigValue(FURNACE_AE_UNLIMITED_BIGINT_PARALLELISM);
    }

    public static int getAdvancedAlloyFurnaceCatalystParallel(int tier) {
        return getConfigValue(CATALYST_TIER_PARALLEL[Math.max(0, Math.min(9, tier))]);
    }

    public static int getAdvancedAlloyFurnaceCatalystEnergyDivisor(int tier) {
        return getConfigValue(CATALYST_TIER_ENERGY_DIVISOR[Math.max(0, Math.min(9, tier))]);
    }

    public static double getAdvancedAlloyFurnaceCatalystTimeMultiplier(int tier) {
        return getConfigValue(CATALYST_TIER_TIME_MULTIPLIER[Math.max(0, Math.min(9, tier))]);
    }

    public static int getOmniversalCoilThreads(int tier) {
        return getConfigValue(OMNIVERSAL_COIL_TIER_THREADS[Math.max(1, Math.min(9, tier)) - 1]);
    }

    public static long getOmniversalCoilSingleTaskParallel(int tier) {
        return getConfigValue(OMNIVERSAL_COIL_TIER_PARALLEL[Math.max(1, Math.min(9, tier)) - 1]);
    }

    public static int getOmniversalCoilEnergyDivisor(int tier) {
        return getConfigValue(OMNIVERSAL_COIL_TIER_ENERGY_DIVISOR[Math.max(1, Math.min(9, tier)) - 1]);
    }

    public static double getOmniversalCoilTimeMultiplier(int tier) {
        return getConfigValue(OMNIVERSAL_COIL_TIER_TIME_MULTIPLIER[Math.max(1, Math.min(9, tier)) - 1]);
    }

    public static boolean isUpdateCheckerEnabled() { return getConfigValue(ENABLE_UPDATE_CHECKER); }

    public static int getOmniversalCoilAshSuppression(int tier) {
        return tier >= 10 ? getConfigValue(OMNIVERSAL_USEFUL_TIER_ASH_SUPPRESSION)
                : getConfigValue(OMNIVERSAL_COIL_TIER_ASH_SUPPRESSION[Math.max(1, tier) - 1]);
    }

    public static boolean isAshFullBlockingWork() { return getConfigValue(OMNIVERSAL_ASH_FULL_BLOCKS_WORK); }
    public static boolean isAshToxicEnabled() { return getConfigValue(OMNIVERSAL_ASH_TOXIC_ENABLED); }
    public static int getAshToxicMaxChancePermille() { return getConfigValue(OMNIVERSAL_ASH_TOXIC_MAX_CHANCE); }
    public static double getAshToxicRadius() { return getConfigValue(OMNIVERSAL_ASH_TOXIC_RADIUS); }
    public static int getAshToxicDurationSeconds() { return getConfigValue(OMNIVERSAL_ASH_TOXIC_DURATION); }

    public static int getOmniversalUsefulTierThreads() {
        return getConfigValue(OMNIVERSAL_USEFUL_TIER_THREADS);
    }

    public static boolean isCraftingRecipeConversionEnabled() {
        return getConfigValue(ENABLE_CRAFTING_RECIPE_CONVERSION);
    }

    public static boolean isSmeltingRecipeConversionEnabled() {
        return getConfigValue(ENABLE_SMELTING_RECIPE_CONVERSION);
    }

    public static boolean isBrewingRecipeConversionEnabled() {
        return getConfigValue(ENABLE_BREWING_RECIPE_CONVERSION);
    }

    public static boolean isVillagerTradeRecipeConversionEnabled() {
        return getConfigValue(ENABLE_VILLAGER_TRADE_RECIPE_CONVERSION);
    }

    public static boolean isFishingRecipeConversionEnabled() {
        return getConfigValue(ENABLE_FISHING_RECIPE_CONVERSION);
    }

    public static boolean isRecipeConversionEnabled(String sourceId) {
        ForgeConfigSpec.BooleanValue option = RECIPE_CONVERSION_OPTIONS.get(sourceId);
        return option == null || getConfigValue(option);
    }

    public static int getOmniversalPatternSlots() {
        return normalizeInventorySlots(getConfigValue(OMNIVERSAL_PATTERN_SLOTS));
    }

    public static int getOmniversalMoldSlots() {
        return normalizeInventorySlots(getConfigValue(OMNIVERSAL_MOLD_SLOTS));
    }

    public static int getOmniversalPassivePatternSlots() {
        return Math.max(1, Math.min(4096, getConfigValue(OMNIVERSAL_PASSIVE_PATTERN_SLOTS)));
    }

    public static int getOmniversalDecodeCacheCapacity() {
        return Math.max(64, Math.min(16384, getConfigValue(OMNIVERSAL_DECODE_CACHE_CAPACITY)));
    }

    /**
     * 万象样板编码后是否自动上传到同网格的样板总成。
     *
     * <p>关闭时样板保留在编码终端内，由玩家自行取出，行为与引入上传功能之前一致。</p>
     */
    public static boolean isOmniversalPatternAutoUploadEnabled() {
        return getConfigValue(OMNIVERSAL_PATTERN_AUTO_UPLOAD);
    }

    public static int getOreGeneratorSlots() {
        return Math.max(1, Math.min(540, getConfigValue(ORE_GENERATOR_SLOTS)));
    }

    /**
     * 无线物流：空转的线路是否启用指数退避。
     *
     * <p>关闭后线路严格按配置周期运行，空通道也会持续产生开销。</p>
     */
    public static boolean isStaffLinkIdleBackoffEnabled() {
        return getConfigValue(STAFFLINK_IDLE_BACKOFF_ENABLED);
    }

    /**
     * 无线物流：空转退避的倍率上限（下一轮间隔最多放大到 {@code 周期 × 本值}）。
     *
     * <p>返回的是原始倍率（已夹取到 [1, 1024]）；调用方按 {@code log2} 换算成翻倍次数。
     * 非 2 的幂由调用方向下取整，不会报错。</p>
     */
    public static int getStaffLinkIdleBackoffCap() {
        return Math.max(1, Math.min(1024, getConfigValue(STAFFLINK_IDLE_BACKOFF_CAP)));
    }

    private static int normalizeInventorySlots(int value) {
        int clamped = Math.max(27, Math.min(4096, value));
        return Math.max(27, clamped / 27 * 27);
    }

    // 获取连锁挖掘范围配置
    public static int getChainMiningRangeX() {
        return getConfigValue(CHAIN_MINING_RANGE_X);
    }

    public static int getChainMiningRangeY() {
        return getConfigValue(CHAIN_MINING_RANGE_Y);
    }

    public static int getChainMiningRangeZ() {
        return getConfigValue(CHAIN_MINING_RANGE_Z);
    }

    // 获取牛排工具范围伤害配置
    public static int getBeefAoeDamageRangeX() {
        return getConfigValue(BEEF_AOE_DAMAGE_RANGE_X);
    }

    public static int getBeefAoeDamageRangeY() {
        return getConfigValue(BEEF_AOE_DAMAGE_RANGE_Y);
    }

    public static int getBeefAoeDamageRangeZ() {
        return getConfigValue(BEEF_AOE_DAMAGE_RANGE_Z);
    }

    public static int getBeefAoeDamageMaxTargets() {
        return getConfigValue(BEEF_AOE_DAMAGE_MAX_TARGETS);
    }

    // 杀戮光环结算间隔（tick）
    public static int getBeefKillAuraInterval() {
        return getConfigValue(BEEF_KILL_AURA_INTERVAL);
    }

    // 获取牛排工具范围磁力吸附配置
    public static int getBeefMagnetRangeX() {
        return getConfigValue(BEEF_MAGNET_RANGE_X);
    }

    public static int getBeefMagnetRangeY() {
        return getConfigValue(BEEF_MAGNET_RANGE_Y);
    }

    public static int getBeefMagnetRangeZ() {
        return getConfigValue(BEEF_MAGNET_RANGE_Z);
    }

    public static double getBeefToolFlightSpeed() {
        return getConfigValue(BEEF_TOOL_FLIGHT_SPEED);
    }

    // 获取牛排工具附魔等级配置
    public static int getFortuneLevel() {
        return getConfigValue(FORTUNE_LEVEL);
    }

    public static int getLootingLevel() {
        return getConfigValue(LOOTING_LEVEL);
    }

    // 获取节日掉落触发概率
    public static int getFestiveDropChance() {
        return getConfigValue(FESTIVE_DROP_CHANCE);
    }

    public static boolean shouldEnableGrassWandDrop() {
        return getConfigValue(ENABLE_GRASS_WAND_DROP);
    }

    public static double getGrassWandDropProbability() {
        return getConfigValue(GRASS_WAND_DROP_PROBABILITY);
    }

    // 获取牛排工具基础挖掘速度
    public static double getBeefToolMiningSpeed() {
        return getConfigValue(BEEF_TOOL_MINING_SPEED);
    }

    // 造化杖是否无视工具挖掘等级
    public static boolean isBeefToolIgnoresToolTier() {
        return getConfigValue(BEEF_TOOL_IGNORES_TOOL_TIER);
    }

    // 造化杖挖掘「伪不可破坏」方块时使用的名义硬度
    public static double getBeefToolPseudoHardness() {
        return getConfigValue(BEEF_TOOL_PSEUDO_HARDNESS);
    }

    // 造化杖连点模式：每个客户端 tick 触发多少次右键
    public static int getBeefAutoClickClicksPerTick() {
        return getConfigValue(BEEF_AUTOCLICK_CLICKS_PER_TICK);
    }

    public static boolean isBeefFlightInertiaCancellationEnabled() {
        return getConfigValue(BEEF_CANCEL_FLIGHT_INERTIA);
    }

    public static void setBeefFlightInertiaCancellationEnabled(boolean enabled) {
        BEEF_CANCEL_FLIGHT_INERTIA.set(enabled);
        CLIENT_SPEC.save();
    }

    public static double getBeefToolEntityInteractionRange() {
        return getConfigValue(BEEF_TOOL_ENTITY_INTERACTION_RANGE);
    }

    public static double getBeefToolBlockInteractionRange() {
        return getConfigValue(BEEF_TOOL_BLOCK_INTERACTION_RANGE);
    }

    // 造化杖短距闪现的最大距离（格）
    public static int getBeefShortTeleportRange() {
        return getConfigValue(BEEF_SHORT_TELEPORT_RANGE);
    }

    public static int getBeefConstructionWandBuildLimit() {
        return getConfigValue(BEEF_CONSTRUCTION_WAND_BUILD_LIMIT);
    }

    public static int getBeefConstructionWandAngelLimit() {
        return getConfigValue(BEEF_CONSTRUCTION_WAND_ANGEL_LIMIT);
    }

    public static int getBeefConstructionWandDestructionLimit() {
        return getConfigValue(BEEF_CONSTRUCTION_WAND_DESTRUCTION_LIMIT);
    }

    public static List<String> getBeefToolForceMiningBlacklist() {
        return readConfigList(BEEF_TOOL_FORCE_MINING_BLACKLIST);
    }

    public static List<String> getAE2GiftPackageItems() {
        return resolveAE2GiftPackageItems(readConfigList(AE2_GIFT_PACKAGE_ITEMS));
    }

    /**
     * Upgrades the automatic fallback entries from older server configs when an
     * AE2 addon is installed after the config was first created. Explicit custom
     * entries are left untouched.
     */
    private static List<String> resolveAE2GiftPackageItems(List<String> configured) {
        if (configured.isEmpty()) {
            return configured;
        }

        List<String> resolved = new ArrayList<>(configured);
        if (ModList.get().isLoaded("extendedae_plus")) {
            replaceLegacyAE2GiftStorageCells(resolved);
        }
        if (ModList.get().isLoaded("expatternprovider")) {
            replaceLegacyAE2GiftEntry(resolved,
                    "ae2:drive", 1,
                    "expatternprovider:ex_drive,1");
        }

        return List.copyOf(resolved);
    }

    private static void replaceLegacyAE2GiftStorageCells(List<String> entries) {
        String replacement = "extendedae_plus:infinity_biginteger_cell,1";
        if (containsAE2GiftItem(entries, "extendedae_plus:infinity_biginteger_cell")) {
            return;
        }

        int firstLegacyEntry = -1;
        for (int index = 0; index < entries.size(); index++) {
            String entry = entries.get(index);
            if (entry == null) {
                continue;
            }

            String[] parts = entry.split(",", -1);
            if (parts.length != 2 || !"ae2:item_storage_cell_256k".equals(parts[0].trim())) {
                continue;
            }

            if (parsePositiveInteger(parts[1].trim()) != 8) {
                continue;
            }
            if (firstLegacyEntry < 0) {
                firstLegacyEntry = index;
            }
        }

        if (firstLegacyEntry < 0) {
            return;
        }

        for (int index = entries.size() - 1; index >= 0; index--) {
            String entry = entries.get(index);
            if (entry == null) {
                continue;
            }

            String[] parts = entry.split(",", -1);
            if (parts.length == 2
                    && "ae2:item_storage_cell_256k".equals(parts[0].trim())
                    && parsePositiveInteger(parts[1].trim()) == 8) {
                entries.remove(index);
            }
        }
        entries.add(firstLegacyEntry, replacement);
    }

    private static void replaceLegacyAE2GiftEntry(
            List<String> entries, String legacyItemId, int legacyCount, String replacementEntry) {
        String replacementItemId = replacementEntry.substring(0, replacementEntry.indexOf(','));
        if (containsAE2GiftItem(entries, replacementItemId)) {
            return;
        }

        for (int index = 0; index < entries.size(); index++) {
            String entry = entries.get(index);
            if (entry == null) {
                continue;
            }

            String[] parts = entry.split(",", -1);
            if (parts.length == 2
                    && legacyItemId.equals(parts[0].trim())
                    && parsePositiveInteger(parts[1].trim()) == legacyCount) {
                entries.set(index, replacementEntry);
                return;
            }
        }
    }

    private static int parsePositiveInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static boolean containsAE2GiftItem(List<String> entries, String itemId) {
        for (String entry : entries) {
            if (entry == null) {
                continue;
            }

            int separator = entry.indexOf(',');
            if (separator >= 0 && itemId.equals(entry.substring(0, separator).trim())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isBeefToolForceMiningBlockBlacklisted(ResourceLocation blockId) {
        return beefToolForceMiningBlacklistMatcher().matches(blockId);
    }

    public static List<String> getUselessDimensionFloorBlockBlacklist() {
        return readConfigList(USELESS_DIMENSION_FLOOR_BLOCK_BLACKLIST);
    }

    public static List<String> getUselessDimensionFloorBlockWhitelist() {
        return readConfigList(USELESS_DIMENSION_FLOOR_BLOCK_WHITELIST);
    }

    public static boolean isUselessDimensionFloorBlockBlacklisted(ResourceLocation blockId) {
        return uselessDimensionFloorBlockBlacklistMatcher().matches(blockId);
    }

    public static boolean isUselessDimensionFloorBlockAllowed(ResourceLocation blockId) {
        return isUselessDimensionFloorBlockAllowed(blockId,
                uselessDimensionFloorBlockBlacklistMatcher(),
                uselessDimensionFloorBlockWhitelistMatcher());
    }

    static boolean isUselessDimensionFloorBlockAllowed(
            ResourceLocation blockId,
            BlockBlacklistMatcher blacklist,
            BlockBlacklistMatcher whitelist) {
        if (blockId == null || blacklist.matches(blockId)) return false;
        return whitelist.isEmpty() || whitelist.matches(blockId);
    }

    public static List<String> getBeefToolForceKillBlacklist() {
        return splitEntityIdList(getConfigValue(BEEF_TOOL_FORCE_KILL_BLACKLIST));
    }

    public static List<String> getBeefToolForceKillNonLivingWhitelist() {
        return splitEntityIdList(getConfigValue(BEEF_TOOL_FORCE_KILL_NON_LIVING_WHITELIST));
    }

    // 获取药水效果配置
    public static boolean shouldEnablePotionEffects() {
        return getConfigValue(ENABLE_POTION_EFFECTS);
    }

    public static boolean shouldEnableFlightEffect() {
        return getConfigValue(ENABLE_FLIGHT_EFFECT);
    }

    // 获取自定义药水效果配置列表
    public static List<String> getCustomPotionEffects() {
        return readConfigList(CUSTOM_POTION_EFFECTS);
    }

    /** 生物捕捉：额外丢弃的 NBT 键路径（`容器.子键`；不含 `.` 时视为顶层键）。 */
    public static List<String> getBeefCaptureStripKeys() {
        return readConfigList(BEEF_CAPTURE_STRIP_KEYS);
    }

    /** 生物捕捉：额外丢弃的数据附件命名空间。 */
    public static List<String> getBeefCaptureStripAttachmentNamespaces() {
        return readConfigList(BEEF_CAPTURE_STRIP_ATTACHMENT_NAMESPACES);
    }

    private static List<String> splitEntityIdList(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return List.of(value.split(";"));
    }

    private static List<String> readConfigList(
            ForgeConfigSpec.ConfigValue<List<? extends String>> value) {
        List<? extends String> configured = getConfigValue(value);
        return configured == null ? List.of() : List.copyOf(configured);
    }

    private static <T> T getConfigValue(ForgeConfigSpec.ConfigValue<T> value) {
        try {
            return value.get();
        } catch (IllegalStateException ignored) {
            return value.getDefault();
        }
    }

    private static BlockBlacklistMatcher uselessDimensionFloorBlockBlacklistMatcher() {
        List<String> configured = getUselessDimensionFloorBlockBlacklist();
        if (!configured.equals(cachedUselessDimensionFloorBlockBlacklist)) {
            synchronized (ConfigManager.class) {
                if (!configured.equals(cachedUselessDimensionFloorBlockBlacklist)) {
                    uselessDimensionFloorBlockBlacklistMatcher =
                            new BlockBlacklistMatcher(configured, DIMENSION_FLOOR_BLACKLIST_NAME);
                    cachedUselessDimensionFloorBlockBlacklist = configured;
                }
            }
        }
        return uselessDimensionFloorBlockBlacklistMatcher;
    }

    private static BlockBlacklistMatcher uselessDimensionFloorBlockWhitelistMatcher() {
        List<String> configured = getUselessDimensionFloorBlockWhitelist();
        if (!configured.equals(cachedUselessDimensionFloorBlockWhitelist)) {
            synchronized (ConfigManager.class) {
                if (!configured.equals(cachedUselessDimensionFloorBlockWhitelist)) {
                    uselessDimensionFloorBlockWhitelistMatcher =
                            new BlockBlacklistMatcher(configured, DIMENSION_FLOOR_WHITELIST_NAME);
                    cachedUselessDimensionFloorBlockWhitelist = configured;
                }
            }
        }
        return uselessDimensionFloorBlockWhitelistMatcher;
    }

    private static BlockBlacklistMatcher beefToolForceMiningBlacklistMatcher() {
        List<String> configured = getBeefToolForceMiningBlacklist();
        if (!configured.equals(cachedBeefToolForceMiningBlacklist)) {
            synchronized (ConfigManager.class) {
                if (!configured.equals(cachedBeefToolForceMiningBlacklist)) {
                    beefToolForceMiningBlacklistMatcher =
                            new BlockBlacklistMatcher(configured, "beef tool force mining blacklist");
                    cachedBeefToolForceMiningBlacklist = configured;
                }
            }
        }
        return beefToolForceMiningBlacklistMatcher;
    }

}
