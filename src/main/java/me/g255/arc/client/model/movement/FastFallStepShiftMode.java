package me.g255.arc.client.model.movement;

public enum FastFallStepShiftMode {
   lastMOVEMENT,
   SHIFT;

   private static final FastFallStepShiftMode[] firstMovement = createMovement23();

   private static FastFallStepShiftMode[] createMovement23() {
      return new FastFallStepShiftMode[]{lastMOVEMENT, SHIFT};
   }
}
