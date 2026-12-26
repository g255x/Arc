package me.g255.arc.client.model.combat;

public enum OffhandDisableAlwaysMode {
   Disable,
   Always,
   Delay;

   private static final OffhandDisableAlwaysMode[] otherDelay = createDelay();

   private static OffhandDisableAlwaysMode[] createDelay() {
      return new OffhandDisableAlwaysMode[]{Disable, Always, Delay};
   }
}
