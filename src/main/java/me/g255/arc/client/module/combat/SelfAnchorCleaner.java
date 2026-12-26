package me.g255.arc.client.module.combat;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.utils.world.Vec3dEntityUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

/**
 * 反锚包围（移植自 Arc_1 / Victory 的 SelfAnchorCleaner）。
 *
 * <p>别人在你脚下/头顶铺重生锚时：
 * <ul>
 *   <li>已充能的锚 → 右键引爆（先估自伤，超阈值或会致死就跳过）；</li>
 *   <li>空锚 → 先补萤石充能，下次再引爆；</li>
 *   <li>引爆后立刻在同一格补黑曜石（可关），堵住对方重新上锚的位置；</li>
 *   <li>不是自己引爆、但锚位凭空消失的，也会按 ObsidianDelay 补回去。</li>
 * </ul>
 *
 * <p>补黑曜石和补萤石都只切快捷栏选中槽（走 {@code inventoryTracker.JU}），
 * 不做背包 SWAP，避免与其它模块的换槽互相踩。
 */
public class SelfAnchorCleaner extends ClientModule {
   /** 回填重试的宽限：超过 ObsidianDelay 这么多 tick 还没补上就放弃 */
   private static final long REFILL_GIVE_UP = 20L;

   /** pos -> { lastFill, lastDetonate, refillStart(-1 未排期), refilled(0/1) } */
   private final Map<BlockPos, long[]> states = new HashMap<>();

   private final Setting range = this.registerSetting(
      new NumberSetting("Range", "The radius to scan anchors around your feet", 0.0F, 2.0F, 6.0F));
   private final Setting headRange = this.registerSetting(
      new NumberSetting("HeadRange", "The radius to scan anchors above your head", 0.0F, 6.0F, 12.0F));
   private final Setting maxSelfDamage = this.registerSetting(
      new NumberSetting("MaxSelfDamage", "Never detonate when the estimated self damage (HP) is higher", 0.0F, 12.0F, 20.0F));
   private final Setting fillDelay = this.registerSetting(
      new NumberSetting("FillDelay", "Delay between two glowstone fills (ms)", 0, 0, 1000));
   private final Setting detonateDelay = this.registerSetting(
      new NumberSetting("DetonateDelay", "Delay between two detonations (ms)", 0, 0, 1000));
   private final Setting refill = this.registerSetting(
      new BooleanSetting("Refill", "Places obsidian right after detonating an anchor", true));
   private final Setting obsidianDelay = this.registerSetting(
      new NumberSetting("ObsidianDelay", "Delay before refilling obsidian (ms)", 0, 0, 1000));
   private final Setting excludeInUse = this.registerSetting(
      new BooleanSetting("ExcludeInUse", "Skips anchors AutoAnchor is currently using", true));
   private final Setting rotate = this.registerSetting(
      new BooleanSetting("Rotate", "Rotates to the anchor before interacting", false));
   private final Setting yield = this.registerSetting(
      new BooleanSetting("Yield", "Pauses while you are using items or breaking blocks", true));
   private final Setting safety = this.registerSetting(
      new BooleanSetting("Safety", "Never detonate when it could kill you", true));
   private final Setting debug = this.registerSetting(
      new BooleanSetting("Debug", "Prints why anchors are skipped", false));

   private int tick;
   private int found;
   private long lastDebug;

   public SelfAnchorCleaner() {
      super("SelfAnchorCleaner", "Clears respawn anchors placed around you", ModuleCategory.COMBAT);
   }

   @Override
   public void enable() {
      this.states.clear();
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() != EventPhase.otherEVENT) {
         return;
      }

      if (!this.isEnabled() || client.player == null || client.world == null || client.player.isSpectator()) {
         this.states.clear();
         return;
      }

      // 重生锚只在主世界会爆炸
      if (client.world.getRegistryKey() != World.OVERWORLD) {
         this.states.clear();
         return;
      }

      if ((Boolean)this.yield.getValue()
         && (client.player.isUsingItem() || client.interactionManager.isBreakingBlock()
            || client.options.useKey.isPressed() || client.options.attackKey.isPressed())) {
         return;
      }

      long anchor41 = ++this.tick;
      this.found = 0;
      double rangeValue = ((Number)this.range.getValue()).doubleValue();
      double headRangeValue = ((Number)this.headRange.getValue()).doubleValue();
      double maxDamage = ((Number)this.maxSelfDamage.getValue()).doubleValue();
      long fillTicks = Math.max(1, this.toTicks((Integer)this.fillDelay.getValue()));
      long detonateTicks = Math.max(1, this.toTicks((Integer)this.detonateDelay.getValue()));
      long refillTicks = this.toTicks((Integer)this.obsidianDelay.getValue());
      boolean doRotate = (Boolean)this.rotate.getValue();
      boolean canRefill = (Boolean)this.refill.getValue();
      double reach = client.player.getBlockInteractionRange() + 1.0;
      int radius = (int)Math.ceil(Math.max(rangeValue, headRangeValue));
      BlockPos origin = client.player.getBlockPos();

