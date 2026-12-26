package me.g255.arc.client.model.chat;

public enum NotificationLeftRightMode {
   CHAT,
   Right,
   Middle,
   otherCHAT;

   private static final NotificationLeftRightMode[] chat = createChat12();

   private static NotificationLeftRightMode[] createChat12() {
      return new NotificationLeftRightMode[]{CHAT, Right, Middle, otherCHAT};
   }
}
