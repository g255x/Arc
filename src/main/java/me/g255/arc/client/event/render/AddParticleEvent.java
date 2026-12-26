package me.g255.arc.client.event.render;

import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class AddParticleEvent extends Event {
   private final ParticleEffect particleEffect;
   public static boolean isEvent97;

   public AddParticleEvent(ParticleEffect particleEffect2) {
      this.particleEffect = particleEffect2;
   }

   public ParticleEffect getParticleEffect() {
      return this.particleEffect;
   }

   public ParticleType computeEvent24() {
      return this.particleEffect.getType();
   }
}
