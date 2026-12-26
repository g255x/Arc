package me.g255.arc.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.api.TextButtonPressHandler;
import me.g255.arc.client.handler.MutableTextHandler;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.FontLoader;
import me.g255.arc.client.utils.render.FramebufferWindowUtils;
import me.g255.arc.client.utils.render.TextTooltipHelper;

public class DrawTextPressableWidget extends PressableWidget {
   public static final MutableTextHandler otherFramebuffer = supplier -> (MutableText)supplier.get();
   protected final TextButtonPressHandler unidentifiedInterface7;
   protected final String text;
   protected final MutableTextHandler mutableTextHandler;
   private final Color color = new Color(0, 0, 0, 80);
   private final Color nextFramebuffer = new Color(255, 255, 255, 140);
   EasingAnimation unidentifiedHelper7 = new EasingAnimation();
   private static final long prevColor = 0L;

   public DrawTextPressableWidget(int color33, int color34, int color35, int color36, Text color37, TextButtonPressHandler unidentifiedInterface72, MutableTextHandler mutableTextHandler2, String str) {
      super(color33, color34, color35, color36, color37);
      this.unidentifiedInterface7 = unidentifiedInterface72;
      this.mutableTextHandler = mutableTextHandler2;
      this.text = str;
   }

   public static TextTooltipHelper createWidget11(Text widget49, TextButtonPressHandler unidentifiedInterface72) {
      return new TextTooltipHelper(widget49, unidentifiedInterface72);
   }

   protected static void createGlyph7(DrawContext context2, Text glyph6, String str, int glyph7, int glyph8, int glyph9, int glyph10, int glyph11) {
      createGlyph8(context2, glyph6, str, (glyph7 + glyph9) / 2, glyph8, glyph10, glyph11);
   }

   protected static void createGlyph8(DrawContext context2, Text glyph12, String str, int glyph13, int glyph14, int glyph15, int glyph16) {
      int glyph17 = RenderUtils.getTextWidth(glyph12.getString());
      int glyph18 = (glyph14 + glyph15 - 9) / 2 + 1;
      int glyph19 = glyph13 - glyph17 / 2;
      if (str != null) {
         int glyph20 = (int)FontLoader.fontRenderer3.createMatrix7(str);
         FontLoader.fontRenderer3.renderMatrix15(context2.getMatrices(), str, glyph19 - glyph20 * 1.5, glyph18 + 0.5, glyph16);
      }

      RenderUtils.computeGlyph3(context2, glyph12.getString(), glyph19, glyph18, glyph16);
   }

   public void onPress() {
      this.unidentifiedInterface7.onPress(this);
   }

   protected MutableText getNarrationMessage() {
      return this.mutableTextHandler.createNarrationMessage(this::computeColor23);
   }

   public void appendClickableNarrations(NarrationMessageBuilder builder) {
   }

   protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
      this.unidentifiedHelper7.setReverse(this.isSelected());
      MinecraftClient client2 = MinecraftClient.getInstance();
      RenderSystem.enableBlend();
      RenderSystem.enableDepthTest();
      EasingAnimation unidentifiedHelper72 = this.unidentifiedHelper7;
      Color framebuffer11 = this.nextFramebuffer;
      Color framebuffer12 = this.color;
      double framebuffer13 = unidentifiedHelper72.getTimestamp24() * this.unidentifiedHelper7.getTimestamp24();
      Color framebuffer14 = ColorUtils.createColor41(framebuffer12, framebuffer11, framebuffer13);
      final Color framebuffer15 = framebuffer14;
      final DrawContext context2 = context;
      final DrawTextPressableWidget drawTextPressableWidget = this;
      FramebufferWindowUtils.createShader25(new Runnable() {
         @Override
         public void run() {
            drawTextPressableWidget.computeColor22(context2, framebuffer15);
         }
      }, 10.0F, delta);
      int framebuffer16;
      if (this.active) {
         framebuffer16 = 16777215;
      } else {
         framebuffer16 = 10526880;
      }

      int color38 = framebuffer16;
      this.drawMessage(context, client2.textRenderer, color38 | MathHelper.ceil(this.alpha * 255.0F) << 24);
   }

   public void drawMessage(DrawContext context, TextRenderer textRenderer, int color) {
      this.drawScrollableText(context, textRenderer, 2, color);
   }

   protected void drawScrollableText(DrawContext context, TextRenderer textRenderer, int xMargin, int color) {
      int color39 = this.getX() + 2;
      int color40 = this.getX() + this.getWidth() - 2;
      createGlyph7(context, this.getMessage(), this.text, color39, this.getY(), color40, this.getY() + this.getHeight(), color);
   }

   void computeColor22(DrawContext context2, Color color41) {
      RenderUtils.renderGlyph3(context2.getMatrices(), this.getX(), this.getY(), this.getWidth(), this.getHeight(), 4.0F, color41);
   }

   private MutableText computeColor23() {
      return super.getNarrationMessage();
   }
}
