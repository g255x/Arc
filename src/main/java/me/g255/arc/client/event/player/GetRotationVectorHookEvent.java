package me.g255.arc.client.event.player;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class GetRotationVectorHookEvent extends Event {
   public LivingEntity living;
   public float event36;
   public float event37;

   public GetRotationVectorHookEvent(LivingEntity living2, float event199, float event200) {
      this.living = living2;
      this.event36 = event199;
      this.event37 = event200;
   }

   public final Vec3d createEvent73() {
      float event201 = this.event37 * (float) (Math.PI / 180.0);
      float event202 = -this.event36 * (float) (Math.PI / 180.0);
      float event203 = MathHelper.cos(event202);
      float event204 = MathHelper.sin(event202);
      float vector7 = MathHelper.cos(event201);
      float vector8 = MathHelper.sin(event201);
      return new Vec3d(event204 * vector7, -vector8, event203 * vector7);
   }
}
