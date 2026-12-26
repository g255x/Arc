package me.g255.arc.client.module;

import me.g255.arc.client.eventbus.EventBusImpl;

public class Module3 extends ModuleBase {
   public Module3(String str, String module306, ModuleCategory moduleCategory) {
      super(str, module306, moduleCategory);
      EventBusImpl.INSTANCE.computeEvent3(this);
   }
}
