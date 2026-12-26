package me.g255.arc.client.module.combat;

import java.awt.Color;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.block.TransparentBlock;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.world.BlockPosEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.combat.PenetrateGlassLeafMode;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.player.BlockPosBoxMultitask;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;
import me.g255.arc.client.utils.world.BlockPosPlayerHelper;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

/**
 * 塞脚（Penetrate）。
 *
 * <p>Block = Anchor（塞锚页）：包挖（SpeedMine）把敌人的包围格挖开的那一下，
 * 直接往这一格塞一次重生锚（BlockPosEvent POST），成功后模块信息显示 [pack]，
 * 由 AutoAnchor（重生锚光环）接管该格连炸。</p>
 */
public class Penetrate extends Multitask {
   Setting glassLeafMode = this.registerSetting(new EnumSetting("Block", "Block to use", PenetrateGlassLeafMode.Glass, PenetrateGlassLeafMode.values()));
   Setting numberSetting1 = this.registerSetting(new NumberSetting("Delay", "Delay, in ticks, between placements", 0, 0, 20));
   Setting wait = this.registerSetting(new NumberSetting("Wait", "Wait for item entity push", 0, 4, 20));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Automatically faces towards the obsidian being placed", true));
   Setting placeRange = this.registerSetting(new NumberSetting("PlaceRange", "The distance of your block reach", 0.0, 4.5, 6.0));
   Setting airPlace = this.registerSetting(new BooleanSetting("AirPlace", "Replace block exploit allow you place block at air", false));
   Setting groundOnly = this.registerSetting(new BooleanSetting("GroundOnly", "Works only when you are standing on blocks", false));
   Setting pauseOnFlying = this.registerSetting(new BooleanSetting("PauseOnFlying", "Pauses the current process while you are flying", false));
   Setting pauseInFluid = this.registerSetting(new BooleanSetting("PauseInFluid", "Pauses the current process while you are swimming", false));

   // ===== 塞锚页（Block = Anchor）配置 =====
   Setting insertPercent = this.registerSetting(
      new NumberSetting("InsertPercent", "Mine progress (%) required before starting to insert the anchor", 0, 80, 100, this::isInsertSettingVisible)
   );
   Setting insertAggressive = this.registerSetting(
      new BooleanSetting("InsertAggressive", "Ignore InsertPercent when the mining target is an enemy surround cell", false, this::isInsertSettingVisible)
   );
   Setting insertInterval = this.registerSetting(
      new NumberSetting("InsertInterval", "Interval between insert attempts (ms)", 20, 100, 1000, this::isInsertSettingVisible)
   );
   Setting insertRender = this.registerSetting(
      new BooleanSetting("InsertRender", "Renders the insert HUD at the target position", true, this::isInsertSettingVisible)
   );
   Setting insertReady = this.registerSetting(
      new BooleanSetting("Ready", "Shows Ready... while all insert conditions except mining progress are met and progress is below InsertPercent", true, this::isInsertSettingVisible)
   );
   Setting insertClearDelay = this.registerSetting(
      new NumberSetting("ClearDelay", "HUD disappears after this delay (ms) when the anchor has no target, is not an anchor and is not being packet-mined", 0, 1000, 5000, this::isInsertSettingVisible)
   );
   Setting insertColor = this.registerSetting(
      new ColorSetting("InsertColor", "Color of the insert HUD text", new Color(255, 255, 255),
         () -> this.isInsertSettingVisible() && (Boolean)this.insertRender.getValue())
   );
   Setting insertTextOffset = this.registerSetting(
      new NumberSetting("InsertTextOffset", "Vertical offset of the insert HUD text", -0.5F, 0.6F, 1.5F,
         () -> this.isInsertSettingVisible() && (Boolean)this.insertRender.getValue())
   );
   Setting insertTextScale = this.registerSetting(
      new NumberSetting("InsertTextScale", "Scale of the insert HUD text", 0.5F, 1.5F, 3.0F,
         () -> this.isInsertSettingVisible() && (Boolean)this.insertRender.getValue())
   );
   Setting insertDebug = this.registerSetting(
      new BooleanSetting("InsertDebug", "Prints Chinese debug information for anchor insert in chat", false, this::isInsertSettingVisible)
   );

