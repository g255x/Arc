package me.g255.arc.client.setting;

import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.function.Supplier;
import me.g255.arc.client.module.ColorHelper3;

public class ColorSetting extends Setting {
   private final boolean isModule88;
   private boolean isModule89;

   public ColorSetting(String str, String module348, Color color, boolean isModule112, boolean isModule113) {
      super(str, module348, color);
      this.isModule88 = isModule112;
      this.getConfig(isModule113);
   }

   public ColorSetting(String str, String setting880, Color color) {
      this(str, setting880, color, true, true);
   }

   public ColorSetting(String str, String setting881, Color color, boolean isSetting239, boolean isSetting240, Supplier supplier) {
      super(str, setting881, color, supplier);
      this.isModule88 = isSetting239;
      this.getConfig(isSetting240);
   }

   public ColorSetting(String str, String setting882, Color color, boolean isSetting241, Supplier supplier) {
      this(str, setting882, color, isSetting241, true, supplier);
   }

   public ColorSetting(String str, String setting883, Color color, Supplier supplier) {
      this(str, setting883, color, true, supplier);
   }

   public ColorSetting() {
      this("Color", "", new Color(-1, false), false, true);
   }

   public ColorSetting(String str, String setting884, Integer integer) {
      this();
   }

   // restored with Procyon (compiles, call/field/constant fingerprint equals the deobf jar)
   public Color createSetting47() {
       if (ColorHelper3.getInstance() != null && this.isModule89) {
           return ColorHelper3.getInstance().createSetting89(this.computeColor6());
       }
       final int red = ((Color)this.setting104).getRed();
       final int green = ((Color)this.setting104).getGreen();
       final int blue = ((Color)this.setting104).getBlue();
       final boolean isColor35 = this.isModule88;
       final int color646 = blue;
       final int color647 = green;
       final int color648 = red;
       int alpha;
       int color649;
       int color650;
       int color651;
       if (isColor35) {
           final int color652 = color648;
           final int color653 = color647;
           final int color654 = color646;
           alpha = ((Color)this.setting104).getAlpha();
           color649 = color654;
           color650 = color653;
           color651 = color652;
       }
       else {
           final int color655 = color648;
           final int color656 = color647;
           final int color657 = color646;
           alpha = 255;
           color649 = color657;
           color650 = color656;
           color651 = color655;
       }
       return new Color(color651, color650, color649, alpha);
   }

   public void createColor17(int color658) {
      boolean isColor36;
      if ((color658 & 0xFF000000) != -16777216) {
         isColor36 = true;
      } else {
         isColor36 = false;
      }

      Color color = new Color(color658, isColor36);
      this.setValue(color);
   }

   public Color createColor18(int color659) {
      return ColorHelper3.getInstance() != null && this.isModule89
         ? ColorHelper3.getInstance().createSetting89(color659)
         : new Color(((Color)this.setting104).getRed(), ((Color)this.setting104).getGreen(), ((Color)this.setting104).getBlue(), color659);
   }

   public int createColor14() {
      return this.createSetting47().getRGB();
   }

   public int createColor15(int color660) {
      return this.createColor18(color660).getRGB();
   }

   public int computeColor3() {
      return ((Color)this.setting104).getRed();
   }

   public int computeColor4() {
      return ((Color)this.setting104).getGreen();
   }

   public int computeColor5() {
      return ((Color)this.setting104).getBlue();
   }

   public boolean isColor8() {
      return this.isModule88;
   }

   public int computeColor6() {
      int color661;
      if (this.isModule88) {
         color661 = ((Color)this.setting104).getAlpha();
      } else {
         color661 = 255;
      }

      return color661;
   }

   public float[] createColor16() {
      float[] color662 = Color.RGBtoHSB(((Color)this.setting104).getRed(), ((Color)this.setting104).getGreen(), ((Color)this.setting104).getBlue(), (float[])null);
      float[] color663 = new float[]{color662[0], color662[1], color662[2], 0.0F};
      boolean isColor37 = this.isModule88;
      float[] color664 = color663;
      float[] color665 = color663;
      float color666;
      if (isColor37) {
         color663 = color665;
         float[] color667 = color664;
         color666 = ((Color)this.setting104).getAlpha() / 255.0F;
         color664 = color667;
         color665 = color663;
      } else {
         color663 = color665;
         float[] color668 = color664;
         color666 = 1.0F;
         color664 = color668;
         color665 = color663;
      }

      color663 = color665;
      color664[3] = color666;
      return color663;
   }

   public boolean isColor9() {
      return this.isModule89;
   }

   public void getConfig(boolean isConfig26) {
      this.isModule89 = isConfig26;
      if (ColorHelper3.getInstance() != null && isConfig26) {
         this.setValue(ColorHelper3.getInstance().createSetting89(this.computeColor6()));
      }
   }

   @Override
   public JsonObject encodeConfigValue(int config105, int config106, char config107) {
      JsonObject jsonObject = super.encodeConfigValue(25681, 44222, '\u218e');
      jsonObject.addProperty("value", Integer.toHexString(this.createColor14()));
      jsonObject.addProperty("global", this.isModule89);
      return jsonObject;
   }

   public Color computeConfig4(JsonObject jsonObject) {
      if (!jsonObject.has("value")) {
         return null;
      }

      String str = jsonObject.get("value").getAsString();
      if (jsonObject.has("global")) {
         this.getConfig(jsonObject.get("global").getAsBoolean());
      }

      return this.createConfig3(str);
   }

   public Color createConfig3(String str) {
      return new Color((int)Long.parseLong(str, 16), true);
   }

   @Override
   public Object getValue() {
      return this.createSetting47();
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      return this.computeConfig4(jsonObject);
   }
}
