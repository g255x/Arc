package me.g255.arc.client.manager;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.ColorHelper.Argb;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.render.RenderWorldEvent2;
import me.g255.arc.client.mixin.TextRendererMixin;
import me.g255.arc.client.mixin.WorldRendererMixin;
import me.g255.arc.client.module.client.Font;
import me.g255.arc.client.module.render.Nametags;
import me.g255.arc.client.render.ScreenRectManager;
import me.g255.arc.client.utils.chat.StyleFormattingUtils;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.FontLoader;
import me.g255.arc.client.utils.render.RenderUtilsHelper;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;
import java.util.HashSet;

public class RenderUtils {
   public static final Tessellator event114 = RenderSystem.renderThreadTesselator();
   public static final ScreenRectManager event115 = new ScreenRectManager();
   private static final Set event116 = new HashSet();
   private static Immediate immediate;
   private static final long event113 = 0L;

   public RenderUtils() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @EventListener
   public void onRenderWorldEvent2(RenderWorldEvent2 renderWorldEvent2) {
      if (!event116.isEmpty()) {
         if (immediate == null) {
            immediate = Mc.client.getBufferBuilders().getEntityVertexConsumers();
         }

         if (Font.createSetting116().isEnabled()) {
            FontLoader.fontRenderer2.computeMatrix10();
         }

         RenderSystem.disableDepthTest();
         RenderSystem.enablePolygonOffset();
         RenderSystem.polygonOffset(1.0F, -2000000.0F);
         Iterator glyph21 = event116.iterator();

         while (glyph21.hasNext()) {
            ((Runnable)glyph21.next()).run();
         }

         if (Font.createSetting116().isEnabled()) {
            FontLoader.fontRenderer2.setModule();
         } else {
            immediate.draw();
         }

         RenderSystem.enableDepthTest();
         RenderSystem.polygonOffset(1.0F, 2000000.0F);
         RenderSystem.disablePolygonOffset();
         event116.clear();
      }
   }

   public static void computeMatrix11(Runnable runnable) {
      event116.add(runnable);
   }

   public static void renderMatrix26(MatrixStack matrices, String str, Vec3d vec, int matrix46) {
      renderMatrix27(matrices, str, vec.getX(), vec.getY(), vec.getZ(), matrix46);
   }

   public static void renderMatrix27(MatrixStack matrices, String str, double matrix47, double matrix48, double matrix49, int matrix50) {
      Vec3d vec = Mc.client.gameRenderer.getCamera().getPos();
      Nametags nametags = Nametags.createSetting26();
      float matrix51 = (float)(
         -0.025F * nametags.getColor4()
            + (
               nametags.getDistance() && vec.squaredDistanceTo(matrix47, matrix48, matrix49) > nametags.computeDistance5() * nametags.computeDistance5()
                  ? (Math.sqrt(vec.squaredDistanceTo(matrix47, matrix48, matrix49)) - nametags.computeDistance5().floatValue()) * -0.0025F * nametags.computeDistance4().floatValue()
                  : 0.0
            )
      );
      Set matrix52 = event116;
      final int matrix53 = matrix50;
      final float matrix54 = matrix51;
      final double matrix55 = matrix49;
      final double matrix56 = matrix48;
      final double matrix57 = matrix47;
      final String matrix58 = str;
      final MatrixStack matrices2 = matrices;
      Runnable runnable = new Runnable() {
         @Override
         public void run() {
            RenderUtils.renderMatrix25(matrices2, matrix58, matrix57, matrix56, matrix55, matrix54, matrix53);
         }
      };
      matrix52.add(runnable);
   }

   public static void renderMatrix28(MatrixStack matrices, String str, double matrix59, double matrix60, double matrix61, float matrix62, int matrix63) {
      renderMatrix29(matrices, str, matrix59, matrix60, matrix61, matrix62, matrix63, false);
   }

