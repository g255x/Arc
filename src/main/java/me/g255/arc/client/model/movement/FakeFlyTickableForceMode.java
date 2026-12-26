package me.g255.arc.client.model.movement;

public enum FakeFlyTickableForceMode {
   Tickable,
   Force,
   currentMOVEMENT;

   private static final FakeFlyTickableForceMode[] lastMovement = createMovement11();

   private static FakeFlyTickableForceMode[] createMovement11() {
      return new FakeFlyTickableForceMode[]{Tickable, Force, currentMOVEMENT};
   }
}
