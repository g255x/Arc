package me.g255.arc.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.text.Text;
import org.joml.Matrix4f;
import me.g255.arc.client.Mc;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.model.render.LeftMiddleMode;
import me.g255.arc.client.model.render.TopMiddleMode;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.client.HUD;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.render.BufferVertexBase;
import me.g255.arc.client.render.DrawBase;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.DrawHelper;
import me.g255.arc.client.utils.render.DrawHelper2;
import me.g255.arc.client.utils.render.DrawMatrixHelper;
import me.g255.arc.client.utils.render.MathHelperHelper;
import me.g255.arc.client.utils.render.MathHelperIdentifierHelper;
import me.g255.arc.client.utils.render.RenderHelper5;

public class DrawBufferScreen extends Screen {
   private final List list = new CopyOnWriteArrayList();
   private final HUD otherColor;
   private final EasingAnimation unidentifiedHelper7 = new EasingAnimation(false, '\u0000', 200.0F, 496665058, '楚', Easing.LINEAR);
   private RenderModule renderModule;
   private double nextWidget;
   private double targetWidget;
   private int prevWidget;
   private int currentWidget;
   private String text;
   private boolean otherIsWidget = true;
   private static final String otherWidget = "HUD";

   public DrawBufferScreen(HUD widget19) {
      super(Text.literal("HUD"));
      this.otherColor = widget19;
      float widget20 = 15.0F;
      ModuleCategory[] moduleCategorys = ModuleCategory.values();
      int widget21 = moduleCategorys.length;
      int widget22 = 0;

      do {
         ModuleCategory moduleCategory = moduleCategorys[widget22];
         if (moduleCategory == ModuleCategory.otherMOVEMENT) {
            CategoryPanel categoryPanel = new CategoryPanel(moduleCategory, widget20, 15.0F, 14936090835792L);
            this.list.add(categoryPanel);
            widget20 += categoryPanel.getAmount42() + 2.0F;
         }
      } while (++widget22 < 8);
   }

   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      mouseX = (int)(mouseX / DrawScreenScreen.targetColor);
      mouseY = (int)(mouseY / DrawScreenScreen.targetColor);
      context.getMatrices().push();
      context.getMatrices().scale(DrawScreenScreen.targetColor, DrawScreenScreen.targetColor, 1.0F);
      if (this.renderModule != null && (this.prevWidget != mouseX || this.currentWidget != mouseY)) {
         this.computeWidget(this.renderModule, (float)(mouseX - this.nextWidget), (float)(mouseY - this.targetWidget));
         this.prevWidget = mouseX;
         this.currentWidget = mouseY;
      }

      if (UI.createSetting81().isSetting39()) {
         Mc.client.gameRenderer.renderBlur(delta);
         Mc.client.getFramebuffer().beginWrite(false);
      }

