package me.g255.arc.client.setting;

import me.g255.arc.client.utils.KeybindAction;

public class ValueSetting extends KeybindSetting {
   public ValueSetting(String str, String setting919, KeybindAction unidentifiedHelper17) {
      super(str, setting919, unidentifiedHelper17);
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
