package me.g255.arc.client.model.combat;

public record LastPopTimePops(long lastPopTime, int value16) {
   public int getPops() {
      return this.value16;
   }
}
