package me.g255.arc.client.module;

import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.exploit.FastLatency;

public class Ping extends DrawRenderModule {
   public Ping() {
      super("Ping", "");
   }

   @Override
   public void onPreRender() {
      int module334 = FastLatency.createEvent26().isEnabled() ? (int)FastLatency.createEvent26().createEvent27() : Managers.serverManager.computeFile();
      Object[] module335 = new Object[]{module334};
      this.text = String.format("Ping §f%dms", module335);
      super.onPreRender();
   }
}
