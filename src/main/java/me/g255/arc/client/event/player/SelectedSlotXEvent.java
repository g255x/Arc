package me.g255.arc.client.event.player;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class SelectedSlotXEvent extends Event {
   private final DrawContext context;
   private final Identifier id;
   private final int event39;
   private final int event40;
   private final int event41;
   private final int event42;

   public SelectedSlotXEvent(DrawContext context2, Identifier event207, int event208, int event209, int event210, int event211) {
      this.context = context2;
      this.id = event207;
      this.event39 = event208;
      this.event40 = event209;
      this.event41 = event210;
      this.event42 = event211;
   }

   public DrawContext getContext() {
      return this.context;
   }

   public Identifier computeIdentifier() {
      return this.id;
   }

   public int computeValue11() {
      return this.event42;
   }

   public int getValue89() {
      return this.event41;
   }

   public int getValue87() {
      return this.event40;
   }

   public int getValue88() {
      return this.event39;
   }
}
