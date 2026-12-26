package me.g255.arc.client.utils.combat;

import java.awt.Color;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.combat.AutoAnchor;
import me.g255.arc.client.module.render.PhantomView;
import me.g255.arc.client.render.BoxRenderer;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoAnchorVec3dBoxHelper {
   public Vec3d vec;
   public Vec3d anchor15;
   public double anchor14 = 0.0;

   @EventListener
   public void getAnchor(Render3DContext render3DContext) {
      AutoAnchor autoAnchor = AutoAnchor.createAnchor();
      if ((Boolean)autoAnchor.render.getValue()) {
         BlockPos anchor55 = autoAnchor.pos;
         if (anchor55 != null) {
            this.vec = anchor55.toCenterPos();
         }

         if (this.vec == null) {
            return;
         }

         if ((Double)autoAnchor.fadeSpeed.getValue() >= 1.0) {
            double anchor56;
            if (autoAnchor.stopwatch.hasElapsed((long)((Double)autoAnchor.startFade.getValue() * 1000.0))) {
               anchor56 = 0.0;
            } else {
               anchor56 = 0.5;
            }

            this.anchor14 = anchor56;
         } else {
            double anchor57 = this.anchor14;
            boolean newIsAnchor = autoAnchor.stopwatch.hasElapsed((long)((Double)autoAnchor.startFade.getValue() * 1000.0));
            double anchor58 = anchor57;
            double anchor59;
            if (newIsAnchor) {
               anchor58 = 0.0;
               anchor59 = anchor58;
            } else {
               anchor58 = 0.5;
               anchor59 = anchor58;
            }

            this.anchor14 = PhantomView.getBlock3(anchor59, anchor58, (Double)autoAnchor.fadeSpeed.getValue() / 10.0);
         }

         if (this.anchor14 == 0.0) {
            this.anchor15 = null;
            return;
         }

         if (this.anchor15 != null && !((Double)autoAnchor.sliderSpeed.getValue() >= 1.0)) {
            this.anchor15 = new Vec3d(
               PhantomView.getBlock3(this.anchor15.x, this.vec.x, (Double)autoAnchor.sliderSpeed.getValue() / 10.0),
               PhantomView.getBlock3(this.anchor15.y, this.vec.y, (Double)autoAnchor.sliderSpeed.getValue() / 10.0),
               PhantomView.getBlock3(this.anchor15.z, this.vec.z, (Double)autoAnchor.sliderSpeed.getValue() / 10.0)
            );
         } else {
            this.anchor15 = this.vec;
         }

         Box box = new Box(this.anchor15, this.anchor15);
         if ((Boolean)autoAnchor.shrink.getValue()) {
            Box anchor60 = box;
            double anchor61 = this.anchor14;
            box = anchor60.expand(anchor61);
         } else {
            box = box.expand(0.5);
         }

         Setting anchor62 = autoAnchor.side;
         BoxRenderer boxRenderer2 = render3DContext.boxRenderer;
         Color anchor63 = ColorUtils.withAlpha((Color)anchor62.getValue(), (int)(((Color)autoAnchor.side.getValue()).getAlpha() * this.anchor14 * 2.0));
         anchor62 = autoAnchor.line;
         Color color = anchor63;
         boxRenderer2 = boxRenderer2;
         anchor63 = color;
         Color anchor64 = ColorUtils.withAlpha((Color)anchor62.getValue(), (int)(((Color)autoAnchor.line.getValue()).getAlpha() * this.anchor14 * 2.0));
         anchor62 = autoAnchor.boxMode;
         color = anchor64;
         Color anchor65 = anchor63;
         boxRenderer2 = boxRenderer2;
         anchor63 = anchor65;
         anchor64 = color;
         ShapeMode shapeMode = (ShapeMode)anchor62.getValue();
         color = anchor64;
         anchor65 = anchor63;
         boxRenderer2.computeColor16(box, anchor65, color, shapeMode, 0);
         if ((Boolean)autoAnchor.renderDamage.getValue() && this.anchor15 != null && !autoAnchor.stopwatch.hasElapsed((long)((Double)autoAnchor.startFade.getValue() * 1000.0))) {
            StringBuilder stringBuilder = new StringBuilder();
            if ((Boolean)autoAnchor.renderDamage.getValue()) {
               if ((Boolean)autoAnchor.targetDamage.getValue()) {
                  StringBuilder anchor66 = stringBuilder;
                  double anchor67 = RoundingUtils.createScale(autoAnchor.anchor9, 1);
                  anchor66.append(anchor67);
               }

               if ((Boolean)autoAnchor.targetDamage.getValue() && (Boolean)autoAnchor.selfDamage.getValue()) {
                  stringBuilder.append("/");
               }

               if ((Boolean)autoAnchor.selfDamage.getValue()) {
                  StringBuilder anchor68 = stringBuilder;
                  double anchor69 = RoundingUtils.createScale(autoAnchor.anchor10, 1);
                  anchor68.append(anchor69);
               }
            }

            MatrixStack matrices2 = render3DContext.matrices;
            String str = stringBuilder.toString();
            Vec3d anchor70 = this.anchor15;
            Color anchor71 = colorFromInt((int)(255.0 * this.anchor14 * 2.0));
            Vec3d anchor72 = anchor70;
            String anchor73 = str;
            MatrixStack matrices3 = matrices2;
            int matrix544 = anchor71.getRGB();
            RenderUtils.renderMatrix26(matrices3, anchor73, anchor72, matrix544);
         }
      }
   }

   private static Color colorFromInt(int matrix545) {
      return new Color(255, 255, 255, matrix545);
   }
}
