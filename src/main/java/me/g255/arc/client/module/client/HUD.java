package me.g255.arc.client.module.client;

import java.awt.Color;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.Window;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.event.FillEvent;
import me.g255.arc.client.event.SetScreenEvent;
import me.g255.arc.client.event.render.RenderHeldItemTooltipEvent;
import me.g255.arc.client.event.render.RenderStatusEffectOverlayEvent;
import me.g255.arc.client.gui.DrawBufferScreen;
import me.g255.arc.client.gui.DrawScreenScreen;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.model.render.HUDMoveHideMode;
import me.g255.arc.client.model.render.OffGradientMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.BooleanSetting5;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class HUD extends ClientModule {
   private static HUD INSTANCE;
   private final EasingAnimation unidentifiedHelper7 = createSetting58(Easing.CUBIC_OUT);
   private static DrawBufferScreen drawBufferScreen;
   Setting editor;
   Setting potionHud;
   Setting itemName;
   Setting dynamicY;
   Setting xOffset;
   Setting yOffset;
   Setting blurRadius;
   Setting rainbow;
   Setting speed;
   Setting saturation;
   Setting brightness;
   Setting difference;
   public static boolean currentIsSetting;

   public HUD() {
      super("HUD", "Displays the HUD (heads up display) screen.", ModuleCategory.CLIENT);
      BooleanSetting5 booleanSetting5 = createSetting101("Editor", "Open hud editor screen", this::isEditorVisible);
      this.editor = this.registerSetting(booleanSetting5);
      this.potionHud = this.registerSetting(new EnumSetting("PotionHud", "Renders the Minecraft potion Hud", HUDMoveHideMode.MOVEMENT23, HUDMoveHideMode.values()));
      this.itemName = this.registerSetting(new EnumSetting("ItemName", "Renders the Minecraft item name display", HUDMoveHideMode.MOVEMENT23, HUDMoveHideMode.values()));
      this.dynamicY = this.registerSetting(new BooleanSetting("DynamicY", "Display above hotbar", false, this::isDynamicYVisible));
      this.xOffset = this.registerSetting(new NumberSetting("XOffset", "Item name display offset", -200, 0, 200, this::isXOffsetVisible));
      this.yOffset = this.registerSetting(new NumberSetting("YOffset", "Item name display offset", -200, 0, 200, this::isYOffsetVisible));
      this.blurRadius = this.registerSetting(new NumberSetting("BlurRadius", "", 1.0F, 8.0F, 20.0F));
      this.rainbow = this.registerSetting(new EnumSetting("Rainbow", "The rendering mode for rainbow", OffGradientMode.OFFGRADIENTMODE, OffGradientMode.values()));
      this.speed = this.registerSetting(new NumberSetting("Speed", "The speed for the rainbow color cycling", 0.1F, 50.0F, 100.0F, this::isSpeedVisible));
      this.saturation = this.registerSetting(new NumberSetting("Saturation", "The saturation of rainbow colors", 0, 35, 100, this::isSaturationVisible));
      this.brightness = this.registerSetting(new NumberSetting("Brightness", "The brightness of rainbow colors", 0, 100, 100, this::isBrightnessVisible));
      this.difference = this.registerSetting(new NumberSetting("Difference", "The difference offset for rainbow colors", 0.1F, 10.0F, 40.0F, this::isDifferenceVisible));
      INSTANCE = this;
      this.computeSetting();
   }

   public static HUD createSetting137() {
      return INSTANCE;
   }

   public float createSetting138() {
      return (Float)this.blurRadius.getValue();
   }

   public void isEditorVisible() {
      if (client.player != null && client.world != null) {
         DrawScreenScreen.targetIsTexture = false;
         DrawScreenScreen.prevIsTexture = false;
         DrawScreenScreen.otherIsTexture = false;
         DrawScreenScreen.nextIsTexture = false;
         if (drawBufferScreen == null) {
            drawBufferScreen = new DrawBufferScreen(this);
         }

         DrawBufferScreen drawBufferScreen2 = drawBufferScreen;
         client.setScreen(drawBufferScreen2);
      } else {
         this.disable();
      }
   }

   public double createEvent77() {
      return 14.0 * this.unidentifiedHelper7.getEasedProgress();
   }

   @EventListener
   public void onFill(FillEvent fillEvent) {
      fillEvent.cancel();
      fillEvent.y((float)this.unidentifiedHelper7.getEasedProgress());
   }

   @EventListener
   public void onSetScreen(SetScreenEvent setScreenEvent) {
      if (setScreenEvent.getScreen() == null && this.unidentifiedHelper7.isTimestamp10()) {
         this.unidentifiedHelper7.setReverse(false);
      } else if (setScreenEvent.getScreen() instanceof ChatScreen) {
         this.unidentifiedHelper7.setReverse(true);
      }
   }

   @EventListener
   public void onRenderStatusEffectOverlay(RenderStatusEffectOverlayEvent renderStatusEffectOverlayEvent) {
      if (this.potionHud.getValue() == HUDMoveHideMode.MOVEMENT23) {
         renderStatusEffectOverlayEvent.cancel();
      }
   }

   @EventListener
   public void onRenderHeldItemTooltip(RenderHeldItemTooltipEvent renderHeldItemTooltipEvent) {
      if (this.itemName.getValue() != HUDMoveHideMode.MOVEMENT24) {
         renderHeldItemTooltipEvent.cancel();
      }

      if (this.itemName.getValue() == HUDMoveHideMode.MOVEMENT22) {
         Window window = client.getWindow();
         int event723 = window.getScaledWidth() / 2;
         TextRenderer event724 = client.textRenderer;
         String str = renderHeldItemTooltipEvent.getText().getString();
         int event725 = event723 - event724.getWidth(str) / 2 + (Integer)this.xOffset.getValue();
         int event726 = window.getScaledHeight() - 9 - 59 - (Integer)this.yOffset.getValue();
         if ((Boolean)this.dynamicY.getValue()) {
            if (!client.player.getInventory().armor.isEmpty()) {
               if (client.player.getAbsorptionAmount() > 0.0F) {
                  event726 -= 9;
               }

               event726 -= 9;
            } else if (client.player.getAbsorptionAmount() > 0.0F) {
               event726 -= 9;
            }
         }

         renderHeldItemTooltipEvent.getValue77(event725);
         renderHeldItemTooltipEvent.setValue5(event726);
      }
   }

   public int computeEvent100(double event727) {
      return switch ((OffGradientMode)this.rainbow.getValue()) {
         case OFFGRADIENTMODE -> ColorHelper3.getInstance().createSetting90();
         case GRADIENT -> this.computeSetting39(event727);
         case otherOFFGRADIENTMODE -> this.getSetting42(event727);
         case STATIC -> this.getSetting42(1.0);
         case ASTOLFO -> this.getSetting41(event727);
         case nextOFFGRADIENTMODE -> this.computeSetting40(event727);
      };
   }

   private int computeSetting39(double setting202) {
      double setting203 = (double)System.currentTimeMillis() * ((Float)this.speed.getValue()).floatValue() + setting202 * 500.0;
      Setting setting204 = this.difference;
      setting203 %= 30000.0F / ((Float)setting204.getValue() / 100.0F);
      setting204 = this.difference;
      float setting205 = (float)(setting203 / (30000.0F / ((Float)setting204.getValue() / 16.6667F))) % 2.0F;
      if (setting205 < 0.0F) {
         setting205 += 2.0F;
      }

      return ColorUtils.createColor38(MathHelper.clamp(1.0F - Math.abs(setting205 - 1.0F), 0.0F, 1.0F), ColorHelper3.getInstance().createSetting87(), ColorHelper3.getInstance().createSetting86()).getRGB();
   }

   private int computeSetting40(double setting206) {
      double setting207 = (double)System.currentTimeMillis() * ((Float)this.speed.getValue()).floatValue() + setting206 * 500.0;
      Setting setting208 = this.difference;
      setting207 %= 30000.0F / ((Float)setting208.getValue() / 200.0F);
      setting208 = this.difference;
      float setting209 = (float)(setting207 / (30000.0F / ((Float)setting208.getValue() / 40.0F))) % 1.0F;
      if (setting209 > 0.5) {
         setting209 = 0.5F - (setting209 - 0.5F);
      }

      float setting210 = ((Integer)this.saturation.getValue()).intValue() / 100.0F;
      float setting211 = ((Integer)this.brightness.getValue()).intValue() / 100.0F;
      float setting212 = setting210;
      return Color.HSBtoRGB(setting209, setting212, setting211);
   }

   private int getSetting41(double setting213) {
      double setting214 = (double)System.currentTimeMillis() * ((Float)this.speed.getValue()).floatValue() + setting213 * 500.0;
      Setting setting215 = this.difference;
      setting214 %= 30000.0F / ((Float)setting215.getValue() / 200.0F);
      setting215 = this.difference;
      float setting216 = (float)(setting214 / (30000.0F / ((Float)setting215.getValue() / 40.0F))) % 1.0F;
      if (setting216 > 0.5) {
         setting216 = 0.5F - (setting216 - 0.5F);
      }

      setting216 += 0.5F;
      float setting217 = ((Integer)this.saturation.getValue()).intValue() / 100.0F;
      float setting218 = ((Integer)this.brightness.getValue()).intValue() / 100.0F;
      float setting219 = setting217;
      return Color.HSBtoRGB(setting216, setting219, setting218);
   }

   private int getSetting42(double setting220) {
      double setting221 = (double)System.currentTimeMillis() * ((Float)this.speed.getValue()).floatValue() + setting220 * 500.0;
      Setting setting222 = this.difference;
      setting221 %= 30000.0F / ((Float)setting222.getValue() / 100.0F);
      setting222 = this.difference;
      float setting223 = (float)(setting221 / (30000.0F / ((Float)setting222.getValue() / 20.0F)));
      float setting224 = ((Integer)this.saturation.getValue()).intValue() / 100.0F;
      float setting225 = ((Integer)this.brightness.getValue()).intValue() / 100.0F;
      float setting226 = setting224;
      return Color.HSBtoRGB(setting223, setting226, setting225);
   }

   private Boolean isDifferenceVisible() {
      boolean isSetting110;
      if (this.rainbow.getValue() != OffGradientMode.OFFGRADIENTMODE) {
         isSetting110 = true;
      } else {
         isSetting110 = false;
      }

      return isSetting110;
   }

   private Boolean isBrightnessVisible() {
      boolean isFlag103;
      if (this.rainbow.getValue() != OffGradientMode.OFFGRADIENTMODE && this.rainbow.getValue() != OffGradientMode.GRADIENT) {
         isFlag103 = true;
      } else {
         isFlag103 = false;
      }

      return isFlag103;
   }

   private Boolean isSaturationVisible() {
      boolean otherIsSpeed;
      if (this.rainbow.getValue() != OffGradientMode.OFFGRADIENTMODE && this.rainbow.getValue() != OffGradientMode.GRADIENT) {
         otherIsSpeed = true;
      } else {
         otherIsSpeed = false;
      }

      return otherIsSpeed;
   }

   private Boolean isSpeedVisible() {
      boolean nextIsSpeed;
      if (this.rainbow.getValue() != OffGradientMode.OFFGRADIENTMODE) {
         nextIsSpeed = true;
      } else {
         nextIsSpeed = false;
      }

      return nextIsSpeed;
   }

   private Boolean isYOffsetVisible() {
      boolean tempIsMovement;
      if (this.itemName.getValue() == HUDMoveHideMode.MOVEMENT22) {
         tempIsMovement = true;
      } else {
         tempIsMovement = false;
      }

      return tempIsMovement;
   }

   private Boolean isXOffsetVisible() {
      boolean newIsMovement;
      if (this.itemName.getValue() == HUDMoveHideMode.MOVEMENT22) {
         newIsMovement = true;
      } else {
         newIsMovement = false;
      }

      return newIsMovement;
   }

   private Boolean isDynamicYVisible() {
      boolean oldIsMovement;
      if (this.itemName.getValue() == HUDMoveHideMode.MOVEMENT22) {
         oldIsMovement = true;
      } else {
         oldIsMovement = false;
      }

      return oldIsMovement;
   }

   private static MatchException createSetting2() {
      return new MatchException(null, null);
   }

   private static EasingAnimation createSetting58(Easing easing) {
      return new EasingAnimation(false, '\u0000', 200.0F, 496665058, '楚', easing);
   }

   private static BooleanSetting5 createSetting101(String str, String setting227, Runnable runnable) {
      return new BooleanSetting5(str, setting227, runnable);
   }
}
