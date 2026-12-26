package me.g255.arc.client.module.render;

import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.OnKeyEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.KeybindSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Zoom extends ClientModule {
   Setting module139 = this.registerSetting(new NumberSetting("Zoom", "The zoom value", 10, 30, 50));
   Setting smoothCamera = this.registerSetting(new BooleanSetting("SmoothCamera", "Adds motion reduction to the camera", true));
   Setting zoomKey = this.registerSetting(new KeybindSetting("ZoomKey", "The zoom key bind", createSetting118(this.getConfigKey() + "-zoomkey", Zoom::isZoomKeyVisible)));
   private boolean isModule82;
   private boolean isModule83 = true;
   private boolean isModule84;
   private int module138 = 100;
   public static boolean isModule85;

   public Zoom() {
      super("Zoom", "Zooms in the camera perspective", ModuleCategory.RENDER);
   }

   @EventListener
   public void onOnKey(OnKeyEvent onKeyEvent) {
      if (onKeyEvent.getEvent19() != 2 && onKeyEvent.getEvent18() == ((KeybindAction)this.zoomKey.getValue()).createValue35()) {
         boolean isEvent244;
         if (onKeyEvent.getEvent19() == 1) {
            isEvent244 = true;
         } else {
            isEvent244 = false;
         }

         this.isModule84 = isEvent244;
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT && client.currentScreen == null) {
         if (this.isModule84) {
            if (this.isModule83) {
               this.module138 = (Integer)client.options.getFov().getValue();
               this.isModule83 = false;
            }

            GameOptions event1571 = client.options;
            boolean isEvent245 = (Boolean)this.smoothCamera.getValue();
            event1571.smoothCameraEnabled = isEvent245;
            client.options.hudHidden = true;
            SimpleOption simpleOption = client.options.getFov();
            Integer integer = (Integer)this.module139.getValue();
            simpleOption.setValue(integer);
            this.isModule82 = true;
         } else if (this.isModule82) {
            client.options.smoothCameraEnabled = false;
            client.options.hudHidden = false;
            SimpleOption simpleOption2 = client.options.getFov();
            Integer integer2 = this.module138;
            simpleOption2.setValue(integer2);
            this.isModule82 = false;
            this.isModule83 = true;
         }
      }
   }

   private static void isZoomKeyVisible() {
   }

   private static KeybindAction createSetting118(String str, Runnable runnable) {
      return new KeybindAction(str, 67, runnable);
   }
}
