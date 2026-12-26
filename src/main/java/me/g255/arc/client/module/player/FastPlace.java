package me.g255.arc.client.module.player;

import java.util.concurrent.TimeUnit;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.mixin.MinecraftClientMixin2;
import me.g255.arc.client.model.player.FastPlaceWhitelistBlacklistMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.ItemListSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.world.BlockStateUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class FastPlace extends ClientModule {
   private final StopwatchImpl stopwatchImpl = new StopwatchImpl();
   Setting selection = this.registerSetting(new EnumSetting("Selection", "The selection of items to apply fast placements", FastPlaceWhitelistBlacklistMode.WHITELIST, FastPlaceWhitelistBlacklistMode.values()));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "Fast place click delay", 0, 1, 4));
   Setting startDelay = this.registerSetting(new NumberSetting("StartDelay", "Fast place start delay", 0.0F, 0.0F, 1.0F));
   Setting ghostFix = this.registerSetting(new BooleanSetting("GhostFix", "Fixes item ghosting issue on some servers", false));
   Setting whitelist = this.registerSetting(new ItemListSetting("Whitelist", "Valid item whitelist", Items.EXPERIENCE_BOTTLE, Items.SNOWBALL, Items.EGG));
   Setting blacklist = this.registerSetting(new ItemListSetting("Blacklist", "Valid item blacklist", Items.ENDER_PEARL, Items.ENDER_EYE));
   public static boolean isModule70;

   public FastPlace() {
      super("FastPlace", "Place items and blocks faster", ModuleCategory.PLAYER);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (!client.options.useKey.isPressed()) {
            this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
         } else if (this.stopwatchImpl.isTimestamp4((Number)this.startDelay.getValue(), TimeUnit.SECONDS)
            && ((MinecraftClientMixin2)client).hookGetItemUseCooldown() > (Integer)this.delay.getValue()) {
            ClientPlayerEntity event1353 = client.player;
            if (this.isSetting21(event1353.getMainHandStack())) {
               if ((Boolean)this.ghostFix.getValue()) {
                  Managers.serverManager.sendSequencedPacket(FastPlace::createSetting61);
               }

               ((MinecraftClientMixin2)client).hookSetItemUseCooldown((Integer)this.delay.getValue());
            }
         }
      }
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (client.player != null && client.world != null) {
         Packet event1354 = sendImmediatelyEvent.getPacket();
         if (event1354 instanceof PlayerInteractBlockC2SPacket && (Boolean)this.ghostFix.getValue() && !sendImmediatelyEvent.isEvent21()) {
            ClientPlayerEntity event1355 = client.player;
            ClientPlayerEntity event1356 = event1355;
            Hand hand = ((PlayerInteractBlockC2SPacket)event1354).getHand();
            if (this.isSetting21(event1356.getStackInHand(hand))) {
               ClientWorld event1357 = client.world;
               BlockPos pos = ((PlayerInteractBlockC2SPacket)event1354).getBlockHitResult().getBlockPos();
               if (!BlockStateUtils.isPosition32(event1357.getBlockState(pos))) {
                  sendImmediatelyEvent.cancel();
               }
            }
         }
      }
   }

   private boolean isSetting21(ItemStack stack) {
      return switch ((FastPlaceWhitelistBlacklistMode)this.selection.getValue()) {
         case WHITELIST -> ((ItemListSetting)this.whitelist).isEvent17(stack.getItem());
         case BLACKLIST -> {
            if (!((ItemListSetting)this.blacklist).isEvent17(stack.getItem())) {
               yield true;
            } else {
               yield false;
            }
         }
         case targetPLAYER -> true;
      };
   }

   private static Packet createSetting61(int setting657) {
      return new PlayerInteractItemC2SPacket(client.player.getActiveHand(), setting657, client.player.getYaw(), client.player.getPitch());
   }

   private static MatchException createPacket61() {
      return new MatchException(null, null);
   }
}
