package me.g255.arc.client.model.player;

public enum SwingMainhandOffhandMode {
   MAINHAND,
   OFFHAND,
   PACKET4,
   PACKET;

   private static final SwingMainhandOffhandMode[] packet2 = createPacket43();

   private static SwingMainhandOffhandMode[] createPacket43() {
      return new SwingMainhandOffhandMode[]{MAINHAND, OFFHAND, PACKET4, PACKET};
   }
}
