package me.g255.arc.client.module.combat;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import me.g255.arc.client.utils.combat.RoundingUtils;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.EndCrystalItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import me.g255.arc.client.combat.AutoCrystalVec3dBlockPosManager;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.RunEvent;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.event.world.AddEntity_2Event;
import me.g255.arc.client.event.world.BlockPosEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.DefaultDegreesMode;
import me.g255.arc.client.model.combat.AutoCrystalFullSemiMode;
import me.g255.arc.client.model.combat.AutoCrystalNativeProtocolMode;
import me.g255.arc.client.model.combat.AutoCrystalNoneBypassMode;
import me.g255.arc.client.model.combat.AutoCrystalNonePlaceMode;
import me.g255.arc.client.model.combat.AutoCrystalNormalSilentMode;
import me.g255.arc.client.model.combat.AutoCrystalNormalStrictMode;
import me.g255.arc.client.model.combat.AutoCrystalPlaceBreakMode;
import me.g255.arc.client.model.combat.DamageDataAttackTarget;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.player.SwingMode;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.model.render.SliderFadeMode;
import me.g255.arc.client.module.HitResultWorldHelper;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.exploit.FastLatency;
import me.g255.arc.client.module.movement.Sprint;
import me.g255.arc.client.module.player.BlockPosBoxMultitask;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.ConcurrentLinkedDeque;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.TickStopwatch;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.combat.AttackWindowCounter;
import me.g255.arc.client.utils.player.EnchantmentUtils;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;
import me.g255.arc.client.utils.world.BlockUtils;
import me.g255.arc.client.utils.world.BoxEntityUtils;
import me.g255.arc.client.utils.world.BoxUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.utils.world.Vec3dEntityUtils;
import me.g255.arc.client.world.BlockPosHashSet;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoCrystal extends Multitask {
   private static final Box crystal10 = new Box(-1.0, 0.0, -1.0, 1.0, 2.0, 1.0);
   private static AutoCrystal INSTANCE;
   public final Stopwatch stopwatch = new StopwatchImpl();
   public final Map map = new HashMap();
   private final StopwatchImpl stopwatchImpl = new StopwatchImpl();
   private final Stopwatch stopwatch2 = new StopwatchImpl();
   private final Stopwatch stopwatch3 = new StopwatchImpl();
   private final Stopwatch stopwatch4 = new TickStopwatch();
   private final Deque deque = new ConcurrentLinkedDeque();
   private final Map crystal12 = Collections.synchronizedMap(new ConcurrentHashMap());
   private final Map crystal13 = Collections.synchronizedMap(new ConcurrentHashMap());
   private final AttackWindowCounter unidentifiedHelper11 = new AttackWindowCounter();
   private final Map crystal14 = new HashMap();
   private final ExecutorService executorService = Executors.newSingleThreadExecutor();
   public BlockPos pos;
   public double crystal15;
   public double crystal16;
   Setting crystal17 = this.registerSetting(new EnumSetting("Page", "The pages", AutoCrystalPlaceBreakMode.PLACE, AutoCrystalPlaceBreakMode.values()));
   Setting place = this.registerSetting(new BooleanSetting("Place", "Places crystals to damage enemies. Place settings will only function if this setting is enabled", true, this::isPlaceVisible));
   Setting placeDelay = this.registerSetting(new NumberSetting("PlaceDelay", "Delay to place crystals", 0.0F, 100.0F, 1000.0F, this::isPlaceDelayVisible));
   Setting placeRange = this.registerSetting(new NumberSetting("PlaceRange", "Range to place crystals", 0.1F, 4.0F, 6.0F, this::isPlaceRangeVisible));
   Setting placeWallRange = this.registerSetting(new NumberSetting("PlaceWallRange", "Range to place crystals through walls", 0.1F, 4.0F, 6.0F, this::isPlaceWallRangeVisible));
   Setting crystal18 = this.registerSetting(new EnumSetting("Swap", "Swaps to an end crystal before placing if the player is not holding one", AutoCrystalNormalSilentMode.firstCRYSTAL, AutoCrystalNormalSilentMode.values(), this::isSwapVisible));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values(), this::isSwapActionVisible));
   Setting placements = this.registerSetting(
      new EnumSetting("Placements", "Version standard for placing end crystals", AutoCrystalNativeProtocolMode.NATIVE, AutoCrystalNativeProtocolMode.values(), this::isPlacementsVisible)
   );
   Setting sequential = this.registerSetting(new EnumSetting("Sequential", "Places a crystal after spawn", AutoCrystalNormalStrictMode.tempCRYSTAL, AutoCrystalNormalStrictMode.values(), this::isSequentialVisible));
   Setting forcePlace = this.registerSetting(new BooleanSetting("ForcePlace", "Allow min damage", false, this::isForcePlaceVisible));
   Setting minHealth = this.registerSetting(new NumberSetting("MinHealth", "If target's health lower than this", 0.1F, 4.0F, 36.0F, this::isMinHealthVisible));
   Setting forceDamage = this.registerSetting(new NumberSetting("ForceDamage", "Turned to this", 0.1F, 2.0F, 36.0F, this::isForceDamageVisible));
   Setting placeSwing = this.registerSetting(new EnumSetting("PlaceSwing", "Swing side for place crystal", SwingMode.Normal, SwingMode.values(), this::isPlaceSwingVisible));
   Setting instant = this.registerSetting(new BooleanSetting("Instant", "Instantly attacks crystals when they spawn", false, this::isInstantVisible));
   Setting instantDelay = this.registerSetting(new NumberSetting("InstantDelay", "Delay to break crystals", 0.0F, 50.0F, 1000.0F, this::isInstantDelayVisible));
   Setting inhibit = this.registerSetting(new BooleanSetting("Inhibit", "Prevents excessive attacks", true, this::isInhibitVisible));
   Setting breakDelay = this.registerSetting(new NumberSetting("BreakDelay", "Delay to break crystals", 0.0F, 50.0F, 1000.0F, this::isBreakDelayVisible));
   Setting attackDelay = this.registerSetting(new NumberSetting("AttackDelay", "Added delays", 0.0F, 0.0F, 5.0F, this::isAttackDelayVisible));
   Setting attackFactor = this.registerSetting(new NumberSetting("AttackFactor", "Factor of attack delay", 0, 0, 3, this::isAttackFactorVisible));
   Setting attackLimit = this.registerSetting(new NumberSetting("AttackLimit", "The number of attacks before considering a crystal unbreakable", 0.5F, 1.5F, 20.0F, this::isAttackLimitVisible));
   Setting timeout = this.registerSetting(new BooleanSetting("Timeout", "Uses attack latency to calculate break delays", false, this::isTimeoutVisible));
   Setting breakTimeout = this.registerSetting(new NumberSetting("BreakTimeout", "Time after waiting for the average break time before considering a crystal attack failed", 0.0F, 3.0F, 10.0F, this::isBreakTimeoutVisible));
   Setting minTimeout = this.registerSetting(new NumberSetting("MinTimeout", "Minimum time before considering a crystal break/place failed", 0.0F, 5.0F, 20.0F, this::isMinTimeoutVisible));
   Setting ticksExisted = this.registerSetting(new NumberSetting("TicksExisted", "Minimum ticks alive to consider crystals for attack", 0, 0, 10, this::isTicksExistedVisible));
   Setting breakRange = this.registerSetting(new NumberSetting("BreakRange", "Range to break crystals", 0.1F, 4.0F, 6.0F, this::isBreakRangeVisible));
   Setting breakWallRange = this.registerSetting(new NumberSetting("BreakWallRange", "Range to break crystals through walls", 0.1F, 4.0F, 6.0F, this::isBreakWallRangeVisible));
   Setting breakSwing = this.registerSetting(new EnumSetting("BreakSwing", "Swing side for attack crystal", SwingMode.Normal, SwingMode.values(), this::isBreakSwingVisible));
   Setting rotate = this.registerSetting(new EnumSetting("Rotate", "Rotate before placing and breaking", AutoCrystalNonePlaceMode.NORMAL, AutoCrystalNonePlaceMode.values(), this::isRotateVisible));
   Setting yawStep = this.registerSetting(new EnumSetting("YawStep", "Rotates yaw over multiple ticks to prevent certain rotation flags in NCP", AutoCrystalFullSemiMode.targetCRYSTAL, AutoCrystalFullSemiMode.values(), this::isYawStepVisible));
   Setting yawStepLimit = this.registerSetting(new NumberSetting("YawStep-Limit", "Maximum yaw rotation in degrees for one tick", 1, 180, 180, DefaultDegreesMode.DEGREES, this::isYawStepLimitVisible));
   Setting whileUsing = this.registerSetting(new BooleanSetting("WhileUsing", "Allows actions while using items", false, this::isWhileUsingVisible));
   Setting whileMining = this.registerSetting(new BooleanSetting("WhileMining", "Allows attacking while mining blocks", true, this::isWhileMiningVisible));
   Setting swapPenalty = this.registerSetting(new NumberSetting("SwapPenalty", "Delay for attacking after swapping items which prevents NCP flags", 0.0F, 0.0F, 10.0F, this::isSwapPenaltyVisible));
   Setting shieldMode = this.registerSetting(new EnumSetting("ShieldMode", "How to consider shields", AutoCrystalNoneBypassMode.prevCRYSTAL, AutoCrystalNoneBypassMode.values(), this::isShieldModeVisible));
   Setting surroundFucker = this.registerSetting(new BooleanSetting("SurroundFucker", "That seems to be effective, right?", false, this::isSurroundFuckerVisible));
   Setting antiSurround = this.registerSetting(new BooleanSetting("AntiSurround", "Places on mining blocks that when broken, can be placed on to damage enemies. Instantly destroys items spawned from breaking block and allows faster placing", false, this::isAntiSurroundVisible));
   Setting prePlacement = this.registerSetting(new BooleanSetting("PrePlacement", "Places on surrounding blocks to block place", false, this::isPrePlacementVisible));
   Setting cevBomber = this.registerSetting(new BooleanSetting("CevBomber", "Places on mining blocks", false, this::isCevBomberVisible));
   Setting cevDamage = this.registerSetting(new NumberSetting("CevDamage", "Minimum damage", 1.0F, 8.0F, 10.0F, this::isCevDamageVisible));
   Setting miningProgress = this.registerSetting(new NumberSetting("MiningProgress", "The progress of mining", 0.0, 80.0, 100.0, this::isMiningProgressVisible));
   Setting resetCrystal = this.registerSetting(new BooleanSetting("ResetCrystal", "Attack blocker crystal", false, this::isResetCrystalVisible));
   Setting armorBreaker = this.registerSetting(new BooleanSetting("ArmorBreaker", "Attempts to break enemy armor with crystals", true, this::isArmorBreakerVisible));
   Setting armorScale = this.registerSetting(new NumberSetting("ArmorScale", "Armor damage scale before attempting to break enemy armor with crystals", 1.0F, 5.0F, 20.0F, DefaultDegreesMode.PERCENT, this::isArmorScaleVisible));
   Setting asynchronous = this.registerSetting(new BooleanSetting("Asynchronous", "Performs calculations on separate threads", true, this::isAsynchronousVisible));
   Setting enemyRange = this.registerSetting(new NumberSetting("EnemyRange", "Range to search for potential enemies", 1.0F, 10.0F, 13.0F, this::isEnemyRangeVisible));
   Setting ignoreNakeds = this.registerSetting(new BooleanSetting("IgnoreNakeds", "Ignore players with no items", false, this::isIgnoreNakedsVisible));
   Setting minDamage = this.registerSetting(new NumberSetting("MinDamage", "Minimum damage required to consider attacking or placing an end crystal", 1.0F, 4.0F, 10.0F, this::isMinDamageVisible));
   Setting maxLocalDamage = this.registerSetting(new NumberSetting("MaxLocalDamage", "The maximum player damage", 4.0F, 12.0F, 20.0F, this::isMaxLocalDamageVisible));
   Setting damageRatio = this.registerSetting(new NumberSetting("DamageRatio", "Max self damage ratio", 0.1F, 1.2F, 2.0F, this::isDamageRatioVisible));
   Setting instantCalc = this.registerSetting(new BooleanSetting("Instant-Calc", "Calculates a crystal when it spawns and attacks if it meets MINIMUM requirements, this will result in non-ideal crystal attacks", false, this::isInstantCalcVisible));
   Setting instantDamage = this.registerSetting(new NumberSetting("InstantDamage", "Minimum damage to attack crystals instantly", 1.0F, 6.0F, 10.0F, this::isInstantDamageVisible));
   Setting instantMax = this.registerSetting(new BooleanSetting("InstantMax", "Attacks crystals instantly if they exceed the previous max attack damage (Note: This is still not a perfect check because the next tick could have better damages)", true, this::isInstantMaxVisible));
   Setting ignoreItem = this.registerSetting(new BooleanSetting("IgnoreItem", "Attempts to replace crystals in surrounds", false, this::isIgnoreItemVisible));
   Setting assumeBestArmor = this.registerSetting(new BooleanSetting("AssumeBestArmor", "Assumes Prot 0 armor is max armor", false, this::isAssumeBestArmorVisible));
   Setting lethalMultiplier = this.registerSetting(new NumberSetting("LethalMultiplier", "If we can kill an enemy with this many crystals, disregard damage values", 0.0F, 1.5F, 4.0F, this::isLethalMultiplierVisible));
   Setting lethalTotem = this.registerSetting(new BooleanSetting("Lethal-Totem", "Predicts totems and places crystals to instantly double pop and kill the target", false, this::isLethalTotemVisible));
   Setting lethalDamageTick = this.registerSetting(new BooleanSetting("Lethal-DamageTick", "Places lethal crystals only on ticks where they damage entities", false, this::isLethalDamageTickVisible));
   Setting safety = this.registerSetting(new BooleanSetting("Safety", "Accounts for total player safety when attacking and placing crystals", true, this::isSafetyVisible));
   Setting safetyOverride = this.registerSetting(new BooleanSetting("SafetyOverride", "Overrides the safety checks if the crystal will kill an enemy", false, this::isSafetyOverrideVisible));
   Setting blockDestruction = this.registerSetting(new BooleanSetting("BlockDestruction", "Accounts for explosion block destruction when calculating damages", false, this::isBlockDestructionVisible));
   Setting selfExtrapolate = this.registerSetting(new BooleanSetting("SelfExtrapolate", "Accounts for motion when calculating self damage", false, this::isSelfExtrapolateVisible));
   Setting extrapolationTicks = this.registerSetting(new NumberSetting("ExtrapolationTicks", "Accounts for motion when calculating enemy positions, not fully accurate", 0, 0, 10, this::isExtrapolationTicksVisible));
   Setting players = this.registerSetting(new BooleanSetting("Players", "Target players", true, this::isPlayersVisible));
   Setting monsters = this.registerSetting(new BooleanSetting("Monsters", "Target monsters", false, this::isMonstersVisible));
   Setting neutrals = this.registerSetting(new BooleanSetting("Neutrals", "Target neutrals", false, this::isNeutralsVisible));
   Setting animals = this.registerSetting(new BooleanSetting("Animals", "Target animals", false, this::isAnimalsVisible));
   Setting shulkers = this.registerSetting(new BooleanSetting("Shulkers", "Target shulker boxes", false, this::isShulkersVisible));
   Setting support = this.registerSetting(new BooleanSetting("Support", "Auto place of crystal base(obsidian)", false, this::isSupportVisible));
   Setting baseRotate = this.registerSetting(new BooleanSetting("Base-Rotate", "Place block with rotation", false, this::isBaseRotateVisible));
   Setting airPlace = this.registerSetting(new BooleanSetting("AirPlace", "Replace block exploit allow you place block at air", false, this::isAirPlaceVisible));
   Setting baseDelay = this.registerSetting(new NumberSetting("Base-Delay", "Delay to place base", 1, 4, 20, this::isBaseDelayVisible));
   Setting maxOverride = this.registerSetting(new NumberSetting("MaxOverride", "Base can be placed when the crystal damage is below the set value", 0.0F, 6.0F, 36.0F, this::isMaxOverrideVisible));
   Setting baseSwapAction = this.registerSetting(new EnumSetting("Base-SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values(), this::isBaseSwapActionVisible));
   public Setting render = this.registerSetting(new EnumSetting("Render", "Renders the current placement", SliderFadeMode.SLIDERFADEMODE, SliderFadeMode.values(), this::isRenderVisible));
   public Setting boxMode = this.registerSetting(new EnumSetting("BoxMode", "Box rendering mode", ShapeMode.SIDE, ShapeMode.values(), this::isBoxModeVisible));
   public Setting line = this.registerSetting(new ColorSetting("Line", "The box color", createCrystal19(100), this::isLineVisible));
   public Setting side = this.registerSetting(new ColorSetting("Side", "The fill color", createCrystal19(70), this::isSideVisible));
   Setting width = this.registerSetting(new NumberSetting("Width", "The line width of the highlight", 0.1F, 1.0F, 5.0F, this::isWidthVisible));
   public Setting shrink = this.registerSetting(new BooleanSetting("Shrink", "Shrink", false, this::isShrinkVisible));
   public Setting sliderSpeed = this.registerSetting(new NumberSetting("SliderSpeed", "Slider speed", 0.1, 0.5, 1.0, this::isSliderSpeedVisible));
   public Setting startFade = this.registerSetting(new NumberSetting("StartFade", "Time of waiting for fade", 0.1, 0.2, 1.0, this::isStartFadeVisible));
   public Setting fadeSpeed = this.registerSetting(new NumberSetting("FadeSpeed", "Fade speed", 0.1, 0.3, 1.0, this::isFadeSpeedVisible));
   public Setting fadeTime = this.registerSetting(new NumberSetting("Fade-Time", "Timer for the fade", 0, 250, 1000, this::isFadeTimeVisible));
   public Setting renderDamage = this.registerSetting(new BooleanSetting("RenderDamage", "Renders damage", false, this::isRenderDamageVisible));
   public Setting targetDamage = this.registerSetting(new BooleanSetting("TargetDamage", "Target's damage", true, this::isTargetDamageVisible));
   public Setting selfDamage = this.registerSetting(new BooleanSetting("SelfDamage", "My damage", false, this::isSelfDamageVisible));
   Setting targetName = this.registerSetting(new BooleanSetting("TargetName", "Displayed content", true, this::isTargetNameVisible));
   Setting damage = this.registerSetting(new BooleanSetting("Damage", "Displayed content", true, this::isDamageVisible));
   Setting breakMs = this.registerSetting(new BooleanSetting("BreakMs", "Displayed content", false, this::isBreakMsVisible));
   Setting suffix = this.registerSetting(new BooleanSetting("Suffix", ":)", true, this::isSuffixVisible));
   Setting crystal11 = this.registerSetting(new BooleanSetting("CPS", "crystal per second", false, this::isCpsVisible));
   StackSlotHelper stackSlotHelper = null;
   private DamageDataAttackTarget damageDataAttackTarget;
   private DamageDataAttackTarget damageDataAttackTarget2;
   private Vec3d vec;
   private boolean lastIsCrystal;
   private boolean firstIsCrystal;

   public AutoCrystal() {
      super("AutoCrystal", "Attacks entities with end crystals", ModuleCategory.COMBAT, 750);
      this.getSetting5(this.breakSetting);
      EventBusImpl.INSTANCE.computeEvent3(new AutoCrystalVec3dBlockPosManager());
      INSTANCE = this;
   }

   public static AutoCrystal createCrystal23() {
      return INSTANCE;
   }

   @Override
   public String getModuleInfo() {
      Entity crystal153 = this.createDamage3();
      if (crystal153 == null) {
         return super.getModuleInfo();
      }

      StringBuilder stringBuilder = new StringBuilder();
      if ((Boolean)this.targetName.getValue()) {
         stringBuilder.append(crystal153.getName().getString());
      }

      if ((Boolean)this.damage.getValue()) {
         if (!stringBuilder.isEmpty()) {
            stringBuilder.append(", ");
         }

         stringBuilder.append(RoundingUtils.createScale(this.crystal15, 1));
      }

      if ((Boolean)this.breakMs.getValue()) {
         if (!stringBuilder.isEmpty()) {
            stringBuilder.append(", ");
         }

         Object timestamp19;
         if (this.stopwatchImpl.hasElapsed(((Float)this.breakDelay.getValue()).floatValue() + 2000.0F)) {
            timestamp19 = Integer.valueOf(0);
         } else {
            timestamp19 = this.computeCrystal14() + ((Boolean)this.suffix.getValue() ? "ms" : "");
         }

         stringBuilder.append(timestamp19);
      }

      if ((Boolean)this.crystal11.getValue()) {
         if (!stringBuilder.isEmpty()) {
            stringBuilder.append(", ");
         }

         stringBuilder.append(this.unidentifiedHelper11.createMovement2());
      }

      return stringBuilder.toString();
   }

   public Entity createDamage3() {
      DamageDataAttackTarget damageDataAttackTarget3 = this.damageDataAttackTarget2;
      if (this.damageDataAttackTarget != null) {
         return this.damageDataAttackTarget.attackTarget();
      } else {
         return (DamageDataAttackTarget)damageDataAttackTarget3 != null ? damageDataAttackTarget3.attackTarget() : null;
      }
   }

   @Override
   public void enable() {
      this.pos = null;
      this.damageDataAttackTarget = null;
      this.damageDataAttackTarget2 = null;
      this.vec = null;
      this.stackSlotHelper = null;
      this.crystal12.clear();
      this.crystal14.clear();
      this.crystal13.clear();
      this.deque.clear();
      this.map.clear();
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      this.enable();
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (client.player != null && client.world != null && !client.player.isSpectator() && tickPreEvent.getEventPhase() == EventPhase.otherEVENT) {
         if ((Boolean)this.asynchronous.getValue()) {
            ExecutorService surroundBlock28 = this.executorService;
            Runnable runnable = this::computeCrystal17;
            surroundBlock28.submit(runnable);
         }
      }
   }

   @EventListener
   public void createCrystal24(BlockPosEvent blockPosEvent) {
      if (blockPosEvent.getEventPhase() != EventPhase.otherEVENT || !(Boolean)this.surroundFucker.getValue()) {
         return;
      }

      this.stackSlotHelper = new StackSlotHelper(Items.END_CRYSTAL, (SwapMode)this.swapAction.getValue()).findTargetSlot();
      if (!this.stackSlotHelper.isSlotValid()) {
         return;
      }

      Vec3d vec = blockPosEvent.getPos().toBottomCenterPos();
      BlockPos crystal154 = blockPosEvent.getPos().down();
      if (!this.isSurroundBlock10(crystal154) || !this.isCrystal28(crystal154)) {
         return;
      }

      BlockPos crystal155 = crystal154.up();
      if (this.placements.getValue() == AutoCrystalNativeProtocolMode.PROTOCOL && !client.world.isAir(crystal155.up())) {
         return;
      }

      Box box = new Box(crystal154.up().toBottomCenterPos(), crystal154.up(3).toBottomCenterPos());
      Iterator crystal156 = client.world.getOtherEntities((Entity)null, box).iterator();
      while (crystal156.hasNext()) {
         Entity crystal157 = (Entity)crystal156.next();
         if (!crystal157.isAlive() || crystal157 instanceof ItemEntity) {
            continue;
         }

         if (!(crystal157 instanceof EndCrystalEntity)) {
            return;
         }

         EndCrystalEntity endCrystalEntity = (EndCrystalEntity)crystal157;
         Integer integer = (Integer)this.crystal14.get(Integer.valueOf(endCrystalEntity.getId()));
         double crystal158 = this.createCrystal27(client.player, endCrystalEntity.getPos(), (Boolean)this.blockDestruction.getValue(), (Boolean)this.selfExtrapolate.getValue() ? (Integer)this.extrapolationTicks.getValue() : 0, false);
         if ((Boolean)this.safety.getValue() && this.isDamage11(crystal158)) {
            return;
         }

         if (!this.isCrystal27(endCrystalEntity)) {
            return;
         }

         if (integer != null && (float)integer.intValue() > (Float)this.attackLimit.getValue() * 10.0F) {
            return;
         }
      }

      if (!this.isCrystal26(vec)) {
         return;
      }

      double target10 = this.createCrystal29(client.player, crystal154, (Boolean)this.blockDestruction.getValue(), (Boolean)this.selfExtrapolate.getValue() ? (Integer)this.extrapolationTicks.getValue() : 0, false);
      if (this.isDamage11(target10)) {
         return;
      }

      Iterator targetTick = client.world.getEntities().iterator();
      while (targetTick.hasNext()) {
         Entity friend9 = (Entity)targetTick.next();
         if (!(friend9 instanceof LivingEntity)) {
            continue;
         }

         LivingEntity living = (LivingEntity)friend9;
         if (!friend9.isAlive() || friend9 == client.player || !this.isPosition59(friend9)) {
            continue;
         }

         if (Managers.friendManager.isColor23(friend9.getName())) {
            continue;
         }

         if ((Boolean)this.ignoreNakeds.getValue() && WorldUtils.isEntity2(living)) {
            continue;
         }

         if (vec.squaredDistanceTo(friend9.getPos()) > 144.0) {
            continue;
         }

         if (client.player.squaredDistanceTo(friend9) > (double)((Float)this.enemyRange.getValue() * (Float)this.enemyRange.getValue())) {
            continue;
         }

         double distance72 = this.createCrystal29(friend9, crystal154, (Boolean)this.blockDestruction.getValue(), (Integer)this.extrapolationTicks.getValue(), (Boolean)this.assumeBestArmor.getValue());
         if (this.damageDataAttackTarget2 != null && distance72 <= this.damageDataAttackTarget2.damage() - 1.0) {
            continue;
         }

         if (distance72 <= (double)((Float)this.minDamage.getValue()).floatValue()) {
            continue;
         }

         this.setRange(living, crystal154);
         return;
      }
   }

   @EventListener
   public void createCrystal25(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (client.player == null || client.world == null) {
         return;
      }

      if (client.player.isSpectator()) {
         return;
      }

      this.stackSlotHelper = new StackSlotHelper(Items.END_CRYSTAL, (SwapMode)this.swapAction.getValue()).findTargetSlot();
      this.pos = null;
      ArrayList arrayList = Lists.newArrayList(client.world.getEntities());
      this.damageDataAttackTarget = this.computeCrystal7(arrayList);
      if (!(Boolean)this.asynchronous.getValue()) {
         if ((Boolean)this.place.getValue() && this.isCrystal31() && AntiWeakness.INSTANCE.isEvent26()) {
            this.damageDataAttackTarget2 = this.createDistance11(this.createCrystal31(this.computeCrystal15()), arrayList);
         } else {
            this.damageDataAttackTarget2 = null;
         }
      }

      DamageDataAttackTarget damageDataAttackTarget3 = this.damageDataAttackTarget2;
      if (this.damageDataAttackTarget == null && damageDataAttackTarget3 != null && (!damageDataAttackTarget3.antiSurround() || (Boolean)this.resetCrystal.getValue())) {
         EndCrystalEntity endCrystalEntity = this.createCrystal30(damageDataAttackTarget3.blockPos().up());
         if (endCrystalEntity == null) {
            endCrystalEntity = this.createCrystal30(damageDataAttackTarget3.blockPos().up(2));
         }

         if (endCrystalEntity != null && !endCrystalEntity.getBlockPos().equals(damageDataAttackTarget3.blockPos().up())) {
            double crystal159 = this.createCrystal27(
               client.player, endCrystalEntity.getPos(), (Boolean)this.blockDestruction.getValue(), (Boolean)this.selfExtrapolate.getValue() ? (Integer)this.extrapolationTicks.getValue() : 0, false
            );
            if (!(Boolean)this.safety.getValue() || !this.isDamage11(crystal159)) {
               this.damageDataAttackTarget = new DamageDataAttackTarget(
                  endCrystalEntity, damageDataAttackTarget3.attackTarget(), damageDataAttackTarget3.damage(), crystal159, endCrystalEntity.getBlockPos().down(), false, null
               );
            }
         }
      }

      if ((Boolean)this.inhibit.getValue() && this.damageDataAttackTarget != null && this.crystal12.containsKey(Integer.valueOf(((EndCrystalEntity)this.damageDataAttackTarget.damageData()).getId()))) {
         float crystal160;
         if ((double)((Float)this.attackDelay.getValue()).floatValue() > 0.0) {
            float crystal161 = 50.0F / Math.max(1.0F, (float)((Integer)this.attackFactor.getValue()).intValue());
            crystal160 = ((Float)this.attackDelay.getValue()).floatValue() * crystal161;
         } else {
            crystal160 = ((Float)this.breakDelay.getValue()).floatValue();
         }

         this.stopwatchImpl.getTimestamp6(Float.valueOf(crystal160 + 100.0F));
         this.crystal12.remove(Integer.valueOf(((EndCrystalEntity)this.damageDataAttackTarget.damageData()).getId()));
      }

      float crystal162 = this.computeCrystal13();
      if ((Boolean)this.timeout.getValue()) {
         crystal162 = Math.max(((Float)this.minTimeout.getValue()).floatValue() * 50.0F, (float)this.computeCrystal14() + ((Float)this.breakTimeout.getValue()).floatValue() * 50.0F);
      }

      this.lastIsCrystal = this.damageDataAttackTarget != null && (double)((Float)this.attackDelay.getValue()).floatValue() <= 0.0 && this.stopwatchImpl.hasElapsed(Float.valueOf(crystal162));
      if (this.damageDataAttackTarget != null && ((AutoCrystalNonePlaceMode)this.rotate.getValue()).isConfig2()) {
         Vec3d crystal163 = this.createDistance10(((EndCrystalEntity)this.damageDataAttackTarget.damageData()).getBoundingBox());
         if (crystal163 == null) {
            crystal163 = ((EndCrystalEntity)this.damageDataAttackTarget.damageData()).getPos().add(0.0, 0.5, 0.0);
         }

         this.vec = crystal163;
      } else if (damageDataAttackTarget3 != null && ((AutoCrystalNonePlaceMode)this.rotate.getValue()).isConfig()) {
         Direction direction = PlacementUtils.computeDistance((BlockPos)damageDataAttackTarget3.damageData(), (double)((Float)this.placeRange.getValue()).floatValue());
         Vec3d crystal164 = this.getRange(damageDataAttackTarget3.blockPos(), direction);
         if (crystal164 == null) {
            crystal164 = damageDataAttackTarget3.blockPos().toCenterPos();
         }

         this.vec = crystal164;
      }

      if (this.isMineTarget5()) {
         return;
      }

      if (((AutoCrystalNonePlaceMode)this.rotate.getValue()).isCrystal15() && this.vec != null && (damageDataAttackTarget3 == null || this.isCrystal31())) {
         float[] crystal165 = RotationUtils.createMovement27(this.computeCrystal15(), this.vec);
         if (this.yawStep.getValue() == AutoCrystalFullSemiMode.otherCRYSTAL || this.yawStep.getValue() == AutoCrystalFullSemiMode.nextCRYSTAL && this.lastIsCrystal) {
            float crystal166 = Managers.movementTracker.computeEvent32();
            float crystal167 = crystal166 - crystal165[0];
            float crystal168 = Math.abs(crystal167);
            if (crystal168 > 180.0F) {
               crystal167 += crystal167 > 0.0F ? -360.0F : 360.0F;
            }

            int crystal169 = crystal167 > 0.0F ? -1 : 1;
            float crystal170 = (float)(crystal169 * ((Integer)this.yawStepLimit.getValue()).intValue());
            float crystal171;
            if (crystal168 <= (float)((Integer)this.yawStepLimit.getValue()).intValue()) {
               crystal171 = crystal165[0];
               this.firstIsCrystal = true;
               this.vec = null;
            } else {
               crystal171 = crystal166 + crystal170;
               this.firstIsCrystal = false;
            }

            crystal165[0] = crystal171;
         } else {
            this.firstIsCrystal = true;
            this.vec = null;
         }

         this.getMovement2(crystal165[0], crystal165[1]);
      }

      if ((this.isMovement() || !this.firstIsCrystal) && ((AutoCrystalNonePlaceMode)this.rotate.getValue()).isCrystal15()) {
         return;
      }

      Hand hand = this.createCrystal33();
      if (this.damageDataAttackTarget != null) {
         this.pos = this.damageDataAttackTarget.blockPos();
         this.crystal15 = this.damageDataAttackTarget.damage();
         this.crystal16 = this.damageDataAttackTarget.selfDamage();
         if (this.lastIsCrystal) {
            this.computeCrystal10((EndCrystalEntity)this.damageDataAttackTarget.damageData(), hand);
            this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
         }
      }

      boolean isCrystal52 = this.stopwatch2.hasElapsed((Number)this.placeDelay.getValue());
      if (damageDataAttackTarget3 == null || !isCrystal52) {
         return;
      }

      if (!this.isSurroundBlock10((BlockPos)damageDataAttackTarget3.damageData())) {
         if (damageDataAttackTarget3.support() == null) {
            return;
         }

         if (!this.stopwatch4.hasElapsed((Number)this.baseDelay.getValue())) {
            return;
         }

         damageDataAttackTarget3.support().computeSlot22((Boolean)this.baseRotate.getValue(), false, 3.0);
         this.stopwatch4.resetStopwatch(29432, 5265492, (byte)40);
      }

      this.pos = (BlockPos)damageDataAttackTarget3.damageData();
      this.crystal15 = damageDataAttackTarget3.damage();
      this.crystal16 = damageDataAttackTarget3.selfDamage();
      this.computeCrystal12((BlockPos)damageDataAttackTarget3.damageData(), hand);
      this.stopwatch2.resetStopwatch(29432, 5265492, (byte)40);
   }

   @EventListener
   public void onRun(RunEvent runEvent) {
      if (client.player != null) {
         Hand hand = this.createCrystal33();
         if (((Float)this.attackDelay.getValue()).floatValue() > 0.0) {
            float crystal172 = 50.0F / Math.max(1.0F, ((Integer)this.attackFactor.getValue()).intValue());
            if (this.damageDataAttackTarget != null && this.stopwatchImpl.hasElapsed((Float)this.attackDelay.getValue() * crystal172)) {
               this.computeCrystal10((EndCrystalEntity)this.damageDataAttackTarget.damageData(), hand);
               this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
            }
         }
      }
   }

   @EventListener(priority = Integer.MAX_VALUE)
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null) {
         Packet crystal173 = channelRead0Event.getPacket();
         if (crystal173 instanceof BundleS2CPacket) {
            Iterator event762 = ((BundleS2CPacket)crystal173).getPackets().iterator();

            while (event762.hasNext()) {
               Packet event763 = (Packet)event762.next();
               this.computeCrystal9(event763);
            }
         } else {
            this.computeCrystal9(channelRead0Event.getPacket());
         }
      }
   }

   private void computeCrystal9(Packet crystal174) {
      if (crystal174 instanceof ExplosionS2CPacket) {
         Iterator crystal175 = Lists.newArrayList(client.world.getEntities()).iterator();

         while (crystal175.hasNext()) {
            Entity crystal176 = (Entity)crystal175.next();
            if (crystal176 instanceof EndCrystalEntity) {
               Entity crystal177 = crystal176;
               double crystal178 = ((ExplosionS2CPacket)crystal174).getX();
               double crystal179 = ((ExplosionS2CPacket)crystal174).getZ();
               double crystal180 = ((ExplosionS2CPacket)crystal174).getY();
               double crystal181 = crystal178;
               if (crystal177.squaredDistanceTo(crystal181, crystal180, crystal179) < 144.0) {
                  MinecraftClient client2 = client;
                  final Entity crystal182 = crystal176;
                  Runnable runnable = new Runnable() {
                     @Override
                     public void run() {
                        AutoCrystal.to(crystal182);
                     }
                  };
                  client2.executeSync(runnable);
                  Map crystal183 = this.crystal14;
                  Integer integer = crystal176.getId();
                  crystal183.remove(integer);
                  Map crystal184 = this.crystal12;
                  Integer integer2 = crystal176.getId();
                  Long longValue2 = (Long)crystal184.remove(integer2);
                  if (longValue2 != null) {
                     Deque deque2 = this.deque;
                     Long longValue3 = System.currentTimeMillis() - longValue2;
                     deque2.add(longValue3);
                  }
               }
            }
         }
      }

      if (crystal174 instanceof PlaySoundS2CPacket
         && ((PlaySoundS2CPacket)crystal174).getSound().value() == SoundEvents.ENTITY_GENERIC_EXPLODE.value()
         && ((PlaySoundS2CPacket)crystal174).getCategory() == SoundCategory.BLOCKS) {
         Iterator crystal185 = Lists.newArrayList(client.world.getEntities()).iterator();

         while (crystal185.hasNext()) {
            Entity crystal186 = (Entity)crystal185.next();
            if (crystal186 instanceof EndCrystalEntity) {
               Entity crystal187 = crystal186;
               double crystal188 = ((PlaySoundS2CPacket)crystal174).getX();
               double crystal189 = ((PlaySoundS2CPacket)crystal174).getZ();
               double crystal190 = ((PlaySoundS2CPacket)crystal174).getY();
               double crystal191 = crystal188;
               if (crystal187.squaredDistanceTo(crystal191, crystal190, crystal189) < 144.0) {
                  MinecraftClient client3 = client;
                  final Entity crystal192 = crystal186;
                  Runnable runnable2 = new Runnable() {
                     @Override
                     public void run() {
                        AutoCrystal.createPacket68(crystal192);
                     }
                  };
                  client3.executeSync(runnable2);
                  Map crystal193 = this.crystal14;
                  Integer integer3 = crystal186.getId();
                  crystal193.remove(integer3);
                  Map crystal194 = this.crystal12;
                  Integer integer4 = crystal186.getId();
                  Long longValue4 = (Long)crystal194.remove(integer4);
                  if (longValue4 != null) {
                     Deque deque3 = this.deque;
                     Long longValue5 = System.currentTimeMillis() - longValue4;
                     deque3.add(longValue5);
                  }
               }
            }
         }
      }

      if (crystal174 instanceof EntitiesDestroyS2CPacket) {
         IntListIterator intListIterator = ((EntitiesDestroyS2CPacket)crystal174).getEntityIds().iterator();

         while (intListIterator.hasNext()) {
            int packet91 = (Integer)intListIterator.next();
            Map packet92 = this.crystal14;
            Integer integer5 = packet91;
            packet92.remove(integer5);
            packet92 = this.crystal12;
            Integer integer6 = packet91;
            Long longValue6 = (Long)packet92.remove(integer6);
            if (longValue6 != null) {
               Deque deque4 = this.deque;
               Long longValue7 = System.currentTimeMillis() - longValue6;
               deque4.add(longValue7);
            }
         }
      }
   }

   @EventListener
   public void onAddEntity_2(AddEntity_2Event addEntity2Event) {
      Entity crystal195 = addEntity2Event.getEntity();
      if (!(crystal195 instanceof EndCrystalEntity)) {
         return;
      }

      EndCrystalEntity endCrystalEntity = (EndCrystalEntity)crystal195;
      Vec3d vec = endCrystalEntity.getPos();
      BlockPos crystal196 = BlockPos.ofFloored(vec.add(0.0, -1.0, 0.0));
      Long crystal197 = (Long)this.crystal13.remove(crystal196);
      this.lastIsCrystal = crystal197 != null;
      if (this.lastIsCrystal) {
         this.unidentifiedHelper11.createTimestamp();
      }

      if (!this.stopwatchImpl.hasElapsed((Number)this.instantDelay.getValue())) {
         return;
      }

      if (!(Boolean)this.instant.getValue()) {
         return;
      }

      if (this.lastIsCrystal && this.createDamage3() != null) {
         Hand hand = this.createCrystal33();
         this.computeCrystal11(endCrystalEntity, hand);
         this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
         if (this.sequential.getValue() == AutoCrystalNormalStrictMode.NORMAL) {
            this.computeDamage7(hand);
         }

         return;
      }

      if (!(Boolean)this.instantCalc.getValue()) {
         return;
      }

      if (!this.isCrystal26(vec)) {
         return;
      }

      double crystal198 = this.createCrystal27(client.player, vec, (Boolean)this.blockDestruction.getValue(), (Boolean)this.selfExtrapolate.getValue() ? (Integer)this.extrapolationTicks.getValue() : 0, false);
      if (this.isDamage11(crystal198)) {
         return;
      }

      Iterator friend10 = client.world.getEntities().iterator();
      while (friend10.hasNext()) {
         Entity crystal199 = (Entity)friend10.next();
         if (crystal199 == null || !crystal199.isAlive() || crystal199 == client.player || !this.isPosition59(crystal199)) {
            continue;
         }

         if (Managers.friendManager.isColor23(crystal199.getName())) {
            continue;
         }

         if (crystal199 instanceof LivingEntity && (Boolean)this.ignoreNakeds.getValue() && WorldUtils.isEntity2((LivingEntity)crystal199)) {
            continue;
         }

         if (vec.squaredDistanceTo(crystal199.getPos()) > 144.0) {
            continue;
         }

         if (client.player.squaredDistanceTo(crystal199) > (double)((Float)this.enemyRange.getValue() * (Float)this.enemyRange.getValue())) {
            continue;
         }

         double crystal200 = this.createCrystal27(crystal199, vec, (Boolean)this.blockDestruction.getValue(), (Integer)this.extrapolationTicks.getValue(), (Boolean)this.assumeBestArmor.getValue());
         DamageDataAttackTarget damageDataAttackTarget3 = new DamageDataAttackTarget(endCrystalEntity, crystal199, crystal200, crystal198, endCrystalEntity.getBlockPos().down(), false, null);
         boolean isCrystal53;
         if (crystal200 > (double)((Float)this.instantDamage.getValue()).floatValue()) {
            isCrystal53 = true;
         } else if (this.damageDataAttackTarget != null && crystal200 >= this.damageDataAttackTarget.damage() && (Boolean)this.instantMax.getValue()) {
            isCrystal53 = true;
         } else {
            isCrystal53 = crystal199 instanceof LivingEntity && this.isTotem3(damageDataAttackTarget3, (LivingEntity)crystal199);
         }

         this.lastIsCrystal = isCrystal53;
         if (!this.lastIsCrystal) {
            continue;
         }

         Hand crystal201 = this.createCrystal33();
         this.computeCrystal11(endCrystalEntity, crystal201);
         this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
         if (this.sequential.getValue() == AutoCrystalNormalStrictMode.NORMAL) {
            this.computeDamage7(crystal201);
         }

         return;
      }
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (client.player != null) {
         if (sendImmediatelyEvent.getPacket() instanceof UpdateSelectedSlotC2SPacket) {
            this.stopwatch3.resetStopwatch(29432, 5265492, (byte)40);
         }
      }
   }

   public boolean isEvent35() {
      boolean isEvent205;
      if (this.damageDataAttackTarget != null) {
         isEvent205 = true;
      } else {
         isEvent205 = false;
      }

      return isEvent205;
   }

   public boolean isCrystal33() {
      boolean isCrystal54;
      if (this.damageDataAttackTarget2 != null && this.isCrystal31()) {
         isCrystal54 = true;
      } else {
         isCrystal54 = false;
      }

      return isCrystal54;
   }

   public void computeCrystal10(EndCrystalEntity endCrystalEntity, Hand hand) {
      if (!this.isMineTarget4(hand)) {
         if (AntiWeakness.INSTANCE.isEvent26()) {
            this.computeCrystal11(endCrystalEntity, hand);
            if (this.sequential.getValue() == AutoCrystalNormalStrictMode.STRICT) {
               this.computeDamage7(hand);
            }
         }
      }
   }

   private void computeCrystal11(EndCrystalEntity endCrystalEntity, Hand hand) {
      if (((AutoCrystalNonePlaceMode)this.rotate.getValue()).isPacket13()) {
         Vec3d crystal202;
         if (this.createDistance10(endCrystalEntity.getBoundingBox()) != null) {
            crystal202 = this.createDistance10(endCrystalEntity.getBoundingBox());
         } else {
            crystal202 = endCrystalEntity.getPos().add(0.0, 0.5, 0.0);
         }

         RotationUtils.getModule10(crystal202);
      }

      this.setCrystal2(endCrystalEntity.getId(), hand);
   }

   private void setCrystal2(int crystal203, Hand hand) {
      ItemStack stack = Managers.inventoryTracker.computeSlot12();
      if (!HitResultWorldHelper.getInstance().getSetting8() && stack.getItem() instanceof SwordItem && EnchantmentUtils.createItemStack2(stack, Enchantments.KNOCKBACK) > 0) {
         ClientPlayerEntity crystal204 = client.player;
         Vec3d crystal205 = client.player.getVelocity().multiply(0.6, 1.0, 0.6);
         crystal204.setVelocity(crystal205);
      }

      this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
      Hand crystal206;
      if (hand != null) {
         crystal206 = hand;
      } else {
         crystal206 = Hand.MAIN_HAND;
      }

      hand = crystal206;
      EndCrystalEntity endCrystalEntity = createCrystal14(client.world);
      endCrystalEntity.setId(crystal203);
      EndCrystalEntity endCrystalEntity2 = endCrystalEntity;
      boolean isCrystal55 = client.player.isSneaking();
      PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket = PlayerInteractEntityC2SPacket.attack((Entity)endCrystalEntity2, isCrystal55);
      Managers.serverManager.sendPacket('\uf560', playerInteractEntityC2SPacket);
      Sprint.isSetting75 = true;
      ((SwingMode)this.breakSwing.getValue()).swingHand(hand);
      Map crystal207 = this.crystal12;
      Integer crystal208 = crystal203;
      Long longValue2 = System.currentTimeMillis();
      Integer integer = crystal208;
      crystal207.put(integer, longValue2);
      Map crystal209 = this.crystal14;
      Integer integer2 = crystal203;
      Integer integer3 = (Integer)crystal209.get(integer2);
      if (integer3 != null) {
         Map timestamp20 = this.crystal14;
         crystal208 = crystal203;
         Integer integer4 = integer3 + 1;
         Integer integer5 = crystal208;
         timestamp20.replace(integer5, integer4);
      } else {
         Map timestamp21 = this.crystal14;
         crystal208 = crystal203;
         Integer integer6 = 1;
         Integer integer7 = crystal208;
         timestamp21.put(integer7, integer6);
      }

      Managers.antiCheatManager.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
      PlacementUtils.firstIsSurroundBlock = true;
   }

   private void computeDamage7(Hand hand) {
      DamageDataAttackTarget damageDataAttackTarget3 = this.damageDataAttackTarget2;
      if (damageDataAttackTarget3 != null) {
         if (damageDataAttackTarget3.support() == null) {
            int damage10;
            if (FastLatency.createEvent26().isEnabled()) {
               damage10 = (int)FastLatency.createEvent26().createEvent27();
            } else {
               damage10 = Managers.serverManager.computeFile();
            }

            if (!Managers.serverManager.isFlag54() || damage10 >= 50) {
               this.computeCrystal12(damageDataAttackTarget3.blockPos(), hand);
            }
         }
      }
   }

   private void computeCrystal12(BlockPos crystal210, Hand hand) {
      if (!this.isMovement() && this.firstIsCrystal || !((AutoCrystalNonePlaceMode)this.rotate.getValue()).isCrystal15()) {
         if (AntiWeakness.INSTANCE.isEvent26()) {
            this.getCrystal4(crystal210, hand);
         }
      }
   }

   public void getCrystal4(BlockPos crystal211, Hand hand) {
      if (!this.isMineTarget5()) {
         Direction direction = PlacementUtils.computeDistance(crystal211, ((Float)this.placeRange.getValue()).floatValue());
         if (direction != null) {
            Vec3d range6;
            if (this.getRange(crystal211, direction) != null) {
               range6 = this.getRange(crystal211, direction);
            } else {
               range6 = crystal211.toCenterPos();
            }

            BlockHitResult blockHitResult = createCrystal(range6, direction, crystal211);
            if (this.createCrystal33() != null) {
               this.createCrystal26(blockHitResult, hand);
               Map crystal212 = this.crystal13;
               Long longValue2 = System.currentTimeMillis();
               crystal212.put(crystal211, longValue2);
            } else if (this.isCrystal34((AutoCrystalNormalSilentMode)this.crystal18.getValue()) && hand != Hand.OFF_HAND && this.createCrystal33() == null
               || this.isCrystal25((SwapMode)this.swapAction.getValue())) {
               StackSlotHelper stackSlotHelper2 = this.stackSlotHelper;
               if (stackSlotHelper2 == null || !stackSlotHelper2.findTargetSlot().isSlotValid()) {
                  return;
               }

               int crystal213 = Managers.inventoryTracker.getSelectedSlot();
               stackSlotHelper2.swapToSlot(crystal213);
               if (this.crystal18.getValue() == AutoCrystalNormalSilentMode.NORMAL && this.swapAction.getValue() == SwapMode.Hotbar) {
                  PlayerInventory crystal214 = client.player.getInventory();
                  int crystal215 = stackSlotHelper2.getSlot5();
                  crystal214.selectedSlot = crystal215;
               }

               this.createCrystal26(blockHitResult, Hand.MAIN_HAND);
               Map crystal216 = this.crystal13;
               Long longValue3 = System.currentTimeMillis();
               crystal216.put(crystal211, longValue3);
               if (this.crystal18.getValue() == AutoCrystalNormalSilentMode.SILENT) {
                  stackSlotHelper2.swapToSlotWithMode(crystal213);
               }
            }
         }
      }
   }

   private void createCrystal26(BlockHitResult blockHitResult, Hand hand) {
      if (hand != null) {
         this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
         if (((AutoCrystalNonePlaceMode)this.rotate.getValue()).isPacket13()) {
            RotationUtils.getModule10(blockHitResult.getPos());
         }

         final BlockHitResult blockHitResult2 = blockHitResult;
         final Hand crystal217 = hand;
         Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
            public Packet predict(int blockHitResult) {
               return AutoCrystal.createCrystal35(crystal217, blockHitResult2, blockHitResult);
            }
         });
         ((SwingMode)this.placeSwing.getValue()).swingHand(hand);
      }
   }

   private double createCrystal27(Entity crystal218, Vec3d crystal219, boolean isCrystal56, int crystal220, boolean isCrystal57) {
      return Vec3dEntityUtils.getPosition17(crystal218, crystal219, isCrystal56, crystal220, isCrystal57);
   }

   private double createCrystal28(Entity crystal221, BlockPos crystal222, boolean isCrystal58, int crystal223, boolean isCrystal59) {
      return Vec3dEntityUtils.getPosition18(crystal221, this.getPosition16(crystal222), isCrystal58, crystal223, isCrystal59, crystal222);
   }

   private double createCrystal29(Entity crystal224, BlockPos crystal225, boolean isCrystal60, int crystal226, boolean isCrystal61) {
      return Vec3dEntityUtils.createDistance14(crystal224, this.getPosition16(crystal225), isCrystal60, new BlockPosHashSet(this, crystal225), crystal226, isCrystal61);
   }

   private boolean isCrystal34(AutoCrystalNormalSilentMode autoCrystalNormalSilentMode) {
      if (autoCrystalNormalSilentMode == AutoCrystalNormalSilentMode.firstCRYSTAL) {
         return false;
      }

      boolean isCrystal62;
      if (autoCrystalNormalSilentMode != AutoCrystalNormalSilentMode.SILENT && MainHand.createSetting112().isTotem2()) {
         isCrystal62 = false;
      } else {
         isCrystal62 = true;
      }

      return isCrystal62;
   }

   private boolean isCrystal25(SwapMode swapMode) {
      boolean isCrystal63;
      if (swapMode != SwapMode.Screen && swapMode != SwapMode.WIDGET) {
         isCrystal63 = false;
      } else {
         isCrystal63 = true;
      }

      return isCrystal63;
   }

   private DamageDataAttackTarget computeCrystal7(List list) {
      if (list.isEmpty()) {
         return null;
      }

      DamageDataAttackTarget damageDataAttackTarget3 = null;
      Iterator crystal227 = list.iterator();
      while (crystal227.hasNext()) {
         Entity crystal228 = (Entity)crystal227.next();
         if (!(crystal228 instanceof EndCrystalEntity)) {
            continue;
         }

         EndCrystalEntity endCrystalEntity = (EndCrystalEntity)crystal228;
         if (!crystal228.isAlive()) {
            continue;
         }

         Long crystal229 = (Long)this.crystal12.get(Integer.valueOf(crystal228.getId()));
         boolean isCrystal64 = crystal229 != null && crystal229.longValue() < (long)this.computeCrystal14();
         if (endCrystalEntity.age < (Integer)this.ticksExisted.getValue()) {
            continue;
         }

         if (isCrystal64 && (Boolean)this.inhibit.getValue()) {
            continue;
         }

         if (!this.isCrystal27(endCrystalEntity)) {
            continue;
         }

         double crystal230 = this.createCrystal27(client.player, crystal228.getPos(), (Boolean)this.blockDestruction.getValue(), (Boolean)this.selfExtrapolate.getValue() ? (Integer)this.extrapolationTicks.getValue() : 0, false);
         boolean isCrystal65 = this.isDamage11(crystal230);
         if (isCrystal65 && !(Boolean)this.safetyOverride.getValue()) {
            continue;
         }

         Iterator crystal231 = list.iterator();
         while (crystal231.hasNext()) {
            Entity friend11 = (Entity)crystal231.next();
            if (friend11 == null || !friend11.isAlive() || friend11 == client.player || !this.isPosition59(friend11)) {
               continue;
            }

            if (Managers.friendManager.isColor23(friend11.getName())) {
               continue;
            }

            if (friend11 instanceof LivingEntity && (Boolean)this.ignoreNakeds.getValue() && WorldUtils.isEntity2((LivingEntity)friend11)) {
               continue;
            }

            if (crystal228.squaredDistanceTo(friend11) > 144.0) {
               continue;
            }

            if (client.player.squaredDistanceTo(friend11) > (double)((Float)this.enemyRange.getValue() * (Float)this.enemyRange.getValue())) {
               continue;
            }

            if (friend11 instanceof PlayerEntity && this.isCrystal29((PlayerEntity)friend11, crystal228.getPos())) {
               continue;
            }

            double crystal232 = this.createCrystal27(friend11, crystal228.getPos(), (Boolean)this.blockDestruction.getValue(), (Integer)this.extrapolationTicks.getValue(), (Boolean)this.assumeBestArmor.getValue());
            if (friend11 instanceof LivingEntity) {
               boolean isCrystal66 = this.isCrystal30(isCrystal65, crystal232, (LivingEntity)friend11);
               if (this.isDamage9(crystal232, crystal230, isCrystal66) || isCrystal66) {
                  continue;
               }
            }

            DamageDataAttackTarget damageDataAttackTarget4 = new DamageDataAttackTarget(endCrystalEntity, friend11, crystal232, crystal230, endCrystalEntity.getBlockPos().down(), false, null);
            if (damageDataAttackTarget3 == null || crystal232 > damageDataAttackTarget3.damage()) {
               damageDataAttackTarget3 = damageDataAttackTarget4;
            }
         }
      }

      return damageDataAttackTarget3 != null && !this.isDamage10(damageDataAttackTarget3) ? damageDataAttackTarget3 : null;
   }

   private boolean isCrystal26(Vec3d crystal233) {
      Vec3d distance73 = this.createDistance9(crystal233);
      double distance74 = this.computeCrystal15().distanceTo(distance73);
      if (WorldUtils.isPacket9(distance73)) {
         boolean tempIsDistance;
         if (distance74 <= ((Float)this.breakRange.getValue()).floatValue()) {
            tempIsDistance = true;
         } else {
            tempIsDistance = false;
         }

         return tempIsDistance;
      } else {
         boolean isCrystal67;
         if (distance74 <= ((Float)this.breakWallRange.getValue()).floatValue()) {
            isCrystal67 = true;
         } else {
            isCrystal67 = false;
         }

         return isCrystal67;
      }
   }

   private boolean isCrystal27(EndCrystalEntity endCrystalEntity) {
      Vec3d crystal234 = this.createDistance10(endCrystalEntity.getBoundingBox());
      double crystal235 = this.computeCrystal15().distanceTo(crystal234);
      if (WorldUtils.isVector3(endCrystalEntity)) {
         boolean isCrystal68;
         if (crystal235 <= ((Float)this.breakRange.getValue()).floatValue()) {
            isCrystal68 = true;
         } else {
            isCrystal68 = false;
         }

         return isCrystal68;
      } else {
         boolean isCrystal69;
         if (crystal235 <= ((Float)this.breakWallRange.getValue()).floatValue()) {
            isCrystal69 = true;
         } else {
            isCrystal69 = false;
         }

         return isCrystal69;
      }
   }

   public Vec3d createDistance9(Vec3d distance75) {
      Box box = crystal10.offset(distance75);
      return BoxUtils.createVector22(this.computeCrystal15(), box);
   }

   public Vec3d createDistance10(Box box) {
      Vec3d distance76 = BoxUtils.createVector23(new Box(box.minX + 0.5, box.minY, box.minZ + 0.5, box.maxX - 0.5, box.minY, box.maxZ - 0.5));
      return this.computeCrystal15().distanceTo(distance76) <= ((Float)this.breakRange.getValue()).floatValue() ? distance76 : BoxUtils.createVector23(box);
   }

   private DamageDataAttackTarget createDistance11(List list, List distance77) {
      if (list.isEmpty() || distance77.isEmpty()) {
         return null;
      }

      ArrayList<DamageDataAttackTarget> arrayList = new ArrayList<>();
      DamageDataAttackTarget damageDataAttackTarget3 = null;
      Iterator distance78 = list.iterator();
      while (distance78.hasNext()) {
         BlockPos surroundBlock29 = (BlockPos)distance78.next();
         if (!this.isSurroundBlock11(surroundBlock29)) {
            continue;
         }

         boolean lastIsDamage = this.isSurroundBlock10(surroundBlock29);
         boolean isSurroundBlock18 = false;
         BlockPosBlockItemHelper blockPosBlockItemHelper = null;
         if (!lastIsDamage) {
            if (!(Boolean)this.support.getValue()) {
               continue;
            }

            if (!this.stopwatch4.hasElapsed((Number)this.baseDelay.getValue())) {
               continue;
            }

            blockPosBlockItemHelper = new BlockPosBlockItemHelper(surroundBlock29, Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.baseSwapAction.getValue());
            if (!blockPosBlockItemHelper.isSurroundBlock8((double)((Float)this.placeRange.getValue()).floatValue(), false)) {
               continue;
            }

            isSurroundBlock18 = true;
         }

         double surroundBlock30 = this.createCrystal28(client.player, surroundBlock29, (Boolean)this.blockDestruction.getValue(), (Boolean)this.selfExtrapolate.getValue() ? (Integer)this.extrapolationTicks.getValue() : 0, false);
         boolean isSurroundBlock19 = this.isDamage11(surroundBlock30);
         if (isSurroundBlock19 && !(Boolean)this.safetyOverride.getValue()) {
            continue;
         }

         Iterator friend12 = distance77.iterator();
         while (friend12.hasNext()) {
            Entity surroundBlock31 = (Entity)friend12.next();
            if (surroundBlock31 == null || !surroundBlock31.isAlive() || surroundBlock31 == client.player || !this.isPosition59(surroundBlock31)) {
               continue;
            }

            if (Managers.friendManager.isColor23(surroundBlock31.getName())) {
               continue;
            }

            if (surroundBlock31 instanceof LivingEntity && (Boolean)this.ignoreNakeds.getValue() && WorldUtils.isEntity2((LivingEntity)surroundBlock31)) {
               continue;
            }

            if (surroundBlock29.getSquaredDistance(surroundBlock31.getPos()) > 144.0) {
               continue;
            }

            if (client.player.squaredDistanceTo(surroundBlock31) > (double)((Float)this.enemyRange.getValue() * (Float)this.enemyRange.getValue())) {
               continue;
            }

            boolean isSurroundBlock20 = false;
            if ((Boolean)this.prePlacement.getValue() && surroundBlock31 instanceof PlayerEntity) {
               PlayerEntity surroundBlock32 = (PlayerEntity)surroundBlock31;
               if (!BlockUtils.isPosition24(surroundBlock32.getBlockPos()) && WorldUtils.isPosition18(surroundBlock32, surroundBlock29.up(), false, false) && this.createCrystal30(surroundBlock29.up()) == null) {
                  isSurroundBlock20 = true;
               }
            }

            if ((Boolean)this.antiSurround.getValue() && surroundBlock31 instanceof PlayerEntity) {
               PlayerEntity surroundBlock33 = (PlayerEntity)surroundBlock31;
               if (!BlockUtils.isPosition24(surroundBlock33.getBlockPos())) {
                  HashSet hashSet = new HashSet();
                  BlockPos surroundBlock34 = BlockPosBoxMultitask.createSetting74().computeSetting25();
                  if (BlockPosBoxMultitask.createSetting74().isEnabled() && surroundBlock34 != null) {
                     hashSet.add(surroundBlock34);
                  }

                  Iterator surroundBlock35 = hashSet.iterator();
                  while (surroundBlock35.hasNext()) {
                     BlockPos mineTarget29 = (BlockPos)surroundBlock35.next();
                     boolean oldIsMineTarget = WorldUtils.isPosition18(surroundBlock33, mineTarget29, true, true);
                     if (surroundBlock29.equals(mineTarget29) && oldIsMineTarget && (Boolean)this.cevBomber.getValue()) {
                        double mineTarget30 = Vec3dEntityUtils.createDistance14(surroundBlock33, this.getPosition16(mineTarget29), (Boolean)this.blockDestruction.getValue(), Set.of(mineTarget29), (Integer)this.extrapolationTicks.getValue(), (Boolean)this.assumeBestArmor.getValue());
                        if (!(mineTarget30 < (double)((Float)this.cevDamage.getValue()).floatValue())
                           && this.createCrystal30(mineTarget29.up()) == null
                           && !((double)BlockPosBoxMultitask.createSetting74().blockPosPlayerHelper2.module177 < (Double)this.miningProgress.getValue() / 100.0)) {
                           this.setRange(surroundBlock33, mineTarget29);
                           break;
                        }
                     }

                     if (!WorldUtils.isPosition18(surroundBlock33, mineTarget29, false, false)) {
                        continue;
                     }

                     Direction[] directions = BoxUtils.position8;
                     for (int index91 = 0; index91 < directions.length; index91++) {
                        BlockPos mineTarget31 = mineTarget29.offset(directions[index91]);
                        if (surroundBlock29.equals(mineTarget31.down())
                           && !((double)BlockPosBoxMultitask.createSetting74().blockPosPlayerHelper2.module177 < (Double)this.miningProgress.getValue() / 100.0)
                           && this.createCrystal30(surroundBlock29.up()) == null) {
                           isSurroundBlock20 = true;
                           break;
                        }

                        BlockPos mineTarget32 = mineTarget29.down();
                        Direction[] directions2 = BoxUtils.position9;
                        for (int index92 = 0; index92 < directions2.length; index92++) {
                           BlockPos mineTarget33 = mineTarget32.offset(directions2[index92]);
                           if (surroundBlock29.equals(mineTarget33.down())
                              && !((double)BlockPosBoxMultitask.createSetting74().blockPosPlayerHelper2.module177 < (Double)this.miningProgress.getValue() / 100.0)
                              && this.createCrystal30(surroundBlock29.up()) == null) {
                              isSurroundBlock20 = true;
                              break;
                           }
                        }
                     }
                  }
               }
            }

            if (surroundBlock31 instanceof PlayerEntity && this.isCrystal29((PlayerEntity)surroundBlock31, surroundBlock29.up().toBottomCenterPos())) {
               continue;
            }

            double damage11 = this.createCrystal28(surroundBlock31, surroundBlock29, (Boolean)this.blockDestruction.getValue(), (Integer)this.extrapolationTicks.getValue(), (Boolean)this.assumeBestArmor.getValue());
            if (surroundBlock31 instanceof LivingEntity) {
               boolean firstIsDamage = this.isCrystal30(isSurroundBlock19, damage11, (LivingEntity)surroundBlock31);
               if (firstIsDamage || !isSurroundBlock20 && this.isDamage9(damage11, surroundBlock30, firstIsDamage)) {
                  continue;
               }
            }

            if (!isSurroundBlock18) {
               DamageDataAttackTarget damageDataAttackTarget4 = new DamageDataAttackTarget(surroundBlock29, surroundBlock31, damage11, surroundBlock30, surroundBlock29, isSurroundBlock20, null);
               arrayList.add(damageDataAttackTarget4);
               if (damageDataAttackTarget3 == null
                  || damage11 > damageDataAttackTarget3.damage()
                  || damageDataAttackTarget3.support() != null && damage11 > (double)((Float)this.maxOverride.getValue()).floatValue()) {
                  damageDataAttackTarget3 = damageDataAttackTarget4;
               }
            } else if (damageDataAttackTarget3 == null || damage11 > damageDataAttackTarget3.damage()) {
               damageDataAttackTarget3 = new DamageDataAttackTarget(surroundBlock29, surroundBlock31, damage11, surroundBlock30, surroundBlock29, isSurroundBlock20, blockPosBlockItemHelper);
            }
         }
      }

      if (damageDataAttackTarget3 != null && !this.isDamage10(damageDataAttackTarget3)) {
         return damageDataAttackTarget3;
      }

      if (!(Boolean)this.antiSurround.getValue()) {
         return null;
      }

      Optional<DamageDataAttackTarget> optional = arrayList.stream().filter(DamageDataAttackTarget::antiSurround).min(Comparator.comparingDouble(AutoCrystal::createCrystal34));
      return optional.orElse(null);
   }

   private boolean isCrystal28(BlockPos crystal236) {
      if (!this.isCrystal26(crystal236.up().toBottomCenterPos())) {
         return false;
      }

      Direction direction = PlacementUtils.computeDistance(crystal236, ((Float)this.placeRange.getValue()).floatValue());
      if (direction == null) {
         return false;
      }

      Vec3d distance79 = PlacementUtils.computePosition4(crystal236, direction);
      double distance80 = this.computeCrystal15().distanceTo(distance79);
      if (WorldUtils.isPacket9(distance79)) {
         boolean newIsDistance;
         if (distance80 <= ((Float)this.placeRange.getValue()).floatValue()) {
            newIsDistance = true;
         } else {
            newIsDistance = false;
         }

         return newIsDistance;
      } else {
         boolean prevIsRange;
         if (distance80 <= ((Float)this.placeWallRange.getValue()).floatValue()) {
            prevIsRange = true;
         } else {
            prevIsRange = false;
         }

         return prevIsRange;
      }
   }

   private Vec3d getRange(BlockPos range7, Direction direction) {
      return direction == null ? null : PlacementUtils.computePosition4(range7, direction);
   }

   private boolean isDamage9(double damage12, double damage13, boolean tempIsDamage) {
      if (!tempIsDamage && (Boolean)this.safetyOverride.getValue()) {
         return false;
      }

      boolean isCrystal70;
      if (damage12 / damage13 < ((Float)this.damageRatio.getValue()).floatValue()) {
         isCrystal70 = true;
      } else {
         isCrystal70 = false;
      }

      return isCrystal70;
   }

   private boolean isCrystal29(PlayerEntity crystal237, Vec3d crystal238) {
      if (this.shieldMode.getValue() == AutoCrystalNoneBypassMode.prevCRYSTAL) {
         return false;
      }

      DamageSource damageSource = client.world.getDamageSources().badRespawnPoint(crystal238);
      return crystal237.blockedByShield(damageSource);
   }

   private boolean isCrystal30(boolean isCrystal71, double crystal239, LivingEntity living) {
      if ((Boolean)this.forcePlace.getValue() && !(BoxEntityUtils.findDamage(living) > (Float)this.minHealth.getValue()) && !PistonCrystal.z().isEnabled()) {
         if ((Boolean)this.armorBreaker.getValue()) {
            Iterator crystal240 = living.getArmorItems().iterator();

            while (crystal240.hasNext()) {
               ItemStack stack = (ItemStack)crystal240.next();
               int crystal241 = stack.getDamage();
               int crystal242 = stack.getMaxDamage();
               if ((float)(crystal242 - crystal241) / crystal242 * 100.0F > (Float)this.armorScale.getValue()) {
                  return false;
               }
            }
         }

         boolean newIsDamage;
         if ((Boolean)this.safetyOverride.getValue() && isCrystal71 && crystal239 < BoxEntityUtils.findDamage(living) + 0.5) {
            newIsDamage = true;
         } else {
            newIsDamage = false;
         }

         return newIsDamage;
      } else {
         return false;
      }
   }

   private boolean isDamage10(DamageDataAttackTarget damageDataAttackTarget3) {
      double damage14 = ((Float)this.minDamage.getValue()).floatValue();
      Entity damage15 = damageDataAttackTarget3.attackTarget();
      if (damage15 instanceof LivingEntity) {
         damage14 = this.computeCrystal8((LivingEntity)damage15);
         if (this.isTotem3(damageDataAttackTarget3, (LivingEntity)damage15)) {
            damage14 = 1.5;
         }
      }

      boolean isCrystal72;
      if (damageDataAttackTarget3.damage() < damage14) {
         isCrystal72 = true;
      } else {
         isCrystal72 = false;
      }

      return isCrystal72;
   }

   private double computeCrystal8(LivingEntity living) {
      if ((Boolean)this.forcePlace.getValue() && BoxEntityUtils.findDamage(living) <= (Float)this.minHealth.getValue() && !PistonCrystal.z().isEnabled()) {
         return ((Float)this.forceDamage.getValue()).floatValue();
      }

      if ((Boolean)this.armorBreaker.getValue()) {
         Iterator crystal243 = living.getArmorItems().iterator();

         while (crystal243.hasNext()) {
            ItemStack stack = (ItemStack)crystal243.next();
            int crystal244 = stack.getDamage();
            int crystal245 = stack.getMaxDamage();
            if ((float)(crystal245 - crystal244) / crystal245 * 100.0F < (Float)this.armorScale.getValue()) {
               return 1.5;
            }
         }
      }

      return ((Float)this.minDamage.getValue()).floatValue();
   }

   private boolean isDamage11(double damage16) {
      if (!client.player.isCreative()) {
         float damage17 = client.player.getHealth() + client.player.getAbsorptionAmount();
         if ((Boolean)this.safety.getValue() && damage16 >= damage17 - 0.5F) {
            return true;
         }

         boolean oldIsDamage;
         if (damage16 > ((Float)this.maxLocalDamage.getValue()).floatValue()) {
            oldIsDamage = true;
         } else {
            oldIsDamage = false;
         }

         return oldIsDamage;
      } else {
         return false;
      }
   }

   private boolean isPacket25(double packet93, LivingEntity living) {
      if (living instanceof PlayerEntity) {
         float packet94 = BoxEntityUtils.findDamage((PlayerEntity)living);
         if (packet94 <= 2.0F && packet94 - packet93 < 0.5) {
            long packet95 = Managers.entityEntityStatusS2CPacketManager.createEvent38((PlayerEntity)living);
            if (packet95 != -1L) {
               boolean isPacket37;
               if (System.currentTimeMillis() - packet95 <= 500L) {
                  isPacket37 = true;
               } else {
                  isPacket37 = false;
               }

               return isPacket37;
            }
         }
      }

      return false;
   }

   private boolean isTotem3(DamageDataAttackTarget damageDataAttackTarget3, LivingEntity living) {
      return this.isTotem4(damageDataAttackTarget3.damage(), living);
   }

   private boolean isTotem4(double totem15, LivingEntity living) {
      if ((Boolean)this.lethalDamageTick.getValue() && this.stopwatchImpl.hasElapsed(500)) {
         return true;
      }

      if ((Boolean)this.lethalTotem.getValue() && this.isPacket25(totem15, living)) {
         return true;
      }

      float totem16 = living.getHealth() + living.getAbsorptionAmount();
      if (totem15 * (1.0F + (Float)this.lethalMultiplier.getValue()) >= totem16 + 0.5F) {
         return true;
      }

      if ((Boolean)this.shulkers.getValue() && living instanceof PlayerEntity) {
         Iterator totem17 = this.createCrystal32(3.0, living.getPos()).iterator();

         while (totem17.hasNext()) {
            BlockPos slot282 = (BlockPos)totem17.next();
            if (client.world.getBlockState(slot282).getBlock() instanceof ShulkerBoxBlock) {
               return true;
            }
         }
      }

      return false;
   }

   private boolean isMineTarget4(Hand hand) {
      if (!this.stopwatch3.hasElapsed((Float)this.swapPenalty.getValue() * 25.0F)) {
         return true;
      } else {
         return hand == Hand.MAIN_HAND ? this.isMineTarget5() : false;
      }
   }

   private boolean isMineTarget5() {
      boolean isCrystal73;
      if (((Boolean)this.whileUsing.getValue() || !this.isDistance6()) && ((Boolean)this.whileMining.getValue() || !client.interactionManager.isBreakingBlock()) && !Blink.isSetting41()) {
         isCrystal73 = false;
      } else {
         isCrystal73 = true;
      }

      return isCrystal73;
   }

   public boolean isCrystal31() {
      if (!this.isMineTarget5() && this.isCrystal34((AutoCrystalNormalSilentMode)this.crystal18.getValue()) && this.stackSlotHelper != null && this.stackSlotHelper.isSlotValid()) {
         return true;
      }

      boolean isCrystal74;
      if (this.createCrystal33() != null) {
         isCrystal74 = true;
      } else {
         isCrystal74 = false;
      }

      return isCrystal74;
   }

   private Vec3d getPosition16(BlockPos position124) {
      return position124.up().toBottomCenterPos();
   }

   private boolean isPosition59(Entity position125) {
      boolean isPosition75;
      if ((!(position125 instanceof PlayerEntity) || !(Boolean)this.players.getValue())
         && (!BoxEntityUtils.isDamage8(position125) || !(Boolean)this.monsters.getValue())
         && (!BoxEntityUtils.isTarget7(position125) || !(Boolean)this.neutrals.getValue())
         && (!BoxEntityUtils.isEntity18(position125) || !(Boolean)this.animals.getValue())) {
         isPosition75 = false;
      } else {
         isPosition75 = true;
      }

      return isPosition75;
   }

   public boolean isSurroundBlock10(BlockPos surroundBlock36) {
      BlockState state = client.world.getBlockState(surroundBlock36);
      BlockState surroundBlock37 = state;
      Block block2 = Blocks.OBSIDIAN;
      if (!surroundBlock37.isOf(block2)) {
         surroundBlock37 = state;
         Block block3 = Blocks.BEDROCK;
         if (!surroundBlock37.isOf(block3)) {
            return false;
         }
      }

      return true;
   }

   public boolean isSurroundBlock11(BlockPos surroundBlock38) {
      boolean isSurroundBlock21;
      if (this.isCrystal32(surroundBlock38) && this.isCrystal28(surroundBlock38)) {
         isSurroundBlock21 = true;
      } else {
         isSurroundBlock21 = false;
      }

      return isSurroundBlock21;
   }

   public boolean isCrystal32(BlockPos crystal246) {
      BlockPos crystal247 = crystal246.up();
      BlockState state = client.world.getBlockState(crystal247);
      if (this.placements.getValue() == AutoCrystalNativeProtocolMode.PROTOCOL) {
         ClientWorld crystal248 = client.world;
         BlockPos crystal249 = crystal247.up();
         if (!crystal248.isAir(crystal249)) {
            return false;
         }
      }

      EndCrystalEntity endCrystalEntity = this.createCrystal30(crystal247);
      if (!client.world.isAir(crystal247)) {
         BlockState state2 = state;
         Block block2 = Blocks.FIRE;
         if (!state2.isOf(block2)) {
            return false;
         }

         state2 = state;
         Block block3 = Blocks.FIRE;
         if (state2.isOf(block3) && endCrystalEntity == null || endCrystalEntity != null && !endCrystalEntity.getBlockPos().equals(crystal247)) {
            return false;
         }
      }

      boolean isCrystal75;
      if (this.isCrystal35(crystal246.up()) && this.isCrystal35(crystal246.up(2))) {
         isCrystal75 = true;
      } else {
         isCrystal75 = false;
      }

      return isCrystal75;
   }

   private boolean isCrystal35(BlockPos crystal250) {
      Box box = new Box(crystal250);
      List list = client.world.getOtherEntities((Entity)null, box);
      Iterator crystal251 = list.iterator();

      while (crystal251.hasNext()) {
         Entity crystal252 = (Entity)crystal251.next();
         if (crystal252.isAlive() && (!(crystal252 instanceof ItemEntity) || !(Boolean)this.ignoreItem.getValue() || crystal252.age > 10)) {
            if (!(crystal252 instanceof EndCrystalEntity)) {
               return false;
            }

            EndCrystalEntity endCrystalEntity = (EndCrystalEntity)crystal252;
            Integer integer = (Integer)this.crystal14.get(endCrystalEntity.getId());
            boolean isCrystal76 = (Boolean)this.blockDestruction.getValue();
            int crystal253 = (Boolean)this.selfExtrapolate.getValue() ? (Integer)this.extrapolationTicks.getValue() : 0;
            double crystal254 = this.createCrystal27(client.player, endCrystalEntity.getPos(), isCrystal76, crystal253, false);
            if ((Boolean)this.safety.getValue() && this.isDamage11(crystal254)) {
               return false;
            }

            if (!this.isCrystal27(endCrystalEntity)) {
               return false;
            }

            if (integer != null && (float)integer.intValue() > (Float)this.attackLimit.getValue() * 10.0F) {
               return false;
            }
         }
      }

      return true;
   }

   private EndCrystalEntity createCrystal30(BlockPos crystal255) {
      ClientWorld crystal256 = client.world;
      Box box = new Box(crystal255);
      Stream stream2 = crystal256.getOtherEntities((Entity)null, box).stream();
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object crystal257) {
            return AutoCrystal.isCrystal36((Entity)crystal257);
         }
      };
      Stream stream3 = stream2.filter(predicate);
      Comparator comparator = Comparator.comparingDouble(new ToDoubleFunction() {
         @Override
         public double applyAsDouble(Object crystal258) {
            return AutoCrystal.computeCrystal16((Entity)crystal258);
         }
      });
      return (EndCrystalEntity)stream3.min(comparator).orElse(null);
   }

   private List createCrystal31(Vec3d crystal259) {
      double crystal260 = Math.ceil((Float)this.placeRange.getValue() + 1.0F);
      return this.createCrystal32(crystal260, crystal259);
   }

   private List createCrystal32(double crystal261, Vec3d crystal262) {
      ArrayList arrayList = new ArrayList();

      for (double range8 = -crystal261; range8 <= crystal261; range8++) {
         for (double range9 = -crystal261; range9 <= crystal261; range9++) {
            for (double range10 = -crystal261; range10 <= crystal261; range10++) {
               BlockPos slot283 = new BlockPos(new Vec3i((int)(crystal262.getX() + range8), (int)(crystal262.getY() + range9), (int)(crystal262.getZ() + range10)));
               arrayList.add(slot283);
            }
         }
      }

      return arrayList;
   }

   private Hand createCrystal33() {
      ItemStack stack = client.player.getOffHandStack();
      ItemStack crystal263 = Managers.inventoryTracker.computeSlot12();
      if (stack.getItem() instanceof EndCrystalItem) {
         return Hand.OFF_HAND;
      } else {
         return crystal263.getItem() instanceof EndCrystalItem ? Hand.MAIN_HAND : null;
      }
   }

   public float computeCrystal13() {
      return (Float)this.breakDelay.getValue();
   }

   public int computeCrystal14() {
      if (this.deque.isEmpty()) {
         return 0;
      }

      float nextDelay = 0.0F;
      ArrayList arrayList = Lists.newArrayList(this.deque);
      if (!arrayList.isEmpty()) {
         Iterator index93 = arrayList.iterator();

         while (index93.hasNext()) {
            float position126 = (float)((Long)index93.next()).longValue();
            nextDelay += position126;
         }

         nextDelay /= arrayList.size();
      }

      return (int)nextDelay;
   }

   public void setRange(LivingEntity living, BlockPos range11) {
      if (living != null && !living.isDead() && this.isCrystal28(range11) && this.isSurroundBlock10(range11)) {
         Vec3d vec = this.getPosition16(range11);
         boolean currentIsRange = (Boolean)this.blockDestruction.getValue();
         Set set = Set.of(range11);
         int yaw32 = (Boolean)this.selfExtrapolate.getValue() ? (Integer)this.extrapolationTicks.getValue() : 0;
         double yaw33 = Vec3dEntityUtils.createDistance14(client.player, vec, currentIsRange, set, yaw32, false);
         if (!this.isDamage11(yaw33)) {
            Hand hand = this.createCrystal33();
            Direction direction = PlacementUtils.computeDistance(range11, ((Float)this.placeRange.getValue()).floatValue());
            Vec3d yaw34 = this.getRange(range11, direction);
            if (yaw34 == null) {
               yaw34 = range11.toCenterPos();
            }

            RotationUtils.getModule10(yaw34);
            this.getCrystal4(range11, hand);
            this.map.put(range11, createCrystal2((float)((Integer)this.fadeTime.getValue()).intValue()));
            this.pos = range11;
         }
      }
   }

   private Vec3d computeCrystal15() {
      return client.player.getEyePos();
   }

   static double computeCrystal16(Entity crystal264) {
      return client.player.distanceTo(crystal264);
   }

   static boolean isCrystal36(Entity crystal265) {
      return crystal265 instanceof EndCrystalEntity;
   }

   static double createCrystal34(DamageDataAttackTarget damageDataAttackTarget3) {
      ClientPlayerEntity crystal266 = client.player;
      Vec3d crystal267 = damageDataAttackTarget3.blockPos().toCenterPos();
      return crystal266.squaredDistanceTo(crystal267);
   }

   static Packet createCrystal35(Hand hand, BlockHitResult blockHitResult, int crystal268) {
      return new PlayerInteractBlockC2SPacket(hand, blockHitResult, crystal268);
   }

   static void createPacket68(Entity packet96) {
      ClientWorld packet97 = client.world;
      int packet98 = packet96.getId();
      RemovalReason removalReason = RemovalReason.DISCARDED;
      int packet99 = packet98;
      packet97.removeEntity(packet99, removalReason);
   }

   static void to(Entity damage18) {
      ClientWorld damage19 = client.world;
      int damage20 = damage18.getId();
      RemovalReason removalReason = RemovalReason.DISCARDED;
      int damage21 = damage20;
      damage19.removeEntity(damage21, removalReason);
   }

   private void computeCrystal17() {
      ArrayList arrayList = Lists.newArrayList(client.world.getEntities());
      if ((Boolean)this.place.getValue() && this.isCrystal31() && AntiWeakness.INSTANCE.isEvent26()) {
         this.damageDataAttackTarget2 = this.createDistance11(this.createCrystal31(this.computeCrystal15()), arrayList);
      } else {
         this.damageDataAttackTarget2 = null;
      }
   }

   private Boolean isCpsVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2();
   }

   private Boolean isSuffixVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2();
   }

   private Boolean isBreakMsVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2();
   }

   private Boolean isDamageVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2();
   }

   private Boolean isTargetNameVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2();
   }

   private Boolean isSelfDamageVisible() {
      boolean isCrystal77;
      if (((SliderFadeMode)this.render.getValue()).isFlag24() && (Boolean)this.renderDamage.getValue() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2()) {
         isCrystal77 = true;
      } else {
         isCrystal77 = false;
      }

      return isCrystal77;
   }

   private Boolean isTargetDamageVisible() {
      boolean isCrystal78;
      if (((SliderFadeMode)this.render.getValue()).isFlag24() && (Boolean)this.renderDamage.getValue() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2()) {
         isCrystal78 = true;
      } else {
         isCrystal78 = false;
      }

      return isCrystal78;
   }

   private Boolean isRenderDamageVisible() {
      boolean isCrystal79;
      if (((SliderFadeMode)this.render.getValue()).isFlag24() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2()) {
         isCrystal79 = true;
      } else {
         isCrystal79 = false;
      }

      return isCrystal79;
   }

   private Boolean isFadeTimeVisible() {
      boolean isCrystal80;
      if (((SliderFadeMode)this.render.getValue()).isFlag26() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2()) {
         isCrystal80 = true;
      } else {
         isCrystal80 = false;
      }

      return isCrystal80;
   }

   private Boolean isFadeSpeedVisible() {
      boolean isCrystal81;
      if (((SliderFadeMode)this.render.getValue()).isFlag25() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2()) {
         isCrystal81 = true;
      } else {
         isCrystal81 = false;
      }

      return isCrystal81;
   }

   private Boolean isStartFadeVisible() {
      boolean isCrystal82;
      if (((SliderFadeMode)this.render.getValue()).isFlag25() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2()) {
         isCrystal82 = true;
      } else {
         isCrystal82 = false;
      }

      return isCrystal82;
   }

   private Boolean isSliderSpeedVisible() {
      boolean isCrystal83;
      if (((SliderFadeMode)this.render.getValue()).isFlag25() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2()) {
         isCrystal83 = true;
      } else {
         isCrystal83 = false;
      }

      return isCrystal83;
   }

   private Boolean isShrinkVisible() {
      boolean isCrystal84;
      if (((SliderFadeMode)this.render.getValue()).isFlag25() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2()) {
         isCrystal84 = true;
      } else {
         isCrystal84 = false;
      }

      return isCrystal84;
   }

   private Boolean isWidthVisible() {
      boolean isCrystal85;
      if (((SliderFadeMode)this.render.getValue()).isFlag24() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2()) {
         isCrystal85 = true;
      } else {
         isCrystal85 = false;
      }

      return isCrystal85;
   }

   private Boolean isSideVisible() {
      boolean isCrystal86;
      if (((SliderFadeMode)this.render.getValue()).isFlag24() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2()) {
         isCrystal86 = true;
      } else {
         isCrystal86 = false;
      }

      return isCrystal86;
   }

   private Boolean isLineVisible() {
      boolean isCrystal87;
      if (((SliderFadeMode)this.render.getValue()).isFlag24() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2()) {
         isCrystal87 = true;
      } else {
         isCrystal87 = false;
      }

      return isCrystal87;
   }

   private Boolean isBoxModeVisible() {
      boolean isCrystal88;
      if (((SliderFadeMode)this.render.getValue()).isFlag24() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2()) {
         isCrystal88 = true;
      } else {
         isCrystal88 = false;
      }

      return isCrystal88;
   }

   private Boolean isRenderVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal2();
   }

   private Boolean isBaseSwapActionVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag6();
   }

   private Boolean isMaxOverrideVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag6();
   }

   private Boolean isBaseDelayVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag6();
   }

   private Boolean isAirPlaceVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag6();
   }

   private Boolean isBaseRotateVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag6();
   }

   private Boolean isSupportVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag6();
   }

   private Boolean isShulkersVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isAnimalsVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isNeutralsVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isMonstersVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isPlayersVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isExtrapolationTicksVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isSelfExtrapolateVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isBlockDestructionVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isSafetyOverrideVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isSafetyVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isLethalDamageTickVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isLethalTotemVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isLethalMultiplierVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isAssumeBestArmorVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isIgnoreItemVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isInstantMaxVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isInstantDamageVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isInstantCalcVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isDamageRatioVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isMaxLocalDamageVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isMinDamageVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isIgnoreNakedsVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isEnemyRangeVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isAsynchronousVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag5();
   }

   private Boolean isArmorScaleVisible() {
      boolean isCrystal89;
      if ((Boolean)this.armorBreaker.getValue() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag4()) {
         isCrystal89 = true;
      } else {
         isCrystal89 = false;
      }

      return isCrystal89;
   }

   private Boolean isArmorBreakerVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag4();
   }

   private Boolean isResetCrystalVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag4();
   }

   private Boolean isMiningProgressVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag4();
   }

   private Boolean isCevDamageVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag4();
   }

   private Boolean isCevBomberVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag4();
   }

   private Boolean isPrePlacementVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag4();
   }

   private Boolean isAntiSurroundVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag4();
   }

   private Boolean isSurroundFuckerVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag4();
   }

   private Boolean isShieldModeVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag4();
   }

   private Boolean isSwapPenaltyVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag4();
   }

   private Boolean isWhileMiningVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag4();
   }

   private Boolean isWhileUsingVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag4();
   }

   private Boolean isYawStepLimitVisible() {
      boolean isCrystal90;
      if ((((AutoCrystalNonePlaceMode)this.rotate.getValue()).isCrystal15() || this.rotate.getValue() == AutoCrystalNonePlaceMode.lastCRYSTAL)
         && this.yawStep.getValue() != AutoCrystalFullSemiMode.targetCRYSTAL
         && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag3()) {
         isCrystal90 = true;
      } else {
         isCrystal90 = false;
      }

      return isCrystal90;
   }

   private Boolean isYawStepVisible() {
      boolean isCrystal91;
      if ((((AutoCrystalNonePlaceMode)this.rotate.getValue()).isCrystal15() || this.rotate.getValue() == AutoCrystalNonePlaceMode.lastCRYSTAL)
         && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag3()) {
         isCrystal91 = true;
      } else {
         isCrystal91 = false;
      }

      return isCrystal91;
   }

   private Boolean isRotateVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag3();
   }

   private Boolean isBreakSwingVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2();
   }

   private Boolean isBreakWallRangeVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2();
   }

   private Boolean isBreakRangeVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2();
   }

   private Boolean isTicksExistedVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2();
   }

   private Boolean isMinTimeoutVisible() {
      boolean isCrystal92;
      if ((Boolean)this.timeout.getValue() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2()) {
         isCrystal92 = true;
      } else {
         isCrystal92 = false;
      }

      return isCrystal92;
   }

   private Boolean isBreakTimeoutVisible() {
      boolean isCrystal93;
      if ((Boolean)this.timeout.getValue() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2()) {
         isCrystal93 = true;
      } else {
         isCrystal93 = false;
      }

      return isCrystal93;
   }

   private Boolean isTimeoutVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2();
   }

   private Boolean isAttackLimitVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2();
   }

   private Boolean isAttackFactorVisible() {
      boolean isCrystal94;
      if (((Float)this.attackDelay.getValue()).floatValue() > 0.0 && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2()) {
         isCrystal94 = true;
      } else {
         isCrystal94 = false;
      }

      return isCrystal94;
   }

   private Boolean isAttackDelayVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2();
   }

   private Boolean isBreakDelayVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2();
   }

   private Boolean isInhibitVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2();
   }

   private Boolean isInstantDelayVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2();
   }

   private Boolean isInstantVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isFlag2();
   }

   private Boolean isPlaceSwingVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal();
   }

   private Boolean isForceDamageVisible() {
      boolean isCrystal95;
      if ((Boolean)this.forcePlace.getValue() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal()) {
         isCrystal95 = true;
      } else {
         isCrystal95 = false;
      }

      return isCrystal95;
   }

   private Boolean isMinHealthVisible() {
      boolean isCrystal96;
      if ((Boolean)this.forcePlace.getValue() && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal()) {
         isCrystal96 = true;
      } else {
         isCrystal96 = false;
      }

      return isCrystal96;
   }

   private Boolean isForcePlaceVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal();
   }

   private Boolean isSequentialVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal();
   }

   private Boolean isPlacementsVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal();
   }

   private Boolean isSwapActionVisible() {
      boolean isCrystal97;
      if (this.crystal18.getValue() != AutoCrystalNormalSilentMode.firstCRYSTAL && ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal()) {
         isCrystal97 = true;
      } else {
         isCrystal97 = false;
      }

      return isCrystal97;
   }

   private Boolean isSwapVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal();
   }

   private Boolean isPlaceWallRangeVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal();
   }

   private Boolean isPlaceRangeVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal();
   }

   private Boolean isPlaceDelayVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal();
   }

   private Boolean isPlaceVisible() {
      return ((AutoCrystalPlaceBreakMode)this.crystal17.getValue()).isCrystal();
   }

   private static BlockHitResult createCrystal(Vec3d crystal269, Direction direction, BlockPos crystal270) {
      return new BlockHitResult(crystal269, direction, crystal270, false);
   }

   private static Color createCrystal19(int crystal271) {
      return new Color(255, 255, 255, crystal271);
   }

   private static EasingAnimation createCrystal2(float crystal272) {
      return new EasingAnimation(true, crystal272);
   }

   private static EndCrystalEntity createCrystal14(World world2) {
      return new EndCrystalEntity(world2, 0.0, 0.0, 0.0);
   }
}
