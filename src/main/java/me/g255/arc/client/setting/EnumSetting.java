package me.g255.arc.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.function.Supplier;

public class EnumSetting extends Setting {
   private final Enum[] enumValues;
   private int setting99;
   public static boolean isSetting92;

   public EnumSetting(String str, String setting886, Enum enumValue, Enum[] enums) {
      super(str, setting886, enumValue);
      this.enumValues = enums;
   }

   public EnumSetting(String str, String setting887, Enum enumValue, Enum[] enums, Supplier supplier) {
      super(str, setting887, enumValue, supplier);
      this.enumValues = enums;
   }

   public String computeSetting32() {
      return ((Enum)this.getValue()).name();
   }

   public Enum[] getEnumValues() {
      return this.enumValues;
   }

   public Enum computeIndex8() {
      int index262 = this.enumValues.length - 1;
      int index263 = this.setting99 + 1;
      if (index263 > index262) {
         index263 = 0;
      }

      this.setting99 = index263;
      return this.enumValues[this.setting99];
   }

   public Enum getConfig5() {
      int config113 = this.setting99 - 1;
      if (config113 < 0) {
         config113 = this.enumValues.length - 1;
      }

      this.setting99 = config113;
      return this.enumValues[this.setting99];
   }

   @Override
   public JsonObject encodeConfigValue(int config114, int config115, char config116) {
      JsonObject jsonObject = super.encodeConfigValue(25681, 44222, '\u218e');
      jsonObject.addProperty("value", this.computeSetting32());
      return jsonObject;
   }

   public Enum computeSetting33(JsonObject jsonObject) {
      if (!jsonObject.has("value")) {
         return (Enum)this.getValue();
      }

      JsonElement jsonElement = jsonObject.get("value");
      EnumSetting setting888 = this;

      try {
         Class classValue = ((Enum)setting888.getValue()).getDeclaringClass();
         String str = jsonElement.getAsString();
         return Enum.valueOf(classValue, str);
      } catch (IllegalArgumentException illegalArgumentException) {
         return null;
      }
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      return this.computeSetting33(jsonObject);
   }
}
