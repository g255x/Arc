package me.g255.arc.client.module.movement;

import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.network.SendMovementPacketsTailEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.movement.MovementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class TickShift extends ClientModule {
   Setting maxTicks = this.registerSetting(new NumberSetting("MaxTicks", "Maximum charge ticks", 1, 20, 40));
   Setting packets = this.registerSetting(new NumberSetting("Packets", "Packets to release from storage every tick", 1, 1, 5));
   Setting chargeSpeed = this.registerSetting(new NumberSetting("ChargeSpeed", "The speed to charge the stored packets", 1, 1, 5));
   private int module93;

   public TickShift() {
      super("TickShift", "Exploits NCP to speed up ticks", ModuleCategory.MOVEMENT);
   }

   @Override
   public String getModuleInfo() {
      return String.valueOf(this.module93);
   }

   @Override
   public void enable() {
      Managers.entityManager.computeEvent95(1.0F);
   }

   @EventListener
   public void onSendMovementPacketsTail(SendMovementPacketsTailEvent sendMovementPacketsTailEvent) {
      if (sendMovementPacketsTailEvent.getEventPhase() == EventPhase.EVENT) {
         if (!MovementUtils.isMovement4() && client.player.isOnGround()) {
            this.module93 = this.module93 + (Integer)this.chargeSpeed.getValue();
            if (this.module93 > (Integer)this.maxTicks.getValue()) {
               this.module93 = (Integer)this.maxTicks.getValue();
            }
         } else {
            this.module93--;
            if (this.module93 <= 0) {
               this.module93 = 0;
               Managers.entityManager.computeEvent95(1.0F);
               return;
            }

            Managers.entityManager.computeEvent95(((Integer)this.packets.getValue()).intValue() + 1.0F);
         }
      }
   }
}
