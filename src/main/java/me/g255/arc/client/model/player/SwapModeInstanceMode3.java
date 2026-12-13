package me.g255.arc.client.model.player;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import me.g255.arc.client.Mc;
import me.g255.arc.client.api.UnidentifiedInterface;

public enum SwapModeInstanceMode3 implements UnidentifiedInterface {
   INSTANCE;

   private static final SwapModeInstanceMode3[] a_ = new SwapModeInstanceMode3[]{INSTANCE};
   private static final long a = 0L;

   @Override
   public boolean ba(int n, int n2) {
      // 槽位必须落在当前 ScreenHandler 范围内：screen 模式记录的 slot.id 可能来自
      // 已经关掉的容器（例如 AutoCrystal 记了箱子槽位，物品栏又换成了 46 槽的
      // PlayerScreenHandler），直接点下去会 IndexOutOfBounds 崩客户端。
      if (n < 0 || n >= Mc.client.player.currentScreenHandler.slots.size()) {
         return false;
      }
      ClientPlayerEntity player2 = Mc.client.player;
      SlotActionType slotActionType = SlotActionType.SWAP;
      int n3 = Mc.client.player.currentScreenHandler.syncId;
      Mc.client.interactionManager.clickSlot(n3, n, n2, slotActionType, (PlayerEntity)player2);
      return true;
   }

   @Override
   public boolean bc() {
      return false;
   }

   @Override
   public void bb(int n, int n2) {
      if (n < 0 || n >= Mc.client.player.currentScreenHandler.slots.size()) {
         return;
      }
      ClientPlayerEntity player2 = Mc.client.player;
      SlotActionType slotActionType = SlotActionType.SWAP;
      int n3 = Mc.client.player.currentScreenHandler.syncId;
      Mc.client.interactionManager.clickSlot(n3, n, n2, slotActionType, (PlayerEntity)player2);
   }

   private static SwapModeInstanceMode3[] aiJ() {
      return new SwapModeInstanceMode3[]{INSTANCE};
   }
}