   private int anchor12;
   private int anchor13;

   // ===== 塞锚状态 =====
   /** 最近一次操作的目标格（兼容旧引用） */
   public BlockPos insertPos;
   /** 最近一次塞入成功的格子，交给 AutoAnchor 接管 */
   public BlockPos insertedPos;
   /** 最近一次操作的放置包数 */
   public int insertAttempts;
   /** 最近一次操作是否已成功 */
   private boolean insertSucceeded;
   /** 同时追踪多个塞锚目标：每个目标一条 HUD */
   private final Map<BlockPos, InsertTarget> insertTargets = new LinkedHashMap<>();
   /** 破块前这一格是重生锚：挖掉重生锚时不要再重复塞锚 */
   private final Set<BlockPos> breakingAnchors = ConcurrentHashMap.newKeySet();
   private long lastInsertAttempt;
   private long lastDebugTime;
   private String lastDebugMessage;

   private static final class InsertTarget {
      int attempts;
      boolean succeeded;
      boolean ready;
      long emptySince;
   }

   /** 塞锚标签位：位置不再是重生锚（宽限后）自动移除 */
   private static final Set<BlockPos> TAGGED_ANCHORS = ConcurrentHashMap.newKeySet();
   /** 塞锚已经成功放下的重生锚（HUD 消失后仍保护，直到这一格不再是重生锚） */
   private static final Set<BlockPos> INSERTED_ANCHORS = ConcurrentHashMap.newKeySet();
   /** 已发塞锚包、等客户端看到锚的宽限到期时间（ms），防止包挖在更新空窗里误挖 */
   private static final Map<BlockPos, Long> PENDING_TAGS = new ConcurrentHashMap<>();
   /** 标签位不是锚（被引爆/补锚空窗）的起始时间，宽限后才删标签 */
   private static final Map<BlockPos, Long> MISSING_SINCE = new ConcurrentHashMap<>();
   private static final long PENDING_TAG_MS = 1000L;
   private static final long TAG_MISSING_GRACE_MS = 750L;

   public Penetrate() {
      super("Penetrate", "2024 Magic", ModuleCategory.COMBAT);
   }

   /** 这一格是否被打上塞锚标签（反锚不引爆 / 包挖不挖 / 光环当候选）。 */
   public static boolean isTagged(BlockPos pos) {
      return pos != null && TAGGED_ANCHORS.contains(pos);
   }

   /** 包挖兼容防误挖：标签位或塞锚已插入的锚位都算（调用方再确认该格方块确实是重生锚）。 */
   public static boolean isProtectedAnchor(BlockPos pos) {
      return pos != null && (TAGGED_ANCHORS.contains(pos) || INSERTED_ANCHORS.contains(pos));
   }

   public static Set<BlockPos> getTaggedAnchors() {
      return TAGGED_ANCHORS;
   }

   private void tagInsert(BlockPos pos) {
      TAGGED_ANCHORS.add(pos);
      PENDING_TAGS.put(pos, System.currentTimeMillis() + PENDING_TAG_MS);
      MISSING_SINCE.remove(pos);
   }

   /** HUD 消失/目标移除时一并清掉这一格的塞锚标签（包挖兼容等不再保护它）。 */
   private void untagInsert(BlockPos pos) {
      TAGGED_ANCHORS.remove(pos);
      PENDING_TAGS.remove(pos);
      MISSING_SINCE.remove(pos);
   }

