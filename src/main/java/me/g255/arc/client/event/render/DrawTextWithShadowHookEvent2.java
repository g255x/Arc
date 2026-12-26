package me.g255.arc.client.event.render;

import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class DrawTextWithShadowHookEvent2 extends Event {
   private final Visible visible;
   private double event52;
   private boolean isEvent102;
   public static boolean isEvent103;

   public DrawTextWithShadowHookEvent2(Visible visible2) {
      this.visible = visible2;
   }

   public double getEvent17() {
      return this.event52;
   }

   public void computeEvent18(double event225) {
      this.event52 = event225;
   }

   public void computeValue(boolean isFlag82) {
      this.isEvent102 = isFlag82;
   }

   public Visible getVisible() {
      return this.visible;
   }

   public boolean isFlag20() {
      return this.isEvent102;
   }
}
