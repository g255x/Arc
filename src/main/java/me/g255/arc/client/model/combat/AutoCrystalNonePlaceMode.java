package me.g255.arc.client.model.combat;

import me.g255.arc.client.config.ConfigContainer;
import me.g255.arc.client.module.movement.ElytraFly;
import me.g255.arc.client.module.movement.FakeFly;

public enum AutoCrystalNonePlaceMode {
   currentCRYSTAL,
   PLACE,
   BREAK,
   NORMAL,
   PACKET,
   lastCRYSTAL;

   private static final AutoCrystalNonePlaceMode[] crystal3 = createCrystal16();

   public boolean isCrystal15() {
      if (this == lastCRYSTAL) {
         if (FakeFly.getEvent67() != null && FakeFly.getEvent67().isEnabled()) {
            return false;
         }

         boolean isCrystal46;
         if (!ElytraFly.getMovement4().isEnabled() && !ConfigContainer.client.player.isFallFlying()) {
            isCrystal46 = true;
         } else {
            isCrystal46 = false;
         }

         return isCrystal46;
      } else {
         boolean isConfig19;
         if (this != currentCRYSTAL && this != PACKET) {
            isConfig19 = true;
         } else {
            isConfig19 = false;
         }

         return isConfig19;
      }
   }

   public boolean isConfig() {
      if (this == lastCRYSTAL) {
         if (FakeFly.getEvent67() != null && FakeFly.getEvent67().isEnabled()) {
            return false;
         }

         boolean isConfig20;
         if (!ElytraFly.getMovement4().isEnabled() && !ConfigContainer.client.player.isFallFlying()) {
            isConfig20 = true;
         } else {
            isConfig20 = false;
         }

         return isConfig20;
      } else {
         boolean isConfig21;
         if (this != PLACE && this != NORMAL) {
            isConfig21 = false;
         } else {
            isConfig21 = true;
         }

         return isConfig21;
      }
   }

   public boolean isConfig2() {
      if (this == lastCRYSTAL) {
         if (FakeFly.getEvent67() != null && FakeFly.getEvent67().isEnabled()) {
            return false;
         }

         boolean isConfig22;
         if (!ElytraFly.getMovement4().isEnabled() && !ConfigContainer.client.player.isFallFlying()) {
            isConfig22 = true;
         } else {
            isConfig22 = false;
         }

         return isConfig22;
      } else {
         boolean isConfig23;
         if (this != BREAK && this != NORMAL) {
            isConfig23 = false;
         } else {
            isConfig23 = true;
         }

         return isConfig23;
      }
   }

   public boolean isPacket13() {
      if (this == lastCRYSTAL) {
         return FakeFly.getEvent67() != null && FakeFly.getEvent67().isEnabled() ? true : ElytraFly.getMovement4().isEnabled();
      }

      boolean isCrystal47;
      if (this == PACKET) {
         isCrystal47 = true;
      } else {
         isCrystal47 = false;
      }

      return isCrystal47;
   }

   private static AutoCrystalNonePlaceMode[] createCrystal16() {
      return new AutoCrystalNonePlaceMode[]{currentCRYSTAL, PLACE, BREAK, NORMAL, PACKET, lastCRYSTAL};
   }
}
