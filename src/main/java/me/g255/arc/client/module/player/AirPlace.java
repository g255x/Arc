package me.g255.arc.client.module.player;

import java.util.Iterator;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.player.DoItemUseEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.mixin.MinecraftClientMixin2;
import me.g255.arc.client.model.DefaultDegreesMode;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.HitResultWorldHelper;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class AirPlace extends ClientModule {
   private static AirPlace INSTANCE;
   Setting click = this.registerSetting(new BooleanSetting("Click", "Allow manual air place", true));
   Setting range = this.registerSetting(new NumberSetting("Range", "The range to air place", 1.0F, 4.0F, 6.0F, DefaultDegreesMode.DEFAULT));
   Setting fluids = this.registerSetting(new BooleanSetting("Fluids", "Place against fluids", false));
   private int module95;

   public AirPlace() {
      super("AirPlace", "Allows you to place blocks in the air", ModuleCategory.PLAYER);
      INSTANCE = this;
   }

   public static AirPlace createSetting62() {
      return INSTANCE;
   }

   @Override
   public void onDisable() {
      this.module95 = 0;
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (this.module95 > 0) {
         this.module95--;
      }

      if (client.player != null && client.interactionManager != null && (Boolean)this.click.getValue() && tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         HitResult hitResult = client.crosshairTarget;
         if (hitResult instanceof BlockHitResult) {
            ClientWorld event1329 = client.world;
            BlockPos pos = ((BlockHitResult)hitResult).getBlockPos();
            if (!event1329.isAir(pos)) {
               return;
            }
         }

         ItemStack stack = Managers.inventoryTracker.computeSlot12();
         if (!stack.isEmpty() && stack.getItem() instanceof BlockItem && (client.options.useKey.isPressed() || client.options.useKey.wasPressed())) {
            ClientPlayerEntity slot389 = client.player;
            double slot390 = ((Float)this.range.getValue()).floatValue();
            boolean isSlot32 = (Boolean)this.fluids.getValue();
            double packet305 = slot390;
            hitResult = slot389.raycast(packet305, 1.0F, isSlot32);
            if (this.module95 == 0 && !client.player.isUsingItem() && hitResult instanceof BlockHitResult) {
               BlockPos packet306 = BlockPos.ofFloored((Position)((BlockHitResult)hitResult).getPos());
               if (!client.world.isAir(packet306) || this.isColor13(packet306)) {
                  return;
               }

               ((MinecraftClientMixin2)client).hookSetItemUseCooldown(4);
               this.module95 = 5;
               if (HitResultWorldHelper.getInstance().getSetting12()) {
                  Managers.serverManager.sendPacket('\uf560', new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
                  Hand hand = Hand.OFF_HAND;
                  ClientPlayerEntity packet307 = client.player;
                  client.interactionManager.interactBlock(packet307, hand, (BlockHitResult)hitResult);
                  Hand packet308 = Hand.OFF_HAND;
                  client.player.swingHand(packet308, false);
                  Managers.serverManager.sendPacket('\uf560', new HandSwingC2SPacket(Hand.OFF_HAND));
                  Managers.serverManager.sendPacket('\uf560', new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
               } else {
                  Hand packet309 = Hand.MAIN_HAND;
                  ClientPlayerEntity packet310 = client.player;
                  client.interactionManager.interactBlock(packet310, packet309, (BlockHitResult)hitResult);
                  Hand event1330 = Hand.MAIN_HAND;
                  client.player.swingHand(event1330);
               }
            }
         } else {
            this.module95 = 0;
         }
      }
   }

   @EventListener
   public void onDoItemUse(DoItemUseEvent doItemUseEvent) {
      if (this.module95 > 0 && (Boolean)this.click.getValue()) {
         doItemUseEvent.cancel();
      }
   }

   @EventListener
   public void computeEvent51(Render3DContext render3DContext) {
      if (client.player != null && (Boolean)this.click.getValue()) {
         HitResult hitResult = client.crosshairTarget;
         if (hitResult instanceof BlockHitResult) {
            ClientWorld event1331 = client.world;
            BlockPos pos = ((BlockHitResult)hitResult).getBlockPos();
            if (!event1331.isAir(pos)) {
               return;
            }
         }

         ItemStack stack = Managers.inventoryTracker.computeSlot12();
         if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
            ClientPlayerEntity color153 = client.player;
            double color154 = ((Float)this.range.getValue()).floatValue();
            boolean newIsColor = (Boolean)this.fluids.getValue();
            double color155 = color154;
            hitResult = color153.raycast(color155, 1.0F, newIsColor);
            if (hitResult instanceof BlockHitResult) {
               BlockPos color156 = BlockPos.ofFloored((Position)((BlockHitResult)hitResult).getPos());
               if (client.world.isAir(color156) && !this.isColor13(color156)) {
                  render3DContext.boxRenderer.computeColor17(color156, ColorHelper3.getInstance().createSetting89(40), ColorHelper3.getInstance().createSetting89(145), ShapeMode.SIDE);
               }
            }
         }
      }
   }

   private boolean isColor13(BlockPos pos) {
      Iterator color157 = client.world.getEntities().iterator();

      while (color157.hasNext()) {
         Box position370 = ((Entity)color157.next()).getBoundingBox();
         Box box = new Box(pos);
         if (position370.intersects(box)) {
            return true;
         }
      }

      return false;
   }
}
