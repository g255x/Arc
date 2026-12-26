package me.g255.arc.client.event.world;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class InteractBlockEvent extends Event {
   private final ClientPlayerEntity player;
   private final Hand hand;
   private final BlockHitResult blockHitResult;
   public static boolean isEvent143;

   public InteractBlockEvent(ClientPlayerEntity event292, Hand event293, BlockHitResult blockHitResult2) {
      this.player = event292;
      this.hand = event293;
      this.blockHitResult = blockHitResult2;
   }

   public ClientPlayerEntity getPlayer() {
      return this.player;
   }

   public Hand getHand() {
      return this.hand;
   }

   public BlockHitResult getBlockHitResult() {
      return this.blockHitResult;
   }
}
