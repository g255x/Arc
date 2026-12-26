package me.g255.arc.client.module.render;

import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;

public class AspectRatio extends ClientModule {
   private static AspectRatio INSTANCE;
   public final Setting ratio = this.registerSetting(new NumberSetting("Ratio", "Ratio for aspect", 0.0F, 1.78F, 5.0F));

   public AspectRatio() {
      super("AspectRatio", "Change your screen aspect ratio", ModuleCategory.RENDER);
      INSTANCE = this;
   }

   public static AspectRatio createModule13() {
      return INSTANCE;
   }
}
