package me.g255.arc.client.module.client;

import java.awt.Color;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.gui.DrawScreenScreen;
import me.g255.arc.client.model.FrameStyle;
import me.g255.arc.client.model.render.AstolfoMioMode;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.model.render.OffGradientMode;
import me.g255.arc.client.model.render.FadeButtonMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.UIHelper;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class UI extends ClientModule {
   public static int module23;
   public static float module24;
   public static DrawScreenScreen drawScreenScreen;
   public static UI INSTANCE;
   private EasingAnimation unidentifiedHelper7 = createSetting98(Easing.BACK_OUT);
   Setting style = this.registerSetting(new EnumSetting("Style", "Theme", AstolfoMioMode.Astolfo, AstolfoMioMode.values()));
   Setting module25 = this.registerSetting(new BooleanSetting("Blur", "Adds a blur background to the panels", false));
   Setting scale = this.registerSetting(new NumberSetting("Scale", "UI Scale", 0.5F, 1.0F, 2.0F));
   Setting buttonHeight = this.registerSetting(new NumberSetting("ButtonHeight", "The button height", 0, 4, 6));
   Setting scrollSpeed = this.registerSetting(new NumberSetting("ScrollSpeed", "The speed of GUI scrolling", 5, 30, 100));
   Setting sounds = this.registerSetting(new BooleanSetting("Sounds", "Click sounds", true));
   Setting descriptions = this.registerSetting(new BooleanSetting("Descriptions", "Shows feature descriptions", true));
   Setting module28 = this.registerSetting(new BooleanSetting("Tips", "Shows tips", true));
   Setting lowerCase = this.registerSetting(new BooleanSetting("LowerCase", "All text to lowercase", false));
   Setting module26 = this.registerSetting(new BooleanSetting("Gear", "Draw the gear", false));
   Setting grayText = this.registerSetting(new BooleanSetting("GrayText", "Gray text for disabled module", false));
   Setting lightTheme = this.registerSetting(new BooleanSetting("LightTheme", "Black text", false, UI::isLightThemeVisible));
   public Setting backGround = this.registerSetting(createColorSetting("BackGround", "The background color", new Color(37, 37, 37), this::isBackGroundVisible));
   public Setting frame = this.registerSetting(createColorSetting("Frame", "The frame color", new Color(26, 26, 26), this::isFrameVisible));
   public Setting outline = this.registerSetting(new BooleanSetting("Outline", "Draw frame outline", false, this::isOutlineVisible));
   public Setting module27 = this.registerSetting(new BooleanSetting("Icon", "Draw module category icon", false, this::isIconVisible));
   public Setting interval = this.registerSetting(new BooleanSetting("Interval", "Add interval", false, this::isIntervalVisible));
   public Setting moduleButton = this.registerSetting(new BooleanSetting("ModuleButton", "Draw module button", true, this::isModuleButtonVisible));
   public Setting fadeButton = this.registerSetting(new EnumSetting("FadeButton", "Gradient", FadeButtonMode.UNIDENTIFIEDOPTION3, FadeButtonMode.values(), this::isFadeButtonVisible));
   public Setting frameStyle = this.registerSetting(new EnumSetting("FrameStyle", "Style", FrameStyle.otherUNIDENTIFIEDOPTION4, FrameStyle.values(), this::isFrameStyleVisible));
   Setting tintStart = this.registerSetting(createColorSetting("TintStart", "Tint 1", createSetting128(50), false));
   Setting tintMid = this.registerSetting(createColorSetting("TintMid", "Tint 2", createSetting128(100), false));
   Setting tintEnd = this.registerSetting(createColorSetting("TintEnd", "Tint 3", createSetting128(255), true));
   Setting rainbow = this.registerSetting(new EnumSetting("Rainbow", "The rendering mode for rainbow", OffGradientMode.OFFGRADIENTMODE, OffGradientMode.values()));
   Setting speed = this.registerSetting(new NumberSetting("Speed", "The speed for the rainbow color cycling", 0.1F, 50.0F, 100.0F, this::isSpeedVisible));
   Setting saturation = this.registerSetting(new NumberSetting("Saturation", "The saturation of rainbow colors", 0, 35, 100, this::isSaturationVisible));
   Setting brightness = this.registerSetting(new NumberSetting("Brightness", "The brightness of rainbow colors", 0, 100, 100, this::isBrightnessVisible));
   Setting difference = this.registerSetting(new NumberSetting("Difference", "The difference offset for rainbow colors", 0.1F, 5.0F, 40.0F, this::isDifferenceVisible));
   public static final Color setting28 = new Color(37, 37, 37);
   public static final Color setting29 = new Color(26, 26, 26);

   public UI() {
      super("UI", "Opens the clickgui screen", ModuleCategory.CLIENT, 344);
      INSTANCE = this;
   }

   public static UI createSetting81() {
      return INSTANCE;
   }

   @Override
   public void onDisable() {
      if (client.player != null && client.world != null) {
         DrawScreenScreen.targetColor = (Float)this.scale.getValue();
         module23 = (Integer)this.buttonHeight.getValue() + 1;
         module24 = 1.5F + ((Integer)this.buttonHeight.getValue()).intValue() / 2.0F;
         this.unidentifiedHelper7 = new EasingAnimation(false, '\u0000', 300.0F, 496665058, '楚', Easing.BACK_OUT);
         this.unidentifiedHelper7.setReverse(true);
         this.unidentifiedHelper7.setTimestamp3();
         DrawScreenScreen.targetIsTexture = false;
         DrawScreenScreen.prevIsTexture = false;
         DrawScreenScreen.otherIsTexture = false;
         DrawScreenScreen.nextIsTexture = false;
         if (drawScreenScreen == null) {
            drawScreenScreen = new DrawScreenScreen(this);
            Bootstrap.clientPaths.getThread();
         }

         DrawScreenScreen drawScreenScreen2 = drawScreenScreen;
         client.setScreen(drawScreenScreen2);
      } else {
         this.disable();
      }
   }

   @EventListener
   public void setEvent18(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (!(client.currentScreen instanceof DrawScreenScreen)) {
         this.disable();
      }
   }

   @Override
   public void enable() {
      if (client.player != null && client.world != null) {
         if (drawScreenScreen != null) {
            Bootstrap.clientPaths.findConfig();
         }

         MinecraftClient color102 = client;
         Runnable runnable = UI::getWidget18;
         color102.execute(runnable);
      }
   }

   public static Color getColor18() {
      return (Color)INSTANCE.tintStart.getValue();
   }

   public static Color getColor19() {
      return (Color)INSTANCE.tintMid.getValue();
   }

   public static Color computeColor24() {
      return (Color)INSTANCE.tintEnd.getValue();
   }

   public static Color computeColor25() {
      return getWidget17().createColor2();
   }

   public int computeColor26(int color103) {
      return ColorHelper3.getInstance().createSetting89((int)(color103 * this.getMouse2())).getRGB();
   }

   public int computeColor27(float color104) {
      return ColorHelper3.getInstance().createSetting89((int)(100.0F * color104 * this.getMouse2())).getRGB();
   }

   public int computeColor28(int color105, float color106) {
      return ColorHelper3.getInstance().createSetting89((int)(color105 * color106 * this.getMouse2())).getRGB();
   }

   public int computeColor29() {
      return module23;
   }

   public float computeColor30() {
      return module24;
   }

   public int getValue70(int value90) {
      float index78 = this.getMouse2();
      if (index78 == 1.0F) {
         return value90;
      }

      float color107 = value90 >> 24 & 0xFF;
      index78 = Math.clamp(index78, 0.0F, 1.0F);
      return Math.max(0, (int)(color107 * index78)) << 24 | value90 & 16777215;
   }

   public int getColor20(double color108) {
      switch (UIHelper.targetIndex[((OffGradientMode)this.rainbow.getValue()).ordinal()]) {
         case 1:
            return ColorHelper3.getInstance().createSetting90();
         case 2:
            return this.getSetting35(1.0);
         case 3:
            return this.getSetting35(color108);
         case 4:
            return this.createSetting82(color108);
         case 5:
            return this.getSetting33(color108);
         case 6:
            return this.computeSetting29(color108);
         default:
            throw new MatchException(null, null);
      }
   }

   private int createSetting82(double setting231) {
      double setting232 = (double)System.currentTimeMillis() * ((Float)this.speed.getValue()).floatValue() + setting231 * 500.0;
      Setting setting233 = this.difference;
      setting232 %= 30000.0F / ((Float)setting233.getValue() / 100.0F);
      setting233 = this.difference;
      float setting234 = (float)(setting232 / (30000.0F / ((Float)setting233.getValue() / 16.6667F))) % 2.0F;
      if (setting234 < 0.0F) {
         setting234 += 2.0F;
      }

      return ColorUtils.createColor38(MathHelper.clamp(1.0F - Math.abs(setting234 - 1.0F), 0.0F, 1.0F), ColorHelper3.getInstance().createSetting87(), ColorHelper3.getInstance().createSetting86()).getRGB();
   }

   private int computeSetting29(double setting235) {
      double setting236 = (double)System.currentTimeMillis() * ((Float)this.speed.getValue()).floatValue() + setting235 * 500.0;
      Setting setting237 = this.difference;
      setting236 %= 30000.0F / ((Float)setting237.getValue() / 200.0F);
      setting237 = this.difference;
      float setting238 = (float)(setting236 / (30000.0F / ((Float)setting237.getValue() / 40.0F))) % 1.0F;
      if (setting238 > 0.5) {
         setting238 = 0.5F - (setting238 - 0.5F);
      }

      float setting239 = ((Integer)this.saturation.getValue()).intValue() / 100.0F;
      float setting240 = ((Integer)this.brightness.getValue()).intValue() / 100.0F;
      float setting241 = setting239;
      return Color.HSBtoRGB(setting238, setting241, setting240);
   }

   private int getSetting33(double setting242) {
      double setting243 = (double)System.currentTimeMillis() * ((Float)this.speed.getValue()).floatValue() + setting242 * 500.0;
      Setting setting244 = this.difference;
      setting243 %= 30000.0F / ((Float)setting244.getValue() / 200.0F);
      setting244 = this.difference;
      float setting245 = (float)(setting243 / (30000.0F / ((Float)setting244.getValue() / 40.0F))) % 1.0F;
      if (setting245 > 0.5) {
         setting245 = 0.5F - (setting245 - 0.5F);
      }

      setting245 += 0.5F;
      float setting246 = ((Integer)this.saturation.getValue()).intValue() / 100.0F;
      float setting247 = ((Integer)this.brightness.getValue()).intValue() / 100.0F;
      float setting248 = setting246;
      return Color.HSBtoRGB(setting245, setting248, setting247);
   }

   private int getSetting35(double setting249) {
      double setting250 = (double)System.currentTimeMillis() * ((Float)this.speed.getValue()).floatValue() + setting249 * 500.0;
      Setting setting251 = this.difference;
      setting250 %= 30000.0F / ((Float)setting251.getValue() / 100.0F);
      setting251 = this.difference;
      float setting252 = (float)(setting250 / (30000.0F / ((Float)setting251.getValue() / 20.0F)));
      float setting253 = ((Integer)this.saturation.getValue()).intValue() / 100.0F;
      float setting254 = ((Integer)this.brightness.getValue()).intValue() / 100.0F;
      float setting255 = setting253;
      return Color.HSBtoRGB(setting252, setting255, setting254);
   }

   public boolean isSetting39() {
      return (Boolean)this.module25.getValue();
   }

   public boolean isColor19() {
      return (Boolean)this.sounds.getValue();
   }

   public boolean isFlag39() {
      return (Boolean)this.lowerCase.getValue();
   }

   public boolean isFlag40() {
      return (Boolean)this.grayText.getValue();
   }

   public static boolean isFlag41() {
      boolean isFlag104;
      if (getWidget17() == AstolfoMioMode.Custom && (Boolean)INSTANCE.lightTheme.getValue()) {
         isFlag104 = true;
      } else {
         isFlag104 = false;
      }

      return isFlag104;
   }

   public boolean isFlag42() {
      return (Boolean)this.module26.getValue();
   }

   public boolean isFlag43() {
      return (Boolean)this.module28.getValue();
   }

   public boolean isFlag44() {
      return (Boolean)this.descriptions.getValue();
   }

   public float getMouse2() {
      return (float)this.unidentifiedHelper7.getEasedProgress();
   }

   public float getMouse3() {
      return (float)this.unidentifiedHelper7.getEasedProgress();
   }

   public int getWidget16() {
      return (Integer)this.scrollSpeed.getValue();
   }

   public static AstolfoMioMode getWidget17() {
      return (AstolfoMioMode)INSTANCE.style.getValue();
   }

   private static void getWidget18() {
      if (client.currentScreen instanceof DrawScreenScreen) {
         client.player.closeScreen();
      }
   }

   private Boolean isDifferenceVisible() {
      boolean lastIsWidget;
      if (this.rainbow.getValue() != OffGradientMode.OFFGRADIENTMODE) {
         lastIsWidget = true;
      } else {
         lastIsWidget = false;
      }

      return lastIsWidget;
   }

   private Boolean isBrightnessVisible() {
      boolean isFlag105;
      if (this.rainbow.getValue() != OffGradientMode.OFFGRADIENTMODE && this.rainbow.getValue() != OffGradientMode.GRADIENT) {
         isFlag105 = true;
      } else {
         isFlag105 = false;
      }

      return isFlag105;
   }

   private Boolean isSaturationVisible() {
      boolean targetIsSpeed;
      if (this.rainbow.getValue() != OffGradientMode.OFFGRADIENTMODE && this.rainbow.getValue() != OffGradientMode.GRADIENT) {
         targetIsSpeed = true;
      } else {
         targetIsSpeed = false;
      }

      return targetIsSpeed;
   }

   private Boolean isSpeedVisible() {
      boolean prevIsSpeed;
      if (this.rainbow.getValue() != OffGradientMode.OFFGRADIENTMODE) {
         prevIsSpeed = true;
      } else {
         prevIsSpeed = false;
      }

      return prevIsSpeed;
   }

   private Boolean isFrameStyleVisible() {
      boolean isFlag106;
      if (this.style.getValue() == AstolfoMioMode.Custom) {
         isFlag106 = true;
      } else {
         isFlag106 = false;
      }

      return isFlag106;
   }

   private Boolean isFadeButtonVisible() {
      boolean isFlag107;
      if (this.style.getValue() == AstolfoMioMode.Custom && (Boolean)this.moduleButton.getValue()) {
         isFlag107 = true;
      } else {
         isFlag107 = false;
      }

      return isFlag107;
   }

   private Boolean isModuleButtonVisible() {
      boolean isDelay;
      if (this.style.getValue() == AstolfoMioMode.Custom) {
         isDelay = true;
      } else {
         isDelay = false;
      }

      return isDelay;
   }

   private Boolean isIntervalVisible() {
      boolean otherIsDelay;
      if (this.style.getValue() == AstolfoMioMode.Custom) {
         otherIsDelay = true;
      } else {
         otherIsDelay = false;
      }

      return otherIsDelay;
   }

   private Boolean isIconVisible() {
      boolean isFlag108;
      if (this.style.getValue() == AstolfoMioMode.Custom) {
         isFlag108 = true;
      } else {
         isFlag108 = false;
      }

      return isFlag108;
   }

   private Boolean isOutlineVisible() {
      boolean isFlag109;
      if (this.style.getValue() == AstolfoMioMode.Custom) {
         isFlag109 = true;
      } else {
         isFlag109 = false;
      }

      return isFlag109;
   }

   private Boolean isFrameVisible() {
      boolean isFlag110;
      if (this.style.getValue() == AstolfoMioMode.Custom) {
         isFlag110 = true;
      } else {
         isFlag110 = false;
      }

      return isFlag110;
   }

   private Boolean isBackGroundVisible() {
      boolean isFlag111;
      if (this.style.getValue() == AstolfoMioMode.Custom) {
         isFlag111 = true;
      } else {
         isFlag111 = false;
      }

      return isFlag111;
   }

   private static Boolean isLightThemeVisible() {
      return false;
   }

   private static MatchException createSetting127() {
      return new MatchException(null, null);
   }

   private static ColorSetting createColorSetting(String str, String setting256, Color color, Supplier supplier) {
      return new ColorSetting(str, setting256, color, true, false, supplier);
   }

   private static EasingAnimation createSetting98(Easing easing) {
      return new EasingAnimation(false, '\u0000', 300.0F, 496665058, '楚', easing);
   }

   private static ColorSetting createColorSetting(String str, String setting257, Color color, boolean isSetting111) {
      return new ColorSetting(str, setting257, color, true, isSetting111);
   }

   private static Color createSetting128(int setting258) {
      return new Color(0, 0, 0, setting258);
   }
}
