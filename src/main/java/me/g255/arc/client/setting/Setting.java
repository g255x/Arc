package me.g255.arc.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.function.Supplier;
import org.jetbrains.annotations.ApiStatus.Internal;
import me.g255.arc.client.api.JsonConfigCodec;
import me.g255.arc.client.api.ConfigKeyProvider;
import me.g255.arc.client.config.ConfigContainer;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.UnknownEvent3;
import me.g255.arc.client.manager.TextManager;
import me.g255.arc.client.eventbus.EventBusImpl;

public abstract class Setting implements ConfigKeyProvider, JsonConfigCodec {
   private final String text;
   private final String setting105;
   private final Object setting103;
   protected Object setting104;
   private ConfigContainer configContainer;
   private Supplier supplier;
   private static String[] texts;

   public Setting(String str, String setting903, Object setting904) {
      if (setting904 == null) {
         throw new NullPointerException("Null values not supported!");
      }

      this.text = str;
      this.setting105 = setting903;
      this.setting103 = setting904;
      this.setting104 = setting904;
   }

   public Setting(String str, String setting905, Object setting906, Supplier supplier2) {
      this(str, setting905, setting906);
      this.supplier = supplier2;
   }

   @Internal
   public Setting(String str, String setting907, long setting908) {
      this.text = str;
      this.setting105 = setting907;
      this.setting103 = null;
   }

   @Override
   public JsonObject encodeConfigValue(int setting909, int setting910, char setting911) {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("name", this.getText());
      jsonObject.addProperty("id", this.getConfigKey());
      return jsonObject;
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      if (!jsonObject.has("value")) {
         return null;
      }

      JsonElement jsonElement = jsonObject.get("value");
      return jsonElement.getAsByte();
   }

   public String getText() {
      return this.text;
   }

   public String getLocalizedName() {
      return TextManager.computeConfig11(this.getConfigKey());
   }

   @Override
   public String getConfigKey() {
      Object[] config129 = new Object[]{this.configContainer.getText2().toLowerCase(), this.text.toLowerCase()};
      return String.format("%s-%s-config", config129);
   }

   public String getText2() {
      return this.setting105;
   }

   public String getLocalizedDescription() {
      return TextManager.computeConfig11(this.getConfigKey() + ".description");
   }

   public Object getValue() {
      return this.setting104;
   }

   public void setValue(Object event1585) {
      if (event1585 == null) {
         throw new NullPointerException("Null values not supported!");
      }

      UnknownEvent3 unknownEvent3 = new UnknownEvent3(this);
      unknownEvent3.computeEvent63(EventPhase.EVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
      this.setting104 = event1585;
      unknownEvent3.computeEvent63(EventPhase.otherEVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
   }

   public ConfigContainer getConfigContainer() {
      return this.configContainer;
   }

   public void setConfigContainer(ConfigContainer configContainer2) {
      this.configContainer = configContainer2;
   }

   public boolean isVisible() {
      return this.supplier != null ? (Boolean)this.supplier.get() : true;
   }

   public void setConfig2(boolean isConfig27) {
      this.supplier = () -> getFlag(isConfig27);
   }

   public void computeValue8() {
      this.setValue(this.setting103);
   }

   private static Boolean getFlag(boolean isFlag145) {
      return Boolean.valueOf(isFlag145);
   }

   public static void createValue(String[] oldText) {
      texts = oldText;
   }

   public static String[] createColor4() {
      return texts;
   }
}
