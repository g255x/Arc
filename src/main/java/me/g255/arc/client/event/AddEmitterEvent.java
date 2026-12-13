package me.g255.arc.client.event;

import net.minecraft.particle.ParticleEffect;
import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.render.AddParticleEvent;

@UnidentifiedInterface2
public class AddEmitterEvent extends AddParticleEvent {
   public static boolean cj;

   public AddEmitterEvent(ParticleEffect particleEffect) {
      super(particleEffect);
   }
}
