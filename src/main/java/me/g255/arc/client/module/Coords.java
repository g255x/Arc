package me.g255.arc.client.module;

import net.minecraft.world.World;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;

public class Coords extends DrawRenderModule {
   public Coords() {
      super("Coords", "");
   }

   Setting postEffect = this.registerSetting(new BooleanSetting("NetherCoords", "Displays nether coordinates", true));

   @Override
   public void onPreRender() {
      double setting365 = client.player.getX();
      double setting366 = client.player.getY();
      double setting367 = client.player.getZ();
      Coords setting368;
      String setting369;
      Object[] setting370;
      Object[] setting371;
      byte player10;
      String player11;
      if (client.world.getRegistryKey() == World.NETHER) {
         setting368 = this;
         String str = (Boolean)this.postEffect.getValue() ? "§7[§f%s, %s§7]" : "";
         setting369 = "XYZ §f%s, %s, %s " + str;
         setting370 = new Object[]{module12.format(setting365), module12.format(setting366), module12.format(setting367), null, null};
         double tempWorld = setting365 * 8.0;
         setting370[3] = module12.format(tempWorld);
         setting371 = setting370;
         player10 = 4;
         double newWorld = setting367 * 8.0;
         player11 = module12.format(newWorld);
      } else {
         setting368 = this;
         String firstText = (Boolean)this.postEffect.getValue() ? "§7[§f%s, %s§7]" : "";
         setting369 = "XYZ §f%s, %s, %s " + firstText;
         setting370 = new Object[]{module12.format(setting365), module12.format(setting366), module12.format(setting367), null, null};
         double amount76 = setting365 / 8.0;
         setting370[3] = module12.format(amount76);
         setting371 = setting370;
         player10 = 4;
         double amount77 = setting367 / 8.0;
         player11 = module12.format(amount77);
      }

      setting371[player10] = player11;
      Object[] value91 = setting370;
      setting368.text = String.format(setting369, value91);
      super.onPreRender();
   }
}
