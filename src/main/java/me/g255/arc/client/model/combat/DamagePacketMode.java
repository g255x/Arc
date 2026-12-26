package me.g255.arc.client.model.combat;

public enum DamagePacketMode {
   Damage,
   Packet;

   private static final DamagePacketMode[] nextPacket = createPacket37();

   private static DamagePacketMode[] createPacket37() {
      return new DamagePacketMode[]{Damage, Packet};
   }
}
