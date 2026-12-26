package me.g255.arc.client.utils;

import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class TickStopwatch implements Stopwatch {
   private long event133 = 0L;

   public TickStopwatch() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @EventListener(priority = Integer.MAX_VALUE)
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         this.event133++;
      }
   }

   @Override
   public boolean hasElapsed(Number number) {
      boolean isEvent246;
      if (this.event133 >= number.longValue()) {
         isEvent246 = true;
      } else {
         isEvent246 = false;
      }

      return isEvent246;
   }

   @Override
   public void resetStopwatch(int value209, int value210, byte targetByteValue) {
      this.resetTo(0);
   }

   @Override
   public long getElapsedTime() {
      return this.event133;
   }

   @Override
   public void resetTo(Number number) {
      this.event133 = number.longValue();
   }
}
