package me.g255.arc.client.event.network;

import net.minecraft.text.Text;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class AddMessageEvent extends Event {
   private Text text;

   public AddMessageEvent(Text event182) {
      this.text = event182;
   }

   public Text getText() {
      return this.text;
   }

   public void setText(Text event183) {
      this.text = event183;
   }
}
