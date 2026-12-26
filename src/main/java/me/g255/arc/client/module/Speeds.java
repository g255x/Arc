package me.g255.arc.client.module;

import java.text.DecimalFormat;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.model.movement.SpeedsKMHBPSMode;
import me.g255.arc.client.module.misc.Timer;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;

public class Speeds extends DrawRenderModule {
   public Speeds() {
      super("Speeds", "");
   }

   Setting kMHBPSMode = this.registerSetting(new EnumSetting("Speed", "Displays the current movement speed of the player", SpeedsKMHBPSMode.K_M_H, SpeedsKMHBPSMode.values()));
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Correct", "Display real speed", true));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("WithY", "With y speed", false));
   private final DecimalFormat decimalFormat = new DecimalFormat("0.0#");
   Vec3d vec;
   Vec3d setting18;
   StopwatchImpl stopwatchImpl = new StopwatchImpl();

   @Override
   public void onPreRender() {
      double setting816;
      if ((Boolean)this.booleanSetting1_1.getValue()) {
         if (this.stopwatchImpl.hasElapsed(500)) {
            this.vec = this.setting18;
            this.setting18 = client.player.getPos();
            this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
         }

         if (this.vec != null && this.setting18 != null) {
            double setting817 = (this.vec.getX() - this.setting18.getX()) / 10.0;
            double setting818 = (this.vec.getY() - this.setting18.getY()) / 10.0 * ((Boolean)this.booleanSetting2_1.getValue() ? 1 : 0);
            double setting819 = (this.vec.getZ() - this.setting18.getZ()) / 10.0;
            if (this.kMHBPSMode.getValue() == SpeedsKMHBPSMode.K_M_H) {
               setting816 = Math.sqrt(setting817 * setting817 + setting819 * setting819 + setting818 * setting818) / 1000.0 / 1.388888888888889E-5;
            } else {
               setting817 *= 20.0;
               setting818 *= 20.0;
               setting819 *= 20.0;
               setting816 = Math.abs(Math.sqrt(setting817 * setting817 + setting819 * setting819 + setting818 * setting818));
            }
         } else {
            setting816 = 0.0;
         }
      } else {
         double setting820 = client.player.getX() - client.player.prevX;
         double setting821 = (client.player.getY() - client.player.prevY) * ((Boolean)this.booleanSetting2_1.getValue() ? 1 : 0);
         double setting822 = client.player.getZ() - client.player.prevZ;
         float setting823 = Timer.createSetting108().isEnabled() ? Timer.createSetting108().getEvent53() : 1.0F;
         if (this.kMHBPSMode.getValue() == SpeedsKMHBPSMode.K_M_H) {
            setting816 = Math.sqrt(setting820 * setting820 + setting822 * setting822 + setting821 * setting821) / 1000.0 / 1.388888888888889E-5 * setting823;
         } else {
            setting820 *= 20.0;
            setting821 *= 20.0;
            setting822 *= 20.0;
            setting816 = Math.abs(Math.sqrt(setting820 * setting820 + setting822 * setting822 + setting821 * setting821)) * setting823;
         }
      }

      Object[] speed29 = new Object[2];
      double speed30 = setting816;
      speed29[0] = this.decimalFormat.format(speed30);
      speed29[1] = this.kMHBPSMode.getValue() == SpeedsKMHBPSMode.K_M_H ? "km/h" : "b/s";
      Object[] speed31 = speed29;
      this.text = String.format("Speed §f%s%s", speed31);
      super.onPreRender();
   }
}
