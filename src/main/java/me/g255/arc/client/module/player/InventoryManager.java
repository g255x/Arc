package me.g255.arc.client.module.player;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.StackPotionContentsComponentManager;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ItemListSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.TickStopwatch;
import me.g255.arc.client.utils.player.NamedCounter;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class InventoryManager extends ClientModule {
   private static InventoryManager INSTANCE;
   private final TickStopwatch unidentifiedHelper22 = new TickStopwatch();
   Setting stack = this.registerSetting(new BooleanSetting("Stack", "Automatically sorts stacks in inventory", true));
   Setting kitMode = this.registerSetting(new BooleanSetting("KitMode", "Manage the items according to the kit", false));
   Setting sort = this.registerSetting(new BooleanSetting("Sort", "Automatically sorts stacks in inventory", false));
   Setting sortDelay = this.registerSetting(new NumberSetting("SortDelay", "The delay for dropping items", 0, 0, 20, this::isSortDelayVisible));
   Setting cleaner = this.registerSetting(new BooleanSetting("Cleaner", "Automatically cleans the player inventory", true));
   Setting rename = this.registerSetting(new BooleanSetting("Rename", "Items to drop", false, this::isRenameVisible));
   Setting hotbar = this.registerSetting(new BooleanSetting("Hotbar", "Cleans the hotbar inventory slots", true, this::isHotbarVisible));
   Setting cleanerDelay = this.registerSetting(new NumberSetting("CleanerDelay", "The delay between removing items from the inventory", 0, 0, 20, this::isCleanerDelayVisible));
   Setting blacklist = this.registerSetting(new ItemListSetting("Blacklist", "The items to throw"));
   Setting whiteList = this.registerSetting(new ItemListSetting("WhiteList", "The white list of items"));
   public static boolean isSetting81;

   public InventoryManager() {
      super("InventoryManager", "Automatically organizes your inventory", ModuleCategory.PLAYER);
      INSTANCE = this;
   }

   public static InventoryManager createSetting68() {
      return INSTANCE;
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT && client.player.currentScreenHandler.syncId == client.player.playerScreenHandler.syncId) {
         if (this.unidentifiedHelper22.hasElapsed((Number)this.cleanerDelay.getValue()) && (Boolean)this.cleaner.getValue()) {
            HashMap hashMap = null;
            if ((Boolean)this.kitMode.getValue()) {
               hashMap = new HashMap();
               createItemStack7(hashMap);
            }

            if (this.isSlot11(hashMap)) {
               return;
            }
         }

         if (this.unidentifiedHelper22.hasElapsed((Number)this.sortDelay.getValue()) && (!(Boolean)this.stack.getValue() || !this.isSlot10()) && (Boolean)this.sort.getValue()) {
            if (!(Boolean)this.kitMode.getValue()) {
               int slot459 = 9;

               do {
                  PlayerInventory slot460 = client.player.getInventory();
                  int slot461 = slot459;
                  int slot462 = Item.getRawId(slot460.getStack(slot461).getItem());
                  slot460 = client.player.getInventory();
                  int slot463 = slot459;
                  if (slot460.getStack(slot463).isEmpty()) {
                     slot462 = 114514;
                  }

                  int slot464 = this.computeSlot21(slot459, slot462);
                  if (slot464 < slot462) {
                     for (int slot465 = 35; slot465 > slot459; slot465--) {
                        slot460 = client.player.getInventory();
                        int slot466 = slot465;
                        ItemStack slot467 = slot460.getStack(slot466);
                        if (!slot467.isEmpty() && Item.getRawId(slot467.getItem()) == slot464) {
                           this.getWidget12(slot459, slot465);
                           this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                           return;
                        }
                     }
                  }
               } while (++slot459 < 36);
            } else {
               ItemStack[] stacks = new ItemStack[36];
               NamedCounter[] unidentifiedUtils6s = new NamedCounter[36];
               NamedCounter[] unidentifiedUtils6s2 = new NamedCounter[36];
               int slot468 = 0;

               do {
                  PlayerInventory playerInventory = client.player.getInventory();
                  int slot469 = slot468;
                  ItemStack slot470 = playerInventory.getStack(slot469);
                  stacks[slot468] = slot470;
                  unidentifiedUtils6s[slot468] = !slot470.isEmpty() ? StackPotionContentsComponentManager.computeIndex2(slot470) : null;
                  HashMap slot471 = StackPotionContentsComponentManager.setting20;
                  Integer integer = slot468;
                  unidentifiedUtils6s2[slot468] = (NamedCounter)slot471.get(integer);
               } while (++slot468 < 36);

               slot468 = 0;

               do {
                  NamedCounter unidentifiedUtils6 = unidentifiedUtils6s2[slot468];
                  NamedCounter unidentifiedUtils62 = unidentifiedUtils6s[slot468];
                  if (unidentifiedUtils6 != null) {
                     if (unidentifiedUtils62 != null) {
                        String str = unidentifiedUtils62.text;
                        if (unidentifiedUtils6.text.equals(str)) {
                           continue;
                        }
                     }

                     int itemStack47 = 0;

                     do {
                        if (!stacks[itemStack47].isEmpty()) {
                           NamedCounter unidentifiedUtils63 = unidentifiedUtils6s[itemStack47];
                           if (unidentifiedUtils63 != null) {
                              NamedCounter unidentifiedUtils64 = unidentifiedUtils6s2[itemStack47];
                              if (unidentifiedUtils64 != null) {
                                 String itemStack48 = unidentifiedUtils63.text;
                                 if (unidentifiedUtils64.text.equals(itemStack48)) {
                                    continue;
                                 }
                              }

                              String newText = unidentifiedUtils63.text;
                              if (unidentifiedUtils6.text.equals(newText)) {
                                 this.getWidget12(slot468, itemStack47);
                                 this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                                 return;
                              }
                           }
                        }
                     } while (++itemStack47 < 36);
                  }
               } while (++slot468 < 36);
            }
         }
      }
   }

   private boolean isSlot10() {
      for (int slot472 = 9; slot472 < 36; slot472++) {
         PlayerInventory slot473 = client.player.getInventory();
         int slot474 = slot472;
         ItemStack slot475 = slot473.getStack(slot474);
         if (!slot475.isEmpty() && slot475.isStackable() && slot475.getCount() != slot475.getMaxCount()) {
            for (int slot476 = 35; slot476 >= 9; slot476--) {
               if (slot472 != slot476) {
                  slot473 = client.player.getInventory();
                  int slot477 = slot476;
                  ItemStack slot478 = slot473.getStack(slot477);
                  if (slot478.getCount() != slot478.getMaxCount() && this.isWidget8(slot475, slot478)) {
                     this.getWidget12(slot472, slot476);
                     this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private boolean isSlot11(Map map) {
      List list = (List)this.whiteList.getValue();
      List slot479 = (List)this.blacklist.getValue();
      boolean isSlot36 = (Boolean)this.rename.getValue();
      boolean isSlot37 = (Boolean)this.kitMode.getValue();
      byte slot480;
      if ((Boolean)this.hotbar.getValue()) {
         slot480 = 0;
      } else {
         slot480 = 9;
      }

      byte slot481 = slot480;

      for (int slot482 = 35; slot482 >= slot481; slot482--) {
         PlayerInventory slot483 = client.player.getInventory();
         int slot484 = slot482;
         ItemStack slot485 = slot483.getStack(slot484);
         if (!slot485.isEmpty()) {
            List slot486 = list;
            Item slot487 = slot485.getItem();
            if (!slot486.contains(slot487)) {
               if (isSlot36 && this.isItemStack6(slot485)) {
                  this.getWidget13(slot482);
                  this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                  return true;
               }

               if (isSlot37) {
                  NamedCounter unidentifiedUtils6 = StackPotionContentsComponentManager.computeIndex2(slot485);
                  if (unidentifiedUtils6 == null) {
                     this.getWidget13(slot482);
                     this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                     return true;
                  }

                  Integer integer = 0;
                  int itemStack49 = (Integer)map.getOrDefault(unidentifiedUtils6, integer);
                  if (itemStack49 < 0 && (itemStack49 <= -slot485.getMaxCount() || slot485.getCount() <= Math.abs(itemStack49))) {
                     this.getWidget13(slot482);
                     this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                     return true;
                  }
               }

               List itemStack50 = slot479;
               Item itemStack51 = slot485.getItem();
               if (itemStack50.contains(itemStack51)) {
                  this.getWidget13(slot482);
                  this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static void createItemStack7(Map map) {
      HashMap hashMap = new HashMap();
      Iterator itemStack52 = StackPotionContentsComponentManager.setting20.values().iterator();
      int itemStack53;
      HashMap itemStack54;
      if (itemStack52.hasNext()) {
         while (true) {
            NamedCounter unidentifiedUtils6 = (NamedCounter)itemStack52.next();
            HashMap itemStack55 = hashMap;
            String itemStack56 = unidentifiedUtils6.text;
            Integer itemStack57 = unidentifiedUtils6.player5;
            BiFunction biFunction = new BiFunction() {
               @Override
               public Object apply(Object slot488, Object slot489) {
                  return new Integer(Integer.sum(((Integer)slot488).intValue(), ((Integer)slot489).intValue()));
               }
            };
            Integer integer = itemStack57;
            String str = itemStack56;
            itemStack55.merge(str, integer, biFunction);
            if (!itemStack52.hasNext()) {
               itemStack54 = new HashMap();
               itemStack53 = 0;
               ItemStack slot490 = client.player.getInventory().getStack(0);
               NamedCounter unidentifiedUtils62 = StackPotionContentsComponentManager.computeIndex2(slot490);
               if (unidentifiedUtils62 != null) {
                  itemStack55 = itemStack54;
                  itemStack56 = unidentifiedUtils62.text;
                  itemStack57 = slot490.getCount();
                  BiFunction biFunction2 = new BiFunction() {
                     @Override
                     public Object apply(Object slot491, Object slot492) {
                        return new Integer(Integer.sum(((Integer)slot491).intValue(), ((Integer)slot492).intValue()));
                     }
                  };
                  Integer integer2 = itemStack57;
                  String itemStack58 = itemStack56;
                  itemStack55.merge(itemStack58, integer2, biFunction2);
               }

               itemStack53++;
               break;
            }
         }
      } else {
         itemStack54 = new HashMap();
         itemStack53 = 0;
      }

      for (; itemStack53 < 41; itemStack53++) {
         PlayerInventory playerInventory = client.player.getInventory();
         int slot493 = itemStack53;
         ItemStack slot494 = playerInventory.getStack(slot493);
         NamedCounter unidentifiedUtils63 = StackPotionContentsComponentManager.computeIndex2(slot494);
         if (unidentifiedUtils63 != null) {
            HashMap slot495 = itemStack54;
            String slot496 = unidentifiedUtils63.text;
            Integer integer3 = slot494.getCount();
            BiFunction biFunction3 = new BiFunction() {
               @Override
               public Object apply(Object slot497, Object slot498) {
                  return new Integer(Integer.sum(((Integer)slot497).intValue(), ((Integer)slot498).intValue()));
               }
            };
            Integer integer4 = integer3;
            String slot499 = slot496;
            slot495.merge(slot499, integer4, biFunction3);
         }
      }

      for (int index205 = 0; index205 < 36; index205++) {
         PlayerInventory playerInventory2 = client.player.getInventory();
         int slot500 = index205;
         ItemStack slot501 = playerInventory2.getStack(slot500);
         if (!slot501.isEmpty()) {
            NamedCounter unidentifiedUtils64 = StackPotionContentsComponentManager.computeIndex2(slot501);
            if (unidentifiedUtils64 != null && !map.containsKey(unidentifiedUtils64)) {
               HashMap slot502 = hashMap;
               String slot503 = unidentifiedUtils64.text;
               Integer integer5 = 0;
               String slot504 = slot503;
               int slot505 = (Integer)slot502.getOrDefault(slot504, integer5);
               HashMap slot506 = itemStack54;
               slot503 = unidentifiedUtils64.text;
               Integer integer6 = 0;
               String itemStack59 = slot503;
               int value122 = (Integer)slot506.getOrDefault(itemStack59, integer6);
               int index206 = slot505 - value122;
               Integer integer7 = index206;
               map.put(unidentifiedUtils64, integer7);
            }
         }
      }
   }

   private int computeSlot21(int slot507, int slot508) {
      int slot509 = slot508;

      for (int slot510 = slot507 + 1; slot510 < 36; slot510++) {
         ItemStack slot511 = client.player.getInventory().getStack(slot510);
         if (!slot511.isEmpty()) {
            int slot512 = Item.getRawId(slot511.getItem());
            if (slot512 < slot509) {
               slot509 = slot512;
            }
         }
      }

      return slot509;
   }

   private boolean isWidget8(ItemStack widget361, ItemStack widget362) {
      return ItemStack.areItemsAndComponentsEqual(widget361, widget362);
   }

   private void getWidget12(int widget363, int widget364) {
      int widget365 = client.player.playerScreenHandler.syncId;
      int widget366 = this.getWidget14(widget363);
      int widget367 = this.getWidget14(widget364);
      ClientPlayerEntity widget368 = client.player;
      SlotActionType slotActionType = SlotActionType.PICKUP;
      client.interactionManager.clickSlot(widget365, widget366, 0, slotActionType, (PlayerEntity)widget368);
      ClientPlayerEntity widget369 = client.player;
      SlotActionType slotActionType2 = SlotActionType.PICKUP;
      client.interactionManager.clickSlot(widget365, widget367, 0, slotActionType2, (PlayerEntity)widget369);
      ClientPlayerEntity widget370 = client.player;
      SlotActionType slotActionType3 = SlotActionType.PICKUP;
      client.interactionManager.clickSlot(widget365, widget366, 0, slotActionType3, (PlayerEntity)widget370);
   }

   private void getWidget13(int widget371) {
      ClientPlayerInteractionManager widget372 = client.interactionManager;
      int widget373 = client.player.currentScreenHandler.syncId;
      int widget374 = this.getWidget14(widget371);
      ClientPlayerEntity widget375 = client.player;
      SlotActionType slotActionType = SlotActionType.THROW;
      int widget376 = widget374;
      int widget377 = widget373;
      widget372.clickSlot(widget377, widget376, 1, slotActionType, (PlayerEntity)widget375);
   }

   private int getWidget14(int widget378) {
      int widget379;
      if (widget378 < 9) {
         widget379 = widget378 + 36;
      } else {
         widget379 = widget378;
      }

      return widget379;
   }

   private boolean isItemStack6(ItemStack itemStack60) {
      Item itemStack61 = itemStack60.getItem();
      if (itemStack61 != Items.COMPASS && itemStack61 != Items.EMERALD) {
         if (itemStack60.isStackable()) {
            String itemStack62 = itemStack60.getName().getString();
            String str = itemStack61.getName().getString();
            if (!itemStack62.equals(str)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private Boolean isCleanerDelayVisible() {
      return (Boolean)this.cleaner.getValue();
   }

   private Boolean isHotbarVisible() {
      return (Boolean)this.cleaner.getValue();
   }

   private Boolean isRenameVisible() {
      return (Boolean)this.cleaner.getValue();
   }

   private Boolean isSortDelayVisible() {
      boolean isSlot38;
      if (!(Boolean)this.sort.getValue() && !(Boolean)this.stack.getValue()) {
         isSlot38 = false;
      } else {
         isSlot38 = true;
      }

      return isSlot38;
   }
}
