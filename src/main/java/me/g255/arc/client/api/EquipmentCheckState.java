package me.g255.arc.client.api;

@MixinAccessorMarker
public interface EquipmentCheckState {
   boolean isVelocity();

   void computeVelocity(boolean isFlag77);
}