   /** underline=true 时在文字下方画一条同色下划线（自定义字体不会处理 §n，只能手动画）。 */
   public static void renderMatrix29(MatrixStack matrices, String str, double matrix64, double matrix65, double matrix66, float matrix67, int glyph22, boolean underline) {
      Camera camera = Mc.client.gameRenderer.getCamera();
      matrices.push();
      double matrix68 = matrix64 - camera.getPos().x;
      double matrix69 = matrix65 + (matrix67 / -0.025F - 1.0F) / 16.0F - camera.getPos().y;
      double matrix70 = matrix66 - camera.getPos().z;
      double matrix71 = matrix69;
      double glyph23 = matrix68;
      matrices.translate(glyph23, matrix71, matrix70);
      RotationAxis rotationAxis = RotationAxis.POSITIVE_Y;
      float glyph24 = -camera.getYaw();
      Quaternionf quaternionf = rotationAxis.rotationDegrees(glyph24);
      matrices.multiply(quaternionf);
      RotationAxis rotationAxis2 = RotationAxis.POSITIVE_X;
      float glyph25 = camera.getPitch();
      Quaternionf quaternionf2 = rotationAxis2.rotationDegrees(glyph25);
      matrices.multiply(quaternionf2);
      matrices.scale(matrix67, matrix67, -1.0F);
      float glyph26 = Font.createSetting116().isEnabled() ? FontLoader.fontRenderer2.createMatrix7(str) / 4.0F : Mc.client.textRenderer.getWidth(str) / 2.0F;
      float glyph27 = -glyph26;
      matrices.translate(glyph27, 0.0F, 0.0F);
      if (Font.createSetting116().isEnabled()) {
         matrices.scale(0.5F, 0.5F, 0.5F);
         FontLoader.fontRenderer2.renderMatrix14(matrices, str, 0.0, 0.0, glyph22);
         if (underline) {
            // 自定义字体里文字高度（缩放 0.5 后的本地坐标）约为 (字体高度 - 3) * 0.5，
            // 文字从 x=0 开始画，宽度 = f4
            Color lineColor = new Color((glyph22 >> 16) & 0xFF, (glyph22 >> 8) & 0xFF, glyph22 & 0xFF, (glyph22 >> 24) & 0xFF);
            float glyph28 = (FontLoader.fontRenderer2.computeGlyph() - 3.0F) * 0.5F + 0.25F;
            renderGlyph4(matrices, lineColor, 0.0, glyph28, glyph26, glyph28 + 0.5F, 0.0);
         }
      } else {
         ((TextRendererMixin)Mc.client.textRenderer)
            .hookDrawLayer(str, 0.0F, 0.0F, Nametags.getPlayer2(glyph22), true, matrices.peek().getPositionMatrix(), immediate, TextLayerType.SEE_THROUGH, 0, 15728880);
         ((TextRendererMixin)Mc.client.textRenderer)
            .hookDrawLayer(str, 0.0F, 0.0F, Nametags.getPlayer2(glyph22), false, matrices.peek().getPositionMatrix(), immediate, TextLayerType.SEE_THROUGH, 0, 15728880);
         if (underline) {
            Color lineColor = new Color((glyph22 >> 16) & 0xFF, (glyph22 >> 8) & 0xFF, glyph22 & 0xFF, (glyph22 >> 24) & 0xFF);
            renderGlyph4(matrices, lineColor, 0.0, 9.0, glyph26 * 2.0F, 9.7, 0.0);
         }
      }

      matrices.pop();
   }

   public static boolean isBoxVisible(Box box) {
      return ((WorldRendererMixin)Mc.client.worldRenderer).getFrustum().isVisible(box);
   }

   public static void renderMatrix30(MatrixStack matrices, double matrix72, double matrix73, double matrix74, double matrix75, int matrix76) {
      renderMatrix23(matrices, matrix72, matrix73, matrix74, matrix75, matrix76);
   }

