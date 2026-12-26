package me.g255.arc.client.model.movement;

public enum PacketFlyOption {
   FACTOR,
   newPACKET,
   SETBACK;

   private static final PacketFlyOption[] firstPacket = createPacket6();

   private static PacketFlyOption[] createPacket6() {
      return new PacketFlyOption[]{FACTOR, newPACKET, SETBACK};
   }
}
