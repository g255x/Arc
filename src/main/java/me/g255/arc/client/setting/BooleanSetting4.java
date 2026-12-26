package me.g255.arc.client.setting;

import me.g255.arc.client.config.ConfigContainer;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.eventbus.EventBusImpl;

public class BooleanSetting4 extends BooleanSetting {
   public static boolean isModule87;

   public BooleanSetting4(String str, String module346, Boolean isModule110) {
      super(str, module346, isModule110);
   }

   @Override
   public void computeModule(Boolean isModule111) {
      super.computeModule(isModule111);
      ConfigContainer configContainer = this.getConfigContainer();
      if (configContainer instanceof ClientModule) {
         if (isModule111) {
            EventBusImpl.INSTANCE.computeEvent3((ClientModule)configContainer);
         } else {
            EventBusImpl.INSTANCE.computeEvent6((ClientModule)configContainer);
         }
      }
   }

   public void computeModule3() {
      ConfigContainer configContainer = this.getConfigContainer();
      if (configContainer instanceof ClientModule) {
         ((ClientModule)configContainer).computeSetting();
      }
   }

   public void computeModule4() {
      ConfigContainer configContainer = this.getConfigContainer();
      if (configContainer instanceof ClientModule) {
         ((ClientModule)configContainer).disable();
      }
   }

   @Override
   public void setValue(Object module347) {
      this.computeModule((Boolean)module347);
   }
}
