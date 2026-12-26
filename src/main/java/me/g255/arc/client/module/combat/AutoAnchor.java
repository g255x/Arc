package me.g255.arc.client.module.combat;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.AttackTargetPos;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.combat.AutoAnchorVec3dBoxHelper;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;
import me.g255.arc.client.utils.world.BoxEntityUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.utils.world.Vec3dEntityUtils;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoAnchor extends Multitask {
   private static AutoAnchor INSTANCE;
   public final Stopwatch stopwatch = new StopwatchImpl();
   private final Stopwatch stopwatch2 = new StopwatchImpl();
   private final ExecutorService executorService = Executors.newSingleThreadExecutor();
   private final AtomicBoolean anchorCalcRunning = new AtomicBoolean(false);
   public BlockPos pos;
   public double anchor9;
   public double anchor10;
   Setting enemyRange = this.registerSetting(new NumberSetting("EnemyRange", "Range to search for potential enemies", 1.0F, 10.0F, 13.0F));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Rotate before exploding", false));
   Setting airPlace = this.registerSetting(new BooleanSetting("AirPlace", "Replace block exploit allow you place block at air", false));
   Setting placeSwitch = this.registerSetting(new EnumSetting("PlaceSwitch", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting explodeSwitch = this.registerSetting(new EnumSetting("ExplodeSwitch", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting placeRange = this.registerSetting(new NumberSetting("PlaceRange", "The distance of your block reach", 0.0, 4.5, 6.0));
   Setting breakCrystal = this.registerSetting(new BooleanSetting("BreakCrystal", "Break crystals when placing blocks", true));
   Setting breakRange = this.registerSetting(new NumberSetting("BreakRange", "The distance of your entity reach", 0.0, 3.0, 6.0));
   Setting players = this.registerSetting(new BooleanSetting("Players", "Target players", true));
   Setting monsters = this.registerSetting(new BooleanSetting("Monsters", "Target monsters", false));
   Setting neutrals = this.registerSetting(new BooleanSetting("Neutrals", "Target neutrals", false));
   Setting animals = this.registerSetting(new BooleanSetting("Animals", "Target animals", false));
   Setting place = this.registerSetting(new BooleanSetting("Place", "Places anchors to damage enemies", true));
   Setting spamPlace = this.registerSetting(new BooleanSetting("SpamPlace", "Immediately place the anchor after explosion", true));
   Setting detectMining = this.registerSetting(new BooleanSetting("DetectMining", "Disable the spam place on mined pos", true));
   Setting placeDelay = this.registerSetting(new NumberSetting("PlaceDelay", "Delay to place anchors", 0.1F, 18.0F, 1000.0F, this::isPlaceDelayVisible));
   Setting assumeBestArmor = this.registerSetting(new BooleanSetting("AssumeBestArmor", "Assumes Prot 0 armor is max armor", false));
   Setting minDamage = this.registerSetting(new NumberSetting("MinDamage", "Minimum damage required to consider exploding anchors", 1.0F, 4.0F, 10.0F));
   Setting maxLocalDamage = this.registerSetting(new NumberSetting("MaxLocalDamage", "The maximum player damage", 4.0F, 12.0F, 20.0F));
   Setting damageRatio = this.registerSetting(new NumberSetting("DamageRatio", "Max self damage ratio", 0.1F, 1.2F, 2.0F));
   Setting asynchronous = this.registerSetting(new BooleanSetting("Asynchronous", "Performs calculations on separate threads", true));
   Setting safety = this.registerSetting(new BooleanSetting("Safety", "Accounts for total player safety when exploding anchors", true));
   Setting blockDestruction = this.registerSetting(new BooleanSetting("BlockDestruction", "Accounts for explosion block destruction when calculating damages", false));
   Setting selfExtrapolate = this.registerSetting(new BooleanSetting("SelfExtrapolate", "Accounts for motion when calculating self damage", false));
   Setting extrapolationTicks = this.registerSetting(new NumberSetting("ExtrapolationTicks", "Accounts for motion when calculating enemy positions, not fully accurate.", 0, 0, 10));
   Setting ignoreNakeds = this.registerSetting(new BooleanSetting("IgnoreNakeds", "Ignore players with no items", false));
   public Setting render = this.registerSetting(new BooleanSetting("Render", "Renders where anchors will be placed", true));
   public Setting boxMode = this.registerSetting(new EnumSetting("BoxMode", "Box rendering mode", ShapeMode.SIDE, ShapeMode.values(), this::isBoxModeVisible));
   public Setting line = this.registerSetting(new ColorSetting("Line", "The box color", createColor53(100), this::isLineVisible));
   public Setting side = this.registerSetting(new ColorSetting("Side", "The fill color", createColor53(70), this::isSideVisible));
   Setting width = this.registerSetting(new NumberSetting("Width", "The line width of the highlight", 0.1F, 1.0F, 5.0F, this::isWidthVisible));
   public Setting shrink = this.registerSetting(new BooleanSetting("Shrink", "Shrink", false, this::isShrinkVisible));
   public Setting sliderSpeed = this.registerSetting(new NumberSetting("SliderSpeed", "Slider speed", 0.1, 0.5, 1.0, this::isSliderSpeedVisible));
   public Setting startFade = this.registerSetting(new NumberSetting("StartFade", "Time of waiting for fade", 0.1, 0.2, 1.0, this::isStartFadeVisible));
   public Setting fadeSpeed = this.registerSetting(new NumberSetting("FadeSpeed", "Fade speed", 0.1, 0.3, 1.0, this::isFadeSpeedVisible));
   public Setting renderDamage = this.registerSetting(new BooleanSetting("RenderDamage", "Renders damage", false, this::isRenderDamageVisible));
   public Setting targetDamage = this.registerSetting(new BooleanSetting("TargetDamage", "Target's damage", true, this::isTargetDamageVisible));
   public Setting selfDamage = this.registerSetting(new BooleanSetting("SelfDamage", "My damage", false, this::isSelfDamageVisible));
   StackSlotHelper stackSlotHelper;
   StackSlotHelper stackSlotHelper2;
   private AttackTargetPos attackTargetPos;
   /** 塞锚（Penetrate）放好的重生锚：AutoAnchor 直接接管这一格连炸 */
   private BlockPos insertedAnchorPos;
   public static boolean nextIsAnchor;

   public AutoAnchor() {
      super("AutoAnchor", "Automatically places and explodes respawn anchors", ModuleCategory.COMBAT, 740);
      EventBusImpl.INSTANCE.computeEvent3(new AutoAnchorVec3dBoxHelper());
      INSTANCE = this;
   }

   public static AutoAnchor createAnchor() {
      return INSTANCE;
   }

   @Override
   public String getModuleInfo() {
      return this.attackTargetPos != null ? this.attackTargetPos.attackTarget().getName().getString() : super.getModuleInfo();
   }

   public Entity computeAnchor() {
      return this.attackTargetPos != null ? this.attackTargetPos.attackTarget() : null;
   }

   @Override
   public void enable() {
      this.stopwatch2.resetStopwatch(29432, 5265492, (byte)40);
      this.attackTargetPos = null;
      this.insertedAnchorPos = null;
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (client.player != null && client.world != null && !client.player.isSpectator() && tickPreEvent.getEventPhase() == EventPhase.otherEVENT) {
         if (Blink.isSetting41()) {
            this.attackTargetPos = null;
         } else if (!(Boolean)this.breakSetting.getValue() && this.isDistance6()) {
            this.attackTargetPos = null;
         } else if (client.player.isSneaking()) {
            this.attackTargetPos = null;
         } else {
            if ((Boolean)this.asynchronous.getValue()) {
               // 目标搜索如果比一个 tick 还慢，单线程 executor 会把过期任务排成长队，
               // attackTargetPos 就会一直用的是很多 tick 之前算出来的旧目标；这里用 CAS 去重，
               // 同一时刻最多挂一个计算，目标永远是最新那一次完成的结果。
               if (this.anchorCalcRunning.compareAndSet(false, true)) {
                  this.executorService.submit(() -> {
                     try {
                        this.computeDamage6();
                     } finally {
                        this.anchorCalcRunning.set(false);
                     }
                  });
               }
            }
         }
      }
   }

   @EventListener
   public void setAnchor(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (client.player != null && client.world != null) {
         StackSlotHelper stackSlotHelper3 = new StackSlotHelper(Items.RESPAWN_ANCHOR, (SwapMode)this.placeSwitch.getValue()).findTargetSlot();
         this.stackSlotHelper = new StackSlotHelper(Items.GLOWSTONE, (SwapMode)this.placeSwitch.getValue()).findTargetSlot();
         this.stackSlotHelper2 = new StackSlotHelper(new Predicate() {
            @Override
            public boolean test(Object tickEntitiesPreEvent) {
               return AutoAnchor.isAnchor3((ItemStack)tickEntitiesPreEvent);
            }
         }, (SwapMode)this.explodeSwitch.getValue()).findTargetSlot();
         if (!stackSlotHelper3.isSlotValid() || !this.stackSlotHelper.isSlotValid() || !this.stackSlotHelper2.isSlotValid()) {
            this.attackTargetPos = null;
         } else if (Blink.isSetting41()) {
            this.attackTargetPos = null;
         } else if (!(Boolean)this.breakSetting.getValue() && this.isDistance6()) {
            this.attackTargetPos = null;
         } else if (client.player.isSneaking()) {
            this.attackTargetPos = null;
         } else {
            if (!(Boolean)this.asynchronous.getValue()) {
               this.attackTargetPos = this.computeAnchor2();
            }

            if (this.stopwatch2.hasElapsed((Number)this.placeDelay.getValue())) {
               this.stopwatch2.resetStopwatch(29432, 5265492, (byte)40);
               if (this.attackTargetPos != null) {
                  BlockPos anchor19 = this.attackTargetPos.getPos();
                  BlockState state2 = client.world.getBlockState(anchor19);
                  BlockPosBlockItemHelper blockPosBlockItemHelper = this.attackTargetPos.anchorPlacement();
                  blockPosBlockItemHelper.firstIsSlot = true;
                  Direction direction = PlacementUtils.computeDistance(anchor19, (Double)this.placeRange.getValue());
                  if (direction == null) {
                     return;
                  }

                  int anchor20 = Managers.inventoryTracker.getSelectedSlot();
                  boolean isAnchor = state2.getBlock() instanceof RespawnAnchorBlock;

                  // 还没锚 → 先放一个（aan 内部按“假想 air”算支撑面，锚/空气都能放）
                  if (!isAnchor && !this.isCrystal13(blockPosBlockItemHelper)) {
                     return;
                  }

                  // 连炸：充能 → 引爆 → 立刻补锚。
                  // 原版只在 antiSurround+SpamPlace 分支补锚，普通光环引爆后不补，下一 tick 才重放，
                  // 中间留一个“空气间隙”把连炸打断；这里改成每次引爆都补（Alien 的 Spam 手法）。
                  this.computeSlot18(anchor19, direction, this.stackSlotHelper, anchor20);
                  this.computeSlot18(anchor19, direction, this.stackSlotHelper2, anchor20);
                  if ((Boolean)this.spamPlace.getValue() && !this.isMineTarget(anchor19)) {
                     this.isCrystal13(blockPosBlockItemHelper);
                  }
               }
            }
         }
      }
   }

   private boolean isCrystal13(BlockPosBlockItemHelper blockPosBlockItemHelper) {
      AttackTargetPos attackTargetPos2 = this.attackTargetPos;
      if (blockPosBlockItemHelper.isSlot16((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue()) && attackTargetPos2 != null) {
         this.pos = blockPosBlockItemHelper.pos;
         this.anchor9 = attackTargetPos2.damage();
         this.anchor10 = attackTargetPos2.selfDamage();
         this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
         return true;
      } else {
         return false;
      }
   }

   private void computeSlot18(BlockPos slot280, Direction direction, StackSlotHelper stackSlotHelper3, int slot281) {
      if (this.attackTargetPos != null) {
         this.pos = slot280;
         this.anchor9 = this.attackTargetPos.damage();
         this.anchor10 = this.attackTargetPos.selfDamage();
         this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
         stackSlotHelper3.swapToSlot(slot281);
         this.createDamage2(slot280, direction);
         stackSlotHelper3.swapToSlotWithMode(slot281);
      }
   }

   private boolean isMineTarget(BlockPos mineTarget28) {
      if (!(Boolean)this.detectMining.getValue()) {
         return false;
      }

      boolean newIsMineTarget;
      if (Managers.breakManager.isDistance10(mineTarget28) && Managers.breakManager.isPacket11(mineTarget28)) {
         newIsMineTarget = true;
      } else {
         newIsMineTarget = false;
      }

      return newIsMineTarget;
   }

   private AttackTargetPos computeAnchor2() {
      // 塞锚位置只作为普通候选参与正常的目标选择（按伤害/自伤等原有逻辑），不再强制优先；
      // 这里只清理已经不再是重生锚的记录
      if (this.insertedAnchorPos != null
         && !(client.world.getBlockState(this.insertedAnchorPos).getBlock() instanceof RespawnAnchorBlock)) {
         this.insertedAnchorPos = null;
      }

      Entity anchor21 = null;
      BlockPos anchor22 = null;
      double anchor23 = 0.0;
      double anchor24 = 0.0;
      boolean targetIsAnchor = false;
      boolean prevIsAnchor = false;
      BlockPosBlockItemHelper blockPosBlockItemHelper = null;

      // 实体只过滤一次，候选格循环复用（原版每个候选格都重新遍历 getEntities + 过滤）
      List<Entity> targetEntities = new ArrayList<>();
      for (Entity friend7 : client.world.getEntities()) {
         if (!friend7.isAlive() || friend7 == client.player || !this.isPosition39(friend7)) {
            continue;
         }

         if (Managers.friendManager.isColor23(friend7.getName())) {
            continue;
         }

         if (friend7 instanceof PlayerEntity friend8 && (Boolean)this.ignoreNakeds.getValue() && WorldUtils.isEntity2(friend8)) {
            continue;
         }

         targetEntities.add(friend7);
      }

      Iterator anchor25 = this.createRange(client.player.getPos()).iterator();
      while (anchor25.hasNext()) {
         BlockPos anchor26 = (BlockPos)anchor25.next();
         BlockState blockState = client.world.getBlockState(anchor26);
         double anchor27 = client.player.getEyePos().distanceTo(anchor26.toCenterPos());
         if (anchor27 > (Double)this.placeRange.getValue() + 0.5) {
            continue;
         }

         boolean currentIsAnchor = blockState.getBlock() instanceof RespawnAnchorBlock;
         if (!blockState.isReplaceable() && !currentIsAnchor) {
            continue;
         }

         BlockPosBlockItemHelper blockPosBlockItemHelper2 = new BlockPosBlockItemHelper(anchor26, Items.RESPAWN_ANCHOR, (Boolean)this.airPlace.getValue(), (SwapMode)this.placeSwitch.getValue());
         if (!blockPosBlockItemHelper2.isSlot14((Double)this.placeRange.getValue(), (Boolean)this.breakCrystal.getValue()) && !currentIsAnchor) {
            continue;
         }

         double anchor28 = Vec3dEntityUtils.createDistance15(
            client.player, anchor26.toCenterPos(), (Boolean)this.blockDestruction.getValue(), 10.0F, Set.of(anchor26), (Boolean)this.selfExtrapolate.getValue() ? (Integer)this.extrapolationTicks.getValue() : 0, false
         );
         if (this.isDamage6(anchor28)) {
            continue;
         }

         for (Entity distance69 : targetEntities) {
            if (distance69 instanceof PlayerEntity distance70) {
               targetIsAnchor = WorldUtils.isPosition18(distance70, anchor26, true, true);
            }

            if (anchor26.getSquaredDistance(distance69.getPos()) > 144.0) {
               continue;
            }

            if (client.player.squaredDistanceTo(distance69) > (double)((Float)this.enemyRange.getValue() * (Float)this.enemyRange.getValue())) {
               continue;
            }

            double distance71 = Vec3dEntityUtils.createDistance15(
               distance69, anchor26.toCenterPos(), (Boolean)this.blockDestruction.getValue(), 10.0F, Set.of(anchor26), (Integer)this.extrapolationTicks.getValue(), (Boolean)this.assumeBestArmor.getValue()
            );
            if (this.isDamage7(distance71, anchor28) || distance71 <= anchor23) {
               continue;
            }

            anchor21 = distance69;
            anchor22 = anchor26;
            anchor23 = distance71;
            anchor24 = anchor28;
            prevIsAnchor = targetIsAnchor;
            blockPosBlockItemHelper = blockPosBlockItemHelper2;
         }
      }

      if (anchor22 == null || anchor23 < (double)((Float)this.minDamage.getValue()).floatValue()) {
         return null;
      }

      return new AttackTargetPos(anchor21, anchor22, blockPosBlockItemHelper, prevIsAnchor, anchor23, anchor24);
   }

   private void createDamage2(BlockPos damage5, Direction direction) {
      PlacementUtils.placeBlock(damage5, direction, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
   }

   private boolean isDamage6(double damage6) {
      if (!client.player.isCreative()) {
         float damage7 = client.player.getHealth() + client.player.getAbsorptionAmount();
         if ((Boolean)this.safety.getValue() && damage6 >= damage7 + 0.5F) {
            return true;
         }

         boolean currentIsDamage;
         if (damage6 > ((Float)this.maxLocalDamage.getValue()).floatValue()) {
            currentIsDamage = true;
         } else {
            currentIsDamage = false;
         }

         return currentIsDamage;
      } else {
         return false;
      }
   }

   private boolean isDamage7(double damage8, double damage9) {
      boolean targetIsRange;
      if (damage8 / damage9 < ((Float)this.damageRatio.getValue()).floatValue()) {
         targetIsRange = true;
      } else {
         targetIsRange = false;
      }

      return targetIsRange;
   }

   private List createRange(Vec3d vec) {
      double newRange = Math.ceil((Double)this.placeRange.getValue() + 1.0);
      return this.createRange2(newRange, vec);
   }

   private List createRange2(double oldRange, Vec3d vec) {
      ArrayList arrayList = new ArrayList();

      for (double range2 = -oldRange; range2 <= oldRange; range2++) {
         for (double range3 = -oldRange; range3 <= oldRange; range3++) {
            for (double range4 = -oldRange; range4 <= oldRange; range4++) {
               BlockPos range5 = new BlockPos(new Vec3i((int)(vec.getX() + range2), (int)(vec.getY() + range3), (int)(vec.getZ() + range4)));
               arrayList.add(range5);
            }
         }
      }

      return arrayList;
   }

   private boolean isPosition39(Entity position123) {
      boolean isPosition74;
      if ((!(position123 instanceof PlayerEntity) || !(Boolean)this.players.getValue())
         && (!BoxEntityUtils.isDamage8(position123) || !(Boolean)this.monsters.getValue())
         && (!BoxEntityUtils.isTarget7(position123) || !(Boolean)this.neutrals.getValue())
         && (!BoxEntityUtils.isEntity18(position123) || !(Boolean)this.animals.getValue())) {
         isPosition74 = false;
      } else {
         isPosition74 = true;
      }

      return isPosition74;
   }

   public BlockPos computeAnchor3() {
      return this.attackTargetPos == null ? null : this.attackTargetPos.getPos();
   }

   public void setInsertedAnchorPos(BlockPos pos) {
      this.insertedAnchorPos = pos;
   }

   public BlockPos getInsertedAnchorPos() {
      return this.insertedAnchorPos;
   }

   static boolean isAnchor3(ItemStack stack) {
      boolean lastIsAnchor;
      if (stack.getItem() != Items.GLOWSTONE) {
         lastIsAnchor = true;
      } else {
         lastIsAnchor = false;
      }

      return lastIsAnchor;
   }

   private void computeDamage6() {
      try {
         this.attackTargetPos = this.computeAnchor2();
      } catch (RuntimeException ignored) {
         // 异步线程读实体属性时可能碰上主线程并发修改（日志里出现过 Object2ObjectOpenHashMap NPE），
         // 这一 tick 的搜索放弃，不要打断后续 tick 的正常目标选择
      }
   }

   private Boolean isSelfDamageVisible() {
      return (Boolean)this.render.getValue();
   }

   private Boolean isTargetDamageVisible() {
      return (Boolean)this.render.getValue();
   }

   private Boolean isRenderDamageVisible() {
      return (Boolean)this.render.getValue();
   }

   private Boolean isFadeSpeedVisible() {
      return (Boolean)this.render.getValue();
   }

   private Boolean isStartFadeVisible() {
      return (Boolean)this.render.getValue();
   }

   private Boolean isSliderSpeedVisible() {
      return (Boolean)this.render.getValue();
   }

   private Boolean isShrinkVisible() {
      return (Boolean)this.render.getValue();
   }

   private Boolean isWidthVisible() {
      return (Boolean)this.render.getValue();
   }

   private Boolean isSideVisible() {
      return (Boolean)this.render.getValue();
   }

   private Boolean isLineVisible() {
      return (Boolean)this.render.getValue();
   }

   private Boolean isBoxModeVisible() {
      return (Boolean)this.render.getValue();
   }

   private Boolean isPlaceDelayVisible() {
      return (Boolean)this.place.getValue();
   }

   private static Color createColor53(int color109) {
      return new Color(255, 255, 255, color109);
   }
}
