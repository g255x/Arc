package me.g255.arc.client.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import me.g255.arc.client.Mc;
import me.g255.arc.client.config.ConfigContainer;
import me.g255.arc.client.event.Event;
import me.g255.arc.client.gui.ScreenDrawScreen;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.client.UI;

public class BufferVertexHelper {
   private final String text;
   private final Identifier id;
   private float module157;
   private float module158;
   private float module159;
   private float module160;
   private float module161;
   private float module162;
   private float amount;
   private float otherAmount;
   private float nextAmount;
   private boolean otherIsItemStack;
   private boolean nextIsItemStack;
   private boolean targetIsItemStack;
   private boolean prevIsItemStack;
   private boolean currentIsItemStack = true;

   protected BufferVertexHelper(float itemStack90, float itemStack91) {
      this.getWidget11(itemStack90);
      this.getValue44(itemStack91);
      this.getValue45();
      this.getValue46();
      this.text = "Items";
      this.id = null;
   }

   public static boolean isMatrix2(double matrix546, double matrix547, double matrix548, double matrix549, double matrix550, double matrix551) {
      return matrix546 >= matrix548 && matrix546 - matrix550 <= matrix548 && matrix547 >= matrix549 && matrix547 - matrix551 <= matrix549;
   }

   public static void renderMatrix8(MatrixStack matrices, float matrix552, float matrix553, float matrix554, float matrix555, int matrix556) {
      Matrix4f matrix4f = matrices.peek().getPositionMatrix();
      RenderSystem.enableBlend();
      RenderSystem.setShader(GameRenderer::getPositionColorProgram);
      Tessellator matrix557 = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_COLOR;
      DrawMode drawMode = DrawMode.DEBUG_LINES;
      BufferBuilder bufferBuilder = matrix557.begin(drawMode, vertexFormat);
      bufferBuilder.vertex(matrix4f, matrix552, matrix553, 0.0F).color(matrix556);
      bufferBuilder.vertex(matrix4f, matrix554, matrix555, 0.0F).color(matrix556);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.disableBlend();
   }

   public static void renderMatrix9(MatrixStack matrices, float matrix558, float matrix559, float matrix560, float matrix561, int matrix562) {
      Matrix4f matrix4f = matrices.peek().getPositionMatrix();
      RenderSystem.enableBlend();
      RenderSystem.setShader(GameRenderer::getPositionColorProgram);
      Tessellator matrix563 = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_COLOR;
      DrawMode drawMode = DrawMode.QUADS;
      BufferBuilder bufferBuilder = matrix563.begin(drawMode, vertexFormat);
      float matrix564 = matrix559 + matrix561;
      bufferBuilder.vertex(matrix4f, matrix558, matrix564, 0.0F).color(matrix562);
      float matrix565 = matrix558 + matrix560;
      float matrix566 = matrix559 + matrix561;
      float matrix567 = matrix565;
      bufferBuilder.vertex(matrix4f, matrix567, matrix566, 0.0F).color(matrix562);
      float matrix568 = matrix558 + matrix560;
      bufferBuilder.vertex(matrix4f, matrix568, matrix559, 0.0F).color(matrix562);
      bufferBuilder.vertex(matrix4f, matrix558, matrix559, 0.0F).color(matrix562);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.disableBlend();
   }

   public static float createMatrix2() {
      return Mc.client.getCurrentFps() > 5 ? 1.0F / Mc.client.getCurrentFps() : 0.016F;
   }

   public static float createMatrix3(float matrix569, float matrix570) {
      float matrix571 = MathHelper.clamp(createMatrix2() * 12.0F, 0.0F, 1.0F);
      return (1.0F - matrix571) * matrix569 + matrix571 * matrix570;
   }

   public static void renderMatrix10(MatrixStack matrices, float matrix572, float matrix573, float matrix574, float matrix575, Color matrix576) {
      renderMatrix9(matrices, matrix572, matrix573, matrix574, matrix575, matrix576.getRGB());
   }

