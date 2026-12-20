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
      super("NameProtect", "Hides the player name in chat and tablist", ModuleCategory.MISC);
   }

   @EventListener
   public void onVisitFormatted(VisitFormattedEvent visitFormattedEvent) {
      if (client.player != null) {
         String str = client.getSession().getUsername();
         String str2 = visitFormattedEvent.getText();
         if (str2.contains(str)) {
            visitFormattedEvent.aim();
            String temp = str2;
            CharSequence charSequence = (CharSequence)this.placeholder.atx();
            visitFormattedEvent.setText(temp.replace(str, charSequence));
         }
      }
   }

   private static StringSetting createStringSetting(String str, String str2) {
      return new StringSetting(str, str2, "Player");
   }
}
