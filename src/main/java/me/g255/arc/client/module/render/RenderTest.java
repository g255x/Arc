package me.g255.arc.client.module.render;

import java.awt.Color;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.model.render.RenderTestOption;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.setting.StringSetting;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class RenderTest extends ClientModule {
   Setting booleanSetting1_1;
   Setting colorSetting1;
   Setting numberSetting1;
   Setting numberSetting2;
   Setting numberSetting3;
   Setting optionMode;
   Setting textSetting1;
   public static boolean isModule78;

   public RenderTest(int module336, short module337, char module338) {
      super("RenderTest", "", ModuleCategory.RENDER);
      if (module337 >= 0) {
         this.booleanSetting1_1 = this.registerSetting(new BooleanSetting("Boolean", "", false));
         if ((module337 >= 0 || module338 > 0) && module338 > 0) {
            this.colorSetting1 = this.registerSetting(createColorSetting("Color", "", -1));
            this.numberSetting1 = this.registerSetting(new NumberSetting("Double", "", 0.0, 5.0, 10.0));
            if (module336 > 0) {
            }

            if (module338 > 0) {
               this.numberSetting2 = this.registerSetting(new NumberSetting("Integer", "", 0, 5, 10));
               if (module338 > 0) {
                  this.numberSetting3 = this.registerSetting(new NumberSetting("Float", "", 0.0F, 5.0F, 10.0F));
                  if (module338 > 0 && module336 >= 0) {
                     this.optionMode = this.registerSetting(new EnumSetting("Enum", "", RenderTestOption.RENDERTESTOPTION, RenderTestOption.values()));
                     if (module337 > 0) {
                        this.textSetting1 = this.registerSetting(createStringSetting("String", ""));
                        if (module336 >= 0) {
                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventListener
   public void computeSetting10(Render3DContext render3DContext) {
      for (int setting757 = -20; setting757 <= 20; setting757++) {
         for (int setting758 = -20; setting758 <= 20; setting758++) {
            BlockPos setting759 = client.player.getBlockPos().down();
            int setting760 = setting758;
            int setting761 = setting757;
            BlockPos pos = setting759.add(setting761, 0, setting760).withY(0);
            render3DContext.boxRenderer.computeColor15(pos, (Color)this.colorSetting1.getValue(), (Color)this.colorSetting1.getValue(), ShapeMode.Lines);
         }
      }
   }

   private static StringSetting createStringSetting(String str, String setting762) {
      return new StringSetting(str, setting762, "value");
   }

   private static ColorSetting createColorSetting(String str, String setting763, Integer integer) {
      return new ColorSetting(str, setting763, integer);
   }
}
