package me.g255.arc.client.mixin;

import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityVelocityUpdateS2CPacket.class)
public interface EntityVelocityUpdateS2CPacketMixin {
   @Accessor("velocityX")
   @Mutable
   void setVelocityX(int packet58);

   @Accessor("velocityY")
   @Mutable
   void setVelocityY(int packet59);

   @Accessor("velocityZ")
   @Mutable
   void setVelocityZ(int velocity5);
}
