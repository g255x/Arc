package me.g255.arc.client.event.movement;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class TravelRotationEvent extends Event {
   public float event27;
   public float event28;

   public TravelRotationEvent(float event175, float event176) {
      this.event27 = event175;
      this.event28 = event176;
   }

   public final Vec3d createEvent24() {
      float event177 = this.event28 * (float) (Math.PI / 180.0);
      float event178 = -this.event27 * (float) (Math.PI / 180.0);
      float event179 = MathHelper.cos(event178);
      float event180 = MathHelper.sin(event178);
      float event181 = MathHelper.cos(event177);
      float vector6 = MathHelper.sin(event177);
      return new Vec3d(event180 * event181, -vector6, event179 * event181);
   }
}
