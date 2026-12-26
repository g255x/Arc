package me.g255.arc.client.model.movement;

public enum SprintLegitRageMode {
   LEGIT,
   SPRINT,
   RAGE_STRICT,
   otherSPRINT,
   nextSPRINT;

   private static final SprintLegitRageMode[] otherSprint = createSprint();

   private static SprintLegitRageMode[] createSprint() {
      return new SprintLegitRageMode[]{LEGIT, SPRINT, RAGE_STRICT, otherSPRINT, nextSPRINT};
   }
}
