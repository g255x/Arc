package me.g255.arc.client.module.combat;

import java.awt.Color;
import java.util.Iterator;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.render.RenderEvent;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ArmorAlert extends ClientModule {
   Setting percent = this.registerSetting(new NumberSetting("Percent", "yes.", 1, 20, 100));
   Setting module30 = this.registerSetting(new BooleanSetting("HUD", "Render warning on your screen", true));
   Setting offset = this.registerSetting(new NumberSetting("Offset", "Indicator offset", -200, 0, 200, this.module30::getValue));
   Setting color = this.registerSetting(new ColorSetting("Color", "Indicator color", Color.RED, this.module30::getValue));
   boolean[] isModule22 = new boolean[]{false, false, false, false};
   int module29;
   public static boolean isModule21;

   public ArmorAlert() {
      super("ArmorAlert", "", ModuleCategory.COMBAT);
   }

   @Override
   protected void onDisable() {
      this.isModule22 = new boolean[]{false, false, false, false};
   }

   @EventListener
   public void createEvent66(TickEntitiesPreEvent tickEntitiesPreEvent) {
      int event754 = -1;
      Iterator event755 = client.player.getInventory().armor.iterator();

      while (event755.hasNext()) {
         ItemStack stack = (ItemStack)event755.next();
         if (++event754 >= 4) {
            break;
         }

         if (!stack.isEmpty()) {
            Item chat39 = stack.getItem();
            if (chat39 instanceof ArmorItem) {
               int chat40 = this.computeColor34(stack);
               if (chat40 >= (Integer)this.percent.getValue()) {
                  this.isModule22[event754] = false;
                  continue;
               }

               label50:
               while (true) {
                  this.module29 = chat40;

                  label48:
                  while (true) {
                     if (!this.isModule22[event754]) {
                        ChatUtils.sendMessageWithId("§4Your " + ((ArmorItem)chat39).getSlotType().getName() + " is at " + chat40 + "%!", this.hashCode() + event754);
                        this.isModule22[event754] = true;
                     }

                     while (event755.hasNext()) {
                        stack = (ItemStack)event755.next();
                        if (++event754 >= 4) {
                           return;
                        }

                        if (!stack.isEmpty()) {
                           chat39 = stack.getItem();
                           if (chat39 instanceof ArmorItem) {
                              chat40 = this.computeColor34(stack);
                              if (chat40 < (Integer)this.percent.getValue()) {
                                 if (chat40 < this.module29) {
                                    continue label50;
                                 }
                                 continue label48;
                              }

                              this.isModule22[event754] = false;
                              continue;
                           }
                        }

                        this.isModule22[event754] = false;
                     }

                     return;
                  }
               }
            }
         }

         this.isModule22[event754] = false;
      }
   }

   @EventListener
   public void onRender(RenderEvent renderEvent) {
      if ((Boolean)this.module30.getValue()) {
         boolean[] flags = this.isModule22;
         int event756 = flags.length;

         for (int index81 = 0; index81 < event756; index81++) {
            if (flags[index81]) {
               String str = "Low durability (" + this.module29 + "%)";
               RenderUtils.computeGlyph3(
                  renderEvent.getContext(),
                  str,
                  client.getWindow().getScaledWidth() / 2.0F - RenderUtils.getTextWidth(str) / 2.0F,
                  client.getWindow().getScaledHeight() / 2.0F + RenderUtils.getTextHeight() - ((Integer)this.offset.getValue()).intValue(),
                  ((Color)this.color.getValue()).getRGB()
               );
               break;
            }
         }
      }
   }

   int computeColor34(ItemStack stack) {
      return (int)((stack.getMaxDamage() - stack.getDamage()) / Math.max(0.1, stack.getMaxDamage()) * 100.0);
   }
}
