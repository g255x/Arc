package me.g255.arc.client.model.combat;

public enum CriticalsPacketPacketStrictMode {
   PACKET,
   PACKET_STRICT,
   RIGID,
   VANILLA,
   otherPACKET,
   GRIM_V3,
   LOW_HOP;

   private static final CriticalsPacketPacketStrictMode[] otherPacket = createPacket26();

   private static CriticalsPacketPacketStrictMode[] createPacket26() {
      return new CriticalsPacketPacketStrictMode[]{PACKET, PACKET_STRICT, RIGID, VANILLA, otherPACKET, GRIM_V3, LOW_HOP};
   }
}
