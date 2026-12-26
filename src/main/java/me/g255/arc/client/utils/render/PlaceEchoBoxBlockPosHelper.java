package me.g255.arc.client.utils.render;

import java.awt.Color;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import me.g255.arc.client.config.ConfigContainer;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.model.render.FadeShrinkMode;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.render.PlaceEcho;
import me.g255.arc.client.render.BoxRenderer;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;

public class PlaceEchoBoxBlockPosHelper {
   public final BlockPos pos;
   public final StopwatchImpl stopwatchImpl;
   public boolean isModule97;
   public Box box;
   final PlaceEcho placeEcho;
   public static boolean isSetting102;

   public PlaceEchoBoxBlockPosHelper(PlaceEcho placeEcho2, BlockPos config147) {
      this.placeEcho = placeEcho2;
      this.pos = config147;
      this.stopwatchImpl = new StopwatchImpl();
      this.isModule97 = (Boolean)placeEcho2.noFail.getValue();
      this.box = new Box(this.pos);
   }

   public boolean isSetting20(Render3DContext render3DContext) {
      if (!this.isModule97) {
         BlockPos setting1017 = this.pos;
         if (ConfigContainer.client.world.isAir(setting1017)) {
            Setting setting1018 = this.placeEcho.blockedSide;
            Box setting1019 = this.box;
            BoxRenderer boxRenderer2 = render3DContext.boxRenderer;
            Box setting1020 = setting1019;
            Color color = (Color)setting1018.getValue();
            setting1018 = this.placeEcho.blockedLine;
            Color setting1021 = color;
            Box setting1022 = setting1020;
            boxRenderer2 = boxRenderer2;
            setting1020 = setting1022;
            color = setting1021;
            Color setting1023 = (Color)setting1018.getValue();
            setting1018 = this.placeEcho.boxMode;
            Color setting1024 = setting1023;
            Color setting1025 = color;
            Box setting1026 = setting1020;
            boxRenderer2 = boxRenderer2;
            setting1020 = setting1026;
            color = setting1025;
            setting1023 = setting1024;
            ShapeMode shapeMode = (ShapeMode)setting1018.getValue();
            Color setting1027 = setting1023;
            Color setting1028 = color;
            setting1026 = setting1020;
            boxRenderer2.computeColor16(setting1026, setting1028, setting1027, shapeMode, 0);
            return this.stopwatchImpl.hasElapsed((Number)this.placeEcho.timeOut.getValue());
         }

         this.isModule97 = true;
         this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
      }

      double color866 = (double)this.stopwatchImpl.getElapsedTime() / ((Integer)this.placeEcho.fadeTime.getValue()).intValue();
      if (color866 >= 1.0) {
         return true;
      }

      color866 = ((Easing)this.placeEcho.easing.getValue()).ease(color866);
      double timestamp56;
      if (this.placeEcho.mode.getValue() != FadeShrinkMode.FADESHRINKMODE && this.placeEcho.mode.getValue() != FadeShrinkMode.otherFADESHRINKMODE) {
         timestamp56 = 1.0;
      } else {
         timestamp56 = 1.0 - color866;
      }

      double setting1029 = timestamp56;
      if (this.placeEcho.mode.getValue() != FadeShrinkMode.Shrink && this.placeEcho.mode.getValue() != FadeShrinkMode.otherFADESHRINKMODE) {
         timestamp56 = 0.0;
      } else {
         timestamp56 = color866;
      }

      double setting1030 = timestamp56;
      double setting1031;
      double setting1032 = setting1031 = -setting1030 * 0.5;
      double setting1033 = -setting1030 * 0.5;
      Box setting1034 = this.box.expand(setting1033, setting1032, setting1031);
      Setting setting1035 = this.placeEcho.side;
      BoxRenderer setting1036 = render3DContext.boxRenderer;
      Color setting1037 = ColorUtils.withAlpha((Color)setting1035.getValue(), (int)(((Color)this.placeEcho.side.getValue()).getAlpha() * setting1029));
      setting1035 = this.placeEcho.line;
      Color setting1038 = setting1037;
      setting1036 = setting1036;
      setting1037 = setting1038;
      Color setting1039 = ColorUtils.withAlpha((Color)setting1035.getValue(), (int)(((Color)this.placeEcho.line.getValue()).getAlpha() * setting1029));
      setting1035 = this.placeEcho.boxMode;
      setting1038 = setting1039;
      Color setting1040 = setting1037;
      setting1036 = setting1036;
      setting1037 = setting1040;
      setting1039 = setting1038;
      ShapeMode shapeMode2 = (ShapeMode)setting1035.getValue();
      setting1038 = setting1039;
      setting1040 = setting1037;
      setting1036.computeColor16(setting1034, setting1040, setting1038, shapeMode2, 0);
      return false;
   }
}
