package me.g255.arc.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.function.Supplier;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.utils.KeybindAction;

public class KeybindSetting extends Setting {
   public KeybindSetting(String str, String setting892, KeybindAction unidentifiedHelper17) {
      super(str, setting892, unidentifiedHelper17);
   }

   public KeybindSetting(String str, String setting893, KeybindAction unidentifiedHelper17, Supplier supplier) {
      super(str, setting893, unidentifiedHelper17, supplier);
   }

   public void computeSetting20(int setting894) {
      ((KeybindAction)this.setting104).createValue36(setting894);
      Managers.playerScreenManager.createWidget10((KeybindAction)this.getValue(), setting894);
   }

   public KeybindAction createSetting59(JsonObject jsonObject) {
      boolean isSetting242 = false;
      if (jsonObject.has("runOnRelease")) {
         isSetting242 = jsonObject.getAsJsonPrimitive("runOnRelease").getAsBoolean();
      }

      if (!jsonObject.has("value")) {
         return null;
      }

      JsonElement jsonElement = jsonObject.get("value");
      return new KeybindAction(this.computeConfig5(), jsonElement.getAsInt(), this.computeConfig6(), isSetting242);
   }

   @Override
   public JsonObject encodeConfigValue(int config122, int config123, char config124) {
      JsonObject jsonObject = super.encodeConfigValue(25681, 44222, '\u218e');
      jsonObject.addProperty("value", this.computeConfig7());
      jsonObject.addProperty("runOnRelease", ((KeybindAction)this.setting104).lastIsConfig);
      return jsonObject;
   }

   public String computeConfig5() {
      return ((KeybindAction)this.setting104).getText();
   }

   public Runnable computeConfig6() {
      return ((KeybindAction)this.setting104).getRunnable();
   }

   public int computeConfig7() {
      return ((KeybindAction)this.setting104).createValue35();
   }

   public String computeConfig8() {
      return ((KeybindAction)this.setting104).createConfig6();
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      return this.createSetting59(jsonObject);
   }
}
