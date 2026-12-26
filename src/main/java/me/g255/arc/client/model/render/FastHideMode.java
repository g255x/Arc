package me.g255.arc.client.model.render;

public enum FastHideMode {
   nextMOVEMENT,
   MOVEMENT17,
   REMOVE,
   MOVEMENT18;

   private static final FastHideMode[] movement13 = createMovement14();

   private static FastHideMode[] createMovement14() {
      return new FastHideMode[]{nextMOVEMENT, MOVEMENT17, REMOVE, MOVEMENT18};
   }
}
