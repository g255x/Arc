package me.g255.arc.client.event.render;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.UnknownEvent2;

@CancellableEvent
public class RenderEvent8 extends UnknownEvent2 {
   private final String text;
   public static boolean isEvent122;

   public RenderEvent8(String str) {
      this.text = str;
   }

   public String getText() {
      return this.text;
   }
}
