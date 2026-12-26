package me.g255.arc.client.module;

public class Durability extends DrawRenderModule {
   public Durability() {
      super("Durability", "");
   }

   @Override
   public void onPreRender() {
      int module289 = client.player.getMainHandStack().getMaxDamage();
      int module290 = client.player.getMainHandStack().getDamage();
      this.text = "Durability §f" + (module289 - module290);
      super.onPreRender();
   }
}
