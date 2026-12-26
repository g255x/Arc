package me.g255.arc.client.setting;

import java.util.function.Supplier;

public class BooleanSetting2 extends BooleanSetting {
   public BooleanSetting2(String str, String setting875, Boolean isSetting235, Supplier supplier) {
      super(str, setting875, isSetting235, supplier);
   }

   @Override
   public String getLocalizedName() {
      return this.getText();
   }

   @Override
   public String getLocalizedDescription() {
      return "";
   }
}
