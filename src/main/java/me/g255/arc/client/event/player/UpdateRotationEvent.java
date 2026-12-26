package me.g255.arc.client.event.player;

import net.minecraft.util.math.Vec2f;
import me.g255.arc.client.event.Event;

public class UpdateRotationEvent extends Event {
   private final float event43;
   private float event44;
   private float event45;

   public UpdateRotationEvent(float event216, float event217, float event218) {
      this.event44 = event216;
      this.event45 = event217;
      this.event43 = event218;
   }

   public float getEvent9() {
      return this.event44;
   }

   public void getEvent10(float event219) {
      this.event44 = event219;
   }

   public float getAmount4() {
      return this.event45;
   }

   public void getValue10(float tempAmount) {
      this.event45 = tempAmount;
   }

   public void getValue11(Vec2f vec2f) {
      this.event44 = vec2f.x;
      this.event45 = vec2f.y;
   }

   public float getAmount5() {
      return this.event43;
   }
}
