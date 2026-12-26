package me.g255.arc.client.model.movement;

public enum NoFallAntiLimitMode {
   prevPACKET,
   LIMIT,
   PACKET,
   STRICT,
   currentPACKET,
   GRIM_JUMP,
   GRIM_LATEST;

   private static final NoFallAntiLimitMode[] currentPacket = createPacket36();

   private static NoFallAntiLimitMode[] createPacket36() {
      return new NoFallAntiLimitMode[]{prevPACKET, LIMIT, PACKET, STRICT, currentPACKET, GRIM_JUMP, GRIM_LATEST};
   }
}
