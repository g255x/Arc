package me.g255.arc.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.function.Supplier;

public class StringSetting extends Setting {
   public static boolean isSetting95;

   public StringSetting(String str, String setting912, String setting913) {
      super(str, setting912, setting913);
   }

   public StringSetting(String str, String setting914, String setting915, Supplier supplier) {
      super(str, setting914, setting915, supplier);
   }

   @Override
   public JsonObject encodeConfigValue(int setting916, int setting917, char setting918) {
      JsonObject jsonObject = super.encodeConfigValue(25681, 44222, '↎');
      jsonObject.addProperty("value", (String)this.getValue());
      return jsonObject;
   }

   public String computeConfig22(JsonObject jsonObject) {
      if (!jsonObject.has("value")) {
         return null;
      }

      JsonElement jsonElement = jsonObject.get("value");
      return jsonElement.getAsString();
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      return this.computeConfig22(jsonObject);
   }
}
