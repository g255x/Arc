package me.g255.arc.client.event.player;

import java.util.UUID;
import net.minecraft.text.Text;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class GetPlayerNameEvent extends Event {
   private final UUID event35;
   private Text text;

   public GetPlayerNameEvent(Text event196, UUID event197) {
      this.text = event196;
      this.event35 = event197;
   }

   public Text getText() {
      return this.text;
   }

   public void setText(Text event198) {
      this.text = event198;
   }

   public UUID getUuid() {
      return this.event35;
   }
}