   public static void renderMatrix23(MatrixStack matrices, double matrix77, double matrix78, double matrix79, double matrix80, int matrix81) {
      matrix79 += matrix77;
      matrix80 += matrix78;
      Matrix4f matrix4f = matrices.peek().getPositionMatrix();
      if (matrix77 < matrix79) {
         double matrix82 = matrix77;
         matrix77 = matrix79;
         matrix79 = matrix82;
      }

      if (matrix78 < matrix80) {
         double matrix83 = matrix78;
         matrix78 = matrix80;
         matrix80 = matrix83;
      }

      float matrix84 = Argb.getAlpha(matrix81) / 255.0F;
      float matrix85 = Argb.getRed(matrix81) / 255.0F;
      float matrix86 = Argb.getGreen(matrix81) / 255.0F;
      float matrix87 = Argb.getBlue(matrix81) / 255.0F;
      RenderSystem.enableBlend();
      RenderSystem.setShader(GameRenderer::getPositionColorProgram);
      VertexFormat vertexFormat = VertexFormats.POSITION_COLOR;
      DrawMode drawMode = DrawMode.QUADS;
      BufferBuilder bufferBuilder = event114.begin(drawMode, vertexFormat);
      float matrix88 = (float)matrix77;
      float matrix89 = (float)matrix78;
      float matrix90 = matrix88;
      bufferBuilder.vertex(matrix4f, matrix90, matrix89, 0.0F).color(matrix85, matrix86, matrix87, matrix84);
      matrix88 = (float)matrix77;
      float matrix91 = (float)matrix80;
      float matrix92 = matrix88;
      bufferBuilder.vertex(matrix4f, matrix92, matrix91, 0.0F).color(matrix85, matrix86, matrix87, matrix84);
      matrix88 = (float)matrix79;
      float matrix93 = (float)matrix80;
      float matrix94 = matrix88;
      bufferBuilder.vertex(matrix4f, matrix94, matrix93, 0.0F).color(matrix85, matrix86, matrix87, matrix84);
      matrix88 = (float)matrix79;
      float matrix95 = (float)matrix78;
      float matrix96 = matrix88;
      bufferBuilder.vertex(matrix4f, matrix96, matrix95, 0.0F).color(matrix85, matrix86, matrix87, matrix84);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.disableBlend();
   }

   public static void createMatrix8(double matrix97, double matrix98, double matrix99, double matrix100) {
      matrix97 = Math.floor(matrix97);
      matrix98 = Math.floor(matrix98);
      matrix99 = Math.ceil(matrix99);
      matrix100 = Math.ceil(matrix100);
      createFramebuffer5(event115.createWidget5(new ScreenRect((int)matrix97, (int)matrix98, (int)(matrix99 - matrix97), (int)(matrix100 - matrix98))));
   }

   public static void createFramebuffer4() {
      createFramebuffer5(event115.createWidget6());
   }

