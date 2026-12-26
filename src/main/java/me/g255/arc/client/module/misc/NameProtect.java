package me.g255.arc.client.module.misc;

import me.g255.arc.client.event.network.VisitFormattedEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.setting.StringSetting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class NameProtect extends ClientModule {
   Setting placeholder = this.registerSetting(createStringSetting("Placeholder", "The placeholder name for the player"));

   public NameProtect() {
      super("NameProtect", "Hides the player name in chat and tablist", ModuleCategory.MOVEMENT25);
   }

   @EventListener
   public void onVisitFormatted(VisitFormattedEvent visitFormattedEvent) {
      if (client.player != null) {
         String str = client.getSession().getUsername();
         String setting483 = visitFormattedEvent.getText();
         if (setting483.contains(str)) {
            visitFormattedEvent.cancel();
            String setting484 = setting483;
            CharSequence charSequence = (CharSequence)this.placeholder.getValue();
            visitFormattedEvent.setText(setting484.replace(str, charSequence));
         }
      }
   }

   private static StringSetting createStringSetting(String str, String setting485) {
      return new StringSetting(str, setting485, "Player");
   }
}
