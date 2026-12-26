package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.function.Supplier;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.world.biome.BiomeParticleConfig;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.render.ApplyFogEvent;
import me.g255.arc.client.event.render.GetCloudsColorEvent;
import me.g255.arc.client.event.render.GetFogColorOverrideEvent;
import me.g255.arc.client.event.render.GetParticleConfigEvent;
import me.g255.arc.client.event.render.GetSkyColorEvent;
import me.g255.arc.client.model.render.SkyboxOption;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Skybox extends ClientModule {
   Setting weather = this.registerSetting(new EnumSetting("Weather", "The world weather", SkyboxOption.SKYBOXOPTION, SkyboxOption.values()));
   Setting worldTime = this.registerSetting(new BooleanSetting("WorldTime", "Custom the world time", false));
   Setting time = this.registerSetting(new NumberSetting("Time", "The world time of day", 0, 6000, 24000, this.worldTime::getValue));
   Setting module129 = this.registerSetting(new BooleanSetting("Sky", "Changes the world skybox color", true));
   Setting skyColor = this.registerSetting(createColorSetting("SkyColor", "The color for the world skybox", createSetting126(), false, this::isSkyColorVisible));
   Setting cloud = this.registerSetting(new BooleanSetting("Cloud", "Changes the world cloud color", false));
   Setting cloudColor = this.registerSetting(createColorSetting("CloudColor", "The color for the world clouds", createSetting126(), false, this::isCloudColorVisible));
   Setting module128 = this.registerSetting(new BooleanSetting("Fog", "Changes the world fog color", false));
   Setting fogStart = this.registerSetting(new NumberSetting("FogStart", "The fog start distance", 0.0F, 0.0F, 256.0F, this::isFogStartVisible));
   Setting fogEnd = this.registerSetting(new NumberSetting("FogEnd", "The fog start distance", 10.0F, 64.0F, 256.0F, this::isFogEndVisible));
   Setting fogColor = this.registerSetting(createColorSetting("FogColor", "The color for the world fog", createSetting126(), true, this::isFogColorVisible));
   private SkyboxOption skyboxOption;
   public static boolean isSetting89;

   public Skybox() {
      super("Skybox", "Changes the rendering of the world skybox", ModuleCategory.RENDER);
   }

   @Override
   public void onDisable() {
      if (client.world != null) {
         if (client.world.isThundering()) {
            this.skyboxOption = SkyboxOption.nextSKYBOXOPTION;
         } else if (client.world.isRaining()) {
            this.skyboxOption = SkyboxOption.otherSKYBOXOPTION;
         } else {
            this.skyboxOption = SkyboxOption.SKYBOXOPTION;
         }

         this.setEvent16((SkyboxOption)this.weather.getValue());
      }
   }

   @Override
   public void enable() {
      if (client.world != null && this.skyboxOption != null) {
         this.setEvent16(this.skyboxOption);
      }
   }

   @EventListener
   public void onGetParticleConfig(GetParticleConfigEvent getParticleConfigEvent) {
      if (this.weather.getValue() == SkyboxOption.targetSKYBOXOPTION) {
         getParticleConfigEvent.cancel();
         getParticleConfigEvent.setBiomeParticleConfig(createSetting53(ParticleTypes.WHITE_ASH));
      }
   }

   private void setEvent16(SkyboxOption skyboxOption2) {
      switch ((SkyboxOption)skyboxOption2) {
         case SKYBOXOPTION:
         case targetSKYBOXOPTION:
            client.world.getLevelProperties().setRaining(false);
            client.world.setRainGradient(0.0F);
            client.world.setThunderGradient(0.0F);
            break;
         case otherSKYBOXOPTION:
            client.world.getLevelProperties().setRaining(true);
            client.world.setRainGradient(1.0F);
            client.world.setThunderGradient(0.0F);
            break;
         case nextSKYBOXOPTION:
            client.world.getLevelProperties().setRaining(true);
            client.world.setRainGradient(2.0F);
            client.world.setThunderGradient(1.0F);
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.otherEVENT) {
         this.setEvent16((SkyboxOption)this.weather.getValue());
         if ((Boolean)this.worldTime.getValue()) {
            ClientWorld event1535 = client.world;
            long event1536 = ((Integer)this.time.getValue()).intValue();
            event1535.setTimeOfDay(event1536);
         }
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (channelRead0Event.getPacket() instanceof WorldTimeUpdateS2CPacket && (Boolean)this.worldTime.getValue()) {
         channelRead0Event.cancel();
      }

      Packet event1537 = channelRead0Event.getPacket();
      if (event1537 instanceof GameStateChangeS2CPacket && this.weather.getValue() != SkyboxOption.prevSKYBOXOPTION) {
         if (((GameStateChangeS2CPacket)event1537).getReason() == GameStateChangeS2CPacket.RAIN_STARTED
            || ((GameStateChangeS2CPacket)event1537).getReason() == GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED) {
            this.skyboxOption = SkyboxOption.otherSKYBOXOPTION;
            channelRead0Event.cancel();
         } else if (((GameStateChangeS2CPacket)event1537).getReason() == GameStateChangeS2CPacket.RAIN_STOPPED) {
            this.skyboxOption = SkyboxOption.SKYBOXOPTION;
            channelRead0Event.cancel();
         } else if (((GameStateChangeS2CPacket)event1537).getReason() == GameStateChangeS2CPacket.THUNDER_GRADIENT_CHANGED) {
            this.skyboxOption = SkyboxOption.nextSKYBOXOPTION;
            channelRead0Event.cancel();
         }
      }
   }

   @EventListener
   public void onGetSkyColor(GetSkyColorEvent getSkyColorEvent) {
      if ((Boolean)this.module129.getValue()) {
         getSkyColorEvent.cancel();
         getSkyColorEvent.setColor((Color)this.skyColor.getValue());
      }
   }

   @EventListener
   public void onGetCloudsColor(GetCloudsColorEvent getCloudsColorEvent) {
      if ((Boolean)this.cloud.getValue()) {
         getCloudsColorEvent.cancel();
         getCloudsColorEvent.setColor((Color)this.cloudColor.getValue());
      }
   }

   @EventListener
   public void onGetFogColorOverride(GetFogColorOverrideEvent getFogColorOverrideEvent) {
      if ((Boolean)this.module128.getValue()) {
         getFogColorOverrideEvent.cancel();
         getFogColorOverrideEvent.setColor((Color)this.fogColor.getValue());
      }
   }

   @EventListener
   public void onApplyFog(ApplyFogEvent applyFogEvent) {
      if ((Boolean)this.module128.getValue()) {
         applyFogEvent.cancel();
         applyFogEvent.getValue42((Float)this.fogStart.getValue());
         applyFogEvent.getValue43((Float)this.fogEnd.getValue());
      }
   }

   private Boolean isFogColorVisible() {
      return (Boolean)this.module128.getValue();
   }

   private Boolean isFogEndVisible() {
      return (Boolean)this.module128.getValue();
   }

   private Boolean isFogStartVisible() {
      return (Boolean)this.module128.getValue();
   }

   private Boolean isCloudColorVisible() {
      return (Boolean)this.cloud.getValue();
   }

   private Boolean isSkyColorVisible() {
      return (Boolean)this.module129.getValue();
   }

   private static ColorSetting createColorSetting(String str, String setting786, Color color, boolean isSetting229, Supplier supplier) {
      return new ColorSetting(str, setting786, color, isSetting229, true, supplier);
   }

   private static BiomeParticleConfig createSetting53(ParticleEffect particleEffect) {
      return new BiomeParticleConfig(particleEffect, 0.118093334F);
   }

   private static Color createSetting126() {
      return new Color(255, 0, 0);
   }
}
