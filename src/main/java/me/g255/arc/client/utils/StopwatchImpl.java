package me.g255.arc.client.utils;

import java.util.concurrent.TimeUnit;

public class StopwatchImpl implements Stopwatch {
   private long timestamp3 = System.nanoTime();
   private long timestamp4;

   @Override
   public boolean hasElapsed(Number number) {
      return this.getElapsedTime() > number.longValue();
   }

   public boolean isTimestamp4(Number number, TimeUnit timeUnit) {
      long timestamp67 = number.longValue();
      return this.hasElapsed(timeUnit.toMillis(timestamp67));
   }

   @Override
   public long getElapsedTime() {
      return this.getTimestamp9(System.nanoTime() - this.timestamp3);
   }

   @Override
   public void resetTo(Number number) {
      long timestamp68;
      if (number.longValue() == -255L) {
         timestamp68 = 0L;
      } else {
         timestamp68 = System.nanoTime() - number.longValue();
      }

      this.timestamp3 = timestamp68;
   }

   public void getTimestamp6(Number number) {
      this.timestamp3 = this.timestamp3 + number.longValue();
   }

   public long getTimestamp7(TimeUnit timeUnit) {
      long timestamp69 = this.getElapsedTime();
      TimeUnit timeUnit2 = TimeUnit.MILLISECONDS;
      long timestamp70 = timestamp69;
      return timeUnit.convert(timestamp70, timeUnit2);
   }

   public long getTimestamp8() {
      return this.timestamp4;
   }

   @Override
   public void resetStopwatch(int timestamp71, int timestamp72, byte timestamp73) {
      if (timestamp71 > 0) {
         label59:
         while (timestamp73 >= 0) {
            if (timestamp71 > 0) {
               long timestamp74 = System.nanoTime();
               if (timestamp72 <= 0) {
                  return;
               }

               do {
                  if (timestamp71 > 0) {
                     this.timestamp4 = timestamp74 - this.timestamp3;
                     if (timestamp71 <= 0) {
                        return;
                     }

                     while (timestamp71 <= 0) {
                        if (timestamp73 < 0) {
                           break label59;
                        }
                     }

                     this.timestamp3 = timestamp74;
                     if (timestamp71 >= 0 || timestamp71 > 0) {
                        while (timestamp71 <= 0) {
                           if (timestamp73 < 0) {
                              break label59;
                           }
                        }

                        return;
                     }
                     break label59;
                  }
               } while (timestamp73 >= 0);
               break;
            }
         }

         while (timestamp71 <= 0) {
            if (timestamp73 >= 0) {
            }
         }
      }
   }

   private long getTimestamp9(long timestamp75) {
      return timestamp75 / 1000000L;
   }
}
