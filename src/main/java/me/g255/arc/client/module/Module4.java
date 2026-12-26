package me.g255.arc.client.module;

import me.g255.arc.client.event.CanInsertEvent;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Module4 extends ClientModule {
   public static boolean isModule17;

   public Module4() {
      super("ShulkerInsert", "Allows any item to be inserted into shulker boxes", ModuleCategory.MOVEMENT25);
   }

   @EventListener
   public void onCanInsert(CanInsertEvent canInsertEvent) {
      canInsertEvent.cancel();
   }
}
