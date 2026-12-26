package me.g255.arc.client.event;

import net.minecraft.particle.ParticleEffect;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class TickEvent22 extends Event {
   private final ParticleEffect particleEffect;
   private int event9;
   private int event10;

   public TickEvent22(ParticleEffect particleEffect2, int event269, int event270) {
      this.particleEffect = particleEffect2;
      this.event9 = event269;
      this.event10 = event270;
   }

   public ParticleEffect getParticleEffect() {
      return this.particleEffect;
   }

   public int computeEvent70() {
      return this.event9;
   }

   public void computeValue9(int value72) {
      this.event9 = value72;
   }

   public int createSetting2() {
      return this.event10;
   }

   public void getValue75(int value73) {
      this.event10 = value73;
   }
}
