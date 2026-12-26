package me.g255.arc.client.event.render;

import net.minecraft.client.render.Camera;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class RenderEvent14 extends Event {
   public Camera camera;
   public static boolean isEvent118;

   public RenderEvent14(Camera camera2) {
      this.camera = camera2;
   }

   public Camera getCamera() {
      return this.camera;
   }
}
