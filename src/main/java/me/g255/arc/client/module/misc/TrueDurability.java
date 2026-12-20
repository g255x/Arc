package me.g255.arc.client.module.misc;

import me.g255.arc.client.event.player.InitItemEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class TrueDurability extends ClientModule {
   public static boolean ba;

   public TrueDurability() {
      super("TrueDurability", "Displays the true durability of unbreakable items", ModuleCategory.MISC);
   }

   @EventListener
   public void onInitItem(InitItemEvent initItemEvent) {
      int n = initItemEvent.abL();
      if (initItemEvent.abM() < 0) {
         n = initItemEvent.abM();
      }

      initItemEvent.aim();
      initItemEvent.abN(n);
   }
}
