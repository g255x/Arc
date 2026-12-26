package me.g255.arc.client.module.player;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.model.player.ChestStealerEarlyLateMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.StackPotionContentsComponentManager;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.ItemListSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.player.NamedCounter;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ChestStealer extends ClientModule {
   private final Stopwatch stopwatch = new StopwatchImpl();
   Setting module100 = this.registerSetting(new BooleanSetting("Kit", "Stealing items according to the kit", false));
   Setting sort = this.registerSetting(new EnumSetting("Sort", "Sort your inventory", ChestStealerEarlyLateMode.nextPLAYER, ChestStealerEarlyLateMode.values(), this::isSortVisible));
   Setting putIn = this.registerSetting(new BooleanSetting("PutIn", "Put items in chests according to the kit", true, this::isPutInVisible));
   Setting items = this.registerSetting(new ItemListSetting("Items", "Items to steal", Items.SHULKER_BOX));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "The item steal delay", 0.0F, 0.15F, 2.0F));
   Setting shift = this.registerSetting(new NumberSetting("Shift", "The item steal shift", 1, 5, 27));
   private static final int[] module99 = new int[]{8, 0, 35, 9};
   public static boolean isModule69;

   public ChestStealer() {
      super("ChestStealer", "Steals items from chests", ModuleCategory.PLAYER);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() != EventPhase.EVENT || !this.stopwatch.hasElapsed(((Float)this.delay.getValue()).floatValue() * 1000.0F)) {
         return;
      }

      int event1351 = this.computeWidget4(client.player.currentScreenHandler);
      if (event1351 == 0) {
         return;
      }

      if (!(Boolean)this.module100.getValue()) {
         int event1352 = 0;

         for (int index195 = 0; index195 < event1351 && event1352 < ((Integer)this.shift.getValue()).intValue(); index195++) {
            Slot widget312 = client.player.currentScreenHandler.getSlot(index195);
            if (widget312.hasStack() && this.isSetting5(widget312.getStack().getItem())) {
               this.computeWidget5(client.player.currentScreenHandler.syncId, widget312);
               this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
               event1352++;
            }
         }

         return;
      }

      HashMap hashMap = new HashMap();
      createSlot2(event1351, hashMap);
      ScreenHandler screenHandler = client.player.currentScreenHandler;
      int widget313 = screenHandler.getStacks().size();
      List list = screenHandler.slots;
      int widget314 = ((Integer)this.shift.getValue()).intValue();
      boolean isWidget12 = (Boolean)this.putIn.getValue();
      ItemStack[] stacks = new ItemStack[36];
      NamedCounter[] unidentifiedUtils6s = new NamedCounter[36];
      for (int index196 = 0; index196 < 36; index196++) {
         ItemStack stack = client.player.getInventory().getStack(index196);
         stacks[index196] = stack;
         unidentifiedUtils6s[index196] = stack.isEmpty() ? null : StackPotionContentsComponentManager.computeIndex2(stack);
      }

      int slot409 = 0;
      if (this.sort.getValue() == ChestStealerEarlyLateMode.Early) {
         slot409 = this.computeItemStack3(slot409, widget314, event1351, stacks, unidentifiedUtils6s);
         if (slot409 >= widget314) {
            return;
         }
      }

      boolean isSlot33;
      do {
         isSlot33 = false;
         boolean isSlot34 = false;
         for (int index197 = 0; index197 < event1351; index197++) {
            if (slot409 >= widget314) {
               return;
            }

            Slot widget315 = (Slot)list.get(index197);
            if (!widget315.hasStack()) {
               continue;
            }

            ItemStack widget316 = widget315.getStack();
            NamedCounter unidentifiedUtils62 = StackPotionContentsComponentManager.computeIndex2(widget316);
            if (unidentifiedUtils62 == null) {
               continue;
            }

            int widget317 = ((Integer)hashMap.getOrDefault(unidentifiedUtils62, Integer.valueOf(0))).intValue();
            if (widget317 <= 0) {
               continue;
            }

            int widget318 = this.getSlot3(screenHandler.syncId, widget315, widget317, widget313, widget316);
            if (widget318 > 0) {
               slot409++;
               hashMap.put(unidentifiedUtils62, Integer.valueOf(widget317 - widget318));
            } else {
               isSlot34 = true;
            }
         }

         if (isSlot34 && isWidget12) {
            for (int widget319 = event1351; widget319 < list.size(); widget319++) {
               if (slot409 >= widget314) {
                  return;
               }

               Slot slot410 = (Slot)list.get(widget319);
               if (!slot410.hasStack()) {
                  continue;
               }

               ItemStack slot411 = slot410.getStack();
               if (slot411.getItem() instanceof BlockItem && ((BlockItem)slot411.getItem()).getBlock() instanceof ShulkerBoxBlock) {
                  continue;
               }

               if (isWidget2(slot410, StackPotionContentsComponentManager.computeEvent39(slot411), event1351)) {
                  slot409++;
                  isSlot33 = true;
                  break;
               }
            }
         }
      } while (isSlot33);

      if (this.sort.getValue() == ChestStealerEarlyLateMode.otherPLAYER) {
         this.computeItemStack3(slot409, widget314, event1351, stacks, unidentifiedUtils6s);
      }
   }

   private int computeItemStack3(int itemStack22, int itemStack23, int itemStack24, ItemStack[] stacks, NamedCounter[] unidentifiedUtils6s) {
      for (int index198 = 0; index198 < 36; index198++) {
         if (itemStack22 >= itemStack23) {
            return itemStack22;
         }

         NamedCounter unidentifiedUtils6 = (NamedCounter)StackPotionContentsComponentManager.setting20.get(Integer.valueOf(index198));
         NamedCounter unidentifiedUtils62 = unidentifiedUtils6s[index198];
         if (unidentifiedUtils6 == null) {
            continue;
         }

         if (unidentifiedUtils62 != null && unidentifiedUtils6.text.equals(unidentifiedUtils62.text)) {
            continue;
         }

         for (int index199 = 0; index199 < 36; index199++) {
            if (stacks[index199].isEmpty()) {
               continue;
            }

            NamedCounter unidentifiedUtils63 = unidentifiedUtils6s[index199];
            if (unidentifiedUtils63 == null) {
               continue;
            }

            NamedCounter unidentifiedUtils64 = (NamedCounter)StackPotionContentsComponentManager.setting20.get(Integer.valueOf(index199));
            if (unidentifiedUtils64 != null && unidentifiedUtils64.text.equals(unidentifiedUtils63.text)) {
               continue;
            }

            if (unidentifiedUtils6.text.equals(unidentifiedUtils63.text)) {
               getWidget2(itemStack24, index198, index199);
               this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
               itemStack22++;
               break;
            }
         }
      }

      return itemStack22;
   }

   private static boolean isWidget2(Slot widget320, int widget321, int widget322) {
      if (computeWidget3(widget320) > widget321) {
         for (int index200 = 0; index200 < widget322; index200++) {
            int widget323 = index200;
            Slot widget324 = client.player.currentScreenHandler.getSlot(widget323);
            if (!widget324.hasStack()) {
               ClientPlayerEntity widget325 = client.player;
               SlotActionType slotActionType = SlotActionType.QUICK_MOVE;
               int widget326 = widget320.id;
               int widget327 = client.player.currentScreenHandler.syncId;
               client.interactionManager.clickSlot(widget327, widget326, 0, slotActionType, (PlayerEntity)widget325);
               return true;
            }

            ItemStack stack = widget324.getStack();
            ItemStack widget328 = stack;
            ItemStack widget329 = widget320.getStack();
            if (ItemStack.areItemsAndComponentsEqual(widget328, widget329) && stack.getCount() < stack.getMaxCount()) {
               ClientPlayerEntity widget330 = client.player;
               SlotActionType slotActionType2 = SlotActionType.QUICK_MOVE;
               int widget331 = widget320.id;
               int widget332 = client.player.currentScreenHandler.syncId;
               client.interactionManager.clickSlot(widget332, widget331, 0, slotActionType2, (PlayerEntity)widget330);
               return true;
            }
         }
      }

      return false;
   }

   private static int computeWidget3(Slot widget333) {
      int widget334 = 0;

      for (int index201 = 0; index201 < client.player.playerScreenHandler.slots.size(); index201++) {
         int widget335 = index201;
         Slot widget336 = client.player.playerScreenHandler.getSlot(widget335);
         if (widget336.hasStack()) {
            ItemStack widget337 = widget333.getStack();
            ItemStack stack = widget336.getStack();
            if (ItemStack.areItemsAndComponentsEqual(widget337, stack)) {
               widget334++;
            }
         }
      }

      return widget334;
   }

   private static void createSlot2(int slot412, Map map) {
      HashMap hashMap = new HashMap();
      Iterator itemStack25 = StackPotionContentsComponentManager.setting20.values().iterator();
      int itemStack26;
      HashMap itemStack27;
      if (itemStack25.hasNext()) {
         while (true) {
            NamedCounter unidentifiedUtils6 = (NamedCounter)itemStack25.next();
            HashMap itemStack28 = hashMap;
            String itemStack29 = unidentifiedUtils6.text;
            Integer itemStack30 = unidentifiedUtils6.player5;
            BiFunction biFunction = new BiFunction() {
               @Override
               public Object apply(Object map, Object slot413) {
                  return new Integer(Integer.sum(((Integer)map).intValue(), ((Integer)slot413).intValue()));
               }
            };
            Integer integer = itemStack30;
            String str = itemStack29;
            itemStack28.merge(str, integer, biFunction);
            if (!itemStack25.hasNext()) {
               itemStack27 = new HashMap();
               itemStack26 = 0;
               ItemStack stack = client.player.getInventory().getStack(0);
               NamedCounter unidentifiedUtils62 = StackPotionContentsComponentManager.computeIndex2(stack);
               if (unidentifiedUtils62 != null) {
                  itemStack28 = itemStack27;
                  itemStack29 = unidentifiedUtils62.text;
                  itemStack30 = stack.getCount();
                  BiFunction biFunction2 = new BiFunction() {
                     @Override
                     public Object apply(Object map, Object slot414) {
                        return new Integer(Integer.sum(((Integer)map).intValue(), ((Integer)slot414).intValue()));
                     }
                  };
                  Integer integer2 = itemStack30;
                  String itemStack31 = itemStack29;
                  itemStack28.merge(itemStack31, integer2, biFunction2);
               }

               itemStack26++;
               break;
            }
         }
      } else {
         itemStack27 = new HashMap();
         itemStack26 = 0;
      }

      for (; itemStack26 < 41; itemStack26++) {
         PlayerInventory playerInventory = client.player.getInventory();
         int slot415 = itemStack26;
         ItemStack slot416 = playerInventory.getStack(slot415);
         NamedCounter unidentifiedUtils63 = StackPotionContentsComponentManager.computeIndex2(slot416);
         if (unidentifiedUtils63 != null) {
            HashMap slot417 = itemStack27;
            String slot418 = unidentifiedUtils63.text;
            Integer integer3 = slot416.getCount();
            BiFunction biFunction3 = new BiFunction() {
               @Override
               public Object apply(Object map, Object slot419) {
                  return new Integer(Integer.sum(((Integer)map).intValue(), ((Integer)slot419).intValue()));
               }
            };
            Integer integer4 = integer3;
            String widget338 = slot418;
            slot417.merge(widget338, integer4, biFunction3);
         }
      }

      for (int index202 = 0; index202 < slot412; index202++) {
         int widget339 = index202;
         Slot widget340 = client.player.currentScreenHandler.getSlot(widget339);
         if (widget340.hasStack()) {
            NamedCounter unidentifiedUtils64 = StackPotionContentsComponentManager.computeIndex2(widget340.getStack());
            if (unidentifiedUtils64 != null && !map.containsKey(unidentifiedUtils64)) {
               HashMap widget341 = hashMap;
               String widget342 = unidentifiedUtils64.text;
               Integer integer5 = 0;
               String widget343 = widget342;
               int widget344 = (Integer)widget341.getOrDefault(widget343, integer5);
               widget341 = itemStack27;
               widget342 = unidentifiedUtils64.text;
               Integer integer6 = 0;
               String widget345 = widget342;
               int widget346 = (Integer)widget341.getOrDefault(widget345, integer6);
               int widget347 = widget344 - widget346;
               Integer integer7 = widget347;
               map.put(unidentifiedUtils64, integer7);
            }
         }
      }
   }

   private int computeWidget4(ScreenHandler screenHandler) {
      if (screenHandler instanceof GenericContainerScreenHandler) {
         return ((GenericContainerScreenHandler)screenHandler).getInventory().size();
      } else {
         return screenHandler instanceof ShulkerBoxScreenHandler ? 27 : 0;
      }
   }

   private void computeWidget5(int widget348, Slot widget349) {
      ClientPlayerEntity widget350 = client.player;
      SlotActionType slotActionType = SlotActionType.QUICK_MOVE;
      int widget351 = widget349.id;
      client.interactionManager.clickSlot(widget348, widget351, 0, slotActionType, (PlayerEntity)widget350);
   }

   private int getSlot3(int slot420, Slot slot421, int slot422, int slot423, ItemStack stack) {
      int slot424;
      int slot425;
      int slot426;
      int slot427;
      boolean isSlot35;
      PlayerInventory playerInventory;
      int slot428;
      int slot429;
      int slot430;
      byte slot431;
      int slot432;
      ItemStack slot433;
      int slot434;
      int slot435;
      int slot436;
      byte slot437;
      int itemStack32;
      int itemStack33;
      int itemStack34;
      label273: {
         label272: {
            label271: {
               label287: {
                  label288: {
                     label276: {
                        label277: {
                           slot434 = 0;
                           slot435 = 0;
                           slot436 = 0;
                           slot424 = stack.getMaxCount();
                           slot425 = stack.getCount();
                           slot426 = slot425;
                           slot427 = -1;
                           isSlot35 = false;
                           playerInventory = client.player.getInventory();
                           slot428 = 0;
                           int slot438 = module99.length;
                           slot429 = module99[0];
                           slot430 = module99[0 + 1];
                           slot437 = -1;
                           slot431 = -1;
                           slot432 = slot429;
                           slot433 = playerInventory.getStack(slot429);
                           if (slot433.isEmpty()) {
                              slot427 = slot429;
                              slot432 = slot429 + -1;
                              slot433 = playerInventory.getStack(slot432);
                              if (!slot433.isEmpty() && ItemStack.areItemsAndComponentsEqual(slot433, stack)) {
                                 slot434 = slot433.getMaxCount();
                                 slot435 = slot433.getCount();
                                 if (slot435 < slot434) {
                                    slot436 = slot434 - slot435;
                                    slot426 = slot425 - slot436;
                                    if (slot426 <= 0) {
                                       break label276;
                                    }
                                 }
                              }
                           } else {
                              if (!ItemStack.areItemsAndComponentsEqual(slot433, stack)) {
                                 break label287;
                              }

                              slot434 = slot433.getMaxCount();
                              slot435 = slot433.getCount();
                              if (slot435 >= slot434) {
                                 break label272;
                              }

                              slot436 = slot434 - slot435;
                              slot426 = slot425 - slot436;
                              isSlot35 = true;
                              if (slot426 <= 0) {
                                 break label288;
                              }

                              slot432 = slot429 + -1;
                              slot433 = playerInventory.getStack(slot432);
                              if (!slot433.isEmpty()) {
                                 if (!ItemStack.areItemsAndComponentsEqual(slot433, stack)) {
                                    break label287;
                                 }

                                 slot434 = slot433.getMaxCount();
                                 slot435 = slot433.getCount();
                                 if (slot435 >= slot434) {
                                    break label272;
                                 }

                                 slot436 = slot434 - slot435;
                                 slot426 -= slot436;
                                 isSlot35 = true;
                                 if (slot426 <= 0) {
                                    break label288;
                                 }

                                 slot432 += -1;
                                 slot433 = playerInventory.getStack(slot432);
                                 if (!slot433.isEmpty()) {
                                    break label271;
                                 }

                                 slot427 = slot432;
                                 isSlot35 = true;
                                 slot432 += -1;
                                 slot433 = playerInventory.getStack(slot432);
                                 if (!slot433.isEmpty()) {
                                    break label271;
                                 }

                                 slot432 += -1;
                                 slot433 = playerInventory.getStack(slot432);
                                 if (!slot433.isEmpty()) {
                                    break label271;
                                 }

                                 slot432 += -1;
                                 slot433 = playerInventory.getStack(slot432);
                                 if (!slot433.isEmpty()) {
                                    break label271;
                                 }

                                 slot432 += -1;
                                 slot433 = playerInventory.getStack(slot432);
                                 if (!slot433.isEmpty()) {
                                    break label271;
                                 }

                                 slot432 += -1;
                                 slot433 = playerInventory.getStack(slot432);
                                 if (!slot433.isEmpty()) {
                                    itemStack33 = 1832350603;
                                    int slot439 = -1957139793
                                       + -1798245698 * ~(~-880499413 ^ -880499413 & -880499413)
                                       + 2092486458 * ~(~(-880499413 & -880499413))
                                       + -2143270901 * (-880499413 | (-880499413 | -880499413) ^ ~-880499413)
                                       + -783736601 * ((~-880499413 | ~-880499413) & (-880499413 | -880499413))
                                       + -625293869 * ((-880499413 | -880499413 ^ -880499413) ^ ~(-880499413 & -880499413))
                                       + -1476686720 * -880499413
                                       + 192835678 * ~(~(-880499413 & -880499413))
                                       + 1949835949 * ((~-880499413 | -880499413 & -880499413) ^ -880499413)
                                       + 69343707 * ~-880499413
                                       + -1705558982 * (-880499413 | ~-880499413 & -880499413)
                                       + 1147695981 * ((-880499413 | -880499413) & (-880499413 ^ -880499413) & -880499413)
                                       + 1378864074 * (~-880499413 & (-880499413 ^ -880499413) ^ ~(-880499413 | -880499413));
                                    itemStack32 = 1770607374
                                       + -1693832214 * ~(~-880499413 | ~slot439)
                                       + 1248624586 * ~(-880499413 | slot439)
                                       + 941527888 * ((slot439 | slot439 | slot439 | slot439) ^ (~-880499413 | slot439))
                                       + -143784462 * ~((-880499413 ^ slot439) & (-880499413 ^ slot439))
                                       + -1132568126 * ((-880499413 | -880499413) & slot439 & -880499413 | ~(slot439 & slot439))
                                       + 1347268562 * (~slot439 | -880499413 & -880499413 ^ -880499413 ^ slot439)
                                       + 1188334447 * slot439
                                       + -844114154 * ~(-880499413 & slot439 | slot439 | -880499413)
                                       + 699807440 * (slot439 & slot439 | ~slot439 | ~(~slot439))
                                       + -1118648714 * (slot439 | slot439 & ~-880499413)
                                       + 1767930942 * (slot439 & -880499413 & slot439 & slot439 | -880499413 & slot439 & slot439)
                                       + 1202253859 * -880499413;
                                    itemStack34 = 0;
                                    break label273;
                                 }
                                 break label277;
                              }

                              slot427 = slot432;
                           }

                           slot432 += -1;
                           slot433 = playerInventory.getStack(slot432);
                           if (!slot433.isEmpty() && ItemStack.areItemsAndComponentsEqual(slot433, stack)) {
                              slot434 = slot433.getMaxCount();
                              slot435 = slot433.getCount();
                              if (slot435 < slot434) {
                                 slot436 = slot434 - slot435;
                                 slot426 -= slot436;
                                 if (slot426 <= 0) {
                                    break label276;
                                 }
                              }
                           }

                           slot432 += -1;
                           slot433 = playerInventory.getStack(slot432);
                           if (!slot433.isEmpty() && ItemStack.areItemsAndComponentsEqual(slot433, stack)) {
                              slot434 = slot433.getMaxCount();
                              slot435 = slot433.getCount();
                              if (slot435 < slot434) {
                                 slot436 = slot434 - slot435;
                                 slot426 -= slot436;
                                 if (slot426 <= 0) {
                                    break label276;
                                 }
                              }
                           }

                           slot432 += -1;
                           slot433 = playerInventory.getStack(slot432);
                           if (!slot433.isEmpty() && ItemStack.areItemsAndComponentsEqual(slot433, stack)) {
                              slot434 = slot433.getMaxCount();
                              slot435 = slot433.getCount();
                              if (slot435 < slot434) {
                                 slot436 = slot434 - slot435;
                                 slot426 -= slot436;
                                 if (slot426 <= 0) {
                                    break label276;
                                 }
                              }
                           }

                           slot432 += -1;
                           slot433 = playerInventory.getStack(slot432);
                           if (!slot433.isEmpty() && ItemStack.areItemsAndComponentsEqual(slot433, stack)) {
                              slot434 = slot433.getMaxCount();
                              slot435 = slot433.getCount();
                              if (slot435 < slot434) {
                                 slot436 = slot434 - slot435;
                                 slot426 -= slot436;
                                 if (slot426 <= 0) {
                                    break label276;
                                 }
                              }
                           }

                           slot432 += -1;
                           slot433 = playerInventory.getStack(slot432);
                           if (!slot433.isEmpty() && ItemStack.areItemsAndComponentsEqual(slot433, stack)) {
                              slot434 = slot433.getMaxCount();
                              slot435 = slot433.getCount();
                              if (slot435 < slot434) {
                                 slot436 = slot434 - slot435;
                                 slot426 -= slot436;
                                 if (slot426 <= 0) {
                                    break label276;
                                 }
                              }
                           }

                           slot432 += -1;
                           slot433 = playerInventory.getStack(slot432);
                           if (!slot433.isEmpty() && ItemStack.areItemsAndComponentsEqual(slot433, stack)) {
                              slot434 = slot433.getMaxCount();
                              slot435 = slot433.getCount();
                              if (slot435 < slot434) {
                                 slot436 = slot434 - slot435;
                                 slot426 -= slot436;
                                 if (slot426 <= 0) {
                                    break label276;
                                 }
                              }
                           }
                        }

                        slot432 += -1;
                        slot433 = playerInventory.getStack(slot432);
                        if (!slot433.isEmpty() && ItemStack.areItemsAndComponentsEqual(slot433, stack)) {
                           slot434 = slot433.getMaxCount();
                           slot435 = slot433.getCount();
                           if (slot435 < slot434) {
                              slot436 = slot434 - slot435;
                              slot426 -= slot436;
                              if (slot426 <= 0) {
                                 break label276;
                              }
                           }
                        }

                        label201:
                        while (true) {
                           slot428 += 2;
                           if (slot428 >= module99.length) {
                              break;
                           }

                           slot429 = module99[slot428];
                           slot430 = module99[slot428 + 1];
                           if (slot429 > slot430) {
                              slot437 = -1;
                           } else {
                              slot437 = 1;
                           }

                           slot431 = slot437;

                           for (int slot440 = slot429; slot440 != slot430 + slot431; slot440 += slot431) {
                              PlayerInventory playerInventory2 = playerInventory;
                              int slot441 = slot440;
                              slot433 = playerInventory2.getStack(slot441);
                              if (!slot433.isEmpty() && ItemStack.areItemsAndComponentsEqual(slot433, stack)) {
                                 slot434 = slot433.getMaxCount();
                                 slot435 = slot433.getCount();
                                 if (slot435 < slot434) {
                                    slot436 = slot434 - slot435;
                                    slot426 -= slot436;
                                    if (slot426 <= 0) {
                                       break label201;
                                    }
                                 }
                              }
                           }
                        }
                     }

                     ClientPlayerEntity slot442 = client.player;
                     SlotActionType slotActionType = SlotActionType.QUICK_MOVE;
                     int slot443 = slot421.id;
                     client.interactionManager.clickSlot(slot420, slot443, 0, slotActionType, (PlayerEntity)slot442);
                     if (slot422 < slot424 && slot426 > 0 && slot425 > slot422) {
                        slot428 = getSlot4(slot423, slot427) - 36;
                        ClientPlayerEntity slot444 = client.player;
                        SlotActionType slotActionType2 = SlotActionType.QUICK_MOVE;
                        client.interactionManager.clickSlot(slot420, slot428, 0, slotActionType2, (PlayerEntity)slot444);
                     }

                     return slot425;
                  }

                  ClientPlayerEntity slot445 = client.player;
                  SlotActionType slotActionType3 = SlotActionType.QUICK_MOVE;
                  int slot446 = slot421.id;
                  client.interactionManager.clickSlot(slot420, slot446, 0, slotActionType3, (PlayerEntity)slot445);
                  if (slot422 < slot424 && slot426 > 0 && slot425 > slot422) {
                  }

                  return slot425;
               }

               itemStack32 = 1872346888;
               itemStack34 = -1909193605;
               itemStack33 = 1758443437;
               break label273;
            }

            itemStack32 = 1784773422;
            itemStack34 = -880499413;
            itemStack33 = 1832350603;
            break label273;
         }

         itemStack32 = -1797846654;
         itemStack34 = -730123719;
         itemStack33 = 1758443437;
      }

      while (true) {
         int value106 = itemStack33;
         if (itemStack34 == 0) {
            itemStack33 *= 1184802991;
         }

         switch (itemStack32 ^ value106) {
            case -1891627375:
               isSlot35 = true;
               itemStack32 = -1797846654;
               itemStack34 = -730123719;
               itemStack33 = 1758443437;
               break;
            case -1681669833:
               if (slot422 < slot424) {
                  if (slot426 > 0) {
                     if (slot425 > slot422) {
                        if (slot427 != -1) {
                           int value107 = itemStack33 * -1265029889;
                           itemStack32 = -2139122384;
                           itemStack34 = -716693103;
                           itemStack33 = value107;
                        } else {
                           itemStack32 = -1890053286;
                           itemStack34 = 1619510463;
                           itemStack33 = 1933618549;
                        }
                     } else {
                        itemStack32 = 1947641296;
                        itemStack34 = 842656509;
                        itemStack33 = 1933618549;
                     }
                  } else {
                     itemStack32 = -1890053286;
                     itemStack34 = 1619510463;
                     itemStack33 = 1933618549;
                  }
               } else {
                  itemStack32 = -1890053286;
                  itemStack34 = 1619510463;
                  itemStack33 = 1933618549;
               }
               break;
            case -1435283205:
               slot428 = getSlot4(slot423, slot427) - 36;
               int value108 = itemStack33 * 585003145;
               itemStack32 = -1737534954;
               itemStack34 = -1962847539;
               itemStack33 = value108;
               break;
            case -1330370399:
               slot430 = module99[slot428 + 1];
               int slot447 = itemStack33 * 1390412519;
               itemStack32 = -1515763792;
               itemStack34 = -2004722769;
               itemStack33 = slot447;
               break;
            case -1088704837:
               playerInventory = client.player.getInventory();
               int slot448 = itemStack33 * 1060458069;
               itemStack32 = 524900592;
               itemStack34 = -231452835;
               itemStack33 = slot448;
               break;
            case -1081418463:
               slot432 += slot431;
               itemStack32 = -1386647874;
               itemStack34 = 110390631;
               itemStack33 = 1363267729;
               break;
            case -867527713:
               if (isSlot35) {
                  int value109 = itemStack33 * -332547795;
                  itemStack32 = 1984776780;
                  itemStack34 = 893420519;
                  itemStack33 = value109;
               } else {
                  itemStack32 = -1665069668;
                  itemStack34 = 1074625963;
                  itemStack33 = 1624880051;
               }
               break;
            case -815422139:
               slot428 += 2;
               itemStack32 = 1952254558;
               itemStack34 = 234141669;
               itemStack33 = 1930101499;
               break;
            case -794832413:
               isSlot35 = true;
               int itemStack35 = itemStack33 * -491905479;
               itemStack32 = 1809295994;
               itemStack34 = -514805119;
               itemStack33 = itemStack35;
               break;
            case -734992683:
               slot434 = slot433.getMaxCount();
               int itemStack36 = itemStack33 * -52533899;
               itemStack32 = 490347974;
               itemStack34 = 1549297197;
               itemStack33 = itemStack36;
               break;
            case -578123683:
               itemStack32 = 114594094;
               itemStack34 = 204128671;
               itemStack33 = 1147516387;
               break;
            case -454139965:
               slot427 = slot432;
               int itemStack37 = itemStack33 * 1895981243;
               itemStack32 = 37416080;
               itemStack34 = 1145528623;
               itemStack33 = itemStack37;
               break;
            case -395578683:
               slot435 = slot433.getCount();
               int itemStack38 = itemStack33 * -1083101741;
               itemStack32 = -1448153424;
               itemStack34 = 1762948955;
               itemStack33 = itemStack38;
               break;
            case -344636447:
               isSlot35 = false;
               int itemStack39 = itemStack33 * -1933551547;
               itemStack32 = 530424394;
               itemStack34 = 1781711775;
               itemStack33 = itemStack39;
               break;
            case -231112957:
               slot431 = slot437;
               int itemStack40 = itemStack33 * 1423248087;
               itemStack32 = 1882123398;
               itemStack34 = 153693081;
               itemStack33 = itemStack40;
               break;
            case -192841641:
               if (ItemStack.areItemsAndComponentsEqual(slot433, stack)) {
                  int itemStack41 = itemStack33 * 1053130813;
                  itemStack32 = 522830332;
                  itemStack34 = 44248631;
                  itemStack33 = itemStack41;
               } else {
                  itemStack32 = 1872346888;
                  itemStack34 = -1909193605;
                  itemStack33 = 1758443437;
               }
               break;
            case -167995291:
               slot425 = stack.getCount();
               int itemStack42 = itemStack33 * 102806285;
               itemStack32 = -1077965908;
               itemStack34 = 1113052027;
               itemStack33 = itemStack42;
               break;
            case -132513853:
               if (slot432 != slot430 + slot431) {
                  int itemStack43 = itemStack33 * 1534093679;
                  itemStack32 = -1732352162;
                  itemStack34 = -1990437219;
                  itemStack33 = itemStack43;
               } else {
                  itemStack32 = 788080756;
                  itemStack34 = 723863007;
                  itemStack33 = 1816661177;
               }
               break;
            case -65487313:
               int value110 = -179440742
                  + 1540184047 * (itemStack34 & itemStack34 ^ (itemStack34 | itemStack34) | itemStack34)
                  + -196784744 * itemStack34
                  + 1950433210 * (itemStack34 & ~itemStack34)
                  + 1499530277 * (~itemStack34 & (itemStack34 ^ itemStack34 | itemStack34 | itemStack34))
                  + -2075659194 * ~itemStack34
                  + 1867944477 * (itemStack34 ^ itemStack34)
                  + -829968173 * itemStack34
                  + -544303838 * (itemStack34 | itemStack34 & (itemStack34 ^ itemStack34))
                  + 1594960966 * ~(~itemStack34 ^ (itemStack34 | itemStack34))
                  + 267198083 * (itemStack34 & (itemStack34 | itemStack34) & ~itemStack34 & (itemStack34 ^ itemStack34))
                  + -2098498806 * itemStack34
                  + 53712320 * (~(~itemStack34) ^ itemStack34 & itemStack34 & ~itemStack34);
               itemStack32 = -730037511
                  + -1566493769 * value110
                  + -337586211 * ~(itemStack34 & value110 | itemStack34)
                  + 1027294877 * ((itemStack34 | value110) & (value110 | value110) & value110)
                  + -523714664 * (itemStack34 ^ (itemStack34 | ~value110))
                  + 257465978 * (value110 ^ (value110 ^ itemStack34 | itemStack34 | itemStack34))
                  + 1561077575 * value110
                  + -985837008 * itemStack34
                  + -1243792109 * ~(value110 & value110 ^ itemStack34 ^ itemStack34)
                  + 539955538 * (~(itemStack34 & value110) & ~value110)
                  + 2045537379 * ((value110 | itemStack34) ^ (itemStack34 | itemStack34) ^ ~itemStack34 & itemStack34)
                  + -1601179121 * ~(~itemStack34)
                  + 1468249277 * (itemStack34 & ~value110);
               itemStack34 = 0;
               break;
            case 35034029:
               return 0;
            case 56861529:
               if (slot426 <= 0) {
                  int value111 = itemStack33 * -516710979;
                  itemStack32 = 1951342280;
                  itemStack34 = -1494820905;
                  itemStack33 = value111;
               } else {
                  itemStack32 = 1872346888;
                  itemStack34 = -1909193605;
                  itemStack33 = 1758443437;
               }
               break;
            case 59842199:
               slot429 = module99[slot428];
               int value112 = itemStack33 * 1859980173;
               itemStack32 = 832893066;
               itemStack34 = 1217992501;
               itemStack33 = value112;
               break;
            case 123078821:
               int value113 = -1957139793
                  + -1798245698 * ~(~itemStack34 ^ itemStack34 & itemStack34)
                  + 2092486458 * ~(~(itemStack34 & itemStack34))
                  + -2143270901 * (itemStack34 | (itemStack34 | itemStack34) ^ ~itemStack34)
                  + -783736601 * ((~itemStack34 | ~itemStack34) & (itemStack34 | itemStack34))
                  + -625293869 * ((itemStack34 | itemStack34 ^ itemStack34) ^ ~(itemStack34 & itemStack34))
                  + -1476686720 * itemStack34
                  + 192835678 * ~(~(itemStack34 & itemStack34))
                  + 1949835949 * ((~itemStack34 | itemStack34 & itemStack34) ^ itemStack34)
                  + 69343707 * ~itemStack34
                  + -1705558982 * (itemStack34 | ~itemStack34 & itemStack34)
                  + 1147695981 * ((itemStack34 | itemStack34) & (itemStack34 ^ itemStack34) & itemStack34)
                  + 1378864074 * (~itemStack34 & (itemStack34 ^ itemStack34) ^ ~(itemStack34 | itemStack34));
               itemStack32 = 1770607374
                  + -1693832214 * ~(~itemStack34 | ~value113)
                  + 1248624586 * ~(itemStack34 | value113)
                  + 941527888 * ((value113 | value113 | value113 | value113) ^ (~itemStack34 | value113))
                  + -143784462 * ~((itemStack34 ^ value113) & (itemStack34 ^ value113))
                  + -1132568126 * ((itemStack34 | itemStack34) & value113 & itemStack34 | ~(value113 & value113))
                  + 1347268562 * (~value113 | itemStack34 & itemStack34 ^ itemStack34 ^ value113)
                  + 1188334447 * value113
                  + -844114154 * ~(itemStack34 & value113 | value113 | itemStack34)
                  + 699807440 * (value113 & value113 | ~value113 | ~(~value113))
                  + -1118648714 * (value113 | value113 & ~itemStack34)
                  + 1767930942 * (value113 & itemStack34 & value113 & value113 | itemStack34 & value113 & value113)
                  + 1202253859 * itemStack34;
               itemStack34 = 0;
               break;
            case 130340931:
               slot428 = 0;
               int itemStack44 = itemStack33 * -1056331367;
               itemStack32 = 1952254558;
               itemStack34 = 234141669;
               itemStack33 = itemStack44;
               break;
            case 364016959:
               if (slot433.isEmpty()) {
                  int itemStack45 = itemStack33 * -1454961733;
                  itemStack32 = 175562838;
                  itemStack34 = -368988601;
                  itemStack33 = itemStack45;
               } else {
                  itemStack32 = 1784773422;
                  itemStack34 = -880499413;
                  itemStack33 = 1832350603;
               }
               break;
            case 477001137:
               if (slot435 < slot434) {
                  int value114 = itemStack33 * 789206345;
                  itemStack32 = 641478580;
                  itemStack34 = -940204315;
                  itemStack33 = value114;
               } else {
                  itemStack32 = -1797846654;
                  itemStack34 = -730123719;
                  itemStack33 = 1758443437;
               }
               break;
            case 529558563:
               slot437 = 1;
               int index203 = itemStack33 * 419585413;
               itemStack32 = -1745989932;
               itemStack34 = 420285837;
               itemStack33 = index203;
               break;
            case 546241753:
               if (slot428 < module99.length) {
                  int index204 = itemStack33 * -1777522599;
                  itemStack32 = 696365056;
                  itemStack34 = -308763207;
                  itemStack33 = index204;
               } else {
                  itemStack32 = 114594094;
                  itemStack34 = 204128671;
                  itemStack33 = 1147516387;
               }
               break;
            case 650116301:
               slot426 = slot425;
               int value115 = itemStack33 * -1044935981;
               itemStack32 = 1656214162;
               itemStack34 = 378517797;
               itemStack33 = value115;
               break;
            case 718096367:
               if (slot427 == -1) {
                  int value116 = itemStack33 * -534213083;
                  itemStack32 = 1582510796;
                  itemStack34 = -1218568355;
                  itemStack33 = value116;
               } else {
                  itemStack32 = 712938336;
                  itemStack34 = 2134672751;
                  itemStack33 = 1758443437;
               }
               break;
            case 720599151:
               slot436 = slot434 - slot435;
               int value117 = itemStack33 * 495495737;
               itemStack32 = -1808987248;
               itemStack34 = -2018086173;
               itemStack33 = value117;
               break;
            case 790658637:
               slot432 = slot429;
               int value118 = itemStack33 * 1474742965;
               itemStack32 = 334558300;
               itemStack34 = 584309409;
               itemStack33 = value118;
               break;
            case 805860479:
               return slot425;
            case 995810773:
               slot427 = -1;
               int value119 = itemStack33 * -2064280099;
               itemStack32 = -1237723590;
               itemStack34 = 512258433;
               itemStack33 = value119;
               break;
            case 1078959977:
               slot426 -= slot436;
               int value120 = itemStack33 * -1407814327;
               itemStack32 = -1789831818;
               itemStack34 = -116759857;
               itemStack33 = value120;
               break;
            case 1118905549:
               int value121 = -923903913
                  + 930302606 * (~(itemStack34 & itemStack34) & (itemStack34 & itemStack34 ^ ~itemStack34))
                  + 4186653 * ((itemStack34 ^ itemStack34) & itemStack34 | itemStack34 ^ itemStack34 & itemStack34)
                  + -535732442 * (~itemStack34 ^ itemStack34 ^ ~itemStack34)
                  + -2141560813 * (itemStack34 ^ (itemStack34 ^ itemStack34) & itemStack34)
                  + 245776421 * ((itemStack34 & itemStack34 | itemStack34 ^ itemStack34) & ~itemStack34 & (itemStack34 | itemStack34))
                  + 1105761665 * ((itemStack34 ^ itemStack34) & itemStack34 | ~(itemStack34 ^ itemStack34))
                  + -274775339 * (itemStack34 | itemStack34 | itemStack34 | itemStack34 ^ itemStack34 | itemStack34)
                  + 427904778 * (itemStack34 & itemStack34 | itemStack34 | itemStack34 ^ itemStack34 ^ itemStack34)
                  + -642935898 * (itemStack34 & itemStack34 & (itemStack34 ^ itemStack34) | itemStack34 & itemStack34 | itemStack34 | itemStack34)
                  + -1261424770 * (~itemStack34 | (itemStack34 | itemStack34) ^ (itemStack34 | itemStack34))
                  + -754980768 * itemStack34
                  + -704008978 * itemStack34;
               itemStack32 = -292351992
                  + 357318966 * ((value121 ^ value121 | itemStack34 ^ value121) ^ itemStack34 & value121 ^ (value121 | value121))
                  + 977759063 * ~(itemStack34 ^ itemStack34 | value121 ^ itemStack34)
                  + -214630599 * (value121 | itemStack34 ^ itemStack34 | itemStack34 | itemStack34)
                  + 803123218 * (~value121 ^ ~value121 | value121)
                  + 453515667 * itemStack34
                  + 19871995 * ~(~itemStack34)
                  + -633814057 * (value121 ^ (itemStack34 | itemStack34) ^ (itemStack34 | itemStack34))
                  + -911869489 * ((~itemStack34 ^ value121 ^ itemStack34) & (value121 ^ value121 ^ itemStack34))
                  + -332170333 * ((value121 & itemStack34 | itemStack34 ^ itemStack34) & value121 & value121 & itemStack34)
                  + 1369448415 * ~(~(~value121))
                  + 1902438379 * (~itemStack34 ^ (itemStack34 | value121) ^ ~value121 & value121)
                  + 1273552524 * itemStack34;
               itemStack34 = 0;
               break;
            case 1256894665:
               ClientPlayerEntity slot449 = client.player;
               SlotActionType slotActionType4 = SlotActionType.QUICK_MOVE;
               int slot450 = slot421.id;
               client.interactionManager.clickSlot(slot420, slot450, 0, slotActionType4, (PlayerEntity)slot449);
               int slot451 = itemStack33 * 739134873;
               itemStack32 = 1316629194;
               itemStack34 = -2109563729;
               itemStack33 = slot451;
               break;
            case 1317445529:
               PlayerInventory playerInventory3 = playerInventory;
               int slot452 = slot432;
               slot433 = playerInventory3.getStack(slot452);
               int slot453 = itemStack33 * 306199697;
               itemStack32 = 1143372554;
               itemStack34 = 246462583;
               itemStack33 = slot453;
               break;
            case 1337763457:
               ClientPlayerEntity slot454 = client.player;
               SlotActionType slotActionType5 = SlotActionType.QUICK_MOVE;
               int slot455 = slot428;
               client.interactionManager.clickSlot(slot420, slot455, 0, slotActionType5, (PlayerEntity)slot454);
               int slot456 = itemStack33 * 1620274163;
               itemStack32 = 837913016;
               itemStack34 = -926911255;
               itemStack33 = slot456;
               break;
            case 1928444805:
               if (slot429 > slot430) {
                  slot437 = -1;
                  itemStack32 = 1822488670;
                  itemStack34 = -878567153;
                  itemStack33 = 1811345659;
               } else {
                  itemStack32 = 784022012;
                  itemStack34 = 412196065;
                  itemStack33 = 1812602161;
               }
               break;
            case 2022194127:
               slot424 = stack.getMaxCount();
               int itemStack46 = itemStack33 * -1066835509;
               itemStack32 = -1764518450;
               itemStack34 = 477423921;
               itemStack33 = itemStack46;
               break;
            default:
               return 0;
         }
      }
   }

   private static void getWidget2(int widget352, int widget353, int widget354) {
      int widget355 = client.player.currentScreenHandler.syncId;
      int widget356 = getSlot4(widget352, widget353);
      int widget357 = getSlot4(widget352, widget354);
      ClientPlayerEntity widget358 = client.player;
      SlotActionType slotActionType = SlotActionType.PICKUP;
      client.interactionManager.clickSlot(widget355, widget356, 0, slotActionType, (PlayerEntity)widget358);
      ClientPlayerEntity widget359 = client.player;
      SlotActionType slotActionType2 = SlotActionType.PICKUP;
      client.interactionManager.clickSlot(widget355, widget357, 0, slotActionType2, (PlayerEntity)widget359);
      ClientPlayerEntity widget360 = client.player;
      SlotActionType slotActionType3 = SlotActionType.PICKUP;
      client.interactionManager.clickSlot(widget355, widget356, 0, slotActionType3, (PlayerEntity)widget360);
   }

   private static int getSlot4(int slot457, int slot458) {
      int setting655;
      if (slot458 < 9) {
         setting655 = slot458 + 27;
      } else {
         setting655 = slot458 - 9;
      }

      return slot457 + setting655;
   }

   private boolean isSetting5(Item setting656) {
      return ((ItemListSetting)this.items).isEvent17(setting656);
   }

   private Boolean isPutInVisible() {
      return (Boolean)this.module100.getValue();
   }

   private Boolean isSortVisible() {
      return (Boolean)this.module100.getValue();
   }
}
