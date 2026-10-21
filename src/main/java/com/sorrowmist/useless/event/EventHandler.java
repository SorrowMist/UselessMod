package com.sorrowmist.useless.event;

import appeng.api.implementations.blockentities.IMEChest;
import appeng.items.tools.powered.EntropyManipulatorItem;
import com.sorrowmist.useless.UselessMod;
import com.sorrowmist.useless.client.StaffLinkClientHooks;
import com.sorrowmist.useless.content.items.BeefCraftingHandler;
import com.sorrowmist.useless.content.items.BeefMagnetHandler;
import com.sorrowmist.useless.content.items.BeefTimeAcceleration;
import com.sorrowmist.useless.content.items.EndlessBeafItem;
import com.sorrowmist.useless.content.stafflink.StaffLinkEngine;
import com.sorrowmist.useless.content.stafflink.StaffLinkTargets;
import com.sorrowmist.useless.compat.ae.AeDeviceLinker;
import com.sorrowmist.useless.compat.ae.AeEntropyTransmutationHandler;
import com.sorrowmist.useless.compat.ae.AeLinkChannelBypass;
import com.sorrowmist.useless.compat.constructionwand.ConstructionWandLogic;
import com.sorrowmist.useless.compat.create.CreateStressCompatLoader;
import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeManager;
import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeCatalog;
import com.sorrowmist.useless.content.recipe.AdapterGuards;
import com.sorrowmist.useless.content.multiblock.OmniversalFurnaceAutoBuilder;
import com.sorrowmist.useless.content.blockentities.multiblock.MultiblockAlloyFurnaceCoreBlockEntity;
import com.sorrowmist.useless.core.common.FlyEffectedHolder;
import com.sorrowmist.useless.core.component.UComponents;
import com.sorrowmist.useless.core.config.BeefToolProtectionManager;
import com.sorrowmist.useless.core.config.ConfigManager;
import com.sorrowmist.useless.core.config.ChainGroupManager;
import com.sorrowmist.useless.data.BeefToolLayout;
import com.sorrowmist.useless.data.BeefToolLayoutManager;
import com.sorrowmist.useless.network.BeefInvulnerabilitySyncPacket;
import com.sorrowmist.useless.network.BeefInvulnerabilityStatePacket;
import com.sorrowmist.useless.network.BeefToolLayoutSyncPacket;
import com.sorrowmist.useless.network.EntropyTransmutationEffectPacket;
import com.sorrowmist.useless.network.StaffLinkBindPacket;
import com.sorrowmist.useless.utils.UselessItemUtils;
import com.sorrowmist.useless.utils.mining.MiningDispatcher;
import com.sorrowmist.useless.world.dimension.UselessDimensionConfigManager;
import com.sorrowmist.useless.world.dimension.UselessDimensions;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = UselessMod.MODID)
public class EventHandler {
    private static final Set<UUID> BEEF_PROTECTED_PLAYERS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Set<UUID> BEEF_ADVANCED_STEALTH_PLAYERS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Set<Integer> CLIENT_BEEF_ADVANCED_STEALTH_ENTITY_IDS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Set<UUID> RESTORING_BEEF_PROTECTED_PLAYERS = ConcurrentHashMap.newKeySet();
    /** 本轮服务器是否已发送过配方适配器不兼容提示；服务器停止时随失败记录一起复位。 */
    private static volatile boolean RECIPE_INCOMPATIBILITY_NOTICE_SENT = false;
    /** 配方适配问题的 issue 新建页；具体参数由 {@link #buildIncompatibilityIssueUrl(List)} 拼接。 */
    private static final String ISSUE_NEW_URL = "https://github.com/SorrowMist/UselessMod/issues/new";
    /** Bug 报告表单的文件名，需与 {@code .github/ISSUE_TEMPLATE/} 下的文件保持一致。 */
    private static final String ISSUE_TEMPLATE_FILE = "bug_report.yml";

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player player && shouldApplyBeefInvulnerability(player)) {
            event.setCanceled(true);
            player.setHealth(player.getMaxHealth());
            player.clearFire();
            player.fallDistance = 0.0F;
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof Player player && hasBeefAdvancedStealthItem(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof Player player
                && hasBeefInvulnerabilityItem(player)
                && isNonBeneficialEffect(event.getEffectInstance())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof Player player && shouldApplyBeefInvulnerability(player)) {
            event.setNewDamage(0.0F);
            player.setHealth(player.getMaxHealth());
            player.clearFire();
            player.fallDistance = 0.0F;
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player && shouldApplyBeefInvulnerability(player)) {
            event.setCanceled(true);
            restoreBeefProtectedPlayer(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void onForceKillDeathObserved(LivingDeathEvent event) {
        EndlessBeafItem.observeForceKillDeath(event);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onBeefToolLivingDeath(LivingDeathEvent event) {
        if (EndlessBeafItem.handleForceKillDeath(event)) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }

        UselessItemUtils.tryCaptureSpawnEgg(event.getEntity(), player.getMainHandItem(), player);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onBeefToolMagnetDeath(LivingDeathEvent event) {
        if (EndlessBeafItem.handleForceKillMagnetDeath(event)) {
            return;
        }
        if (event.isCanceled() || !(event.getEntity().level() instanceof ServerLevel level)) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }

        ItemStack mainHandItem = player.getMainHandItem();
        if (mainHandItem.getItem() instanceof EndlessBeafItem) {
            BeefMagnetHandler.onEntityKilled(level, player, mainHandItem, event.getEntity().position());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttackEntity(AttackEntityEvent event) {
        if (event.getTarget() instanceof Player player && hasBeefAdvancedStealthItem(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(receiveCanceled = true)
    public static void onLivingDrops(LivingDropsEvent event) {
        EndlessBeafItem.observeForceKillDrops(event);
        if (event.getSource().getEntity() instanceof Player player) {
            ItemStack mainHandItem = player.getMainHandItem();
            if (mainHandItem.getItem() instanceof EndlessBeafItem) {
                UselessItemUtils.tryAddCognizantDustDrop(event, mainHandItem);
                UselessItemUtils.onLivingDrops(event, mainHandItem, player);
                UselessItemUtils.tryAddBeheadingDrop(event, mainHandItem);
            }
        }
    }

    /**
     * 造化杖的方块破坏入口。
     *
     * <p>该监听器的优先级必须高于 architectury 转发 {@code BlockEvent.BREAK} 所用的 {@code HIGH}：
     * FTB Ultimine 经该桥接注册连锁回调，其回调签名不接收事件对象，无法感知本模组的取消，
     * 一旦其先行执行便会按自身流程再破坏同一批方块并投出原版掉落，
     * 与本模组改写后的掉落并存，表现为连锁挖掘同一方块产出两份物品。</p>
     *
     * <p>同时需要接收已被取消的事件：该场景下取消由本模组自身或其它连锁模组发出，
     * 前者必须被忽略以免重复处理，后者则要求本模组放弃破坏以避免与对方争夺同一批方块。</p>
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        // 事件已被取消说明该次破坏不由本模组结算：自行发出的取消会在这里被拦下以避免递归，
        // 其它模组发出的取消同样在此让路，否则同一方块会被两套连锁逻辑各破坏一次。
        if (event.isCanceled()) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack mainHandItem = player.getMainHandItem();
        if (mainHandItem.getItem() instanceof EndlessBeafItem) {
            MiningDispatcher.dispatchBreak(event, mainHandItem, player);
        }
    }

    /**
     * 造化杖携带者的挖掘速度补偿：把原版「离地」与「水下」两处惩罚按实际大小乘回去，
     * 使飞行 / 泡水时的挖掘手感与陆上一致，而非再额外放大。
     *
     * <p>原版 {@code Player#getDigSpeed}（1.21.1 反编译确认）会对速度施加两处惩罚：</p>
     * <ul>
     *   <li>{@code !onGround()} ⇒ 速度 {@code / 5}（飞行与游泳都会命中）</li>
     *   <li>{@code isEyeInFluid(WATER)} ⇒ 速度 {@code × SUBMERGED_MINING_SPEED}（默认 0.2，即 {@code / 5}）</li>
     * </ul>
     *
     * <p>本事件在公式末尾触发，{@code getOriginalSpeed()} 已是惩罚后的值，
     * 且 {@code setNewSpeed} 会整体替换返回值、原版后续不再修正，
     * 所以此处只需把被乘进去的因子乘回来即可精确还原陆上速度。
     * 游泳时两处叠加为 {@code / 25}，旧代码固定 {@code ×5} 只补得回其中一项，
     * 表现为「游泳/潜水时比陆上慢 5 倍」。</p>
     *
     * <p>关键：离地判定必须用 {@code !player.onGround()} 对齐原版，不能用 {@code isInWater()}。
     * 后者是「身体触碰水」（{@code wasTouchingWater}），站在浅水里即为 true，
     * 而那种场景原版只有离地 {@code /5} 惩罚；若照旧无条件 {@code ×5}，
     * 就会在浅水中凭空加速。</p>
     */
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        ItemStack mainHandItem = player.getMainHandItem();
        if (!(mainHandItem.getItem() instanceof EndlessBeafItem)) return;

        // 累积「原版实际乘进速度的惩罚因子」，默认 1.0 = 无惩罚、不干预
        float penalty = 1.0F;

        // 1) 离地惩罚：原版 `!onGround()` 时速度 /5
        if (!player.onGround()) {
            penalty *= 5.0F;
        }

        // 2) 水下惩罚：原版 `isEyeInFluid(WATER)` 时速度 × SUBMERGED_MINING_SPEED。
        //    取其属性实际值而非写死 0.2，兼容改过该属性的整合包/附魔。
        if (player.isEyeInFluid(FluidTags.WATER)) {
            float submerged = (float) player.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED);
            if (submerged > 0.0F) {
                penalty /= submerged;   // 默认 0.2 ⇒ ×5
            }
        }

        if (penalty != 1.0F) {
            event.setNewSpeed(event.getOriginalSpeed() * penalty);
        }
    }

    private static final float DEFAULT_FLYING_SPEED = 0.05F;
    private static final float FLYING_SPEED_EPSILON = 1.0E-6F;
    /**
     * 游戏模式切换后，接下来这么多个 tick 内每 tick 都强制重发一次能力包。
     * <p>
     * 只补发一次是不够的：原版/NeoForge 在切换时重置 abilities，客户端收到 CHANGE_GAME_MODE 后
     * 还会通过 {@code MultiPlayerGameMode#setLocalMode} 在本地再重置一遍，而这次本地重置
     * 服务端完全不知情。留一个窗口反复对齐，才能盖住客户端那次重置。
     */
    private static final int FLIGHT_RESYNC_WINDOW = 20;
    private static final Map<UUID, Integer> FLIGHT_RESYNC_QUEUE = new ConcurrentHashMap<>();
    /**
     * 「粘滞飞行」玩家：<b>客户端自己上报正在飞行</b>的造化杖携带者。
     * <p>
     * 只要玩家还处在这个状态，服务端的 {@code flying} 就不允许被清掉。原因是实测 <b>Re-Avaritia</b> 的
     * {@code committee.nova.mods.avaritia.init.handler.AbilityHandler#updateClientServerFlight}
     * 会<b>每秒 1~2 次</b>把 {@code mayfly} / {@code flying} 一起清成 false 并回传客户端，
     * 把 NeoForge 保留的悬停（创造→生存切换）和玩家自己的起飞都冲掉。
     * <p>
     * 开关来自 {@link #onClientFlightIntent}（客户端发的 {@code ServerboundPlayerAbilitiesPacket}）：
     * 玩家落地或空中双击关飞行时客户端会上报 false，粘滞随之解除，
     * 所以<b>落地行走、普通起跳、主动关飞行都不受影响</b>；而被其它 mod 在服务端偷偷清掉的情况
     * 不经过那条上报路径，于是能被我们拉回来。
     * <p>
     * 注意不要用 {@code player.onGround()} 做落地判断：{@code handleMovePlayer} 里
     * {@code setOnGround(flag4)} 的 flag4 含 {@code !player.mayFly()}，只要 mayfly 开着，
     * 服务端 onGround 就恒为 false，粘滞将永远解除不掉。
     */
    private static final Set<UUID> STICKY_FLIGHT = ConcurrentHashMap.newKeySet();

    /** 客户端上报飞行意图时更新粘滞状态（由 {@code ServerGamePacketListenerImplFlightMixin} 调用）。 */
    public static void onClientFlightIntent(Player player, boolean flying) {
        if (flying) {
            STICKY_FLIGHT.add(player.getUUID());
        } else {
            STICKY_FLIGHT.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onPlayerChangeGameMode(PlayerEvent.PlayerChangeGameModeEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            FLIGHT_RESYNC_QUEUE.put(serverPlayer.getUUID(), FLIGHT_RESYNC_WINDOW);
            // 本事件在 changeGameModeForPlayer 之前触发，此刻读到的就是「切换前」的状态
            if (serverPlayer.getAbilities().flying) {
                STICKY_FLIGHT.add(serverPlayer.getUUID());
            }
        }
    }

    /**
     * 造化杖作为材料参与 3x3 工作台合成时，让本次产出物品变为不可破坏（无限耐久）。
     * <p>
     * 走事件而不是 mixin {@code ResultSlot}：整合包里的 FastWorkbench 用
     * {@code CraftResultSlotExt extends ResultSlot} 覆写了 {@code onTake}，注入父类会被绕过；
     * 而本事件的触发点 {@code ResultSlot#checkTakeAchievements -> EventHooks.firePlayerCraftingEvent}
     * 被 FastWorkbench 保留，因此事件路径可靠。
     */
    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        BeefCraftingHandler.applyUnbreakableToCraftResult(event.getCrafting(), event.getInventory());
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        // 飞行 / 无敌保护 / 高级潜行 / 杀戮光环都要看「身上有没有造化杖」。
        // 合并成一趟扫描，避免每 tick 把背包走三遍（详见 UselessItemUtils#scanStaff）。
        UselessItemUtils.StaffScan scan = UselessItemUtils.scanStaff(player);

        updateBeefToolFlight(player, scan.anyStaff());

        updateBeefInvulnerability(player, false, scan);

        MiningDispatcher.tickCacheUpdate(player);

        // 杀戮光环：间隔可配（服务端配置），并按玩家自身的 tickCount 错开相位，
        // 避免全服玩家在同一 tick 集中结算
        int killAuraInterval = ConfigManager.getBeefKillAuraInterval();
        if (killAuraInterval > 0 && player.tickCount % killAuraInterval == 0) {
            EndlessBeafItem.tickKillAura(player, scan.killAuraStaff());
        }
    }

    /**
     * 游戏模式切换的瞬间把飞行状态刷成目标值。
     * <p>
     * 供 {@code ServerPlayerGameModeMixin} 调用。服务端在切模式时会先按新模式重置 abilities，
     * 而紧接着 {@code ServerPlayer#setGameMode} 就会把这个状态发给客户端（能力包 A/C）。
     * 如果不在这里立刻补回去，客户端会先收到 {@code mayfly=false}，要等下一个 tick 模组的补发
     * 才恢复 —— 中间 1 帧双击空格起不了飞。在这里补掉，客户端从头到尾看不到 false。
     */
    public static void applyBeefToolFlightNow(Player player) {
        updateBeefToolFlight(player);
    }

    /**
     * 造化杖飞行状态维护。
     * <p>
     * 关键点：能力包只在「服务端状态发生变化」时才发是不够的——客户端那份 abilities 会被
     * {@link net.minecraft.client.multiplayer.MultiPlayerGameMode#setLocalMode} 单独重置，
     * 服务端不知情也就永远不会补发。所以这里每 tick 把 abilities 对齐到目标值，
     * 只要有任何一项不一致、或处在游戏模式切换后的重发窗口内，就重发一次能力包。
     */
    private static void updateBeefToolFlight(Player player) {
        updateBeefToolFlight(player, UselessItemUtils.hasTargetToolInInventory(player));
    }

    /**
     * @param hasTargetTool 玩家身上（主手 / 副手 / 快捷栏 / 主背包）是否有造化杖；
     *                      由 {@code onPlayerTick} 的合并扫描或本类的自扫提供
     */
    private static void updateBeefToolFlight(Player player, boolean hasTargetTool) {
        boolean hasItemInInventory = ConfigManager.shouldEnableFlightEffect() && hasTargetTool;

        // 创造/旁观模式自带飞行，这份能力归原版管，模组不接管也不撤销。
        // 重发窗口故意保留到离开该模式之后才开始倒数，那才是真正需要补发能力包的时机。
        if (player.isCreative() || player.isSpectator()) {
            if (hasItemInInventory) {
                FlyEffectedHolder.add(player);
            } else {
                FlyEffectedHolder.remove(player);
            }
            return;
        }

        UUID uuid = player.getUUID();
        Integer remaining = FLIGHT_RESYNC_QUEUE.get(uuid);
        boolean resyncing = remaining != null && remaining > 0;
        if (resyncing) {
            if (remaining <= 1) {
                FLIGHT_RESYNC_QUEUE.remove(uuid);
            } else {
                FLIGHT_RESYNC_QUEUE.put(uuid, remaining - 1);
            }
        }

        if (hasItemInInventory) {
            FlyEffectedHolder.add(player);
            float flightSpeed = (float) ConfigManager.getBeefToolFlightSpeed();

            // 粘滞飞行（见 STICKY_FLIGHT 注释）：只要客户端自己还报着「我在飞」，
            // 就不允许 flying 被外力（Re-Avaritia 每秒一次）清掉。
            // 玩家落地 / 主动关飞行时客户端会上报 false，粘滞随之解除。
            boolean flying = player.getAbilities().flying || STICKY_FLIGHT.contains(uuid);

            applyFlightAbilities(player, true, flying, flightSpeed, resyncing);
            return;
        }

        // 没有造化杖时只回收模组自己授予过的飞行，避免抢走其它来源的飞行能力。
        // 归属标记落在玩家持久化数据里，所以「带着模组授予的飞行离线后重登」也能正确回收。
        STICKY_FLIGHT.remove(uuid);
        if (FlyEffectedHolder.remove(player)) {
            applyFlightAbilities(player, false, false, DEFAULT_FLYING_SPEED, true);
        }
    }

    private static void applyFlightAbilities(Player player,
                                             boolean mayfly,
                                             boolean flying,
                                             float flyingSpeed,
                                             boolean forceSync) {
        Abilities abilities = player.getAbilities();
        boolean abilitiesChanged = false;
        if (abilities.mayfly != mayfly) {
            abilities.mayfly = mayfly;
            abilitiesChanged = true;
        }
        if (abilities.flying != flying) {
            abilities.flying = flying;
            abilitiesChanged = true;
        }
        if (Math.abs(abilities.getFlyingSpeed() - flyingSpeed) > FLYING_SPEED_EPSILON) {
            abilities.setFlyingSpeed(flyingSpeed);
            abilitiesChanged = true;
        }
        if (abilitiesChanged || forceSync) {
            player.onUpdateAbilities();
        }
    }

    public static void updateBeefInvulnerability(Player player) {
        updateBeefInvulnerability(player, false);
    }

    public static void updateBeefInvulnerability(Player player, boolean forceSync) {
        if (player.level().isClientSide()) {
            return;
        }

        migrateLegacyBeefInvulnerability(player);

        applyBeefInvulnerability(player, forceSync, UselessItemUtils.scanStaff(player));
    }

    /**
     * 供 {@code onPlayerTick} 使用：复用同一次 {@link UselessItemUtils#scanStaff} 的结果，
     * 避免每 tick 重复走背包。
     */
    static void updateBeefInvulnerability(Player player, boolean forceSync, UselessItemUtils.StaffScan scan) {
        if (player.level().isClientSide()) {
            return;
        }

        migrateLegacyBeefInvulnerability(player);

        applyBeefInvulnerability(player, forceSync, scan);
    }

    private static void applyBeefInvulnerability(Player player, boolean forceSync,
                                                 UselessItemUtils.StaffScan scan) {
        boolean hasItemInInventory = scan.invulnerabilityEnabled();
        boolean hasAdvancedStealth = scan.advancedStealthEnabled();
        if (hasAdvancedStealth && !hasItemInInventory) {
            // 这里会改写物品组件（把无敌开关打开），所以改完必须重新确认一次
            UselessItemUtils.enableInvulnerabilityForAdvancedStealth(player);
            hasItemInInventory = UselessItemUtils.hasInvulnerabilityEnabledTargetToolInInventory(player);
        }
        UUID uuid = player.getUUID();

        if (hasItemInInventory) {
            boolean newlyTracked = BEEF_PROTECTED_PLAYERS.add(uuid);
            claimBeefInvulnerability(player);
            if (newlyTracked) {
                clearBeefNegativeEffects(player);
            }
        } else {
            BEEF_PROTECTED_PLAYERS.remove(uuid);
            releaseBeefInvulnerability(player);
            // 关掉保护的那一刻身上若还带着火，把它扑掉：源头拦截只在保护期间生效，
            // 保护关闭后原版会继续把余火烧完，这里顺手清一次（每玩家仅一次，无每-tick 开销）。
            player.clearFire();
        }

        boolean newlyStealthTracked = hasAdvancedStealth && BEEF_ADVANCED_STEALTH_PLAYERS.add(uuid);
        boolean stealthReleased = !hasAdvancedStealth && BEEF_ADVANCED_STEALTH_PLAYERS.remove(uuid);
        if (newlyStealthTracked) {
            clearBeefAdvancedStealthState(player);
        }
        if (player instanceof ServerPlayer serverPlayer
                && (forceSync || newlyStealthTracked || stealthReleased || player.tickCount % 20 == 0)) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                    serverPlayer,
                    new BeefInvulnerabilityStatePacket(serverPlayer.getId(), hasAdvancedStealth)
            );
        }
    }

    private static void clearBeefNegativeEffects(Player player) {
        player.getActiveEffects().stream()
                .filter(EventHandler::isNonBeneficialEffect)
                .map(MobEffectInstance::getEffect)
                .toList()
                .forEach(player::removeEffect);
    }

    private static void clearBeefAdvancedStealthState(Player player) {
        if (player.level() instanceof ServerLevel serverLevel) {
            for (Entity entity : serverLevel.getAllEntities()) {
                if (entity instanceof Warden warden
                        && (warden.getTarget() == player || warden.getEntityAngryAt().orElse(null) == player)) {
                    warden.setAttackTarget(null);
                    warden.clearAnger(player);
                } else if (entity instanceof Mob mob && mob.getTarget() == player) {
                    mob.setTarget(null);
                }
            }
        }
    }

    static boolean isNonBeneficialEffect(MobEffectInstance effect) {
        return !effect.getEffect().value().isBeneficial();
    }

    private static void migrateLegacyBeefInvulnerability(Player player) {
        CompoundTag ownershipData = BeefInvulnerabilityOwnership.get(player);
        if (BeefInvulnerabilityOwnership.isMigrationComplete(ownershipData)) {
            return;
        }

        // Preserve an active ownership cycle while upgrading its metadata.
        if (BeefInvulnerabilityOwnership.isOwned(ownershipData)) {
            BeefInvulnerabilityOwnership.markMigrationComplete(ownershipData);
            return;
        }

        // Defer migration until an affected survival/adventure player carries the tool.
        if (player.isCreative()
                || player.isSpectator()
                || !UselessItemUtils.hasTargetToolInInventory(player)) {
            return;
        }

        // Old builds, including v1 ownership tracking, could leave this flag behind
        // after protection had already been released.
        if (player.isInvulnerable()) {
            player.setInvulnerable(false);
        }
        BeefInvulnerabilityOwnership.markMigrationComplete(BeefInvulnerabilityOwnership.getOrCreate(player));
    }

    private static void claimBeefInvulnerability(Player player) {
        CompoundTag ownershipData = BeefInvulnerabilityOwnership.getOrCreate(player);
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            BeefInvulnerabilityOwnership.rememberMaxHealthBase(ownershipData, maxHealth.getBaseValue());
        }
        BeefInvulnerabilityOwnership.claim(ownershipData, player.isInvulnerable());
        if (!player.isInvulnerable()) {
            player.setInvulnerable(true);
        }
    }

    private static boolean releaseBeefInvulnerability(Player player) {
        BeefInvulnerabilityOwnership.ReleaseResult result =
                BeefInvulnerabilityOwnership.release(BeefInvulnerabilityOwnership.get(player));
        if (!result.owned()) {
            return false;
        }

        player.setInvulnerable(result.previousInvulnerable());
        return true;
    }

    public static boolean shouldApplyBeefInvulnerability(Player player) {
        return !player.level().isClientSide() && hasBeefInvulnerabilityItem(player);
    }

    public static boolean isRestoringBeefProtectedPlayer(Player player) {
        return RESTORING_BEEF_PROTECTED_PLAYERS.contains(player.getUUID());
    }

    public static boolean hasBeefInvulnerabilityItem(Player player) {
        if (player.level().isClientSide()) {
            return UselessItemUtils.hasInvulnerabilityEnabledTargetToolInInventory(player);
        }
        return BEEF_PROTECTED_PLAYERS.contains(player.getUUID())
                || UselessItemUtils.hasInvulnerabilityEnabledTargetToolInInventory(player);
    }

    public static boolean hasBeefAdvancedStealthItem(Player player) {
        if (player.level().isClientSide()) {
            return CLIENT_BEEF_ADVANCED_STEALTH_ENTITY_IDS.contains(player.getId())
                    || UselessItemUtils.hasAdvancedStealthEnabledTargetToolInInventory(player);
        }
        return BEEF_ADVANCED_STEALTH_PLAYERS.contains(player.getUUID())
                || UselessItemUtils.hasAdvancedStealthEnabledTargetToolInInventory(player);
    }

    public static boolean shouldApplyBeefAdvancedStealth(Player player) {
        return !player.level().isClientSide() && hasBeefAdvancedStealthItem(player);
    }

    public static boolean hasAnyBeefAdvancedStealthPlayers() {
        return !BEEF_ADVANCED_STEALTH_PLAYERS.isEmpty()
                || !CLIENT_BEEF_ADVANCED_STEALTH_ENTITY_IDS.isEmpty();
    }

    public static void setClientBeefAdvancedStealthState(int entityId, boolean stealthEnabled) {
        if (stealthEnabled) {
            CLIENT_BEEF_ADVANCED_STEALTH_ENTITY_IDS.add(entityId);
            return;
        }
        CLIENT_BEEF_ADVANCED_STEALTH_ENTITY_IDS.remove(entityId);
    }

    public static void clearClientBeefAdvancedStealthStates() {
        CLIENT_BEEF_ADVANCED_STEALTH_ENTITY_IDS.clear();
    }

    public static void restoreBeefProtectedPlayer(Player player) {
        if (!RESTORING_BEEF_PROTECTED_PLAYERS.add(player.getUUID())) {
            return;
        }

        try {
            if (!player.level().isClientSide()) {
                BEEF_PROTECTED_PLAYERS.add(player.getUUID());
                migrateLegacyBeefInvulnerability(player);
                claimBeefInvulnerability(player);
                restoreCorruptedMaxHealth(player);
            }

            float maxHealth = player.getMaxHealth();
            if (!Float.isFinite(maxHealth) || maxHealth <= 0.0F) {
                restoreCorruptedMaxHealth(player);
                maxHealth = player.getMaxHealth();
            }
            if (!Float.isFinite(maxHealth) || maxHealth <= 0.0F) {
                return;
            }

            player.dead = false;
            player.deathTime = 0;
            player.hurtTime = 0;
            player.hurtDuration = 0;
            player.setHealth(maxHealth);
            player.setPose(Pose.STANDING);
            player.clearFire();
            player.fallDistance = 0.0F;
            if (player instanceof ServerPlayer serverPlayer) {
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                        serverPlayer,
                        new BeefInvulnerabilityStatePacket(
                                serverPlayer.getId(), BEEF_ADVANCED_STEALTH_PLAYERS.contains(serverPlayer.getUUID()))
                );
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(serverPlayer, new BeefInvulnerabilitySyncPacket(serverPlayer.getId(), maxHealth));
            }
        } finally {
            RESTORING_BEEF_PROTECTED_PLAYERS.remove(player.getUUID());
        }
    }

    private static void restoreCorruptedMaxHealth(Player player) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }

        if (Double.isFinite(maxHealth.getBaseValue()) && maxHealth.getBaseValue() > 0.0D
                && Float.isFinite(player.getMaxHealth()) && player.getMaxHealth() > 0.0F) {
            return;
        }

        maxHealth.setBaseValue(BeefInvulnerabilityOwnership.previousMaxHealthBase(
                BeefInvulnerabilityOwnership.get(player)));
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        updateBeefInvulnerability(event.getEntity(), true);
        if (event.getEntity() instanceof ServerPlayer player) {
            syncAdvancedStealthPlayersTo(player);
            GrassWandDropHandler.onPlayerLoggedIn(player);
            // 连点开关已改为客户端会话级状态（BeefAutoClicker），登录时由客户端自行重置。
            // 连锁等价组是玩家个人设置，客户端要靠它做右键连锁的本地预测，
            // 因此登录时就把整份布局下发一次（没有存档的玩家不下发，等价于无等价组）。
            BeefToolLayout layout = BeefToolLayoutManager.load(player);
            if (layout != null) {
                PacketDistributor.sendToPlayer(player, new BeefToolLayoutSyncPacket(layout.toJson()));
            }
            notifyIncompatibleRecipeMods(player);
        }
    }

    /**
     * 把本轮因版本错配被停用的兼容模组告知玩家。
     *
     * <p>只在服务器本轮第一次有玩家登录时发送一次：这类问题来自模组组合，与玩家个人无关，
     * 每个玩家登录都刷一遍只会造成重复提示。服务器停止时 {@link AdapterGuards#clearFailures()}
     * 会清空记录，因此下一局若问题已解决不会再提示。</p>
     */
    private static void notifyIncompatibleRecipeMods(ServerPlayer player) {
        if (RECIPE_INCOMPATIBILITY_NOTICE_SENT) return;
        RECIPE_INCOMPATIBILITY_NOTICE_SENT = true;
        List<String> modNames = AdapterGuards.disabledModNames();
        if (modNames.isEmpty()) return;

        // 兼容说明只能约束已知版本，玩家装到未覆盖的版本时仍需人工反馈，因此附上预填好现场信息的 issue 入口。
        Style linkStyle = Style.EMPTY
                .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL,
                        buildIncompatibilityIssueUrl(AdapterGuards.disabledMods())))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        Component.translatable("message.useless_mod.recipe.incompatible.issue.hover")))
                .applyFormat(ChatFormatting.UNDERLINE)
                .applyFormat(ChatFormatting.GREEN);

        MutableComponent message = Component.translatable(
                "message.useless_mod.recipe.incompatible",
                Component.translatableWithFallback("useless_mod.name", currentModDisplayName()),
                String.join(", ", modNames),
                Component.translatable("message.useless_mod.recipe.incompatible.issue").setStyle(linkStyle));
        player.displayClientMessage(message, false);
    }

    /** 本模组的展示名，用于提示中明确指代；元数据缺失时退回 modid。 */
    private static String currentModDisplayName() {
        try {
            return ModList.get().getModContainerById(UselessMod.MODID)
                    .map(container -> container.getModInfo().getDisplayName())
                    .orElse(UselessMod.MODID);
        } catch (RuntimeException | LinkageError exception) {
            return UselessMod.MODID;
        }
    }

    /**
     * 构造指向 Bug 报告表单的 issue 新建链接，并预填现场信息。
     *
     * <p>必须带上 {@code template} 参数：仓库关闭了空白 issue，只有走表单才符合模板要求。
     * 表单中只有 input / textarea 类型支持 URL 预填，下拉框与复选框会被忽略，因此这里只填
     * {@code mod-version} 与 {@code other-mods} 两个文本字段；不兼容模组列表与本模组、游戏、
     * 加载器的版本都放进 {@code other-mods}，玩家只需补日志链接。</p>
     */
    private static String buildIncompatibilityIssueUrl(List<String> modIds) {
        StringBuilder otherMods = new StringBuilder();
        for (String modId : modIds) {
            otherMods.append("- ").append(modId).append(' ').append(modVersion(modId)).append('\n');
        }
        otherMods.append('\n')
                .append("Minecraft ").append(modVersion("minecraft"))
                .append(" / UselessMod ").append(modVersion(UselessMod.MODID))
                .append(" / NeoForge ").append(modVersion("neoforge"));

        String title = "[Bug] 配方适配器不兼容：" + String.join(", ", modIds);
        return ISSUE_NEW_URL
                + "?template=" + ISSUE_TEMPLATE_FILE
                + "&title=" + URLEncoder.encode(title, StandardCharsets.UTF_8)
                + "&mod-version=" + URLEncoder.encode(modVersion(UselessMod.MODID), StandardCharsets.UTF_8)
                + "&other-mods=" + URLEncoder.encode(otherMods.toString(), StandardCharsets.UTF_8);
    }

    /** 取模组版本号；模组缺失或元数据异常时返回占位文本，不影响提示发送。 */
    private static String modVersion(String modId) {
        try {
            return ModList.get().getModContainerById(modId)
                    .map(container -> container.getModInfo().getVersion().toString())
                    .orElse("未知");
        } catch (RuntimeException | LinkageError exception) {
            return "未知";
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        updateBeefInvulnerability(event.getEntity(), true);
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        updateBeefInvulnerability(event.getEntity(), true);
    }

    @SubscribeEvent
    public static void onPlayerStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer trackingPlayer)
                || !(event.getTarget() instanceof ServerPlayer target)
                || !shouldApplyBeefAdvancedStealth(target)) {
            return;
        }

        sendAdvancedStealthState(trackingPlayer, target);
    }

    private static void syncAdvancedStealthPlayersTo(ServerPlayer viewer) {
        for (ServerPlayer target : viewer.serverLevel().players()) {
            if (target != viewer && shouldApplyBeefAdvancedStealth(target)) {
                sendAdvancedStealthState(viewer, target);
            }
        }
    }

    private static void sendAdvancedStealthState(ServerPlayer viewer, ServerPlayer target) {
        PacketDistributor.sendToPlayer(
                viewer,
                new BeefInvulnerabilityStatePacket(target.getId(), true)
        );
    }

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level
                && UselessDimensions.isUselessDimension(level.dimension())) {
            UselessDimensionConfigManager.apply(level);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        BEEF_PROTECTED_PLAYERS.remove(event.getEntity().getUUID());
        BEEF_ADVANCED_STEALTH_PLAYERS.remove(event.getEntity().getUUID());
        // 玩家在创造模式下离线时，飞行重发窗口不会开始倒数，故在此一并清除
        FLIGHT_RESYNC_QUEUE.remove(event.getEntity().getUUID());
        STICKY_FLIGHT.remove(event.getEntity().getUUID());
        if (event.getEntity() instanceof ServerPlayer player) {
            GrassWandDropHandler.onPlayerLoggedOut(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onBlockInteract(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof EndlessBeafItem)) return;
        if (event.isCanceled() || ConstructionWandLogic.isEnabled(stack)) return;

        Player player = event.getEntity();
        if (BeefTimeAcceleration.shouldBlockOtherRightClick(stack, player)) return;
        if (!player.isShiftKeyDown()) return;

        Level world = event.getLevel();
        BlockPos pos = event.getPos();
        BlockEntity be = world.getBlockEntity(pos);
        if (be == null) return;

        if (be instanceof MultiblockAlloyFurnaceCoreBlockEntity) {
            if (!world.isClientSide && player instanceof ServerPlayer serverPlayer) {
                OmniversalFurnaceAutoBuilder.Result result =
                        OmniversalFurnaceAutoBuilder.build(serverPlayer, stack, pos);
                player.displayClientMessage(result.message(), true);
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(world.isClientSide));
            return;
        }

        String className = be.getClass().getName();
        if (!className.contains("WirelessAccessPoint")) return;

        // 「Shift + 右键无线访问点 = 给 AE 连接模式定一个绑定目标」只在 AE 连接模式开启时成立。
        //
        // 这里必须判模式，否则它会无条件抢走这次交互：无线物流模式同样用 Shift + 右键绑定容器，
        // 而无线访问点本身就是合法的 AE 端点（现在也允许绑进物流网络）。两者撞在同一个手势上，
        // 谁先跑取决于事件注册顺序——早先这里不判模式，于是「想绑访问点进物流网络」时，
        // 事件被本方法吃掉并设成 AE 连接目标，onStaffLinkBind 看到 isCanceled 直接返回，
        // 表现就是「Shift 右键访问点会把杖子连到该网络，按键冲突」。
        //
        // 两个模式本身已经互斥（开一个会关掉另一个），所以判模式就足以把语义分开：
        // AE 连接模式 → 设绑定目标；无线物流模式 → 落到 onStaffLinkBind 绑进物流网络。
        if (!stack.getOrDefault(UComponents.AeNetworkConnectComponent.get(), false)) return;

        if (!world.isClientSide) {
            GlobalPos globalPos = GlobalPos.of(world.dimension(), pos);
            stack.set(UComponents.WIRELESS_LINK_TARGET.get(), globalPos);
            player.displayClientMessage(Component.translatable("gui.useless_mod.wireless_access_point_bound", pos.toShortString()), true);
        }
        // 取消事件，阻止方块本身的逻辑（如 AE2 的拆卸或旋转）
        event.setCanceled(true);
        // 设置结果，告知系统处理已成功，停止后续传播
        event.setCancellationResult(InteractionResult.sidedSuccess(world.isClientSide));
    }

    /**
     * 熵变机械臂潜行右键 ME 箱子：把箱内磁盘里的一至四阶无用锭各 8 个转化为万象合金炉。
     *
     * <p>AE2 自身的熵变配方只认方块状态与流体状态，读不到磁盘内容，所以这条转化
     * 由 {@link AeEntropyTransmutationHandler} 单独实现；仅在确实完成转化时才拦截本次交互，
     * 以免吃掉机械臂对其它方块的正常熵变动作。</p>
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntropyManipulatorInteract(PlayerInteractEvent.RightClickBlock event) {
        if (event.isCanceled()) return;

        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof EntropyManipulatorItem)) return;

        Player player = event.getEntity();
        if (!player.isShiftKeyDown()) return;

        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
        if (!(serverLevel.getBlockEntity(event.getPos()) instanceof IMEChest)) return;

        if (AeEntropyTransmutationHandler.tryTransmute(serverLevel, event.getPos(), player)) {
            // 成功瞬间的视觉反馈：广播给附近客户端做一次扩散淡出线框。
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                    player, new EntropyTransmutationEffectPacket(event.getPos()));
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    /**
     * AE 连接模式：右键「能连入 AE 网络」的机器，把它的 AE 节点并入工具绑定的那张网。
     *
     * <p>必须拦在 {@link PlayerInteractEvent.RightClickBlock} 这一层，而不是 {@code Item#useOn}：
     * 右键 ME 设备默认会开方块 GUI，只有取消本次交互才拦得住。
     * 潜行时直接让位给既有的「Shift + 右键绑定无线访问点 / 自动装配合金炉」。</p>
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAeConnectInteract(PlayerInteractEvent.RightClickBlock event) {
        if (event.isCanceled() || event.getEntity().isShiftKeyDown()) return;

        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof EndlessBeafItem)) return;
        if (!stack.getOrDefault(UComponents.AeNetworkConnectComponent.get(), false)) return;

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        // 目标不是 AE 节点宿主就不接管，交给原有的右键链路（收菜 / 工具动作等）。
        if (!AeDeviceLinker.isLinkTarget(level, pos)) return;

        if (level instanceof ServerLevel serverLevel && event.getEntity() instanceof ServerPlayer serverPlayer) {
            AeDeviceLinker.toggle(serverLevel, serverPlayer, stack, pos);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
    }

    /**
     * AE 连接的续命闹钟：AE2 不保存非空间网格连接，区块 / 存档重载后要把登记过的连接补回来。
     * 每 20 tick 跑一次，链接表为空时几乎零开销。
     */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 0) return;
        AeDeviceLinker.ensureLinks(server);
    }

    /**
     * 无线物流搬运引擎。
     *
     * <p>单独一个订阅而不是并进 {@link #onServerTick}：那条路径有 20 tick 的闸门，
     * 而线路的搬运周期最短是 1 tick。</p>
     */
    @SubscribeEvent
    public static void onStaffLinkTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        StaffLinkEngine.tick(server);
        // 应力的驱动认领必须每 tick 续期/清理：桥一旦停手，只有这里能把方块身上的虚拟转速摘掉。
        CreateStressCompatLoader.sweep(server);
        // 界面上的可用应力 / 需求是给人看的数字，20 tick 一次足够。
        if (server.getTickCount() % 20 == 0) {
            CreateStressCompatLoader.syncStatus(server);
        }
    }

    /**
     * 无线物流模式：潜行右键容器方块，把它绑进/解绑出这把杖的物流网络。
     *
     * <p>与 {@link #onBlockInteract} 分开实现：那个方法分支多且早返回，这里目标类型完全不同
     * （探测的是物品/流体/能量/化学品/魔源能力，无线访问点不具备这些）。</p>
     *
     * <p><b>绑定动作由客户端发起。</b>「按住 Ctrl 批量」这个修饰键状态只存在于客户端，
     * 服务端在事件里读不到，所以两边分工：客户端判断按键并发包，服务端只负责取消原版交互
     * 与校验后执行。否则服务端会用自己的判断再绑一次，批量就变成了重复绑定。</p>
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onStaffLinkBind(PlayerInteractEvent.RightClickBlock event) {
        if (event.isCanceled()) return;

        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof EndlessBeafItem)) return;
        if (!EndlessBeafItem.isStaffLinkEnabled(stack)) return;

        Player player = event.getEntity();
        if (!player.isShiftKeyDown()) return;

        Level level = event.getLevel();
        BlockPos pos = event.getPos();

        if (level.isClientSide()) {
            // 客户端这一侧没有可靠的能力信息（方块实体未必已同步），所以只发坐标 + 修饰键，
            // 「这个位置能不能绑」交给服务端用真世界判断。
            boolean batch = StaffLinkClientHooks.isBatchModifierDown();
            PacketDistributor.sendToServer(new StaffLinkBindPacket(pos, batch));
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }

        // 服务端：只在确实可绑时才吞掉交互。否则玩家会发现「右键没反应」——那其实是
        // 一次本该正常工作的方块交互被我们吃掉了。
        if (!StaffLinkTargets.isBindable(level, pos)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    /**
     * 服务器启动时构建配方索引
     */
    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        GrassWandDropHandler.clearCache();
        UselessDimensionConfigManager.applyAll(event.getServer());
        AlloyFurnaceRecipeManager.getInstance().buildIndex(event.getServer().overworld());
        // 目录必须在放行进入世界之前构建完毕：查询路径在目录缺失时读到空结果，会使模具识别、
        // 样板解析与 JEI 展示在进入世界初期不可用。此处同步构建，代价是启动阶段耗时增加。
        AlloyFurnaceRecipeCatalog.prewarm(event.getServer().overworld());
        event.getServer().getPlayerList().getPlayers().forEach(EndlessBeafItem::refreshAttackDamage);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        BEEF_PROTECTED_PLAYERS.clear();
        BEEF_ADVANCED_STEALTH_PLAYERS.clear();
        GrassWandDropHandler.clearCache();
        // 通道豁免索引里存的是网格节点引用，别把它们留到下一局。
        AeLinkChannelBypass.clear();
        // 无线物流的调度表按 tick 计数，同样不能跨局沿用。
        StaffLinkEngine.clearRuntimeState();
        // 应力的驱动认领里记着「哪个方块被驱动成了什么转速」，跨局必须清空。
        CreateStressCompatLoader.clearRuntimeState();
        // 连锁等价组的解析缓存按玩家 UUID 索引，别留到下一局。
        ChainGroupManager.clearAll();
        // 生物保护名单的解析缓存与客户端镜像同理。
        BeefToolProtectionManager.clearAll();
        // 适配器停用记录与登录提示标记都按「本轮服务器」计量：下一局启动时重新探测，
        // 问题已修复就不会再提示。
        AdapterGuards.clearFailures();
        RECIPE_INCOMPATIBILITY_NOTICE_SENT = false;
    }

    /**
     * 数据重载时重建配方索引
     */
    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        // 在配方数据重载后重建索引
        event.addListener((stage, resourceManager, preparationsProfiler, reloadProfiler, backgroundExecutor, gameExecutor) -> {
            return stage.wait(Collections.emptyList()).thenRunAsync(() -> {
                // 配方数据已变更：清空查找缓存并标记索引需要重建
                // 索引会在下一次 findRecipe 时延迟重建（此处无法直接获取 Level）
                AlloyFurnaceRecipeManager.getInstance().clearCache();
                var server = ServerLifecycleHooks.getCurrentServer();
                if (server != null) {
                    AlloyFurnaceRecipeManager.getInstance().invalidateIndex(server.overworld());
                    // 同步重建：目录未就绪期间查询路径会读到空结果，须在重载流程内构建完毕。
                    AlloyFurnaceRecipeCatalog.prewarm(server.overworld());
                    server.getPlayerList().getPlayers().forEach(EndlessBeafItem::refreshAttackDamage);
                } else {
                    AlloyFurnaceRecipeManager.getInstance().invalidateIndex();
                }
            }, gameExecutor);
        });
    }
}