   private static void createFramebuffer5(ScreenRect screenRect) {
      if (screenRect != null) {
         Window window = Mc.client.getWindow();
         int framebuffer27 = window.getFramebufferHeight();
         double framebuffer28 = window.getScaleFactor();
         double framebuffer29 = screenRect.getLeft() * framebuffer28;
         double framebuffer30 = framebuffer27 - screenRect.getBottom() * framebuffer28;
         double framebuffer31 = screenRect.width() * framebuffer28;
         double framebuffer32 = screenRect.height() * framebuffer28;
         RenderSystem.enableScissor((int)framebuffer29, (int)framebuffer30, Math.max(0, (int)framebuffer31), Math.max(0, (int)framebuffer32));
      } else {
         RenderSystem.disableScissor();
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void computeGlyph3(DrawContext context, String str, float glyph29, float glyph30, int glyph31) {
      switch (RenderUtilsHelper.lastIndex[Font.createSetting116().getOffset4().ordinal()]) {
         case 1:
            if (Font.createSetting116().isEnabled() && FontLoader.fontRenderer != null) {
               FontLoader.fontRenderer
                  .renderMatrix20(
                     context.getMatrices(),
                     str,
                     glyph29,
                     glyph30,
                     ColorUtils.getColor24(glyph31) / 255.0F,
                     ColorUtils.getColor25(glyph31) / 255.0F,
                     ColorUtils.createColor44(glyph31) / 255.0F,
                     ColorUtils.createColor45(glyph31) / 255.0F
                  );
            } else {
               double matrix101 = Font.createSetting116().getOffset3();
               int matrix102 = (new Color(
                     (int)(ColorUtils.getColor24(glyph31) * matrix101), (int)(ColorUtils.getColor25(glyph31) * matrix101), (int)(ColorUtils.createColor44(glyph31) * matrix101), ColorUtils.createColor45(glyph31)
                  ))
                  .getRGB();
               float matrix103 = Font.createSetting116().getOffset();
               int matrix104 = -1;
               int matrix105 = -1;

               do {
                  context.getMatrices().push();
                  MatrixStack matrix106 = context.getMatrices();
                  float matrix107 = matrix103 * -1;
                  float matrix108 = matrix103 * matrix105;
                  float matrix109 = matrix107;
                  matrix106.translate(matrix109, matrix108, 0.0F);
                  ((TextRendererMixin)Mc.client.textRenderer)
                     .hookDrawLayer(
                        StyleFormattingUtils.createModule(str),
                        (int)glyph29,
                        (int)glyph30,
                        matrix102,
                        false,
                        context.getMatrices().peek().getPositionMatrix(),
                        context.getVertexConsumers(),
                        TextLayerType.NORMAL,
                        0,
                        15728880
                     );
                  context.getMatrices().pop();
               } while (++matrix105 <= 1);

               while (++matrix104 <= 1) {
                  for (int matrix110 = -1; matrix110 <= 1; matrix110++) {
                     if (matrix104 != 0 || matrix110 != 0) {
                        context.getMatrices().push();
                        MatrixStack matrices = context.getMatrices();
                        float matrix111 = matrix103 * matrix104;
                        float matrix112 = matrix103 * matrix110;
                        float matrix113 = matrix111;
                        matrices.translate(matrix113, matrix112, 0.0F);
                        ((TextRendererMixin)Mc.client.textRenderer)
                           .hookDrawLayer(
                              StyleFormattingUtils.createModule(str),
                              (int)glyph29,
                              (int)glyph30,
                              matrix102,
                              false,
                              context.getMatrices().peek().getPositionMatrix(),
                              context.getVertexConsumers(),
                              TextLayerType.NORMAL,
                              0,
                              15728880
                           );
                        context.getMatrices().pop();
                     }
                  }
               }

               context.getMatrices().push();
               context.getMatrices().translate(0.0F, 0.0F, 0.0F);
               TextRenderer textRenderer2 = Mc.client.textRenderer;
               float matrix114 = (int)glyph29;
               float matrix115 = (int)glyph30;
               Matrix4f matrix116 = context.getMatrices().peek().getPositionMatrix();
               Immediate matrix117 = context.getVertexConsumers();
               TextLayerType textLayerType = TextLayerType.NORMAL;
               Immediate immediate2 = matrix117;
               Matrix4f matrix4f = matrix116;
               float glyph32 = matrix115;
               float glyph33 = matrix114;
               textRenderer2.draw(str, glyph33, glyph32, glyph31, false, matrix4f, (VertexConsumerProvider)immediate2, textLayerType, 0, 15728880, false);
               context.draw();
               context.getMatrices().pop();
            }
            break;
         case 2:
            if (Font.createSetting116().isEnabled() && FontLoader.fontRenderer != null) {
               FontLoader.fontRenderer.renderMatrix14(context.getMatrices(), str, glyph29, glyph30, glyph31);
            } else {
               int glyph34 = (int)glyph29;
               int glyph35 = (int)glyph30;
               int glyph36 = glyph34;
               TextRenderer textRenderer3 = Mc.client.textRenderer;
               context.drawText(textRenderer3, str, glyph36, glyph35, glyph31, true);
            }
            break;
         case 3:
            if (Font.createSetting116().isEnabled() && FontLoader.fontRenderer != null) {
               FontLoader.fontRenderer.renderMatrix15(context.getMatrices(), str, glyph29, glyph30, glyph31);
            } else {
               int glyph37 = (int)glyph29;
               int glyph38 = (int)glyph30;
               int glyph39 = glyph37;
               TextRenderer textRenderer4 = Mc.client.textRenderer;
               context.drawText(textRenderer4, str, glyph39, glyph38, glyph31, false);
            }
      }
   }

   public static int getTextWidth(String str) {
      return Font.createSetting116().isEnabled() && FontLoader.fontRenderer != null ? (int)FontLoader.fontRenderer.createMatrix7(str) : Mc.client.textRenderer.getWidth(str);
   }

   public static int getTextHeight() {
      return Font.createSetting116().isEnabled() && FontLoader.fontRenderer != null ? (int)FontLoader.fontRenderer.computeGlyph() : 9;
   }

   public static void renderGlyph3(MatrixStack matrices, float glyph40, float glyph41, float glyph42, float glyph43, float glyph44, Color glyph45) {
      renderGlyph4(matrices, glyph45, glyph40, glyph41, glyph42 + glyph40, glyph43 + glyph41, glyph44);
   }

   public static void renderGlyph4(MatrixStack matrices, Color glyph46, double glyph47, double glyph48, double glyph49, double glyph50, double glyph51) {
      RenderSystem.setShader(GameRenderer::getPositionColorProgram);
      RenderSystem.enableBlend();
      renderMatrix24(
         matrices.peek().getPositionMatrix(),
         glyph46.getRed() / 255.0F,
         glyph46.getGreen() / 255.0F,
         glyph46.getBlue() / 255.0F,
         glyph46.getAlpha() / 255.0F,
         glyph47,
         glyph48,
         glyph49,
         glyph50,
         glyph51
      );
      RenderSystem.disableBlend();
   }

   public static void renderMatrix24(Matrix4f matrix4f, float matrix118, float matrix119, float matrix120, float matrix121, double matrix122, double matrix123, double matrix124, double matrix125, double matrix126) {
      Tessellator matrix127 = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_COLOR;
      DrawMode drawMode = DrawMode.TRIANGLE_FAN;
      BufferBuilder bufferBuilder = matrix127.begin(drawMode, vertexFormat);
      double[][] matrix128 = new double[][]{
         {matrix124 - matrix126, matrix125 - matrix126, matrix126}, {matrix124 - matrix126, matrix123 + matrix126, matrix126}, {matrix122 + matrix126, matrix123 + matrix126, matrix126}, {matrix122 + matrix126, matrix125 - matrix126, matrix126}
      };
      int matrix129 = 0;
      double[] matrix130 = matrix128[0];
      double matrix131 = matrix130[2];
      double matrix132 = 0 * 90.0;

      while (true) {
         float matrix133 = (float)Math.toRadians(matrix132);
         float matrix134 = (float)(Math.sin(matrix133) * matrix131);
         float matrix135 = (float)(Math.cos(matrix133) * matrix131);
         float matrix136 = (float)matrix130[0] + matrix134;
         float matrix137 = (float)matrix130[1] + matrix135;
         float matrix138 = matrix136;
         bufferBuilder.vertex(matrix4f, matrix138, matrix137, 0.0F).color(matrix118, matrix119, matrix120, matrix121);

         for (matrix132 += 22.5; !(matrix132 < 90.0 + matrix129 * 90.0); matrix132 = matrix129 * 90.0) {
            float matrix139 = (float)Math.toRadians(90.0 + matrix129 * 90.0);
            float matrix140 = (float)(Math.sin(matrix139) * matrix131);
            matrix133 = (float)(Math.cos(matrix139) * matrix131);
            matrix136 = (float)matrix130[0] + matrix140;
            float matrix141 = (float)matrix130[1] + matrix133;
            float matrix142 = matrix136;
            bufferBuilder.vertex(matrix4f, matrix142, matrix141, 0.0F).color(matrix118, matrix119, matrix120, matrix121);
            if (++matrix129 >= 4) {
               BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
               return;
            }

            matrix130 = matrix128[matrix129];
            matrix131 = matrix130[2];
         }
      }
   }

   static void renderMatrix25(MatrixStack matrices, String str, double matrix143, double matrix144, double matrix145, float matrix146, int matrix147) {
      renderMatrix28(matrices, str, matrix143, matrix144, matrix145, matrix146, matrix147);
   }
}
