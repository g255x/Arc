package me.g255.arc.client.model.movement;

public enum FlightOption {
   firstMOVEMENT,
   tempMOVEMENT,
   newMOVEMENT;

   private static final FlightOption[] oldMovement = new FlightOption[]{firstMOVEMENT, tempMOVEMENT, newMOVEMENT};
   private static final long newMovement = 0L;

   private static FlightOption[] createMovement4() {
      return new FlightOption[]{firstMOVEMENT, tempMOVEMENT, newMOVEMENT};
   }
}
