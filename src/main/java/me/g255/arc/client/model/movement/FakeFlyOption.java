package me.g255.arc.client.model.movement;

public enum FakeFlyOption {
   prevMOVEMENT;

   private static final FakeFlyOption[] currentMovement = new FakeFlyOption[]{prevMOVEMENT};
   private static final long prevMovement = 0L;

   private static FakeFlyOption[] createMovement29() {
      return new FakeFlyOption[]{prevMOVEMENT};
   }
}
