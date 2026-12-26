package me.g255.arc.client.module.combat;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.TargetPriority;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.combat.TargetUtils;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoSpear extends Multitask {
   private static AutoSpear INSTANCE;
   private final List list = new ArrayList();
   private final Stopwatch stopwatch = new StopwatchImpl();
   Setting sortPriority = this.registerSetting(new EnumSetting("SortPriority", "How to filter targets within range", TargetPriority.ClosestAngle, TargetPriority.values()));
   Setting range = this.registerSetting(new NumberSetting("Range", "The maximum range the entity can be to attack it", 0.0, 40.0, 300.0));
   Setting predictTicks = this.registerSetting(new NumberSetting("PredictTicks", "Lead target ticks ahead", 0.0, 2.0, 10.0));
   Setting spearRange = this.registerSetting(new NumberSetting("SpearRange", "Spear range", 0.0, 5.0, 10.0));
   Setting minPitch = this.registerSetting(new NumberSetting("MinPitch", "Min pitch", 0.0F, 30.0F, 90.0F));
   Setting pullTime = this.registerSetting(new NumberSetting("PullTime", "Pull time", 0, 400, 2000));
   Setting antiSpear = this.registerSetting(new BooleanSetting("AntiSpear", "I dont know is this useful", false));
   Setting minHeight = this.registerSetting(new NumberSetting("MinHeight", "Min height to avoid", -10.0F, 2.0F, 20.0F));
   Setting avoidPitch = this.registerSetting(new NumberSetting("AvoidPitch", "Avoid pitch", 0.0F, 60.0F, 90.0F));
   Setting ignoreNakeds = this.registerSetting(new BooleanSetting("IgnoreNakeds", "Ignore players with no items", false));
   Vec3d vec;
   Vec3d setting35;

   public AutoSpear() {
      super("AutoSpear", "Follow your enemy", ModuleCategory.COMBAT, 4000);
      INSTANCE = this;
   }

   public static AutoSpear createSetting111() {
      return INSTANCE;
   }

   @EventListener
   public void createEvent61(TickEntitiesPreEvent tickEntitiesPreEvent) {
      this.list.clear();
      final AutoSpear autoSpear = this;
      TargetUtils.createTarget7(this.list, new Predicate() {
         @Override
         public boolean test(Object tickEntitiesPreEvent) {
            return autoSpear.isEntity17((Entity)tickEntitiesPreEvent);
         }
      }, (TargetPriority)this.sortPriority.getValue(), 1);
      if (!this.list.isEmpty()) {
         Iterator event767 = this.list.iterator();

         while (true) {
            if (!event767.hasNext()) {
               this.list.clear();
               break;
            }

            Object target11 = event767.next();
            float vector48 = (Float)this.minPitch.getValue();
            Vec3d vector49 = new Vec3d(
               (((Entity)target11).getX() - ((Entity)target11).prevX) * (Double)this.predictTicks.getValue(),
               (((Entity)target11).getY() - ((Entity)target11).prevY) * (Double)this.predictTicks.getValue(),
               (((Entity)target11).getZ() - ((Entity)target11).prevZ) * (Double)this.predictTicks.getValue()
            );
            Vec3d yaw35 = ((Entity)target11).getEyePos().add(vector49);
            Vec3d yaw36 = ((Entity)target11).getPos().add(vector49);
            if (this.stopwatch.hasElapsed((Number)this.pullTime.getValue())) {
               if ((Boolean)this.antiSpear.getValue() && client.player.getY() < yaw36.getY() + ((Float)this.minHeight.getValue()).floatValue()) {
                  this.setting35 = null;
                  this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
                  vector48 = (Float)this.avoidPitch.getValue();
               } else {
                  this.setting35 = null;
                  if (!this.isVector7(yaw35, client.player.getEyePos())) {
                     this.vec = yaw35;
                     if (this.vec != null) {
                        float[] yaw37 = RotationUtils.createVector24(this.vec);
                        this.getMovement2(yaw37[0], yaw37[1]);
                        Vec3d yaw38 = client.player.getEyePos();
                        if (yaw35.distanceTo(yaw38) <= (Double)this.spearRange.getValue()) {
                           this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
                        }
                        break;
                     }
                  }
               }
            }

            if (this.setting35 == null) {
               float yaw39 = RotationUtils.createVector24(yaw35)[0] - 180.0F;
               Vec3d yaw40 = null;

               label82:
               for (float yaw41 : new float[]{-1.0F, 1.0F}) {
                  for (float yaw42 = vector48; yaw42 <= 90.0F; yaw42 += 5.0F) {
                     float yaw43 = 0.0F;

                     do {
                        for (float yaw44 : new float[]{1.0F, -1.0F}) {
                           float yaw45 = yaw39 + yaw43 * yaw44;
                           float vector50 = yaw42 * yaw41;
                           double vector51 = Math.toRadians(yaw45);
                           double vector52 = Math.toRadians(vector50);
                           float vector53 = (float)(-Math.sin(vector51) * Math.cos(vector52));
                           float vector54 = (float)(-Math.sin(vector52));
                           float vector55 = (float)(-Math.cos(vector51) * Math.cos(vector52));
                           double vector56 = yaw35.x + vector53 * 15.0F;
                           double vector57 = yaw35.z + vector55 * 15.0F;
                           Vec3d vector58 = new Vec3d(vector56 + 0.3, yaw35.y + vector54 * 15.0F + 1.0, vector57 + 0.3);
                           Vec3d vector59 = new Vec3d(vector56 - 0.3, yaw36.y + vector54 * 15.0F + 1.0, vector57 - 0.3);
                           if (!this.isVector7(vector58, client.player.getEyePos())
                              && !this.isVector7(vector59, client.player.getPos())
                              && !this.isVector7(vector58, yaw35)
                              && !this.isVector7(vector59, yaw36)) {
                              yaw40 = vector58;
                              break label82;
                           }
                        }

                        yaw43 += 5.0F;
                     } while (yaw43 <= 180.0F);
                  }
               }

               this.setting35 = yaw40;
            }

            if (this.setting35 != null) {
               float[] event768 = RotationUtils.createVector24(this.setting35);
               this.getMovement2(event768[0], event768[1]);
               break;
            }
         }
      }
   }

   @EventListener
   public void createEvent62(Render3DContext render3DContext) {
      if (this.vec != null) {
         render3DContext.boxRenderer
            .computeColor18(
               new Box(this.vec.x - 0.25, this.vec.y - 0.25, this.vec.z - 0.25, this.vec.x + 0.25, this.vec.y + 0.25, this.vec.z + 0.25),
               createColor37(255, 0),
               Color.red,
               ShapeMode.Sides
            );
      }

      if (this.setting35 != null) {
         render3DContext.boxRenderer
            .computeColor18(
               new Box(this.setting35.x - 0.25, this.setting35.y - 0.25, this.setting35.z - 0.25, this.setting35.x + 0.25, this.setting35.y + 0.25, this.setting35.z + 0.25),
               createColor37(0, 255),
               Color.red,
               ShapeMode.Sides
            );
      }
   }

   @Override
   protected int createColor5() {
      return 114514;
   }

   public boolean isVector7(Vec3d vector60, Vec3d vector61) {
      ClientWorld vector62 = client.world;
      RaycastContext raycastContext = new RaycastContext(vector60, vector61, ShapeType.COLLIDER, FluidHandling.NONE, client.player);
      boolean prevIsVector;
      if (vector62.raycast(raycastContext).getType() == Type.BLOCK) {
         prevIsVector = true;
      } else {
         prevIsVector = false;
      }

      return prevIsVector;
   }

   public static boolean isEntity16() {
      boolean prevIsEntity;
      if (INSTANCE != null && INSTANCE.isEnabled() && !INSTANCE.list.isEmpty()) {
         prevIsEntity = true;
      } else {
         prevIsEntity = false;
      }

      return prevIsEntity;
   }

   boolean isEntity17(Entity friend19) {
      ClientPlayerEntity entity33 = client.player;
      if (!friend19.equals(entity33)) {
         Entity entity34 = client.cameraEntity;
         if (!friend19.equals(entity34)) {
            if (friend19 instanceof PlayerEntity) {
               if (((PlayerEntity)friend19).isDead()) {
                  return false;
               }

               if (!((PlayerEntity)friend19).isAlive()) {
                  return false;
               }

               if (((PlayerEntity)friend19).isCreative()) {
                  return false;
               }

               Vec3d friend20 = client.player.getEyePos();
               Vec3d friend21 = ((PlayerEntity)friend19).getPos();
               if (friend20.distanceTo(friend21) > (Double)this.range.getValue()) {
                  return false;
               }

               if ((Boolean)this.ignoreNakeds.getValue() && WorldUtils.isEntity2((PlayerEntity)friend19)) {
                  return false;
               }

               boolean currentIsFriend;
               if (!Managers.friendManager.isColor21((PlayerEntity)friend19)) {
                  currentIsFriend = true;
               } else {
                  currentIsFriend = false;
               }

               return currentIsFriend;
            }

            return false;
         }
      }

      return false;
   }

   private static Color createColor37(int color110, int color111) {
      return new Color(color110, color111, 0, 150);
   }
}
