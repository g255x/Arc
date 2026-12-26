package me.g255.arc.client.event;

import net.minecraft.client.input.Input;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class Tick_PreEvent extends UnknownEvent8 {
   private final Input input;

   public Tick_PreEvent(Input input2) {
      this.input = input2;
   }

   public Input getInput() {
      return this.input;
   }
}
