package me.g255.arc.client.mixin;

import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerPositionLookS2CPacket.class)
public interface PlayerPositionLookS2CPacketMixin {
   @Accessor("yaw")
   @Mutable
   void setYaw(float packet66);

   @Accessor("pitch")
   @Mutable
   void setPitch(float packet67);
}
