package me.g255.arc.client.model.network;

public enum GodModePacketPortalMode {
   PACKET,
   PORTAL;

   private static final GodModePacketPortalMode[] newPacket = createPacket22();

   private static GodModePacketPortalMode[] createPacket22() {
      return new GodModePacketPortalMode[]{PACKET, PORTAL};
   }
}
