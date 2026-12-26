package me.g255.arc.client.combat;

import java.awt.Color;
import java.util.Iterator;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.model.render.SliderFadeMode;
import me.g255.arc.client.module.combat.AutoCrystal;
import me.g255.arc.client.module.render.PhantomView;
import me.g255.arc.client.render.BoxRenderer;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.combat.RoundingUtils;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoCrystalVec3dBlockPosManager {
   public Vec3d vec;
   public Vec3d nextCrystal;
   public double otherCrystal = 0.0;

   @EventListener
   public void getCrystal2(Render3DContext render3DContext) {
      AutoCrystal autoCrystal = AutoCrystal.createCrystal23();
      if (((SliderFadeMode)autoCrystal.render.getValue()).isFlag24()) {
         if (((SliderFadeMode)autoCrystal.render.getValue()).isFlag26()) {
            Iterator crystal83 = autoCrystal.map.entrySet().iterator();

            label124:
            while (true) {
               if (!crystal83.hasNext()) {
                  if ((Boolean)autoCrystal.renderDamage.getValue()) {
                  }
                  break;
               }

               Entry entry = (Entry)crystal83.next();
               if (entry.getKey() != autoCrystal.pos) {
                  if (((EasingAnimation)entry.getValue()).getEasedProgress() > 0.0) {
                     label119:
                     while (true) {
                        BlockPos crystal84 = (BlockPos)entry.getKey();
                        double crystal85 = ((EasingAnimation)entry.getValue()).getEasedProgress();

                        label117:
                        while (true) {
                           ((EasingAnimation)entry.getValue()).setReverse(false);
                           int crystal86 = (int)(((Color)autoCrystal.side.getValue()).getAlpha() * ((EasingAnimation)entry.getValue()).getEasedProgress());
                           int crystal87 = (int)(((Color)autoCrystal.line.getValue()).getAlpha() * ((EasingAnimation)entry.getValue()).getEasedProgress());
                           Color color = ColorUtils.withAlpha((Color)autoCrystal.side.getValue(), crystal86);
                           Color crystal88 = ColorUtils.withAlpha((Color)autoCrystal.line.getValue(), crystal87);
                           BoxRenderer boxRenderer2 = render3DContext.boxRenderer;
                           BlockPos crystal89 = (BlockPos)entry.getKey();
                           Setting crystal90 = autoCrystal.boxMode;
                           BlockPos crystal91 = crystal89;
                           boxRenderer2 = boxRenderer2;
                           crystal89 = crystal91;
                           ShapeMode shapeMode = (ShapeMode)crystal90.getValue();
                           crystal91 = crystal89;
                           boxRenderer2.computeColor15(crystal91, color, crystal88, shapeMode);

                           while (crystal83.hasNext()) {
                              entry = (Entry)crystal83.next();
                              if (entry.getKey() != autoCrystal.pos) {
                                 if (((EasingAnimation)entry.getValue()).getEasedProgress() > crystal85) {
                                    continue label119;
                                 }
                                 continue label117;
                              }
                           }

                           if ((Boolean)autoCrystal.renderDamage.getValue() && crystal84 != null) {
                              StringBuilder stringBuilder = new StringBuilder();
                              if ((Boolean)autoCrystal.renderDamage.getValue()) {
                                 if ((Boolean)autoCrystal.targetDamage.getValue()) {
                                    StringBuilder crystal92 = stringBuilder;
                                    double crystal93 = RoundingUtils.createScale(autoCrystal.crystal15, 1);
                                    crystal92.append(crystal93);
                                 }

                                 if ((Boolean)autoCrystal.targetDamage.getValue() && (Boolean)autoCrystal.selfDamage.getValue()) {
                                    stringBuilder.append("/");
                                 }

                                 if ((Boolean)autoCrystal.selfDamage.getValue()) {
                                    StringBuilder crystal94 = stringBuilder;
                                    double crystal95 = RoundingUtils.createScale(autoCrystal.crystal16, 1);
                                    crystal94.append(crystal95);
                                 }
                              }

                              MatrixStack matrices2 = render3DContext.matrices;
                              String str = stringBuilder.toString();
                              MatrixStack matrices3 = matrices2;
                              String crystal96 = str;
                              Vec3d crystal97 = crystal84.toCenterPos();
                              int crystal98 = colorFromInt((int)(255.0 * crystal85)).getRGB();
                              Vec3d crystal99 = crystal97;
                              str = crystal96;
                              RenderUtils.renderMatrix26(matrices3, str, crystal99, crystal98);
                           }
                           break label124;
                        }
                     }
                  }

                  ((EasingAnimation)entry.getValue()).setReverse(false);
                  int crystal100 = (int)(((Color)autoCrystal.side.getValue()).getAlpha() * ((EasingAnimation)entry.getValue()).getEasedProgress());
                  int crystal101 = (int)(((Color)autoCrystal.line.getValue()).getAlpha() * ((EasingAnimation)entry.getValue()).getEasedProgress());
                  Color crystal102 = ColorUtils.withAlpha((Color)autoCrystal.side.getValue(), crystal100);
                  Color crystal103 = ColorUtils.withAlpha((Color)autoCrystal.line.getValue(), crystal101);
                  BoxRenderer crystal104 = render3DContext.boxRenderer;
                  BlockPos crystal105 = (BlockPos)entry.getKey();
                  Setting crystal106 = autoCrystal.boxMode;
                  BlockPos crystal107 = crystal105;
                  crystal104 = crystal104;
                  crystal105 = crystal107;
                  ShapeMode shapeMode2 = (ShapeMode)crystal106.getValue();
                  crystal107 = crystal105;
                  crystal104.computeColor15(crystal107, crystal102, crystal103, shapeMode2);
               }
            }
         } else if (((SliderFadeMode)autoCrystal.render.getValue()).isFlag25()) {
            BlockPos crystal108 = autoCrystal.pos;
            if (crystal108 != null) {
               this.vec = crystal108.toCenterPos();
            }

            if (this.vec == null) {
               return;
            }

            if ((Double)autoCrystal.fadeSpeed.getValue() >= 1.0) {
               double crystal109;
               if (autoCrystal.stopwatch.hasElapsed((long)((Double)autoCrystal.startFade.getValue() * 1000.0))) {
                  crystal109 = 0.0;
               } else {
                  crystal109 = 0.5;
               }

               this.otherCrystal = crystal109;
            } else {
               double crystal110 = this.otherCrystal;
               boolean isCrystal44 = autoCrystal.stopwatch.hasElapsed((long)((Double)autoCrystal.startFade.getValue() * 1000.0));
               double crystal111 = crystal110;
               double crystal112;
               if (isCrystal44) {
                  crystal111 = 0.0;
                  crystal112 = crystal111;
               } else {
                  crystal111 = 0.5;
                  crystal112 = crystal111;
               }

               this.otherCrystal = PhantomView.getBlock3(crystal112, crystal111, (Double)autoCrystal.fadeSpeed.getValue() / 10.0);
            }

            if (this.otherCrystal == 0.0) {
               this.nextCrystal = null;
               return;
            }

            if (this.nextCrystal != null && !((Double)autoCrystal.sliderSpeed.getValue() >= 1.0)) {
               this.nextCrystal = new Vec3d(
                  PhantomView.getBlock3(this.nextCrystal.x, this.vec.x, (Double)autoCrystal.sliderSpeed.getValue() / 10.0),
                  PhantomView.getBlock3(this.nextCrystal.y, this.vec.y, (Double)autoCrystal.sliderSpeed.getValue() / 10.0),
                  PhantomView.getBlock3(this.nextCrystal.z, this.vec.z, (Double)autoCrystal.sliderSpeed.getValue() / 10.0)
               );
            } else {
               this.nextCrystal = this.vec;
            }

            Box box = new Box(this.nextCrystal, this.nextCrystal);
            if ((Boolean)autoCrystal.shrink.getValue()) {
               Box crystal113 = box;
               double crystal114 = this.otherCrystal;
               box = crystal113.expand(crystal114);
            } else {
               box = box.expand(0.5);
            }

            Setting crystal115 = autoCrystal.side;
            BoxRenderer boxRenderer3 = render3DContext.boxRenderer;
            Color crystal116 = ColorUtils.withAlpha((Color)crystal115.getValue(), (int)(((Color)autoCrystal.side.getValue()).getAlpha() * this.otherCrystal * 2.0));
            crystal115 = autoCrystal.line;
            Color crystal117 = crystal116;
            boxRenderer3 = boxRenderer3;
            crystal116 = crystal117;
            Color crystal118 = ColorUtils.withAlpha((Color)crystal115.getValue(), (int)(((Color)autoCrystal.line.getValue()).getAlpha() * this.otherCrystal * 2.0));
            crystal115 = autoCrystal.boxMode;
            crystal117 = crystal118;
            Color crystal119 = crystal116;
            boxRenderer3 = boxRenderer3;
            crystal116 = crystal119;
            crystal118 = crystal117;
            ShapeMode shapeMode3 = (ShapeMode)crystal115.getValue();
            crystal117 = crystal118;
            crystal119 = crystal116;
            boxRenderer3.computeColor16(box, crystal119, crystal117, shapeMode3, 0);
            if ((Boolean)autoCrystal.renderDamage.getValue() && this.nextCrystal != null && !autoCrystal.stopwatch.hasElapsed((long)((Double)autoCrystal.startFade.getValue() * 1000.0))) {
               StringBuilder crystal120 = new StringBuilder();
               if ((Boolean)autoCrystal.renderDamage.getValue()) {
                  if ((Boolean)autoCrystal.targetDamage.getValue()) {
                     StringBuilder crystal121 = crystal120;
                     double crystal122 = RoundingUtils.createScale(autoCrystal.crystal15, 1);
                     crystal121.append(crystal122);
                  }

                  if ((Boolean)autoCrystal.targetDamage.getValue() && (Boolean)autoCrystal.selfDamage.getValue()) {
                     crystal120.append("/");
                  }

                  if ((Boolean)autoCrystal.selfDamage.getValue()) {
                     StringBuilder crystal123 = crystal120;
                     double crystal124 = RoundingUtils.createScale(autoCrystal.crystal16, 1);
                     crystal123.append(crystal124);
                  }
               }

               MatrixStack matrices4 = render3DContext.matrices;
               String crystal125 = crystal120.toString();
               Vec3d crystal126 = this.nextCrystal;
               Color crystal127 = colorFromInt((int)(255.0 * this.otherCrystal * 2.0));
               Vec3d crystal128 = crystal126;
               String crystal129 = crystal125;
               MatrixStack matrices5 = matrices4;
               int crystal130 = crystal127.getRGB();
               RenderUtils.renderMatrix26(matrices5, crystal129, crystal128, crystal130);
            }
         }
      }

      if (((SliderFadeMode)autoCrystal.render.getValue()).isFlag26()) {
         Set set = autoCrystal.map.entrySet();
         Predicate predicate = new Predicate() {
            @Override
            public boolean test(Object render3DContext) {
               return AutoCrystalVec3dBlockPosManager.isCrystal18((Entry)render3DContext);
            }
         };
         set.removeIf(predicate);
         if (autoCrystal.pos != null && autoCrystal.isCrystal31()) {
            EasingAnimation unidentifiedHelper7 = createCrystal2((float)((Integer)autoCrystal.fadeTime.getValue()).intValue());
            BlockPos crystal131 = autoCrystal.pos;
            autoCrystal.map.put(crystal131, unidentifiedHelper7);
         }
      }
   }

   static boolean isCrystal18(Entry entry) {
      boolean isCrystal45;
      if (((EasingAnimation)entry.getValue()).getEasedProgress() == 0.0) {
         isCrystal45 = true;
      } else {
         isCrystal45 = false;
      }

      return isCrystal45;
   }

   private static EasingAnimation createCrystal2(float color16) {
      return new EasingAnimation(true, color16);
   }

   private static Color colorFromInt(int color17) {
      return new Color(255, 255, 255, color17);
   }
}
