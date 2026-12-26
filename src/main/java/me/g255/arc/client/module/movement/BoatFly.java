package me.g255.arc.client.module.movement;

import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.block.AbstractBlock.AbstractBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.event.movement.DismountVehicleEvent;
import me.g255.arc.client.event.movement.TravelHeadEvent;
import me.g255.arc.client.event.movement.TravelPreEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.mixin.PlayerMoveC2SPacketMixin;
import me.g255.arc.client.model.movement.BoatFlyNormalPacketMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.movement.MovementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class BoatFly extends ClientModule {
   Setting numberSetting1 = this.registerSetting(new NumberSetting("Speed", "The horizontal flight speed", 0.1F, 2.5F, 10.0F));
   Setting numberSetting2 = this.registerSetting(new NumberSetting("VerticalSpeed", "The vertical flight speed", 0.1F, 1.0F, 5.0F));
   Setting normalPacketMode = this.registerSetting(new EnumSetting("AntiKick", "Prevents vanilla flight detection", BoatFlyNormalPacketMode.NORMAL, BoatFlyNormalPacketMode.values()));
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Accelerate", "Accelerate as you fly", false));
   Setting numberSetting3 = this.registerSetting(new NumberSetting("AccelerateSpeed", "Speed to accelerate as", 0.01F, 0.2F, 1.0F, this::isNumberSetting3Visible));
   Setting numberSetting4 = this.registerSetting(new NumberSetting("MaxSpeed", "Max speed to accelerate to", 1.0F, 5.0F, 10.0F, this::isNumberSetting4Visible));
   private double module71;
   private double module72;
   private boolean isModule49;
   private int module73;
   private boolean isSetting58;
   public static boolean isSetting57;

   public BoatFly() {
      super("BoatFly", "Allows you fly with entities", ModuleCategory.MOVEMENT);
   }

   @Override
   public void onDisable() {
      this.module71 = 0.0;
   }

   @Override
   public void enable() {
      this.isSetting58 = false;
   }

   @EventListener
   public void onTravelPre(TravelPreEvent travelPreEvent) {
      if (client.player.getVehicle() != null && travelPreEvent.getLiving().getId() == client.player.getVehicle().getId()) {
         travelPreEvent.cancel();
      }
   }

   @EventListener
   public void onDismountVehicle(DismountVehicleEvent dismountVehicleEvent) {
      if (client.options.sneakKey.isPressed()) {
         dismountVehicleEvent.cancel();
      }
   }

   @EventListener
   public void onTravelHead(TravelHeadEvent travelHeadEvent) {
      if (client.player.getVehicle() != null) {
         Entity setting531 = client.player.getVehicle();
         if ((Boolean)this.booleanSetting1_1.getValue()) {
            if (!MovementUtils.isSlot17() || setting531.horizontalCollision) {
               this.module71 = 0.0;
            }

            this.module71 = this.module71 + ((Float)this.numberSetting3.getValue()).floatValue();
            if (this.module71 > ((Float)this.numberSetting4.getValue()).floatValue()) {
               this.module71 = ((Float)this.numberSetting4.getValue()).floatValue();
            }
         } else {
            this.module71 = ((Float)this.numberSetting1.getValue()).floatValue();
         }

         Entity setting532 = setting531;
         float setting533 = client.player.getYaw();
         setting532.setYaw(setting533);
         if (setting531 instanceof LlamaEntity) {
            LlamaEntity llamaEntity = (LlamaEntity)setting531;
            float setting534 = client.player.getYaw();
            llamaEntity.headYaw = setting534;
         }

         label47: {
            label46: {
               if (this.isModule49) {
                  this.module73++;
                  if (this.module73 >= 20) {
                     if (this.normalPacketMode.getValue() == BoatFlyNormalPacketMode.PACKET) {
                        this.isSetting58 = true;
                     } else if (this.normalPacketMode.getValue() == BoatFlyNormalPacketMode.NORMAL) {
                        setting532 = setting531;
                        double packet214 = setting531.getX();
                        double packet215 = setting531.getY() - 0.0313;
                        double packet216 = setting531.getZ();
                        double packet217 = packet215;
                        double packet218 = packet214;
                        setting532.setPosition(packet218, packet217, packet216);
                     }

                     this.module73 = 0;
                     this.isModule49 = false;
                     setting532 = setting531;
                     double velocity17 = setting531.getVelocity().x;
                     double velocity18 = setting531.getVelocity().z;
                     double velocity19 = velocity17;
                     setting532.setVelocity(velocity19, 0.0, velocity18);
                     if (client.options.jumpKey.isPressed()) {
                     }
                     break label46;
                  }
               }

               setting532 = setting531;
               double setting535 = setting531.getVelocity().x;
               double setting536 = setting531.getVelocity().z;
               double setting537 = setting535;
               setting532.setVelocity(setting537, 0.0, setting536);
               if (client.options.jumpKey.isPressed()) {
                  setting532 = setting531;
                  setting535 = setting531.getVelocity().x;
                  double setting538 = ((Float)this.numberSetting2.getValue()).floatValue();
                  double setting539 = setting531.getVelocity().z;
                  double setting540 = setting538;
                  double setting541 = setting535;
                  setting532.setVelocity(setting541, setting540, setting539);
                  break label47;
               }
            }

            if (client.options.sneakKey.isPressed()) {
               setting532 = setting531;
               double setting542 = setting531.getVelocity().x;
               double setting543 = -(Float)this.numberSetting2.getValue();
               double setting544 = setting531.getVelocity().z;
               double setting545 = setting543;
               double setting546 = setting542;
               setting532.setVelocity(setting546, setting545, setting544);
            }
         }

         this.module71 = Math.max(this.module71, 0.2873F);
         float setting547 = client.player.input.movementForward;
         float setting548 = client.player.input.movementSideways;
         float event1097 = client.player.getYaw();
         if (setting547 != 0.0F || setting548 != 0.0F) {
            double event1098 = Math.cos(Math.toRadians(event1097 + 90.0F));
            double event1099 = Math.sin(Math.toRadians(event1097 + 90.0F));
            double event1100 = setting547 * this.module71 * event1098 + setting548 * this.module71 * event1099;
            double event1101 = setting547 * this.module71 * event1099 - setting548 * this.module71 * event1098;
            double event1102 = setting531.getVelocity().y;
            double event1103 = event1100;
            setting531.setVelocity(event1103, event1102, event1101);
            travelHeadEvent.cancel();
         }
      }
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (client.player != null && client.player.getVehicle() != null) {
         Entity event1104 = client.player.getVehicle();
         Packet event1105 = sendImmediatelyEvent.getPacket();
         if (event1105 instanceof VehicleMoveC2SPacket && this.normalPacketMode.getValue() != BoatFlyNormalPacketMode.nextPACKET) {
            double event1106 = ((VehicleMoveC2SPacket)event1105).getY();
            if (this.isSetting58) {
               ((PlayerMoveC2SPacketMixin)((VehicleMoveC2SPacket)event1105)).hookSetY(this.module72 - 0.04);
               this.isSetting58 = false;
            } else {
               this.isModule49 = this.isEvent15((VehicleMoveC2SPacket)event1105, event1104);
               this.module72 = event1106;
            }
         }

         event1105 = sendImmediatelyEvent.getPacket();
         if (event1105 instanceof ClientCommandC2SPacket
            && ((ClientCommandC2SPacket)event1105).getMode() == Mode.PRESS_SHIFT_KEY
            && client.player.getVehicle() != null
            && !client.player.getVehicle().isOnGround()) {
            sendImmediatelyEvent.cancel();
         }
      }
   }

   private boolean isEvent15(VehicleMoveC2SPacket vehicleMoveC2SPacket, Entity event1107) {
      boolean isEvent216;
      if (MathHelper.clamp(vehicleMoveC2SPacket.getY(), -2.0E7, 2.0E7) - this.module72 >= -0.03125 && !event1107.groundCollision && this.isPacket15(event1107)) {
         isEvent216 = true;
      } else {
         isEvent216 = false;
      }

      return isEvent216;
   }

   private boolean isPacket15(Entity packet219) {
      Box box = packet219.getBoundingBox().expand(0.0625).stretch(0.0, -0.55, 0.0);
      Stream setting549 = packet219.getWorld().getStatesInBox(box);
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object setting550) {
            return ((AbstractBlockState)setting550).isAir();
         }
      };
      return setting549.allMatch(predicate);
   }

   private Boolean isNumberSetting4Visible() {
      return (Boolean)this.booleanSetting1_1.getValue();
   }

   private Boolean isNumberSetting3Visible() {
      return (Boolean)this.booleanSetting1_1.getValue();
   }
}
