package me.g255.arc.client.utils.render;

import java.awt.Color;
import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import me.g255.arc.client.gui.CategoryPanel;
import me.g255.arc.client.gui.DrawScreenScreen;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.render.ColorBase;
import me.g255.arc.client.render.DrawBase;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.ItemListSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.world.SoundEventHelper;

public class DrawMatrixHelper extends ColorBase {
   private final ModuleBase moduleBase;
   private final List list = new CopyOnWriteArrayList();
   private final EasingAnimation unidentifiedHelper7 = new EasingAnimation(false, '\u0000', 200.0F, 496665058, '楚', Easing.CUBIC_OUT);
   private final SmoothedValue unidentifiedHelper9 = new SmoothedValue();
   private static final Color module165 = new Color(-5592406);
   private float module166;
   private boolean isModule96;
   private static final String module164 = "Enabled";

   public DrawMatrixHelper(ModuleBase moduleBase2, CategoryPanel categoryPanel, float module375, float module376) {
      super(categoryPanel, module375, module376, 102.0F);
      this.moduleBase = moduleBase2;
      Iterator module377 = moduleBase2.createSetting35().iterator();

      while (module377.hasNext()) {
         Setting module378 = (Setting)module377.next();
         if (!module378.getText().equalsIgnoreCase("Enabled")) {
            if (module378.getValue() instanceof Boolean) {
               List module379 = this.list;
               RenderHelper renderHelper = new RenderHelper(categoryPanel, this, module378, module375, module376);
               module379.add(renderHelper);
            } else if (module378.getValue() instanceof Double) {
               List module380 = this.list;
               MathHelperHelper mathHelperHelper = new MathHelperHelper(categoryPanel, this, module378, module375, module376);
               module380.add(mathHelperHelper);
            } else if (module378.getValue() instanceof Float) {
               List setting936 = this.list;
               MathHelperHelper mathHelperHelper2 = new MathHelperHelper(categoryPanel, this, module378, module375, module376);
               setting936.add(mathHelperHelper2);
            } else if (module378.getValue() instanceof Integer) {
               List setting937 = this.list;
               MathHelperHelper mathHelperHelper3 = new MathHelperHelper(categoryPanel, this, module378, module375, module376);
               setting937.add(mathHelperHelper3);
            } else if (module378.getValue() instanceof Enum) {
               List setting938 = this.list;
               SoundEventHelper soundEventHelper = new SoundEventHelper(categoryPanel, this, module378, module375, module376);
               setting938.add(soundEventHelper);
            } else if (module378.getValue() instanceof String) {
               List setting939 = this.list;
               RenderHelper5 renderHelper5 = new RenderHelper5(categoryPanel, this, module378, module375, module376);
               setting939.add(renderHelper5);
            } else if (module378.getValue() instanceof KeybindAction) {
               List setting940 = this.list;
               DrawHelper drawHelper = new DrawHelper(categoryPanel, this, module378, module375, module376);
               setting940.add(drawHelper);
            } else if (module378.getValue() instanceof Color) {
               List setting941 = this.list;
               MathHelperIdentifierHelper mathHelperIdentifierHelper = new MathHelperIdentifierHelper(categoryPanel, this, module378, module375, module376);
               setting941.add(mathHelperIdentifierHelper);
            } else if (module378 instanceof BlockListSetting || module378 instanceof ItemListSetting) {
               List setting942 = this.list;
               RenderHelper3 renderHelper3 = new RenderHelper3(categoryPanel, this, module378, module375, module376);
               setting942.add(renderHelper3);
            }
         }
      }

      this.isModule96 = false;
   }

   @Override
   public void renderAt(DrawContext context, int setting943, int setting944) {
      this.getColor17(context, this.module140, this.module141, setting943, setting944);
   }

