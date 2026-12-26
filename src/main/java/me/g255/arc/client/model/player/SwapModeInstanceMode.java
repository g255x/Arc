package me.g255.arc.client.model.player;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PickFromInventoryC2SPacket;
import me.g255.arc.client.Mc;
import me.g255.arc.client.api.SlotSwapStrategy;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.HitResultWorldHelper;

public enum SwapModeInstanceMode implements SlotSwapStrategy {
   INSTANCE;

   private static final SwapModeInstanceMode[] module8 = new SwapModeInstanceMode[]{INSTANCE};
   private static final long module7 = 0L;

   @Override
   public boolean canSwapSlots(int module276, int module277) {
      if (module276 < 9) {
         Managers.inventoryTracker.createEvent22(module276);
      } else if (HitResultWorldHelper.getInstance().isSetting14()) {
         ClientPlayNetworkHandler packet69 = Mc.client.getNetworkHandler();
         PickFromInventoryC2SPacket pickFromInventoryC2SPacket = new PickFromInventoryC2SPacket(module276);
         packet69.sendPacket((Packet)pickFromInventoryC2SPacket);
      } else {
         Managers.inventoryTracker.computeSlot6(module276, module277);
      }

      return true;
   }

   @Override
   public boolean isSwapping() {
      return false;
   }

   @Override
   public void swapSlots(int packet70, int packet71) {
      if (packet70 < 9) {
         Managers.inventoryTracker.createEvent22(packet71);
      } else if (HitResultWorldHelper.getInstance().isSetting14()) {
         ClientPlayNetworkHandler packet72 = Mc.client.getNetworkHandler();
         PickFromInventoryC2SPacket pickFromInventoryC2SPacket = new PickFromInventoryC2SPacket(packet70);
         packet72.sendPacket((Packet)pickFromInventoryC2SPacket);
      } else {
         Managers.inventoryTracker.computeSlot6(packet70, packet71);
      }
   }

   private static SwapModeInstanceMode[] createPacket64() {
      return new SwapModeInstanceMode[]{INSTANCE};
   }
}
