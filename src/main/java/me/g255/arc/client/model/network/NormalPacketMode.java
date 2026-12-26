package me.g255.arc.client.model.network;

public enum NormalPacketMode {
   NORMAL,
   PACKET,
   SOUND_PACKET;

   private static final NormalPacketMode[] oldPacket = createPacket72();

   private static NormalPacketMode[] createPacket72() {
      return new NormalPacketMode[]{NORMAL, PACKET, SOUND_PACKET};
   }
}