   public void getColor17(DrawContext context, float module381, float module382, int color770, int color771) {
      int module383;
      Color color;
      label131: {
         int module384;
         label134: {
            boolean isModule118;
            Color module385;
            label129: {
               label128: {
                  this.getValue96(RenderUtils.getTextHeight() + UI.createSetting81().computeColor29());
                  this.module140 = module381;
                  this.module141 = module382;
                  ModuleBase moduleBase2 = this.moduleBase;
                  if (moduleBase2 instanceof ClientModule) {
                     boolean isModule119 = ((ClientModule)moduleBase2).isEnabled();
                     isModule118 = this.isFlag59(color770, color771);
                     color = null;
                     module383 = UI.isFlag41() ? -16777216 : -1;
                     if (UI.getWidget17().isColor3()) {
                        color = this.createColor49(isModule119, isModule118);
                        this.createIndex(context, color.getRGB());
                        if (UI.createSetting81().isFlag40() && !isModule119) {
                           module384 = -5592406;
                           break label134;
                        }
                        break label128;
                     }

                     if (!isModule119) {
                        if (UI.createSetting81().isFlag40()) {
                           module385 = module165;
                        } else {
                           module385 = new Color(module383);
                        }
                        break label129;
                     }
                  } else {
                     isModule118 = this.isFlag59(color770, color771);
                     color = null;
                     module383 = UI.isFlag41() ? -16777216 : -1;
                     if (UI.getWidget17().isColor3()) {
                        color = this.createColor49(true, isModule118);
                        this.createIndex(context, color.getRGB());
                        if (UI.createSetting81().isFlag40()) {
                        }
                        break label128;
                     }
                  }

                  module385 = new Color(UI.createSetting81().getColor20(this.module141));
                  break label129;
               }

               module384 = module383;
               break label134;
            }

            int module386 = this.colorHelper2.createColor32(module385, 150L, Easing.QUINT_OUT).getRGB();
            context.getMatrices().push();
            MatrixStack matrices = context.getMatrices();
            double module387 = 0.0;
            DecimalFormat module388 = ModuleBase.module12;
            double module389 = isModule118 ? 1.0 : 0.0;
            Easing easing = Easing.QUAD_OUT;
            double module390 = -1.0 * this.unidentifiedHelper9.createAmount(module389, 50L, easing);
            double module391 = Double.parseDouble(module388.format(module390));
            matrices.translate(0.0, module391, 0.0);
            this.getValue95(context, getIndex4(this.moduleBase.getLocalizedModuleName()), module381 + 3.0F, module382 + UI.createSetting81().computeColor30(), module386);
            context.getMatrices().pop();
            break label131;
         }

         int module392 = module384;
         this.getValue95(context, getIndex4(this.moduleBase.getLocalizedModuleName()), module381 + 3.0F, module382 + UI.createSetting81().computeColor30(), module392);
      }

      double module393 = this.unidentifiedHelper7.getEasedProgress();
      if (DrawScreenScreen.currentIsTexture && this.moduleBase instanceof ClientModule) {
         int module394 = ((ClientModule)this.moduleBase).isHidden() ? -8355712 : module383;
         FontLoader.fontRenderer3.renderMatrix14(context.getMatrices(), "a", module381 + this.module142 - 11.5, module382 + UI.createSetting81().computeColor30(), ColorUtils.createColor43(module394, 255));
      }

      if (UI.createSetting81().isFlag42()) {
         this.getValue95(context, "*", module381 + this.module142 - 4.0F - RenderUtils.getTextWidth("*"), module382 + 1.0F + UI.createSetting81().computeColor30(), module383);
      }

      if (module393 > 0.01F) {
         this.module166 = this.module141 + this.module143 + 0.5F;
         float module395 = 0.0F;
         Iterator setting945 = this.list.iterator();

         while (setting945.hasNext()) {
            DrawBase drawBase = (DrawBase)setting945.next();
            if (drawBase.getSetting().isVisible()) {
               module395 += drawBase.getAmount41();
               if (UI.getWidget17().isColor4()) {
                  module395 += 0.5F;
               }

               if (drawBase instanceof MathHelperIdentifierHelper && ((MathHelperIdentifierHelper)drawBase).getTimestamp3() > 0.01F) {
                  module395 += ((MathHelperIdentifierHelper)drawBase).getSetting36() * ((MathHelperIdentifierHelper)drawBase).getTimestamp3() * this.computeModule5();
               } else if (drawBase instanceof SoundEventHelper && ((SoundEventHelper)drawBase).getSetting40() > 0.01F) {
                  module395 += ((SoundEventHelper)drawBase).getAmount47() * ((SoundEventHelper)drawBase).getSetting40() * this.computeModule5();
               }
            }
         }

         this.createWidget14(this.module140, this.module166 - 1.0F, this.module140 + this.module142, this.module166 + (1.0F + module395) * module393);
         setting945 = this.list.iterator();

         while (setting945.hasNext()) {
            DrawBase drawBase2 = (DrawBase)setting945.next();
            drawBase2.computeScale2(module381 + 2.0F, this.module166);
            if (drawBase2.getSetting().isVisible()) {
               drawBase2.drawAt(context, module381 + 1.0F, this.module166, color770, color771);
               ((CategoryPanel)this.renderHelper2).computeConfig12((float)(drawBase2.getAmount41() * module393));
               if (UI.getWidget17().isColor4()) {
                  ((CategoryPanel)this.renderHelper2).computeConfig12(0.5F);
               }

               this.getValue56(drawBase2.getAmount41());
               if (UI.getWidget17().isColor4()) {
                  this.getValue56(0.5F);
               }
            }
         }

         if (UI.getWidget17().isColor3()) {
            computeValue13(context, module381, this.module141 + this.module143, 0.5, this.module166 - (this.module141 + this.module143) + 0.5, color.getRGB());
            computeValue13(context, module381 + this.module142 - 0.5, this.module141 + this.module143, 0.5, this.module166 - (this.module141 + this.module143) + 0.5, color.getRGB());
            computeValue13(context, module381, this.module166 + 0.5, this.module142, 0.5, color.getRGB());
         }

         this.createFramebuffer10();
         ((CategoryPanel)this.renderHelper2).computeConfig12((float)(2.0 * module393));
      } else {
         Iterator color772 = this.list.iterator();

         while (color772.hasNext()) {
            DrawBase drawBase3 = (DrawBase)color772.next();
            if (drawBase3 instanceof DrawHelper) {
               ((DrawHelper)drawBase3).getValue86();
            }

            if (drawBase3 instanceof RenderHelper5) {
               ((RenderHelper5)drawBase3).getTimestamp4();
            }

            if (drawBase3 instanceof MathHelperIdentifierHelper) {
               ((MathHelperIdentifierHelper)drawBase3).getSetting37();
            }

            if (drawBase3 instanceof MathHelperHelper) {
               ((MathHelperHelper)drawBase3).getTimestamp23();
            }
         }
      }
   }

