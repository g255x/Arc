package me.g255.arc.client.module;

import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.exploit.FastLatency;

public class Ping extends DrawRenderModule {
   public Ping() {
      super("Ping", "");
   }

   @Override
   public void adb() {
      int n = FastLatency.Ov().awg() ? (int)FastLatency.Ov().Oz() : Managers.serverManager.iS();
      Object[] objs = new Object[]{n};
      this.text = String.format("Ping §f%dms", objs);
      super.adb();
   }
}
