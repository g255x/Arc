package me.g255.arc.client.module.player;

import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.event.world.InteractBlockEvent;
import me.g255.arc.client.event.world.InteractBlock_2Event;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class NoInteract extends ClientModule {
   private static NoInteract INSTANCE;
   Setting blacklist = this.registerSetting(new BlockListSetting("Blacklist", "Valid block blacklist"));
   Setting border = this.registerSetting(new BooleanSetting("Border", "Prevents interacting with the world border", true));

   public NoInteract() {
      super("NoInteract", "Prevents player from interacting with certain objects", ModuleCategory.PLAYER);
      INSTANCE = this;
   }

   public static NoInteract createModule12() {
      return INSTANCE;
   }

   @EventListener
   public void onInteractBlock(InteractBlockEvent interactBlockEvent) {
      BlockPos pos = interactBlockEvent.getBlockHitResult().getBlockPos();
      BlockState state = client.world.getBlockState(pos);
      if (((BlockListSetting)this.blacklist).isEvent14(state.getBlock())) {
         interactBlockEvent.cancel();
      }
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (client.player != null && client.world != null) {
         Packet setting658 = sendImmediatelyEvent.getPacket();
         if (setting658 instanceof PlayerInteractBlockC2SPacket) {
            BlockPos pos = ((PlayerInteractBlockC2SPacket)setting658).getBlockHitResult().getBlockPos();
            BlockState state = client.world.getBlockState(pos);
            if (((BlockListSetting)this.blacklist).isEvent14(state.getBlock())) {
               sendImmediatelyEvent.cancel();
            }
         }
      }
   }

   @EventListener
   public void onInteractBlock_2(InteractBlock_2Event interactBlock2Event) {
      if ((Boolean)this.border.getValue() && !(client.player.getMainHandStack().getItem() instanceof BlockItem)) {
         interactBlock2Event.cancel();
      }
   }
}
