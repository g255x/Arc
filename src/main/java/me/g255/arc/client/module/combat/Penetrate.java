package me.g255.arc.client.module.combat;

import java.awt.Color;
import java.util.Iterator;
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
         () -> this.isInsertSettingVisible() && (Boolean)this.insertRender.atx())
   );
   Setting insertTextOffset = this.registerSetting(
      new NumberSetting("InsertTextOffset", "Vertical offset of the insert HUD text", -0.5F, 0.6F, 1.5F,
         () -> this.isInsertSettingVisible() && (Boolean)this.insertRender.atx())
   );
   Setting insertTextScale = this.registerSetting(
      new NumberSetting("InsertTextScale", "Scale of the insert HUD text", 0.5F, 1.5F, 3.0F,
         () -> this.isInsertSettingVisible() && (Boolean)this.insertRender.atx())
   );
   Setting insertDebug = this.registerSetting(
      new BooleanSetting("InsertDebug", "Prints Chinese debug information for anchor insert in chat", false, this::isInsertSettingVisible)
   );

   private int k;
   private int l;

   // ===== 塞锚状态 =====
   /** 最近一次塞锚的目标格，HUD 画在这格上面 */
   public BlockPos insertPos;
   /** 已经塞入成功的格子，交给 AutoAnchor 接管 */
   public BlockPos insertedPos;
   /** 已发出的放置包数 */
   public int insertAttempts;
   /** 塞入成功（成功后模块信息显示 [pack]） */
   private boolean insertSucceeded;
   /** 除了包挖进度之外条件都满足时，HUD 显示 Ready... 的目标格 */
   private BlockPos readyPos;
   /** HUD 满足消失条件后的计时起点（0=未计时） */
   private long insertEmptySince;
   private long lastInsertAttempt;
   private long lastDebugTime;
   private String lastDebugMessage;

   /** 塞锚标签位：位置不再是重生锚（宽限后）自动移除 */
   private static final Set<BlockPos> TAGGED_ANCHORS = ConcurrentHashMap.newKeySet();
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

   public static Set<BlockPos> getTaggedAnchors() {
      return TAGGED_ANCHORS;
   }

   private void tagInsert(BlockPos pos) {
      TAGGED_ANCHORS.add(pos);
      PENDING_TAGS.put(pos, System.currentTimeMillis() + PENDING_TAG_MS);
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
         return;
      }
      long now = System.currentTimeMillis();
      for (BlockPos pos : TAGGED_ANCHORS) {
         if (client.world.getBlockState(pos).getBlock() instanceof RespawnAnchorBlock) {
            PENDING_TAGS.remove(pos);
            MISSING_SINCE.remove(pos);
            continue;
         }
         Long pendingUntil = PENDING_TAGS.get(pos);
         if (pendingUntil != null && now <= pendingUntil) {
            continue;
         }
         PENDING_TAGS.remove(pos);
         Long missingSince = MISSING_SINCE.putIfAbsent(pos, now);
         if (missingSince != null && now - missingSince > TAG_MISSING_GRACE_MS) {
            TAGGED_ANCHORS.remove(pos);
            MISSING_SINCE.remove(pos);
         }
      }
   }

   @Override
   public void awe() {
      this.insertPos = null;
      this.insertedPos = null;
      this.insertAttempts = 0;
      this.insertSucceeded = false;
      this.readyPos = null;
      this.insertEmptySince = 0L;
      this.lastInsertAttempt = 0L;
      AutoAnchor anchor = AutoAnchor.aaj();
      if (anchor != null) {
         anchor.setInsertedAnchorPos(null);
      }
   }

   private Boolean isInsertSettingVisible() {
      return this.glassLeafMode.atx() == PenetrateGlassLeafMode.Anchor;
   }

   // ======================= 塞锚（Block = Anchor） =======================

   /**
    * 包挖把方块挖开的瞬间（STOP 发包后触发 BlockPosEvent POST）：
    * 只要这一格是敌人包围位，就直接往这一格塞一次重生锚，不再看进度/间隔。
    */
   @EventListener
   public void onAnchorBreak(BlockPosEvent blockPosEvent) {
      if (blockPosEvent.getEventPhase() != EventPhase.POST) {
         return;
      }
      if (!this.awg() || client.player == null || client.world == null) {
         return;
      }
      if (this.glassLeafMode.atx() != PenetrateGlassLeafMode.Anchor || !this.canInsertNow()) {
         return;
      }

      BlockPos pos = blockPosEvent.getPos();
      if (!this.isInsertableNow(pos)) {
         return;
      }

      this.attemptInsert(pos);
      this.debug("破块塞锚 " + pos.toShortString());
   }

   /** 往这一格发一次塞锚包，累计本次目标的包数；同一个目标继续累计，换目标/成功过则重新计数。 */
   private void attemptInsert(BlockPos pos) {
      if (this.insertSucceeded && pos.equals(this.insertPos)) {
         return;
      }
      if (this.insertPos == null || !this.insertPos.equals(pos) || this.insertSucceeded) {
         this.insertAttempts = 0;
      }
      this.insertPos = pos;
      this.insertedPos = null;
      this.insertSucceeded = false;
      if (this.placeInsertAnchor(pos)) {
         this.insertAttempts++;
         this.tagInsert(pos);
      }
   }

   /** 塞入成功后模块信息显示 [pack]，pack 是这次塞入发出的包数。 */
   @Override
   public String hy() {
      if (this.insertSucceeded) {
         return Integer.toString(this.insertAttempts);
      }
      return this.readyPos != null ? "Ready..." : super.hy();
   }

   /** 地面/飞行/流体/使用物品这些通用暂停条件。 */
   private boolean canInsertNow() {
      if ((Boolean)this.groundOnly.atx() && !client.player.isOnGround()
         && !(client.world.getBlockState(client.player.getBlockPos()).getBlock() instanceof LadderBlock)) {
         return false;
      }
      if ((Boolean)this.pauseOnFlying.atx() && client.player.isFallFlying()) {
         return false;
      }
      if ((Boolean)this.pauseInFluid.atx() && client.player.isInFluid()) {
         return false;
      }
      return (Boolean)this.breakSetting.atx() || !client.player.isUsingItem();
   }

   /** 每 tick：更新 Ready...、塞入成功状态，以及 HUD 自动消失。 */
   @EventListener
   public void onInsertTick(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() != EventPhase.POST) {
         return;
      }
      this.cleanupAnchorTags();
      if (!this.awg() || client.player == null || client.world == null) {
         this.readyPos = null;
         this.insertEmptySince = 0L;
         return;
      }
      if (this.glassLeafMode.atx() != PenetrateGlassLeafMode.Anchor) {
         this.readyPos = null;
         this.insertEmptySince = 0L;
         return;
      }

      long now = System.currentTimeMillis();
      BlockPosBoxMultitask speedMine = BlockPosBoxMultitask.alv();
      BlockPosPlayerHelper mineHelper = speedMine == null ? null : speedMine.blockPosPlayerHelper2;
      BlockPos miningPos = mineHelper == null ? null : mineHelper.pos;
      boolean mining = mineHelper != null && mineHelper.f && !mineHelper.e && mineHelper.d < 1.0F;
      float progressPct = mineHelper == null ? 0.0F : mineHelper.d * 100.0F;
      double insertPct = (Boolean)this.insertAggressive.atx() ? 0.0 : ((Number)this.insertPercent.atx()).doubleValue();
      boolean canInsert = mining && this.canInsertNow() && this.isInsertableNow(miningPos) && this.hasInsertAnchor();

      // Ready...：除了进度之外都满足，且进度还没到 InsertPercent
      this.readyPos = (Boolean)this.insertReady.atx() && canInsert && progressPct < insertPct
         ? miningPos : null;

      // 成功检测：目标格变成重生锚 → [pack]
      if (this.insertPos != null && !this.insertSucceeded
         && client.world.getBlockState(this.insertPos).getBlock() instanceof RespawnAnchorBlock) {
         this.insertSucceeded = true;
         this.insertedPos = this.insertPos;
         TAGGED_ANCHORS.add(this.insertPos);
         PENDING_TAGS.remove(this.insertPos);
         MISSING_SINCE.remove(this.insertPos);
         AutoAnchor anchor = AutoAnchor.aaj();
         if (anchor != null) {
            anchor.setInsertedAnchorPos(this.insertedPos);
         }
         this.debug("塞入成功 " + this.insertPos.toShortString());
      }

      // 到达指定进度后按 InsertInterval 发包塞锚（直到进度走完/破块）
      if (canInsert && progressPct >= insertPct
         && !(this.insertSucceeded && miningPos.equals(this.insertPos))) {
         long interval = Math.max(20L, ((Number)this.insertInterval.atx()).longValue());
         if (now - this.lastInsertAttempt >= interval) {
            this.lastInsertAttempt = now;
            this.attemptInsert(miningPos);
         }
      }

      // HUD 清理：光环没把这里当目标 + 这里不是锚 + 没有包挖这里 → 等 ClearDelay 后消失
      if (this.insertPos != null) {
         boolean isAnchor = client.world.getBlockState(this.insertPos).getBlock() instanceof RespawnAnchorBlock;
         AutoAnchor anchor = AutoAnchor.aaj();
         BlockPos anchorTarget = anchor == null || !anchor.awg() ? null : anchor.aax();
         boolean noTarget = anchorTarget == null || !anchorTarget.equals(this.insertPos);
         boolean notMining = !mining || miningPos == null || !miningPos.equals(this.insertPos);
         if (!isAnchor && noTarget && notMining) {
            if (this.insertEmptySince == 0L) {
               this.insertEmptySince = now;
            } else if (now - this.insertEmptySince >= ((Number)this.insertClearDelay.atx()).longValue()) {
               this.insertPos = null;
               this.insertedPos = null;
               this.insertSucceeded = false;
               this.insertAttempts = 0;
               this.insertEmptySince = 0L;
               if (anchor != null) {
                  anchor.setInsertedAnchorPos(null);
               }
            }
         } else {
            this.insertEmptySince = 0L;
         }
      } else {
         this.insertEmptySince = 0L;
      }
   }

   private boolean hasInsertAnchor() {
      return new StackSlotHelper(Items.RESPAWN_ANCHOR, (SwapMode)this.swapAction.atx()).LK().LL();
   }

   /** 这一格是敌人包围位、没有玩家占着，并且在放置距离内。 */
   private boolean isInsertableNow(BlockPos pos) {
      if (pos == null || client.player == null || client.world == null) {
         return false;
      }
      if (this.findSurroundOwner(pos) == null || this.isOccupiedByPlayer(pos)) {
         return false;
      }

      double reach = ((Number)this.placeRange.atx()).doubleValue() + 0.5;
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
      double range = ((Number)this.placeRange.atx()).doubleValue() + 3.0;
      for (PlayerEntity player : client.world.getPlayers()) {
         if (player == null || player == client.player || player.isDead() || !player.isAlive()
            || player.isRemoved() || player.isCrawling()) {
            continue;
         }

         if (Managers.friendManager.awt(player.getName())) {
            continue;
         }

         if (client.player.distanceTo(player) <= range && this.isSurroundCell(pos, player.getBlockPos())) {
            return player;
         }
      }

      return null;
   }

   private boolean isSurroundCell(BlockPos pos, BlockPos feet) {
      if (pos.equals(feet.up(2)) || pos.equals(feet.up())) {
         return true;
      }

      for (Direction dir : Direction.values()) {
         if (dir == Direction.UP || dir == Direction.DOWN) {
            continue;
         }

         if (pos.equals(feet.offset(dir)) || pos.equals(feet.up().offset(dir))) {
            return true;
         }
      }

      return false;
   }

   /** 按 SwapAction 换到重生锚，往目标格发一次放置包；返回是否发出。 */
   private boolean placeInsertAnchor(BlockPos pos) {
      // 包挖破块的包刚发完就调用这里，放置包紧跟在破块包后面落到 pos 这一格
      double reach = ((Number)this.placeRange.atx()).doubleValue();
      boolean air = (Boolean)this.airPlace.atx();

      // 与 Arc_1 的 placeInsertAnchor 一致：开了 AirPlace 就直接走空中放置（点击目标格本身），
      // 没开 AirPlace 才找正常可点击的相邻方块面
      Direction side;
      boolean airMode = false;
      if (air) {
         side = PlacementUtils.Fi(pos, reach);
         airMode = true;
      } else {
         side = PlacementUtils.Fj(pos, reach);
         if (side == null) {
            // 没有可点击的支撑面时回退到空中放置：Fi 返回的是目标格自身的面，
            // 必须走 Fc（点目标格本身），不能再拿 Fd（点相邻方块）去点错位置。
            side = PlacementUtils.Fi(pos, reach);
            airMode = side != null;
         }
      }

      if (side == null) {
         this.debug("放置失败：没有可点击贴面 " + pos.toShortString());
         return false;
      }

      StackSlotHelper helper = new StackSlotHelper(Items.RESPAWN_ANCHOR, (SwapMode)this.swapAction.atx()).LK();
      if (!helper.LL()) {
         this.debug("放置失败：没有找到重生锚");
         return false;
      }

      // 用 JS()（含包挖正在用的 pending 槽）当原槽。
      // Hotbar 走 Arc_1 的 switchToSlot 逻辑：连客户端本地 selectedSlot 一起切（JU 同时改本地槽并发包），
      // 不再只靠 pending 槽——之前 pending 槽和本地槽不一致时，服务端看到的槽、包挖判断的槽、
      // 实际交互发的槽经常对不上，塞锚就容易失败。
      int original = Managers.inventoryTracker.JS();
      boolean hotbarDirect = this.swapAction.atx() == SwapMode.Hotbar;
      if (hotbarDirect) {
         Managers.inventoryTracker.JU(helper.LM());
      } else {
         helper.LO(original);
      }
      try {
         if (airMode) {
            PlacementUtils.Fc(pos, side, Hand.MAIN_HAND, true, (Boolean)this.rotate.atx());
         } else {
            PlacementUtils.Fd(pos, side, Hand.MAIN_HAND, true, (Boolean)this.rotate.atx());
         }
      } finally {
         if (hotbarDirect) {
            Managers.inventoryTracker.JU(original);
         } else {
            helper.LP(original);
         }
      }

      this.debug("已发包 " + pos.toShortString() + "，贴面 " + side.getName() + (airMode ? "（空中放置）" : ""));
      return true;
   }

   private void debug(String message) {
      if (!(Boolean)this.insertDebug.atx() || client.player == null) {
         return;
      }

      long now = System.currentTimeMillis();
      // 同一条原因不再每 400ms 刷一次聊天栏（贴得太近会盖住别的调试信息）
      if (message.equals(this.lastDebugMessage) && now - this.lastDebugTime < 1500L) {
         return;
      }

      if (now - this.lastDebugTime < 400L) {
         return;
      }

      this.lastDebugTime = now;
      this.lastDebugMessage = message;
      ChatUtils.UB("§7[塞锚] §f" + message);
   }

   /** 塞锚 HUD：成功显示 [pack]；等待进度显示 Ready...；否则显示当前包数。 */
   @EventListener
   public void onRender3D(Render3DContext render3DContext) {
      if (!this.awg() || client.player == null || client.world == null) {
         return;
      }

      if (this.glassLeafMode.atx() != PenetrateGlassLeafMode.Anchor || !(Boolean)this.insertRender.atx()) {
         return;
      }

      String text;
      BlockPos displayPos;
      if (this.insertSucceeded && this.insertPos != null) {
         text = "[" + this.insertAttempts + "]";
         displayPos = this.insertPos;
      } else if (this.readyPos != null) {
         text = "Ready...";
         displayPos = this.readyPos;
      } else if (this.insertPos != null) {
         text = Integer.toString(this.insertAttempts);
         displayPos = this.insertPos;
      } else {
         return;
      }

      final boolean underline = false;
      double offset = ((Number)this.insertTextOffset.atx()).doubleValue();
      Vec3d textPos = displayPos.toCenterPos().add(0.0, -offset, 0.0);
      float scale = ((Number)this.insertTextScale.atx()).floatValue();
      final MatrixStack matrices = render3DContext.matrices;
      final float textScale = -0.025F * scale;
      final int color = ((Color)this.insertColor.atx()).getRGB();
      // 走 RenderUtils 的世界文字队列：在 onRenderWorldEvent2 里关深度测试后绘制，所以能穿墙
      RenderUtils.acu(new Runnable() {
         @Override
         public void run() {
            RenderUtils.acx(matrices, text, textPos.x, textPos.y, textPos.z, textScale, color, underline);
         }
      });
   }

   @EventListener
   public void avz(TickEntitiesPreEvent tickEntitiesPreEvent) {
      this.k--;
      this.l--;
   }

   @EventListener
   public void avA(BlockPosEvent blockPosEvent) {
      // 塞锚页（Block = Anchor）只走上面的 insert 流程，旧的贴人放置逻辑不参与。
      if (this.glassLeafMode.atx() == PenetrateGlassLeafMode.Anchor) {
         return;
      }

      this.l--;
      if ((Boolean)this.groundOnly.atx() && !client.player.isOnGround()) {
         ClientWorld temp = client.world;
         BlockPos pos = client.player.getBlockPos();
         if (!(temp.getBlockState(pos).getBlock() instanceof LadderBlock)) {
            return;
         }
      }

      if ((!(Boolean)this.pauseOnFlying.atx() || !client.player.isFallFlying())
         && (!(Boolean)this.pauseInFluid.atx() || !client.player.isInFluid())
         && ((Boolean)this.breakSetting.atx() || !client.player.isUsingItem())) {
         Iterator iterator2 = client.world.getPlayers().iterator();

         while (iterator2.hasNext()) {
            Object obj = iterator2.next();
            if (((PlayerEntity)obj).isAlive() && client.player != obj && !Managers.friendManager.awt(((PlayerEntity)obj).getName())) {
               Iterator iterator3 = WorldUtils.MZ(((PlayerEntity)obj).getPos()).iterator();

               while (iterator3.hasNext()) {
                  Object obj2 = iterator3.next();

                  for (Direction direction : Direction.values()) {
                     BlockPos pos2 = ((BlockPos)obj2).offset(direction);
                     BlockPos pos3 = blockPosEvent.getPos();
                     if (pos2.equals(pos3)) {
                        if (this.glassLeafMode.atx() != PenetrateGlassLeafMode.Anchor) {
                           ClientWorld world2 = client.world;
                           BlockPos pos4 = pos2.down();
                           BlockState state = world2.getBlockState(pos4);
                           Block block2 = Blocks.BEDROCK;
                           if (!state.isOf(block2)) {
                              world2 = client.world;
                              BlockPos pos5 = pos2.down();
                              BlockState state2 = world2.getBlockState(pos5);
                              Block block3 = Blocks.OBSIDIAN;
                              if (!state2.isOf(block3)) {
                                 continue;
                              }
                           }
                        }

                        if (blockPosEvent.getEventPhase() != EventPhase.PRE) {
                           final Penetrate penetrate = this;
                           BlockPosBlockItemHelper blockPosBlockItemHelper = new BlockPosBlockItemHelper(pos2, new Predicate() {
                              @Override
                              public boolean test(Object blockPosEvent) {
                                 return penetrate.avD((ItemStack)blockPosEvent);
                              }
                           }, (Boolean)this.airPlace.atx(), (SwapMode)this.swapAction.atx());
                           if (!this.avB(new Box(pos2.getX(), pos2.getY(), pos2.getZ(), pos2.getX() + 1, pos2.getY() + 2, pos2.getZ() + 1))) {
                              StackSlotHelper stackSlotHelper = new StackSlotHelper(Items.END_CRYSTAL, (SwapMode)this.swapAction.atx()).LK();
                              if (stackSlotHelper.LL()) {
                                 int n = Managers.inventoryTracker.JS();
                                 stackSlotHelper.LO(n);
                                 PlacementUtils.Fe(pos2.down(), (Boolean)this.rotate.atx());
                                 stackSlotHelper.LP(n);
                              }

                              return;
                           }

                           boolean flag = blockPosBlockItemHelper.avL((Double)this.placeRange.atx(), false);
                           if (this.k <= 0 && flag) {
                              blockPosBlockItemHelper.avO((Double)this.placeRange.atx(), (Boolean)this.rotate.atx(), false, 0.0);
                              this.k = (Integer)this.numberSetting1.atx();
                              this.l = (Integer)this.wait.atx() + 1;
                              return;
                           }
                        } else if (this.glassLeafMode.atx() != PenetrateGlassLeafMode.Anchor) {
                           if ((
                                 client.world.getBlockState(pos2).getBlock() instanceof TransparentBlock
                                    || client.world.getBlockState(pos2).getBlock() instanceof LeavesBlock
                              )
                              && (
                                 this.avB(new Box(pos2.getX(), pos2.getY(), pos2.getZ(), pos2.getX() + 1, pos2.getY() + 2, pos2.getZ() + 1))
                                    || this.l > 0
                              )) {
                              blockPosEvent.aim();
                              return;
                           }
                        } else if (client.world.getBlockState(pos2).getBlock() == Blocks.RESPAWN_ANCHOR) {
                           blockPosEvent.aim();
                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   boolean avB(Box box) {
      ClientWorld temp = client.world;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object box) {
            return Penetrate.avC((Entity)box);
         }
      };
      boolean flag;
      if (!temp.getOtherEntities((Entity)null, box, predicate).isEmpty()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   static boolean avC(Entity entity2) {
      return entity2 instanceof ItemEntity;
   }

   boolean avD(ItemStack stack) {
      if (stack.getItem() == Items.RESPAWN_ANCHOR && this.glassLeafMode.atx() == PenetrateGlassLeafMode.Anchor) {
         return true;
      }

      Item item2 = stack.getItem();
      if (item2 instanceof BlockItem && ((BlockItem)item2).getBlock() instanceof LeavesBlock && this.glassLeafMode.atx() == PenetrateGlassLeafMode.Leaf) {
         return true;
      }

      item2 = stack.getItem();
      return (Item)item2 instanceof BlockItem
            && ((BlockItem)item2).getBlock() instanceof TransparentBlock
            && this.glassLeafMode.atx() == PenetrateGlassLeafMode.Glass
         ? true
         : (stack.getItem() == Items.BLUE_ICE || stack.getItem() == Items.PACKED_ICE) && this.glassLeafMode.atx() == PenetrateGlassLeafMode.ICE;
   }
}