      int glowSlot = this.findHotbar(Items.GLOWSTONE);
      int obsidianSlot = this.findHotbar(Items.OBSIDIAN);

      // ---- 1) 扫描并处理范围内的锚 ----
      for (BlockPos candidate : BlockPos.iterate(origin.add(-radius, -radius, -radius), origin.add(radius, radius, radius))) {
         BlockPos pos = candidate.toImmutable();
         BlockState state = client.world.getBlockState(pos);
         if (state.getBlock() != Blocks.RESPAWN_ANCHOR) {
            continue;
         }

         this.found++;
         if (this.isExcluded(pos)) {
            continue;
         }

         boolean head = this.isHeadLayer(pos);
         double limit = head ? headRangeValue : rangeValue;
         if (client.player.getEyePos().distanceTo(pos.toCenterPos()) > limit) {
            this.debug("太远 " + pos.toShortString());
            continue;
         }

         Direction direction = PlacementUtils.computeDistance(pos, head ? Math.max(reach, headRangeValue) : reach);
         if (direction == null) {
            this.debug("没有可点击的面 " + pos.toShortString());
            continue;
         }

         double selfDamage = Vec3dEntityUtils.createDistance15(client.player, pos.toCenterPos(), false, 10.0F, Set.of(pos), 0, false);
         if (Double.isNaN(selfDamage) || Double.isInfinite(selfDamage)) {
            this.debug("伤害计算异常 " + pos.toShortString());
            continue;
         }

         if (selfDamage > maxDamage) {
            this.debug("自伤 " + String.format("%.1f", selfDamage) + " > " + String.format("%.1f", maxDamage));
            continue;
         }

         if ((Boolean)this.safety.getValue()
            && selfDamage >= client.player.getHealth() + client.player.getAbsorptionAmount() - 0.5F) {
            this.debug("会把自己炸死 (" + String.format("%.1f", selfDamage) + ")");
            continue;
         }

         // 初值不能是 Long.MIN_VALUE：now - MIN_VALUE 会溢出成负数，锚就永远被判成"刚操作过"
         long[] anchorState = this.states.computeIfAbsent(pos, ignored -> new long[]{-100000L, -100000L, -1L, 0L});
         anchorState[2] = -1L;
         int charges = (Integer)state.get(RespawnAnchorBlock.CHARGES);
         if (charges > 0) {
            if (anchor41 - anchorState[1] < detonateTicks) {
               continue;
            }

            PlacementUtils.placeBlock(pos, direction, Hand.MAIN_HAND, true, doRotate);
            anchorState[1] = anchor41;
            // 连炸式填补：引爆包刚发出去就在同一格补黑曜石
            if (canRefill) {
               if (this.placeObsidian(pos, reach, doRotate)) {
                  anchorState[3] = 1L;
               } else {
                  anchorState[2] = anchor41;
               }
            }
         } else if (glowSlot >= 0) {
            if (anchor41 - anchorState[0] < fillTicks) {
               continue;
            }

            int original = Managers.inventoryTracker.computeSlot9();
            if (!client.player.getMainHandStack().isOf(Items.GLOWSTONE)) {
               Managers.inventoryTracker.computeSlot10(glowSlot);
            }

            PlacementUtils.placeBlock(pos, direction, Hand.MAIN_HAND, true, doRotate);
            if (Managers.inventoryTracker.computeSlot9() != original) {
               Managers.inventoryTracker.computeSlot10(original);
            }

            anchorState[0] = anchor41;
         }
      }

      // ---- 2) 回填 / 清理状态 ----
      if (!this.states.isEmpty()) {
         Iterator<Map.Entry<BlockPos, long[]>> iterator = this.states.entrySet().iterator();
         while (iterator.hasNext()) {
            Map.Entry<BlockPos, long[]> entry = iterator.next();
            BlockPos pos = entry.getKey();
            long[] anchorState = entry.getValue();
            boolean isAnchor = client.world.getBlockState(pos).getBlock() == Blocks.RESPAWN_ANCHOR;

            // 塞锚标签位：不引爆，也不回填黑曜石
            if (Penetrate.isProtectedAnchor(pos)) {
               iterator.remove();
               continue;
            }

            // 锚还在：交给下一轮扫描处理
            if (isAnchor) {
               continue;
            }

            // 从未引爆、且已经很久不是锚的条目直接丢掉，避免状态堆积
            if (anchorState[1] < 0 && anchor41 - anchorState[0] > 100L) {
               iterator.remove();
               continue;
            }

            if (!canRefill || anchorState[3] != 0L) {
               if (anchorState[1] >= 0 && anchor41 - anchorState[1] > 100L) {
                  iterator.remove();
               }
               continue;
            }

            // 锚消失了：可能被别人挖掉/炸掉，也可能刚被我们引爆——按延迟补黑曜石
            if (anchorState[2] < 0) {
               anchorState[2] = anchor41;
            }

            if (anchor41 - anchorState[2] < refillTicks) {
               continue;
            }

            if (this.placeObsidian(pos, reach, doRotate)) {
               anchorState[3] = 1L;
            } else if (anchor41 - anchorState[2] > refillTicks + REFILL_GIVE_UP) {
               anchorState[3] = 1L;
            }
         }
      }

