package me.g255.arc.client.event;

import net.minecraft.util.StringHelper;
import org.apache.commons.lang3.StringUtils;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class UnknownEvent10 extends Event {
   private final String text;

   public UnknownEvent10(String str) {
      this.text = str;
   }

   public String getEvent48() {
      return this.getEvent49(this.text);
   }

   private String getEvent49(String str) {
      return StringHelper.truncateChat(StringUtils.normalizeSpace(str.trim()));
   }
}
