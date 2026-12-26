package me.g255.arc.client.utils.movement;

import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.module.movement.ElytraFly;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ElytraFlyUtils {
   public static int module154;
   public static boolean isModule91;

   @EventListener
   public static void getModule7(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (module154 <= 0) {
         EventBusImpl.INSTANCE.computeEvent7(ElytraFlyUtils.class);
      } else {
         ElytraFly.getMovement4().getSlot6();
         module154--;
      }
   }
}
