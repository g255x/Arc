package me.g255.arc.client.module;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Direction.AxisDirection;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.world.DirectionUtils;

public class Direction extends DrawRenderModule {
   public Direction() {
      super("Direction", "");
   }

   Setting postEffect = this.registerSetting(new BooleanSetting("Rotation", "Displays player yaw and pitch", false));

   @Override
   public void onPreRender() {
      net.minecraft.util.math.Direction direction = client.player.getHorizontalFacing();
      String str = DirectionUtils.createIndex11(direction);
      String setting379 = DirectionUtils.createIndex12(direction.getAxis());
      String setting380;
      Direction setting381;
      String setting382;
      Object[] setting383;
      Object[] movement50;
      byte movement51;
      String movement52;
      if (direction.getDirection() == AxisDirection.POSITIVE) {
         Object[] movement53 = new Object[]{(int)MathHelper.wrapDegrees(Managers.movementTracker.getAmount9())};
         setting380 = String.format(", %s", movement53);
         setting381 = this;
         setting382 = "%s §7[§f%s%s%s§7]";
         setting383 = new Object[]{str, setting379, null, null};
         movement50 = setting383;
         movement51 = 2;
         movement52 = "+";
      } else {
         Object[] movement54 = new Object[]{(int)MathHelper.wrapDegrees(Managers.movementTracker.getAmount9())};
         setting380 = String.format(", %s", movement54);
         setting381 = this;
         setting382 = "%s §7[§f%s%s%s§7]";
         setting383 = new Object[]{str, setting379, null, null};
         movement50 = setting383;
         movement51 = 2;
         movement52 = "-";
      }

      movement50[movement51] = movement52;
      setting383[3] = (Boolean)this.postEffect.getValue() ? setting380 : "";
      Object[] value92 = setting383;
      setting381.text = String.format(setting382, value92);
      super.onPreRender();
   }
}
