package me.g255.arc.client.eventbus;

import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.function.Consumer;
import me.g255.arc.client.api.PrivateLookupFactory;
import me.g255.arc.client.api.EventSubscriber;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class EventBusImplHelper implements EventSubscriber {
   private static Method method;

   static {
      try {
         method = MethodHandles.class.getMethod("privateLookupIn", Class.class, Lookup.class);
      } catch (NoSuchMethodException noSuchMethodException) {
         throw new ExceptionInInitializerError(noSuchMethodException);
      }
   }

   private final Class classValue;
   private final boolean isEvent151;
   private final int event98;
   private Consumer consumer;

   public EventBusImplHelper(PrivateLookupFactory unidentifiedInterface10, Class classValue2, Object event149, Method method2) {
      this.classValue = method2.getParameters()[0].getType();
      this.isEvent151 = Modifier.isStatic(method2.getModifiers());
      this.event98 = method2.getAnnotation(EventListener.class).priority();

      try {
         String name = method2.getName();
         Lookup lookup = unidentifiedInterface10.create(method, classValue2);
         MethodType methodType = MethodType.methodType(void.class, method2.getParameters()[0].getType());
         MethodHandle methodHandle;
         MethodType methodType2;
         if (this.isEvent151) {
            methodHandle = lookup.findStatic(classValue2, name, methodType);
            methodType2 = MethodType.methodType(Consumer.class);
         } else {
            methodHandle = lookup.findVirtual(classValue2, name, methodType);
            methodType2 = MethodType.methodType(Consumer.class, classValue2);
         }

         CallSite callSite = LambdaMetafactory.metafactory(lookup, "accept", methodType2, MethodType.methodType(void.class, Object.class), methodHandle, methodType);
         MethodHandle target = callSite.getTarget();
         if (this.isEvent151) {
            this.consumer = (Consumer)target.invoke();
         } else {
            this.consumer = (Consumer)target.invoke(event149);
         }
      } catch (Throwable throwable) {
         throw new IllegalStateException(throwable);
      }
   }

   @Override
   public void createTarget(Object target3) {
      this.consumer.accept(target3);
   }

   @Override
   public Class createType() {
      return this.classValue;
   }

   @Override
   public int getValue2() {
      return this.event98;
   }

   @Override
   public boolean isFlag() {
      return this.isEvent151;
   }
}
