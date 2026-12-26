package me.g255.arc.client.module.misc;

import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;

public class AutoReconnect extends ClientModule {
   Setting delay = this.registerSetting(new NumberSetting("Delay", "The delay between reconnects to a server", 0, 5, 100));

   public AutoReconnect() {
      super("AutoReconnect", "Automatically reconnects to a server immediately after disconnecting", ModuleCategory.MOVEMENT25);
   }

   public int createModule14() {
      return (Integer)this.delay.getValue();
   }
}
