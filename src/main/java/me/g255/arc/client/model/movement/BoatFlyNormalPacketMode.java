package me.g255.arc.client.model.movement;

public enum BoatFlyNormalPacketMode {
   NORMAL,
   PACKET,
   nextPACKET;

   private static final BoatFlyNormalPacketMode[] targetPacket = createPacket69();

   private static BoatFlyNormalPacketMode[] createPacket69() {
      return new BoatFlyNormalPacketMode[]{NORMAL, PACKET, nextPACKET};
   }
}
