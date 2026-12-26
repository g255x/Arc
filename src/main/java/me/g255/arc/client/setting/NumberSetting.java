package me.g255.arc.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.function.Supplier;
import me.g255.arc.client.model.DefaultDegreesMode;

public class NumberSetting extends Setting {
   private final Number setting100;
   private final Number setting101;
   private final DefaultDegreesMode defaultDegreesMode;
   private final int setting102;
   public static boolean isSetting94;

   public NumberSetting(String str, String setting895, Number number, Number number2, Number number3, DefaultDegreesMode defaultDegreesMode2) {
      super(str, setting895, number2);
      this.setting100 = number;
      this.setting101 = number3;
      this.defaultDegreesMode = defaultDegreesMode2;
      String setting896 = String.valueOf(number2);
      int setting897 = setting896.indexOf(".") + 1;
      this.setting102 = setting896.substring(setting897).length();
   }

   public NumberSetting(String str, String setting898, Number number, Number number2, Number number3, DefaultDegreesMode defaultDegreesMode2, Supplier supplier) {
      super(str, setting898, number2, supplier);
      this.setting100 = number;
      this.setting101 = number3;
      this.defaultDegreesMode = defaultDegreesMode2;
      String setting899 = String.valueOf(number2);
      int setting900 = setting899.indexOf(".") + 1;
      this.setting102 = setting899.substring(setting900).length();
   }

   public NumberSetting(String str, String setting901, Number number, Number number2, Number number3) {
      this(str, setting901, number, number2, number3, DefaultDegreesMode.DEFAULT);
   }

   public NumberSetting(String str, String setting902, Number number, Number number2, Number number3, Supplier supplier) {
      this(str, setting902, number, number2, number3, DefaultDegreesMode.DEFAULT, supplier);
   }

   public Number getSetting23() {
      return this.setting100;
   }

   public Number getSetting24() {
      return this.setting101;
   }

   public boolean isFlag30() {
      return this.setting100.doubleValue() == ((Number)this.getValue()).doubleValue();
   }

   public boolean isFlag31() {
      return this.setting101.doubleValue() == ((Number)this.getValue()).doubleValue();
   }

   public int computeValue2() {
      return this.setting102;
   }

   public DefaultDegreesMode getDefaultDegreesMode() {
      return this.defaultDegreesMode;
   }

   public double computeConfig9() {
      Number number = (Number)this.getValue();
      return number.doubleValue() * number.doubleValue();
   }

   public void computeConfig10(Number number) {
      super.setValue(number);
   }

   @Override
   public JsonObject encodeConfigValue(int config125, int config126, char config127) {
      JsonObject jsonObject = super.encodeConfigValue(25681, 44222, '\u218e');
      if (!(this.getValue() instanceof Integer)) {
         if (!(this.getValue() instanceof Float)) {
            if (this.getValue() instanceof Double) {
               jsonObject.addProperty("value", (Number)this.getValue());
            }
         } else {
            jsonObject.addProperty("value", (Number)this.getValue());
         }
      } else {
         jsonObject.addProperty("value", (Number)this.getValue());
      }

      return jsonObject;
   }

   public Number abs(JsonObject jsonObject) {
      if (jsonObject.has("value")) {
         JsonElement jsonElement = jsonObject.get("value");
         if (this.getValue() instanceof Integer) {
            return jsonElement.getAsInt();
         }

         if (this.getValue() instanceof Float) {
            return jsonElement.getAsFloat();
         }

         if (this.getValue() instanceof Double) {
            return jsonElement.getAsDouble();
         }
      }

      return null;
   }

   @Override
   public void setValue(Object config128) {
      this.computeConfig10((Number)config128);
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      return this.abs(jsonObject);
   }
}
