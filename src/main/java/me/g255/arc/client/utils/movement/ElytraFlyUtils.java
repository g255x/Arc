package me.g255.arc.client.utils.movement;

import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.module.movement.ElytraFly;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ElytraFlyUtils {
   public static int a_;
   public static boolean a;

   @EventListener
   public static void auN(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (a_ <= 0) {
         EventBusImpl.INSTANCE.rH(ElytraFlyUtils.class);
      } else {
         ElytraFly.di().do_();
         a_--;
      }
   }
}
