package me.g255.arc.client.utils;

import org.jetbrains.annotations.NotNull;

public class ConcurrentLinkedDeque extends java.util.concurrent.ConcurrentLinkedDeque {
   private final int movement17 = 20;
   public static boolean nextIsMovement;

   @Override
   public boolean add(@NotNull Object movement105) {
      boolean isMovement9 = super.add(movement105);

      while (isMovement9 && this.size() > this.movement17) {
         super.remove();
      }

      return isMovement9;
   }

   @Override
   public void addFirst(@NotNull Object movement106) {
      super.addFirst(movement106);

      while (this.size() > this.movement17) {
         super.removeLast();
      }
   }

   public int getIndex2() {
      return this.movement17;
   }
}
