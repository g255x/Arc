package me.g255.arc.client.manager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.render.RenderEvent;
import me.g255.arc.client.gui.DrawBufferScreen;
import me.g255.arc.client.module.client.HUD;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.utils.render.DrawTextLayerTypeHelper;
import me.g255.arc.client.utils.render.FramebufferWindowUtils;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class DrawMatrixManager {
   private final Map map;
   public static DrawTextLayerTypeHelper drawTextLayerTypeHelper;
   public static boolean oldIsModule;

   public DrawMatrixManager() {
      LinkedHashMap linkedHashMap = new LinkedHashMap();
      this.map = Collections.synchronizedMap(linkedHashMap);
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @EventListener
   public void onRender(RenderEvent renderEvent) {
      if (!(Mc.client.currentScreen instanceof DrawBufferScreen) && HUD.createSetting137().isEnabled()) {
         this.computeEvent19(renderEvent.getContext(), renderEvent.getEvent55(), false);
      }
   }

   public void computeEvent19(DrawContext context, float event325, boolean isEvent171) {
      if (drawTextLayerTypeHelper == null) {
         drawTextLayerTypeHelper = createChat();
      }

      Iterator event326 = this.map.values().iterator();

      while (event326.hasNext()) {
         RenderModule renderModule = (RenderModule)event326.next();
         if (renderModule.isEnabled()) {
            renderModule.onPreRender();
            if (renderModule.isSetting24() && renderModule.isSetting23()) {
               while (event326.hasNext()) {
                  renderModule = (RenderModule)event326.next();
                  if (renderModule.isEnabled()) {
                     renderModule.onPreRender();
                     if (renderModule.isSetting24() && renderModule.isSetting23()) {
                     }
                  }
               }

               drawTextLayerTypeHelper.createGlyph10();
               final DrawContext context2 = context;
               final DrawMatrixManager drawMatrixManager = this;
               Runnable framebuffer23 = new Runnable() {
                  @Override
                  public void run() {
                     drawMatrixManager.createValue9(context2);
                  }
               };
               float framebuffer24 = HUD.createSetting137().createSetting138();
               FramebufferWindowUtils.createShader25(framebuffer23, framebuffer24, event325);
               drawTextLayerTypeHelper.computeGlyph6(context);
               break;
            }
         }
      }

      drawTextLayerTypeHelper.createGlyph10();
      event326 = this.map.values().iterator();

      while (event326.hasNext()) {
         RenderModule renderModule2 = (RenderModule)event326.next();
         if (renderModule2.isEnabled()) {
            if (renderModule2.isSetting24()) {
               if (!renderModule2.isSetting23()) {
                  renderModule2.renderWithRoundedCorners(context);
               }

               context.getMatrices().push();
               context.getMatrices().translate(2.0F, 2.0F, 0.0F);
               renderModule2.render(context);
               context.getMatrices().pop();
            } else {
               renderModule2.render(context);
            }

            if (isEvent171) {
               renderModule2.createSetting5(context);
            }
         }
      }

      drawTextLayerTypeHelper.computeGlyph6(context);
   }

   public void createValue11(RenderModule renderModule) {
      Map otherMap = this.map;
      String str = renderModule.getConfigKey();
      otherMap.put(str, renderModule);
   }

   public RenderModule createValue12(String str) {
      return (RenderModule)this.map.get(str);
   }

   public List createList() {
      return new ArrayList(this.map.values());
   }

   void createValue9(DrawContext context) {
      Iterator iterator3 = this.map.values().iterator();

      while (iterator3.hasNext()) {
         RenderModule renderModule = (RenderModule)iterator3.next();
         if (renderModule.isEnabled() && renderModule.isSetting24() && renderModule.isSetting23()) {
            renderModule.renderWithRoundedCorners(context);
         }
      }
   }

   private static DrawTextLayerTypeHelper createChat() {
      return new DrawTextLayerTypeHelper(false);
   }
}
