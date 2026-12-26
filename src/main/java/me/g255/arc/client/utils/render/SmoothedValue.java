package me.g255.arc.client.utils.render;

import me.g255.arc.client.model.render.Easing;

public class SmoothedValue {
   public double targetAmount;
   public double prevAmount;
   private final AnimationTimer unidentifiedHelper2 = new AnimationTimer();

   public double createAmount(double amount161, long timestamp58, Easing easing) {
      if (amount161 != this.prevAmount) {
         this.targetAmount = this.targetAmount + (this.prevAmount - this.targetAmount) * this.unidentifiedHelper2.getAmount38(easing);
         this.prevAmount = amount161;
         this.unidentifiedHelper2.getTimestamp18();
      }

      this.unidentifiedHelper2.getTimestamp20(timestamp58);
      return this.targetAmount + (this.prevAmount - this.targetAmount) * this.unidentifiedHelper2.getAmount38(easing);
   }
}
