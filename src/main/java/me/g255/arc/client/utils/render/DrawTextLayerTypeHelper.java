package me.g255.arc.client.utils.render;

import java.awt.Color;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.Mc;
import me.g255.arc.client.mixin.TextRendererMixin;
import me.g255.arc.client.model.render.LinesTrianglesMode;
import me.g255.arc.client.model.render.ShaderUniformType;
import me.g255.arc.client.module.client.Font;
import me.g255.arc.client.render.ColorManager;

public class DrawTextLayerTypeHelper {
   public static DrawTextLayerTypeHelper drawTextLayerTypeHelper;
   public static DrawTextLayerTypeHelper drawTextLayerTypeHelper2;
   public final Vec3dGameRendererHelper vec3dGameRendererHelper;
   public final Vec3dGameRendererHelper vec3dGameRendererHelper2;

   public DrawTextLayerTypeHelper(boolean isModule120) {
      ColorManager module399 = isModule120 ? ColorManagerHolder.colorManager2 : ColorManagerHolder.colorManager;
      ShaderUniformType[] unidentifiedOptions = isModule120
         ? new ShaderUniformType[]{ShaderUniformType.tempCOLOR, ShaderUniformType.tempCOLOR, ShaderUniformType.Color}
         : new ShaderUniformType[]{ShaderUniformType.tempCOLOR, ShaderUniformType.Color};
      this.vec3dGameRendererHelper = new ColorManagerRenderHook(module399, LinesTrianglesMode.Triangles, unidentifiedOptions);
      this.vec3dGameRendererHelper2 = new ColorManagerRenderHook(ColorManagerHolder.colorManager, LinesTrianglesMode.Lines, ShaderUniformType.tempCOLOR, ShaderUniformType.Color);
   }

   public static void createColor57() {
      drawTextLayerTypeHelper = new DrawTextLayerTypeHelper(false);
      drawTextLayerTypeHelper2 = new DrawTextLayerTypeHelper(true);
   }

   public void createGlyph9(double glyph169) {
      this.vec3dGameRendererHelper.color11 = glyph169;
   }

   public void createGlyph10() {
      VertexSorterState.getValue54();
      this.vec3dGameRendererHelper.createVector31();
      this.vec3dGameRendererHelper2.createVector31();
      FontLoader.fontRenderer.computeMatrix10();
   }

   public void computeGlyph6(DrawContext context) {
      this.vec3dGameRendererHelper.renderMatrix40(context.getMatrices());
      this.vec3dGameRendererHelper2.renderMatrix40(context.getMatrices());
      context.getVertexConsumers().draw();
      FontLoader.fontRenderer.setModule();
      VertexSorterState.isFlag75 = true;
   }

   public void computeGlyph7(DrawContext context, String str, float glyph170, float glyph171, int glyph172) {
      if (Font.createSetting116().isEnabled()) {
         FontLoader.fontRenderer.renderMatrix14(context.getMatrices(), str, glyph170, glyph171, glyph172);
      } else {
         ((TextRendererMixin)Mc.client.textRenderer)
            .hookDrawLayer(
               str,
               glyph170,
               glyph171,
               getColor35(glyph172),
               true,
               context.getMatrices().peek().getPositionMatrix(),
               context.getVertexConsumers(),
               TextLayerType.SEE_THROUGH,
               0,
               15728880
            );
         ((TextRendererMixin)Mc.client.textRenderer)
            .hookDrawLayer(
               str,
               glyph170,
               glyph171,
               getColor35(glyph172),
               false,
               context.getMatrices().peek().getPositionMatrix(),
               context.getVertexConsumers(),
               TextLayerType.SEE_THROUGH,
               0,
               15728880
            );
      }
   }

   public void computeColor38(double color773, double color774, double color775, double color776, double color777, double color778, Color color) {
      this.vec3dGameRendererHelper
         .getValue92(
            this.vec3dGameRendererHelper.putTexture(color773, color774).computeColor35(color).nextVertexIndex(),
            this.vec3dGameRendererHelper.putTexture(color775, color776).computeColor35(color).nextVertexIndex(),
            this.vec3dGameRendererHelper.putTexture(color777, color778).computeColor35(color).nextVertexIndex()
         );
   }

   public void getColor27(double color779, double color780, double color781, double color782, Color color) {
      this.vec3dGameRendererHelper2.putIndex(this.vec3dGameRendererHelper2.putTexture(color779, color780).computeColor35(color).nextVertexIndex(), this.vec3dGameRendererHelper2.putTexture(color781, color782).computeColor35(color).nextVertexIndex());
   }

   public void getColor28(double color783, double color784, double color785, double color786, Color color) {
      int color787 = this.vec3dGameRendererHelper2.putTexture(color783, color784).computeColor35(color).nextVertexIndex();
      int color788 = this.vec3dGameRendererHelper2.putTexture(color783, color784 + color786).computeColor35(color).nextVertexIndex();
      int color789 = this.vec3dGameRendererHelper2.putTexture(color783 + color785, color784 + color786).computeColor35(color).nextVertexIndex();
      int color790 = this.vec3dGameRendererHelper2.putTexture(color783 + color785, color784).computeColor35(color).nextVertexIndex();
      this.vec3dGameRendererHelper2.putIndex(color787, color788);
      this.vec3dGameRendererHelper2.putIndex(color788, color789);
      this.vec3dGameRendererHelper2.putIndex(color789, color790);
      this.vec3dGameRendererHelper2.putIndex(color790, color787);
   }

