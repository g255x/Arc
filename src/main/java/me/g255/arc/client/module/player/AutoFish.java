package me.g255.arc.client.module.player;

import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundEvents;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.model.player.ClientActionRequest;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoFish extends ClientModule {
   Setting openInventory = this.registerSetting(new BooleanSetting("OpenInventory", "Allows you to fish while in the inventory", true));
   Setting castingDelay = this.registerSetting(new NumberSetting("CastingDelay", "The delay between fishing rod casts", 10, 15, 25));
   Setting maxSoundDist = this.registerSetting(new NumberSetting("MaxSoundDist", "The maximum distance from the splash sound", 0.0F, 2.0F, 5.0F));
   private boolean isModule64;
   private int module96;
   private int module97;
   public static boolean isModule65;

   public AutoFish() {
      super("AutoFish", "Automatically casts and reels fishing rods", ModuleCategory.PLAYER);
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null) {
         Packet event1337 = channelRead0Event.getPacket();
         if (event1337 instanceof PlaySoundS2CPacket) {
            PlaySoundS2CPacket playSoundS2CPacket = (PlaySoundS2CPacket)event1337;
            if (((PlaySoundS2CPacket)event1337).getSound().value() == SoundEvents.ENTITY_FISHING_BOBBER_SPLASH
               && client.player.getMainHandStack().getItem() == Items.FISHING_ROD) {
               FishingBobberEntity fishingBobberEntity = client.player.fishHook;
               if (fishingBobberEntity == null || fishingBobberEntity.getPlayerOwner() != client.player) {
                  return;
               }

               double event1338 = playSoundS2CPacket.getX();
               double event1339 = playSoundS2CPacket.getZ();
               double event1340 = playSoundS2CPacket.getY();
               double event1341 = event1338;
               if (fishingBobberEntity.squaredDistanceTo(event1341, event1340, event1339) <= ((Float)this.maxSoundDist.getValue()).floatValue()) {
                  this.isModule64 = true;
                  this.module96 = 4;
               }
            }
         }
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (client.currentScreen == null || client.currentScreen instanceof ChatScreen || (Boolean)this.openInventory.getValue()) {
            if (client.player.getMainHandStack().getItem() != Items.FISHING_ROD) {
               return;
            }

            FishingBobberEntity fishingBobberEntity = client.player.fishHook;
            if ((fishingBobberEntity == null || fishingBobberEntity.getHookedEntity() != null) && this.module97 <= 0) {
               ((ClientActionRequest)client).setTarget3();
               this.module97 = (Integer)this.castingDelay.getValue();
               return;
            }

            if (this.isModule64) {
               if (this.module96 <= 0) {
                  ((ClientActionRequest)client).setTarget3();
                  this.isModule64 = false;
                  return;
               }

               this.module96--;
            }
         }

         this.module97--;
      }
   }
}
