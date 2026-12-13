package me.g255.arc.client.event.render;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.UnknownEvent2;

@UnidentifiedInterface2
public class RenderEvent8 extends UnknownEvent2 {
   private final String text;
   public static boolean fj;

   public RenderEvent8(String str) {
      this.text = str;
   }

   public String getText() {
      return this.text;
   }
}
