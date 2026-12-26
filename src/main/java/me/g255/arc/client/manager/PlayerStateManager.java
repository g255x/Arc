package me.g255.arc.client.manager;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.world.RedirectInteractBlockInternal_shouldCancelInteractionEvent;
import me.g255.arc.client.utils.world.EntityVec3dUtils;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class PlayerStateManager {
   private boolean isEvent159;

   public PlayerStateManager() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   public void setEvent22(double event376) {
      ClientPlayerEntity event377 = Mc.client.player;
      double event378 = Mc.client.player.getVelocity().getZ();
      double event379 = Mc.client.player.getVelocity().getX();
      event377.setVelocity(event379, event376, event378);
   }

   public void setEvent23(double event380, double event381) {
      ClientPlayerEntity nextVelocity = Mc.client.player;
      double targetVelocity = Mc.client.player.getVelocity().y;
      nextVelocity.setVelocity(event380, targetVelocity, event381);
   }

   public void setVelocity2(double prevVelocity, double currentVelocity, double lastVelocity) {
      Mc.client.player.setVelocity(prevVelocity, currentVelocity, lastVelocity);
   }

   public void setVelocity3(double firstVelocity) {
      ClientPlayerEntity tempVelocity = Mc.client.player;
      double newVelocity = Mc.client.player.getVelocity().y;
      double oldVelocity = Mc.client.player.getVelocity().z;
      double velocity2 = newVelocity;
      tempVelocity.setVelocity(firstVelocity, velocity2, oldVelocity);
   }

   public void setPacket6(double packet38) {
      ClientPlayerEntity packet39 = Mc.client.player;
      double packet40 = Mc.client.player.getVelocity().x;
      double event382 = Mc.client.player.getVelocity().y;
      double event383 = packet40;
      packet39.setVelocity(event383, event382, packet38);
   }

   public void setEvent24(boolean isEvent172) {
      this.isEvent159 = isEvent172;
      ClientCommandC2SPacket.Mode mode = isEvent172 ? ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY : ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY;
      Managers.serverManager.sendPacket((char)49212, new ClientCommandC2SPacket(Mc.client.player, mode));
   }

   @EventListener
   public void onRedirectInteractBlockInternal_shouldCancelInteraction(RedirectInteractBlockInternal_shouldCancelInteractionEvent redirectInteractBlockInternalshouldCancelInteractionEvent) {
      redirectInteractBlockInternalshouldCancelInteractionEvent.setCancelled(this.isEvent159);
   }

   @EventListener(priority = 1000)
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         EntityVec3dUtils.list.clear();
      }
   }
}
