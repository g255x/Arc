package me.g255.arc.client.handler;

import net.minecraft.entity.Entity;
import me.g255.arc.client.api.MixinAccessorMarker;
import me.g255.arc.client.model.world.EntityInteractType;

@MixinAccessorMarker
public interface EntityHandler {
   Entity computePacket();

   EntityInteractType createPacket();

   boolean isPacket();

   void createPacket2();
}
