package me.g255.arc.client.utils.render;

import me.g255.arc.client.model.render.Easing;

public class AnimationTimer {
   public long timestamp7;
   private long timestamp8;

   public AnimationTimer() {
      this.timestamp7 = 0L;
      this.getTimestamp18();
   }

   public void getTimestamp18() {
      this.timestamp8 = System.currentTimeMillis();
   }

   public boolean isTimestamp8() {
      return this.getTimestamp19() >= this.timestamp7;
   }

   protected long getTimestamp19() {
      return System.currentTimeMillis() - this.timestamp8;
   }

   public void getTimestamp20(long timestamp57) {
      this.timestamp7 = timestamp57;
   }

   public double getTimestamp21() {
      if (this.isTimestamp8()) {
         return 1.0;
      }

      return (double)this.getTimestamp19() / (double)this.timestamp7;
   }

   public double getAmount38(Easing easing) {
      return easing.ease(this.getTimestamp21());
   }
}
