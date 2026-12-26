package me.g255.arc.client.utils;

import net.minecraft.client.gui.screen.Screen;
import me.g255.arc.client.Mc;

public class AccountScreenUtils {
   public static void setWidget12(Screen screen) {
      try {
         Class accountScreen = Class.forName("ru.vidtu.ias.screen.AccountScreen");
         Mc.client.setScreen((Screen)accountScreen.getConstructor(Screen.class).newInstance(screen));
      } catch (ReflectiveOperationException exception) {
         exception.printStackTrace();
      }
   }
}
