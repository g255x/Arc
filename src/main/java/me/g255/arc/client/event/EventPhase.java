package me.g255.arc.client.event;

public enum EventPhase {
   EVENT,
   otherEVENT;

   private static final EventPhase[] currentEvent = createEvent57();

   private static EventPhase[] createEvent57() {
      return new EventPhase[]{EVENT, otherEVENT};
   }
}
