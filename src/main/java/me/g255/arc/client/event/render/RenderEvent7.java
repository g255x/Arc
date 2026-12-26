package me.g255.arc.client.event.render;

import net.minecraft.entity.ItemEntity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class RenderEvent7 extends Event {
   private final ItemEntity itemEntity;
   public static boolean isEvent121;

   public RenderEvent7(ItemEntity itemEntity2) {
      this.itemEntity = itemEntity2;
   }

   public ItemEntity getItemEntity() {
      return this.itemEntity;
   }
}
