package me.g255.arc.client.event.network;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class SendMovementPacketsEvent extends Event {
   public static boolean isEvent80;
}
