package me.g255.arc.client.module.player;

import net.minecraft.client.gui.screen.DeathScreen;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.SetScreenEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoRespawn extends ClientModule {
   private boolean isModule67;
   public static boolean isModule68;

   public AutoRespawn() {
      super("AutoRespawn", "Respawns automatically after a death", ModuleCategory.PLAYER);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT && this.isModule67 && client.player.isDead()) {
         client.player.requestRespawn();
         this.isModule67 = false;
      }
   }

   @EventListener
   public void onSetScreen(SetScreenEvent setScreenEvent) {
      if (setScreenEvent.getScreen() instanceof DeathScreen) {
         this.isModule67 = true;
      }
   }
}