   /**
    * 标签只在“这个位置还是重生锚”期间有效：
    * 刚发塞锚包时给 1s 宽限；连炸补锚的短暂空窗给 0.75s 宽限；
    * 超时仍不是重生锚就删标签。
    */
   private void cleanupAnchorTags() {
      if (client.world == null) {
         TAGGED_ANCHORS.clear();
         PENDING_TAGS.clear();
         MISSING_SINCE.clear();
         INSERTED_ANCHORS.clear();
         return;
      }
      long anchor29 = System.currentTimeMillis();
      for (BlockPos pos : TAGGED_ANCHORS) {
         if (client.world.getBlockState(pos).getBlock() instanceof RespawnAnchorBlock) {
            PENDING_TAGS.remove(pos);
            MISSING_SINCE.remove(pos);
            continue;
         }
         Long pendingUntil = PENDING_TAGS.get(pos);
         if (pendingUntil != null && anchor29 <= pendingUntil) {
            continue;
         }
         PENDING_TAGS.remove(pos);
         Long missingSince = MISSING_SINCE.putIfAbsent(pos, anchor29);
         if (missingSince != null && anchor29 - missingSince > TAG_MISSING_GRACE_MS) {
            TAGGED_ANCHORS.remove(pos);
            MISSING_SINCE.remove(pos);
         }
      }
      for (BlockPos pos : INSERTED_ANCHORS) {
         if (!(client.world.getBlockState(pos).getBlock() instanceof RespawnAnchorBlock)) {
            INSERTED_ANCHORS.remove(pos);
         }
      }
   }

   @Override
   public void enable() {
      this.clearInsertTargets();
      AutoAnchor anchor = AutoAnchor.createAnchor();
      if (anchor != null) {
         anchor.setInsertedAnchorPos(null);
      }
   }

   private void clearInsertTargets() {
      for (BlockPos pos : this.insertTargets.keySet()) {
         this.untagInsert(pos);
      }
      this.insertTargets.clear();
      INSERTED_ANCHORS.clear();
      this.breakingAnchors.clear();
      this.insertPos = null;
      this.insertedPos = null;
      this.insertAttempts = 0;
      this.insertSucceeded = false;
      this.lastInsertAttempt = 0L;
   }

   private Boolean isInsertSettingVisible() {
      return this.glassLeafMode.getValue() == PenetrateGlassLeafMode.Anchor;
   }

   // ======================= 塞锚（Block = Anchor） =======================

   /**
    * 包挖把方块挖开的瞬间（STOP 发包后触发 BlockPosEvent POST）：
    * 只要这一格是敌人包围位，就直接往这一格塞一次重生锚，不再看进度/间隔。
    */
   @EventListener
   public void onAnchorBreak(BlockPosEvent blockPosEvent) {
      if (blockPosEvent.getEventPhase() != EventPhase.otherEVENT) {
         return;
      }
      if (!this.isEnabled() || client.player == null || client.world == null) {
         return;
      }
      if (this.glassLeafMode.getValue() != PenetrateGlassLeafMode.Anchor || !this.canInsertNow()) {
         return;
      }

      BlockPos pos = blockPosEvent.getPos();
      if (this.breakingAnchors.remove(pos)) {
         return;
      }
      if (!this.isInsertableNow(pos)) {
         return;
      }

      this.attemptInsert(pos);
      this.debug("破块塞锚 " + pos.toShortString());
   }

   /** 破块包发出前先记下：这一格是重生锚（挖掉它时不要又被塞锚逻辑放回去）。 */
   @EventListener
   public void onAnchorBreakPre(BlockPosEvent blockPosEvent) {
      if (blockPosEvent.getEventPhase() == EventPhase.EVENT
         && this.glassLeafMode.getValue() == PenetrateGlassLeafMode.Anchor
         && client.world != null
         && client.world.getBlockState(blockPosEvent.getPos()).getBlock() instanceof RespawnAnchorBlock) {
         this.breakingAnchors.add(blockPosEvent.getPos());
      }
   }

   /** 往这一格发一次塞锚包；包才计数，同一个目标继续累计，成功后不再对它发包。 */
   private void attemptInsert(BlockPos pos) {
      InsertTarget target = this.insertTargets.get(pos);
      if (target != null && target.succeeded) {
         return;
      }
      if (!this.placeInsertAnchor(pos)) {
         return;
      }
      if (target == null) {
         target = new InsertTarget();
         this.insertTargets.put(pos, target);
      }
      target.ready = false;
      target.attempts++;
      // 先打标签；包挖守卫会额外确认方块已经是重生锚，所以实心方块阶段不会拦停包挖
      this.tagInsert(pos);
      this.insertPos = pos;
      this.insertAttempts = target.attempts;
      this.insertSucceeded = target.succeeded;
   }

