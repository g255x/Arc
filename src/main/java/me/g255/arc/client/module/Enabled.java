package me.g255.arc.client.module;

import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.setting.BooleanSetting2;
import me.g255.arc.client.setting.BooleanSetting3;
import me.g255.arc.client.setting.BooleanSetting6;
import me.g255.arc.client.setting.KeybindSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.setting.ValueSetting;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.utils.chat.ChatUtils;

public class Enabled extends ClientModule {
   final Setting settingSetting1_1;
   final Setting settingSetting2_1;
   final Setting settingSetting3;
   final Setting settingSetting4;
   final String[] texts;
   final String[] texts2;
   public static boolean isModule16;

   public Enabled(String str, ModuleCategory moduleCategory, String[] module291, String[] module292) {
      super(str, "", moduleCategory);
      this.texts = module291;
      this.texts2 = module292;
      this.settingSetting1_1 = this.registerSetting(new BooleanSetting3("Enabled", "The module enabled state", false));
      this.settingSetting2_1 = this.registerSetting(new BooleanSetting6("Hidden", "The hidden state of the module in the arraylist", false, Enabled::isSettingSetting2Visible));
      this.settingSetting3 = this.registerSetting(new BooleanSetting2("Notify", "Notifies you when the module is toggled in chat", true, Enabled::isSettingSetting3Visible));
      ValueSetting valueSetting = new ValueSetting("Keybind", "The keybind to toggle the module", createSetting96(this.getConfigKey(), this::getSetting2));
      this.settingSetting4 = this.registerSetting(valueSetting);
   }

   @Override
   public void onDisable() {
      String[] module293 = this.texts;
      int module294 = module293.length;

      for (int index139 = 0; index139 < module294; index139++) {
         String str = module293[index139];
         if (!str.trim().startsWith("#")) {
            try {
               Managers.commandSourceChatScreenHelper
                  .getCommandDispatcher()
                  .execute(
                     Managers.commandSourceChatScreenHelper
                        .getCommandDispatcher()
                        .parse(str.trim(), Managers.commandSourceChatScreenHelper.getCommandSource())
                  );
            } catch (Exception exception) {
               exception.printStackTrace();
            }
         }
      }
   }

   @Override
   public void enable() {
      String[] chat43 = this.texts2;
      int chat44 = chat43.length;

      for (int index140 = 0; index140 < chat44; index140++) {
         String str = chat43[index140];
         if (!str.trim().startsWith("#")) {
            try {
               Managers.commandSourceChatScreenHelper
                  .getCommandDispatcher()
                  .execute(
                     Managers.commandSourceChatScreenHelper
                        .getCommandDispatcher()
                        .parse(str.trim(), Managers.commandSourceChatScreenHelper.getCommandSource())
                  );
            } catch (Exception exception) {
               exception.printStackTrace();
            }
         }
      }
   }

   @Override
   public String getLocalizedModuleName() {
      return this.getText2();
   }

   @Override
   public String computeSetting3() {
      return "";
   }

   @Override
   public void computeSetting() {
      this.settingSetting1_1.setValue(true);
      this.onDisable();
      if ((Boolean)this.settingSetting3.getValue() && client.world != null) {
         ChatUtils.sendMessageWithId("§2[+] §f" + this.getLocalizedModuleName(), this.hashCode());
      }
   }

   @Override
   public void disable() {
      this.settingSetting1_1.setValue(false);
      this.enable();
      if ((Boolean)this.settingSetting3.getValue() && client.world != null) {
         ChatUtils.sendMessageWithId("§4[-] §f" + this.getLocalizedModuleName(), this.hashCode());
      }
   }

   @Override
   public boolean isHidden() {
      return (Boolean)this.settingSetting2_1.getValue();
   }

   @Override
   public void setHidden(boolean isSetting145) {
      this.settingSetting2_1.setValue(isSetting145);
   }

   @Override
   public boolean isEnabled() {
      return (Boolean)this.settingSetting1_1.getValue();
   }

   @Override
   public void setKeybind(int setting385) {
      this.settingSetting4.setConfigContainer(this);
      ((KeybindSetting)this.settingSetting4).computeSetting20(setting385);
   }

   @Override
   public KeybindAction computeSetting2() {
      return (KeybindAction)this.settingSetting4.getValue();
   }

   @Override
   public boolean isModule4() {
      return (Boolean)this.settingSetting3.getValue();
   }

   @Override
   public void getModule(boolean isSetting146) {
      this.settingSetting3.setValue(isSetting146);
   }

   private static Boolean isSettingSetting3Visible() {
      return false;
   }

   private static Boolean isSettingSetting2Visible() {
      return false;
   }

   private static KeybindAction createSetting96(String str, Runnable runnable) {
      return new KeybindAction(str, -1, runnable);
   }
}
