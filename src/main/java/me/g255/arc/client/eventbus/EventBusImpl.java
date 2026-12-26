package me.g255.arc.client.eventbus;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import me.g255.arc.client.api.PrivateLookupFactory;
import me.g255.arc.client.api.EventSubscriber;
import me.g255.arc.client.event.Event;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class EventBusImpl implements EventBus {
   public static final EventBus INSTANCE = new EventBusImpl();
   private static final PrivateLookupFactory event96 = EventBusImpl::createTarget5;
   private static final EventSubscriber[] event97 = new EventSubscriber[0];
   private final IdentityHashMap identityHashMap = new IdentityHashMap();
   private final Map map = new ConcurrentHashMap();
   private final ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
   private static final long event95 = 0L;

   @Override
   public boolean isEvent(Class classValue) {
      EventSubscriber[] unidentifiedInterface4s = (EventSubscriber[])this.concurrentHashMap.get(classValue);
      return unidentifiedInterface4s != null && unidentifiedInterface4s.length > 0;
   }

   @Override
   public Object createEvent5(Object index30) {
      ConcurrentHashMap index31 = this.concurrentHashMap;
      Class classValue = index30.getClass();
      EventSubscriber[] unidentifiedInterface4s = (EventSubscriber[])index31.get(classValue);
      if (unidentifiedInterface4s != null) {
         int event143 = unidentifiedInterface4s.length;

         for (int index32 = 0; index32 < event143; index32++) {
            unidentifiedInterface4s[index32].createTarget(index30);
         }
      }

      return index30;
   }

   @Override
   public Event computeEvent2(Event event2) {
      ConcurrentHashMap event144 = this.concurrentHashMap;
      Class classValue = event2.getClass();
      EventSubscriber[] unidentifiedInterface4s = (EventSubscriber[])event144.get(classValue);
      if (unidentifiedInterface4s != null) {
         int event145 = unidentifiedInterface4s.length;

         for (int index33 = 0; index33 < event145; index33++) {
            unidentifiedInterface4s[index33].createTarget(event2);
            if (event2.isCancelled()) {
               break;
            }
         }
      }

      return event2;
   }

   @Override
   public void computeEvent3(Object event146) {
      Iterator event147 = this.createIndex4(event146.getClass(), event146).iterator();

      while (event147.hasNext()) {
         EventSubscriber unidentifiedInterface4 = (EventSubscriber)event147.next();
         this.computeIndex(unidentifiedInterface4, false);
      }
   }

   @Override
   public void computeEvent4(Class classValue) {
      Iterator nextIterator = this.createIndex4(classValue, null).iterator();

      while (nextIterator.hasNext()) {
         EventSubscriber unidentifiedInterface4 = (EventSubscriber)nextIterator.next();
         this.computeIndex(unidentifiedInterface4, true);
      }
   }

   @Override
   public void computeEvent5(EventSubscriber unidentifiedInterface4) {
      this.computeIndex(unidentifiedInterface4, false);
   }

   @Override
   public void computeEvent6(Object value68) {
      Iterator targetIterator = this.createIndex4(value68.getClass(), value68).iterator();

      while (targetIterator.hasNext()) {
         EventSubscriber unidentifiedInterface4 = (EventSubscriber)targetIterator.next();
         this.createIndex3(506, (short)2895, unidentifiedInterface4, false);
      }
   }

   @Override
   public void computeEvent7(Class classValue) {
      Iterator prevIterator = this.createIndex4(classValue, null).iterator();

      while (prevIterator.hasNext()) {
         EventSubscriber unidentifiedInterface4 = (EventSubscriber)prevIterator.next();
         this.createIndex3(506, (short)2895, unidentifiedInterface4, true);
      }
   }

   @Override
   public void getValue3(EventSubscriber unidentifiedInterface4, char targetCharacter, char prevCharacter, int index34) {
      long timestamp9 = ((long)targetCharacter << 48 | (long)prevCharacter << 48 >>> 16 | (long)index34 << 32 >>> 32) ^ 14992928370484L;
      int index35 = (int)((((long)targetCharacter << 48 | (long)prevCharacter << 48 >>> 16 | (long)index34 << 32 >>> 32) ^ 14992928370484L) >>> 32);
      int index36 = (int)((((long)targetCharacter << 48 | (long)prevCharacter << 48 >>> 16 | (long)index34 << 32 >>> 32) ^ 14992928370484L) << 32 >>> 48);
      int index37 = (int)(timestamp9 << 48 >>> 48);
      this.createIndex3(index35, (short)index36, unidentifiedInterface4, false);
   }

   private void computeIndex(EventSubscriber unidentifiedInterface4, boolean nextIsIndex) {
      if (nextIsIndex && !unidentifiedInterface4.isFlag()) {
         return;
      }

      Class classValue = unidentifiedInterface4.createType();
      synchronized (this) {
         EventSubscriber[] unidentifiedInterface4s = (EventSubscriber[])this.concurrentHashMap.getOrDefault(classValue, event97);

         int index38 = 0;
         while (index38 < unidentifiedInterface4s.length && unidentifiedInterface4.getValue2() <= unidentifiedInterface4s[index38].getValue2()) {
            index38++;
         }

         EventSubscriber[] unidentifiedInterface4s2 = new EventSubscriber[unidentifiedInterface4s.length + 1];
         System.arraycopy(unidentifiedInterface4s, 0, unidentifiedInterface4s2, 0, index38);
         unidentifiedInterface4s2[index38] = unidentifiedInterface4;
         System.arraycopy(unidentifiedInterface4s, index38, unidentifiedInterface4s2, index38 + 1, unidentifiedInterface4s.length - index38);
         this.concurrentHashMap.put(classValue, unidentifiedInterface4s2);
      }
   }

   private void createIndex3(int index39, short index40, EventSubscriber unidentifiedInterface4, boolean targetIsIndex) {
      if (targetIsIndex && !unidentifiedInterface4.isFlag()) {
         return;
      }

      Class classValue = unidentifiedInterface4.createType();
      synchronized (this) {
         EventSubscriber[] unidentifiedInterface4s = (EventSubscriber[])this.concurrentHashMap.get(classValue);
         if (unidentifiedInterface4s == null) {
            return;
         }

         int index41 = -1;
         for (int index42 = 0; index42 < unidentifiedInterface4s.length; index42++) {
            if (unidentifiedInterface4s[index42] == unidentifiedInterface4) {
               index41 = index42;
               break;
            }
         }

         if (index41 < 0) {
            return;
         }

         if (unidentifiedInterface4s.length == 1) {
            this.concurrentHashMap.put(classValue, event97);
            return;
         }

         EventSubscriber[] unidentifiedInterface4s2 = new EventSubscriber[unidentifiedInterface4s.length - 1];
         System.arraycopy(unidentifiedInterface4s, 0, unidentifiedInterface4s2, 0, index41);
         System.arraycopy(unidentifiedInterface4s, index41 + 1, unidentifiedInterface4s2, index41, unidentifiedInterface4s.length - index41 - 1);
         this.concurrentHashMap.put(classValue, unidentifiedInterface4s2);
      }
   }

   private List createIndex4(Class classValue, Object index43) {
      if (index43 == null) {
         return (List)this.map.computeIfAbsent(classValue, key -> this.createEvent11((Class)key));
      }

      synchronized (this.identityHashMap) {
         List list = (List)this.identityHashMap.get(index43);
         if (list != null) {
            return list;
         }

         ArrayList arrayList = new ArrayList();
         this.createEvent10(arrayList, classValue, index43);
         this.identityHashMap.put(index43, arrayList);
         return arrayList;
      }
   }

   private void createEvent10(List list, Class classValue, Object event148) {
      for (Method method : classValue.getDeclaredMethods()) {
         if (this.isEvent6(method)) {
            EventBusImplHelper eventBusImplHelper = new EventBusImplHelper(event96, classValue, event148, method);
            list.add(eventBusImplHelper);
         }
      }

      if (classValue.getSuperclass() != null) {
         this.createEvent10(list, classValue.getSuperclass(), event148);
      }
   }

   private boolean isEvent6(Method method) {
      Class<EventListener> classValue = EventListener.class;
      if (!method.isAnnotationPresent(classValue)) {
         return false;
      } else if (method.getReturnType() != void.class) {
         return false;
      } else {
         return method.getParameterCount() != 1 ? false : !method.getParameters()[0].getType().isPrimitive();
      }
   }

   List createEvent11(Class classValue) {
      ArrayList arrayList = new ArrayList();
      this.createEvent10(arrayList, classValue, null);
      return arrayList;
   }

   private static Lookup createTarget5(Method method, Class classValue) throws InvocationTargetException, IllegalAccessException {
      return (Lookup)method.invoke(null, classValue, MethodHandles.lookup());
   }
}
