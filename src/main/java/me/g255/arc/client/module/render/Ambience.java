package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.function.Supplier;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.UnknownEvent3;
import me.g255.arc.client.event.render.GetDefaultColorEvent;
import me.g255.arc.client.event.render.GetGrassColorAtEvent;
import me.g255.arc.client.event.render.GetWaterColorEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Ambience extends ClientModule {
   private static Ambience INSTANCE;
   Setting grass = this.registerSetting(new BooleanSetting("Grass", "Colors the grass", false));
   Setting grassColor = this.registerSetting(createColorSetting("GrassColor", "The color of the grass", Color.RED, this::isGrassColorVisible));
   Setting foliage = this.registerSetting(new BooleanSetting("Foliage", "Colors the foliage", false));
   Setting foliageColor = this.registerSetting(createColorSetting("FoliageColor", "The color of the foliage", Color.RED, this::isFoliageColorVisible));
   Setting water = this.registerSetting(new BooleanSetting("Water", "Colors the water", false));
   Setting waterColor = this.registerSetting(createColorSetting("WaterColor", "The color of the water", Color.RED, this::isWaterColorVisible));

   public Ambience() {
      super("Ambience", "Changes rendering of world", ModuleCategory.RENDER);
      INSTANCE = this;
   }

   public static Ambience createSetting46() {
      return INSTANCE;
   }

   @Override
   public void onDisable() {
      if (client.world != null) {
         client.worldRenderer.reload();
      }
   }

   @Override
   public void enable() {
      if (client.world != null) {
         client.worldRenderer.reload();
      }
   }

   @EventListener
   public void computeSetting16(UnknownEvent3 unknownEvent3) {
      if (client.world != null && unknownEvent3.getSetting().getConfigContainer() == this && unknownEvent3.getEventPhase() == EventPhase.otherEVENT) {
         client.worldRenderer.reload();
      }
   }

   @EventListener
   public void onGetGrassColorAt(GetGrassColorAtEvent getGrassColorAtEvent) {
      if ((Boolean)this.grass.getValue()) {
         getGrassColorAtEvent.cancel();
         getGrassColorAtEvent.computeEvent28((Color)this.grassColor.getValue());
      }
   }

   @EventListener
   public void onGetDefaultColor(GetDefaultColorEvent getDefaultColorEvent) {
      if ((Boolean)this.foliage.getValue()) {
         getDefaultColorEvent.cancel();
         getDefaultColorEvent.computeEvent28((Color)this.foliageColor.getValue());
      }
   }

   @EventListener
   public void onGetWaterColor(GetWaterColorEvent getWaterColorEvent) {
      if ((Boolean)this.water.getValue()) {
         getWaterColorEvent.cancel();
         getWaterColorEvent.computeEvent28((Color)this.waterColor.getValue());
      }
   }

   private Boolean isWaterColorVisible() {
      return (Boolean)this.water.getValue();
   }

   private Boolean isFoliageColorVisible() {
      return (Boolean)this.foliage.getValue();
   }

   private Boolean isGrassColorVisible() {
      return (Boolean)this.grass.getValue();
   }

   private static ColorSetting createColorSetting(String str, String setting733, Color color, Supplier supplier) {
      return new ColorSetting(str, setting733, color, false, true, supplier);
   }
}
