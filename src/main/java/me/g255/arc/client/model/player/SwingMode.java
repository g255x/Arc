package me.g255.arc.client.model.player;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.util.Hand;
import me.g255.arc.client.Mc;

public enum SwingMode {
   Normal {
      public static boolean targetIsPacket;

      @Override
      public void swingHand(Hand packet73) {
         Mc.client.player.swingHand(packet73);
      }
   },
   Packet {
      public static boolean nextIsPacket;

      @Override
      public void swingHand(Hand packet74) {
         ClientPlayNetworkHandler packet75 = Mc.client.getNetworkHandler();
         HandSwingC2SPacket packet76 = new HandSwingC2SPacket(packet74);
         packet75.sendPacket((Packet)packet76);
      }
   },
   Render {
      @Override
      public void swingHand(Hand packet77) {
         Mc.client.player.swingHand(packet77, false);
      }
   },
   PACKET5 {
      public static boolean otherIsPacket;

      @Override
      public void swingHand(Hand packet78) {
      }
   };

   private static final SwingMode[] packet3 = createPacket44();

   public abstract void swingHand(Hand packet79);

   private static SwingMode[] createPacket44() {
      return new SwingMode[]{Normal, Packet, Render, PACKET5};
   }
}
