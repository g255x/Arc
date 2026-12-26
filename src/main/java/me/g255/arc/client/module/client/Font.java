package me.g255.arc.client.module.client;

import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.UnknownEvent3;
import me.g255.arc.client.model.render.DisableNormalMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.FontLoader;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Font extends ClientModule {
   private static Font INSTANCE;
   Setting shadow = this.registerSetting(new EnumSetting("Shadow", "Shadow mode", DisableNormalMode.NORMAL, DisableNormalMode.values()));
   Setting antiAlias = this.registerSetting(new BooleanSetting("AntiAlias", "Applies antialiasing to font", true));
   Setting fractionalMetrics = this.registerSetting(new BooleanSetting("FractionalMetrics", "Applies fractional metrics to font", false));
   Setting size = this.registerSetting(new NumberSetting("Size", "The font size", 5, 9, 12));
   Setting vanillaShadow = this.registerSetting(new NumberSetting("VanillaShadow", "The vanilla shadow offset", 0.1F, 1.0F, 1.5F));
   Setting shadowOffset = this.registerSetting(new NumberSetting("ShadowOffset", "The font shadow offset", 0.1F, 0.8F, 1.5F));
   Setting shadowBrightness = this.registerSetting(new NumberSetting("ShadowBrightness", "The font shadow brightness", 0.0F, 0.25F, 0.7F));
   public static boolean isModule19;

   public Font() {
      super("Font", "Changes the client text to custom font rendering", ModuleCategory.CLIENT);
      INSTANCE = this;
      this.computeSetting();
      this.setHidden(true);
   }

   public static Font createSetting116() {
      return INSTANCE;
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT && FontLoader.glyph4 != ((Integer)this.size.getValue()).intValue()) {
         FontLoader.createGlyph6(((Integer)this.size.getValue()).intValue());
      }
   }

   @EventListener
   public void computeSetting30(UnknownEvent3 unknownEvent3) {
      if (!FontLoader.isGlyph()) {
         return;
      }

      if (unknownEvent3.getEventPhase() == EventPhase.otherEVENT && (unknownEvent3.getSetting() == this.antiAlias || unknownEvent3.getSetting() == this.fractionalMetrics)) {
         FontLoader.createGlyph5();
      }
   }

   public boolean isSetting44() {
      return (Boolean)this.antiAlias.getValue();
   }

   public boolean isSetting45() {
      return (Boolean)this.fractionalMetrics.getValue();
   }

   public float getOffset() {
      return (Float)this.vanillaShadow.getValue();
   }

   public float getOffset2() {
      return (Float)this.shadowOffset.getValue();
   }

   public float getOffset3() {
      return (Float)this.shadowBrightness.getValue();
   }

   public DisableNormalMode getOffset4() {
      return (DisableNormalMode)this.shadow.getValue();
   }
}
