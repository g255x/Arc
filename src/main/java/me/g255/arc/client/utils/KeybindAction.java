package me.g255.arc.client.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.lwjgl.glfw.GLFW;
import me.g255.arc.client.api.JsonConfigCodec;
import me.g255.arc.client.api.ConfigKeyProvider;

public class KeybindAction implements ConfigKeyProvider, JsonConfigCodec {
   private final String text;
   private final Runnable runnable;
   public boolean currentIsConfig;
   public boolean lastIsConfig;
   private int config2;

   public KeybindAction(String str, int value206, Runnable runnable2) {
      this.text = str;
      this.config2 = value206;
      this.runnable = runnable2;
   }

   public KeybindAction(String str, int value207, Runnable runnable2, boolean isFlag150) {
      this(str, value207, runnable2);
      this.lastIsConfig = isFlag150;
   }

   public void computeValue6() {
      this.runnable.run();
   }

   public String getText() {
      return this.text;
   }

   public Runnable getRunnable() {
      return this.runnable;
   }

   public int createValue35() {
      return this.config2;
   }

   public void createValue36(int value208) {
      this.config2 = value208;
   }

   @Override
   public String getConfigKey() {
      Object[] oldKey = new Object[]{this.text.toLowerCase()};
      return String.format("%s-macro", oldKey);
   }

   public String createConfig6() {
      if (this.config2 == -1) {
         return "NONE";
      }

      String str = KeyCodeUtils.getKey2(this.config2, GLFW.glfwGetKeyScancode(this.config2));
      return str != null ? str.toUpperCase() : "NONE";
   }

   @Override
   public JsonObject encodeConfigValue(int config148, int config149, char config150) {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("id", this.getConfigKey());
      jsonObject.addProperty("value", this.createValue35());
      jsonObject.addProperty("runOnRelease", this.lastIsConfig);
      return jsonObject;
   }

   public KeybindAction createConfig7(JsonObject jsonObject) {
      boolean isConfig28 = false;
      if (jsonObject.has("runOnRelease")) {
         isConfig28 = jsonObject.getAsJsonPrimitive("runOnRelease").getAsBoolean();
      }

      if (!jsonObject.has("value")) {
         return null;
      }

      JsonElement jsonElement = jsonObject.get("value");
      return new KeybindAction(this.getConfigKey(), jsonElement.getAsInt(), this.getRunnable(), isConfig28);
   }

   public void createConfig8() {
      this.currentIsConfig = true;
   }

   public void createConfig9() {
      this.currentIsConfig = false;
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      return this.createConfig7(jsonObject);
   }
}