   /** 塞入成功后模块信息显示 [pack]，pack 是这次塞入发出的包数。 */
   @Override
   public String getModuleInfo() {
      InsertTarget current = this.insertPos == null ? null : this.insertTargets.get(this.insertPos);
      if (current != null && current.succeeded) {
         return Integer.toString(current.attempts);
      }
      for (InsertTarget target : this.insertTargets.values()) {
         if (target.ready) {
            return "Ready...";
         }
      }
      return super.getModuleInfo();
   }

   /** 地面/飞行/流体/使用物品这些通用暂停条件。 */
   private boolean canInsertNow() {
      if ((Boolean)this.groundOnly.getValue() && !client.player.isOnGround()
         && !(client.world.getBlockState(client.player.getBlockPos()).getBlock() instanceof LadderBlock)) {
         return false;
      }
      if ((Boolean)this.pauseOnFlying.getValue() && client.player.isFallFlying()) {
         return false;
      }
      if ((Boolean)this.pauseInFluid.getValue() && client.player.isInFluid()) {
         return false;
      }
      return (Boolean)this.breakSetting.getValue() || !client.player.isUsingItem();
   }

   /** 每 tick：多目标塞锚（敌人附近所有可塞的包围位 + 当前包挖目标），每个目标一条 HUD。 */
   @EventListener
   public void onInsertTick(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() != EventPhase.otherEVENT) {
         return;
      }
      this.cleanupAnchorTags();
      if (!this.isEnabled() || client.player == null || client.world == null) {
         this.clearInsertTargets();
         return;
      }
      if (this.glassLeafMode.getValue() != PenetrateGlassLeafMode.Anchor) {
         this.clearInsertTargets();
         return;
      }

      long anchor30 = System.currentTimeMillis();
      BlockPosBoxMultitask speedMine = BlockPosBoxMultitask.createSetting74();
      BlockPosPlayerHelper mineHelper = speedMine == null ? null : speedMine.blockPosPlayerHelper2;
      BlockPos miningPos = mineHelper == null ? null : mineHelper.pos;
      boolean mining = mineHelper != null && mineHelper.isSetting104 && !mineHelper.isModule101 && mineHelper.module177 < 1.0F;
      float progressPct = mineHelper == null ? 0.0F : mineHelper.module177 * 100.0F;
      double insertPct = (Boolean)this.insertAggressive.getValue() ? 0.0 : ((Number)this.insertPercent.getValue()).doubleValue();
      boolean canInsert = mining && this.canInsertNow() && this.isInsertableNow(miningPos) && this.hasInsertAnchor();

      // 每 tick 重置 Ready，只有当前包挖目标可能 Ready
      for (InsertTarget target : this.insertTargets.values()) {
         target.ready = false;
      }
      if ((Boolean)this.insertReady.getValue() && canInsert && progressPct < insertPct) {
         this.insertTargets.computeIfAbsent(miningPos, ignored -> new InsertTarget()).ready = true;
      }

      // 每个目标：检测成功（变成重生锚 → [pack]）/ 清理过期 HUD
      AutoAnchor autoAnchor = AutoAnchor.createAnchor();
      BlockPos anchorTarget = autoAnchor == null || !autoAnchor.isEnabled() ? null : autoAnchor.computeAnchor3();
      long clearDelay = ((Number)this.insertClearDelay.getValue()).longValue();
      Iterator<Map.Entry<BlockPos, InsertTarget>> iterator = this.insertTargets.entrySet().iterator();
      while (iterator.hasNext()) {
         Map.Entry<BlockPos, InsertTarget> entry = iterator.next();
         BlockPos pos = entry.getKey();
         InsertTarget target = entry.getValue();
         boolean isAnchor = client.world.getBlockState(pos).getBlock() instanceof RespawnAnchorBlock;
         if (isAnchor) {
            // 只要目标格现在是塞锚放下的重生锚就保持防误挖保护（即使 HUD 标签已清除 / 目标已成功过）
            INSERTED_ANCHORS.add(pos);
         }
         if (isAnchor && !target.succeeded) {
            target.succeeded = true;
            target.ready = false;
            TAGGED_ANCHORS.add(pos);
            PENDING_TAGS.remove(pos);
            MISSING_SINCE.remove(pos);
            this.insertPos = pos;
            this.insertedPos = pos;
            this.insertAttempts = target.attempts;
            this.insertSucceeded = true;
            if (autoAnchor != null) {
               autoAnchor.setInsertedAnchorPos(pos);
            }
            this.debug("塞入成功 " + pos.toShortString());
         }

         // 即使这一格还是重生锚：光环不把它当目标、又没在包挖这里，等 ClearDelay 后 HUD 同样消失
         boolean noAnchorTarget = anchorTarget == null || !anchorTarget.equals(pos);
         boolean notMining = !mining || miningPos == null || !miningPos.equals(pos);
         if (noAnchorTarget && notMining) {
            if (target.emptySince == 0L) {
               target.emptySince = anchor30;
            } else if (anchor30 - target.emptySince >= clearDelay) {
               this.untagInsert(pos);
               iterator.remove();
            }
         } else {
            target.emptySince = 0L;
         }
      }

