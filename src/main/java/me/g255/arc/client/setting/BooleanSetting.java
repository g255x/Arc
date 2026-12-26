package me.g255.arc.client.setting;

import com.google.gson.JsonObject;
import java.util.function.Supplier;

public class BooleanSetting extends Setting {
   public static boolean isSetting90;

   public BooleanSetting(String str, String setting870, Boolean isSetting232) {
      super(str, setting870, isSetting232);
   }

   public BooleanSetting(String str, String setting871, Boolean isSetting233, Supplier supplier) {
      super(str, setting871, isSetting233, supplier);
   }

   public void computeModule(Boolean isSetting234) {
      super.setValue(isSetting234);
   }

   @Override
   public JsonObject encodeConfigValue(int setting872, int setting873, char setting874) {
      JsonObject jsonObject = super.encodeConfigValue(25681, 44222, '\u218e');
      jsonObject.addProperty("value", (Boolean)this.getValue());
      return jsonObject;
   }

   public Boolean computeConfig(JsonObject jsonObject) {
      return !jsonObject.has("value") ? null : jsonObject.get("value").getAsBoolean();
   }

   @Override
   public void setValue(Object config100) {
      this.computeModule((Boolean)config100);
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      return this.computeConfig(jsonObject);
   }
}
