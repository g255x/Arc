package me.g255.arc.client.model.movement;

public enum ElytraRoamBouncePitch40Mode {
   Bounce,
   Pitch40;

   private static final ElytraRoamBouncePitch40Mode[] targetMovement = createMovement30();

   private static ElytraRoamBouncePitch40Mode[] createMovement30() {
      return new ElytraRoamBouncePitch40Mode[]{Bounce, Pitch40};
   }
}
