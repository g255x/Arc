package me.g255.arc.client.event.player;

import net.minecraft.util.Hand;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class SwingHandEvent extends Event {
   private final Hand hand;
   public static boolean isEvent92;

   public SwingHandEvent(Hand event215) {
      this.hand = event215;
   }

   public Hand getHand() {
      return this.hand;
   }
}
