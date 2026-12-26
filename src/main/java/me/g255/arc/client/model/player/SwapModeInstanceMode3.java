package me.g255.arc.client.model.player;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import me.g255.arc.client.Mc;
import me.g255.arc.client.api.SlotSwapStrategy;

public enum SwapModeInstanceMode3 implements SlotSwapStrategy {
   INSTANCE;

   private static final SwapModeInstanceMode3[] newWidget = new SwapModeInstanceMode3[]{INSTANCE};
   private static final long tempWidget = 0L;

   @Override
   public boolean canSwapSlots(int widget173, int widget174) {
      ClientPlayerEntity widget175 = Mc.client.player;
      SlotActionType slotActionType = SlotActionType.SWAP;
      int widget176 = Mc.client.player.currentScreenHandler.syncId;
      Mc.client.interactionManager.clickSlot(widget176, widget173, widget174, slotActionType, (PlayerEntity)widget175);
      return true;
   }

   @Override
   public boolean isSwapping() {
      return false;
   }

   @Override
   public void swapSlots(int widget177, int widget178) {
      ClientPlayerEntity widget179 = Mc.client.player;
      SlotActionType slotActionType = SlotActionType.SWAP;
      int widget180 = Mc.client.player.currentScreenHandler.syncId;
      Mc.client.interactionManager.clickSlot(widget180, widget177, widget178, slotActionType, (PlayerEntity)widget179);
   }

   private static SwapModeInstanceMode3[] createWidget9() {
      return new SwapModeInstanceMode3[]{INSTANCE};
   }
}
