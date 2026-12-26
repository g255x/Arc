package me.g255.arc.client.event.movement;

import net.minecraft.client.input.Input;
import me.g255.arc.client.event.Event;

public class TickMovementPostEvent extends Event {
   public final Input input;
   public static boolean isEvent68;

   public TickMovementPostEvent(Input input2) {
      this.input = input2;
   }

   public Input getInput() {
      return this.input;
   }
}
