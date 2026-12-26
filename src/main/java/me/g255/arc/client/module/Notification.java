package me.g255.arc.client.module;

import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import me.g255.arc.client.gui.DrawBufferScreen;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.chat.NotificationLeftRightMode;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.model.render.LeftMiddleMode;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.chat.NotificationUtils;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.SmoothedValue;

public class Notification extends RenderModule {
   public static Notification INSTANCE;
   private final List list = new CopyOnWriteArrayList();
   SmoothedValue unidentifiedHelper9_1 = new SmoothedValue();
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("OnChat", "Client messages", true));
   Setting leftRightMode = this.registerSetting(new EnumSetting("X-Location", "", NotificationLeftRightMode.otherCHAT, NotificationLeftRightMode.values()));
   double setting13 = 300.0;
   double setting14 = 200.0;
   double setting15 = 2000.0;
   float setting16;
   float setting17;
   Easing easing = Easing.CUBIC_IN_OUT;

   public Notification() {
      super("Notification", "Notification");
      INSTANCE = this;
      this.computeSetting();
      this.numberSetting1.setValue(0.0F);
      this.numberSetting2.setValue(10.0F);
      this.leftMiddleMode.setValue(LeftMiddleMode.MIDDLE);
   }

   @Override
   public void enable() {
      this.list.clear();
   }

   public void getSetting21(String str, int setting605) {
      if (this.isEnabled()) {
         if (setting605 != 0) {
            Iterator iterator6 = this.list.iterator();

            while (iterator6.hasNext()) {
               NotificationUtils notificationUtils = (NotificationUtils)iterator6.next();
               if (notificationUtils.lastChat == setting605) {
                  notificationUtils.nextIsTimestamp = true;
               }
            }
         }

         List setting606 = this.list;
         NotificationUtils notificationUtils2 = new NotificationUtils(str, setting605);
         setting606.add(notificationUtils2);
      }
   }

   public boolean isSetting19() {
      return (Boolean)this.booleanSetting1_1.getValue();
   }

   @Override
   public void onPreRender() {
      this.setting17 = 0.0F;
      this.setting16 = 0.0F;
      int setting607 = RenderUtils.getTextHeight() + 1;
      List setting608 = this.list;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object timestamp27) {
            return Notification.isColor12((NotificationUtils)timestamp27);
         }
      };
      setting608.removeIf(predicate);
      Iterator timestamp28 = this.list.iterator();

      while (timestamp28.hasNext()) {
         NotificationUtils notificationUtils = (NotificationUtils)timestamp28.next();
         if (notificationUtils.stopwatch.hasElapsed(this.setting15) || !notificationUtils.nextIsChat && notificationUtils.nextIsTimestamp) {
            notificationUtils.nextIsChat = true;
            notificationUtils.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
         }

         if (notificationUtils.nextIsChat) {
            notificationUtils.firstChat = 1.0 - this.easing.ease(Math.min(notificationUtils.stopwatch.getElapsedTime() / this.setting14, 1.0));
         } else {
            notificationUtils.firstChat = this.easing.ease(Math.min(notificationUtils.stopwatch.getElapsedTime() / this.setting13, 1.0));
         }

         if (!(notificationUtils.firstChat < 0.03)) {
            this.setting16 = Math.max(RenderUtils.getTextWidth(notificationUtils.text), this.setting16);
            this.setting17 = this.setting17 + (float)(notificationUtils.firstChat * setting607);
         }
      }
   }

   @Override
   public void renderWithRoundedCorners(DrawContext context) {
      MatrixStack setting609 = context.getMatrices();
      float setting610 = this.add();
      float setting611 = this.computeSetting21();
      float setting612 = this.getCornerOffsetX();
      float setting613 = this.getCornerOffsetY();
      float setting614 = (Float)this.numberSetting3.getValue();
      Color setting615 = (Color)this.colorSetting1.getValue();
      double setting616 = ((Color)this.colorSetting1.getValue()).getAlpha();
      SmoothedValue setting617 = this.unidentifiedHelper9_1;
      double setting618 = this.setting17 >= RenderUtils.getTextHeight() ? 1.0 : 0.0;
      Easing easing2 = Easing.BACK_OUT;
      RenderUtils.renderGlyph3(setting609, setting610, setting611, setting612, setting613, setting614, ColorUtils.withAlpha(setting615, (int)(setting616 * setting617.createAmount(setting618, 300L, easing2))));
   }

   @Override
   public float getCornerOffsetX() {
      return this.setting16 < 5.0F && client.currentScreen instanceof DrawBufferScreen ? 5.0F : this.setting16 + super.getCornerOffsetX();
   }

   @Override
   public float getCornerOffsetY() {
      return this.setting17 < 5.0F && client.currentScreen instanceof DrawBufferScreen ? 5.0F : this.setting17 + super.getCornerOffsetY();
   }

   @Override
   public void render(DrawContext context) {
      float widget308 = this.add();
      int widget309 = RenderUtils.getTextHeight() + 2;
      float widget310 = this.computeSetting21() - widget309;
      List widget311 = this.list;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object context) {
            return Notification.isColor11((NotificationUtils)context);
         }
      };
      widget311.removeIf(predicate);
      Iterator timestamp29 = this.list.iterator();

      while (timestamp29.hasNext()) {
         NotificationUtils notificationUtils = (NotificationUtils)timestamp29.next();
         if (notificationUtils.stopwatch.hasElapsed(this.setting15) || !notificationUtils.nextIsChat && notificationUtils.nextIsTimestamp) {
            notificationUtils.nextIsChat = true;
            notificationUtils.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
         }

         if (notificationUtils.nextIsChat) {
            notificationUtils.firstChat = 1.0 - this.easing.ease(Math.min(notificationUtils.stopwatch.getElapsedTime() / this.setting14, 1.0));
         } else {
            notificationUtils.firstChat = this.easing.ease(Math.min(notificationUtils.stopwatch.getElapsedTime() / this.setting13, 1.0));
         }

         if (!(notificationUtils.firstChat < 0.03)) {
            context.getMatrices().push();
            MatrixStack matrices = context.getMatrices();
            float matrix227 = widget310 + widget309;
            matrices.translate(0.0F, matrix227, 0.0F);
            widget310 += (float)(notificationUtils.firstChat * widget309);
            float matrix228 = RenderUtils.getTextWidth(notificationUtils.text);
            float matrix229;
            if (this.leftRightMode.getValue() != NotificationLeftRightMode.Right
               && (
                  this.leftRightMode.getValue() != NotificationLeftRightMode.otherCHAT
                     || this.getValue51() != LeftMiddleMode.RIGHT
                        && this.getValue51() != LeftMiddleMode.RIGHT_OFFSET
                        && (!this.getSetting27().isEmpty() || !(widget308 > client.getWindow().getScaledWidth() / 2.0))
               )) {
               matrix229 = this.leftRightMode.getValue() != NotificationLeftRightMode.Middle
                     && (this.leftRightMode.getValue() != NotificationLeftRightMode.otherCHAT || this.getValue51() != LeftMiddleMode.MIDDLE)
                  ? widget308
                  : widget308 + this.setting16 / 2.0F - matrix228 / 2.0F;
            } else {
               if (this.leftRightMode.getValue() != NotificationLeftRightMode.Middle
                  && this.leftRightMode.getValue() == NotificationLeftRightMode.otherCHAT
                  && this.getValue51() == LeftMiddleMode.MIDDLE) {
               }

               matrix229 = widget308 + this.setting16 - matrix228;
            }

            float color152 = matrix229;
            this.getColor16(context, notificationUtils.text, color152, 0.0F, (new Color(255, 255, 255, (int)(255.0 * notificationUtils.firstChat))).getRGB());
            context.getMatrices().pop();
         }
      }
   }

   static boolean isColor11(NotificationUtils notificationUtils) {
      return notificationUtils.firstChat == 0.0 && notificationUtils.nextIsChat;
   }

   static boolean isColor12(NotificationUtils notificationUtils) {
      return notificationUtils.firstChat == 0.0 && notificationUtils.nextIsChat;
   }
}
