package me.g255.arc.client.event.render;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.UnknownEvent9;

@UnidentifiedInterface2
public class GetFogColorOverrideEvent extends UnknownEvent9 {
   private final float a;

   public GetFogColorOverrideEvent(float f) {
      this.a = f;
   }

   public float nG() {
      return this.a;
   }
}
