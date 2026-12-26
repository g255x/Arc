package me.g255.arc.client.module;

import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.combat.AttackWindowCounter;

public class FPS extends DrawRenderModule {
   public FPS() {
      super("FPS", "");
   }

   Setting postEffect = this.registerSetting(new BooleanSetting("ShowLow", "0.1% low fps", true));
   private final AttackWindowCounter unidentifiedHelper11 = new AttackWindowCounter();
   private static long lastSetting;
   private static long firstSetting;
   private static long tempSetting;
   private static long newSetting;

   @Override
   public void onPreRender() {
      this.unidentifiedHelper11.createTimestamp();
      Object[] setting407 = new Object[]{this.unidentifiedHelper11.createMovement2()};
      this.text = String.format("FPS §f%d", setting407);
      if ((Boolean)this.postEffect.getValue()) {
         long timestamp22 = System.nanoTime();
         long timestamp23 = timestamp22 - firstSetting;
         firstSetting = timestamp22;
         if (timestamp23 > tempSetting) {
            tempSetting = timestamp23;
         }

         if (timestamp22 - lastSetting > 1000000000L) {
            lastSetting = timestamp22;
            newSetting = tempSetting;
            tempSetting = 0L;
         }

         double amount81 = 1.0E9 / newSetting;
         this.text = this.text + "§7[" + (int)amount81 + "]";
      }

      super.onPreRender();
   }
}
