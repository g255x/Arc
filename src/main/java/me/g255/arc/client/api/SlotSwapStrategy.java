package me.g255.arc.client.api;

public interface SlotSwapStrategy {
   boolean canSwapSlots(int value52, int value53);

   void swapSlots(int value54, int value55);

   boolean isSwapping();
}
