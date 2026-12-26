package me.g255.arc.client.utils.chat;

import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;

public class NotificationUtils {
   public final Stopwatch stopwatch;
   public final String text;
   public final int lastChat;
   public double firstChat;
   public boolean nextIsChat;
   public boolean nextIsTimestamp;
   public static boolean otherIsTimestamp;

   public NotificationUtils(String str, int timestamp46) {
      this.stopwatch = new StopwatchImpl();
      this.text = str;
      this.lastChat = timestamp46;
   }
}
