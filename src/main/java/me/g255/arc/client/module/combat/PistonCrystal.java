package me.g255.arc.client.module.combat;

import java.io.UnsupportedEncodingException;
import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MutableCallSite;
import java.lang.invoke.MethodHandles.Lookup;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.spec.InvalidKeySpecException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FacingBlock;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import me.g255.arc.client.utils.world.Vec3dEntityUtils;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.world.AddEntityEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.FirstSecond;
import me.g255.arc.client.model.combat.PosDamage;
import me.g255.arc.client.model.combat.TargetPriority;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.movement.Sprint;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.TickStopwatch;
import me.g255.arc.client.utils.combat.TargetUtils;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;
import me.g255.arc.client.utils.world.BoxUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashMap;

public class PistonCrystal extends Multitask {
   Setting multitask = this.registerSetting(new BooleanSetting("Asynchronous", "Performs calculations on separate threads", true));
   Setting asynchronous = this.registerSetting(new NumberSetting("MinDamage", "Minimum damage required to consider attacking or placing an end crystal", 0.0F, 7.0F, 36.0F));
   Setting minDamage = this.registerSetting(new NumberSetting("MaxLocalDamage", "The maximum player damage", 4.0F, 12.0F, 20.0F));
   Setting maxLocalDamage = this.registerSetting(new NumberSetting("Delay", "Delay between place", 0, 2, 20));
   Setting delay = this.registerSetting(new NumberSetting("AttackWait", "Delay attack", 0, 2, 20));
   Setting attackWait = this.registerSetting(new BooleanSetting("1.12", "Use 1.12 placement", false));
   Setting targetRange = this.registerSetting(new NumberSetting("TargetRange", "Range of target", 0.0F, 6.0F, 12.0F));
   Setting sort = this.registerSetting(new EnumSetting("Sort", "How to filter targets within range", TargetPriority.ClosestAngle, TargetPriority.values()));
   Setting inAirTarget = this.registerSetting(new BooleanSetting("InAirTarget", "Regard people in the air as targets", true));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Rotate before placing and breaking", true));
   Setting grimDesync = this.registerSetting(new BooleanSetting("GrimDesync", "Grim hitbox check is fucking bad", false));
   Setting breakCrystal = this.registerSetting(new BooleanSetting("BreakCrystal", "Break crystal before place", false));
   Setting placeRange = this.registerSetting(new NumberSetting("PlaceRange", "Interact block reach", 0.0, 4.5, 8.0));
   Setting breakRange = this.registerSetting(new NumberSetting("BreakRange", "Break crystal reach", 0.0, 3.0, 8.0));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting airPlace = this.registerSetting(new BooleanSetting("AirPlace", "Replace block exploit allow you place block at air", false));
   Setting safety = this.registerSetting(new BooleanSetting("Safety", "Accounts for total player safety when attacking and placing crystals", true));
   Setting blockDestruction = this.registerSetting(new BooleanSetting("BlockDestruction", "Accounts for explosion block destruction when calculating damages", false));
   Setting selfExtrapolate = this.registerSetting(new BooleanSetting("SelfExtrapolate", "Accounts for motion when calculating self damage", false));
   Setting extrapolationTicks = this.registerSetting(new NumberSetting("ExtrapolationTicks", "Accounts for motion when calculating enemy positions, not fully accurate.", 0, 0, 10));
   Setting assumeBestArmor = this.registerSetting(new BooleanSetting("AssumeBestArmor", "Assumes Prot 0 armor is max armor", false));
   Setting ignoreNakeds = this.registerSetting(new BooleanSetting("IgnoreNakeds", "Ignore players with no items", false));
   private static final Box crystal39 = new Box(-1.0, 0.0, -1.0, 1.0, 2.0, 1.0);
   private static final Map x = new ConcurrentHashMap();
   private static PistonCrystal INSTANCE;
   private final List list = new ArrayList();
   private final TickStopwatch unidentifiedHelper22 = new TickStopwatch();
   private final ExecutorService executorService = Executors.newSingleThreadExecutor();
   Vec3i[] vec3is = new Vec3i[]{createTexture(0), createTexture(1)};
   int[] crystal32 = new int[]{0, -1, 1};
   int[] crystal33 = new int[]{1, 2, 3};
   List crystal38 = new CopyOnWriteArrayList();
   public Entity entity;
   StackSlotHelper stackSlotHelper;
   Runnable runnable;
   private static final long crystal34 = 0L;
   private static final String[] crystal35 = null;
   private static final String[] crystal36 = null;
   private static final Map crystal37 = new HashMap();

   public PistonCrystal() {
      super("PistonCrystal", "Using a piston to push the crystal to damage player", ModuleCategory.COMBAT);
      INSTANCE = this;
   }

