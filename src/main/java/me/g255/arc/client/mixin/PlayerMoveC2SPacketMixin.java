package me.g255.arc.client.mixin;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerMoveC2SPacket.class)
public interface PlayerMoveC2SPacketMixin {
   @Accessor("onGround")
   @Mutable
   void hookSetOnGround(boolean oldIsPacket);

   @Accessor("x")
   @Mutable
   void hookSetX(double packet65);

   @Accessor("y")
   @Mutable
   void hookSetY(double yaw9);

   @Accessor("z")
   @Mutable
   void hookSetZ(double yaw10);

   @Accessor("yaw")
   @Mutable
   void hookSetYaw(float yaw11);

   @Accessor("pitch")
   @Mutable
   void hookSetPitch(float yaw12);
}
