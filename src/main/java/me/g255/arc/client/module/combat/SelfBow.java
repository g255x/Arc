package me.g255.arc.client.module.combat;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.TippedArrowItem;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.movement.KeyBindingResetAccess;
import me.g255.arc.client.module.Module5;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class SelfBow extends Module5 {
   private static SelfBow INSTANCE;
   private final Set set = new HashSet();
   private int module31;

   public SelfBow() {
      super("SelfBow", "Shoots player with beneficial tipped arrows", ModuleCategory.COMBAT, 755);
      INSTANCE = this;
   }

   public static SelfBow createPlayer7() {
      return INSTANCE;
   }

   @Override
   public void enable() {
      if (client.options != null) {
         ((KeyBindingResetAccess)client.options.useKey).setKey();
         this.set.clear();
      }
   }

   @EventListener
   public void setEvent14(TickEntitiesPreEvent tickEntitiesPreEvent) {
      int event797 = 0;

      label135:
      while (true) {
         PlayerInventory event798 = client.player.getInventory();
         int event799 = event797;
         ItemStack stack = event798.getStack(event799);
         if (!stack.isEmpty() && stack.getItem() instanceof TippedArrowItem) {
            ComponentMap componentMap = stack.getComponents();
            ComponentType componentType = DataComponentTypes.POTION_CONTENTS;
            if (componentMap.contains(componentType)) {
               ComponentMap componentMap2 = stack.getComponents();
               ComponentType componentType2 = DataComponentTypes.POTION_CONTENTS;
               Iterator slot318 = ((List)((PotionContentsComponent)componentMap2.get(componentType2)).getEffects()).iterator();

               while (slot318.hasNext()) {
                  StatusEffectInstance statusEffectInstance = (StatusEffectInstance)slot318.next();
                  if (((StatusEffect)statusEffectInstance.getEffectType().value()).isBeneficial() && !this.set.contains(statusEffectInstance)) {
                     int player9;
                     StatusEffectInstance statusEffectInstance2;
                     label122:
                     while (true) {
                        player9 = event797;
                        statusEffectInstance2 = statusEffectInstance;

                        while (true) {
                           if (player9 != -1) {
                              break label122;
                           }

                           do {
                              if (++event797 >= 36) {
                                 break label122;
                              }

                              stack = client.player.getInventory().getStack(event797);
                           } while (stack.isEmpty() || !(stack.getItem() instanceof TippedArrowItem));

                           ComponentMap componentMap3 = stack.getComponents();
                           ComponentType componentType3 = DataComponentTypes.POTION_CONTENTS;
                           if (componentMap3.contains(componentType3)) {
                              ComponentMap componentMap4 = stack.getComponents();
                              componentType2 = DataComponentTypes.POTION_CONTENTS;
                              slot318 = ((List)((PotionContentsComponent)componentMap4.get(componentType2)).getEffects()).iterator();

                              while (slot318.hasNext()) {
                                 statusEffectInstance = (StatusEffectInstance)slot318.next();
                                 if (((StatusEffect)statusEffectInstance.getEffectType().value()).isBeneficial() && !this.set.contains(statusEffectInstance)) {
                                    continue label122;
                                 }
                              }
                           }
                        }
                     }

                     event797 = -1;
                     int slot319 = 0;

                     do {
                        event798 = client.player.getInventory();
                        int slot320 = slot319;
                        ItemStack widget195 = event798.getStack(slot320);
                        if (!widget195.isEmpty() && widget195.getItem() == Items.BOW) {
                           event797 = slot319;
                           break;
                        }
                     } while (++slot319 < 9);

                     float widget196 = BowItem.getPullProgress(this.module31);
                     if (client.player.getMainHandStack().getItem() == Items.BOW && event797 != -1 && player9 != -1) {
                        this.getMovement2(client.player.getYaw(), -90.0F);
                        if (player9 != 9) {
                           if (client.player.currentScreenHandler.getCursorStack().getItem() != Items.TIPPED_ARROW) {
                              int widget197 = player9;
                              ClientPlayerInteractionManager interaction = client.interactionManager;
                              int widget198;
                              ClientPlayerInteractionManager interaction2;
                              if (widget197 < 9) {
                                 ClientPlayerInteractionManager interaction3 = interaction;
                                 widget198 = player9 + 36;
                                 interaction2 = interaction3;
                              } else {
                                 ClientPlayerInteractionManager interaction4 = interaction;
                                 widget198 = player9;
                                 interaction2 = interaction4;
                              }

                              ClientPlayerInteractionManager interaction5 = interaction2;
                              ClientPlayerEntity widget199 = client.player;
                              SlotActionType slotActionType = SlotActionType.PICKUP;
                              interaction5.clickSlot(0, widget198, 0, slotActionType, (PlayerEntity)widget199);
                           }

                           if (client.player.currentScreenHandler.getCursorStack().getItem() == Items.TIPPED_ARROW) {
                              ClientPlayerEntity widget200 = client.player;
                              SlotActionType slotActionType2 = SlotActionType.PICKUP;
                              client.interactionManager.clickSlot(0, 9, 0, slotActionType2, (PlayerEntity)widget200);
                           }

                           if (!client.player.currentScreenHandler.getCursorStack().isEmpty()) {
                              int widget201 = player9;
                              ClientPlayerInteractionManager interaction6 = client.interactionManager;
                              ClientPlayerInteractionManager interaction7;
                              int widget202;
                              if (widget201 < 9) {
                                 ClientPlayerInteractionManager interaction8 = interaction6;
                                 widget202 = player9 + 36;
                                 interaction7 = interaction8;
                              } else {
                                 ClientPlayerInteractionManager interaction9 = interaction6;
                                 widget202 = player9;
                                 interaction7 = interaction9;
                              }

                              ClientPlayerInteractionManager interaction10 = interaction7;
                              ClientPlayerEntity packet135 = client.player;
                              SlotActionType slotActionType3 = SlotActionType.PICKUP;
                              interaction10.clickSlot(0, widget202, 0, slotActionType3, (PlayerEntity)packet135);
                           }
                        }

                        if (widget196 >= 0.15F) {
                           StatusEffectInstance statusEffectInstance3 = statusEffectInstance2;
                           this.set.add(statusEffectInstance3);
                           client.options.useKey.setPressed(false);
                           Managers.serverManager.sendPacket('\uf560', new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
                           client.player.stopUsingItem();
                           this.module31 = 0;
                        } else {
                           client.options.useKey.setPressed(true);
                           this.module31++;
                        }

                        return;
                     }
                     break label135;
                  }
               }
            }
         }

         if (++event797 >= 36) {
            event797 = -1;

            for (int index128 = 0; index128 < 9; index128++) {
               event798 = client.player.getInventory();
               int slot321 = index128;
               ItemStack slot322 = event798.getStack(slot321);
               if (!slot322.isEmpty() && slot322.getItem() == Items.BOW) {
                  event797 = index128;
                  break;
               }
            }

            BowItem.getPullProgress(this.module31);
            if (client.player.getMainHandStack().getItem() == Items.BOW && event797 != -1) {
            }
            break;
         }
      }

      this.disable();
   }
}
