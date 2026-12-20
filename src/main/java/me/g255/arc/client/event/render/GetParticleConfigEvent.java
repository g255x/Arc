package me.g255.arc.client.event.render;

import net.minecraft.world.biome.BiomeParticleConfig;
import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public class GetParticleConfigEvent extends Event {
   private BiomeParticleConfig biomeParticleConfig;
   public static boolean fa;

   public BiomeParticleConfig getBiomeParticleConfig() {
      return this.biomeParticleConfig;
   }

   public void setBiomeParticleConfig(BiomeParticleConfig biomeParticleConfig2) {
      this.biomeParticleConfig = biomeParticleConfig2;
   }
}
