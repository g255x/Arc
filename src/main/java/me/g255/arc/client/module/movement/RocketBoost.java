package me.g255.arc.client.module.movement;

import java.util.Iterator;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.TickEvent;
import me.g255.arc.client.event.movement.ElytraVelocityEvent;
import me.g255.arc.client.event.movement.TravelHeadEvent;
import me.g255.arc.client.event.player.GetRotationVectorHookEvent;
import me.g255.arc.client.mixin.FireworkRocketEntityMixin;
import me.g255.arc.client.model.movement.RocketBoostNormalDirectMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.movement.MovementState;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class RocketBoost extends ClientModule {
   private static RocketBoost INSTANCE;
   Setting mode = this.registerSetting(new EnumSetting("Mode", "mode", RocketBoostNormalDirectMode.Normal, RocketBoostNormalDirectMode.values()));
   Setting numberSetting1 = this.registerSetting(new NumberSetting("DirectSpeed", ":)", 0.0F, 1.7F, 5.0F, this::isNumberSetting1Visible));
   Setting numberSetting2 = this.registerSetting(new NumberSetting("Accelerate", ":0", 0.0F, 1.5F, 10.0F, this::isNumberSetting2Visible));
   Setting compensation = this.registerSetting(new NumberSetting("YSpeed", ":(", 0.0F, 8.0F, 10.0F, this::isCompensationVisible));
   Setting velocity = this.registerSetting(new NumberSetting("Compensation", ":>", 0.0F, 0.01F, 0.05F, this::isVelocityVisible));
   Setting baseSpeed = this.registerSetting(new NumberSetting("BaseSpeed", "offset * baseSpeed + (offset * speed - velocity) * factor", 0.0F, 0.1F, 5.0F, this::isBaseSpeedVisible));
   Setting speed = this.registerSetting(new NumberSetting("Speed", "offset * baseSpeed + (offset * speed - velocity) * factor", 0.0F, 1.5F, 5.0F, this::isSpeedVisible));
   Setting factor = this.registerSetting(new NumberSetting("Factor", "offset * baseSpeed + (offset * speed - velocity) * factor", 0.0F, 0.5F, 5.0F, this::isFactorVisible));
   Vec3d vec = Vec3d.ZERO;
   private static final double setting80 = 0.01;

   public RocketBoost() {
      super("RocketBoost", "Allows you to change the acceleration of your firework", ModuleCategory.MOVEMENT);
      INSTANCE = this;
   }

   public static RocketBoost createSetting79() {
      return INSTANCE;
   }

   @EventListener
   public void onTravelHead(TravelHeadEvent travelHeadEvent) {
      if (this.mode.getValue() == RocketBoostNormalDirectMode.MOVEMENT8 && this.isVector5() && client.player.isFallFlying()) {
         double setting555 = ((Float)this.numberSetting1.getValue()).floatValue();
         Vec3d setting556 = this.createEvent48().multiply(setting555);
         client.player.setVelocity(setting556);
      }
   }

   @EventListener(priority = -99999)
   public void setSetting7(MovementState unidentifiedHelper20) {
      double setting557 = unidentifiedHelper20.getAmount26() - client.player.lastX;
      double setting558 = unidentifiedHelper20.getAmount27() - client.player.lastBaseY;
      double setting559 = setting557;
      this.vec = new Vec3d(setting559, setting558, unidentifiedHelper20.getAmount28() - client.player.lastZ);
   }

   public Vec3d createEvent50(Vec3d setting560, Vec3d event1215) {
      if (!(setting560.lengthSquared() < 1.0E-6)) {
         Vec3d setting561 = this.vec;
         Vec3d setting562 = createVector17(client.player, setting561, event1215);
         Vec3d setting563 = createEvent49(client.player.lastPitch, client.player.lastYaw);
         Vec3d setting564 = event1215.normalize();
         Vec3d setting565 = setting563.normalize();
         double setting566 = Math.min(-0.05, setting564.getX()) + Math.min(-0.05, setting565.getX());
         double setting567 = Math.min(-0.05, setting564.getY()) + Math.min(-0.05, setting565.getY());
         double setting568 = Math.min(-0.05, setting564.getZ()) + Math.min(-0.05, setting565.getZ());
         double setting569 = Math.max(0.05, setting564.getX()) + Math.max(0.05, setting565.getX());
         double setting570 = Math.max(0.05, setting564.getY()) + Math.max(0.05, setting565.getY());
         double setting571 = Math.max(0.05, setting564.getZ()) + Math.max(0.05, setting565.getZ());
         double setting572 = Math.min(((Float)this.numberSetting2.getValue()).floatValue(), setting560.length());
         setting566 *= setting572;
         setting569 *= setting572;
         setting567 *= setting572;
         setting570 *= setting572;
         setting568 *= setting572;
         setting571 *= setting572;
         setting566 = Math.max(-setting572, setting566);
         setting569 = Math.min(setting572, setting569);
         setting567 = Math.max(-setting572, setting567);
         setting570 = Math.min(setting572, setting570);
         setting568 = Math.max(-setting572, setting568);
         setting571 = Math.min(setting572, setting571);
         double amount91 = Math.min(0.0, setting566 - setting561.x);
         double amount92 = Math.max(0.0, setting569 - setting561.x);
         double index180 = Math.min(0.0, setting567 - setting561.y);
         double index181 = Math.max(0.0, setting570 - setting561.y);
         double index182 = Math.min(0.0, setting568 - setting561.z);
         double velocity44 = Math.max(0.0, setting571 - setting561.z);
         double velocity45 = setting562.x + amount91 - 0.0;
         double velocity46 = setting562.x + amount92 + 0.0;
         double velocity47 = setting562.y + index180;
         double velocity48 = setting562.y + index181;
         double velocity49 = setting562.z + index182 - 0.0;
         double velocity50 = setting562.z + velocity44 + 0.0;
         if (velocity48 > 1.0E-6) {
            double velocity51 = setting560.length();
            if (setting560.horizontalLength() < 0.04 * setting560.y) {
               ClientPlayerEntity velocity52 = client.player;
               double velocity53 = (velocity51 + ((Float)this.velocity.getValue()).floatValue()) / velocity51;
               double velocity54 = createVector17(velocity52, setting560.multiply(velocity53), event1215).y;
               velocity48 = Math.max(velocity48, velocity54);
            }
         }

         double velocity55;
         double velocity56;
         double velocity57;
         double velocity58;
         double velocity59;
         double amount93;
         label66: {
            label65: {
               label64: {
                  label63: {
                     label62: {
                        label61: {
                           velocity59 = setting560.x;
                           velocity55 = setting560.y;
                           amount93 = setting560.z;
                           velocity56 = 0.0;
                           velocity57 = 0.0;
                           velocity58 = 0.0;
                           if (!(velocity59 > 0.0)) {
                              if (!(velocity59 < 0.0)) {
                                 if (!(velocity55 > 0.0)) {
                                    if (!(velocity55 < 0.0)) {
                                       if (!(amount93 > 0.0)) {
                                          if (!(amount93 < 0.0)) {
                                             Math.max(0.0, Math.max(0.0, 0.0));
                                             return null;
                                          }
                                          break label65;
                                       }
                                       break label64;
                                    }
                                    break label62;
                                 }
                                 break label61;
                              }

                              velocity56 = velocity59 / velocity45;
                           } else {
                              velocity56 = velocity59 / velocity46;
                           }

                           if (!(velocity55 > 0.0)) {
                              if (!(velocity55 < 0.0)) {
                                 break label63;
                              }
                              break label62;
                           }
                        }

                        velocity57 = velocity55 / velocity48;
                        break label63;
                     }

                     velocity57 = velocity55 / velocity47;
                  }

                  if (!(amount93 > 0.0)) {
                     if (!(amount93 < 0.0)) {
                        break label66;
                     }
                     break label65;
                  }
               }

               velocity58 = amount93 / velocity50;
               break label66;
            }

            velocity58 = amount93 / velocity49;
         }

         double vector93 = Math.max(velocity56, Math.max(velocity57, velocity58));
         if (!(vector93 < 1.0E-6)) {
            Vec3d vector94 = createVector17(client.player, setting560, event1215);
            double vector95 = setting560.length() / vector94.length();
            if (!(vector93 >= vector95)) {
               double vector96 = 1.0 / vector93;
               Vec3d vector97 = setting560.multiply(vector96);
               return (Float)this.compensation.getValue() == 0.0F
                  ? vector97
                  : getVector6(vector97, velocity59, velocity55, amount93, velocity45, velocity46, velocity47, velocity48, velocity49, velocity50, ((Float)this.compensation.getValue()).floatValue());
            } else {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static Vec3d getVector6(
      Vec3d vector98, double vector99, double vector100, double vector101, double vector102, double vector103, double vector104, double vector105, double vector106, double vector107, double vector108
   ) {
      double vector109;
      if (vector108 > 0.0 && Double.isFinite(vector108)) {
         vector109 = vector108;
      } else {
         vector109 = Double.MAX_VALUE;
      }

      double vector110 = vector98.x;
      double vector111 = createEvent47(vector99, vector102, vector103, vector110, Double.MAX_VALUE);
      vector110 = vector98.y;
      double vector112 = createEvent47(vector100, vector104, vector105, vector110, vector109);
      vector110 = vector98.z;
      return new Vec3d(vector111, vector112, createEvent47(vector101, vector106, vector107, vector110, Double.MAX_VALUE));
   }

   private static double createEvent47(double event1216, double event1217, double event1218, double event1219, double event1220) {
      if (event1216 > 0.0) {
         return Math.max(event1219, Math.min(event1218 - 0.01, event1220));
      } else {
         return event1216 < 0.0 ? Math.min(event1219, Math.max(event1217 + 0.01, -event1220)) : event1219;
      }
   }

   @EventListener
   public void onElytraVelocity(ElytraVelocityEvent elytraVelocityEvent) {
      if (this.mode.getValue() == RocketBoostNormalDirectMode.MOVEMENT8 && this.isVector5()) {
         elytraVelocityEvent.cancel();
         Vec3d setting573 = this.createEvent48();
         double setting574 = ((Float)this.numberSetting1.getValue()).floatValue();
         Vec3d setting575 = setting573.multiply(setting574);
         Vec3d setting576 = this.createEvent50(setting575, setting573);
         if (setting576 != null) {
            client.player.setVelocity(setting576);
         }
      }
   }

   @EventListener
   public void setSetting6(TickEvent tickEvent) {
      tickEvent.cancel();
      int setting577;
      if ((setting577 = ((RocketBoostNormalDirectMode)this.mode.getValue()).ordinal()) != 0) {
         if (setting577 != 1) {
            if (setting577 == 2) {
               tickEvent.getValue64(0.0, 0.0, 0.0);
            }
         } else {
            Vec3d setting578 = this.createEvent48();
            double setting579 = ((Float)this.numberSetting1.getValue()).floatValue();
            Vec3d setting580 = client.player.getVelocity();
            Vec3d setting581 = setting578.multiply(setting579);
            tickEvent.getValue64(setting581.x - setting580.x, setting581.y - setting580.y, setting581.z - setting580.z);
         }
      } else {
         Vec3d setting582 = this.createEvent48();
         double setting583 = ((Float)this.speed.getValue()).floatValue();
         double setting584 = ((Float)this.factor.getValue()).floatValue();
         double setting585 = ((Float)this.baseSpeed.getValue()).floatValue();
         Vec3d setting586 = client.player.getVelocity();
         tickEvent.getValue64(
            setting582.x * setting585 + (setting582.x * setting583 - setting586.x) * setting584,
            setting582.y * setting585 + (setting582.y * setting583 - setting586.y) * setting584,
            setting582.z * setting585 + (setting582.z * setting583 - setting586.z) * setting584
         );
      }
   }

   private Vec3d createEvent48() {
      GetRotationVectorHookEvent getRotationVectorHookEvent = new GetRotationVectorHookEvent(client.player, client.player.getYaw(), client.player.getPitch());
      EventBusImpl.INSTANCE.computeEvent2(getRotationVectorHookEvent);
      return getRotationVectorHookEvent.isCancelled() ? getRotationVectorHookEvent.createEvent73() : client.player.getRotationVector();
   }

   public static Vec3d createEvent49(float event1221, float event1222) {
      float event1223 = event1221 * (float) (Math.PI / 180.0);
      float event1224 = -event1222 * (float) (Math.PI / 180.0);
      float event1225 = MathHelper.cos(event1224);
      float event1226 = MathHelper.sin(event1224);
      float event1227 = MathHelper.cos(event1223);
      float event1228 = MathHelper.sin(event1223);
      return new Vec3d(event1226 * event1227, -event1228, event1225 * event1227);
   }

   public static double createVelocity3(ClientPlayerEntity velocity60) {
      if (velocity60.getVelocity().y <= 0.0) {
         RegistryEntry registryEntry = StatusEffects.SLOW_FALLING;
         if (velocity60.hasStatusEffect(registryEntry)) {
            return Math.min(velocity60.getFinalGravity(), 0.01);
         }
      }

      return velocity60.getFinalGravity();
   }

   public static float createVelocity4(Vec3d velocity61) {
      return (float)Math.toDegrees(Math.asin(-velocity61.y));
   }

   public static Vec3d createVector17(ClientPlayerEntity vector113, Vec3d vector114, Vec3d vector115) {
      float vector116 = createVelocity4(vector115) * (float) (Math.PI / 180.0);
      double vector117 = Math.sqrt(vector115.x * vector115.x + vector115.z * vector115.z);
      double vector118 = vector114.horizontalLength();
      double vector119 = createVelocity3(vector113);
      double vector120 = MathHelper.square(Math.cos(vector116));
      double vector121 = vector114.y + vector119 * (vector120 * 0.75 - 1.0);
      Vec3d vector122 = new Vec3d(vector114.x, vector121, vector114.z);
      if (vector121 < 0.0 && vector117 > 0.0) {
         double vector123 = vector121 * -0.1 * vector120;
         Vec3d vector124 = vector122;
         double vector125 = vector115.x * vector123 / vector117;
         double vector126 = vector115.z * vector123 / vector117;
         double vector127 = vector125;
         vector122 = vector124.add(vector127, vector123, vector126);
      }

      if (vector116 < 0.0F && vector117 > 0.0) {
         double vector128 = vector118 * -MathHelper.sin(vector116) * 0.04;
         Vec3d vector129 = vector122;
         double vector130 = -vector115.x * vector128 / vector117;
         double vector131 = vector128 * 3.2;
         double vector132 = -vector115.z * vector128 / vector117;
         double vector133 = vector131;
         double vector134 = vector130;
         vector122 = vector129.add(vector134, vector133, vector132);
      }

      if (vector117 > 0.0) {
         double vector135 = vector118 / vector117;
         Vec3d vector136 = vector122;
         double vector137 = (vector115.x * vector135 - vector122.x) * 0.1;
         double vector138 = (vector115.z * vector135 - vector122.z) * 0.1;
         double vector139 = vector137;
         vector122 = vector136.add(vector139, 0.0, vector138);
      }

      return vector122.multiply(0.99, 0.98, 0.99);
   }

   private boolean isVector5() {
      Iterator entity70 = client.world.getEntities().iterator();

      while (entity70.hasNext()) {
         Entity entity71 = (Entity)entity70.next();
         if (entity71 instanceof FireworkRocketEntity
            && ((FireworkRocketEntityMixin)entity71).hookWasShotByEntity()
            && ((FireworkRocketEntityMixin)entity71).hookGetShooter() == client.player) {
            return true;
         }
      }

      return false;
   }

   private Boolean isFactorVisible() {
      boolean newIsSpeed;
      if (this.mode.getValue() == RocketBoostNormalDirectMode.Normal) {
         newIsSpeed = true;
      } else {
         newIsSpeed = false;
      }

      return newIsSpeed;
   }

   private Boolean isSpeedVisible() {
      boolean oldIsSpeed;
      if (this.mode.getValue() == RocketBoostNormalDirectMode.Normal) {
         oldIsSpeed = true;
      } else {
         oldIsSpeed = false;
      }

      return oldIsSpeed;
   }

   private Boolean isBaseSpeedVisible() {
      boolean nextIsVelocity;
      if (this.mode.getValue() == RocketBoostNormalDirectMode.Normal) {
         nextIsVelocity = true;
      } else {
         nextIsVelocity = false;
      }

      return nextIsVelocity;
   }

   private Boolean isVelocityVisible() {
      boolean targetIsVelocity;
      if (this.mode.getValue() == RocketBoostNormalDirectMode.MOVEMENT8) {
         targetIsVelocity = true;
      } else {
         targetIsVelocity = false;
      }

      return targetIsVelocity;
   }

   private Boolean isCompensationVisible() {
      boolean isSetting164;
      if (this.mode.getValue() == RocketBoostNormalDirectMode.MOVEMENT8) {
         isSetting164 = true;
      } else {
         isSetting164 = false;
      }

      return isSetting164;
   }

   private Boolean isNumberSetting2Visible() {
      boolean isSetting165;
      if (this.mode.getValue() == RocketBoostNormalDirectMode.MOVEMENT8) {
         isSetting165 = true;
      } else {
         isSetting165 = false;
      }

      return isSetting165;
   }

   private Boolean isNumberSetting1Visible() {
      boolean isSetting166;
      if (this.mode.getValue() != RocketBoostNormalDirectMode.Direct && this.mode.getValue() != RocketBoostNormalDirectMode.MOVEMENT8) {
         isSetting166 = false;
      } else {
         isSetting166 = true;
      }

      return isSetting166;
   }
}
