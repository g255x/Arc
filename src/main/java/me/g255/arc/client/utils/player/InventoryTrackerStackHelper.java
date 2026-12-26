package me.g255.arc.client.utils.player;

import net.minecraft.item.ItemStack;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;

public class InventoryTrackerStackHelper {
   private final ItemStack[] stacks;
   private final int targetSlot;
   private final int prevSlot;
   private final Stopwatch stopwatch = new StopwatchImpl();
   public static boolean nextIsSlot;

   public InventoryTrackerStackHelper(ItemStack[] stacks2, int slot580, int slot581) {
      this.stacks = stacks2;
      this.targetSlot = slot580;
      this.prevSlot = slot581;
   }

   public void createSlot3(int slot582, short slot583, int slot584) {
      long slot585 = ((long)slot582 << 32 | (long)slot583 << 48 >>> 32 | (long)slot584 << 48 >>> 48) ^ 96190761548628L ^ 76836392300344L;
      int slot586 = (int)((((long)slot582 << 32 | (long)slot583 << 48 >>> 32 | (long)slot584 << 48 >>> 48) ^ 96190761548628L ^ 76836392300344L) >>> 32);
      int slot587 = (int)((((long)slot582 << 32 | (long)slot583 << 48 >>> 32 | (long)slot584 << 48 >>> 48) ^ 96190761548628L ^ 76836392300344L) << 32 >>> 40);
      int slot588 = (int)(slot585 << 56 >>> 56);
      this.stopwatch.resetStopwatch(slot586, slot587, (byte)slot588);
   }

   public boolean isTimestamp() {
      return this.stopwatch.hasElapsed(300);
   }

   public ItemStack getTimestamp(int timestamp48) {
      return this.stacks[timestamp48];
   }

   public int getTimestamp2() {
      return this.targetSlot;
   }

   public int getItemStack() {
      return this.prevSlot;
   }
}
