package me.g255.arc.client.module.player;

import me.g255.arc.client.event.combat.AttackEvent;
import me.g255.arc.client.event.player.IsUsingItemEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class MultiTask2 extends ClientModule {
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Break", "Allows you break when using", true));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("Attack", "Allows you attack when using", false));

   public MultiTask2() {
      super("MultiTask", "Allows you to mine and use items simultaneously", ModuleCategory.PLAYER);
   }

   @EventListener
   public void onIsUsingItem(IsUsingItemEvent isUsingItemEvent) {
      if ((Boolean)this.booleanSetting1_1.getValue()) {
         isUsingItemEvent.cancel();
      }
   }

   @EventListener
   public void onAttack(AttackEvent attackEvent) {
      if ((Boolean)this.booleanSetting2_1.getValue()) {
         attackEvent.cancel();
      }
   }
}
