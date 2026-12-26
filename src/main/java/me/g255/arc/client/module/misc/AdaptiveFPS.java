package me.g255.arc.client.module.misc;

import com.mojang.blaze3d.systems.RenderSystem;
import me.g255.arc.client.event.GetFramelimitEvent;
import me.g255.arc.client.event.OnKeyEvent;
import me.g255.arc.client.event.UpdateEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AdaptiveFPS extends ClientModule {
   Setting unfocused = this.registerSetting(new NumberSetting("Unfocused", "The FPS limit when game is in the background", 5, 30, 120));
   Setting module51 = this.registerSetting(new NumberSetting("Idle", "The FPS limit when game is idle (0 is unlimited)", 5, 30, 120));
   Setting idleTime = this.registerSetting(new NumberSetting("IdleTime", "Idle time (0 is disabled)", 0, 1, 10));
   Setting module50 = this.registerSetting(new NumberSetting("FPS", "The max FPS for game (0 is unlimited)", 0, 274, 1000));
   private static final StopwatchImpl module49 = new StopwatchImpl();

   public AdaptiveFPS() {
      super("AdaptiveFPS", "Reduces FPS when game is in the background", ModuleCategory.MOVEMENT25);
   }

   @EventListener(priority = 1)
   public void onUpdate(UpdateEvent updateEvent) {
      if (updateEvent.getEvent61() != 0.0 || updateEvent.getEvent62() != 0.0) {
         module49.resetStopwatch(29432, 5265492, (byte)40);
      }
   }

   @EventListener(priority = 1)
   public void onOnKey(OnKeyEvent onKeyEvent) {
      module49.resetStopwatch(29432, 5265492, (byte)40);
   }

   @EventListener
   public void onGetFramelimit(GetFramelimitEvent getFramelimitEvent) {
      if (!client.isWindowFocused()) {
         getFramelimitEvent.cancel();
         getFramelimitEvent.getEvent47((Integer)this.unfocused.getValue());
      } else if ((Integer)this.idleTime.getValue() > 0 && module49.hasElapsed((Integer)this.idleTime.getValue() * 60000)) {
         getFramelimitEvent.cancel();
         getFramelimitEvent.getEvent47((Integer)this.module51.getValue());
      } else {
         getFramelimitEvent.cancel();
         getFramelimitEvent.getEvent47(260);
         if ((Integer)this.module50.getValue() > 0) {
            RenderSystem.limitDisplayFPS((Integer)this.module50.getValue());
         }
      }
   }
}
