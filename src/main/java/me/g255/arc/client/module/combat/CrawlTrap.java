package me.g255.arc.client.module.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.TargetPriority;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.render.PlaceEcho;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.combat.TargetUtils;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.utils.world.BlockStateUtils;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class CrawlTrap extends Multitask {
   private final List list = new ArrayList();
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting sortPriority = this.registerSetting(new EnumSetting("SortPriority", "How to filter targets within range", TargetPriority.ClosestAngle, TargetPriority.values()));
   Setting maxTargets = this.registerSetting(new NumberSetting("MaxTargets", "How many entities to target at once", 1, 1, 10));
   Setting targetRange = this.registerSetting(new NumberSetting("TargetRange", "", 0.0F, 5.0F, 7.0F));
   Setting placeRange = this.registerSetting(new NumberSetting("PlaceRange", "Interact block reach", 0.0, 4.5, 8.0));
   Setting detectMining = this.registerSetting(new BooleanSetting("DetectMining", "", true));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "", true));
   Setting collideSkip = this.registerSetting(new BooleanSetting("CollideSkip", "", true));
   Setting inAirSkip = this.registerSetting(new BooleanSetting("InAirSkip", "", false));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "", 0, 100, 2000));
   StopwatchImpl stopwatchImpl = new StopwatchImpl();

   public CrawlTrap() {
      super("CrawlTrap", "", ModuleCategory.COMBAT);
   }

   @Override
   public void enable() {
      this.list.clear();
   }

   @EventListener
   public void createSetting8(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (((Boolean)this.breakSetting.getValue() || !client.player.isUsingItem()) && !Blink.isSetting41()) {
         this.list.clear();
         final CrawlTrap crawlTrap = this;
         TargetUtils.createTarget7(this.list, new Predicate() {
            @Override
            public boolean test(Object tickEntitiesPreEvent) {
               return crawlTrap.isDistance((Entity)tickEntitiesPreEvent);
            }
         }, (TargetPriority)this.sortPriority.getValue(), (Integer)this.maxTargets.getValue());
         Iterator setting322 = this.list.iterator();

         while (setting322.hasNext()) {
            Object event781 = setting322.next();
            if ((!(Boolean)this.inAirSkip.getValue() || ((Entity)event781).isOnGround()) && this.stopwatchImpl.hasElapsed((Number)this.delay.getValue())) {
               ClientWorld event782 = client.world;
               BlockPos pos = ((Entity)event781).getBlockPos().up();
               BlockState state2 = event782.getBlockState(pos);
               if (!state2.isReplaceable()) {
                  if (state2.getBlock() instanceof TrapdoorBlock) {
                     BooleanProperty booleanProperty = TrapdoorBlock.OPEN;
                     if (!(Boolean)state2.get((Property)booleanProperty)) {
                        Direction direction = PlacementUtils.computeYaw2(((Entity)event781).getBlockPos().up());
                        if (direction == null) {
                           break;
                        }

                        PlacementUtils.isYaw2(((Entity)event781).getBlockPos().up(), direction, (Boolean)this.rotate.getValue());
                        this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                     }
                  }
               } else if (!((Entity)event781).isCrawling()) {
                  if ((Boolean)this.collideSkip.getValue()) {
                     Box box = ((Entity)event781).getBoundingBox();
                     if (CollisionUtils.isBox4((Entity)event781, box)) {
                        continue;
                     }
                  }

                  BlockPos mineTarget45 = ((Entity)event781).getBlockPos().up();
                  if ((!(Boolean)this.detectMining.getValue() || !Managers.breakManager.isDistance9(mineTarget45))
                     && !isBox(new Box(mineTarget45.getX(), mineTarget45.getY() + 0.8125, mineTarget45.getZ(), mineTarget45.getX() + 1, mineTarget45.getY() + 1, mineTarget45.getZ() + 1))) {
                     StackSlotHelper stackSlotHelper = new StackSlotHelper(new Predicate() {
                        @Override
                        public boolean test(Object tickEntitiesPreEvent) {
                           return CrawlTrap.isPacket4((ItemStack)tickEntitiesPreEvent);
                        }
                     }, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                     if (stackSlotHelper.isSlotValid()) {
                        Direction mineTarget46 = this.createPosition2(((Entity)event781).getEyePos());
                        if (mineTarget46 != null) {
                           BlockPos event783 = ((Entity)event781).getBlockPos().up().offset(mineTarget46);
                           Vec3d vec = event783.toCenterPos();
                           double event784 = mineTarget46.getOpposite().getVector().getZ() * 0.5;
                           double event785 = mineTarget46.getOpposite().getVector().getX() * 0.5;
                           Vec3d event786 = vec.add(event785, 0.5, event784);
                           if (client.player.getEyePos().distanceTo(event786) <= (Double)this.placeRange.getValue()) {
                              List slot294 = PlacementUtils.surroundBlock7;
                              BlockPos slot295 = ((Entity)event781).getBlockPos();
                              slot294.add(slot295);
                              PlaceEcho.createSetting32().createPosition6(((Entity)event781).getBlockPos());
                              int event787 = Managers.inventoryTracker.getSelectedSlot();
                              stackSlotHelper.swapToSlot(event787);
                              PlacementUtils.placeBlock(event783, mineTarget46.getOpposite(), Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                              if ((Boolean)this.rotate.getValue()) {
                                 float[] event788 = RotationUtils.createVector24(event786);
                                 RotationUtils.getModule9(event788[0], event788[1]);
                              }

                              BlockHitResult blockHitResult = new BlockHitResult(event786, mineTarget46.getOpposite(), event783, false);
                              final BlockHitResult blockHitResult2 = blockHitResult;
                              Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
                                 public Packet predict(int tickEntitiesPreEvent) {
                                    return CrawlTrap.createPacket3(blockHitResult2, tickEntitiesPreEvent);
                                 }
                              });
                              if ((Boolean)this.rotate.getValue()) {
                                 RotationUtils.getMovement6();
                              }

                              PlacementUtils.swingMode2.swingHand(Hand.MAIN_HAND);
                              client.itemUseCooldown = 4;
                              stackSlotHelper.swapToSlotWithMode(event787);
                              this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   boolean isDistance(Entity friend24) {
      ClientPlayerEntity distance83 = client.player;
      if (!friend24.equals(distance83)) {
         Entity distance84 = client.cameraEntity;
         if (!friend24.equals(distance84)) {
            if ((!(friend24 instanceof LivingEntity) || !((LivingEntity)friend24).isDead()) && friend24.isAlive()) {
               Vec3d distance85 = client.player.getEyePos();
               Vec3d vec = friend24.getPos();
               if (distance85.distanceTo(vec) > ((Float)this.targetRange.getValue()).floatValue()) {
                  return false;
               }

               if (friend24 instanceof PlayerEntity) {
                  if (((PlayerEntity)friend24).isCreative()) {
                     return false;
                  }

                  boolean firstIsFriend;
                  if (!Managers.friendManager.isColor21((PlayerEntity)friend24)) {
                     firstIsFriend = true;
                  } else {
                     firstIsFriend = false;
                  }

                  return firstIsFriend;
               }

               return false;
            }

            return false;
         }
      }

      return false;
   }

   private Direction createPosition2(Vec3d vec) {
      Mutable mutable = new Mutable(vec.getX(), vec.getY(), vec.getZ());
      double position152 = Double.MAX_VALUE;
      Direction direction = null;
      Direction[] directions = Direction.values();
      int position153 = directions.length;

      for (int index109 = 0; index109 < position153; index109++) {
         Direction position154 = directions[index109];
         if (position154 != Direction.UP && position154 != Direction.DOWN) {
            BlockPos pos = mutable.offset(position154);
            if (PlacementUtils.blockPosDirectionBase.isPosition8(pos, position154.getOpposite())) {
               BlockState state2 = client.world.getBlockState(pos);
               if (!state2.isReplaceable() && (!BlockStateUtils.isPosition34(state2, pos) || client.player.isSneaking())) {
                  Box box = new Box(
                     position154.getOffsetX() * 0.5 + mutable.getX() + 0.5,
                     mutable.getY(),
                     position154.getOffsetZ() * 0.5 + mutable.getZ() + 0.5,
                     position154.getOffsetX() * 0.3125 + mutable.getX() + 0.5,
                     mutable.getY() + 1,
                     position154.getOffsetZ() * 0.3125 + mutable.getZ() + 0.5
                  );
                  Box distance86 = box;
                  Box distance87 = new Box(vec.getX() - 0.27, vec.getY(), vec.getZ() - 0.27, vec.getX() + 0.27, vec.getY() - 1.8, vec.getZ() + 0.27);
                  if (distance86.intersects(distance87)) {
                     double distance88 = box.getCenter().distanceTo(vec);
                     if (distance88 < position152) {
                        position152 = distance88;
                        direction = position154;
                     }
                  }
               }
            }
         }
      }

      return direction;
   }

   public static boolean isBox(Box box) {
      ClientWorld box13 = client.world;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object box14) {
            return CrawlTrap.isPacket3((Entity)box14);
         }
      };
      Iterator box15 = box13.getOtherEntities((Entity)null, box, predicate).iterator();

      while (box15.hasNext()) {
         Entity box16 = (Entity)box15.next();
         if (box16.isAlive()
            && !(box16 instanceof ItemEntity)
            && !(box16 instanceof ExperienceOrbEntity)
            && !(box16 instanceof ExperienceBottleEntity)
            && !(box16 instanceof ArrowEntity)
            && !(box16 instanceof ItemFrameEntity)) {
            Box box17 = box16.getBoundingBox();
            if (box.intersects(box17)) {
               return true;
            }
         }
      }

      return false;
   }

   static boolean isPacket3(Entity packet117) {
      boolean isPacket40;
      if (!packet117.isSpectator()) {
         isPacket40 = true;
      } else {
         isPacket40 = false;
      }

      return isPacket40;
   }

   static Packet createPacket3(BlockHitResult blockHitResult, int packet118) {
      return new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, blockHitResult, packet118);
   }

   static boolean isPacket4(ItemStack stack) {
      Item packet119 = stack.getItem();
      boolean isPacket41;
      if (packet119 instanceof BlockItem && ((BlockItem)packet119).getBlock() instanceof TrapdoorBlock) {
         isPacket41 = true;
      } else {
         isPacket41 = false;
      }

      return isPacket41;
   }
}
