package me.g255.arc.client.gui;

import me.g255.arc.client.manager.TextManager;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import me.g255.arc.client.Mc;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.render.BufferVertexBase;
import me.g255.arc.client.render.ColorBase;
import me.g255.arc.client.render.DrawBase;
import me.g255.arc.client.render.ScreenRectManager;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.DrawHelper;
import me.g255.arc.client.utils.render.DrawHelper2;
import me.g255.arc.client.utils.render.DrawMatrixHelper;
import me.g255.arc.client.utils.render.MathHelperHelper;
import me.g255.arc.client.utils.render.MathHelperIdentifierHelper;
import me.g255.arc.client.utils.render.RenderHelper5;

public class DrawScreenScreen extends Screen {
   public static final ScreenRectManager nextColor = new ScreenRectManager();
   public static float targetColor;
   public static int otherTexture;
   public static int nextTexture;
   public static ColorBase colorBase;
   public static boolean otherIsTexture;
   public static boolean nextIsTexture;
   public static boolean targetIsTexture;
   public static boolean prevIsTexture;
   public static boolean currentIsTexture;
   private final List list = new CopyOnWriteArrayList();
   private final UI prevTexture;
   private final EasingAnimation unidentifiedHelper7 = new EasingAnimation(false, '\u0000', 200.0F, 496665058, '楚', Easing.LINEAR);
   private static final Identifier targetTexture = Identifier.of("arc", "textures/custom_hud_icon.png");
   private String text;
   private boolean lastIsTexture = true;

   public DrawScreenScreen(UI oldTexture) {
      super(Text.literal(TextManager.computeConfig11("arc-gui-title-clickgui")));
      this.prevTexture = oldTexture;
      float texture2 = 15.0F;
      ModuleCategory[] moduleCategorys = ModuleCategory.values();
      int texture3 = moduleCategorys.length;
      int texture4 = 0;

      do {
         ModuleCategory moduleCategory = moduleCategorys[texture4];
         if (moduleCategory != ModuleCategory.otherMOVEMENT) {
            CategoryPanel categoryPanel = new CategoryPanel(moduleCategory, texture2, 15.0F, 14936090835792L);
            this.list.add(categoryPanel);
            texture2 += categoryPanel.getAmount42() + 3.0F;
         }
      } while (++texture4 < 8);
   }

   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      if (UI.createSetting81().isSetting39()) {
         Mc.client.gameRenderer.renderBlur(delta);
         Mc.client.getFramebuffer().beginWrite(false);
      }

      context.fillGradient(
         0,
         0,
         context.getScaledWindowWidth(),
         (int)(context.getScaledWindowHeight() / 2.0),
         UI.createSetting81().getValue70(UI.getColor18().getRGB()),
         UI.createSetting81().getValue70(UI.getColor19().getRGB())
      );
      context.fillGradient(
         0,
         (int)(context.getScaledWindowHeight() * 0.5),
         context.getScaledWindowWidth(),
         context.getScaledWindowHeight(),
         UI.createSetting81().getValue70(UI.getColor19().getRGB()),
         UI.createSetting81().getValue70(UI.computeColor24().getRGB())
      );
      mouseX = (int)(mouseX / targetColor);
      mouseY = (int)(mouseY / targetColor);
      context.getMatrices().push();
      context.getMatrices().scale(targetColor, targetColor, 1.0F);
      context.getMatrices().push();
      int color26 = UI.createSetting81().getValue70(-1);
      if (UI.createSetting81().isFlag43()) {
         RenderUtils.computeGlyph3(context, TextManager.computeConfig11("arc-gui-hint-reset-clickgui"), 1.0F, 1.0F, color26);
         RenderUtils.computeGlyph3(context, TextManager.computeConfig11("arc-gui-hint-hscroll"), 1.0F, 1 + RenderUtils.getTextHeight(), color26);
         RenderUtils.computeGlyph3(context, TextManager.computeConfig11("arc-gui-hint-bindmode"), 1.0F, 1 + RenderUtils.getTextHeight() * 2, color26);
         RenderUtils.computeGlyph3(context, TextManager.computeConfig11("arc-gui-hint-hidemodule"), 1.0F, 1 + RenderUtils.getTextHeight() * 3, color26);
      }

      this.computeColor(context);
      boolean found = false;
      Iterator widget47 = this.list.iterator();

