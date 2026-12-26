package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.function.Supplier;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.OnGameJoinEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.UnknownEvent3;
import me.g255.arc.client.event.UpdateEvent2;
import me.g255.arc.client.event.UpdateEvent3;
import me.g255.arc.client.model.render.FullbrightLightGammaMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Fullbright extends ClientModule {
   Setting mode = this.registerSetting(new EnumSetting("Mode", "Mode for world brightness", FullbrightLightGammaMode.GAMMA, FullbrightLightGammaMode.values()));
   Setting lightColor = this.registerSetting(createColorSetting("LightColor", "The color of the light", Color.WHITE, this::isLightColorVisible));
   public static boolean isModule77;

   public Fullbright() {
      super("Fullbright", "Brightens the world", ModuleCategory.RENDER);
   }

   @Override
   public void onDisable() {
      if (client.player != null && client.world != null && this.mode.getValue() == FullbrightLightGammaMode.POTION) {
         ClientPlayerEntity setting737 = client.player;
         StatusEffectInstance statusEffectInstance = createSetting55(StatusEffects.NIGHT_VISION);
         setting737.addStatusEffect(statusEffectInstance);
      }
   }

   @Override
   public void enable() {
      if (client.player != null && client.world != null && this.mode.getValue() == FullbrightLightGammaMode.POTION) {
         RegistryEntry registryEntry = StatusEffects.NIGHT_VISION;
         client.player.removeStatusEffect(registryEntry);
      }
   }

   @EventListener
   public void onOnGameJoin(OnGameJoinEvent onGameJoinEvent) {
      this.enable();
      this.onDisable();
   }

   @EventListener
   public void onUpdateEvent3(UpdateEvent3 updateEvent3) {
      if (this.mode.getValue() == FullbrightLightGammaMode.GAMMA) {
         updateEvent3.cancel();
         updateEvent3.getEvent38();
      }
   }

   @EventListener
   public void onUpdateEvent2(UpdateEvent2 updateEvent2) {
      if (this.mode.getValue() == FullbrightLightGammaMode.LIGHT) {
         updateEvent2.cancel();
         Color color = (Color)this.lightColor.getValue();
         updateEvent2.setColor(new Color(color.getBlue(), color.getGreen(), color.getRed()));
      }
   }

   @EventListener
   public void setSetting5(UnknownEvent3 unknownEvent3) {
      if (client.player != null
         && this.mode == unknownEvent3.getSetting()
         && unknownEvent3.getEventPhase() == EventPhase.otherEVENT
         && this.mode.getValue() != FullbrightLightGammaMode.POTION) {
         RegistryEntry registryEntry = StatusEffects.NIGHT_VISION;
         client.player.removeStatusEffect(registryEntry);
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (this.mode.getValue() == FullbrightLightGammaMode.POTION) {
         RegistryEntry registryEntry = StatusEffects.NIGHT_VISION;
         if (!client.player.hasStatusEffect(registryEntry)) {
            ClientPlayerEntity event1438 = client.player;
            StatusEffectInstance statusEffectInstance = createSetting55(StatusEffects.NIGHT_VISION);
            event1438.addStatusEffect(statusEffectInstance);
         }
      }
   }

   private Boolean isLightColorVisible() {
      boolean isSetting225;
      if (this.mode.getValue() == FullbrightLightGammaMode.LIGHT) {
         isSetting225 = true;
      } else {
         isSetting225 = false;
      }

      return isSetting225;
   }

   private static ColorSetting createColorSetting(String str, String setting738, Color color, Supplier supplier) {
      return new ColorSetting(str, setting738, color, false, false, supplier);
   }

   private static StatusEffectInstance createSetting55(RegistryEntry registryEntry) {
      return new StatusEffectInstance(registryEntry, -1, 0);
   }
}
