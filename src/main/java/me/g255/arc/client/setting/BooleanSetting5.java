package me.g255.arc.client.setting;

import com.google.gson.JsonObject;
import java.util.function.Supplier;

public class BooleanSetting5 extends BooleanSetting {
   Runnable runnable;
   public static boolean isSetting91;

   public BooleanSetting5(String str, String setting877, Runnable runnable2) {
      super(str, setting877, true);
      this.runnable = runnable2;
   }

   public BooleanSetting5(String str, String setting878, Runnable runnable2, Supplier supplier) {
      super(str, setting878, true, supplier);
      this.runnable = runnable2;
   }

   @Override
   public void computeModule(Boolean isSetting237) {
      if (!isSetting237) {
         this.runnable.run();
      }
   }

   @Override
   public JsonObject encodeConfigValue(int config101, int config102, char config103) {
      return null;
   }

   @Override
   public Boolean computeConfig(JsonObject jsonObject) {
      return true;
   }

   @Override
   public void setValue(Object config104) {
      this.computeModule((Boolean)config104);
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      return this.computeConfig(jsonObject);
   }
}
