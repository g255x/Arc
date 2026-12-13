package me.g255.arc.client.manager;

import me.g255.arc.client.event.OnInitFinishedEvent;
import me.g255.arc.client.utils.render.FontLoader;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class UnidentifiedHelper3 {
   public UnidentifiedHelper3() {
      EventBusImpl.INSTANCE.rD(this);
   }

   @EventListener
   public void onOnInitFinished(OnInitFinishedEvent onInitFinishedEvent) {
      FontLoader.aor();
   }
}
