package me.g255.arc.client.utils;

import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;

public class SprintPacketModeSwitchMap {
   public static final int[] packet4 = new int[Mode.values().length];

   static {
      try {
         packet4[Mode.START_SPRINTING.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         packet4[Mode.STOP_SPRINTING.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         packet4[Mode.PRESS_SHIFT_KEY.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         packet4[Mode.RELEASE_SHIFT_KEY.ordinal()] = 4;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
