package me.g255.arc.client.event.player;

import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.Event;

public class SetCurrentHandEvent extends Event {
   private final Hand hand;
   public static boolean isEvent90;

   public SetCurrentHandEvent(Hand event212) {
      this.hand = event212;
   }

   public Hand getHand() {
      return this.hand;
   }

   public ItemStack computeEvent44() {
      Hand event213 = this.hand;
      return Mc.client.player.getStackInHand(event213);
   }
}
