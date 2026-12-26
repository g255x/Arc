package me.g255.arc.client.module.misc;

import net.minecraft.client.MinecraftClient;
import net.minecraft.world.World;
import net.minecraft.network.packet.s2c.play.PlayerRemoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Action;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.network.PlayerListEntry;
import java.util.function.Predicate;
import java.util.function.Consumer;
import java.util.UUID;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Entry;
import me.g255.arc.client.api.EquipmentCheckState;
import me.g255.arc.client.event.OnGameJoinEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.player.OnEntityEquipmentUpdateEvent;
import me.g255.arc.client.event.player.UpdateDeathEvent;
import me.g255.arc.client.event.world.AddEntityEvent;
import me.g255.arc.client.event.world.RemoveEntityEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.player.PlayerWorldOtherClientPlayerEntity;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class ChatNotifier extends ClientModule {
   Setting totemPop = this.registerSetting(new BooleanSetting("TotemPop", "Notifies in chat when a player pops a totem", true));
   Setting visualRange = this.registerSetting(new BooleanSetting("VisualRange", "Notifies in chat when player enters visual range", false));
   Setting sounds = this.registerSetting(new BooleanSetting("Sounds", "Plays sound when player enters visual range", true));
   Setting ignoreNakeds = this.registerSetting(new BooleanSetting("IgnoreNakeds", "Ignore players with no items", false));
   Setting totem3 = this.registerSetting(new BooleanSetting("Join", "Notifies in chat when a player joins", false));
   Setting leave = this.registerSetting(new BooleanSetting("Leave", "Notifies in chat when a player leaves", false));
   Setting friends = this.registerSetting(new BooleanSetting("Friends", "Notifies for friends", false));
   Setting totem2 = this.registerSetting(new BooleanSetting("Grim", "Notifies you if the server you join is running Grim", false));
   public static boolean at;

   public ChatNotifier() {
      super("ChatNotifier", "Notifies in chat", ModuleCategory.MOVEMENT25);
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null) {
         Packet totem60 = channelRead0Event.getPacket();
         if (totem60 instanceof EntityStatusS2CPacket && ((EntityStatusS2CPacket)totem60).getStatus() == 35 && (Boolean)this.totemPop.getValue()) {
            Entity totem61 = ((EntityStatusS2CPacket)totem60).getEntity((World)client.world);
            if (!(totem61 instanceof LivingEntity)) {
               return;
            }

            int totem62 = Managers.entityEntityStatusS2CPacketManager.createEvent37(totem61);
            String str = totem61.getName().getString();
            boolean isTotem7 = Managers.friendManager.isColor20(str);
            if (isTotem7 && !(Boolean)this.friends.getValue()) {
               return;
            }

            String totem63 = totem61 == client.player ? "§fYou" : "§f" + str;
            ChatUtils.sendMessageWithId(totem63 + "§s popped §f" + totem62 + "§s totems", totem61.hashCode() + this.hashCode() + 1);
         }

         totem60 = channelRead0Event.getPacket();
         if (totem60 instanceof PlayerListS2CPacket && (Boolean)this.totem3.getValue()) {
            if (!((PlayerListS2CPacket)totem60).getActions().contains(Action.ADD_PLAYER)) {
               return;
            }

            if (client.player.age < 20) {
               return;
            }

            Predicate predicate = event970 -> this.isFile8((Entry)event970);
            Predicate predicate2 = event971 -> this.isChat2((Entry)event971);
            Consumer consumer = event972 -> this.computeFriend5((Entry)event972);
            ((PlayerListS2CPacket)totem60).getEntries().stream().filter(predicate).filter(predicate2).forEach(consumer);
         }

         totem60 = channelRead0Event.getPacket();
         if (totem60 instanceof PlayerRemoveS2CPacket) {
            List list = ((PlayerRemoveS2CPacket)totem60).profileIds();
            if (!(Boolean)this.leave.getValue()) {
               return;
            }

            if (client.getNetworkHandler() == null) {
               return;
            }

            Iterator packet199 = list.iterator();

            while (packet199.hasNext()) {
               UUID file14 = (UUID)packet199.next();
               String friend39 = null;
               Iterator file15 = new ArrayList(client.getNetworkHandler().getPlayerList()).iterator();

               while (file15.hasNext()) {
                  PlayerListEntry playerListEntry = (PlayerListEntry)file15.next();
                  if (playerListEntry != null) {
                     GameProfile gameProfile = playerListEntry.getProfile();
                     if (gameProfile.getId().equals(file14)) {
                        friend39 = gameProfile.getName();
                        break;
                     }
                  }
               }

               if (friend39 != null) {
                  boolean oldIsFriend = Managers.friendManager.isColor20(friend39);
                  if (oldIsFriend && !(Boolean)this.friends.getValue()) {
                     return;
                  }

                  String friend40 = oldIsFriend ? "§g" : "§7";
                  ChatUtils.sendMessageWithId(friend40 + friend39 + "§f has left the server", friend39.hashCode() + this.hashCode() + 2);
               }
            }
         }
      }
   }

   @EventListener
   public void onAddEntity(AddEntityEvent addEntityEvent) {
      if ((Boolean)this.visualRange.getValue()) {
         Entity friend41 = addEntityEvent.getEntity();
         if (friend41 instanceof PlayerEntity) {
            PlayerEntity friend42 = (PlayerEntity)friend41;
            if (!(addEntityEvent.getEntity() instanceof PlayerWorldOtherClientPlayerEntity)) {
               String str = addEntityEvent.getEntity().getName().getString();
               boolean isFriend10 = Managers.friendManager.isColor20(str);
               if ((!isFriend10 || (Boolean)this.friends.getValue()) && addEntityEvent.getEntity() != client.player) {
                  if ((Boolean)this.ignoreNakeds.getValue()) {
                     ((EquipmentCheckState)addEntityEvent.getEntity()).computeVelocity(true);
                  } else {
                     MinecraftClient friend43 = client;
                     String friend44 = str;
                     final PlayerEntity friend45 = friend42;
                     final String friend46 = friend44;
                     final boolean isFriend11 = isFriend10;
                     final ChatNotifier chatNotifier = this;
                     Runnable runnable = new Runnable() {
                        @Override
                        public void run() {
                           chatNotifier.getChat5(isFriend11, friend46, friend45);
                        }
                     };
                     friend43.executeSync(runnable);
                     if ((Boolean)this.sounds.getValue()) {
                        Managers.soundManager.createEvent63(SoundManager.event123);
                     }
                  }

                  return;
               }

               return;
            }
         }
      }
   }

   @EventListener
   public void onOnEntityEquipmentUpdate(OnEntityEquipmentUpdateEvent onEntityEquipmentUpdateEvent) {
      if ((Boolean)this.ignoreNakeds.getValue() && (Boolean)this.visualRange.getValue()) {
         ClientWorld friend47 = client.world;
         int friend48 = onEntityEquipmentUpdateEvent.getEntityEquipmentUpdateS2CPacket().getEntityId();
         Entity friend49 = friend47.getEntityById(friend48);
         if (friend49 instanceof PlayerEntity && ((EquipmentCheckState)((PlayerEntity)friend49)).isVelocity() && !WorldUtils.isEntity2((PlayerEntity)friend49)) {
            String str = ((PlayerEntity)friend49).getName().getString();
            boolean isFriend12 = Managers.friendManager.isColor20(str);
            MinecraftClient client2 = client;
            String friend50 = str;
            final PlayerEntity friend51 = (PlayerEntity)friend49;
            final String friend52 = friend50;
            final boolean isFriend13 = isFriend12;
            final ChatNotifier chatNotifier = this;
            Runnable runnable = new Runnable() {
               @Override
               public void run() {
                  chatNotifier.getChat4(isFriend13, friend52, friend51);
               }
            };
            client2.executeSync(runnable);
            if ((Boolean)this.sounds.getValue()) {
               Managers.soundManager.createEvent63(SoundManager.event123);
            }

            ((EquipmentCheckState)((PlayerEntity)friend49)).computeVelocity(false);
         }
      }
   }

   @EventListener
   public void onRemoveEntity(RemoveEntityEvent removeEntityEvent) {
      if ((Boolean)this.visualRange.getValue()) {
         Entity friend53 = removeEntityEvent.getEntity();
         if (friend53 instanceof PlayerEntity) {
            PlayerEntity friend54 = (PlayerEntity)friend53;
            if (!(removeEntityEvent.getEntity() instanceof PlayerWorldOtherClientPlayerEntity)) {
               String str = removeEntityEvent.getEntity().getName().getString();
               boolean isFriend14 = Managers.friendManager.isColor20(str);
               if ((!isFriend14 || (Boolean)this.friends.getValue()) && removeEntityEvent.getEntity() != client.player) {
                  MinecraftClient friend55 = client;
                  String friend56 = str;
                  final PlayerEntity friend57 = friend54;
                  final String friend58 = friend56;
                  final boolean isFriend15 = isFriend14;
                  final ChatNotifier chatNotifier = this;
                  Runnable runnable = new Runnable() {
                     @Override
                     public void run() {
                        chatNotifier.getEvent39(isFriend15, friend58, friend57);
                     }
                  };
                  friend55.executeSync(runnable);
                  return;
               }

               return;
            }
         }
      }
   }

   @EventListener
   public void computeTotem(UpdateDeathEvent updateDeathEvent) {
      if ((Boolean)this.totemPop.getValue()) {
         int totem64 = Managers.entityEntityStatusS2CPacketManager.createEvent37(updateDeathEvent.getLiving());
         if (totem64 != 0) {
            String str = updateDeathEvent.getLiving().getName().getString();
            boolean isTotem8 = Managers.friendManager.isColor20(str);
            if ((!isTotem8 || (Boolean)this.friends.getValue()) && updateDeathEvent.getLiving() != client.player) {
               String totem65;
               if (isTotem8) {
                  totem65 = "§g";
               } else {
                  totem65 = "§7";
               }

               ChatUtils.sendMessageWithId(totem65 + str + "§f died after popping §s" + totem64 + "§f totems", updateDeathEvent.getLiving().hashCode() + this.hashCode() + 1);
            }
         }
      }
   }

   @EventListener
   public void onOnGameJoin(OnGameJoinEvent onGameJoinEvent) {
      if ((Boolean)this.totem2.getValue() && !client.isInSingleplayer() && Managers.antiCheatManager.isPosition29()) {
         ChatUtils.sendMessageWithId("This server is running GrimAC", 102);
      }
   }

   void getEvent39(boolean isEvent211, String str, PlayerEntity event973) {
      String event974;
      if (isEvent211) {
         event974 = "§g";
      } else {
         event974 = "§c";
      }

      String chat63 = event974;
      ChatUtils.createChat7("§s[VisualRange] " + chat63 + str + "§f left your visual range", event973.hashCode() + this.hashCode() + 3);
   }

   void getChat4(boolean targetIsChat, String str, PlayerEntity chat64) {
      String chat65;
      if (targetIsChat) {
         chat65 = "§g";
      } else {
         chat65 = "§7";
      }

      String chat66 = chat65;
      ChatUtils.createChat7("§s[VisualRange] " + chat66 + str + "§f entered your visual range", chat64.hashCode() + this.hashCode() + 3);
   }

   void getChat5(boolean prevIsChat, String str, PlayerEntity chat67) {
      String chat68;
      if (prevIsChat) {
         chat68 = "§g";
      } else {
         chat68 = "§7";
      }

      String friend59 = chat68;
      ChatUtils.createChat7("§s[VisualRange] " + friend59 + str + "§f entered your visual range", chat67.hashCode() + this.hashCode() + 3);
   }

   void computeFriend5(Entry entry) {
      String str = entry.profile().getName();
      if (str != null) {
         boolean isFriend16 = Managers.friendManager.isColor20(str);
         if (!(Boolean)this.friends.getValue() && isFriend16) {
            return;
         }

         String friend60;
         if (isFriend16) {
            friend60 = "§g";
         } else {
            friend60 = "§7";
         }

         ChatUtils.sendMessageWithId(friend60 + str + "§f has joined the server", str.hashCode() + this.hashCode() + 2);
      }
   }

   static boolean isChat2(Entry entry) {
      boolean currentIsChat;
      if ((entry.profile().getName() == null || entry.profile().getName().isEmpty()) && entry.profile().getId() == null) {
         currentIsChat = false;
      } else {
         currentIsChat = true;
      }

      return currentIsChat;
   }

   static boolean isFile8(Entry entry) {
      boolean prevIsFile;
      if (entry != null && entry.profile() != null) {
         prevIsFile = true;
      } else {
         prevIsFile = false;
      }

      return prevIsFile;
   }
}
