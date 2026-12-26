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
   Setting colorSetting1 = this.registerSetting(createColorSetting("Theme", "The primary client color", getColor()));
   Setting colorSetting2 = this.registerSetting(createColorSetting("Gradient", "The color of the rainbow gradient", Color.WHITE));
   Setting booleanSetting1 = this.registerSetting(new BooleanSetting("ToggleSound", "Play audio when toggle module", true));
   Setting imageShaderMode = this.registerSetting(new EnumSetting("GameContext", "Replace game menu background", ImageShaderMode.Shader, ImageShaderMode.values()));
   Setting booleanSetting2 = this.registerSetting(new BooleanSetting("Chinese", "Display module names, descriptions and settings in Chinese", false));
   public static boolean isModule15;

   public ColorHelper3() {
      super("Settings", "Client settings", ModuleCategory.CLIENT);
      INSTANCE = this;
   }

   public static ColorHelper3 getInstance() {
      return INSTANCE;
   }

   /** 设置里的 Chinese：打开后所有模块名、描述与设置项都走中文词表 */
   public boolean chinese() {
      return (Boolean)this.booleanSetting2.getValue();
   }

   public boolean isSetting37() {
      boolean isSetting112;
      if (this.imageShaderMode.getValue() == ImageShaderMode.Shader) {
         isSetting112 = true;
      } else {
         isSetting112 = false;
      }

      return isSetting112;
   }

   public boolean isEvent23() {
      boolean isEvent204;
      if (this.imageShaderMode.getValue() != ImageShaderMode.VANILLA) {
         isEvent204 = true;
      } else {
         isEvent204 = false;
      }

      return isEvent204;
   }

   @EventListener
   public void onVisitFormatted_1Event2(VisitFormatted_1Event2 visitFormatted1Event2) {
      visitFormatted1Event2.getEvent14(this.createSetting90());
   }

   public boolean isSetting38() {
      return (Boolean)this.booleanSetting1.getValue();
   }

   public Color createSetting86() {
      return (Color)this.colorSetting2.getValue();
   }

   public Color createSetting87() {
      return (Color)this.colorSetting1.getValue();
   }

   public Color createSetting88(float setting260) {
      ColorSetting colorSetting = (ColorSetting)this.colorSetting1;
      return new Color(colorSetting.computeColor3() / 255.0F, colorSetting.computeColor4() / 255.0F, colorSetting.computeColor5() / 255.0F, MathHelper.clamp(setting260, 0.0F, 1.0F));
   }

   public Color createSetting89(int setting261) {
      ColorSetting colorSetting = (ColorSetting)this.colorSetting1;
      return new Color(colorSetting.computeColor3(), colorSetting.computeColor4(), colorSetting.computeColor5(), MathHelper.clamp(setting261, 0, 255));
   }

   public Integer createSetting90() {
      return this.createSetting87().getRGB();
   }

   public int createSetting91(int setting262) {
      return this.createSetting89(setting262).getRGB();
   }

   private static ColorSetting createColorSetting(String str, String setting263, Color color) {
      return new ColorSetting(str, setting263, color, false, false);
   }

   private static Color getColor() {
      return new Color(181, 156, 255);
   }
}
