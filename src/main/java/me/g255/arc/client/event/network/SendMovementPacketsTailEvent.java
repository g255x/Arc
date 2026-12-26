package me.g255.arc.client.event.network;

import me.g255.arc.client.event.UnknownEvent8;

public class SendMovementPacketsTailEvent extends UnknownEvent8 {
   private float event29;
   private float event30;
   public static boolean isEvent81;

   public float getEvent34() {
      return this.event29;
   }

   public void getEvent35(float event188) {
      this.event29 = event188;
   }

   public float getAmount22() {
      return this.event30;
   }

   public void getValue52(float firstAmount) {
      this.event30 = firstAmount;
   }
}
