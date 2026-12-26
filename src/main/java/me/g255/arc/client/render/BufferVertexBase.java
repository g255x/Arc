package me.g255.arc.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.Window;
import net.minecraft.util.math.ColorHelper.Argb;
import org.joml.Matrix4f;
import me.g255.arc.client.gui.DrawScreenScreen;
import me.g255.arc.client.handler.RenderHandler;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.utils.render.FadeButtonModeSwitchMap;

public abstract class BufferVertexBase implements RenderHandler {
   public static MinecraftClient client;
   public float module140;
   public float module141;
   public float module142;
   public float module143;

   @Override
   public abstract void renderAt(DrawContext value135, int value136, int value137);

   public void getValue95(DrawContext context, String str, float amount110, float amount111, int value138) {
      value138 = UI.createSetting81().getValue70(value138);
      RenderUtils.computeGlyph3(context, str, amount110, amount111, value138);
   }

   public static String getIndex4(String str) {
      return UI.createSetting81().isFlag39() ? str.toLowerCase() : str;
   }

   public void createIndex(DrawContext context, int index238) {
      getIndex5(context, this.module140, this.module141, this.module142, this.module143, index238);
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void getIndex5(DrawContext context, double index239, double index240, double index241, double index242, int index243) {
      switch (FadeButtonModeSwitchMap.firstIndex[UI.getWidget17().createColor3().ordinal()]) {
         case 1:
            computeMatrix16(context, index239, index240, index241, index242, index243);
            break;
         case 2:
            int index244 = index243 >> 24 & 0xFF;
            int index245 = index243 >> 16 & 0xFF;
            int index246 = index243 >> 8 & 0xFF;
            int index247 = index243 & 0xFF;
            index245 = (int)(index245 * 0.76);
            index246 = (int)(index246 * 0.76);
            index247 = (int)(index247 * 0.76);
            setMatrix6(context, index239, index240, index241, index242, index243, index244 << 24 | index245 << 16 | index246 << 8 | index247);
            break;
         case 3:
            int value139 = index243 >> 24 & 0xFF;
            int value140 = index243 >> 16 & 0xFF;
            int value141 = index243 >> 8 & 0xFF;
            int value142 = index243 & 0xFF;
            value140 = (int)(value140 * 0.87);
            value141 = (int)(value141 * 0.87);
            value142 = (int)(value142 * 0.87);
            setMatrix4(context, index239, index240, index241, index242, index243, value139 << 24 | value140 << 16 | value141 << 8 | value142);
      }
   }

   public static void computeValue13(DrawContext context, double amount112, double amount113, double amount114, double amount115, int value143) {
      computeMatrix16(context, amount112, amount113, amount114, amount115, value143);
   }

   public static void computeMatrix16(DrawContext context, double matrix352, double matrix353, double matrix354, double matrix355, int matrix356) {
      matrix356 = UI.createSetting81().getValue70(matrix356);
      float matrix357 = Argb.getAlpha(matrix356) / 255.0F;
      float matrix358 = Argb.getRed(matrix356) / 255.0F;
      float matrix359 = Argb.getGreen(matrix356) / 255.0F;
      float matrix360 = Argb.getBlue(matrix356) / 255.0F;
      if (!(matrix357 <= 0.01F)) {
         matrix354 += matrix352;
         matrix355 += matrix353;
         Matrix4f matrix4f = context.getMatrices().peek().getPositionMatrix();
         if (matrix352 < matrix354) {
            double matrix361 = matrix352;
            matrix352 = matrix354;
            matrix354 = matrix361;
         }

         if (matrix353 < matrix355) {
            double matrix362 = matrix353;
            matrix353 = matrix355;
            matrix355 = matrix362;
         }

         RenderSystem.enableBlend();
         if (RenderSystem.getShader() != GameRenderer.getPositionColorProgram()) {
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
         }

         Tessellator matrix363 = Tessellator.getInstance();
         VertexFormat vertexFormat = VertexFormats.POSITION_COLOR;
         DrawMode drawMode = DrawMode.QUADS;
         BufferBuilder bufferBuilder = matrix363.begin(drawMode, vertexFormat);
         float matrix364 = (float)matrix352;
         float matrix365 = (float)matrix353;
         float matrix366 = matrix364;
         bufferBuilder.vertex(matrix4f, matrix366, matrix365, 0.0F).color(matrix358, matrix359, matrix360, matrix357);
         matrix364 = (float)matrix352;
         float matrix367 = (float)matrix355;
         float matrix368 = matrix364;
         bufferBuilder.vertex(matrix4f, matrix368, matrix367, 0.0F).color(matrix358, matrix359, matrix360, matrix357);
         matrix364 = (float)matrix354;
         float matrix369 = (float)matrix355;
         float matrix370 = matrix364;
         bufferBuilder.vertex(matrix4f, matrix370, matrix369, 0.0F).color(matrix358, matrix359, matrix360, matrix357);
         matrix364 = (float)matrix354;
         float matrix371 = (float)matrix353;
         float matrix372 = matrix364;
         bufferBuilder.vertex(matrix4f, matrix372, matrix371, 0.0F).color(matrix358, matrix359, matrix360, matrix357);
         BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
         RenderSystem.disableBlend();
      }
   }

   protected static void setMatrix4(DrawContext context, double matrix373, double matrix374, double matrix375, double matrix376, int matrix377, int matrix378) {
      setMatrix5(context, matrix373, matrix374, matrix375, matrix376, matrix377, matrix378);
   }

   protected static void setMatrix5(DrawContext context, double matrix379, double matrix380, double matrix381, double matrix382, int matrix383, int matrix384) {
      RenderSystem.enableBlend();
      RenderSystem.setShader(GameRenderer::getPositionColorProgram);
      Tessellator matrix385 = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_COLOR;
      DrawMode drawMode = DrawMode.QUADS;
      BufferBuilder bufferBuilder = matrix385.begin(drawMode, vertexFormat);
      renderMatrix41(context.getMatrices().peek().getPositionMatrix(), bufferBuilder, matrix379, matrix380, matrix381, matrix382, matrix383, matrix384);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.disableBlend();
   }

   protected static void renderMatrix41(Matrix4f matrix4f, BufferBuilder bufferBuilder, double matrix386, double matrix387, double matrix388, double matrix389, int matrix390, int matrix391) {
      matrix388 += matrix386;
      matrix389 += matrix387;
      if (matrix386 < matrix388) {
         double matrix392 = matrix386;
         matrix386 = matrix388;
         matrix388 = matrix392;
      }

      if (matrix387 < matrix389) {
         double matrix393 = matrix387;
         matrix387 = matrix389;
         matrix389 = matrix393;
      }

      matrix390 = UI.createSetting81().getValue70(matrix390);
      matrix391 = UI.createSetting81().getValue70(matrix391);
      float matrix394 = Argb.getAlpha(matrix390) / 255.0F;
      float matrix395 = Argb.getRed(matrix390) / 255.0F;
      float matrix396 = Argb.getGreen(matrix390) / 255.0F;
      float matrix397 = Argb.getBlue(matrix390) / 255.0F;
      float matrix398 = Argb.getAlpha(matrix391) / 255.0F;
      float matrix399 = Argb.getRed(matrix391) / 255.0F;
      float matrix400 = Argb.getGreen(matrix391) / 255.0F;
      float matrix401 = Argb.getBlue(matrix391) / 255.0F;
      float matrix402 = (float)matrix386;
      float matrix403 = (float)matrix387;
      float matrix404 = matrix402;
      bufferBuilder.vertex(matrix4f, matrix404, matrix403, 0.0F).color(matrix399, matrix400, matrix401, matrix398);
      matrix402 = (float)matrix386;
      float matrix405 = (float)matrix389;
      float matrix406 = matrix402;
      bufferBuilder.vertex(matrix4f, matrix406, matrix405, 0.0F).color(matrix395, matrix396, matrix397, matrix394);
      matrix402 = (float)matrix388;
      float matrix407 = (float)matrix389;
      float matrix408 = matrix402;
      bufferBuilder.vertex(matrix4f, matrix408, matrix407, 0.0F).color(matrix395, matrix396, matrix397, matrix394);
      matrix402 = (float)matrix388;
      float matrix409 = (float)matrix387;
      float matrix410 = matrix402;
      bufferBuilder.vertex(matrix4f, matrix410, matrix409, 0.0F).color(matrix399, matrix400, matrix401, matrix398);
   }

   public static void setMatrix6(DrawContext context, double matrix411, double matrix412, double matrix413, double matrix414, int matrix415, int matrix416) {
      setMatrix7(context, matrix411, matrix412, matrix413, matrix414, matrix415, matrix416);
   }

   protected static void setMatrix7(DrawContext context, double matrix417, double matrix418, double matrix419, double matrix420, int matrix421, int matrix422) {
      RenderSystem.enableBlend();
      RenderSystem.setShader(GameRenderer::getPositionColorProgram);
      Tessellator matrix423 = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_COLOR;
      DrawMode drawMode = DrawMode.QUADS;
      BufferBuilder bufferBuilder = matrix423.begin(drawMode, vertexFormat);
      renderMatrix42(context.getMatrices().peek().getPositionMatrix(), bufferBuilder, matrix417, matrix418, matrix419, matrix420, matrix421, matrix422);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.disableBlend();
   }

   protected static void renderMatrix42(Matrix4f matrix4f, BufferBuilder bufferBuilder, double matrix424, double matrix425, double matrix426, double matrix427, int matrix428, int matrix429) {
      matrix426 += matrix424;
      matrix427 += matrix425;
      if (matrix424 < matrix426) {
         double matrix430 = matrix424;
         matrix424 = matrix426;
         matrix426 = matrix430;
      }

      if (matrix425 < matrix427) {
         double matrix431 = matrix425;
         matrix425 = matrix427;
         matrix427 = matrix431;
      }

      matrix428 = UI.createSetting81().getValue70(matrix428);
      matrix429 = UI.createSetting81().getValue70(matrix429);
      float matrix432 = Argb.getAlpha(matrix428) / 255.0F;
      float matrix433 = Argb.getRed(matrix428) / 255.0F;
      float matrix434 = Argb.getGreen(matrix428) / 255.0F;
      float matrix435 = Argb.getBlue(matrix428) / 255.0F;
      float matrix436 = Argb.getAlpha(matrix429) / 255.0F;
      float matrix437 = Argb.getRed(matrix429) / 255.0F;
      float matrix438 = Argb.getGreen(matrix429) / 255.0F;
      float matrix439 = Argb.getBlue(matrix429) / 255.0F;
      float matrix440 = (float)matrix424;
      float matrix441 = (float)matrix425;
      float matrix442 = matrix440;
      bufferBuilder.vertex(matrix4f, matrix442, matrix441, 0.0F).color(matrix437, matrix438, matrix439, matrix436);
      matrix440 = (float)matrix424;
      float matrix443 = (float)matrix427;
      float matrix444 = matrix440;
      bufferBuilder.vertex(matrix4f, matrix444, matrix443, 0.0F).color(matrix437, matrix438, matrix439, matrix436);
      matrix440 = (float)matrix426;
      float matrix445 = (float)matrix427;
      float matrix446 = matrix440;
      bufferBuilder.vertex(matrix4f, matrix446, matrix445, 0.0F).color(matrix433, matrix434, matrix435, matrix432);
      matrix440 = (float)matrix426;
      float matrix447 = (float)matrix425;
      float matrix448 = matrix440;
      bufferBuilder.vertex(matrix4f, matrix448, matrix447, 0.0F).color(matrix433, matrix434, matrix435, matrix432);
   }

   public void createMatrix13(DrawContext context, float matrix449, float matrix450, float matrix451, float matrix452, int matrix453, int matrix454, boolean isMatrix7) {
      matrix453 = UI.createSetting81().getValue70(matrix453);
      matrix454 = UI.createSetting81().getValue70(matrix454);
      float matrix455 = (matrix453 >> 24 & 0xFF) / 255.0F;
      float matrix456 = (matrix453 >> 16 & 0xFF) / 255.0F;
      float matrix457 = (matrix453 >> 8 & 0xFF) / 255.0F;
      float matrix458 = (matrix453 & 0xFF) / 255.0F;
      float matrix459 = (matrix454 >> 24 & 0xFF) / 255.0F;
      float matrix460 = (matrix454 >> 16 & 0xFF) / 255.0F;
      float matrix461 = (matrix454 >> 8 & 0xFF) / 255.0F;
      float matrix462 = (matrix454 & 0xFF) / 255.0F;
      Tessellator matrix463 = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_COLOR;
      DrawMode drawMode = DrawMode.QUADS;
      BufferBuilder bufferBuilder = matrix463.begin(drawMode, vertexFormat);
      Matrix4f matrix4f = context.getMatrices().peek().getPositionMatrix();
      RenderSystem.enableBlend();
      RenderSystem.setShader(GameRenderer::getPositionColorProgram);
      if (isMatrix7) {
         bufferBuilder.vertex(matrix4f, matrix449, matrix450, 0.0F).color(matrix456, matrix457, matrix458, matrix455);
         bufferBuilder.vertex(matrix4f, matrix449, matrix452, 0.0F).color(matrix456, matrix457, matrix458, matrix455);
         bufferBuilder.vertex(matrix4f, matrix451, matrix452, 0.0F).color(matrix460, matrix461, matrix462, matrix459);
         bufferBuilder.vertex(matrix4f, matrix451, matrix450, 0.0F).color(matrix460, matrix461, matrix462, matrix459);
      } else {
         bufferBuilder.vertex(matrix4f, matrix451, matrix450, 0.0F).color(matrix456, matrix457, matrix458, matrix455);
         bufferBuilder.vertex(matrix4f, matrix449, matrix450, 0.0F).color(matrix456, matrix457, matrix458, matrix455);
         bufferBuilder.vertex(matrix4f, matrix449, matrix452, 0.0F).color(matrix460, matrix461, matrix462, matrix459);
         bufferBuilder.vertex(matrix4f, matrix451, matrix452, 0.0F).color(matrix460, matrix461, matrix462, matrix459);
      }

      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.disableBlend();
   }

   public static void createMatrix14(DrawContext context, float matrix464, float matrix465) {
      setMatrix8(context, matrix464, matrix465);
   }

   public static void setMatrix8(DrawContext context, float matrix466, float matrix467) {
      setMatrix9(context, matrix466, matrix466 + 11.0F, matrix467, matrix467 + 10.0F);
   }

   private static void setMatrix9(DrawContext context, float matrix468, float matrix469, float matrix470, float matrix471) {
      renderMatrix43(context.getMatrices().peek().getPositionMatrix(), matrix468, matrix469, matrix470, matrix471);
   }

   public static void renderMatrix43(Matrix4f matrix4f, float matrix472, float matrix473, float matrix474, float matrix475) {
      RenderSystem.setShader(GameRenderer::getPositionTexProgram);
      Tessellator matrix476 = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_TEXTURE;
      DrawMode drawMode = DrawMode.QUADS;
      BufferBuilder bufferBuilder = matrix476.begin(drawMode, vertexFormat);
      bufferBuilder.vertex(matrix4f, matrix472, matrix474, 0.0F).texture(0.0F, 0.0F);
      bufferBuilder.vertex(matrix4f, matrix472, matrix475, 0.0F).texture(0.0F, 1.0F);
      bufferBuilder.vertex(matrix4f, matrix473, matrix475, 0.0F).texture(1.0F, 1.0F);
      bufferBuilder.vertex(matrix4f, matrix473, matrix474, 0.0F).texture(1.0F, 0.0F);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
   }

   public float createMatrix15() {
      return this.module140;
   }

   public float createMatrix16() {
      return this.module141;
   }

   public float getAmount41() {
      return this.module143;
   }

   public void getValue96(float amount116) {
      this.module143 = amount116;
   }

   public float getAmount42() {
      return this.module142;
   }

   public void getValue94(float amount117) {
      this.module142 = amount117;
   }

   public boolean isFlag58(double amount118, double amount119) {
      return this.isFlag59((float)amount118, (float)amount119);
   }

   public boolean isFlag59(float amount120, float amount121) {
      return this.isFlag60(amount120, amount121, this.module140, this.module141, this.module142, this.module143);
   }

   public boolean isFlag60(double amount122, double amount123, double amount124, double amount125, double amount126, double amount127) {
      return amount122 >= amount124 && amount122 <= amount124 + amount126 && amount123 >= amount125 && amount123 < amount125 + amount127;
   }

   public void computeScale2(float scale24, float scale25) {
      this.module140 = scale24;
      this.module141 = scale25;
   }

   public void createWidget14(double widget403, double widget404, double widget405, double widget406) {
      float widget407 = UI.createSetting81().getMouse3();
      if (widget407 != 1.0F) {
         widget404 += client.getWindow().getScaledHeight() / 8.0F * (widget407 - 1.0F);
         widget406 += client.getWindow().getScaledHeight() / 8.0F * (widget407 - 1.0F);
      }

      widget403 = Math.floor(widget403 * DrawScreenScreen.targetColor);
      widget404 = Math.floor(widget404 * DrawScreenScreen.targetColor);
      widget405 = Math.ceil(widget405 * DrawScreenScreen.targetColor);
      widget406 = Math.ceil(widget406 * DrawScreenScreen.targetColor);
      this.createFramebuffer11(DrawScreenScreen.nextColor.createWidget5(new ScreenRect((int)widget403, (int)widget404, (int)(widget405 - widget403), (int)(widget406 - widget404))));
   }

   public void createFramebuffer10() {
      this.createFramebuffer11(DrawScreenScreen.nextColor.createWidget6());
   }

   private void createFramebuffer11(ScreenRect screenRect) {
      if (screenRect != null) {
         Window window = client.getWindow();
         int framebuffer40 = window.getFramebufferHeight();
         double framebuffer41 = window.getScaleFactor();
         double framebuffer42 = screenRect.getLeft() * framebuffer41;
         double framebuffer43 = framebuffer40 - screenRect.getBottom() * framebuffer41;
         double framebuffer44 = screenRect.width() * framebuffer41;
         double framebuffer45 = screenRect.height() * framebuffer41;
         RenderSystem.enableScissor((int)framebuffer42, (int)framebuffer43, Math.max(0, (int)framebuffer44), Math.max(0, (int)framebuffer45));
      } else {
         RenderSystem.disableScissor();
      }
   }
}
