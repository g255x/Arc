package me.g255.arc.client.event.player;

import net.minecraft.util.Hand;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class InteractItemEvent extends Event {
   public final Hand hand;
   public static boolean isEvent87;

   public InteractItemEvent(Hand event206) {
      this.hand = event206;
   }
}
