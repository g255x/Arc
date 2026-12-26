package me.g255.arc.client.module.movement;

import java.util.Iterator;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.UnknownEvent3;
import me.g255.arc.client.event.movement.MoveEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.movement.SpeedStrafeStrafeStrictMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.misc.Timer;
import me.g255.arc.client.module.player.Freecam;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.combat.RoundingUtils;
import me.g255.arc.client.utils.movement.MovementUtils;
import me.g255.arc.client.utils.world.DirectionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Speed extends ClientModule {
   private static final float module87 = 159.077F;
   private static Speed INSTANCE;
   Setting mode = this.registerSetting(new EnumSetting("Mode", "Speed mode", SpeedStrafeStrafeStrictMode.STRAFE, SpeedStrafeStrafeStrictMode.values()));
   Setting strict = this.registerSetting(new BooleanSetting("Strict", "The distance to apply collision speed", true, this::isStrictVisible));
   Setting collideSpeed = this.registerSetting(new NumberSetting("CollideSpeed", "Grim collide speed", 0.0F, 0.08F, 0.08F, this::isCollideSpeedVisible));
   Setting speed = this.registerSetting(new NumberSetting("Speed", "The speed for alternative modes", 0.1F, 4.0F, 50.0F, this::isSpeedVisible));
   Setting useTimer = this.registerSetting(new BooleanSetting("UseTimer", "Uses timer to increase acceleration", false, this::isUseTimerVisible));
   Setting module88 = this.registerSetting(new BooleanSetting("Fast", "Fast timer speed", false, this::isFastVisible));
   Setting strafeBoost = this.registerSetting(new BooleanSetting("StrafeBoost", "Uses explosion velocity to boost Strafe", false, this::isUseTimerVisible));
   Setting boostTicks = this.registerSetting(new NumberSetting("BoostTicks", "The number of ticks to boost strafe", 10, 20, 40, this::isBoostTicksVisible));
   Setting speedInWater = this.registerSetting(new BooleanSetting("SpeedInWater", "Applies speed even in water and lava", false));
   private int setting81 = 4;
   private boolean isSetting73;
   private int setting82;
   private int setting83;
   private int setting84;
   private double setting85;
   private double setting86;
   private double setting87;
   private boolean isSetting74;
   public static boolean isSetting72;

   public Speed() {
      super("Speed", "Move faster", ModuleCategory.MOVEMENT);
      INSTANCE = this;
   }

   public static Speed getSpeed3() {
      return INSTANCE;
   }

   @Override
   public String getModuleInfo() {
      return this.mode.getValue() == SpeedStrafeStrafeStrictMode.GRIM_COLLIDE ? "Grim" : DirectionUtils.getWorld2((Enum)this.mode.getValue());
   }

   @Override
   public void onDisable() {
      this.isSetting74 = Timer.createSetting108().isEnabled();
      if ((Boolean)this.useTimer.getValue() && !this.isSetting74 && this.isUseTimerVisible()) {
         Timer.createSetting108().computeSetting();
      }
   }

   @Override
   public void enable() {
      this.getSpeed2();
      if (Timer.createSetting108().isEnabled()) {
         Timer.createSetting108().createValue57();
         if (!this.isSetting74) {
            Timer.createSetting108().disable();
         }
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         this.setting84++;
         if (this.setting84 > (Integer)this.boostTicks.getValue()) {
            this.setting86 = 0.0;
         }

         double event1229 = client.player.getX() - client.player.prevX;
         double event1230 = client.player.getZ() - client.player.prevZ;
         this.setting87 = Math.sqrt(event1229 * event1229 + event1230 * event1230);
         if (this.mode.getValue() == SpeedStrafeStrafeStrictMode.GRIM_COLLIDE && MovementUtils.isSlot17()) {
            int event1231 = 0;
            Box box;
            if ((Boolean)this.strict.getValue()) {
               box = client.player.getBoundingBox();
            } else {
               box = client.player.getBoundingBox().expand(1.0);
            }

            Iterator speed13 = client.world.getEntities().iterator();

            while (speed13.hasNext()) {
               Entity speed14 = (Entity)speed13.next();
               Box speed15 = speed14.getBoundingBox();
               if (box.intersects(speed15) && this.isEvent28(speed14)) {
                  event1231++;
               }
            }

            double velocity64 = Math.toRadians(Sprint.createSetting123().getMovement5(client.player.getYaw()));
            double velocity65 = (Float)this.collideSpeed.getValue() * event1231;
            ClientPlayerEntity velocity66 = client.player;
            double velocity67 = -Math.sin(velocity64) * velocity65;
            double velocity68 = Math.cos(velocity64) * velocity65;
            double velocity69 = velocity67;
            velocity66.addVelocity(velocity69, 0.0, velocity68);
         }
      }
   }

   private boolean isEvent28(Entity event1232) {
      boolean isEvent226;
      if (event1232 != client.player && event1232 instanceof LivingEntity && !(event1232 instanceof ArmorStandEntity)) {
         isEvent226 = true;
      } else {
         isEvent226 = false;
      }

      return isEvent226;
   }

   @EventListener
   public void onMove(MoveEvent moveEvent) {
      if (client.player != null && client.world != null && moveEvent.getMovementType() == MovementType.SELF) {
         if (!MovementUtils.isSlot17()
            || Flight.getMovement().isEnabled()
            || LongJump.getJump2().isEnabled()
            || Freecam.createSetting110().isEnabled() && !Freecam.createSetting110().isModule72
            || client.player.getAbilities().flying
            || client.player.isRiding()
            || client.player.isFallFlying()
            || client.player.isHoldingOntoLadder()
            || client.player.fallDistance > 2.0F
            || (client.player.isInLava() || client.player.isTouchingWater()) && !(Boolean)this.speedInWater.getValue()) {
            this.getSpeed2();
            Timer.createSetting108().getEvent54(1.0F);
            return;
         }

         moveEvent.cancel();
         double event1233 = 1.0;
         double event1234 = 1.0;
         RegistryEntry registryEntry = StatusEffects.SPEED;
         if (client.player.hasStatusEffect(registryEntry)) {
            RegistryEntry registryEntry2 = StatusEffects.SPEED;
            double event1235 = client.player.getStatusEffect(registryEntry2).getAmplifier();
            event1233 = 1.0 + 0.2 * (event1235 + 1.0);
         }

         RegistryEntry registryEntry3 = StatusEffects.SLOWNESS;
         if (client.player.hasStatusEffect(registryEntry3)) {
            RegistryEntry registryEntry4 = StatusEffects.SLOWNESS;
            double speed16 = client.player.getStatusEffect(registryEntry4).getAmplifier();
            event1234 = 1.0 + 0.2 * (speed16 + 1.0);
         }

         double speed17 = 0.2873F * event1233 / event1234;
         float event1236 = 0.0F;
         RegistryEntry registryEntry5 = StatusEffects.JUMP_BOOST;
         if (client.player.hasStatusEffect(registryEntry5)) {
            RegistryEntry registryEntry6 = StatusEffects.JUMP_BOOST;
            event1236 = 0.0F + (client.player.getStatusEffect(registryEntry6).getAmplifier() + 1) * 0.1F;
         }

         if (this.mode.getValue() != SpeedStrafeStrafeStrictMode.STRAFE && this.mode.getValue() != SpeedStrafeStrafeStrictMode.STRAFE_B_HOP) {
            if (this.mode.getValue() != SpeedStrafeStrafeStrictMode.STRAFE_STRICT) {
               if (this.mode.getValue() == SpeedStrafeStrafeStrictMode.LOW_HOP) {
                  if (!Managers.antiCheatManager.isPosition30(100L)) {
                     return;
                  }

                  if ((Boolean)this.useTimer.getValue()) {
                     Timer.createSetting108().getEvent54(1.0888F);
                  }

                  if (RoundingUtils.createScale(client.player.getY() - (int)client.player.getY(), 3) == RoundingUtils.createScale(0.4, 3)) {
                     Managers.playerStateManager.setEvent22(0.31 + event1236);
                     moveEvent.getValue98(0.31 + event1236);
                  } else if (RoundingUtils.createScale(client.player.getY() - (int)client.player.getY(), 3) == RoundingUtils.createScale(0.71, 3)) {
                     Managers.playerStateManager.setEvent22(0.04 + event1236);
                     moveEvent.getValue98(0.04 + event1236);
                  } else if (RoundingUtils.createScale(client.player.getY() - (int)client.player.getY(), 3) == RoundingUtils.createScale(0.75, 3)) {
                     Managers.playerStateManager.setEvent22(-0.2 - event1236);
                     moveEvent.getValue98(-0.2 - event1236);
                  } else if (RoundingUtils.createScale(client.player.getY() - (int)client.player.getY(), 3) == RoundingUtils.createScale(0.55, 3)) {
                     Managers.playerStateManager.setEvent22(-0.14 + event1236);
                     moveEvent.getValue98(-0.14 + event1236);
                  } else if (RoundingUtils.createScale(client.player.getY() - (int)client.player.getY(), 3) == RoundingUtils.createScale(0.41, 3)) {
                     Managers.playerStateManager.setEvent22(-0.2 + event1236);
                     moveEvent.getValue98(-0.2 + event1236);
                  }

                  if (this.setting81 == 1) {
                     this.setting85 = 1.35F * speed17 - 0.01F;
                  } else if (this.setting81 == 2) {
                     double event1237;
                     if (this.isBox9()) {
                        event1237 = 0.2;
                     } else {
                        event1237 = 0.3999;
                     }

                     double event1238 = event1237 + event1236;
                     Managers.playerStateManager.setEvent22(event1238);
                     moveEvent.getValue98(event1238);
                     boolean isEvent227 = this.isSetting73;
                     event1237 = this.setting85;
                     double event1239;
                     if (isEvent227) {
                        event1237 = 1.5685;
                        event1239 = event1237;
                     } else {
                        event1237 = 1.3445;
                        event1239 = event1237;
                     }

                     this.setting85 = event1239 * event1237;
                  } else if (this.setting81 == 3) {
                     double player22 = 0.66 * (this.setting87 - speed17);
                     this.setting85 = this.setting87 - player22;
                     boolean isMovement8;
                     if (!this.isSetting73) {
                        isMovement8 = true;
                     } else {
                        isMovement8 = false;
                     }

                     this.isSetting73 = isMovement8;
                  } else {
                     if (client.player.isOnGround() && this.setting81 > 0) {
                        byte movement75;
                        if (MovementUtils.isSlot17()) {
                           movement75 = 1;
                        } else {
                           movement75 = 0;
                        }

                        this.setting81 = movement75;
                     }

                     this.setting85 = this.setting87 - this.setting87 / 159.077F;
                  }

                  this.setting85 = Math.max(this.setting85, speed17);
                  Vec2f vec2f = this.createMovement24((float)this.setting85);
                  moveEvent.createVector42(vec2f.x);
                  moveEvent.getValue99(vec2f.y);
                  this.setting81++;
               } else if (this.mode.getValue() == SpeedStrafeStrafeStrictMode.GAY_HOP) {
                  if (!Managers.antiCheatManager.isPosition30(100L)) {
                     this.setting81 = 1;
                     return;
                  }

                  if (this.setting81 == 1 && client.player.verticalCollision && MovementUtils.isSlot17()) {
                     this.setting85 = 1.25 * speed17 - 0.01F;
                  } else if (this.setting81 == 2 && client.player.verticalCollision && MovementUtils.isSlot17()) {
                     float event1240;
                     if (this.isBox9()) {
                        event1240 = 0.2F;
                     } else {
                        event1240 = 0.4F;
                     }

                     float event1241 = event1240 + event1236;
                     moveEvent.getValue98(event1241);
                     Managers.playerStateManager.setEvent22(event1241);
                     this.setting85 *= 2.149;
                  } else if (this.setting81 == 3) {
                     double event1242 = 0.66 * (this.setting87 - speed17);
                     this.setting85 = this.setting87 - event1242;
                  } else {
                     if (client.player.isOnGround() && this.setting81 > 0) {
                        if (1.35 * speed17 - 0.01 > this.setting85) {
                           this.setting81 = 0;
                        } else {
                           byte movement76;
                           if (MovementUtils.isSlot17()) {
                              movement76 = 1;
                           } else {
                              movement76 = 0;
                           }

                           this.setting81 = movement76;
                        }
                     }

                     this.setting85 = this.setting87 - this.setting87 / 159.077F;
                  }

                  this.setting85 = Math.max(this.setting85, speed17);
                  if (this.setting81 > 0) {
                     Vec2f vec2f2 = this.computeEvent82((float)this.setting85);
                     moveEvent.createVector42(vec2f2.x);
                     moveEvent.getValue99(vec2f2.y);
                  }

                  this.setting81++;
               } else if (this.mode.getValue() == SpeedStrafeStrafeStrictMode.V_HOP) {
                  if (!Managers.antiCheatManager.isPosition30(100L)) {
                     this.setting81 = 1;
                     return;
                  }

                  if (RoundingUtils.createScale(client.player.getY() - (int)client.player.getY(), 3) == RoundingUtils.createScale(0.4, 3)) {
                     Managers.playerStateManager.setEvent22(0.31 + event1236);
                     moveEvent.getValue98(0.31 + event1236);
                  } else if (RoundingUtils.createScale(client.player.getY() - (int)client.player.getY(), 3) == RoundingUtils.createScale(0.71, 3)) {
                     Managers.playerStateManager.setEvent22(0.04 + event1236);
                     moveEvent.getValue98(0.04 + event1236);
                  } else if (RoundingUtils.createScale(client.player.getY() - (int)client.player.getY(), 3) == RoundingUtils.createScale(0.75, 3)) {
                     Managers.playerStateManager.setEvent22(-0.2 - event1236);
                     moveEvent.getValue98(-0.2 - event1236);
                  }

                  ClientWorld world2 = client.world;
                  Box box = client.player.getBoundingBox().offset(0.0, -0.56, 0.0);
                  if (!world2.isSpaceEmpty((Entity)null, box)
                     && RoundingUtils.createScale(client.player.getY() - (int)client.player.getY(), 3) == RoundingUtils.createScale(0.55, 3)) {
                     Managers.playerStateManager.setEvent22(-0.14 + event1236);
                     moveEvent.getValue98(-0.14 + event1236);
                  }

                  if (this.setting81 != 1 || !client.player.verticalCollision || client.player.forwardSpeed == 0.0F && client.player.sidewaysSpeed == 0.0F) {
                     if (this.setting81 != 2 || !client.player.verticalCollision || client.player.forwardSpeed == 0.0F && client.player.sidewaysSpeed == 0.0F) {
                        if (this.setting81 == 3) {
                           double event1243 = 0.66 * (this.setting87 - speed17);
                           this.setting85 = this.setting87 - event1243;
                        } else {
                           if (client.player.isOnGround() && this.setting81 > 0) {
                              if (1.35 * speed17 - 0.01 > this.setting85) {
                                 this.setting81 = 0;
                              } else {
                                 byte speed18;
                                 if (MovementUtils.isSlot17()) {
                                    speed18 = 1;
                                 } else {
                                    speed18 = 0;
                                 }

                                 this.setting81 = speed18;
                              }
                           }

                           this.setting85 = this.setting87 - this.setting87 / 159.077F;
                        }
                     } else {
                        double event1244;
                        if (this.isBox9()) {
                           event1244 = 0.2;
                        } else {
                           event1244 = 0.4;
                        }

                        double event1245 = event1244 + event1236;
                        Managers.playerStateManager.setEvent22(event1245);
                        moveEvent.getValue98(event1245);
                        this.setting85 *= 2.149;
                     }
                  } else {
                     this.setting85 = 2.0 * speed17 - 0.01;
                  }

                  if (this.setting81 > 8) {
                     this.setting85 = speed17;
                  }

                  this.setting85 = Math.max(this.setting85, speed17);
                  Vec2f vec2f3 = this.computeEvent82((float)this.setting85);
                  moveEvent.createVector42(vec2f3.x);
                  moveEvent.getValue99(vec2f3.y);
                  this.setting81++;
               } else if (this.mode.getValue() == SpeedStrafeStrafeStrictMode.B_HOP) {
                  if (!Managers.antiCheatManager.isPosition30(100L)) {
                     this.setting81 = 4;
                     return;
                  }

                  if (RoundingUtils.createScale(client.player.getY() - (int)client.player.getY(), 3) == RoundingUtils.createScale(0.138, 3)) {
                     Managers.playerStateManager.setEvent22(client.player.getVelocity().y - (0.08 + event1236));
                     moveEvent.getValue98(moveEvent.getAmount48() - (0.0931 + event1236));
                     Managers.vec3dPlayerHelper.setPosition5(client.player.getY() - (0.0931 + event1236));
                  }

                  if (this.setting81 != 2 || client.player.forwardSpeed == 0.0F && client.player.sidewaysSpeed == 0.0F) {
                     if (this.setting81 == 3) {
                        double event1246 = 0.66 * (this.setting87 - speed17);
                        this.setting85 = this.setting87 - event1246;
                     } else {
                        if (client.player.isOnGround()) {
                           this.setting81 = 1;
                        }

                        this.setting85 = this.setting87 - this.setting87 / 159.077F;
                     }
                  } else {
                     double event1247;
                     if (this.isBox9()) {
                        event1247 = 0.2;
                     } else {
                        event1247 = 0.4;
                     }

                     double event1248 = event1247 + event1236;
                     Managers.playerStateManager.setEvent22(event1248);
                     moveEvent.getValue98(event1248);
                     this.setting85 *= 2.149;
                  }

                  this.setting85 = Math.max(this.setting85, speed17);
                  Vec2f vec2f4 = this.computeEvent82((float)this.setting85);
                  moveEvent.createVector42(vec2f4.x);
                  moveEvent.getValue99(vec2f4.y);
                  this.setting81++;
               } else if (this.mode.getValue() == SpeedStrafeStrafeStrictMode.VANILLA) {
                  Vec2f vec2f5 = this.computeEvent82((Float)this.speed.getValue() / 10.0F);
                  moveEvent.createVector42(vec2f5.x);
                  moveEvent.getValue99(vec2f5.y);
               }
            } else {
               if (!Managers.antiCheatManager.isPosition30(100L)) {
                  return;
               }

               if ((Boolean)this.useTimer.getValue()) {
                  if ((Boolean)this.module88.getValue()) {
                     this.setting83++;
                     if (this.setting83 > 10) {
                        this.setting83 = 0;
                     }

                     float newJump = 1.0F + this.setting83 / 100.0F;
                     Timer.createSetting108().getEvent54(Math.max(1.0F, newJump));
                  } else {
                     Timer.createSetting108().getEvent54(1.0888F);
                  }
               }

               if (this.setting81 == 1) {
                  this.setting85 = 1.35F * speed17 - 0.01F;
               } else if (this.setting81 == 2) {
                  if (client.player.input.jumping || !client.player.isOnGround()) {
                     return;
                  }

                  float event1249 = 0.39999995F + event1236;
                  moveEvent.getValue98(event1249);
                  Managers.playerStateManager.setEvent22(event1249);
                  this.setting85 *= 2.149;
               } else if (this.setting81 == 3) {
                  double event1250 = 0.66 * (this.setting87 - speed17);
                  this.setting85 = this.setting87 - event1250;
               } else {
                  ClientWorld world3 = client.world;
                  ClientPlayerEntity event1251 = client.player;
                  Box event1252 = client.player.getBoundingBox();
                  ClientPlayerEntity event1253 = client.player;
                  Box velocity70 = event1252;
                  ClientPlayerEntity velocity71 = event1251;
                  ClientWorld world4 = world3;
                  double velocity72 = event1253.getVelocity().getY();
                  world3 = world4;
                  Box velocity73 = velocity70.offset(0.0, velocity72, 0.0);
                  if ((!world3.isSpaceEmpty((Entity)velocity71, velocity73) || client.player.verticalCollision) && this.setting81 > 0) {
                     byte velocity74;
                     if (MovementUtils.isSlot17()) {
                        velocity74 = 1;
                     } else {
                        velocity74 = 0;
                     }

                     this.setting81 = velocity74;
                  }

                  this.setting85 = this.setting87 - this.setting87 / 159.077F;
               }

               this.setting82++;
               this.setting85 = Math.max(this.setting85, speed17);
               if ((Boolean)this.useTimer.getValue()) {
                  Timer.createSetting108().getEvent54(1.0888F);
               }

               double amount94 = 0.465 * event1233 / event1234;
               double amount95 = 0.44 * event1233 / event1234;
               int value105 = this.setting82;
               double amount96 = this.setting85;
               double amount97;
               if (value105 > 25) {
                  amount96 = amount94;
                  amount97 = amount96;
               } else {
                  amount96 = amount95;
                  amount97 = amount96;
               }

               this.setting85 = Math.min(amount97, amount96);
               if ((Boolean)this.strafeBoost.getValue()) {
                  this.setting85 = this.setting85 + this.setting86;
               }

               if (this.setting82 > 50) {
                  this.setting82 = 0;
               }

               Vec2f vec2f6 = this.computeEvent82((float)this.setting85);
               moveEvent.createVector42(vec2f6.x);
               moveEvent.getValue99(vec2f6.y);
               this.setting81++;
            }
         } else {
            if (!Managers.antiCheatManager.isPosition30(100L)) {
               return;
            }

            if ((Boolean)this.useTimer.getValue()) {
               Timer.createSetting108().getEvent54(1.0888F);
            }

            if (this.setting81 == 1) {
               this.setting85 = 1.35F * speed17 - 0.01F;
            } else if (this.setting81 == 2) {
               if (client.player.input.jumping || !client.player.isOnGround()) {
                  return;
               }

               float event1254;
               if (this.mode.getValue() == SpeedStrafeStrafeStrictMode.STRAFE_B_HOP) {
                  event1254 = 0.4F;
               } else {
                  event1254 = 0.39999995F;
               }

               float event1255 = event1254 + event1236;
               moveEvent.getValue98(event1255);
               Managers.playerStateManager.setEvent22(event1255);
               double event1256 = this.setting85;
               Object event1257 = this.mode.getValue();
               SpeedStrafeStrafeStrictMode speedStrafeStrafeStrictMode = SpeedStrafeStrafeStrictMode.STRAFE_B_HOP;
               Object event1258 = event1257;
               double event1259 = event1256;
               double event1260;
               if (event1258 == speedStrafeStrafeStrictMode) {
                  event1259 = 1.535;
                  event1260 = event1259;
               } else {
                  boolean isSpeed2 = this.isSetting73;
                  event1259 = event1259;
                  if (isSpeed2) {
                     event1259 = 1.6835;
                     event1260 = event1259;
                  } else {
                     event1259 = 1.395;
                     event1260 = event1259;
                  }
               }

               this.setting85 = event1260 * event1259;
            } else if (this.setting81 == 3) {
               double oldWorld = 0.66 * (this.setting87 - speed17);
               this.setting85 = this.setting87 - oldWorld;
               boolean prevIsBox;
               if (!this.isSetting73) {
                  prevIsBox = true;
               } else {
                  prevIsBox = false;
               }

               this.isSetting73 = prevIsBox;
            } else {
               ClientWorld world5 = client.world;
               ClientPlayerEntity velocity75 = client.player;
               Box velocity76 = client.player.getBoundingBox();
               ClientPlayerEntity velocity77 = client.player;
               Box velocity78 = velocity76;
               ClientPlayerEntity velocity79 = velocity75;
               ClientWorld world6 = world5;
               double velocity80 = velocity77.getVelocity().getY();
               world5 = world6;
               Box velocity81 = velocity78.offset(0.0, velocity80, 0.0);
               if ((!world5.isSpaceEmpty((Entity)velocity79, velocity81) || client.player.verticalCollision) && this.setting81 > 0) {
                  byte velocity82;
                  if (MovementUtils.isSlot17()) {
                     velocity82 = 1;
                  } else {
                     velocity82 = 0;
                  }

                  this.setting81 = velocity82;
               }

               this.setting85 = this.setting87 - this.setting87 / 159.077F;
            }

            this.setting85 = Math.max(this.setting85, speed17);
            if ((Boolean)this.strafeBoost.getValue()) {
               this.setting85 = this.setting85 + this.setting86;
            }

            Vec2f vec2f7 = this.computeEvent82((float)this.setting85);
            moveEvent.createVector42(vec2f7.x);
            moveEvent.getValue99(vec2f7.y);
            this.setting81++;
         }
      }
   }

   public Vec2f computeEvent82(float event1261) {
      float event1262 = client.player.input.movementForward;
      float event1263 = client.player.input.movementSideways;
      float event1264 = client.player.prevYaw + (client.player.getYaw() - client.player.prevYaw) * client.getRenderTickCounter().getTickDelta(true);
      if (event1262 == 0.0F && event1263 == 0.0F) {
         return Vec2f.ZERO;
      }

      if (event1262 != 0.0F) {
         if (event1263 >= 1.0F) {
            float movement77;
            if (event1262 > 0.0F) {
               movement77 = -45.0F;
            } else {
               movement77 = 45.0F;
            }

            event1264 += movement77;
            event1263 = 0.0F;
         } else if (event1263 <= -1.0F) {
            float amount98;
            if (event1262 > 0.0F) {
               amount98 = 45.0F;
            } else {
               amount98 = -45.0F;
            }

            event1264 += amount98;
            event1263 = 0.0F;
         }

         if (event1262 > 0.0F) {
            event1262 = 1.0F;
         } else if (event1262 < 0.0F) {
            event1262 = -1.0F;
         }
      }

      float movement78 = (float)Math.cos(Math.toRadians(event1264));
      float movement79 = (float)(-Math.sin(Math.toRadians(event1264)));
      return new Vec2f(event1262 * event1261 * movement79 + event1263 * event1261 * movement78, event1262 * event1261 * movement78 - event1263 * event1261 * movement79);
   }

   public Vec2f createMovement24(float movement80) {
      float movement81 = client.player.input.movementForward;
      float movement82 = client.player.input.movementSideways;
      if (movement81 == 0.0F && movement82 == 0.0F) {
         return Vec2f.ZERO;
      }

      if (movement81 != 0.0F && movement82 != 0.0F) {
         Math.sin(Math.PI / 4);
         movement81 *= 0.70710677F;
         Math.cos(Math.PI / 4);
         movement82 *= 0.70710677F;
      }

      return new Vec2f(
         (float)(movement81 * movement80 * -Math.sin(Math.toRadians(client.player.getYaw())) + movement82 * movement80 * Math.cos(Math.toRadians(client.player.getYaw()))),
         (float)(movement81 * movement80 * Math.cos(Math.toRadians(client.player.getYaw())) - movement82 * movement80 * -Math.sin(Math.toRadians(client.player.getYaw())))
      );
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null) {
         if (channelRead0Event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            this.getSpeed2();
         }
      }
   }

   @EventListener
   public void computeSetting31(UnknownEvent3 unknownEvent3) {
      if (unknownEvent3.getSetting() == this.useTimer && unknownEvent3.getEventPhase() == EventPhase.otherEVENT && this.isUseTimerVisible()) {
         if ((Boolean)this.useTimer.getValue()) {
            this.isSetting74 = Timer.createSetting108().isEnabled();
            if (!this.isSetting74) {
               Timer.createSetting108().computeSetting();
            }
         } else if (Timer.createSetting108().isEnabled()) {
            Timer.createSetting108().createValue57();
            if (!this.isSetting74) {
               Timer.createSetting108().disable();
            }
         }
      }
   }

   public boolean isBox9() {
      ClientWorld box34 = client.world;
      ClientPlayerEntity box35 = client.player;
      Box box = client.player.getBoundingBox().offset(0.0, 0.21, 0.0);
      ClientPlayerEntity box36 = box35;
      boolean currentIsBox;
      if (!box34.isSpaceEmpty((Entity)box36, box)) {
         currentIsBox = true;
      } else {
         currentIsBox = false;
      }

      return currentIsBox;
   }

   public void getBox2() {
      boolean lastIsBox;
      if (!this.isSetting74) {
         lastIsBox = true;
      } else {
         lastIsBox = false;
      }

      this.isSetting74 = lastIsBox;
   }

   public boolean isFlag55() {
      boolean isFlag136;
      if (this.isEnabled() && (Boolean)this.useTimer.getValue()) {
         isFlag136 = true;
      } else {
         isFlag136 = false;
      }

      return isFlag136;
   }

   public void getSpeed2() {
      this.setting81 = 4;
      this.setting82 = 0;
      this.setting83 = 0;
      this.setting85 = 0.0;
      this.setting87 = 0.0;
      this.isSetting73 = false;
   }

   public boolean isUseTimerVisible() {
      boolean isSpeed3;
      if (this.mode.getValue() != SpeedStrafeStrafeStrictMode.GRIM_COLLIDE && this.mode.getValue() != SpeedStrafeStrafeStrictMode.VANILLA) {
         isSpeed3 = true;
      } else {
         isSpeed3 = false;
      }

      return isSpeed3;
   }

   private Boolean isBoostTicksVisible() {
      boolean isSpeed4;
      if (this.isUseTimerVisible() && (Boolean)this.strafeBoost.getValue()) {
         isSpeed4 = true;
      } else {
         isSpeed4 = false;
      }

      return isSpeed4;
   }

   private Boolean isFastVisible() {
      boolean isSpeed5;
      if (this.mode.getValue() == SpeedStrafeStrafeStrictMode.STRAFE_STRICT && (Boolean)this.useTimer.getValue()) {
         isSpeed5 = true;
      } else {
         isSpeed5 = false;
      }

      return isSpeed5;
   }

   private Boolean isSpeedVisible() {
      boolean isSpeed6;
      if (this.mode.getValue() == SpeedStrafeStrafeStrictMode.VANILLA) {
         isSpeed6 = true;
      } else {
         isSpeed6 = false;
      }

      return isSpeed6;
   }

   private Boolean isCollideSpeedVisible() {
      boolean isSpeed7;
      if (this.mode.getValue() == SpeedStrafeStrafeStrictMode.GRIM_COLLIDE) {
         isSpeed7 = true;
      } else {
         isSpeed7 = false;
      }

      return isSpeed7;
   }

   private Boolean isStrictVisible() {
      boolean isSpeed8;
      if (this.mode.getValue() == SpeedStrafeStrafeStrictMode.GRIM_COLLIDE) {
         isSpeed8 = true;
      } else {
         isSpeed8 = false;
      }

      return isSpeed8;
   }
}