   @Override
   public void drawPanelHeader(int module396, int module397, int module398) {
      if (this.isFlag59(module396, module397)) {
         label30: {
            if (module398 == 0) {
               ModuleBase moduleBase2 = this.moduleBase;
               if (moduleBase2 instanceof ClientModule) {
                  if (DrawScreenScreen.currentIsTexture) {
                     ((ClientModule)moduleBase2).setHidden(!((ClientModule)moduleBase2).isHidden());
                  } else {
                     ((ClientModule)moduleBase2).getSetting2();
                  }

                  break label30;
               }
            }

            if (module398 == 1) {
               this.isModule96 = !this.isModule96;
               this.unidentifiedHelper7.setReverse(this.isModule96);
            }
         }

         if (UI.createSetting81().isColor19()) {
            Managers.soundManager.createEvent63(SoundManager.event118);
         }
      } else if (this.isModule96) {
         Iterator setting946 = this.list.iterator();

         while (setting946.hasNext()) {
            DrawBase drawBase = (DrawBase)setting946.next();
            if (drawBase.getSetting().isVisible()) {
               drawBase.drawPanelHeader(module396, module397, module398);
            }
         }
      }
   }

   @Override
   public void drawPanelFooter() {
      if (this.isModule96) {
         Iterator setting947 = this.list.iterator();

         while (setting947.hasNext()) {
            ((DrawBase)setting947.next()).drawPanelFooter();
         }
      }
   }

   @Override
   public void drawPanelButton(int index271) {
      if (this.isModule96) {
         Iterator iterator9 = this.list.iterator();

         while (iterator9.hasNext()) {
            ((DrawBase)iterator9.next()).drawPanelButton(index271);
         }
      }
   }

   @Override
   public void drawPanelKey(char character4) {
      if (this.isModule96) {
         Iterator iterator10 = this.list.iterator();

         while (iterator10.hasNext()) {
            ((DrawBase)iterator10.next()).drawPanelKey(character4);
         }
      }
   }

   public void getValue56(float amount158) {
      this.module166 += amount158;
   }

   public boolean isModule7() {
      return this.isModule96;
   }

   public float computeModule5() {
      return (float)this.unidentifiedHelper7.getEasedProgress();
   }

   public ModuleBase getModuleBase() {
      return this.moduleBase;
   }

   public List getList() {
      return this.list;
   }
}
