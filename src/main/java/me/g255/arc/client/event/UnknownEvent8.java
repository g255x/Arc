package me.g255.arc.client.event;

public class UnknownEvent8 extends Event {
   private EventPhase eventPhase;

   public EventPhase getEventPhase() {
      return this.eventPhase;
   }

   public UnknownEvent8 computeEvent63(EventPhase eventPhase2) {
      this.eventPhase = eventPhase2;
      return this;
   }
}
