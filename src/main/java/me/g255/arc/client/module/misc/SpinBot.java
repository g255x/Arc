package me.g255.arc.client.module.misc;

import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.model.movement.SpinBotOffStaticMode;
import me.g255.arc.client.model.movement.SpinBotOffStaticMode2;
import me.g255.arc.client.module.Module5;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class SpinBot extends Module5 {
   Setting module64 = this.registerSetting(new EnumSetting("Yaw", "The mode for the rotation yaw spin ", SpinBotOffStaticMode2.MOVEMENT15, SpinBotOffStaticMode2.values()));
   Setting pitch = this.registerSetting(new EnumSetting("Pitch", "The mode for the rotation pitch spin", SpinBotOffStaticMode.MOVEMENT12, SpinBotOffStaticMode.values()));
   Setting yawAdd = this.registerSetting(new NumberSetting("YawAdd", "The yaw to add during each rotation", -180.0F, 20.0F, 180.0F));
   Setting customPitch = this.registerSetting(new NumberSetting("CustomPitch", "The pitch to add during each rotation", -90.0F, 20.0F, 90.0F));
   Setting spinSpeed = this.registerSetting(new NumberSetting("SpinSpeed", "The yaw speed to rotate", 1.0F, 16.0F, 40.0F));
   Setting flipTicks = this.registerSetting(new NumberSetting("FlipTicks", "The number of ticks to wait between jitter", 2, 2, 20));
   private float setting60;
   private float setting61;
   private float setting62;
   private float setting63;
   public static boolean isSetting56;

   public SpinBot() {
      super("SpinBot", "Makes it harder to accurately aim at the player", ModuleCategory.MOVEMENT25, 50);
   }

   @Override
   public void onDisable() {
      if (client.player != null) {
         this.setting62 = client.player.getYaw();
         this.setting63 = client.player.getPitch();
      }
   }

   @EventListener
   // restored with CFR (compiles, call/field/constant fingerprint equals the deobf jar)
   public void computeEvent78(TickEntitiesPreEvent tickEntitiesPreEvent) {
       float event1042;
       float event1043;
       if (SpinBot.client.options.attackKey.isPressed() || SpinBot.client.options.useKey.isPressed()) {
           return;
       }
       switch (((SpinBotOffStaticMode2)((Object)this.module64.getValue())).ordinal()) {
           default: {
               SpinBot spinBot = this;
               throw SpinBot.getDecimalFormat();
           }
           case 4: {
               float yaw66;
               int yaw67 = SpinBot.client.player.age % (Integer)this.flipTicks.getValue();
               event1043 = SpinBot.client.player.getYaw();
               if (yaw67 == 0) {
                   float yaw68 = event1043;
                   event1043 = ((Float)this.yawAdd.getValue()).floatValue();
                   yaw66 = yaw68;
               } else {
                   float oldSpeed = event1043;
                   event1043 = -((Float)this.yawAdd.getValue()).floatValue();
                   yaw66 = oldSpeed;
               }
               event1043 = yaw66 + event1043;
               break;
           }
           case 3: {
               event1042 = this.setting60 + ((Float)this.spinSpeed.getValue()).floatValue();
               if (event1042 > 360.0f) {
                   event1043 = event1042 - 360.0f;
                   break;
               }
               event1043 = event1042;
               break;
           }
           case 2: {
               event1043 = this.setting62;
               break;
           }
           case 1: {
               event1043 = SpinBot.client.player.getYaw() + ((Float)this.yawAdd.getValue()).floatValue();
               break;
           }
           case 0: {
               event1043 = SpinBot.client.player.getYaw();
           }
       }
       this.setting60 = event1043;
       switch (((SpinBotOffStaticMode)((Object)this.pitch.getValue())).ordinal()) {
           default: {
               SpinBot spinBot = this;
               throw SpinBot.getDecimalFormat();
           }
           case 5: {
               event1042 = this.setting61 + 30.0f;
               if (event1042 > 90.0f) {
                   event1043 = -90.0f;
                   break;
               }
               if (event1042 < -90.0f) {
                   event1043 = 90.0f;
                   break;
               }
               event1043 = event1042;
               break;
           }
           case 4: {
               event1043 = 90.0f;
               break;
           }
           case 3: {
               event1043 = -90.0f;
               break;
           }
           case 2: {
               event1043 = this.setting63;
               break;
           }
           case 1: {
               event1043 = ((Float)this.customPitch.getValue()).floatValue();
               break;
           }
           case 0: {
               event1043 = SpinBot.client.player.getPitch();
           }
       }
       this.setting61 = event1043;
       this.getMovement2(this.setting60, this.setting61);
   }

   private static MatchException getDecimalFormat() {
      return new MatchException(null, null);
   }
}
