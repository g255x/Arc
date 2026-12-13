package me.g255.arc.client.utils.player;

import java.util.Iterator;
import java.util.function.Predicate;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import me.g255.arc.client.Mc;
import me.g255.arc.client.model.player.SwapMode;

/**
 * 换槽工具（与 OpenHachimi 原文保持一致）。
 *
 * <p>之前在这里叠过一层"记录槽位 / 串行化 / 兜底复原"的补丁，结果反而让
 * 1000 多处调用的换槽行为偏离了上游基线——上游同样的代码是正常的，
 * 所以这层补丁全部撤掉，只保留必要的空值保护。
 */
public class StackSlotHelper {
   public ItemStack stack;
   Item item;
   SwapMode swapMode;
   Predicate predicate;
   Slot slot;
   int f = -1;
   int g = -1;
   public static boolean a;

   public StackSlotHelper(Predicate predicate2, SwapMode swapMode2) {
      this.swapMode = swapMode2;
      this.predicate = predicate2;
   }

   public StackSlotHelper(Item item2, SwapMode swapMode2) {
      this.item = item2;
      this.swapMode = swapMode2;
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (you have the rights to distribute it!)
   public StackSlotHelper LK() {
      switch (UnidentifiedHelper6.a[this.swapMode.ordinal()]) {
         case 1:
            this.g = this.LS();
            break;
         case 2:
            this.f = this.LQ();
            break;
         case 3:
            this.slot = this.LR();
      }

      return this;
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (you have the rights to distribute it!)
   public boolean LL() {
      switch (UnidentifiedHelper6.a[this.swapMode.ordinal()]) {
         case 1:
            boolean flag;
            if (this.g != -1) {
               flag = true;
            } else {
               flag = false;
            }

            return flag;
         case 2:
            boolean flag2;
            if (this.f != -1) {
               flag2 = true;
            } else {
               flag2 = false;
            }

            return flag2;
         case 3:
            boolean flag3;
            if (this.slot != null) {
               flag3 = true;
            } else {
               flag3 = false;
            }

            return flag3;
         default:
            return false;
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (you have the rights to distribute it!)
   public int LM() {
      return switch (UnidentifiedHelper6.a[this.swapMode.ordinal()]) {
         case 1 -> this.g;
         case 2 -> this.f;
         case 3 -> this.slot.id;
         default -> throw a();
      };
   }

   public int LN() {
      int n = this.LM();
      int n2;
      if (n < 9 && this.swapMode != SwapMode.Screen) {
         n2 = n + 36;
      } else {
         n2 = n;
      }

      return n2;
   }

   public void LO(int n) {
      // 唯一保留的保护：进服/切服瞬间 player 可能为 null
      if (Mc.client.player == null) {
         return;
      }

      int n2 = this.LM();
      if (n2 != -1) {
         this.swapMode.er().ba(n2, n);
      }
   }

   public void LP(int n) {
      if (Mc.client.player == null) {
         return;
      }

      int n2 = this.LM();
      if (n2 != -1) {
         this.swapMode.er().bb(n2, n);
      }
   }

   /**
    * 强制换回。
    *
    * <p>{@link #LP} 会重新解析槽位：如果 LO 之后物品被消耗完（塞锚、放方块都常见），
    * {@code LM()} 变成 -1，LP 就静默什么都不做——物品于是留在错误格子，也就是
    * "塞锚之后不复原"的根因。这里改用调用方在 LO 之前记下的槽位原样点回去
    * （SWAP 点击是对合操作，同一组参数点第二次就是还原）。
    */
   public void forceRestore(int itemSlot, int hotbar) {
      if (Mc.client.player == null || itemSlot < 0) {
         return;
      }

      try {
         if (itemSlot < Mc.client.player.currentScreenHandler.slots.size()) {
            this.swapMode.er().bb(itemSlot, hotbar);
         }
      } catch (Throwable ignored) {
      }
   }

   public int LQ() {
      int n = 0;

      do {
         PlayerInventory temp = Mc.client.player.getInventory();
         int n2 = n;
         ItemStack stack2 = temp.getStack(n2);
         if (this.predicate == null) {
            if (stack2.getItem().equals(this.item)) {
               this.stack = stack2;
               return n;
            }
         } else if (this.predicate.test(stack2)) {
            this.stack = stack2;
            return n;
         }
      } while (++n < 9);

      return -1;
   }

   public Slot LR() {
      Iterator iterator2 = Mc.client.player.currentScreenHandler.slots.iterator();

      while (iterator2.hasNext()) {
         Slot slot2 = (Slot)iterator2.next();
         ItemStack stack2 = slot2.getStack();
         if (this.predicate == null) {
            if (stack2.getItem().equals(this.item)) {
               this.stack = stack2;
               return slot2;
            }
         } else if (this.predicate.test(stack2)) {
            this.stack = stack2;
            return slot2;
         }
      }

      return null;
   }

   public int LS() {
      int n = 0;

      do {
         PlayerInventory temp = Mc.client.player.getInventory();
         int n2 = n;
         ItemStack stack2 = temp.getStack(n2);
         if (this.predicate == null) {
            if (stack2.getItem().equals(this.item)) {
               this.stack = stack2;
               return n;
            }
         } else if (this.predicate.test(stack2)) {
            this.stack = stack2;
            return n;
         }
      } while (++n < 36);

      return -1;
   }

   private static MatchException a() {
      return new MatchException(null, null);
   }
}
