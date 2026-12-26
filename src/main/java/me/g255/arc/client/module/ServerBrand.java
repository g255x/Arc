package me.g255.arc.client.module;

public class ServerBrand extends DrawRenderModule {
   public ServerBrand() {
      super("ServerBrand", "");
   }

   @Override
   public void onPreRender() {
      this.text = "Brand §f" + client.player.networkHandler.getBrand();
      super.onPreRender();
   }
}
