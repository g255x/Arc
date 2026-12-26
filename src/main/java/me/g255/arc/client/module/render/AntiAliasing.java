package me.g255.arc.client.module.render;

import me.g255.arc.client.model.render.AntiAliasingOption;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;

public class AntiAliasing extends ClientModule {
   private static AntiAliasing INSTANCE;
   Setting mode = this.registerSetting(new EnumSetting("Mode", "mode", AntiAliasingOption.ANTIALIASINGOPTION, AntiAliasingOption.values()));
   Setting sample = this.registerSetting(new NumberSetting("Sample", "MSAA sampling number", 0, 8, 32));
   public static boolean isModule76;

   public AntiAliasing() {
      super("AntiAliasing", "Combat the problems of aliasing in a sampled signal such as a digital image", ModuleCategory.RENDER);
      INSTANCE = this;
      this.setHidden(true);
   }

   public static AntiAliasing createSetting21() {
      return INSTANCE;
   }

   public int getValue5() {
      return (Integer)this.sample.getValue();
   }
}
