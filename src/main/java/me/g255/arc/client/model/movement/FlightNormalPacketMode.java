package me.g255.arc.client.model.movement;

public enum FlightNormalPacketMode {
   NORMAL,
   PACKET,
   targetPACKET;

   private static final FlightNormalPacketMode[] prevPacket = createPacket25();

   private static FlightNormalPacketMode[] createPacket25() {
      return new FlightNormalPacketMode[]{NORMAL, PACKET, targetPACKET};
   }
}
