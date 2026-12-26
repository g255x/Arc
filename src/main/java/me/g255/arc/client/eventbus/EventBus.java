package me.g255.arc.client.eventbus;

import me.g255.arc.client.api.EventSubscriber;
import me.g255.arc.client.event.Event;

public interface EventBus {
   boolean isEvent(Class event135);

   Object createEvent5(Object event136);

   Event computeEvent2(Event event137);

   void computeEvent3(Object event138);

   void computeEvent4(Class event139);

   void computeEvent5(EventSubscriber event140);

   void computeEvent6(Object event141);

   void computeEvent7(Class event142);

   void getValue3(EventSubscriber value66, char otherCharacter, char nextCharacter, int value67);
}