      if (this.states.size() > 256) {
         this.states.clear();
      }
   }

   @Override
   public String getModuleInfo() {
      return this.found > 0 ? "锚x" + this.found : "";
   }

   private boolean isExcluded(BlockPos pos) {
      // 塞锚成功打上标签的锚位：反锚不引爆、不覆盖
      if (Penetrate.isProtectedAnchor(pos)) {
         return true;
      }

      // 自己的锚位一律不引爆：
      // 1) 重生锚光环（AutoAnchor）正在用的 / 塞入交过来的锚
      AutoAnchor autoAnchor = AutoAnchor.createAnchor();
      if (autoAnchor != null) {
         BlockPos target = autoAnchor.computeAnchor3();
         if ((target != null && target.equals(pos))
            || pos.equals(autoAnchor.getInsertedAnchorPos())
            || (autoAnchor.pos != null && autoAnchor.pos.equals(pos))) {
            return true;
         }
      }

      // 2) 塞脚（Penetrate）正在塞 / 已塞的格
      if (Managers.moduleManager != null) {
         Object module = Managers.moduleManager.createModule10("penetrate-module");
         if (module instanceof Penetrate) {
            Penetrate penetrate = (Penetrate)module;
            if (pos.equals(penetrate.insertPos) || pos.equals(penetrate.insertedPos)) {
               return true;
            }
         }
      }

      if (!(Boolean)this.excludeInUse.getValue()) {
         return false;
      }

      return autoAnchor != null && autoAnchor.pos != null && autoAnchor.pos.equals(pos);
   }

   /** 在快捷栏里找一个物品，返回槽位（0~8），找不到返回 -1 */
   private int findHotbar(Item item) {
      for (int index127 = 0; index127 < 9; index127++) {
         if (client.player.getInventory().getStack(index127).isOf(item)) {
            return index127;
         }
      }

      return -1;
   }

   /**
    * 在同一格补黑曜石。
    *
    * <p>{@link PlacementUtils#Fj} 内部用 {@code Blocks.AIR} 假想目标格，所以即使客户端
    * 还显示着锚也能算出支撑面；{@link PlacementUtils#Fd} 直接发交互包，服务端按顺序
    * "先引爆、再放置"处理，因此同一 tick 就能补上（Arc_1 的连炸式填补就是这条路）。
    */
   private boolean placeObsidian(BlockPos pos, double reach, boolean doRotate) {
      int obsidianSlot = this.findHotbar(Items.OBSIDIAN);
      if (obsidianSlot < 0) {
         return false;
      }

      Direction support = PlacementUtils.computeDistance2(pos, reach);
      if (support == null) {
         return false;
      }

      int original = Managers.inventoryTracker.computeSlot9();
      if (!client.player.getMainHandStack().isOf(Items.OBSIDIAN)) {
         Managers.inventoryTracker.computeSlot10(obsidianSlot);
      }

      PlacementUtils.createPacket9(pos, support, Hand.MAIN_HAND, true, doRotate);
      if (Managers.inventoryTracker.computeSlot9() != original) {
         Managers.inventoryTracker.computeSlot10(original);
      }

      return true;
   }

   private long toTicks(int slot317) {
      return (long)Math.ceil(slot317 / 50.0);
   }

   private void debug(String str) {
      if (!(Boolean)this.debug.getValue()) {
         return;
      }

      long anchor42 = System.currentTimeMillis();
      if (anchor42 - this.lastDebug < 1000L) {
         return;
      }

      this.lastDebug = anchor42;
      ChatUtils.sendMessage("§7[SelfAnchor] §f" + str);
   }

   /** 方块是否正好位于其它玩家头顶（头顶那一层用 headRange 判定） */
   private boolean isHeadLayer(BlockPos pos) {
      for (PlayerEntity anchor43 : client.world.getPlayers()) {
         if (anchor43 == null || anchor43 == client.player || !anchor43.isAlive()) {
            continue;
         }

         Box box = anchor43.getBoundingBox();
         BlockPos head = new BlockPos((int)anchor43.getX(), (int)Math.ceil(box.maxY - 1.0E-4), (int)anchor43.getZ());
         if (pos.equals(head)) {
            return true;
         }
      }

      return false;
   }
}
