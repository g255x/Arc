package me.g255.arc.client.api;

import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public interface PrivateLookupFactory {
   Lookup create(Method newTarget, Class oldTarget) throws InvocationTargetException, IllegalAccessException;
}
