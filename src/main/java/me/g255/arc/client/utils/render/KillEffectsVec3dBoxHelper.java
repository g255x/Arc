package me.g255.arc.client.utils.render;

import java.awt.Color;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.utils.EasingAnimation;

public class KillEffectsVec3dBoxHelper {
   public final Vec3d vec;
   public static final Color color9 = new Color(0, 0, 0, 0);
   public final Color color;
   public boolean prevIsColor = true;
   public final EasingAnimation unidentifiedHelper7;
   private static final long color8 = 0L;

   public KillEffectsVec3dBoxHelper(Vec3d color842, Color color843, long color844) {
      this.unidentifiedHelper7 = createColor22((float)color844, Easing.QUINT_OUT);
      this.vec = color842;
      this.color = color843;
   }

   public boolean isColor25() {
      return this.prevIsColor;
   }

   public void createColor51(Render3DContext render3DContext) {
      boolean isColor39;
      if (this.unidentifiedHelper7.getEasedProgress() >= 0.97) {
         isColor39 = true;
      } else {
         isColor39 = false;
      }

      this.prevIsColor = isColor39;
      double color845 = this.unidentifiedHelper7.getEasedProgress() * 8.0;
      double color846 = (1.0 - this.unidentifiedHelper7.getEasedProgress()) * 1.2F;
      Box box = new Box(this.vec.x - color846, this.vec.y, this.vec.z - color846, this.vec.x + color846, this.vec.y + color845, this.vec.z + color846);
      render3DContext.boxRenderer.getColor15(box, ShapeMode.Sides, color9, this.color);
   }

   public KillEffectsVec3dBoxHelper createColor52() {
      this.unidentifiedHelper7.setTimestamp3();
      return this;
   }

   private static EasingAnimation createColor22(float color847, Easing easing) {
      return new EasingAnimation(true, '\u0000', color847, 496665058, '楚', easing);
   }
}
