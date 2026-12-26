package me.g255.arc.client.module.misc;

import me.g255.arc.client.event.render.RenderEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Module2 extends ClientModule {
   private static final long module55 = 0L;
   private static final String module56 = null;

   public Module2() {
      super(module56, "", ModuleCategory.MOVEMENT25);
   }

   @EventListener
   public void onRender(RenderEvent renderEvent) {
   }

   @Override
   protected void onDisable() {
   }
}