      while (widget47.hasNext()) {
         CategoryPanel categoryPanel = (CategoryPanel)widget47.next();
         if (categoryPanel.isFlag59((float)mouseX, (float)mouseY) && prevIsTexture && this.isScale()) {
            categoryPanel.computeConfig14(true);
         }

         categoryPanel.renderAt(context, mouseX, mouseY);
         if (!categoryPanel.isFlag45()) {
            continue;
         }

         Iterator module265 = categoryPanel.getList().iterator();

         while (module265.hasNext()) {
            DrawMatrixHelper drawMatrixHelper = (DrawMatrixHelper)module265.next();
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

            Iterator module266 = drawMatrixHelper.getList().iterator();

            while (module266.hasNext()) {
               DrawBase drawBase = (DrawBase)module266.next();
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
         this.unidentifiedHelper7.setReverse(found && !currentIsTexture && colorBase == null);
         if (this.unidentifiedHelper7.getEasedProgress() > 0.01F && this.text != null) {
            int color27 = RenderUtils.getTextWidth(this.text);
            int color28 = (int)(60.0 * this.unidentifiedHelper7.getEasedProgress());
            int color29 = UI.createSetting81().getValue70(new Color(0, 0, 0, 50 + color28).getRGB());
            BufferVertexBase.computeValue13(context, (double)(mouseX + 10.0F), (double)(mouseY - 8.0F), (double)(color27 + 4.0F), (double)(RenderUtils.getTextHeight() + 2.0F), color29);
            RenderUtils.computeGlyph3(context, this.text, mouseX + 12.0F, mouseY - 6.0F, ColorUtils.getValue79(-1, (float)this.unidentifiedHelper7.getEasedProgress()));
         }
      }

      targetIsTexture = false;
      otherIsTexture = false;
      otherTexture = mouseX;
      nextTexture = mouseY;
      context.getMatrices().pop();
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      mouseX /= targetColor;
      mouseY /= targetColor;
      if (button == 0) {
         targetIsTexture = true;
         prevIsTexture = true;
      } else if (button == 1) {
         otherIsTexture = true;
         nextIsTexture = true;
      }

      Iterator otherMouse = this.list.iterator();

      while (otherMouse.hasNext()) {
         ((CategoryPanel)otherMouse.next()).drawPanelHeader((int)mouseX, (int)mouseY, button);
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      mouseX /= targetColor;
      mouseY /= targetColor;
      if (button == 0) {
         prevIsTexture = false;
         colorBase = null;
      } else if (button == 1) {
         nextIsTexture = false;
      }

      Iterator color30 = this.list.iterator();

      while (color30.hasNext()) {
         ((CategoryPanel)color30.next()).drawPanelFooter();
      }

      return super.mouseReleased(mouseX, mouseY, button);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      Iterator nextMouse = this.list.iterator();

      while (nextMouse.hasNext()) {
         CategoryPanel categoryPanel = (CategoryPanel)nextMouse.next();
         if (currentIsTexture) {
            float otherKey = (float)(categoryPanel.createMatrix15() + verticalAmount * UI.createSetting81().getWidget16());
            categoryPanel.computeScale2(otherKey, categoryPanel.createMatrix16());
         } else {
            float nextKey = (float)(categoryPanel.createMatrix16() + verticalAmount * UI.createSetting81().getWidget16());
            categoryPanel.computeScale2(categoryPanel.createMatrix15(), nextKey);
         }
      }

      return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 340) {
         currentIsTexture = true;
      }

      if (keyCode == 290 && currentIsTexture) {
         UI.drawScreenScreen = new DrawScreenScreen(this.prevTexture);
         this.prevTexture.disable();
         this.prevTexture.computeSetting();
      }

      this.lastIsTexture = true;
      Iterator widget48 = this.list.iterator();

      while (widget48.hasNext()) {
         CategoryPanel categoryPanel = (CategoryPanel)widget48.next();
         if (categoryPanel.getDrawHelper2() != null && categoryPanel.getDrawHelper2().isTimestamp5()) {
            this.lastIsTexture = false;
         } else {
            Iterator tempIterator = categoryPanel.getList().iterator();

            while (tempIterator.hasNext()) {
               Iterator newIterator = ((DrawMatrixHelper)tempIterator.next()).getList().iterator();

               while (newIterator.hasNext()) {
                  DrawBase drawBase = (DrawBase)newIterator.next();
                  if (drawBase instanceof DrawHelper && ((DrawHelper)drawBase).isFlag56()
                     || drawBase instanceof RenderHelper5 && ((RenderHelper5)drawBase).isTimestamp3()
                     || drawBase instanceof MathHelperIdentifierHelper && ((MathHelperIdentifierHelper)drawBase).isTimestamp2()
                     || drawBase instanceof MathHelperHelper && ((MathHelperHelper)drawBase).isTimestamp9()) {
                     this.lastIsTexture = false;
                     break;
                  }
               }
            }
         }
      }

      widget48 = this.list.iterator();

      while (widget48.hasNext()) {
         ((CategoryPanel)widget48.next()).drawPanelButton(keyCode);
      }

      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 340) {
         currentIsTexture = false;
      }

      return super.keyReleased(keyCode, scanCode, modifiers);
   }

   public boolean charTyped(char targetKey, int modifiers) {
      Iterator prevKey = this.list.iterator();

      while (prevKey.hasNext()) {
         ((CategoryPanel)prevKey.next()).drawPanelKey(targetKey);
      }

      return super.charTyped(targetKey, modifiers);
   }

   public boolean shouldPause() {
      return false;
   }

   public void close() {
      this.prevTexture.disable();
      super.close();
   }

   public void onDisplayed() {
      targetIsTexture = false;
      prevIsTexture = false;
      otherIsTexture = false;
      nextIsTexture = false;
      currentIsTexture = false;
      colorBase = null;
   }

   public boolean shouldCloseOnEsc() {
      return this.lastIsTexture;
   }

   private void computeColor(DrawContext context2) {
      float color31 = UI.createSetting81().getMouse3();
      if (color31 != 1.0F) {
         float color32 = context2.getScaledWindowHeight() / 8.0F * (color31 - 1.0F);
         context2.getMatrices().translate(0.0F, color32, 0.0F);
      }
   }

   private boolean isScale() {
      Iterator firstScale = this.list.iterator();

      while (firstScale.hasNext()) {
         if (((CategoryPanel)firstScale.next()).isFlag46()) {
            return false;
         }
      }

      return true;
   }

   public List getList() {
      return this.list;
   }
}
