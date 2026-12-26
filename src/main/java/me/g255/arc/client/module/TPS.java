package me.g255.arc.client.module;

import java.text.DecimalFormat;
import me.g255.arc.client.manager.Managers;

public class TPS extends DrawRenderModule {
   public TPS() {
      super("TPS", "");
   }

   private final DecimalFormat decimalFormat = new DecimalFormat("0.0#");

   @Override
   public void onPreRender() {
      float entity126 = Managers.entityManager.computeIndex10();
      float entity127 = Managers.entityManager.computeEvent96();
      Object[] entity128 = new Object[2];
      double entity129 = entity126;
      entity128[0] = this.decimalFormat.format(entity129) + (Managers.entityManager.isIndex3() ? "" : "*");
      double entity130 = entity127;
      entity128[1] = this.decimalFormat.format(entity130);
      Object[] entity131 = entity128;
      this.text = String.format("TPS §f%s §7[§f%s§7]", entity131);
      super.onPreRender();
   }
}
