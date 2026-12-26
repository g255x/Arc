package me.g255.arc.client.module.movement;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Box;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.model.movement.KeyBindingResetAccess;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Parkour extends ClientModule {
   private boolean isModule57;

   public Parkour() {
      super("Parkour", "Automatically jumps at the edge of blocks", ModuleCategory.MOVEMENT);
   }

   @Override
   public void enable() {
      super.enable();
      if (this.isModule57) {
         this.isModule57 = false;
         ((KeyBindingResetAccess)client.options.jumpKey).setKey();
      }
   }

   @EventListener
   public void setEvent8(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (client.player.isOnGround() && !client.player.isSneaking()) {
         ClientPlayerEntity event1200 = client.player;
         ClientWorld event1201 = client.world;
         Box box = event1200.getBoundingBox().offset(0.0, -0.5, 0.0).expand(-0.001, 0.0, -0.001);
         if (event1201.isSpaceEmpty(box)) {
            client.options.jumpKey.setPressed(true);
            this.isModule57 = true;
            return;
         }
      }

      if (this.isModule57) {
         this.isModule57 = false;
         ((KeyBindingResetAccess)client.options.jumpKey).setKey();
      }
   }
}
