package me.g255.arc.client.utils.render;

import net.minecraft.client.gui.DrawContext;
import org.apache.commons.lang3.ArrayUtils;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.render.ColorBase;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;

public class DrawHelper2 extends ColorBase {
   public static String text = null;
   private final Stopwatch stopwatch;
   private char[] module163;
   private boolean isModule94;
   private boolean isModule95;
   private boolean targetIsColor;

   public DrawHelper2(RenderHelper2 renderHelper2, float color768, float color769) {
      super(renderHelper2, color768, color769, 107.0F);
      this.stopwatch = new StopwatchImpl();
      this.module163 = "".toCharArray();
   }

   @Override
   public void renderAt(DrawContext context, int timestamp49, int timestamp50) {
   }

   public void createTimestamp3(DrawContext context, float timestamp51, float timestamp52) {
      this.getValue96(RenderUtils.getTextHeight() + UI.createSetting81().computeColor29());
      this.module140 = timestamp51;
      this.module141 = timestamp52;
      int value162 = UI.createSetting81().getValue70(-1);
      String str = this.isModule94 ? new String(this.module163) + this.createTimestamp4() : getIndex4("Search..");
      if (this.isModule95 && str.isEmpty()) {
         str = getIndex4("Search..");
      }

      this.getValue95(context, str, timestamp51 + 5.0F, timestamp52 + UI.createSetting81().computeColor30(), value162);
   }

   @Override
   public void createIndex(DrawContext context, int value163) {
      computeValue13(context, this.module140 + 1.0F, this.module141, this.module142 - 1.0F, this.module143, value163);
   }

   @Override
   public void drawPanelHeader(int value164, int value165, int value166) {
      if (this.isFlag59(value164, value165)) {
         if (value166 == 0) {
            if (!this.isModule94 || !this.isModule95) {
               this.isModule94 = !this.isModule94;
               if (!this.isModule94) {
                  text = null;
                  this.module163 = "".toCharArray();
               }
            }

            this.isModule95 = false;
            if (UI.createSetting81().isColor19()) {
               Managers.soundManager.createEvent63(SoundManager.event118);
            }
         }
      } else {
         this.isModule95 = true;
      }
   }

   @Override
   public void drawPanelFooter() {
   }

   @Override
   public void drawPanelButton(int value167) {
      if (this.isModule94) {
         switch (value167) {
            case 32:
               this.isModule95 = true;
               break;
            case 256:
            case 257:
               this.isModule94 = false;
               text = null;
               this.module163 = "".toCharArray();
               break;
            case 259:
               if (this.module163.length != 0 && !this.isModule95) {
                  this.module163 = ArrayUtils.remove(this.module163, this.module163.length - 1);
                  text = new String(this.module163);
               }
         }
      }
   }

   @Override
   public void drawPanelKey(char movement128) {
      if (this.isModule94 && !this.isModule95) {
         this.module163 = ArrayUtils.add(this.module163, movement128);
         text = new String(this.module163);
      }
   }

   public boolean isTimestamp5() {
      return this.isModule94;
   }

   public String createTimestamp4() {
      if (this.stopwatch.hasElapsed(250)) {
         this.targetIsColor = !this.targetIsColor;
         this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
      }

      return this.targetIsColor && this.isModule94 && !this.isModule95 ? "_" : "";
   }
}
