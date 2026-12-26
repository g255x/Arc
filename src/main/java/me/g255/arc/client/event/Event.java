package me.g255.arc.client.event;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import me.g255.arc.client.api.CancellableEvent;

public class Event {
   private static final ConcurrentHashMap prevEvent = new ConcurrentHashMap();
   private final boolean firstIsEvent;
   private boolean tempIsEvent;
   private static String[] texts;
   private static final long nextEvent = 0L;
   private static final String targetEvent = null;

   public Event() {
      ConcurrentHashMap event156 = prevEvent;
      Class event157 = this.getClass();
      Function function2 = new Function() {
         @Override
         public Object apply(Object event158) {
            return Event.createFlag((Class)event158);
         }
      };
      Class classValue = event157;
      this.firstIsEvent = (Boolean)event156.computeIfAbsent(classValue, function2);
   }

   public boolean isCancellable() {
      return this.firstIsEvent;
   }

   public boolean isCancelled() {
      return this.tempIsEvent;
   }

   public void setCancelled(boolean isFlag80) {
      if (this.isCancellable()) {
         this.tempIsEvent = isFlag80;
      } else {
         throw new IllegalStateException(targetEvent);
      }
   }

   public void cancel() {
      this.setCancelled(true);
   }

   static Boolean createFlag(Class classValue) {
      Class<CancellableEvent> classValue2 = CancellableEvent.class;
      return classValue.isAnnotationPresent(classValue2);
   }

   public static void createValue(String[] nextText) {
      texts = nextText;
   }

   public static String[] getDecimalFormat() {
      return texts;
   }
}
