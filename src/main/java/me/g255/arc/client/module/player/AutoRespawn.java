package me.g255.arc.client.module.player;

import net.minecraft.client.gui.screen.DeathScreen;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.SetScreenEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoRespawn extends ClientModule {
   private boolean a;
   public static boolean dq;

   public AutoRespawn() {
      super("AutoRespawn", "Respawns automatically after a death", ModuleCategory.PLAYER);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.PRE && this.a && client.player.isDead()) {
         client.player.requestRespawn();
         this.a = false;
      }
   }

   @EventListener
   public void onSetScreen(SetScreenEvent setScreenEvent) {
      if (setScreenEvent.getScreen() instanceof DeathScreen) {
         this.a = true;
      }
   }
}
