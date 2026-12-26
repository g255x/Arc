package me.g255.arc.client.module;

import java.awt.Color;
import java.util.function.Supplier;
import me.g255.arc.client.event.network.VisitFormatted_1Event;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ColorHelper extends Module3 {
   private static ColorHelper INSTANCE;
   Setting booleanSetting1 = this.registerSetting(new BooleanSetting("Friends", "Allows friend system to function", true));
   Setting booleanSetting2 = this.registerSetting(new BooleanSetting("AddNotify", "Notifies players when you add them as a friend", false, this::isBooleanSetting2Visible));
   Setting colorSetting1 = this.registerSetting(createColorSetting("FriendsColor", "The color for friends in the client", createChat(), this::isColorSetting1Visible));

   public ColorHelper() {
      super("Socials", "The client socials system", ModuleCategory.CLIENT);
      INSTANCE = this;
   }

   public static ColorHelper createFriend4() {
      return INSTANCE;
   }

   @EventListener
   public void onVisitFormatted_1(VisitFormatted_1Event visitFormatted1Event) {
      visitFormatted1Event.getEvent14(this.computeSetting35());
   }

   public boolean isSetting49() {
      return (Boolean)this.booleanSetting1.getValue();
   }

   public boolean isSetting48() {
      return (Boolean)this.booleanSetting2.getValue();
   }

   public Color computeSetting34() {
      return (Color)this.colorSetting1.getValue();
   }

   public int computeSetting35() {
      return this.computeSetting34().getRGB();
   }

   private Boolean isColorSetting1Visible() {
      return (Boolean)this.booleanSetting1.getValue();
   }

   private Boolean isBooleanSetting2Visible() {
      return (Boolean)this.booleanSetting1.getValue();
   }

   private static ColorSetting createColorSetting(String str, String setting259, Color color, Supplier supplier) {
      return new ColorSetting(str, setting259, color, false, false, supplier);
   }

   private static Color createChat() {
      return new Color(-10027009);
   }
}
