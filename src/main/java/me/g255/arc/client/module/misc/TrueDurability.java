package me.g255.arc.client.module.misc;

import me.g255.arc.client.event.player.InitItemEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class TrueDurability extends ClientModule {
   public static boolean isModule46;

   public TrueDurability() {
      super("TrueDurability", "Displays the true durability of unbreakable items", ModuleCategory.MOVEMENT25);
   }

   @EventListener
   public void onInitItem(InitItemEvent initItemEvent) {
      int module305 = initItemEvent.getEvent31();
      if (initItemEvent.getEvent32() < 0) {
         module305 = initItemEvent.getEvent32();
      }

      initItemEvent.cancel();
      initItemEvent.getValue50(module305);
   }
}
