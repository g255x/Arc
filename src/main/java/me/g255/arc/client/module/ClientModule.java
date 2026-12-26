package me.g255.arc.client.module;

import net.minecraft.sound.SoundEvent;
import me.g255.arc.client.api.HiddenToggleable;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.BooleanSetting4;
import me.g255.arc.client.setting.KeybindSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.render.SmoothedValue;

public class ClientModule extends ModuleBase implements HiddenToggleable {
   public final SmoothedValue unidentifiedHelper9 = new SmoothedValue();
   public final SmoothedValue unidentifiedHelper92 = new SmoothedValue();
   public String module9 = "";
   Setting settingSetting1 = this.registerSetting(new BooleanSetting4("Enabled", "The module enabled state", false));
   Setting booleanSetting1 = this.registerSetting(new BooleanSetting("Hidden", "The hidden state of the module in the arraylist", false, ClientModule::isBooleanSetting1Visible));
   Setting booleanSetting2 = this.registerSetting(new BooleanSetting("Notify", "Notifies you when the module is toggled in chat", true, ClientModule::isBooleanSetting2Visible));
   Setting settingSetting2;
   public static boolean isModule13;
   private static boolean isModule14;

   public ClientModule(String str, String module280, ModuleCategory moduleCategory) {
      super(str, module280, moduleCategory);
      KeybindSetting keybindSetting = new KeybindSetting("Keybind", "The keybind to toggle the module", createModule19(this.getConfigKey(), this::getSetting2));
      this.settingSetting2 = this.registerSetting(keybindSetting);
   }

   public ClientModule(String str, String module281, ModuleCategory moduleCategory, Integer integer) {
      this(str, module281, moduleCategory);
      this.setKeybind(integer);
   }

   public Setting getBooleanSetting1() {
      return this.booleanSetting1;
   }

   @Override
   public boolean isHidden() {
      return (Boolean)this.booleanSetting1.getValue();
   }

   @Override
   public void setHidden(boolean isSetting107) {
      this.booleanSetting1.setValue(isSetting107);
   }

   public void getSetting2() {
      if (client.world != null && ColorHelper3.getInstance().isSetting38()) {
         SoundManager setting200 = Managers.soundManager;
         boolean isSetting108 = this.isEnabled();
         SoundManager soundManager2 = setting200;
         SoundManager soundManager3;
         SoundEvent soundEvent;
         if (isSetting108) {
            setting200 = soundManager2;
            soundEvent = SoundManager.event125;
            soundManager3 = setting200;
         } else {
            setting200 = soundManager2;
            soundEvent = SoundManager.event124;
            soundManager3 = setting200;
         }

         soundManager3.createEvent63(soundEvent);
      }

      if (this.isEnabled()) {
         this.disable();
      } else {
         this.computeSetting();
      }
   }

   public void computeSetting() {
      this.settingSetting1.setValue(true);
      this.onDisable();
      if ((Boolean)this.booleanSetting2.getValue() && client.world != null) {
         ChatUtils.sendMessageWithId("§2[+] §f" + this.getLocalizedModuleName(), this.hashCode());
      }
   }

   public void disable() {
      this.settingSetting1.setValue(false);
      this.enable();
      if ((Boolean)this.booleanSetting2.getValue() && client.world != null) {
         ChatUtils.sendMessageWithId("§4[-] §f" + this.getLocalizedModuleName(), this.hashCode());
      }
   }

   protected void onDisable() {
   }

   public void enable() {
   }

   public void setKeybind(int setting201) {
      this.settingSetting2.setConfigContainer(this);
      ((KeybindSetting)this.settingSetting2).computeSetting20(setting201);
   }

   public boolean isEnabled() {
      return (Boolean)this.settingSetting1.getValue();
   }

   public Setting getSettingSetting2() {
      return this.settingSetting2;
   }

   public KeybindAction computeSetting2() {
      return (KeybindAction)this.settingSetting2.getValue();
   }

   public boolean isModule4() {
      return (Boolean)this.booleanSetting2.getValue();
   }

   public void getModule(boolean isModule108) {
      this.booleanSetting2.setValue(isModule108);
   }

   private static Boolean isBooleanSetting2Visible() {
      // Notify 原先恒为 false（UI 里看不到，只能用 /notify module 切），
      // 结果就是"某些模块没有开关提示"却没法在设置面板里查。
      return true;
   }

   private static Boolean isBooleanSetting1Visible() {
      return false;
   }

   private static KeybindAction createModule19(String str, Runnable runnable) {
      return new KeybindAction(str, -1, runnable);
   }

   public static void createSetting56(boolean isSetting109) {
      isModule14 = isSetting109;
   }

   public static boolean isFlag10() {
      return false;
   }

   public static boolean isFlag13() {
      isFlag10();
      return true;
   }
}