      context.getMatrices().push();
      BufferVertexBase.computeValue13(context, 0.0, 0.0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), 1711276032);
      computeMatrix(context, 0.0F, Mc.client.getWindow().getScaledHeight() / 2.0F - 0.5F, Mc.client.getWindow().getScaledWidth(), 1.0F, Color.WHITE);
      computeMatrix(context, Mc.client.getWindow().getScaledWidth() / 2.0F - 0.5F, 0.0F, 1.0F, Mc.client.getWindow().getScaledHeight(), Color.WHITE);
      boolean found = false;
      Iterator framebuffer10 = this.list.iterator();

      while (framebuffer10.hasNext()) {
         CategoryPanel categoryPanel = (CategoryPanel)framebuffer10.next();
         if (categoryPanel.isFlag59((float)mouseX, (float)mouseY) && DrawScreenScreen.prevIsTexture && this.isMatrix()) {
            categoryPanel.computeConfig14(true);
         }

         categoryPanel.renderAt(context, mouseX, mouseY);
         Iterator module263 = categoryPanel.getList().iterator();

         while (module263.hasNext()) {
            DrawMatrixHelper drawMatrixHelper = (DrawMatrixHelper)module263.next();
            if (DrawHelper2.text != null && !drawMatrixHelper.getModuleBase().getConfigKey().toLowerCase().contains(DrawHelper2.text.toLowerCase())) {
               continue;
            }

            if (drawMatrixHelper.isFlag59((float)mouseX, (float)mouseY) && !drawMatrixHelper.getModuleBase().computeSetting3().isEmpty()) {
               this.text = drawMatrixHelper.getModuleBase().computeSetting3();
               found = true;
               break;
            }

            if (!drawMatrixHelper.isModule7()) {
               continue;
            }

            Iterator module264 = drawMatrixHelper.getList().iterator();

            while (module264.hasNext()) {
               DrawBase drawBase = (DrawBase)module264.next();
               if (drawBase.getSetting().isVisible()
                  && !drawBase.getSetting().getLocalizedDescription().isEmpty()
                  && drawBase.isFlag59((float)mouseX, (float)mouseY)) {
                  this.text = drawBase.getSetting().getLocalizedDescription();
                  found = true;
                  break;
               }
            }
         }
      }

      context.getMatrices().pop();
      if (UI.createSetting81().isFlag44()) {
         this.unidentifiedHelper7.setReverse(found && DrawScreenScreen.colorBase == null);
         if (this.unidentifiedHelper7.getEasedProgress() > 0.01F && this.text != null) {
            int color22 = RenderUtils.getTextWidth(this.text);
            int color23 = (int)(60.0 * this.unidentifiedHelper7.getEasedProgress());
            int color24 = new Color(0, 0, 0, 50 + color23).getRGB();
            BufferVertexBase.computeValue13(context, (double)(mouseX + 10.0F), (double)(mouseY - 8.0F), (double)(color22 + 4.0F), (double)(RenderUtils.getTextHeight() + 2.0F), color24);
            RenderUtils.computeGlyph3(context, this.text, mouseX + 12.0F, mouseY - 6.0F, ColorUtils.getValue79(-1, (float)this.unidentifiedHelper7.getEasedProgress()));
         }
      }

      context.getMatrices().pop();
      DrawScreenScreen.targetIsTexture = false;
      DrawScreenScreen.otherIsTexture = false;
      DrawScreenScreen.otherTexture = mouseX;
      DrawScreenScreen.nextTexture = mouseY;
      Managers.drawMatrixManager.computeEvent19(context, delta, true);
   }

   private void computeWidget(RenderModule renderModule2, float widget23, float widget24) {
      double widget25 = renderModule2.getCornerOffsetX();
      double widget26 = renderModule2.getCornerOffsetY();
      double widget27 = Mc.client.getWindow().getScaledWidth();
      double widget28 = Mc.client.getWindow().getScaledHeight();
      double widget29 = widget27 / 2.0;
      double widget30 = widget28 / 2.0;
      double otherScale = widget29 / 2.0;
      double nextScale = widget29 + widget29 / 2.0;
      double targetScale = widget30 / 2.0;
      double prevScale = widget30 + widget30 / 2.0;
      double currentScale = widget23 + widget25 / 2.0;
      double lastScale = widget24 + widget26 / 2.0;
      boolean nextIsScale = Math.abs(currentScale - widget29) <= 5.0;
      boolean targetIsScale = Math.abs(lastScale - widget30) <= 5.0;
      LeftMiddleMode leftMiddleMode;
      float amount9;
      if (widget23 < otherScale) {
         leftMiddleMode = LeftMiddleMode.OFFSET;
         amount9 = nextIsScale ? 0.0F : Math.max(widget23, 0.0F);
      } else if (widget23 + widget25 > nextScale) {
         leftMiddleMode = LeftMiddleMode.RIGHT;
         amount9 = nextIsScale ? 0.0F : (float)Math.min(widget23 - (widget27 - widget25), 0.0);
      } else {
         leftMiddleMode = LeftMiddleMode.MIDDLE;
         amount9 = nextIsScale ? 0.0F : (float)(widget23 - (widget29 - widget25 / 2.0));
      }

      TopMiddleMode topMiddleMode;
      float amount10;
      if (widget24 < targetScale) {
         topMiddleMode = TopMiddleMode.otherOFFSET;
         amount10 = targetIsScale ? 0.0F : Math.max(widget24, 0.0F);
      } else if (widget24 + widget26 > prevScale) {
         topMiddleMode = TopMiddleMode.BOTTOM;
         amount10 = targetIsScale ? 0.0F : (float)Math.min(widget24 - (widget28 - widget26), 0.0);
      } else {
         topMiddleMode = TopMiddleMode.MIDDLE;
         amount10 = targetIsScale ? 0.0F : (float)(widget24 - (widget30 - widget26 / 2.0));
      }

      renderModule2.computeSetting22(amount9, amount10, leftMiddleMode, topMiddleMode);
      Iterator currentIterator = Managers.drawMatrixManager.createList().iterator();

      loop:
      while (currentIterator.hasNext()) {
         RenderModule renderModule3 = (RenderModule)currentIterator.next();
         if (!renderModule3.isEnabled() || renderModule3 == renderModule2) {
            continue;
         }

         RenderModule renderModule4 = renderModule3;
         while (renderModule4 != null) {
            renderModule4 = Managers.drawMatrixManager.createValue12(renderModule4.getSetting27());
            if (renderModule4 == renderModule2) {
               continue loop;
            }
         }

         double currentOffset = renderModule3.add();
         double lastOffset = renderModule3.computeSetting21();
         double firstOffset = renderModule3.getCornerOffsetX();
         double tempOffset = renderModule3.getCornerOffsetY();
         if (!this.isWidget(widget23 - 1.0F, widget24 - 1.0F, widget25 + 2.0, widget26 + 2.0, currentOffset, lastOffset, firstOffset, tempOffset)) {
            continue;
         }

         if (Math.abs(widget23 + widget25 - (currentOffset + firstOffset)) <= 2.5) {
            renderModule2.getSetting26(0.0F, LeftMiddleMode.RIGHT_OFFSET, renderModule3.getConfigKey());
         } else if (Math.abs(widget23 - currentOffset) <= 2.5) {
            renderModule2.getSetting26(0.0F, LeftMiddleMode.LEFT_OFFSET, renderModule3.getConfigKey());
         } else if (Math.abs(widget23 + widget25 - currentOffset) <= 10.0) {
            renderModule2.getSetting26(0.0F, LeftMiddleMode.OFFSET, renderModule3.getConfigKey());
         } else if (Math.abs(widget23 - (currentOffset + firstOffset)) <= 10.0) {
            renderModule2.getSetting26(0.0F, LeftMiddleMode.RIGHT, renderModule3.getConfigKey());
         } else if (Math.abs(widget23 + widget25 / 2.0 - (currentOffset + firstOffset / 2.0)) <= 2.5) {
            renderModule2.getSetting26(0.0F, LeftMiddleMode.MIDDLE, renderModule3.getConfigKey());
         } else if (widget23 <= currentOffset + firstOffset / 2.0) {
            renderModule2.getSetting26((float)(widget23 - currentOffset), LeftMiddleMode.LEFT_OFFSET, renderModule3.getConfigKey());
         } else {
            renderModule2.getSetting26((float)(currentOffset + firstOffset - widget23 - widget25), LeftMiddleMode.RIGHT_OFFSET, renderModule3.getConfigKey());
         }

         if (Math.abs(widget24 + widget26 - (lastOffset + tempOffset)) <= 2.5) {
            renderModule2.getSetting25(0.0F, TopMiddleMode.BOTTOM_OFFSET, renderModule3.getConfigKey());
         } else if (Math.abs(widget24 - lastOffset) <= 2.5) {
            renderModule2.getSetting25(0.0F, TopMiddleMode.TOP_OFFSET, renderModule3.getConfigKey());
         } else if (Math.abs(widget24 + widget26 - lastOffset) <= 10.0) {
            renderModule2.getSetting25(0.0F, TopMiddleMode.otherOFFSET, renderModule3.getConfigKey());
         } else if (Math.abs(widget24 - (lastOffset + tempOffset)) <= 10.0) {
            renderModule2.getSetting25(0.0F, TopMiddleMode.BOTTOM, renderModule3.getConfigKey());
         } else if (Math.abs(widget24 + widget26 / 2.0 - (lastOffset + tempOffset / 2.0)) <= 2.5) {
            renderModule2.getSetting25(0.0F, TopMiddleMode.MIDDLE, renderModule3.getConfigKey());
         } else if (widget24 <= lastOffset + tempOffset / 2.0) {
            renderModule2.getSetting25((float)(widget24 - lastOffset), TopMiddleMode.TOP_OFFSET, renderModule3.getConfigKey());
         } else {
            renderModule2.getSetting25((float)(lastOffset + tempOffset - widget24 - widget26), TopMiddleMode.BOTTOM_OFFSET, renderModule3.getConfigKey());
         }

         return;
      }
   }

   private boolean isWidget(double widget31, double widget32, double widget33, double widget34, double widget35, double widget36, double widget37, double widget38) {
      return !(widget31 + widget33 <= widget35) && !(widget35 + widget37 <= widget31) && !(widget32 + widget34 <= widget36) && !(widget36 + widget38 <= widget32);
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      mouseX /= DrawScreenScreen.targetColor;
      mouseY /= DrawScreenScreen.targetColor;
      if (button == 0) {
         Iterator widget39 = Managers.drawMatrixManager.createList().iterator();

         while (widget39.hasNext()) {
            RenderModule renderModule2 = (RenderModule)widget39.next();
            if (renderModule2.isEnabled() && renderModule2.isColor14(mouseX, mouseY)) {
               this.renderModule = renderModule2;
               this.nextWidget = (int)mouseX - renderModule2.add();
               this.targetWidget = (int)mouseY - renderModule2.computeSetting21();
               return true;
            }
         }

         DrawScreenScreen.targetIsTexture = true;
         DrawScreenScreen.prevIsTexture = true;
      } else if (button == 1) {
         DrawScreenScreen.otherIsTexture = true;
         DrawScreenScreen.nextIsTexture = true;
      }

      Iterator widget40 = this.list.iterator();

      while (widget40.hasNext()) {
         ((CategoryPanel)widget40.next()).drawPanelHeader((int)mouseX, (int)mouseY, button);
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      mouseX /= DrawScreenScreen.targetColor;
      mouseY /= DrawScreenScreen.targetColor;
      if (button == 0) {
         this.renderModule = null;
         DrawScreenScreen.colorBase = null;
         DrawScreenScreen.prevIsTexture = false;
      } else if (button == 1) {
         DrawScreenScreen.nextIsTexture = false;
      }

      Iterator color25 = this.list.iterator();

      while (color25.hasNext()) {
         ((CategoryPanel)color25.next()).drawPanelFooter();
      }

      return super.mouseReleased(mouseX, mouseY, button);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      mouseX /= DrawScreenScreen.targetColor;
      mouseY /= DrawScreenScreen.targetColor;
      Iterator widget41 = this.list.iterator();

      while (widget41.hasNext()) {
         CategoryPanel categoryPanel = (CategoryPanel)widget41.next();
         if (DrawScreenScreen.currentIsTexture) {
            float widget42 = (float)(categoryPanel.createMatrix15() + verticalAmount * UI.createSetting81().getWidget16());
            categoryPanel.computeScale2(widget42, categoryPanel.createMatrix16());
         } else {
            float widget43 = (float)(categoryPanel.createMatrix16() + verticalAmount * UI.createSetting81().getWidget16());
            categoryPanel.computeScale2(categoryPanel.createMatrix15(), widget43);
         }
      }

      return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 340) {
         DrawScreenScreen.currentIsTexture = true;
      }

      this.otherIsWidget = true;
      Iterator widget44 = this.list.iterator();

      while (widget44.hasNext()) {
         CategoryPanel categoryPanel = (CategoryPanel)widget44.next();
         if (categoryPanel.getDrawHelper2() != null && categoryPanel.getDrawHelper2().isTimestamp5()) {
            this.otherIsWidget = false;
         } else {
            Iterator lastIterator = categoryPanel.getList().iterator();

            while (lastIterator.hasNext()) {
               Iterator firstIterator = ((DrawMatrixHelper)lastIterator.next()).getList().iterator();

               while (firstIterator.hasNext()) {
                  DrawBase drawBase = (DrawBase)firstIterator.next();
                  if (drawBase instanceof DrawHelper && ((DrawHelper)drawBase).isFlag56()
                     || drawBase instanceof RenderHelper5 && ((RenderHelper5)drawBase).isTimestamp3()
                     || drawBase instanceof MathHelperIdentifierHelper && ((MathHelperIdentifierHelper)drawBase).isTimestamp2()
                     || drawBase instanceof MathHelperHelper && ((MathHelperHelper)drawBase).isTimestamp9()) {
                     this.otherIsWidget = false;
                     break;
                  }
               }
            }
         }
      }

      widget44 = this.list.iterator();

      while (widget44.hasNext()) {
         ((CategoryPanel)widget44.next()).drawPanelButton(keyCode);
      }

      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 340) {
         DrawScreenScreen.currentIsTexture = false;
      }

      return super.keyReleased(keyCode, scanCode, modifiers);
   }

   public boolean charTyped(char widget45, int modifiers) {
      Iterator widget46 = this.list.iterator();

      while (widget46.hasNext()) {
         ((CategoryPanel)widget46.next()).drawPanelKey(widget45);
      }

      return super.charTyped(widget45, modifiers);
   }

   public boolean shouldPause() {
      return false;
   }

   public void close() {
      this.renderModule = null;
      super.close();
   }

   public void onDisplayed() {
      DrawScreenScreen.targetIsTexture = false;
      DrawScreenScreen.prevIsTexture = false;
      DrawScreenScreen.otherIsTexture = false;
      DrawScreenScreen.nextIsTexture = false;
      DrawScreenScreen.currentIsTexture = false;
   }

   public boolean shouldCloseOnEsc() {
      return this.otherIsWidget;
   }

   public HUD getHud() {
      return this.otherColor;
   }

   public static void computeMatrix(DrawContext context2, float matrix8, float matrix9, float matrix10, float matrix11, Color matrix12) {
      matrix10 += matrix8;
      matrix11 += matrix9;
      Matrix4f matrix4f = context2.getMatrices().peek().getPositionMatrix();
      if (matrix8 < matrix10) {
         float matrix13 = matrix8;
         matrix8 = matrix10;
         matrix10 = matrix13;
      }

      if (matrix9 < matrix11) {
         float matrix14 = matrix9;
         matrix9 = matrix11;
         matrix11 = matrix14;
      }

      RenderSystem.enableBlend();
      if (RenderSystem.getShader() != GameRenderer.getPositionColorProgram()) {
         RenderSystem.setShader(GameRenderer::getPositionColorProgram);
      }

      Tessellator matrix15 = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_COLOR;
      DrawMode drawMode = DrawMode.QUADS;
      BufferBuilder bufferBuilder = matrix15.begin(drawMode, vertexFormat);
      VertexConsumer vertexConsumer = bufferBuilder.vertex(matrix4f, matrix8, matrix9, 0.0F);
      int matrix16 = matrix12.getRGB();
      vertexConsumer.color(matrix16);
      VertexConsumer vertexConsumer2 = bufferBuilder.vertex(matrix4f, matrix8, matrix11, 0.0F);
      int matrix17 = matrix12.getRGB();
      vertexConsumer2.color(matrix17);
      VertexConsumer vertexConsumer3 = bufferBuilder.vertex(matrix4f, matrix10, matrix11, 0.0F);
      int matrix18 = matrix12.getRGB();
      vertexConsumer3.color(matrix18);
      VertexConsumer vertexConsumer4 = bufferBuilder.vertex(matrix4f, matrix10, matrix9, 0.0F);
      int matrix19 = matrix12.getRGB();
      vertexConsumer4.color(matrix19);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.disableBlend();
   }

   private boolean isMatrix() {
      Iterator matrix20 = this.list.iterator();

      while (matrix20.hasNext()) {
         if (((CategoryPanel)matrix20.next()).isFlag46()) {
            return false;
         }
      }

      return true;
   }
}
