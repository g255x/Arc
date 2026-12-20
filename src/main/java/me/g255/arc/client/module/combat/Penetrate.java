package me.g255.arc.client.module.combat;

import java.awt.Color;
import java.util.Iterator;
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
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

/**
 * 塞脚（Penetrate）。
 *
 * <p>Block = Anchor（塞锚页）：跟随包挖（SpeedMine）当前挖的目标格，满足
 * “没挨到目标碰撞箱 + 是敌人包围位 + 进度到达 InsertPercent”后开始塞锚——
 * 按 SwapAction 切换物品，每隔 InsertInterval 毫秒往那一格尝试放重生锚；
 * 放下后由 AutoAnchor（重生锚光环）接管该格连炸，包挖也不再挖它；
 * 包挖换去下一格后，只要原格还能放、在范围内就继续塞，不再因 main 变化而放弃。</p>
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
   /** 正在塞（或最近一次塞）的目标格，HUD 画在这格上面 */
   public BlockPos insertPos;
   /** 已经塞入成功的格子 */
   public BlockPos insertedPos;
   /** 本次塞锚已发出的放置包数 */
   public int insertAttempts;
   /** 当前包挖目标是否满足塞锚条件（HUD 用） */
   public boolean insertTargetValid;
   /** 有目标但没有可点击贴面（NoSide） */
   public boolean insertBlocked;
   /** 本次塞锚是否已经成功（HUD 显示 次数✓，直到下一次塞入） */
   private boolean insertSucceeded;
   private long lastInsertAttempt;
   private long lastDebugTime;
   private String lastDebugMessage;
   /** 包挖当前目标；以及它是否曾经被认成敌人的包围位（敌人走位后仍然算） */
   private BlockPos trackedInsertTarget;
   private boolean trackedSurround;

   public Penetrate() {
      super("Penetrate", "2024 Magic", ModuleCategory.COMBAT);
   }

   @Override
   public void awe() {
      this.insertPos = null;
      this.insertedPos = null;
      this.insertAttempts = 0;
      this.insertTargetValid = false;
      this.insertBlocked = false;
      this.insertSucceeded = false;
      this.lastInsertAttempt = 0L;
      this.trackedInsertTarget = null;
      this.trackedSurround = false;
      AutoAnchor anchor = AutoAnchor.aaj();
      if (anchor != null) {
         anchor.setInsertedAnchorPos(null);
      }
   }

   private Boolean isInsertSettingVisible() {
      return this.glassLeafMode.atx() == PenetrateGlassLeafMode.Anchor;
   }

   // ======================= 塞锚（Block = Anchor） =======================

   @EventListener
   public void onInsertTick(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() != EventPhase.POST) {
         return;
      }

      if (!this.awg() || client.player == null || client.world == null) {
         return;
      }

      if (this.glassLeafMode.atx() != PenetrateGlassLeafMode.Anchor) {
         return;
      }

      if ((Boolean)this.groundOnly.atx() && !client.player.isOnGround()) {
         if (!(client.world.getBlockState(client.player.getBlockPos()).getBlock() instanceof LadderBlock)) {
            return;
         }
      }

      if ((Boolean)this.pauseOnFlying.atx() && client.player.isFallFlying()) {
         return;
      }

      if ((Boolean)this.pauseInFluid.atx() && client.player.isInFluid()) {
         return;
      }

      if (!(Boolean)this.breakSetting.atx() && client.player.isUsingItem()) {
         return;
      }

      this.handleInsert();
   }

   private void handleInsert() {
      BlockPosBoxMultitask speedMine = BlockPosBoxMultitask.alv();
      BlockPos main = speedMine == null ? null : speedMine.alG();
      float progress = speedMine == null ? 0.0F : speedMine.alF();

      // 包挖目标变化 → 重置“曾经是包围位”的缓存
      if (main == null || !main.equals(this.trackedInsertTarget)) {
         this.trackedInsertTarget = main;
         this.trackedSurround = false;
      }
      if (main != null && !this.trackedSurround && this.findSurroundOwner(main) != null) {
         this.trackedSurround = true;
      }

      // 1) 之前塞入的锚没了 → 清记录；若这一格仍是敌人的包围位（被引爆的连炸位），立刻重塞，别等包挖重新瞄回来
      if (this.insertedPos != null
         && !(client.world.getBlockState(this.insertedPos).getBlock() instanceof RespawnAnchorBlock)) {
         BlockPos gone = this.insertedPos;
         this.debug("之前塞入的锚没了 " + gone.toShortString());
         this.insertedPos = null;
         if (this.insertPos != null && this.insertPos.equals(gone) && this.isInsertableNow(gone)) {
            this.insertSucceeded = false;
         }
      }

      // 2) 本次目标格上已经是重生锚 → 记为塞入成功，交给 AutoAnchor 接管
      boolean currentHasAnchor = this.insertPos != null
         && client.world.getBlockState(this.insertPos).getBlock() instanceof RespawnAnchorBlock;
      if (currentHasAnchor && !this.insertSucceeded) {
         this.insertedPos = this.insertPos;
         this.insertSucceeded = true;
         AutoAnchor anchor = AutoAnchor.aaj();
         if (anchor != null) {
            anchor.setInsertedAnchorPos(this.insertedPos);
         }
         this.debug("塞入成功 " + this.insertPos.toShortString() + "，交给 AutoAnchor 连炸");
      }

      // 已经塞入且包挖还在这一格（或没有目标）→ 等下一次塞入；
      // 若包挖已换到别的目标，继续往下走，让 HUD/塞锚跟到新目标
      if (currentHasAnchor && (main == null || main.equals(this.insertPos))) {
         return;
      }

      // 间隔判断放到最前面（和 Arc_1 一样）：没到 InsertInterval 就什么都不做。
      // 之前放在一堆早退条件后面，实际发包间隔根本不等于设置值
      long interval = Math.max(20L, ((Number)this.insertInterval.atx()).longValue());
      long now = System.currentTimeMillis();
      if (now - this.lastInsertAttempt < interval) {
         return;
      }

      // 2) 已经在塞这一格：继续按间隔尝试。
      //    包挖还在这一格 → 按原有条件（包围位 + 没挨碰撞箱）；
      //    包挖已经换去下一格（方块挖破后 main 立刻变）或没目标了 → 只要这一格还能放、在范围内就继续塞，
      //    不再因为 main 变了就放弃（之前就是这样导致很难塞进去）
      boolean ongoing = false;
      if (this.insertPos != null && !this.insertSucceeded) {
         if (this.insertPos.equals(main)) {
            ongoing = this.isInsertableNow(main);
         } else {
            ongoing = this.canAttemptInsert(this.insertPos);
         }
      }

      if (!ongoing) {
         // 3) 还没开始 / 换了新目标：要求“包围位 + 没挨到碰撞箱 + 进度达标”
         boolean insertable = main != null && this.isInsertableNow(main);
         boolean valid = insertable && ((Boolean)this.insertAggressive.atx()
            || progress * 100.0F >= ((Number)this.insertPercent.atx()).floatValue());
         this.insertTargetValid = valid;
         if (!valid || main == null) {
            // 之前塞成功的锚已经没了、又没有新的有效目标 → 清掉 HUD 残留状态，别一直画在旧坐标上
            if (this.insertSucceeded && this.insertedPos == null) {
               this.insertPos = null;
               this.insertAttempts = 0;
               this.insertSucceeded = false;
               this.insertBlocked = false;
               this.insertTargetValid = false;
            }
            this.debugNotStarted(main, progress);
            return;
         }

         this.insertPos = main;
         this.insertAttempts = 0;
         this.insertBlocked = false;
         this.insertSucceeded = false;
         this.debug("开始塞锚 " + main.toShortString() + "，包挖进度 " + Math.round(progress * 100.0F) + "%");
      } else {
         this.insertTargetValid = true;
      }

      // 4) 到点就往这一格（insertPos，不是 main）发一次放置包；进度 100% 不再暂停（Arc_1 也是在
      //    进度阈值之后就一直抢，不会因为进度满了/方块还在而停手）
      this.lastInsertAttempt = now;
      if (this.placeInsertAnchor(this.insertPos)) {
         this.insertAttempts++;
      }
   }

   /** 这一格还能不能继续尝试塞锚：可放置的空位/可替换方块（或已经是锚），并且在放置距离内。 */
   private boolean canAttemptInsert(BlockPos pos) {
      if (pos == null || client.player == null || client.world == null) {
         return false;
      }

      BlockState state = client.world.getBlockState(pos);
      if (!state.isReplaceable() && !(state.getBlock() instanceof RespawnAnchorBlock)) {
         return false;
      }

      double reach = ((Number)this.placeRange.atx()).doubleValue() + 0.5;
      return client.player.getEyePos().squaredDistanceTo(pos.toCenterPos()) <= reach * reach;
   }

   /** 位置本身就满足的条件：是敌人的包围位（或曾经是），且没有玩家坐在这一格里。 */
   private boolean isInsertableNow(BlockPos pos) {
      if (pos == null || client.player == null || client.world == null) {
         return false;
      }

      // 是敌人的包围位；敌人走位后只要这个目标曾经是包围位就仍然算
      boolean tracked = pos.equals(this.trackedInsertTarget) && this.trackedSurround;
      if (!tracked && this.findSurroundOwner(pos) == null) {
         return false;
      }

      // 没有挨到目标碰撞箱：只排除有玩家正站在这格或头格里的情况
      return !this.isOccupiedByPlayer(pos);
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
      // 不等客户端看到 air：进度到 InsertPercent 就提前发包，包挖的 STOP 把方块挖掉后，
      // 紧跟着的放置包就能让重生锚正常落到 pos 这一格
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
         this.insertBlocked = true;
         this.debug("第 " + (this.insertAttempts + 1) + " 次放置失败：没有可点击贴面 " + pos.toShortString());
         return false;
      }

      StackSlotHelper helper = new StackSlotHelper(Items.RESPAWN_ANCHOR, (SwapMode)this.swapAction.atx()).LK();
      if (!helper.LL()) {
         this.debug("第 " + (this.insertAttempts + 1) + " 次放置失败：没有找到重生锚");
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

      this.insertBlocked = false;
      this.debug("第 " + (this.insertAttempts + 1) + " 次放置：已发包 " + pos.toShortString() + "，贴面 " + side.getName() + (airMode ? "（空中放置）" : ""));
      return true;
   }

   private void debugNotStarted(BlockPos main, float progress) {
      // 调试没开就直接走，别为了拼原因每 tick 再扫一遍玩家
      if (!(Boolean)this.insertDebug.atx()) {
         return;
      }

      if (main == null) {
         this.debug("未开始：包挖当前没有目标");
         return;
      }

      boolean tracked = main.equals(this.trackedInsertTarget) && this.trackedSurround;
      if (!tracked && this.findSurroundOwner(main) == null) {
         this.debug("未开始：不是敌人包围位 " + main.toShortString());
         return;
      }

      if (this.isOccupiedByPlayer(main)) {
         this.debug("未开始：有玩家站在这一格/头格 " + main.toShortString());
         return;
      }

      if (progress * 100.0F < ((Number)this.insertPercent.atx()).floatValue()) {
         this.debug(
            "未开始：包挖进度 "
               + Math.round(progress * 100.0F)
               + "% < "
               + ((Number)this.insertPercent.atx()).floatValue()
               + "% "
               + main.toShortString()
         );
         return;
      }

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

   /** 塞锚 HUD：显示已尝试放置的次数，塞入成功后给数字加下划线，直到下一次塞入。 */
   @EventListener
   public void onRender3D(Render3DContext render3DContext) {
      if (!this.awg() || client.player == null || client.world == null) {
         return;
      }

      if (this.glassLeafMode.atx() != PenetrateGlassLeafMode.Anchor || !(Boolean)this.insertRender.atx() || this.insertPos == null) {
         return;
      }

      String text = Integer.toString(this.insertAttempts);
      final boolean underline = this.insertSucceeded;
      double offset = ((Number)this.insertTextOffset.atx()).doubleValue();
      Vec3d textPos = this.insertPos.toCenterPos().add(0.0, -offset, 0.0);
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
