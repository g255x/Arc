package me.g255.arc.client.utils;

import me.g255.arc.client.model.render.Easing;

public class EasingAnimation {
   private Easing easing;
   private float timestamp5;
   private long timestamp6;
   private boolean isFlag68;
   public static boolean isFlag67;

   public EasingAnimation() {
      this(false, 150.0F);
   }

   public EasingAnimation(boolean isFlag151, float amount170) {
      this(isFlag151, '\u0000', amount170, 496665058, '楚', Easing.LINEAR);
   }

   public EasingAnimation(boolean isFlag152, char character9, float amount171, int value211, char character10, Easing easing2) {
      this.isFlag68 = isFlag152;
      this.timestamp5 = amount171;
      this.easing = easing2;
      this.timestamp6 = 0L;
   }

   public boolean isTimestamp10() {
      return this.isFlag68;
   }

   public void setReverse(boolean firstIsTimestamp) {
      double timestamp86;
      if (firstIsTimestamp) {
         timestamp86 = (double)System.currentTimeMillis() - this.getEasedProgress() * (double)this.timestamp5;
      } else {
         timestamp86 = (double)System.currentTimeMillis() - (1.0 - this.getEasedProgress()) * (double)this.timestamp5;
      }

      this.timestamp6 = (long)timestamp86;
      this.isFlag68 = firstIsTimestamp;
   }

   public double getEasedProgress() {
      return this.easing.ease(this.getTimestamp24());
   }

   public double getTimestamp24() {
      double timestamp87;
      if (this.isFlag68) {
         timestamp87 = this.getTimestamp25((float)(System.currentTimeMillis() - this.timestamp6) / this.timestamp5);
      } else {
         timestamp87 = this.getTimestamp25(1.0F - (float)(System.currentTimeMillis() - this.timestamp6) / this.timestamp5);
      }

      return timestamp87;
   }

   private double getTimestamp25(double timestamp88) {
      double timestamp89;
      if (timestamp88 < 0.0) {
         timestamp89 = 0.0;
      } else {
         timestamp89 = Math.min(timestamp88, 1.0);
      }

      return timestamp89;
   }

   public double getAmount40() {
      return this.timestamp5;
   }

   public void getTimestamp26(float timestamp90) {
      this.timestamp5 = timestamp90;
   }

   public boolean isTimestamp11() {
      return this.isTimestamp10() ? this.getEasedProgress() == 1.0 : this.getEasedProgress() == 0.0;
   }

   public void setTimestamp3() {
      this.timestamp6 = System.currentTimeMillis();
   }

   public void setEasing(Easing easing2) {
      this.easing = easing2;
   }
}