      // 到达进度阈值或敌人附近所有可塞的包围位：按 InsertInterval 批量塞，一次多个目标
      if (this.canInsertNow() && this.hasInsertAnchor()) {
         long interval = Math.max(20L, ((Number)this.insertInterval.getValue()).longValue());
         if (anchor30 - this.lastInsertAttempt >= interval) {
            this.lastInsertAttempt = anchor30;
            if (canInsert && progressPct >= insertPct) {
               this.attemptInsert(miningPos);
            }
         }
      }
   }

   private boolean hasInsertAnchor() {
      return new StackSlotHelper(Items.RESPAWN_ANCHOR, (SwapMode)this.swapAction.getValue()).findTargetSlot().isSlotValid();
   }

   /** 这一格是敌人包围位、没有玩家占着，并且在放置距离内。 */
   private boolean isInsertableNow(BlockPos pos) {
      if (pos == null || client.player == null || client.world == null) {
         return false;
      }
      // 这一格已经是重生锚（比如塞进去的锚 / 别的模块放的锚）：不再重复塞
      if (client.world.getBlockState(pos).getBlock() instanceof RespawnAnchorBlock) {
         return false;
      }
      if (this.findSurroundOwner(pos) == null || this.isOccupiedByPlayer(pos)) {
         return false;
      }

      double reach = ((Number)this.placeRange.getValue()).doubleValue() + 0.5;
      return client.player.getEyePos().squaredDistanceTo(pos.toCenterPos()) <= reach * reach;
   }

   private boolean isOccupiedByPlayer(BlockPos pos) {
      for (PlayerEntity player : client.world.getPlayers()) {
         if (player == null || player == client.player || player.isDead() || !player.isAlive()) {
            continue;
         }

         if (player.getBlockPos().equals(pos) || player.getBlockPos().up().equals(pos)) {
            return true;
         }
      }

      return false;
   }

   /** 包挖目标是谁的包围位（头顶 / 头高 4 邻 / 脚高 4 邻）。 */
   private PlayerEntity findSurroundOwner(BlockPos pos) {
      double range = ((Number)this.placeRange.getValue()).doubleValue() + 3.0;
      for (PlayerEntity player : client.world.getPlayers()) {
         if (player == null || player == client.player || player.isDead() || !player.isAlive()
            || player.isRemoved() || player.isCrawling()) {
            continue;
         }

         if (Managers.friendManager.isColor23(player.getName())) {
            continue;
         }

         if (client.player.distanceTo(player) <= range && this.isSurroundCell(pos, player.getBlockPos())) {
            return player;
         }
      }

      return null;
   }

   private boolean isSurroundCell(BlockPos pos, BlockPos surroundBlock58) {
      if (pos.equals(surroundBlock58.up(2)) || pos.equals(surroundBlock58.up())) {
         return true;
      }

      for (Direction dir : Direction.values()) {
         if (dir == Direction.UP || dir == Direction.DOWN) {
            continue;
         }

         if (pos.equals(surroundBlock58.offset(dir)) || pos.equals(surroundBlock58.up().offset(dir))) {
            return true;
         }
      }

      return false;
   }

   /** 按 SwapAction 换到重生锚，往目标格发一次放置包；返回是否发出。 */
   private boolean placeInsertAnchor(BlockPos pos) {
      // 包挖破块的包刚发完就调用这里，放置包紧跟在破块包后面落到 pos 这一格
      double reach = ((Number)this.placeRange.getValue()).doubleValue();
      boolean firstIsAnchor = (Boolean)this.airPlace.getValue();

      // 与 Arc_1 的 placeInsertAnchor 一致：开了 AirPlace 就直接走空中放置（点击目标格本身），
      // 没开 AirPlace 才找正常可点击的相邻方块面
      Direction side;
      boolean airMode = false;
      if (firstIsAnchor) {
         side = PlacementUtils.computeDistance(pos, reach);
         airMode = true;
      } else {
         side = PlacementUtils.computeDistance2(pos, reach);
         if (side == null) {
            // 没有可点击的支撑面时回退到空中放置：Fi 返回的是目标格自身的面，
            // 必须走 Fc（点目标格本身），不能再拿 Fd（点相邻方块）去点错位置。
            side = PlacementUtils.computeDistance(pos, reach);
            airMode = side != null;
         }
      }

      if (side == null) {
         this.debug("放置失败：没有可点击贴面 " + pos.toShortString());
         return false;
      }

      StackSlotHelper helper = new StackSlotHelper(Items.RESPAWN_ANCHOR, (SwapMode)this.swapAction.getValue()).findTargetSlot();
      if (!helper.isSlotValid()) {
         this.debug("放置失败：没有找到重生锚");
         return false;
      }

      // 用 JS()（含包挖正在用的 pending 槽）当原槽。
      // Hotbar 走 Arc_1 的 switchToSlot 逻辑：连客户端本地 selectedSlot 一起切（JU 同时改本地槽并发包），
      // 不再只靠 pending 槽——之前 pending 槽和本地槽不一致时，服务端看到的槽、包挖判断的槽、
      // 实际交互发的槽经常对不上，塞锚就容易失败。
      int original = Managers.inventoryTracker.getSelectedSlot();
      BlockPosPlayerHelper fakeSwitchedHelper = null;
      BlockPosBoxMultitask speedMine = BlockPosBoxMultitask.createSetting74();
      if (speedMine != null) {
         BlockPosPlayerHelper[] helpers = new BlockPosPlayerHelper[]{
            speedMine.blockPosPlayerHelper2, speedMine.blockPosPlayerHelper
         };
         for (BlockPosPlayerHelper helper2 : helpers) {
            if (helper2 != null && pos.equals(helper2.pos) && helper2.getFakeOriginalSlot() != -1) {
               // 包挖防假切临时切到了镐子槽：塞锚结束要恢复的是防假切之前的真正原槽位
               original = helper2.getFakeOriginalSlot();
               fakeSwitchedHelper = helper2;
               break;
            }
         }
      }
      boolean hotbarDirect = this.swapAction.getValue() == SwapMode.Hotbar;
      if (hotbarDirect) {
         Managers.inventoryTracker.computeSlot10(helper.getSlot5());
      } else {
         helper.swapToSlot(original);
      }
      try {
         if (airMode) {
            PlacementUtils.createPacket8(pos, side, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
         } else {
            PlacementUtils.createPacket9(pos, side, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
         }
      } finally {
         if (hotbarDirect) {
            Managers.inventoryTracker.computeSlot10(original);
         } else {
            helper.swapToSlotWithMode(original);
         }
         if (fakeSwitchedHelper != null) {
            fakeSwitchedHelper.restoreFakeSwitch();
         }
      }

      this.debug("已发包 " + pos.toShortString() + "，贴面 " + side.getName() + (airMode ? "（空中放置）" : ""));
      return true;
   }

   private void debug(String message) {
      if (!(Boolean)this.insertDebug.getValue() || client.player == null) {
         return;
      }

      long position178 = System.currentTimeMillis();
      // 同一条原因不再每 400ms 刷一次聊天栏（贴得太近会盖住别的调试信息）
      if (message.equals(this.lastDebugMessage) && position178 - this.lastDebugTime < 1500L) {
         return;
      }

      if (position178 - this.lastDebugTime < 400L) {
         return;
      }

      this.lastDebugTime = position178;
      this.lastDebugMessage = message;
      ChatUtils.sendMessage("§7[塞锚] §f" + message);
   }

   /** 塞锚 HUD：每个目标一条；成功显示 [pack]；等待进度显示 Ready...；否则显示包数。 */
   @EventListener
   public void onRender3D(Render3DContext render3DContext) {
      if (!this.isEnabled() || client.player == null || client.world == null) {
         return;
      }

      if (this.glassLeafMode.getValue() != PenetrateGlassLeafMode.Anchor || !(Boolean)this.insertRender.getValue()) {
         return;
      }
      if (this.insertTargets.isEmpty()) {
         return;
      }

      final boolean underline = false;
      double offset = ((Number)this.insertTextOffset.getValue()).doubleValue();
      float scale = ((Number)this.insertTextScale.getValue()).floatValue();
      final MatrixStack matrices = render3DContext.matrices;
      final float textScale = -0.025F * scale;
      final int color = ((Color)this.insertColor.getValue()).getRGB();
      // 走 RenderUtils 的世界文字队列：在 onRenderWorldEvent2 里关深度测试后绘制，所以能穿墙
      for (Map.Entry<BlockPos, InsertTarget> entry : this.insertTargets.entrySet()) {
         InsertTarget target = entry.getValue();
         String text;
         if (target.succeeded) {
            text = "[" + target.attempts + "]";
         } else if (target.ready) {
            text = "Ready...";
         } else if (target.attempts > 0) {
            text = Integer.toString(target.attempts);
         } else {
            continue;
         }

         final String drawText = text;
         final Vec3d textPos = entry.getKey().toCenterPos().add(0.0, -offset, 0.0);
         RenderUtils.computeMatrix11(new Runnable() {
            @Override
            public void run() {
               RenderUtils.renderMatrix29(matrices, drawText, textPos.x, textPos.y, textPos.z, textScale, color, underline);
            }
         });
      }
   }

   @EventListener
   public void createAnchor3(TickEntitiesPreEvent tickEntitiesPreEvent) {
      this.anchor12--;
      this.anchor13--;
   }

   @EventListener
   public void computeAnchor5(BlockPosEvent blockPosEvent) {
      // 塞锚页（Block = Anchor）只走上面的 insert 流程，旧的贴人放置逻辑不参与。
      if (this.glassLeafMode.getValue() == PenetrateGlassLeafMode.Anchor) {
         return;
      }

      this.anchor13--;
      if ((Boolean)this.groundOnly.getValue() && !client.player.isOnGround()) {
         ClientWorld anchor31 = client.world;
         BlockPos pos = client.player.getBlockPos();
         if (!(anchor31.getBlockState(pos).getBlock() instanceof LadderBlock)) {
            return;
         }
      }

      if ((!(Boolean)this.pauseOnFlying.getValue() || !client.player.isFallFlying())
         && (!(Boolean)this.pauseInFluid.getValue() || !client.player.isInFluid())
         && ((Boolean)this.breakSetting.getValue() || !client.player.isUsingItem())) {
         Iterator friend27 = client.world.getPlayers().iterator();

         while (friend27.hasNext()) {
            Object anchor32 = friend27.next();
            if (((PlayerEntity)anchor32).isAlive() && client.player != anchor32 && !Managers.friendManager.isColor23(((PlayerEntity)anchor32).getName())) {
               Iterator anchor33 = WorldUtils.createPosition10(((PlayerEntity)anchor32).getPos()).iterator();

               while (anchor33.hasNext()) {
                  Object anchor34 = anchor33.next();

                  for (Direction direction : Direction.values()) {
                     BlockPos anchor35 = ((BlockPos)anchor34).offset(direction);
                     BlockPos anchor36 = blockPosEvent.getPos();
                     if (anchor35.equals(anchor36)) {
                        if (this.glassLeafMode.getValue() != PenetrateGlassLeafMode.Anchor) {
                           ClientWorld world2 = client.world;
                           BlockPos anchor37 = anchor35.down();
                           BlockState state = world2.getBlockState(anchor37);
                           Block block2 = Blocks.BEDROCK;
                           if (!state.isOf(block2)) {
                              world2 = client.world;
                              BlockPos anchor38 = anchor35.down();
                              BlockState state2 = world2.getBlockState(anchor38);
                              Block block3 = Blocks.OBSIDIAN;
                              if (!state2.isOf(block3)) {
                                 continue;
                              }
                           }
                        }

                        if (blockPosEvent.getEventPhase() != EventPhase.EVENT) {
                           final Penetrate penetrate = this;
                           BlockPosBlockItemHelper blockPosBlockItemHelper = new BlockPosBlockItemHelper(anchor35, new Predicate() {
                              @Override
                              public boolean test(Object blockPosEvent) {
                                 return penetrate.isAnchor5((ItemStack)blockPosEvent);
                              }
                           }, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue());
                           if (!this.isBox6(new Box(anchor35.getX(), anchor35.getY(), anchor35.getZ(), anchor35.getX() + 1, anchor35.getY() + 2, anchor35.getZ() + 1))) {
                              StackSlotHelper stackSlotHelper = new StackSlotHelper(Items.END_CRYSTAL, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                              if (stackSlotHelper.isSlotValid()) {
                                 int crystal323 = Managers.inventoryTracker.getSelectedSlot();
                                 stackSlotHelper.swapToSlot(crystal323);
                                 PlacementUtils.isPacket5(anchor35.down(), (Boolean)this.rotate.getValue());
                                 stackSlotHelper.swapToSlotWithMode(crystal323);
                              }

                              return;
                           }

                           boolean tempIsAnchor = blockPosBlockItemHelper.isSlot14((Double)this.placeRange.getValue(), false);
                           if (this.anchor12 <= 0 && tempIsAnchor) {
                              blockPosBlockItemHelper.isSlot16((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), false, 0.0);
                              this.anchor12 = (Integer)this.numberSetting1.getValue();
                              this.anchor13 = (Integer)this.wait.getValue() + 1;
                              return;
                           }
                        } else if (this.glassLeafMode.getValue() != PenetrateGlassLeafMode.Anchor) {
                           if ((
                                 client.world.getBlockState(anchor35).getBlock() instanceof TransparentBlock
                                    || client.world.getBlockState(anchor35).getBlock() instanceof LeavesBlock
                              )
                              && (
                                 this.isBox6(new Box(anchor35.getX(), anchor35.getY(), anchor35.getZ(), anchor35.getX() + 1, anchor35.getY() + 2, anchor35.getZ() + 1))
                                    || this.anchor13 > 0
                              )) {
                              blockPosEvent.cancel();
                              return;
                           }
                        } else if (client.world.getBlockState(anchor35).getBlock() == Blocks.RESPAWN_ANCHOR) {
                           blockPosEvent.cancel();
                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   boolean isBox6(Box box) {
      ClientWorld box19 = client.world;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object box) {
            return Penetrate.isAnchor4((Entity)box);
         }
      };
      boolean otherIsBox;
      if (!box19.getOtherEntities((Entity)null, box, predicate).isEmpty()) {
         otherIsBox = true;
      } else {
         otherIsBox = false;
      }

      return otherIsBox;
   }

   static boolean isAnchor4(Entity anchor39) {
      return anchor39 instanceof ItemEntity;
   }

   boolean isAnchor5(ItemStack stack) {
      if (stack.getItem() == Items.RESPAWN_ANCHOR && this.glassLeafMode.getValue() == PenetrateGlassLeafMode.Anchor) {
         return true;
      }

      Item anchor40 = stack.getItem();
      if (anchor40 instanceof BlockItem && ((BlockItem)anchor40).getBlock() instanceof LeavesBlock && this.glassLeafMode.getValue() == PenetrateGlassLeafMode.ANCHOR) {
         return true;
      }

      anchor40 = stack.getItem();
      return (Item)anchor40 instanceof BlockItem
            && ((BlockItem)anchor40).getBlock() instanceof TransparentBlock
            && this.glassLeafMode.getValue() == PenetrateGlassLeafMode.Glass
         ? true
         : (stack.getItem() == Items.BLUE_ICE || stack.getItem() == Items.PACKED_ICE) && this.glassLeafMode.getValue() == PenetrateGlassLeafMode.otherANCHOR;
   }
}
