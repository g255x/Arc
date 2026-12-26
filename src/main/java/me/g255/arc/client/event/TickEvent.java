package me.g255.arc.client.event;

import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class TickEvent extends Event {
   private double event6;
   private double event7;
   private double event8;

   public TickEvent(double event264, double event265, double event266) {
      this.event6 = event264;
      this.event7 = event265;
      this.event8 = event266;
   }

   public void getEvent41(double event267) {
      this.event6 = event267;
   }

   public void getEvent42(double event268) {
      this.event7 = event268;
   }

   public void getValue63(double amount3) {
      this.event8 = amount3;
   }

   public double getAmount31() {
      return this.event8;
   }

   public double getAmount32() {
      return this.event7;
   }

   public double getAmount33() {
      return this.event6;
   }

   public void getValue64(double amount4, double amount5, double amount6) {
      this.event6 = amount4;
      this.event7 = amount5;
      this.event8 = amount6;
   }
}
