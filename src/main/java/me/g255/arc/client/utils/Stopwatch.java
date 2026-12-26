package me.g255.arc.client.utils;

public interface Stopwatch {
   boolean hasElapsed(Number timestamp62);

   void resetStopwatch(int timestamp63, int timestamp64, byte timestamp65);

   long getElapsedTime();

   void resetTo(Number timestamp66);
}
