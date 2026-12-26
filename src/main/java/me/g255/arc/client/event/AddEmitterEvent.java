package me.g255.arc.client.event;

import net.minecraft.particle.ParticleEffect;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.render.AddParticleEvent;

@CancellableEvent
public class AddEmitterEvent extends AddParticleEvent {
   public static boolean otherIsEvent;

   public AddEmitterEvent(ParticleEffect particleEffect) {
      super(particleEffect);
   }
}
