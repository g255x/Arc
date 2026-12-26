package me.g255.arc.client.event;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.LivingEntity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@CancellableEvent
public class UnknownEvent7 extends Event {
   public static void createEvent35(LivingEntity living, int event273, boolean isEvent169, Operation operation) {
      if (!isEvent169) {
         UnknownEvent7 unknownEvent7 = new UnknownEvent7();
         EventBusImpl.INSTANCE.computeEvent2(unknownEvent7);
         if (unknownEvent7.isCancelled()) {
            return;
         }
      }

      operation.call(new Object[]{living, event273, isEvent169});
   }
}
