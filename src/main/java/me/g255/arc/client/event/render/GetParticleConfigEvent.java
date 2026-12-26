package me.g255.arc.client.event.render;

import net.minecraft.world.biome.BiomeParticleConfig;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class GetParticleConfigEvent extends Event {
   private BiomeParticleConfig biomeParticleConfig;
   public static boolean isEvent109;

   public BiomeParticleConfig getBiomeParticleConfig() {
      return this.biomeParticleConfig;
   }

   public void setBiomeParticleConfig(BiomeParticleConfig biomeParticleConfig2) {
      this.biomeParticleConfig = biomeParticleConfig2;
   }
}
