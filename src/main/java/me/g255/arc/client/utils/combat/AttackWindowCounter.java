package me.g255.arc.client.utils.combat;

import java.util.LinkedList;

public class AttackWindowCounter {
   private final LinkedList linkedList = new LinkedList();
   public static boolean targetIsTimestamp;

   public void createTimestamp() {
      LinkedList timestamp47 = this.linkedList;
      Long longValue = System.currentTimeMillis() + 1000L;
      timestamp47.add(longValue);
   }

   public int createMovement2() {
      long movement103 = System.currentTimeMillis();

      while (true) {
         AttackWindowCounter movement104 = this;

         try {
            if (movement104.linkedList.isEmpty() || this.linkedList.peek() == null || (Long)this.linkedList.peek() >= movement103) {
               break;
            }

            this.linkedList.remove();
         } catch (Exception exception) {
            this.linkedList.clear();
            exception.printStackTrace();
            break;
         }
      }

      return this.linkedList.size();
   }
}