   public static PistonCrystal z() {
      return INSTANCE;
   }

   @Override
   public void enable() {
      x.clear();
      this.entity = null;
      this.list.clear();
   }

   @Override
   public String getModuleInfo() {
      return this.entity != null ? this.entity.getName().getString() : super.getModuleInfo();
   }

   @EventListener
   public void onAddEntity(AddEntityEvent addEntityEvent) {
      if (addEntityEvent.getEntity() instanceof EndCrystalEntity && (Boolean)this.grimDesync.getValue()) {
         Map crystal324 = x;
         BlockPos crystal325 = addEntityEvent.getEntity().getBlockPos();
         Entity crystal326 = addEntityEvent.getEntity();
         crystal324.put(crystal326, crystal325);
      }
   }

   public boolean isCrystal3(Entity crystal327, double crystal328, boolean isCrystal104) {
      Box box = crystal327.getBoundingBox();
      if (x.containsKey(crystal327)) {
         Box event795 = crystal39;
         Vec3d vec = ((BlockPos)x.get(crystal327)).toBottomCenterPos();
         box = event795.offset(vec);
      }

      Vec3d yaw46 = BoxUtils.createVector23(box);
      if (!(client.player.getEyePos().distanceTo(yaw46) > crystal328)) {
         if (Managers.antiCheatManager.isEvent10()) {
            if (this.unidentifiedHelper22.hasElapsed((Number)this.delay.getValue())) {
               if (isCrystal104) {
                  float[] packet133 = RotationUtils.createVector24(yaw46);
                  RotationUtils.getModule9(packet133[0], packet133[1]);
               }

               if (!PlacementUtils.isSurroundBlock12) {
                  ClientPlayerEntity packet134 = client.player;
                  client.interactionManager.attackEntity((PlayerEntity)packet134, crystal327);
               } else {
                  ClientPlayNetworkHandler network2 = client.player.networkHandler;
                  boolean isPacket43 = client.player.isSneaking();
                  PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket = PlayerInteractEntityC2SPacket.attack(crystal327, isPacket43);
                  network2.sendPacket((Packet)playerInteractEntityC2SPacket);
                  client.player.resetLastAttackedTicks();
               }

               Sprint.isSetting75 = true;
               PlacementUtils.swingMode.swingHand(Hand.MAIN_HAND);
               if (isCrystal104) {
                  RotationUtils.getMovement6();
               }

               client.player.resetLastAttackedTicks();
               Managers.antiCheatManager.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
               PlacementUtils.firstIsSurroundBlock = true;
               return true;
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   @EventListener
   public void createCrystal5(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (!(Boolean)this.breakSetting.getValue() && this.isDistance6()) {
         this.entity = null;
      } else if (!Blink.isSetting41()) {
         if (!this.isCrystal5()) {
            this.stackSlotHelper = new StackSlotHelper(Items.END_CRYSTAL, (SwapMode)this.swapAction.getValue()).findTargetSlot();
            if (this.stackSlotHelper.isSlotValid()) {
               if (!(Boolean)this.multitask.getValue()) {
                  this.computeEvent14();
               }

               if (!this.isDamage() && this.runnable != null && this.unidentifiedHelper22.hasElapsed((Number)this.maxLocalDamage.getValue())) {
                  this.runnable.run();
                  this.runnable = null;
               }
            } else {
               this.entity = null;
            }
         }
      } else {
         this.entity = null;
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (client.player != null && client.world != null && !client.player.isSpectator() && tickPreEvent.getEventPhase() == EventPhase.otherEVENT) {
         if ((Boolean)this.multitask.getValue()) {
            ExecutorService event796 = this.executorService;
            Runnable runnable2 = this::computeEvent14;
            event796.submit(runnable2);
         }
      }
   }

   public void computeEvent14() {
      if (this.stackSlotHelper != null) {
         if (!this.isCrystal7()) {
            Iterator slot299 = this.crystal38.iterator();
            if (slot299.hasNext()) {
               PosDamage posDamage = (PosDamage)slot299.next();
               Direction[] directions = BoxUtils.position9;
               int slot300 = directions.length;
               int slot301 = 0;

               while (true) {
                  Direction slot302 = directions[slot301];
                  if (this.isSurroundBlock(posDamage.getPos().down().offset(slot302))) {
                     Vec3i[] vec3is2 = this.vec3is;
                     int damage22 = vec3is2.length;

                     for (int index114 = 0; index114 < damage22; index114++) {
                        Vec3i vec3i = vec3is2[index114];
                        int[] slot303 = this.crystal32;
                        int slot304 = slot303.length;

                        for (int index115 = 0; index115 < slot304; index115++) {
                           int slot305 = slot303[index115];
                           int[] slot306 = this.crystal33;
                           int slot307 = slot306.length;

                           for (int index116 = 0; index116 < slot307; index116++) {
                              int slot308 = slot306[index116];
                              if ((slot308 != 1 || slot305 != 0) && this.isCrystal6(posDamage, slot302, vec3i, slot305, slot308, this.stackSlotHelper)) {
                                 return;
                              }
                           }
                        }
                     }
                  }

                  slot301++;

                  while (slot301 >= 4) {
                     if (!slot299.hasNext()) {
                        return;
                     }

                     posDamage = (PosDamage)slot299.next();
                     directions = BoxUtils.position9;
                     slot300 = directions.length;
                     slot301 = 0;
                  }
               }
            }
         }
      }
   }

   private boolean isDamage() {
      Iterator damage23 = this.crystal38.iterator();

      while (damage23.hasNext()) {
         PosDamage posDamage = (PosDamage)damage23.next();
         List list = this.createCrystal7(new Box(posDamage.getPos()));
         Iterator damage24 = list.iterator();

         while (damage24.hasNext()) {
            Entity crystal329 = (Entity)damage24.next();
            if (!crystal329.isRemoved() && crystal329.intersectionChecked) {
               int crystal330 = (Boolean)this.selfExtrapolate.getValue() ? (Integer)this.extrapolationTicks.getValue() : 0;
               double crystal331 = Vec3dEntityUtils.getPosition17(client.player, crystal329.getPos(), (Boolean)this.blockDestruction.getValue(), crystal330, false);
               if (!this.isDamage3(crystal331)) {
                  double crystal332 = Vec3dEntityUtils.getPosition17(
                     this.entity, crystal329.getPos(), (Boolean)this.blockDestruction.getValue(), (Integer)this.extrapolationTicks.getValue(), (Boolean)this.assumeBestArmor.getValue()
                  );
                  if (crystal332 >= ((Float)this.asynchronous.getValue()).floatValue()) {
                     if (AutoCrystal.createCrystal23().isEnabled()) {
                        return true;
                     }

                     if (this.isCrystal3(crystal329, (Double)this.breakRange.getValue(), (Boolean)this.rotate.getValue())) {
                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private boolean isCrystal5() {
      final PistonCrystal pistonCrystal = this;
      TargetUtils.createTarget7(this.list, new Predicate() {
         @Override
         public boolean test(Object var1x) {
            return pistonCrystal.isYaw5((Entity)var1x);
         }
      }, (TargetPriority)this.sort.getValue(), 1);
      if (this.list.isEmpty()) {
         this.entity = null;
         return true;
      } else {
         this.entity = (Entity)this.list.getFirst();
         return false;
      }
   }

   private boolean isCrystal6(PosDamage posDamage, Direction crystal333, Vec3i vec3i, int crystal334, int crystal335, StackSlotHelper stackSlotHelper2) {
      BlockPos crystal336 = posDamage.getPos().add(vec3i).offset(crystal333, crystal335);
      int crystal337 = crystal333.getOffsetX() * crystal334;
      int crystal338 = crystal333.getOffsetZ() * crystal334;
      crystal336 = crystal336.add(crystal338, 0, crystal337);
      Direction crystal339 = crystal333.getOpposite();
      boolean isCrystal105 = (Boolean)this.breakCrystal.getValue();
      Direction crystal340 = crystal339;
      BlockPos crystal341 = crystal336;
      FirstSecond firstSecond = this.createPosition15(crystal341, crystal340, isCrystal105);
      if (firstSecond == null) {
         return false;
      }

      FirstSecond crystal342 = firstSecond;
      final PosDamage posDamage2 = posDamage;
      final StackSlotHelper stackSlotHelper3 = stackSlotHelper2;
      final Direction crystal343 = crystal333;
      final FirstSecond firstSecond2 = crystal342;
      final PistonCrystal pistonCrystal = this;
      this.runnable = new Runnable() {
         @Override
         public void run() {
            pistonCrystal.computeCrystal3(firstSecond2, crystal343, stackSlotHelper3, posDamage2);
         }
      };
      return true;
   }

   private boolean isCrystal7() {
      this.crystal38.clear();
      Iterator crystal344 = this.createPosition14(this.entity.getPos()).iterator();

      while (crystal344.hasNext()) {
         BlockPos crystal345 = (BlockPos)crystal344.next();
         Vec3d vec = client.player.getEyePos();
         Vec3d crystal346 = this.createCrystal8(crystal345.toBottomCenterPos());
         if (vec.distanceTo(crystal346) <= (Double)this.breakRange.getValue()) {
            int crystal347 = (Boolean)this.selfExtrapolate.getValue() ? (Integer)this.extrapolationTicks.getValue() : 0;
            double crystal348 = Vec3dEntityUtils.getPosition17(client.player, crystal345.toBottomCenterPos(), (Boolean)this.blockDestruction.getValue(), crystal347, false);
            if (!this.isDamage3(crystal348)) {
               double crystal349 = Vec3dEntityUtils.getPosition17(
                  this.entity, crystal345.toBottomCenterPos(), (Boolean)this.blockDestruction.getValue(), (Integer)this.extrapolationTicks.getValue(), (Boolean)this.assumeBestArmor.getValue()
               );
               if (crystal349 >= ((Float)this.asynchronous.getValue()).floatValue()) {
                  if (AutoCrystal.createCrystal23().isEnabled() && this.isSurroundBlock(crystal345.down())) {
                     return true;
                  }

                  this.crystal38.add(new PosDamage(crystal345, crystal349));
               }
            }
         }
      }

      ToDoubleFunction toDoubleFunction = crystal350 -> ((PosDamage)crystal350).damage();
      Comparator comparator = Comparator.comparingDouble(toDoubleFunction).reversed();
      this.crystal38.sort(comparator);
      return false;
   }

   private boolean isDistance4(Vec3d vec) {
      Vec3d distance94 = this.createCrystal8(vec);
      boolean isDistance19;
      if (client.player.getEyePos().distanceTo(distance94) <= (Double)this.breakRange.getValue()) {
         isDistance19 = true;
      } else {
         isDistance19 = false;
      }

      return isDistance19;
   }

   private boolean isDistance5(BlockPos distance95) {
      if (!this.isDistance4(distance95.up().toBottomCenterPos())) {
         return false;
      }

      boolean lastIsRange;
      if (PlacementUtils.computeDistance(distance95, (Double)this.placeRange.getValue()) != null) {
         lastIsRange = true;
      } else {
         lastIsRange = false;
      }

      return lastIsRange;
   }

   public boolean isSurroundBlock(BlockPos surroundBlock59) {
      BlockState state2 = client.world.getBlockState(surroundBlock59);
      BlockState surroundBlock60 = state2;
      Block block2 = Blocks.OBSIDIAN;
      if (!surroundBlock60.isOf(block2)) {
         surroundBlock60 = state2;
         Block block3 = Blocks.BEDROCK;
         if (!surroundBlock60.isOf(block3)) {
            return false;
         }
      }

      boolean isSurroundBlock23;
      if (this.isTarget2(surroundBlock59) && this.isDistance5(surroundBlock59)) {
         isSurroundBlock23 = true;
      } else {
         isSurroundBlock23 = false;
      }

      return isSurroundBlock23;
   }

   public boolean isTarget2(BlockPos target17) {
      BlockPos target18 = target17.up();
      BlockState state2 = client.world.getBlockState(target18);
      if ((Boolean)this.attackWait.getValue()) {
         ClientWorld target19 = client.world;
         BlockPos target20 = target18.up();
         if (!target19.isAir(target20)) {
            return false;
         }
      }

      if (!client.world.isAir(target18)) {
         BlockState state3 = state2;
         Block block2 = Blocks.FIRE;
         if (!state3.isOf(block2)) {
            return false;
         }
      }

      boolean isPosition79;
      if (this.isPosition13(target17.up()) && this.isPosition13(target17.up(2))) {
         isPosition79 = true;
      } else {
         isPosition79 = false;
      }

      return isPosition79;
   }

   private boolean isPosition13(BlockPos position179) {
      ClientWorld position180 = client.world;
      Box box = new Box(position179);
      Iterator position181 = (new CopyOnWriteArrayList(position180.getOtherEntities((Entity)null, box))).iterator();

      while (position181.hasNext()) {
         if (((Entity)position181.next()).isAlive()) {
            return false;
         }
      }

      return true;
   }

   List createCrystal7(Box box) {
      ClientWorld crystal351 = client.world;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object box) {
            return PistonCrystal.isCrystal9((Entity)box);
         }
      };
      return crystal351.getOtherEntities((Entity)null, box, predicate);
   }

   private Vec3d createCrystal8(Vec3d vec) {
      Box box = crystal39.offset(vec);
      return BoxUtils.createVector22(client.player.getEyePos(), box);
   }

   private boolean isDamage3(double damage25) {
      if (!client.player.isCreative()) {
         float damage26 = client.player.getHealth() + client.player.getAbsorptionAmount();
         if ((Boolean)this.safety.getValue() && damage25 >= damage26 - 0.5F) {
            return true;
         }

         boolean isDamage12;
         if (damage25 > ((Float)this.minDamage.getValue()).floatValue()) {
            isDamage12 = true;
         } else {
            isDamage12 = false;
         }

         return isDamage12;
      } else {
         return false;
      }
   }

   private List createPosition14(Vec3d vec) {
      return BoxUtils.createPosition46(new Box(vec.getX() - 2.0, vec.getY() - 1.0, vec.getZ() - 2.0, vec.getX() + 2.0, vec.getY() + 3.0, vec.getZ() + 2.0));
   }

   private FirstSecond createPosition15(BlockPos setting342, Direction position182, boolean isSlot22) {
      ClientWorld position183 = client.world;
      BlockPos position184 = setting342.offset(position182);
      if (position183.getBlockState(position184).getPistonBehavior() != PistonBehavior.DESTROY) {
         position183 = client.world;
         BlockPos position185 = setting342.offset(position182);
         if (!position183.isAir(position185)) {
            return null;
         }
      }

      Direction[] directions = BoxUtils.position8;
      int position186 = directions.length;
      int position187 = 0;

      while (true) {
         label192: {
            boolean isSlot23;
            BlockPosBlockItemHelper blockPosBlockItemHelper;
            if (position187 < position186) {
               Direction position188 = directions[position187];
               if (position188 == position182) {
                  break label192;
               }

               position183 = client.world;
               BlockPos target21 = setting342.offset(position188);
               Block block2 = position183.getBlockState(target21).getBlock();
               if (block2 != Blocks.REDSTONE_BLOCK && block2 != Blocks.REDSTONE_TORCH) {
                  break label192;
               }

               if (client.world.getBlockState(setting342).getBlock() instanceof PistonBlock) {
                  return null;
               }

               if ((Boolean)this.attackWait.getValue()) {
                  Direction crystal352 = BoxUtils.createPosition43(setting342, client.player);
                  if (crystal352 == Direction.UP || crystal352 == Direction.DOWN) {
                     return null;
                  }
               }

               Predicate predicate = new Predicate() {
                  @Override
                  public boolean test(Object crystal353) {
                     return PistonCrystal.isItemStack4((ItemStack)crystal353);
                  }
               };
               Setting crystal354 = this.airPlace;
               Predicate predicate2 = predicate;
               boolean isCrystal106 = (Boolean)crystal354.getValue();
               crystal354 = this.swapAction;
               boolean isCrystal107 = isCrystal106;
               Predicate predicate3 = predicate2;
               blockPosBlockItemHelper = new BlockPosBlockItemHelper(setting342, predicate3, isCrystal107, (SwapMode)crystal354.getValue());
               blockPosBlockItemHelper.isSurroundBlock8((Double)this.placeRange.getValue(), isSlot22);
               if (blockPosBlockItemHelper.lastIsSlot && blockPosBlockItemHelper.currentIsSurroundBlock && (isSlot22 || blockPosBlockItemHelper.lastIsSurroundBlock) && blockPosBlockItemHelper.stackSlotHelper.isSlotValid()) {
                  isCrystal107 = true;
               } else {
                  isCrystal107 = false;
               }

               if (!isCrystal107) {
                  return null;
               }

               if (blockPosBlockItemHelper.direction == null && blockPosBlockItemHelper.firstSlot == null) {
                  isCrystal107 = false;
               } else {
                  isCrystal107 = true;
               }

               isSlot23 = isCrystal107;
               if (isSlot23) {
                  return new FirstSecond(blockPosBlockItemHelper, null);
               }
            } else {
               BlockState state2 = client.world.getBlockState(setting342);
               if (state2.getBlock() instanceof PistonBlock) {
                  BlockState state3 = state2;
                  DirectionProperty directionProperty = FacingBlock.FACING;
                  if (state3.get((Property)directionProperty) == position182) {
                     Direction[] directions2 = BoxUtils.position8;
                     position187 = directions2.length;

                     for (int index117 = 0; index117 < position187; index117++) {
                        Direction slot309 = directions2[index117];
                        if (slot309 != position182) {
                           BlockPosBlockItemHelper blockPosBlockItemHelper2 = new BlockPosBlockItemHelper(
                              setting342.offset(slot309), Items.REDSTONE_BLOCK, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                           );
                           if (blockPosBlockItemHelper2.isSurroundBlock8((Double)this.placeRange.getValue(), isSlot22)) {
                              return new FirstSecond(blockPosBlockItemHelper2, null);
                           }
                        }
                     }

                     return null;
                  }

                  return null;
               }

               if ((Boolean)this.attackWait.getValue()) {
                  Direction crystal355 = BoxUtils.createPosition43(setting342, client.player);
                  if (crystal355 == Direction.UP || crystal355 == Direction.DOWN) {
                     return null;
                  }
               }

               Predicate predicate4 = new Predicate() {
                  @Override
                  public boolean test(Object crystal356) {
                     return PistonCrystal.isItemStack4((ItemStack)crystal356);
                  }
               };
               Setting crystal357 = this.airPlace;
               Predicate predicate5 = predicate4;
               boolean isCrystal108 = (Boolean)crystal357.getValue();
               crystal357 = this.swapAction;
               boolean isCrystal109 = isCrystal108;
               Predicate predicate6 = predicate5;
               blockPosBlockItemHelper = new BlockPosBlockItemHelper(setting342, predicate6, isCrystal109, (SwapMode)crystal357.getValue());
               blockPosBlockItemHelper.isSurroundBlock8((Double)this.placeRange.getValue(), isSlot22);
               if (blockPosBlockItemHelper.lastIsSlot && blockPosBlockItemHelper.currentIsSurroundBlock && (isSlot22 || blockPosBlockItemHelper.lastIsSurroundBlock) && blockPosBlockItemHelper.stackSlotHelper.isSlotValid()) {
                  isCrystal109 = true;
               } else {
                  isCrystal109 = false;
               }

               if (!isCrystal109) {
                  return null;
               }

               if (blockPosBlockItemHelper.direction == null && blockPosBlockItemHelper.firstSlot == null) {
                  isCrystal109 = false;
               } else {
                  isCrystal109 = true;
               }

               isSlot23 = isCrystal109;
            }

            Direction[] directions3 = BoxUtils.position8;
            int setting343 = directions3.length;

            for (int index118 = 0; index118 < setting343; index118++) {
               Direction setting344 = directions3[index118];
               if (setting344 != position182) {
                  BlockPos setting345 = setting342.offset(setting344);
                  Setting setting346 = this.airPlace;
                  Item setting347 = Items.REDSTONE_BLOCK;
                  setting345 = setting345;
                  Item setting348 = setting347;
                  boolean isSetting135 = (Boolean)setting346.getValue();
                  setting346 = this.swapAction;
                  boolean isSetting136 = isSetting135;
                  setting347 = setting348;
                  BlockPosBlockItemHelper blockPosBlockItemHelper3 = new BlockPosBlockItemHelper(setting345, setting347, isSetting136, (SwapMode)setting346.getValue());
                  if (blockPosBlockItemHelper3.isSurroundBlock8((Double)this.placeRange.getValue(), isSlot22)
                     ? isSlot23 || PlacementUtils.isCrystal4(setting342, setting344)
                     : blockPosBlockItemHelper3.lastIsSlot && blockPosBlockItemHelper3.currentIsSurroundBlock && (isSlot22 || blockPosBlockItemHelper3.lastIsSurroundBlock) && blockPosBlockItemHelper3.stackSlotHelper.isSlotValid() && PlacementUtils.isCrystal4(blockPosBlockItemHelper3.pos, setting344.getOpposite()) && isSlot23) {
                     if (blockPosBlockItemHelper3 != null) {
                        if (!isSlot23) {
                           return new FirstSecond(blockPosBlockItemHelper3, blockPosBlockItemHelper);
                        }

                        return new FirstSecond(blockPosBlockItemHelper, blockPosBlockItemHelper3);
                     }
                     break;
                  }
               }
            }

            return null;
         }

         position187++;
      }
   }

   private void computeYaw4(Direction yaw47) {
      Direction yaw48 = yaw47.getOpposite();
      if (yaw48 == Direction.EAST) {
         RotationUtils.getModule9(-90.0F, 5.0F);
      } else if (yaw48 == Direction.WEST) {
         RotationUtils.getModule9(90.0F, 5.0F);
      } else if (yaw48 == Direction.NORTH) {
         RotationUtils.getModule9(180.0F, 5.0F);
      } else if (yaw48 == Direction.SOUTH) {
         RotationUtils.getModule9(0.0F, 5.0F);
      }
   }

   boolean isYaw5(Entity friend28) {
      if (friend28 instanceof PlayerEntity) {
         if ((Boolean)this.ignoreNakeds.getValue() && WorldUtils.isEntity2((PlayerEntity)friend28)) {
            return false;
         }

         ClientPlayerEntity yaw49 = client.player;
         if (!friend28.equals(yaw49)) {
            Entity distance96 = client.cameraEntity;
            if (!friend28.equals(distance96)) {
               if (!((PlayerEntity)friend28).isDead() && friend28.isAlive()) {
                  if (!(Boolean)this.inAirTarget.getValue() && !((PlayerEntity)friend28).isOnGround()) {
                     return false;
                  }

                  if (client.player.distanceTo(friend28) > (Float)this.targetRange.getValue()) {
                     return false;
                  }

                  if (((PlayerEntity)friend28).isCreative()) {
                     return false;
                  }

                  boolean tempIsFriend;
                  if (!Managers.friendManager.isColor21((PlayerEntity)friend28)) {
                     tempIsFriend = true;
                  } else {
                     tempIsFriend = false;
                  }

                  return tempIsFriend;
               }

               return false;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   static boolean isItemStack4(ItemStack itemStack8) {
      Item entity40 = itemStack8.getItem();
      boolean isCrystal110;
      if (entity40 instanceof BlockItem && ((BlockItem)entity40).getBlock() instanceof PistonBlock) {
         isCrystal110 = true;
      } else {
         isCrystal110 = false;
      }

      return isCrystal110;
   }

   static boolean isCrystal9(Entity crystal358) {
      return crystal358 instanceof EndCrystalEntity;
   }

   void computeCrystal3(FirstSecond firstSecond, Direction crystal359, StackSlotHelper stackSlotHelper2, PosDamage posDamage) {
      Item crystal360 = firstSecond.first().stackSlotHelper.stack.getItem();
      if (crystal360 instanceof BlockItem && ((BlockItem)crystal360).getBlock() instanceof PistonBlock) {
         BlockPosBlockItemHelper blockPosBlockItemHelper = firstSecond.first();
         if (!blockPosBlockItemHelper.isSurroundBlock8((Double)this.placeRange.getValue(), (Boolean)this.breakCrystal.getValue())) {
            return;
         }

         if ((Boolean)this.rotate.getValue()) {
            if (blockPosBlockItemHelper.firstSlot != null) {
               Direction crystal361 = blockPosBlockItemHelper.firstSlot;
               RotationUtils.getYaw2(blockPosBlockItemHelper.pos.offset(crystal361), blockPosBlockItemHelper.firstSlot.getOpposite());
            } else {
               RotationUtils.getYaw2(blockPosBlockItemHelper.pos, blockPosBlockItemHelper.direction);
            }
         }

         this.computeYaw4(crystal359.getOpposite());
         blockPosBlockItemHelper.computeSlot22(false, (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
         if ((Boolean)this.rotate.getValue()) {
            if (blockPosBlockItemHelper.firstSlot != null) {
               Direction crystal362 = blockPosBlockItemHelper.firstSlot;
               RotationUtils.getYaw2(blockPosBlockItemHelper.pos.offset(crystal362), blockPosBlockItemHelper.firstSlot.getOpposite());
            } else if (blockPosBlockItemHelper.direction != null) {
               RotationUtils.getYaw2(blockPosBlockItemHelper.pos, blockPosBlockItemHelper.direction);
            }
         }

         BlockPosBlockItemHelper blockPosBlockItemHelper2 = firstSecond.second();
         if (blockPosBlockItemHelper2 instanceof BlockPosBlockItemHelper
            && !blockPosBlockItemHelper2.isSlot15((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue())) {
            return;
         }
      } else {
         firstSecond.first().isSlot15((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
         BlockPosBlockItemHelper blockPosBlockItemHelper3 = firstSecond.second();
         if (blockPosBlockItemHelper3 instanceof BlockPosBlockItemHelper) {
            if (!blockPosBlockItemHelper3.isSurroundBlock8((Double)this.placeRange.getValue(), (Boolean)this.breakCrystal.getValue())) {
               return;
            }

            if ((Boolean)this.rotate.getValue()) {
               if (blockPosBlockItemHelper3.firstSlot != null) {
                  Direction crystal363 = blockPosBlockItemHelper3.firstSlot;
                  RotationUtils.getYaw2(blockPosBlockItemHelper3.pos.offset(crystal363), blockPosBlockItemHelper3.firstSlot.getOpposite());
               } else if (blockPosBlockItemHelper3.direction != null) {
                  RotationUtils.getYaw2(blockPosBlockItemHelper3.pos, blockPosBlockItemHelper3.direction);
               }
            }

            this.computeYaw4(crystal359.getOpposite());
            blockPosBlockItemHelper3.computeSlot22(false, (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
            if ((Boolean)this.rotate.getValue()) {
               if (blockPosBlockItemHelper3.firstSlot != null) {
                  Direction crystal364 = blockPosBlockItemHelper3.firstSlot;
                  RotationUtils.getYaw2(blockPosBlockItemHelper3.pos.offset(crystal364), blockPosBlockItemHelper3.firstSlot.getOpposite());
               } else if (blockPosBlockItemHelper3.direction != null) {
                  RotationUtils.getYaw2(blockPosBlockItemHelper3.pos, blockPosBlockItemHelper3.direction);
               }
            }
         }
      }

      int slot310 = Managers.inventoryTracker.getSelectedSlot();
      stackSlotHelper2.swapToSlot(slot310);
      PlacementUtils.isPacket5(posDamage.getPos().down().offset(crystal359), (Boolean)this.rotate.getValue());
      stackSlotHelper2.swapToSlotWithMode(slot310);
      this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
   }

   private static Vec3i createTexture(int slot311) {
      return new Vec3i(0, slot311, 0);
   }

   private static String createSlot(byte[] slot312) {
      int slot313 = 0;
      int slot314;
      char[] index119 = new char[slot314 = slot312.length];

      for (int index120 = 0; index120 < slot314; index120++) {
         int index121;
         if ((index121 = 255 & slot312[index120]) < 192) {
            index119[slot313++] = (char)index121;
         } else if (index121 < 224) {
            char index122 = (char)((char)(index121 & 31) << 6);
            byte index123 = slot312[++index120];
            index122 = (char)(index122 | (char)(index123 & 63));
            index119[slot313++] = index122;
         } else if (index120 < slot314 - 2) {
            char firstCharacter = (char)((char)(index121 & 15) << '\f');
            byte firstBlock = slot312[++index120];
            firstCharacter = (char)(firstCharacter | (char)(firstBlock & 63) << 6);
            firstBlock = slot312[++index120];
            firstCharacter = (char)(firstCharacter | (char)(firstBlock & 63));
            index119[slot313++] = firstCharacter;
         }
      }

      return new String(index119, 0, slot313);
   }

   private static String createThread2(int thread8, long thread9) throws InvalidKeyException, InvalidKeySpecException, InvalidAlgorithmParameterException, UnsupportedEncodingException, IllegalBlockSizeException, BadPaddingException {
      int thread10 = thread8 ^ (int)(thread9 & 32767L) ^ 21793;
      if (crystal36[thread10] == null) {
         Object[] thread11;
         try {
            Long longValue = Thread.currentThread().threadId();
            thread11 = (Object[])crystal37.get(longValue);
            if (thread11 == null) {
               thread11 = new Object[]{Cipher.getInstance("DES/CBC/PKCS5Padding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               crystal37.put(longValue, thread11);
            }
         } catch (Exception exception) {
            throw new RuntimeException("me/g255/arc/client/\u0000i\u200e", exception);
         }

         byte[] thread12 = new byte[8];
         thread12[0] = (byte)(thread9 >>> 56);

         for (int index124 = 1; index124 < 8; index124++) {
            thread12[index124] = (byte)(thread9 << index124 * 8 >>> 56);
         }

         DESKeySpec desKeySpec = new DESKeySpec(thread12);
         SecretKey secretKey = ((SecretKeyFactory)thread11[1]).generateSecret(desKeySpec);
         ((Cipher)thread11[0]).init(2, secretKey, (IvParameterSpec)thread11[2]);
         byte[] tempBlock = crystal35[thread10].getBytes("ISO-8859-1");
         crystal36[thread10] = createSlot(((Cipher)thread11[0]).doFinal(tempBlock));
      }

      return crystal36[thread10];
   }

   private static Object createTarget4(MutableCallSite mutableCallSite, Object[] target22) throws InvalidKeyException, InvalidKeySpecException, InvalidAlgorithmParameterException, UnsupportedEncodingException, IllegalBlockSizeException, BadPaddingException {
      int target23 = (Integer)target22[0];
      long crystal365 = (Long)target22[1];
      String str = createThread2(target23, crystal365);
      MethodHandle methodHandle = MethodHandles.constant(String.class, str);
      mutableCallSite.setTarget(MethodHandles.dropArguments(methodHandle, 0, int.class, long.class));
      return str;
   }

   private static CallSite createCrystal3(Lookup lookup, String str, MethodType methodType) {
      MutableCallSite mutableCallSite = new MutableCallSite(methodType);

      try {
         MethodHandle methodHandle = lookup.findStatic(PistonCrystal.class, "e", MethodType.methodType(Object.class, MutableCallSite.class, Object[].class));
         methodHandle = methodHandle.asCollector(Object[].class, methodType.parameterCount());
         methodHandle = MethodHandles.insertArguments(methodHandle, 0, mutableCallSite);
         mutableCallSite.setTarget(MethodHandles.explicitCastArguments(methodHandle, methodType));
      } catch (Exception exception) {
         throw new RuntimeException("me/g255/arc/client/\u0000i\u200e : " + str + " : " + methodType, exception);
      }

      return mutableCallSite;
   }
}