   public static void renderMatrix11(MatrixStack matrices, float matrix577, float matrix578, float matrix579, float matrix580, Color matrix581, Color matrix582) {
      Matrix4f matrix4f = matrices.peek().getPositionMatrix();
      RenderSystem.enableBlend();
      RenderSystem.setShader(GameRenderer::getPositionColorProgram);
      Tessellator matrix583 = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_COLOR;
      DrawMode drawMode = DrawMode.QUADS;
      BufferBuilder bufferBuilder = matrix583.begin(drawMode, vertexFormat);
      float matrix584 = matrix578 + matrix580;
      VertexConsumer vertexConsumer = bufferBuilder.vertex(matrix4f, matrix577, matrix584, 0.0F);
      int matrix585 = matrix581.getRGB();
      vertexConsumer.color(matrix585);
      float matrix586 = matrix577 + matrix579;
      float matrix587 = matrix578 + matrix580;
      float matrix588 = matrix586;
      VertexConsumer vertexConsumer2 = bufferBuilder.vertex(matrix4f, matrix588, matrix587, 0.0F);
      int matrix589 = matrix581.getRGB();
      vertexConsumer2.color(matrix589);
      float matrix590 = matrix577 + matrix579;
      VertexConsumer vertexConsumer3 = bufferBuilder.vertex(matrix4f, matrix590, matrix578, 0.0F);
      int matrix591 = matrix581.getRGB();
      vertexConsumer3.color(matrix591);
      VertexConsumer vertexConsumer4 = bufferBuilder.vertex(matrix4f, matrix577, matrix578, 0.0F);
      int matrix592 = matrix581.getRGB();
      vertexConsumer4.color(matrix592);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      matrix583 = Tessellator.getInstance();
      VertexFormat vertexFormat2 = VertexFormats.POSITION_COLOR;
      DrawMode drawMode2 = DrawMode.DEBUG_LINE_STRIP;
      bufferBuilder = matrix583.begin(drawMode2, vertexFormat2);
      float matrix593 = matrix578 + matrix580;
      VertexConsumer vertexConsumer5 = bufferBuilder.vertex(matrix4f, matrix577, matrix593, 0.0F);
      int matrix594 = matrix582.getRGB();
      vertexConsumer5.color(matrix594);
      matrix586 = matrix577 + matrix579;
      float matrix595 = matrix578 + matrix580;
      float matrix596 = matrix586;
      VertexConsumer vertexConsumer6 = bufferBuilder.vertex(matrix4f, matrix596, matrix595, 0.0F);
      int matrix597 = matrix582.getRGB();
      vertexConsumer6.color(matrix597);
      float matrix598 = matrix577 + matrix579;
      VertexConsumer vertexConsumer7 = bufferBuilder.vertex(matrix4f, matrix598, matrix578, 0.0F);
      int matrix599 = matrix582.getRGB();
      vertexConsumer7.color(matrix599);
      VertexConsumer vertexConsumer8 = bufferBuilder.vertex(matrix4f, matrix577, matrix578, 0.0F);
      int matrix600 = matrix582.getRGB();
      vertexConsumer8.color(matrix600);
      float matrix601 = matrix578 + matrix580;
      VertexConsumer vertexConsumer9 = bufferBuilder.vertex(matrix4f, matrix577, matrix601, 0.0F);
      int matrix602 = matrix582.getRGB();
      vertexConsumer9.color(matrix602);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.disableBlend();
   }

   public static void renderMatrix12(MatrixStack matrices, float matrix603, float matrix604, float matrix605, float matrix606, Color matrix607, Color matrix608) {
      Matrix4f matrix4f = matrices.peek().getPositionMatrix();
      RenderSystem.enableBlend();
      RenderSystem.setShader(GameRenderer::getPositionColorProgram);
      Tessellator matrix609 = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_COLOR;
      DrawMode drawMode = DrawMode.QUADS;
      BufferBuilder bufferBuilder = matrix609.begin(drawMode, vertexFormat);
      VertexConsumer vertexConsumer = bufferBuilder.vertex(matrix4f, matrix603, matrix604, 0.0F);
      int matrix610 = matrix607.getRGB();
      vertexConsumer.color(matrix610);
      VertexConsumer vertexConsumer2 = bufferBuilder.vertex(matrix4f, matrix603, matrix606, 0.0F);
      int matrix611 = matrix607.getRGB();
      vertexConsumer2.color(matrix611);
      VertexConsumer vertexConsumer3 = bufferBuilder.vertex(matrix4f, matrix605, matrix606, 0.0F);
      int matrix612 = matrix608.getRGB();
      vertexConsumer3.color(matrix612);
      VertexConsumer vertexConsumer4 = bufferBuilder.vertex(matrix4f, matrix605, matrix604, 0.0F);
      int matrix613 = matrix608.getRGB();
      vertexConsumer4.color(matrix613);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.disableBlend();
   }

