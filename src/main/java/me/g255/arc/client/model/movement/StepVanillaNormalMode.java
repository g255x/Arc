package me.g255.arc.client.model.movement;

public enum StepVanillaNormalMode {
   VANILLA,
   NORMAL,
   INSTANT;

   private static final StepVanillaNormalMode[] movement9 = createMovement7();

   private static StepVanillaNormalMode[] createMovement7() {
      return new StepVanillaNormalMode[]{VANILLA, NORMAL, INSTANT};
   }
}
