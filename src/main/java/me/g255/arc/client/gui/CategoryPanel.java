package me.g255.arc.client.gui;

import me.g255.arc.client.manager.TextManager;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.api.JsonConfigCodec;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.render.DrawBase;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.render.DrawHelper2;
import me.g255.arc.client.utils.render.DrawMatrixHelper;
import me.g255.arc.client.utils.render.FontLoader;
import me.g255.arc.client.utils.render.MathHelperIdentifierHelper;
import me.g255.arc.client.utils.render.RenderHelper2;
import me.g255.arc.client.utils.world.DirectionUtils;
import me.g255.arc.client.utils.world.SoundEventHelper;

public class CategoryPanel extends RenderHelper2 implements JsonConfigCodec {
   private final String text;
   private final ModuleCategory moduleCategory;
   private final List list = new CopyOnWriteArrayList();
   private final EasingAnimation unidentifiedHelper7 = new EasingAnimation(false, '\u0000', 200.0F, 496665058, '楚', Easing.CUBIC_OUT);
   private float event99;
   private boolean firstIsModule;
   private boolean tempIsModule;
   private DrawHelper2 drawHelper2;

   public CategoryPanel(ModuleCategory moduleCategory2, float module244) {
      super(module244);
      this.moduleCategory = moduleCategory2;
      this.text = TextManager.computeConfig11("arc-gui-category-" + moduleCategory2.name().toLowerCase());
      Iterator module245 = Managers.moduleManager.createModule11().iterator();

      while (module245.hasNext()) {
         ModuleBase moduleBase = (ModuleBase)module245.next();
         if (moduleBase.getModuleCategory() == moduleCategory2) {
            List module246 = this.list;
            DrawMatrixHelper drawMatrixHelper = new DrawMatrixHelper(moduleBase, this, module244, 15.0F);
            module246.add(drawMatrixHelper);
         }
      }

      this.computeConfig13(true);
   }

   public CategoryPanel(ModuleCategory moduleCategory2, float module247, float module248, long module249) {
      this(moduleCategory2, module247);
   }

