package me.g255.arc.client.utils.render;

import java.awt.Color;
import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.render.PopChams;
import me.g255.arc.client.player.PlayerWorldOtherClientPlayerEntity;
import me.g255.arc.client.setting.Setting;

public class PopChamsVec3dPlayerHelper extends PlayerWorldOtherClientPlayerEntity {
   public final UUID module170;
   private final SmoothedValue unidentifiedHelper9;
   final PopChams popChams;
   private static final String module169 = "ghost";

   public PopChamsVec3dPlayerHelper(PopChams popChams2, PlayerEntity module400) {
      super(module400, "ghost", false);
      this.popChams = popChams2;
      this.module170 = module400.getUuid();
      this.unidentifiedHelper9 = new SmoothedValue();
   }

   public boolean isColor16(Render3DContext render3DContext) {
      double setting1041 = this.unidentifiedHelper9.createAmount(1.0, ((Integer)this.popChams.animationTime.getValue()).intValue(), (Easing)this.popChams.easing.getValue());
      if (setting1041 >= 1.0) {
         return true;
      }

      Color color;
      Color color867;
      if ((Boolean)this.popChams.fadeOut.getValue()) {
         color = ColorUtils.withAlpha((Color)this.popChams.side.getValue(), (int)(((Color)this.popChams.side.getValue()).getAlpha() * (1.0 - setting1041)));
         color867 = ColorUtils.withAlpha((Color)this.popChams.line.getValue(), (int)(((Color)this.popChams.line.getValue()).getAlpha() * (1.0 - setting1041)));
      } else {
         color = (Color)this.popChams.side.getValue();
         color867 = (Color)this.popChams.line.getValue();
      }

      Vec3d vec = this.getPos();
      double setting1042 = vec.getX();
      double setting1043 = vec.getY() + ((Float)this.popChams.totem8.getValue()).floatValue() * setting1041;
      double setting1044 = vec.getZ();
      double setting1045 = setting1043;
      double setting1046 = setting1042;
      this.setPos(setting1046, setting1045, setting1044);
      double setting1047 = ((Float)this.popChams.scale.getValue()).floatValue() + ((Float)this.popChams.scaleTo.getValue() - (Float)this.popChams.scale.getValue()) * setting1041;
      ShapeMode shapeMode = (ShapeMode)this.popChams.shape.getValue();
      Setting setting1048 = this.popChams.totem7;
      ShapeMode shapeMode2 = shapeMode;
      float setting1049 = (float)(((Float)setting1048.getValue()).floatValue() * setting1041);
      setting1048 = this.popChams.noSwing;
      float setting1050 = setting1049;
      ShapeMode shapeMode3 = shapeMode2;
      boolean isSetting248 = (Boolean)setting1048.getValue();
      setting1048 = this.popChams.sneaking;
      boolean isSetting249 = isSetting248;
      setting1050 = setting1050;
      ShapeMode shapeMode4 = shapeMode3;
      boolean isSetting250 = (Boolean)setting1048.getValue();
      boolean isSetting251 = isSetting249;
      setting1050 = setting1050;
      double setting1051 = setting1047;
      MatrixModelPartUtils.computeColor31(render3DContext, 1.0F, this, setting1051, color, color867, shapeMode4, setting1050, isSetting251, isSetting250);
      setting1042 = vec.getX();
      double setting1052 = vec.getZ();
      double setting1053 = vec.getY();
      double setting1054 = setting1042;
      this.setPos(setting1054, setting1053, setting1052);
      return false;
   }
}
