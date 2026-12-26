package me.g255.arc.client.event;

import net.minecraft.client.gui.hud.ChatHudLine.Visible;

public class InitEvent extends Event {
   private final Visible visible;
   private final double newEvent;

   public InitEvent(Visible visible2, double event163) {
      this.visible = visible2;
      this.newEvent = event163;
   }

   public Visible getVisible() {
      return this.visible;
   }

   public double computeEvent12() {
      return this.newEvent;
   }
}
