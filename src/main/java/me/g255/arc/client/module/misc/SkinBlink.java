package me.g255.arc.client.module.misc;

import java.util.Set;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.player.PlayerModelPart;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.mixin.GameOptionsMixin;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class SkinBlink extends ClientModule {
   private final Stopwatch stopwatch = new StopwatchImpl();
   Setting speed = this.registerSetting(new NumberSetting("Speed", "The speed to toggle the player model parts", 0.0F, 0.1F, 20.0F));
   Setting random = this.registerSetting(new BooleanSetting("Random", "Randomizes the toggling of each skin model part", false));
   private Set set;

   public SkinBlink() {
      super("SkinBlink", "Toggles the skin model rendering", ModuleCategory.MOVEMENT25);
   }

   @Override
   public void onDisable() {
      if (client.options != null) {
         this.set = ((GameOptionsMixin)client.options).getPlayerModelParts();
      }
   }

   @Override
   public void enable() {
      if (this.set != null && client.options != null) {
         PlayerModelPart[] playerModelParts = PlayerModelPart.values();
         int event1041 = playerModelParts.length;

         for (int index168 = 0; index168 < event1041; index168++) {
            PlayerModelPart playerModelPart = playerModelParts[index168];
            GameOptions setting520 = client.options;
            boolean isSetting161 = this.set.contains(playerModelPart);
            setting520.togglePlayerModelPart(playerModelPart, isSetting161);
         }
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.otherEVENT) {
         Setting setting521 = this.speed;
         if (this.stopwatch.hasElapsed((Float)setting521.getValue() * 1000.0F)) {
            Set setting522 = ((GameOptionsMixin)client.options).getPlayerModelParts();
            PlayerModelPart[] playerModelParts = PlayerModelPart.values();
            int setting523 = playerModelParts.length;

            for (int index169 = 0; index169 < setting523; index169++) {
               PlayerModelPart playerModelPart = playerModelParts[index169];
               GameOptions setting524 = client.options;
               boolean isSetting162 = (Boolean)this.random.getValue();
               GameOptions gameOptions = setting524;
               if (isSetting162) {
                  setting524 = gameOptions;
                  Math.random();
                  setting524 = setting524;
                  isSetting162 = true;
                  gameOptions = setting524;
               } else {
                  setting524 = gameOptions;
                  isSetting162 = setting522.contains(playerModelPart);
                  gameOptions = setting524;
                  if (!isSetting162) {
                     setting524 = gameOptions;
                     isSetting162 = true;
                     gameOptions = setting524;
                  } else {
                     setting524 = gameOptions;
                     isSetting162 = false;
                     gameOptions = setting524;
                  }
               }

               setting524 = gameOptions;
               boolean currentIsTimestamp = isSetting162;
               setting524.togglePlayerModelPart(playerModelPart, currentIsTimestamp);
            }

            this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
         }
      }
   }
}
