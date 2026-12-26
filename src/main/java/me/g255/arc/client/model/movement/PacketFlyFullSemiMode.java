package me.g255.arc.client.model.movement;

public enum PacketFlyFullSemiMode {
   lastPACKET,
   firstPACKET,
   tempPACKET;

   private static final PacketFlyFullSemiMode[] lastPacket = createPacket29();

   private static PacketFlyFullSemiMode[] createPacket29() {
      return new PacketFlyFullSemiMode[]{lastPACKET, firstPACKET, tempPACKET};
   }
}
