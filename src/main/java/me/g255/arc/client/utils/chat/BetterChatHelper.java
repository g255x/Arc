package me.g255.arc.client.utils.chat;

import me.g255.arc.client.model.render.Easing;

public class BetterChatHelper {
   private final Easing easing;
   private double nextChat;
   private double targetChat;
   private float prevChat;
   private long currentChat;
   private boolean otherIsChat;

   public BetterChatHelper(double chat82, double chat83, float chat84, long chat85) {
      this(false, chat82, chat83, chat85, chat84);
   }

   public BetterChatHelper(boolean firstIsChat, double chat86, double chat87, long chat88, float chat89) {
      this(chat86, chat87, chat89, Easing.LINEAR);
   }

   public BetterChatHelper(double chat90, double chat91, float chat92, Easing easing2) {
      this.currentChat = 0L;
      this.nextChat = chat90;
      this.targetChat = chat91;
      this.prevChat = chat92;
      this.otherIsChat = false;
      this.easing = easing2;
   }

   public double getChat6() {
      return this.nextChat;
   }

   public void getValue74(double amount128) {
      this.nextChat = amount128;
   }

   public double getAmount36() {
      return this.targetChat;
   }

   public void getTimestamp12(double timestamp42) {
      this.targetChat = timestamp42;
   }

   public boolean isTimestamp7() {
      return this.otherIsChat;
   }

   public void getTimestamp13() {
      double timestamp43 = System.currentTimeMillis() - this.getTimestamp14() * this.prevChat;
      this.currentChat = (long)timestamp43;
      this.otherIsChat = true;
   }

   public double getTimestamp14() {
      return this.easing.ease(this.getTimestamp15());
   }

   public double getTimestamp15() {
      double timestamp44;
      if (this.otherIsChat) {
         timestamp44 = this.getTimestamp17((float)(System.currentTimeMillis() - this.currentChat) / this.prevChat);
      } else {
         timestamp44 = this.getTimestamp17(1.0F - (float)(System.currentTimeMillis() - this.currentChat) / this.prevChat);
      }

      return timestamp44;
   }

   public double getTimestamp16() {
      return this.nextChat + (this.targetChat - this.nextChat) * this.getTimestamp14();
   }

   private double getTimestamp17(double timestamp45) {
      double amount129;
      if (timestamp45 < 0.0) {
         amount129 = 0.0;
      } else {
         amount129 = Math.min(timestamp45, 1.0);
      }

      return amount129;
   }

   public double getAmount37() {
      return this.prevChat;
   }

   public void getValue78(float amount130) {
      this.prevChat = amount130;
   }

   public boolean isFlag52() {
      boolean isFlag146;
      if ((this.isTimestamp7() || this.getTimestamp14() != 0.0) && (!this.isTimestamp7() || this.getTimestamp14() != 1.0)) {
         isFlag146 = false;
      } else {
         isFlag146 = true;
      }

      return isFlag146;
   }
}
