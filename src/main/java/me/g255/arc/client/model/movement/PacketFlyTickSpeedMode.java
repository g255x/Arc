package me.g255.arc.client.model.movement;

public enum PacketFlyTickSpeedMode {
   oldPACKET,
   SPEED,
   PACKET2,
   PACKET3;

   private static final PacketFlyTickSpeedMode[] tempPacket = createPacket35();

   private static PacketFlyTickSpeedMode[] createPacket35() {
      return new PacketFlyTickSpeedMode[]{oldPACKET, SPEED, PACKET2, PACKET3};
   }
}
