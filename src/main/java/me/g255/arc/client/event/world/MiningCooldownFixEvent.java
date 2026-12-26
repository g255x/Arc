package me.g255.arc.client.event.world;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class MiningCooldownFixEvent extends Event {
   public static boolean otherIsMineTarget;
}
