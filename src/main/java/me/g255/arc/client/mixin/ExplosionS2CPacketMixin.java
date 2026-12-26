package me.g255.arc.client.mixin;

import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ExplosionS2CPacket.class)
public interface ExplosionS2CPacketMixin {
   @Accessor("playerVelocityX")
   @Mutable
   void setPlayerVelocityX(float packet60);

   @Accessor("playerVelocityY")
   @Mutable
   void setPlayerVelocityY(float packet61);

   @Accessor("playerVelocityZ")
   @Mutable
   void setPlayerVelocityZ(float velocity6);
}