   public void setGlyph(DrawContext context, int matrix614, int matrix615) {
      this.otherAmount = createMatrix3(this.otherAmount, this.amount);
      Color matrix616 = new Color(-983868581, true);
      RenderSystem.enableBlend();
      renderMatrix9(context.getMatrices(), this.module157, this.module158, this.module159 + 10.0F, this.module160, -1072689136);
      renderMatrix10(context.getMatrices(), this.module157 + 0.5F, this.module158, this.module159 + 9.0F, 16.0F, new Color(1593835520, true));
      renderMatrix12(
         context.getMatrices(),
         this.module157 + 2.0F,
         this.module158 + 16.0F,
         this.module157 + 2.0F + this.module159 / 2.0F - 2.0F,
         this.module158 + 16.5F,
         ColorUtils.withAlpha(ColorHelper3.getInstance().createSetting87(), 0),
         ColorHelper3.getInstance().createSetting87()
      );
      renderMatrix12(
         context.getMatrices(),
         this.module157 + 2.0F + this.module159 / 2.0F - 2.0F,
         this.module158 + 16.0F,
         this.module157 + 2.0F + this.module159 - 4.0F,
         this.module158 + 16.5F,
         ColorHelper3.getInstance().createSetting87(),
         ColorUtils.withAlpha(ColorHelper3.getInstance().createSetting87(), 0)
      );
      FontLoader.fontRenderer.renderMatrix15(context.getMatrices(), this.text, this.module157 + 4.0F, this.module158 + 5.5F, -1);
      boolean isGlyph3 = isMatrix2(matrix614, matrix615, this.module157 + this.module159 - 4.0F, this.module158 + 3.0F, 10.0, 10.0);
      renderMatrix11(context.getMatrices(), this.module157 + this.module159 - 4.0F, this.module158 + 3.0F, 10.0F, 10.0F, isGlyph3 ? new Color(-982026377, true) : new Color(-984131753, true), matrix616);
      float glyph145 = (this.getAmount16() - 35.0F) / this.nextAmount;
      boolean isGlyph4 = isMatrix2(matrix614, matrix615, this.module157 + this.module159, this.module158 + 19.0F, 6.0, this.getAmount16() - 34.0F);
      renderMatrix11(context.getMatrices(), this.module157 + this.module159, this.module158 + 19.0F, 6.0F, this.getAmount16() - 34.0F, isGlyph4 ? new Color(1595085587, true) : new Color(1593835520, true), matrix616);
      renderMatrix10(
         context.getMatrices(),
         this.module157 + this.module159,
         Math.max(this.module158 + 19.0F - this.amount * glyph145, this.module158 + 19.0F),
         6.0F,
         Math.min((this.getAmount16() - 34.0F) * glyph145, this.getAmount16() - 34.0F),
         new Color(-1590611663, true)
      );
      renderMatrix8(context.getMatrices(), this.module157 + this.module159 - 2.0F, this.module158 + 5.0F, this.module157 + this.module159 + 4.0F, this.module158 + 11.0F, -1);
      renderMatrix8(context.getMatrices(), this.module157 + this.module159 - 2.0F, this.module158 + 11.0F, this.module157 + this.module159 + 4.0F, this.module158 + 5.0F, -1);
      RenderSystem.disableBlend();
      if (this.prevIsItemStack) {
         float color689 = (matrix615 - this.module158 - 19.0F) / (this.getAmount16() - 34.0F);
         this.amount = -(color689 * this.nextAmount);
         this.amount = MathHelper.clamp(this.amount, -this.nextAmount + (this.getAmount16() - 40.0F), 0.0F);
      }

      this.nextIsItemStack = isMatrix2(matrix614, matrix615, this.getWidget10(), this.getAmount14(), this.getAmount15(), this.getAmount16());
      renderMatrix8(context.getMatrices(), this.getWidget10() + this.getAmount15(), this.getAmount14() + this.getAmount16() - 3.0F, this.getWidget10() + this.getAmount15() + 7.0F, this.getAmount14() + this.getAmount16() - 10.0F, matrix616.getRGB());
      renderMatrix8(
         context.getMatrices(),
         this.getWidget10() + this.getAmount15() + 5.0F,
         this.getAmount14() + this.getAmount16() - 3.0F,
         this.getWidget10() + this.getAmount15() + 7.0F,
         this.getAmount14() + this.getAmount16() - 5.0F,
         matrix616.getRGB()
      );
      if (Event.getDecimalFormat() == null) {
         ConfigContainer.createColor4();
      }
   }

