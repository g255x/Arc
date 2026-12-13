package me.g255.arc.client.module;

import java.awt.Color;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.event.network.VisitFormatted_1Event2;
import me.g255.arc.client.model.render.ImageShaderMode;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ColorHelper3 extends Module3 {
   private static ColorHelper3 INSTANCE;
   Setting colorSetting1 = this.registerSetting(createColorSetting("Theme", "The primary client color", c()));
   Setting colorSetting2 = this.registerSetting(createColorSetting("Gradient", "The color of the rainbow gradient", Color.WHITE));
   Setting booleanSetting1 = this.registerSetting(new BooleanSetting("ToggleSound", "Play audio when toggle module", true));
   Setting imageShaderMode = this.registerSetting(new EnumSetting("GameContext", "Replace game menu background", ImageShaderMode.Shader, ImageShaderMode.values()));
   Setting booleanSetting2 = this.registerSetting(new BooleanSetting("Chinese", "Display module names, descriptions and settings in Chinese", false));
   public static boolean o;

   public ColorHelper3() {
      super("Settings", "Client settings", ModuleCategory.CLIENT);
      INSTANCE = this;
   }

   public static ColorHelper3 auO() {
      return INSTANCE;
   }

   /** 设置里的 Chinese：打开后所有模块名、描述与设置项都走中文词表 */
   public boolean chinese() {
      return (Boolean)this.booleanSetting2.atx();
   }

   public boolean auP() {
      boolean flag;
      if (this.imageShaderMode.atx() == ImageShaderMode.Shader) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean auQ() {
      boolean flag;
      if (this.imageShaderMode.atx() != ImageShaderMode.VANILLA) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventListener
   public void onVisitFormatted_1Event2(VisitFormatted_1Event2 visitFormatted1Event2) {
      visitFormatted1Event2.HD(this.auX());
   }

   public boolean auS() {
      return (Boolean)this.booleanSetting1.atx();
   }

   public Color auT() {
      return (Color)this.colorSetting2.atx();
   }

   public Color auU() {
      return (Color)this.colorSetting1.atx();
   }

   public Color auV(float f) {
      ColorSetting colorSetting = (ColorSetting)this.colorSetting1;
      return new Color(colorSetting.TC() / 255.0F, colorSetting.TD() / 255.0F, colorSetting.TE() / 255.0F, MathHelper.clamp(f, 0.0F, 1.0F));
   }

   public Color auW(int n) {
      ColorSetting colorSetting = (ColorSetting)this.colorSetting1;
      return new Color(colorSetting.TC(), colorSetting.TD(), colorSetting.TE(), MathHelper.clamp(n, 0, 255));
   }

   public Integer auX() {
      return this.auU().getRGB();
   }

   public int auY(int n) {
      return this.auW(n).getRGB();
   }

   private static ColorSetting createColorSetting(String str, String str2, Color color) {
      return new ColorSetting(str, str2, color, false, false);
   }

   private static Color c() {
      return new Color(181, 156, 255);
   }
}
