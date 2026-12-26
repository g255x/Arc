package me.g255.arc.client.model.world;

public enum EntityInteractType {
   INTERACT,
   ATTACK,
   INTERACT_AT;

   private static final EntityInteractType[] lastTarget = createTarget11();

   private static EntityInteractType[] createTarget11() {
      return new EntityInteractType[]{INTERACT, ATTACK, INTERACT_AT};
   }
}