   public void getColor29(double color791, double color792, double color793, double color794, Color color, Color color795, Color color796, Color color797) {
      this.vec3dGameRendererHelper
         .getValue91(
            this.vec3dGameRendererHelper.putTexture(color791, color792).computeColor35(color).nextVertexIndex(),
            this.vec3dGameRendererHelper.putTexture(color791, color792 + color794).computeColor35(color797).nextVertexIndex(),
            this.vec3dGameRendererHelper.putTexture(color791 + color793, color792 + color794).computeColor35(color796).nextVertexIndex(),
            this.vec3dGameRendererHelper.putTexture(color791 + color793, color792).computeColor35(color795).nextVertexIndex()
         );
   }

   public void getColor30(double color798, double color799, double color800, double color801, Color color) {
      this.getColor29(color798, color799, color800, color801, color, color, color, color);
   }

   public void getColor31(double color802, double color803, double color804, double color805, Color color) {
      this.vec3dGameRendererHelper
         .getValue91(
            this.vec3dGameRendererHelper.putTexture(color802, color803).putTexture(0.0, 0.0).computeColor35(color).nextVertexIndex(),
            this.vec3dGameRendererHelper.putTexture(color802, color803 + color805).putTexture(0.0, 1.0).computeColor35(color).nextVertexIndex(),
            this.vec3dGameRendererHelper.putTexture(color802 + color804, color803 + color805).putTexture(1.0, 1.0).computeColor35(color).nextVertexIndex(),
            this.vec3dGameRendererHelper.putTexture(color802 + color804, color803).putTexture(1.0, 0.0).computeColor35(color).nextVertexIndex()
         );
   }

   public void getColor32(double color806, double color807, double color808, double color809, BoundingVector2D unidentifiedUtils9, Color color) {
      this.vec3dGameRendererHelper
         .getValue91(
            this.vec3dGameRendererHelper.putTexture(color806, color807).putTexture(unidentifiedUtils9.nextDistance, unidentifiedUtils9.targetDistance).computeColor35(color).nextVertexIndex(),
            this.vec3dGameRendererHelper.putTexture(color806, color807 + color809).putTexture(unidentifiedUtils9.nextDistance, unidentifiedUtils9.currentDistance).computeColor35(color).nextVertexIndex(),
            this.vec3dGameRendererHelper.putTexture(color806 + color808, color807 + color809).putTexture(unidentifiedUtils9.prevDistance, unidentifiedUtils9.currentDistance).computeColor35(color).nextVertexIndex(),
            this.vec3dGameRendererHelper.putTexture(color806 + color808, color807).putTexture(unidentifiedUtils9.prevDistance, unidentifiedUtils9.targetDistance).computeColor35(color).nextVertexIndex()
         );
   }

   public void getColor33(double color810, double color811, double color812, double color813, double color814, double color815, double color816, double color817, double color818, Color color) {
      double color819 = Math.toRadians(color814);
      double color820 = Math.cos(color819);
      double color821 = Math.sin(color819);
      double color822 = color810 + color812 / 2.0;
      double color823 = color811 + color813 / 2.0;
      double color824 = (color810 - color822) * color820 - (color811 - color823) * color821 + color822;
      double color825 = (color811 - color823) * color820 + (color810 - color822) * color821 + color823;
      int color826 = this.vec3dGameRendererHelper.putTexture(color824, color825).putTexture(color815, color816).computeColor35(color).nextVertexIndex();
      double color827 = (color810 - color822) * color820 - (color811 + color813 - color823) * color821 + color822;
      double color828 = (color811 + color813 - color823) * color820 + (color810 - color822) * color821 + color823;
      int color829 = this.vec3dGameRendererHelper.putTexture(color827, color828).putTexture(color815, color818).computeColor35(color).nextVertexIndex();
      double color830 = (color810 + color812 - color822) * color820 - (color811 + color813 - color823) * color821 + color822;
      double color831 = (color811 + color813 - color823) * color820 + (color810 + color812 - color822) * color821 + color823;
      int color832 = this.vec3dGameRendererHelper.putTexture(color830, color831).putTexture(color817, color818).computeColor35(color).nextVertexIndex();
      double color833 = (color810 + color812 - color822) * color820 - (color811 - color823) * color821 + color822;
      double color834 = (color811 - color823) * color820 + (color810 + color812 - color822) * color821 + color823;
      int color835 = this.vec3dGameRendererHelper.putTexture(color833, color834).putTexture(color817, color816).computeColor35(color).nextVertexIndex();
      this.vec3dGameRendererHelper.getValue91(color826, color829, color832, color835);
   }

   public void getColor34(double color836, double color837, double color838, double color839, double color840, BoundingVector2D unidentifiedUtils9, Color color) {
      this.getColor33(color836, color837, color838, color839, color840, unidentifiedUtils9.nextDistance, unidentifiedUtils9.targetDistance, unidentifiedUtils9.prevDistance, unidentifiedUtils9.currentDistance, color);
   }

   public static int getColor35(int color841) {
      return (color841 & -67108864) == 0 ? color841 & 16777215 | 83886080 : color841;
   }
}
