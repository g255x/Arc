package me.g255.arc.client.model.player;

import me.g255.arc.client.api.SlotSwapStrategy;
import me.g255.arc.client.manager.Managers;

public enum SwapModeInstanceMode2 implements SlotSwapStrategy {
   INSTANCE;

   private static final SwapModeInstanceMode2[] nextSlot = new SwapModeInstanceMode2[]{INSTANCE};
   private static final long otherSlot = 0L;

   @Override
   public boolean canSwapSlots(int slot30, int slot31) {
      Managers.inventoryTracker.createEvent22(slot30);
      return true;
   }

   @Override
   public boolean isSwapping() {
      return false;
   }

   @Override
   public void swapSlots(int slot32, int slot33) {
      Managers.inventoryTracker.createEvent22(slot33);
   }

   private static SwapModeInstanceMode2[] createSlot6() {
      return new SwapModeInstanceMode2[]{INSTANCE};
   }
}