   public void computeEvent(double event1586, double event1587) {
      if (isMatrix2(event1586, event1587, this.module157 + this.module159 - 4.0F, this.module158 + 3.0F, 10.0, 10.0)) {
         UI.createSetting81().computeSetting();
      } else if (isMatrix2(event1586, event1587, this.module157, this.module158, this.module159, 10.0)) {
         this.otherIsItemStack = true;
         ScreenDrawScreen.bufferVertexHelper2 = this;
         ScreenDrawScreen.bufferVertexHelper = this;
         this.module161 = (int)(event1586 - this.getWidget10());
         this.module162 = (int)(event1587 - this.getAmount14());
      } else if (isMatrix2(event1586, event1587, this.module157 + this.module159, this.module158 + this.module160 - 10.0F, 10.0, 10.0)) {
         ScreenDrawScreen.bufferVertexHelper = this;
         this.module161 = (int)(event1586 - this.getAmount15());
         this.module162 = (int)(event1587 - this.getAmount16());
         this.targetIsItemStack = true;
      } else {
         if (isMatrix2(event1586, event1587, this.module157 + this.module159, this.module158 + 19.0F, 6.0, this.getAmount16() - 34.0F)) {
            ScreenDrawScreen.bufferVertexHelper = this;
            this.module161 = (int)(event1586 - this.getAmount15());
            this.module162 = (int)(event1587 - this.getAmount16());
            this.prevIsItemStack = true;
         }
      }
   }

   public void setWidget(int widget424) {
   }

   public void findItemStack(char character3) {
   }

   public void getWidget8(int widget425) {
      if (this.nextIsItemStack) {
         this.amount += widget425 * 2;
         this.amount = MathHelper.clamp(this.amount, -this.nextAmount + (this.getAmount16() - 40.0F), 0.0F);
      }
   }

   public void getWidget9() {
      this.otherIsItemStack = false;
      this.targetIsItemStack = false;
      this.prevIsItemStack = false;
      ScreenDrawScreen.bufferVertexHelper2 = null;
   }

   protected float getWidget10() {
      return this.module157;
   }

   protected void getWidget11(float widget426) {
      this.module157 = widget426;
   }

   protected float getAmount14() {
      return this.module158;
   }

   protected void getValue44(float amount154) {
      this.module158 = amount154;
   }

   protected float getAmount15() {
      return this.module159;
   }

   protected void getValue45() {
      this.module159 = 200.0F;
   }

   protected float getAmount16() {
      return this.module160;
   }

   protected void getValue46() {
      this.module160 = 300.0F;
   }

   protected float getAmount17() {
      return this.otherAmount;
   }

   protected void getValue47() {
      this.otherAmount = 0.0F;
      this.amount = 0.0F;
   }

   protected void getValue48(float amount155) {
      this.nextAmount = amount155;
   }

   public boolean isFlag29() {
      return this.currentIsItemStack;
   }

   public void getValue49(boolean isFlag149) {
      this.currentIsItemStack = isFlag149;
   }

   public Identifier getIdentifier() {
      return this.id;
   }
}