   @Override
   public void renderAt(DrawContext context, int widget16, int widget17) {
      this.getValue96(RenderUtils.getTextHeight() + 6.0F);
      if (this.tempIsModule) {
         this.module140 = this.module140 + (DrawScreenScreen.otherTexture - this.widget6);
         this.module141 = this.module141 + (DrawScreenScreen.nextTexture - this.widget7);
      }

      this.widget8 = 1.5F;
      if (this.drawHelper2 != null) {
         this.widget8 = this.widget8 + this.drawHelper2.getAmount41();
      }

      Iterator widget18 = this.list.iterator();

      while (true) {
         DrawMatrixHelper drawMatrixHelper;
         String str;
         String module250;
         do {
            if (!widget18.hasNext()) {
               int index44 = UI.createSetting81().getColor20(this.module141);
               int glyph5 = UI.isFlag41() ? -16777216 : -1;
               double color19 = 0.0;
               double color20 = 0.0;
               if (UI.getWidget17().isColor()) {
                  color19 = 1.5;
               } else if (UI.getWidget17().isColor4() || !UI.getWidget17().isColor3()) {
                  color20 = 0.5;
               }

               if (this.unidentifiedHelper7.getEasedProgress() > 0.01F) {
                  float color21 = this.module141;
                  if (this.drawHelper2 != null) {
                     color21 += this.drawHelper2.getAmount41();
                  }

                  this.createWidget14(this.module140, this.module141 + this.module143, this.module140 + this.module142, this.module141 + this.module143 + this.widget8 * this.unidentifiedHelper7.getEasedProgress());
                  computeValue13(context, this.module140 + 1.5 - color20, this.module141 + this.module143, this.module142 - 3.0F + color20 * 2.0, this.widget8 - 1.5 + color20, UI.getWidget17().createColor().getRGB());
                  if (this.drawHelper2 != null) {
                     this.drawHelper2.createTimestamp3(context, this.module140 + 2.0F, this.module141 + this.module143);
                  }

                  this.event99 = color21 + this.module143;
                  if (UI.getWidget17().isColor4()) {
                     this.event99 += 0.5F;
                  }

                  Iterator module251 = this.list.iterator();

                  while (module251.hasNext()) {
                     DrawMatrixHelper drawMatrixHelper2 = (DrawMatrixHelper)module251.next();
                     if (DrawHelper2.text != null) {
                        module250 = drawMatrixHelper2.getModuleBase().getLocalizedModuleName().toLowerCase();
                        String module252 = DrawHelper2.text.toLowerCase();
                        if (!module250.contains(module252)) {
                           continue;
                        }
                     }

                     drawMatrixHelper2.getColor17(context, this.module140 + 1.5F, this.event99, widget16, widget17);
                     this.event99 = this.event99 + drawMatrixHelper2.getAmount41();
                     if (UI.getWidget17().isColor4()) {
                        this.event99 += 0.5F;
                     }
                  }

                  this.createFramebuffer10();
                  if (!UI.getWidget17().isColor()) {
                     computeValue13(context, this.module140 + this.module142 - 1.5 + color20, this.module141 + this.module143, 1.5 - color20, this.widget8 * this.unidentifiedHelper7.getEasedProgress(), UI.computeColor25().getRGB());
                     computeValue13(context, this.module140, this.module141 + this.module143, 1.5 - color20, this.widget8 * this.unidentifiedHelper7.getEasedProgress(), UI.computeColor25().getRGB());
                     computeValue13(
                        context,
                        this.module140 + 1.5 - color20,
                        this.module141 + this.module143 + this.widget8 * this.unidentifiedHelper7.getEasedProgress() - 1.5 + color20,
                        this.module142 - 3.0F + color20 * 2.0,
                        1.5 - color20,
                        UI.computeColor25().getRGB()
                     );
                  }

                  if (UI.getWidget17().isModule3()) {
                     computeValue13(context, this.module140 + this.module142 - color19, this.module141 + this.module143, 0.5, (this.widget8 - color19) * this.unidentifiedHelper7.getEasedProgress(), index44);
                     computeValue13(context, this.module140 - 0.5 + color19, this.module141 + this.module143, 0.5, (this.widget8 - color19) * this.unidentifiedHelper7.getEasedProgress(), index44);
                  }
               }

               computeValue13(context, this.module140 + color19, this.module141, this.module142 - color19 * 2.0, this.module143, UI.computeColor25().getRGB());
               if (UI.getWidget17().isModule3()) {
                  computeValue13(context, this.module140 + this.module142 - color19, this.module141, 0.5, this.module143 + 0.5, index44);
                  computeValue13(context, this.module140 - 0.5 + color19, this.module141, 0.5, this.module143 + 0.5, index44);
                  computeValue13(context, this.module140 - 0.5 + color19, this.module141 - 0.5, this.module142 + 1.0F - color19 * 2.0, 0.5, index44);
                  computeValue13(context, this.module140 - 0.5 + color19, this.module141 + this.module143 + (this.widget8 - color19) * this.unidentifiedHelper7.getEasedProgress(), this.module142 + 1.0F - color19 * 2.0, 0.5, index44);
               }

               if (!UI.getWidget17().isColor2()) {
                  this.getValue95(context, getIndex4(this.text), this.module140 + 5.0F, this.module141 + 4.0F, glyph5);
               } else {
                  FontLoader.fontRenderer3.renderMatrix15(context.getMatrices(), this.moduleCategory.getDisplayName(), this.module140 + 4.0F, this.module141 + 5.0F, UI.createSetting81().getValue70(glyph5));
                  this.getValue95(context, getIndex4(this.text), this.module140 + this.module142 - RenderUtils.getTextWidth(getIndex4(this.text)) - 5.0F, this.module141 + 4.0F, glyph5);
               }

               this.widget6 = DrawScreenScreen.otherTexture;
               this.widget7 = DrawScreenScreen.nextTexture;
               return;
            }

            drawMatrixHelper = (DrawMatrixHelper)widget18.next();
            if (DrawHelper2.text == null) {
               break;
            }

            module250 = drawMatrixHelper.getModuleBase().getLocalizedModuleName().toLowerCase();
            str = DrawHelper2.text.toLowerCase();
         } while (!module250.contains(str));

         this.widget8 = this.widget8 + drawMatrixHelper.getAmount41();
         if (UI.getWidget17().isColor4()) {
            this.widget8 += 0.5F;
         }

         if (!(drawMatrixHelper.computeModule5() < 0.01F)) {
            this.widget8 = this.widget8 + 2.0F * drawMatrixHelper.computeModule5();
            Iterator setting197 = drawMatrixHelper.getList().iterator();

            while (setting197.hasNext()) {
               DrawBase drawBase = (DrawBase)setting197.next();
               if (drawBase.getSetting().isVisible()) {
                  this.widget8 = this.widget8 + drawBase.getAmount41() * drawMatrixHelper.computeModule5();
                  if (UI.getWidget17().isColor4()) {
                     this.widget8 = this.widget8 + 0.5F * drawMatrixHelper.computeModule5();
                  }

                  if (drawBase instanceof MathHelperIdentifierHelper && ((MathHelperIdentifierHelper)drawBase).getTimestamp3() > 0.01F) {
                     this.widget8 = this.widget8 + ((MathHelperIdentifierHelper)drawBase).getSetting36() * ((MathHelperIdentifierHelper)drawBase).getTimestamp3() * drawMatrixHelper.computeModule5();
                  } else if (drawBase instanceof SoundEventHelper && ((SoundEventHelper)drawBase).getSetting40() > 0.01F) {
                     this.widget8 = this.widget8 + ((SoundEventHelper)drawBase).getAmount47() * ((SoundEventHelper)drawBase).getSetting40() * drawMatrixHelper.computeModule5();
                  }
               }
            }
         }
      }
   }

