package me.g255.arc.client.module.movement;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.Tick_PreEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.handler.EntityHandler;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.TargetPriority;
import me.g255.arc.client.model.movement.FollowerNormalMaceMode;
import me.g255.arc.client.model.world.EntityInteractType;
import me.g255.arc.client.module.HitResultWorldHelper;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.combat.TargetUtils;
import me.g255.arc.client.utils.movement.BaritoneUtils;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Follower extends Multitask {
   private static Follower INSTANCE;
   private final List list = new ArrayList();
   private final Stopwatch stopwatch = new StopwatchImpl();
   Setting mode = this.registerSetting(new EnumSetting("Mode", "mode", FollowerNormalMaceMode.Normal, FollowerNormalMaceMode.values()));
   Setting sortPriority = this.registerSetting(new EnumSetting("SortPriority", "How to filter targets within range", TargetPriority.ClosestAngle, TargetPriority.values()));
   Setting numberSetting1 = this.registerSetting(new NumberSetting("Range", "The maximum range the entity can be to attack it", 0.0, 40.0, 300.0));
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Friend", "Follow your friend", false));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("OnlyFlying", "Only working when you fly", false));
   Setting fallDistance = this.registerSetting(new NumberSetting("FallDistance", "Rise height", 0.0, 40.0, 300.0, this::isFallDistanceVisible));
   Setting attackDelay = this.registerSetting(new NumberSetting("AttackDelay", "Add delays between attacks", 0.0, 1000.0, 3000.0, this::isAttackDelayVisible));
   Setting predictTicks = this.registerSetting(new NumberSetting("PredictTicks", "Lead target ticks ahead", 0.0, 2.0, 10.0));
   Setting autoSprint = this.registerSetting(new BooleanSetting("AutoSprint", "Sprint while following", true));
   Setting ignoreNakeds = this.registerSetting(new BooleanSetting("IgnoreNakeds", "Ignore players with no items", false));

   public Follower() {
      super("Follower", "Follow your enemy", ModuleCategory.MOVEMENT, 4000);
      INSTANCE = this;
   }

   public static Follower createSetting104() {
      return INSTANCE;
   }

   @EventListener
   public void createSetting105(TickEntitiesPreEvent tickEntitiesPreEvent) {
      this.list.clear();
      if (!(Boolean)this.booleanSetting2_1.getValue() || ElytraFly.getMovement4().isEntity15()) {
         final Follower follower = this;
         TargetUtils.createTarget7(this.list, new Predicate() {
            @Override
            public boolean test(Object tickEntitiesPreEvent) {
               return follower.isEntity12((Entity)tickEntitiesPreEvent);
            }
         }, (TargetPriority)this.sortPriority.getValue(), 1);
         if (!this.list.isEmpty() && HitResultWorldHelper.getInstance().isSetting12()) {
            int setting554;
            if ((setting554 = ((FollowerNormalMaceMode)this.mode.getValue()).ordinal()) != 0) {
               if (setting554 == 1) {
                  Iterator event1147 = this.list.iterator();

                  while (event1147.hasNext()) {
                     Object event1148 = event1147.next();
                     Vec3d yaw73 = ((Entity)event1148).getEyePos();
                     double target30 = (((Entity)event1148).getX() - ((Entity)event1148).prevX) * (Double)this.predictTicks.getValue();
                     double vector79 = (((Entity)event1148).getY() - ((Entity)event1148).prevY) * (Double)this.predictTicks.getValue();
                     double vector80 = (((Entity)event1148).getZ() - ((Entity)event1148).prevZ) * (Double)this.predictTicks.getValue();
                     double target31 = vector79;
                     double distance113 = target30;
                     Vec3d vec = yaw73.add(distance113, target31, vector80);
                     Vec3d distance114 = vec;
                     if (event1148 instanceof PlayerEntity && this.isEntity13((PlayerEntity)event1148)) {
                        Vec3d distance115 = this.computeYaw7((PlayerEntity)event1148);
                        distance114 = vec.add(distance115);
                     }

                     Vec3d yaw74 = this.computeVector7(distance114);
                     if (yaw74 != null) {
                        if (!this.stopwatch.hasElapsed((Number)this.attackDelay.getValue())) {
                           double yaw75 = 0.5 + (Double)this.fallDistance.getValue();
                           yaw73 = yaw74.add(0.0, yaw75, 0.0);
                        } else {
                           yaw73 = yaw74;
                        }

                        float[] yaw76 = RotationUtils.createVector24(yaw73);
                        this.getMovement2(yaw76[0], yaw76[1]);
                        return;
                     }
                  }

                  event1147 = this.list.iterator();

                  while (event1147.hasNext()) {
                     Object yaw77 = event1147.next();
                     Vec3d yaw78 = ((Entity)yaw77).getEyePos();
                     double vector81 = (((Entity)yaw77).getX() - ((Entity)yaw77).prevX) * (Double)this.predictTicks.getValue();
                     double distance116 = (((Entity)yaw77).getY() - ((Entity)yaw77).prevY) * (Double)this.predictTicks.getValue();
                     double distance117 = (((Entity)yaw77).getZ() - ((Entity)yaw77).prevZ) * (Double)this.predictTicks.getValue();
                     double distance118 = distance116;
                     double yaw79 = vector81;
                     Vec3d yaw80 = yaw78.add(yaw79, distance118, distance117);
                     Vec3d yaw81 = yaw80;
                     if (yaw77 instanceof PlayerEntity && this.isEntity13((PlayerEntity)yaw77)) {
                        Vec3d yaw82 = this.computeYaw7((PlayerEntity)yaw77);
                        yaw81 = yaw80.add(yaw82);
                     }

                     double yaw83 = 0.5 + (Double)this.fallDistance.getValue();
                     Vec3d yaw84 = yaw81.add(0.0, yaw83, 0.0);
                     if (!this.isVector6(client.player.getPos(), yaw84)) {
                        float[] yaw85 = RotationUtils.createVector24(yaw84);
                        this.getMovement2(yaw85[0], yaw85[1]);
                        return;
                     }
                  }

                  Vec3d yaw86 = client.player.getEyePos().add(0.0, 10.0, 0.0);
                  if (!this.isVector6(client.player.getPos(), yaw86)) {
                     float[] yaw87 = RotationUtils.createVector24(yaw86);
                     this.getMovement2(yaw87[0], yaw87[1]);
                  }
               }
            } else {
               Object yaw88 = this.list.getFirst();
               Vec3d yaw89 = ((Entity)yaw88).getEyePos();
               double yaw90 = (((Entity)yaw88).getX() - ((Entity)yaw88).prevX) * (Double)this.predictTicks.getValue();
               double yaw91 = (((Entity)yaw88).getY() - ((Entity)yaw88).prevY) * (Double)this.predictTicks.getValue();
               double yaw92 = (((Entity)yaw88).getZ() - ((Entity)yaw88).prevZ) * (Double)this.predictTicks.getValue();
               double yaw93 = yaw91;
               double yaw94 = yaw90;
               float[] yaw95 = RotationUtils.createVector24(yaw89.add(yaw94, yaw93, yaw92));
               this.getMovement2(yaw95[0], yaw95[1]);
            }
         }
      }
   }

   @Override
   protected int createColor5() {
      return 114514;
   }

   public Vec3d computeVector7(Vec3d vec) {
      Vec3d vector82 = client.player.getPos();
      if (!this.isVector6(vec, vector82)) {
         return vec;
      }

      for (int vector83 = -1; vector83 <= 1; vector83++) {
         for (int vector84 = -1; vector84 <= 1; vector84++) {
            double vector85 = vector83;
            double vector86 = vector84;
            double vector87 = vector85;
            Vec3d vector88 = vec.add(vector87, 0.5, vector86);
            if (!this.isVector6(vector88, vector82)) {
               return vector88;
            }
         }
      }

      return null;
   }

   public boolean isVector6(Vec3d vec, Vec3d vector89) {
      ClientWorld vector90 = client.world;
      RaycastContext raycastContext = new RaycastContext(vec, vector89, ShapeType.COLLIDER, FluidHandling.NONE, client.player);
      boolean isEvent222;
      if (vector90.raycast(raycastContext).getType() == Type.BLOCK) {
         isEvent222 = true;
      } else {
         isEvent222 = false;
      }

      return isEvent222;
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (client.world != null && client.player != null) {
         Packet event1149 = sendImmediatelyEvent.getPacket();
         if (event1149 instanceof EntityHandler && ((EntityHandler)event1149).createPacket() == EntityInteractType.ATTACK) {
            this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
         }
      }
   }

   @EventListener(priority = -99)
   public void onTick_Pre(Tick_PreEvent tickPreEvent) {
      if (!Bootstrap.isMouse() || !BaritoneUtils.isMovement7()) {
         if (HitResultWorldHelper.getInstance().isSetting12() && !this.list.isEmpty()) {
            client.player.input.movementForward = 1.0F;
            client.player.input.movementSideways = 0.0F;
            if ((Boolean)this.autoSprint.getValue()) {
               client.player.setSprinting(true);
            }
         }
      }
   }

   public boolean isSprint() {
      boolean prevIsSprint;
      if (this.isEnabled() && !this.list.isEmpty()) {
         prevIsSprint = true;
      } else {
         prevIsSprint = false;
      }

      return prevIsSprint;
   }

   boolean isEntity12(Entity friend69) {
      ClientPlayerEntity entity65 = client.player;
      if (!friend69.equals(entity65)) {
         Entity entity66 = client.cameraEntity;
         if (!friend69.equals(entity66)) {
            if (friend69 instanceof PlayerEntity) {
               if (((PlayerEntity)friend69).isDead()) {
                  return false;
               }

               if (!((PlayerEntity)friend69).isAlive()) {
                  return false;
               }

               if (((PlayerEntity)friend69).isCreative()) {
                  return false;
               }

               Vec3d friend70 = client.player.getEyePos();
               Vec3d vec = ((PlayerEntity)friend69).getPos();
               if (friend70.distanceTo(vec) > (Double)this.numberSetting1.getValue()) {
                  return false;
               }

               if ((Boolean)this.ignoreNakeds.getValue() && WorldUtils.isEntity2((PlayerEntity)friend69)) {
                  return false;
               }

               boolean isFriend17;
               if (!(Boolean)this.booleanSetting1_1.getValue() && Managers.friendManager.isColor21((PlayerEntity)friend69)) {
                  isFriend17 = false;
               } else {
                  isFriend17 = true;
               }

               return isFriend17;
            }

            return false;
         }
      }

      return false;
   }

   private boolean isEntity13(PlayerEntity entity67) {
      ItemStack entity68 = entity67.getMainHandStack();
      Item entity69 = Items.SHIELD;
      if (!entity68.isOf(entity69)) {
         entity68 = entity67.getOffHandStack();
         Item yaw96 = Items.SHIELD;
         if (!entity68.isOf(yaw96)) {
            return false;
         }
      }

      return true;
   }

   private Vec3d computeYaw7(PlayerEntity yaw97) {
      Vec3d vec = RotationUtils.createVector30(0.0F, yaw97.getYaw());
      Vec3d yaw98 = createVector37(-vec.x, -vec.z);
      return yaw98.lengthSquared() == 0.0 ? Vec3d.ZERO : yaw98.normalize().multiply(0.8);
   }

   private Boolean isAttackDelayVisible() {
      boolean currentIsYaw;
      if (this.mode.getValue() == FollowerNormalMaceMode.oldMOVEMENT) {
         currentIsYaw = true;
      } else {
         currentIsYaw = false;
      }

      return currentIsYaw;
   }

   private Boolean isFallDistanceVisible() {
      boolean isDistance21;
      if (this.mode.getValue() == FollowerNormalMaceMode.oldMOVEMENT) {
         isDistance21 = true;
      } else {
         isDistance21 = false;
      }

      return isDistance21;
   }

   private static Vec3d createVector37(double vector91, double vector92) {
      return new Vec3d(vector91, 0.0, vector92);
   }
}
