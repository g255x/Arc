package me.g255.arc.client.module.movement;

import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.block.AbstractBlock.AbstractBlockState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.mixin.PlayerMoveC2SPacketMixin;
import me.g255.arc.client.model.movement.FlightNormalPacketMode;
import me.g255.arc.client.model.movement.FlightOption;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.movement.MovementUtils;
import me.g255.arc.client.utils.world.DirectionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Flight extends ClientModule {
   private static Flight INSTANCE;
   Setting mode = this.registerSetting(new EnumSetting("Mode", "The mode for vanilla flight", FlightOption.firstMOVEMENT, FlightOption.values()));
   Setting speed = this.registerSetting(new NumberSetting("Speed", "The horizontal flight speed", 0.1F, 2.5F, 10.0F));
   Setting verticalSpeed = this.registerSetting(new NumberSetting("VerticalSpeed", "The vertical flight speed", 0.1F, 1.0F, 5.0F));
   Setting antiKick = this.registerSetting(new EnumSetting("AntiKick", "Prevents vanilla flight detection", FlightNormalPacketMode.NORMAL, FlightNormalPacketMode.values()));
   Setting accelerate = this.registerSetting(new BooleanSetting("Accelerate", "Accelerate as you fly", false));
   Setting accelerateSpeed = this.registerSetting(new NumberSetting("AccelerateSpeed", "Speed to accelerate as", 0.01F, 0.2F, 1.0F, this::isAccelerateSpeedVisible));
   Setting maxSpeed = this.registerSetting(new NumberSetting("MaxSpeed", "Max speed to acceleratee to", 1.0F, 5.0F, 10.0F, this::isMaxSpeedVisible));
   private double module76;
   private double module77;
   private boolean isSetting67;
   private int setting77;
   private boolean isSetting69;
   public static boolean isSetting68;

   public Flight() {
      super("Flight", "Allows the player to fly in survival", ModuleCategory.MOVEMENT);
      INSTANCE = this;
   }

   public static Flight getMovement() {
      return INSTANCE;
   }

   @Override
   public String getModuleInfo() {
      return DirectionUtils.getWorld2((Enum)this.mode.getValue());
   }

   @Override
   public void onDisable() {
      if (this.mode.getValue() == FlightOption.tempMOVEMENT) {
         this.setSpeed3();
      }

      this.module76 = 0.0;
   }

   @Override
   public void enable() {
      if (this.mode.getValue() == FlightOption.tempMOVEMENT) {
         this.setSpeed4();
      }

      this.isSetting69 = false;
   }

   @EventListener
   public void getEvent33(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if ((Boolean)this.accelerate.getValue()) {
         if (!MovementUtils.isSlot17() || client.player.horizontalCollision) {
            this.module76 = 0.0;
         }

         this.module76 = this.module76 + ((Float)this.accelerateSpeed.getValue()).floatValue();
         if (this.module76 > ((Float)this.maxSpeed.getValue()).floatValue()) {
            this.module76 = ((Float)this.maxSpeed.getValue()).floatValue();
         }
      } else {
         this.module76 = ((Float)this.speed.getValue()).floatValue();
      }

      FlightOption speed6 = (FlightOption)this.mode.getValue();
      FlightOption flightOption = FlightOption.tempMOVEMENT;
      if (speed6.equals(flightOption)) {
         this.setSpeed3();
         PlayerAbilities playerAbilities = client.player.getAbilities();
         float packet258 = (float)(this.module76 * 0.05F);
         playerAbilities.setFlySpeed(packet258);
      } else {
         this.setSpeed4();
      }

      label56: {
         label69: {
            if (this.isSetting67) {
               this.setting77++;
               if (this.setting77 >= 20) {
                  if (this.antiKick.getValue() == FlightNormalPacketMode.PACKET) {
                     this.isSetting69 = true;
                  } else if (this.antiKick.getValue() == FlightNormalPacketMode.NORMAL) {
                     ClientPlayerEntity packet259 = client.player;
                     double packet260 = client.player.getX();
                     double packet261 = client.player.getY() - 0.0313;
                     double packet262 = client.player.getZ();
                     double packet263 = packet261;
                     double packet264 = packet260;
                     packet259.setPosition(packet264, packet263, packet262);
                     if (this.mode.getValue() == FlightOption.tempMOVEMENT) {
                        this.setSpeed4();
                        Managers.playerStateManager.setEvent22(0.0);
                        this.setting77 = 0;
                        this.isSetting67 = false;
                        if (this.mode.getValue() != FlightOption.firstMOVEMENT) {
                           return;
                        }

                        Managers.playerStateManager.setEvent22(0.0);
                        if (client.options.jumpKey.isPressed()) {
                        }
                        break label69;
                     }
                  }

                  this.setting77 = 0;
                  this.isSetting67 = false;
               }
            }

            if (this.mode.getValue() != FlightOption.firstMOVEMENT) {
               return;
            }

            Managers.playerStateManager.setEvent22(0.0);
            if (client.options.jumpKey.isPressed()) {
               Managers.playerStateManager.setEvent22(((Float)this.verticalSpeed.getValue()).floatValue());
               break label56;
            }
         }

         if (client.options.sneakKey.isPressed()) {
            Managers.playerStateManager.setEvent22(-(Float)this.verticalSpeed.getValue());
         }
      }

      this.module76 = Math.max(this.module76, 0.2873F);
      float speed7 = client.player.input.movementForward;
      float event1140 = client.player.input.movementSideways;
      float event1141 = client.player.getYaw();
      if (speed7 == 0.0F && event1140 == 0.0F) {
         Managers.playerStateManager.setEvent23(0.0, 0.0);
      } else {
         double event1142 = Math.cos(Math.toRadians(event1141 + 90.0F));
         double event1143 = Math.sin(Math.toRadians(event1141 + 90.0F));
         Managers.playerStateManager.setEvent23(speed7 * this.module76 * event1142 + event1140 * this.module76 * event1143, speed7 * this.module76 * event1143 - event1140 * this.module76 * event1142);
      }
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (client.player != null) {
         Packet event1144 = sendImmediatelyEvent.getPacket();
         if (event1144 instanceof PlayerMoveC2SPacket && this.antiKick.getValue() != FlightNormalPacketMode.targetPACKET) {
            double event1145 = ((PlayerMoveC2SPacket)event1144).getY(Double.NaN);
            if (!Double.isNaN(event1145)) {
               if (this.isSetting69) {
                  ((PlayerMoveC2SPacketMixin)((PlayerMoveC2SPacket)event1144)).hookSetY(this.module77 - 0.04);
                  this.isSetting69 = false;
                  return;
               }

               this.isSetting67 = this.isEvent13((PlayerMoveC2SPacket)event1144);
               this.module77 = event1145;
               return;
            }

            if (this.isSetting69) {
               Object packet265;
               if (((PlayerMoveC2SPacket)event1144).changesLook()) {
                  packet265 = new Full(
                     client.player.getX(),
                     client.player.getY() - 0.04,
                     client.player.getZ(),
                     client.player.getYaw(),
                     client.player.getPitch(),
                     ((PlayerMoveC2SPacket)event1144).isOnGround()
                  );
               } else {
                  packet265 = new PositionAndOnGround(
                     client.player.getX(), client.player.getY() - 0.04, client.player.getZ(), ((PlayerMoveC2SPacket)event1144).isOnGround()
                  );
               }

               sendImmediatelyEvent.cancel();
               Managers.serverManager.computePacket7((PlayerMoveC2SPacket)packet265);
               this.isSetting69 = false;
            }
         }
      }
   }

   private boolean isEvent13(PlayerMoveC2SPacket playerMoveC2SPacket) {
      double event1146 = client.player.getY();
      boolean isEvent221;
      if (MathHelper.clamp(playerMoveC2SPacket.getY(event1146), -2.0E7, 2.0E7) - this.module77 >= -0.03125 && !client.player.groundCollision && this.isPacket12(client.player)) {
         isEvent221 = true;
      } else {
         isEvent221 = false;
      }

      return isEvent221;
   }

   private boolean isPacket12(Entity packet266) {
      Box box = packet266.getBoundingBox().expand(0.0625).stretch(0.0, -0.55, 0.0);
      Stream box30 = packet266.getWorld().getStatesInBox(box);
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object box31) {
            return ((AbstractBlockState)box31).isAir();
         }
      };
      return box30.allMatch(predicate);
   }

   private void setSpeed3() {
      client.player.getAbilities().allowFlying = true;
      client.player.getAbilities().flying = true;
   }

   private void setSpeed4() {
      if (!client.player.isCreative()) {
         client.player.getAbilities().allowFlying = false;
      }

      client.player.getAbilities().flying = false;
      client.player.getAbilities().setFlySpeed(0.05F);
   }

   private Boolean isMaxSpeedVisible() {
      return (Boolean)this.accelerate.getValue();
   }

   private Boolean isAccelerateSpeedVisible() {
      return (Boolean)this.accelerate.getValue();
   }
}
