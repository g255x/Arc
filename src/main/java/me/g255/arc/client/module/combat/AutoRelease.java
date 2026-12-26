package me.g255.arc.client.module.combat;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoRelease extends ClientModule {
   Setting crossbow = this.registerSetting(new BooleanSetting("Crossbow", "Automatically releases crossbow when fully charged", false));
   Setting ticks = this.registerSetting(new NumberSetting("Ticks", "Ticks before releasing the bow charge", 3, 5, 20));
   Setting tPSSync = this.registerSetting(new BooleanSetting("TPS-Sync", "Sync bow release to server ticks", false));
   public static boolean isModule23;

   public AutoRelease() {
      super("AutoRelease", "Automatically releases a charged bow", ModuleCategory.COMBAT);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (!SelfBow.createPlayer7().isEnabled()) {
         if (tickPreEvent.getEventPhase() == EventPhase.otherEVENT) {
            ItemStack stack = client.player.getMainHandStack();
            if (stack.getItem() == Items.BOW) {
               float event766;
               if ((Boolean)this.tPSSync.getValue()) {
                  event766 = 20.0F - Managers.entityManager.computeEvent96();
               } else {
                  event766 = 0.0F;
               }

               if (client.player.getItemUseTime() + event766 >= ((Integer)this.ticks.getValue()).intValue()) {
                  Managers.serverManager.sendPacket('\uf560', new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
                  client.player.stopUsingItem();
               }
            } else if ((Boolean)this.crossbow.getValue() && stack.getItem() == Items.CROSSBOW) {
               float packet106 = client.player.getItemUseTime();
               ItemStack packet107 = client.player.getMainHandStack();
               ClientPlayerEntity packet108 = client.player;
               if (packet106 / CrossbowItem.getPullTime(packet107, (LivingEntity)packet108) > 1.0F) {
                  Managers.serverManager.sendPacket('\uf560', new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
                  client.player.stopUsingItem();
                  Hand hand = Hand.MAIN_HAND;
                  ClientPlayerEntity packet109 = client.player;
                  client.interactionManager.interactItem((PlayerEntity)packet109, hand);
               }
            }
         }
      }
   }
}