   @Override
   public void drawPanelHeader(int event310, int event311, int event312) {
      super.drawPanelHeader(event310, event311, event312);
      if (event312 == 1 && this.isFlag59(event310, event311)) {
         this.firstIsModule = !this.firstIsModule;
         this.unidentifiedHelper7.setReverse(this.firstIsModule);
         if (UI.createSetting81().isColor19()) {
            Managers.soundManager.createEvent63(SoundManager.event118);
         }
      } else if (this.isFlag45()) {
         Iterator module253 = this.list.iterator();

         while (module253.hasNext()) {
            DrawMatrixHelper drawMatrixHelper = (DrawMatrixHelper)module253.next();
            if (DrawHelper2.text != null) {
               String module254 = drawMatrixHelper.getModuleBase().getLocalizedModuleName().toLowerCase();
               String str = DrawHelper2.text.toLowerCase();
               if (!module254.contains(str)) {
                  continue;
               }
            }

            drawMatrixHelper.drawPanelHeader(event310, event311, event312);
         }
      }

      if (this.drawHelper2 != null) {
         this.drawHelper2.drawPanelHeader(event310, event311, event312);
      }
   }

   @Override
   public void drawPanelFooter() {
      super.drawPanelFooter();
      this.tempIsModule = false;
      if (this.isFlag45()) {
         Iterator module255 = this.list.iterator();

         while (module255.hasNext()) {
            DrawMatrixHelper drawMatrixHelper = (DrawMatrixHelper)module255.next();
            if (DrawHelper2.text != null) {
               String module256 = drawMatrixHelper.getModuleBase().getLocalizedModuleName().toLowerCase();
               String str = DrawHelper2.text.toLowerCase();
               if (!module256.contains(str)) {
                  continue;
               }
            }

            drawMatrixHelper.drawPanelFooter();
         }
      }

      if (this.drawHelper2 != null) {
         this.drawHelper2.drawPanelFooter();
      }
   }

   @Override
   public void drawPanelButton(int module257) {
      super.drawPanelButton(module257);
      if (this.isFlag45()) {
         Iterator module258 = this.list.iterator();

         while (module258.hasNext()) {
            DrawMatrixHelper drawMatrixHelper = (DrawMatrixHelper)module258.next();
            if (DrawHelper2.text != null) {
               String module259 = drawMatrixHelper.getModuleBase().getLocalizedModuleName().toLowerCase();
               String str = DrawHelper2.text.toLowerCase();
               if (!module259.contains(str)) {
                  continue;
               }
            }

            drawMatrixHelper.drawPanelButton(module257);
         }
      }

      if (this.drawHelper2 != null) {
         this.drawHelper2.drawPanelButton(module257);
      }
   }

   @Override
   public void drawPanelKey(char module260) {
      super.drawPanelKey(module260);
      if (this.isFlag45()) {
         Iterator module261 = this.list.iterator();

         while (module261.hasNext()) {
            DrawMatrixHelper drawMatrixHelper = (DrawMatrixHelper)module261.next();
            if (DrawHelper2.text != null) {
               String module262 = drawMatrixHelper.getModuleBase().getLocalizedModuleName().toLowerCase();
               String str = DrawHelper2.text.toLowerCase();
               if (!module262.contains(str)) {
                  continue;
               }
            }

            drawMatrixHelper.drawPanelKey(module260);
         }
      }

      if (this.drawHelper2 != null) {
         this.drawHelper2.drawPanelKey(module260);
      }
   }

   @Override
   public JsonObject encodeConfigValue(int config43, int config44, char config45) {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("category", this.moduleCategory.name());
      jsonObject.addProperty("x", this.createMatrix15());
      jsonObject.addProperty("y", this.createMatrix16());
      jsonObject.addProperty("open", this.isFlag45());
      return jsonObject;
   }

   public CategoryPanel createConfig21(JsonObject jsonObject) {
      if (!jsonObject.has("x") || !jsonObject.has("y") || !jsonObject.has("open")) {
         return null;
      }

      JsonElement jsonElement = jsonObject.get("x");
      JsonElement jsonElement2 = jsonObject.get("y");
      JsonElement jsonElement3 = jsonObject.get("open");
      this.computeScale2(jsonElement.getAsFloat(), jsonElement2.getAsFloat());
      this.computeConfig13(jsonElement3.getAsBoolean());
      return null;
   }

   public boolean isConfig13(float config46, float config47) {
      return this.isFlag60(config46, config47, this.module140, this.module141, this.module142, this.computeAmount3());
   }

   public void computeConfig12(float config48) {
      this.event99 += config48;
   }

   public ModuleCategory getModuleCategory() {
      return this.moduleCategory;
   }

   public boolean isFlag45() {
      return this.firstIsModule && this.unidentifiedHelper7.getEasedProgress() > 0.1F;
   }

   public void computeConfig13(boolean isFlag83) {
      this.firstIsModule = isFlag83;
      this.unidentifiedHelper7.setReverse(isFlag83);
   }

   public float computeAmount3() {
      return this.module143 + this.widget8;
   }

   public List getList() {
      return this.list;
   }

   public boolean isFlag46() {
      return this.tempIsModule;
   }

   public void computeConfig14(boolean isConfig16) {
      this.tempIsModule = isConfig16;
   }

   public DrawHelper2 getDrawHelper2() {
      return this.drawHelper2;
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      return this.createConfig21(jsonObject);
   }
}
