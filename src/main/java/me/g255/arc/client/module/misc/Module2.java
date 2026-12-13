package me.g255.arc.client.module.misc;

import me.g255.arc.client.event.render.RenderEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Module2 extends ClientModule {
   private static final long a = 0L;
   private static final String b = null;

   public Module2() {
      super(b, "", ModuleCategory.MISC);
   }

   @EventListener
   public void onRender(RenderEvent renderEvent) {
   }

   @Override
   protected void awd() {
   }
}
