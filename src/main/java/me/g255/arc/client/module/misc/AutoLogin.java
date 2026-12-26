package me.g255.arc.client.module.misc;

import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.OnGameJoinEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.setting.StringSetting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoLogin extends ClientModule {
   private final StopwatchImpl stopwatchImpl = new StopwatchImpl();
   private boolean isModule39 = false;
   Setting password = this.registerSetting(new StringSetting("Password", "login password", ""));
   Setting command = this.registerSetting(new StringSetting("Command", "login command", "/l"));
   Setting numberSetting1 = this.registerSetting(new NumberSetting("Delay", "login delay", 0.0F, 0.5F, 5.0F));
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Notify", "login success send message", true));
   public static boolean isModule40;

   public AutoLogin() {
      super("AutoLogin", "", ModuleCategory.MOVEMENT25);
   }

   @EventListener
   public void onOnGameJoin(OnGameJoinEvent onGameJoinEvent) {
      if (this.isEnabled()) {
         String str = (String)this.password.getValue();
         if (str != null && !str.isEmpty()) {
            this.isModule39 = true;
            this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
         } else {
            if ((Boolean)this.booleanSetting1_1.getValue()) {
               ChatUtils.sendMessage("No password provided");
            }
         }
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (this.isModule39) {
            float setting477 = (Float)this.numberSetting1.getValue();
            if (this.stopwatchImpl.hasElapsed((long)(setting477 * 1000.0F))) {
               String str = (String)this.command.getValue();
               String setting478 = (String)this.password.getValue();
               if (str == null || str.isEmpty()) {
                  str = "/l";
               }

               ChatUtils.getChat3(str + " " + setting478);
               if ((Boolean)this.booleanSetting1_1.getValue()) {
                  ChatUtils.sendMessage("Login command sent");
               }

               this.isModule39 = false;
            }
         }
      }
   }
}
