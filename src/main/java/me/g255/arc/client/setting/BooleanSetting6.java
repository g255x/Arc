package me.g255.arc.client.setting;

import java.util.function.Supplier;

public class BooleanSetting6 extends BooleanSetting {
   public BooleanSetting6(String str, String setting879, Boolean isSetting238, Supplier supplier) {
      super(str, setting879, isSetting238, supplier);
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
