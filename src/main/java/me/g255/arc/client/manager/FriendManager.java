package me.g255.arc.client.manager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import me.g255.arc.client.Mc;
import me.g255.arc.client.model.config.FriendType;
import me.g255.arc.client.module.ColorHelper;
import me.g255.arc.client.utils.chat.ChatUtils;

public class FriendManager {
   private final ConcurrentMap concurrentMap = new ConcurrentHashMap();

   public boolean isFriend8(String str, FriendType unidentifiedOption2) {
      boolean otherIsFriend;
      if (this.concurrentMap.get(str) == unidentifiedOption2) {
         otherIsFriend = true;
      } else {
         otherIsFriend = false;
      }

      return otherIsFriend;
   }

   public boolean isColor20(String str) {
      return !ColorHelper.createFriend4().isSetting49() ? false : this.isFriend8(str, FriendType.CONFIG);
   }

   public boolean isColor21(PlayerEntity color67) {
      return !ColorHelper.createFriend4().isSetting49() ? false : this.isFriend8(color67.getGameProfile().getName(), FriendType.CONFIG);
   }

   public boolean isColor22(String str) {
      return this.isFriend8(str, FriendType.CONFIG);
   }

   public boolean isColor23(Text color68) {
      if (!ColorHelper.createFriend4().isSetting49()) {
         return false;
      }

      boolean lastIsColor;
      if (color68 != null && this.isFriend8(color68.getString(), FriendType.CONFIG)) {
         lastIsColor = true;
      } else {
         lastIsColor = false;
      }

      return lastIsColor;
   }

   public void computePlayer6(String str, FriendType unidentifiedOption2) {
      if (Mc.client.player != null) {
         String player6 = Mc.client.player.getDisplayName().getString();
         if (str.equals(player6)) {
            return;
         }
      }

      if ((FriendType)this.concurrentMap.get(str) != null) {
         this.concurrentMap.replace(str, unidentifiedOption2);
      } else {
         this.concurrentMap.put(str, unidentifiedOption2);
      }
   }

   public void computeFriend7(String str) {
      this.computePlayer6(str, FriendType.CONFIG);
      if (ColorHelper.createFriend4().isSetting48() && Mc.client.world != null) {
         Iterator tempFriend = Mc.client.player.networkHandler.getPlayerList().iterator();

         while (tempFriend.hasNext()) {
            String[] newFriend = ((PlayerListEntry)tempFriend.next()).getProfile().getName().split(" ");
            int oldFriend = newFriend.length;

            for (int index58 = 0; index58 < oldFriend; index58++) {
               if (newFriend[index58].equals(str)) {
                  ChatUtils.computeChat("msg " + str + " I just added you as a friend on Arc!");
                  break;
               }
            }
         }
      }
   }

   public void computeFriend8(Text friend2) {
      this.computeFriend7(friend2.getString());
   }

   public FriendType createMovement15(String str) {
      return (FriendType)this.concurrentMap.remove(str);
   }

   public FriendType createMovement16(Text movement40) {
      ConcurrentMap movement41 = this.concurrentMap;
      String str = movement40.getString();
      return (FriendType)movement41.remove(str);
   }

   public Collection createMovement17(FriendType unidentifiedOption2) {
      ArrayList arrayList = new ArrayList();
      Iterator movement42 = this.concurrentMap.entrySet().iterator();

      while (movement42.hasNext()) {
         Entry entry = (Entry)movement42.next();
         if (entry.getValue() == unidentifiedOption2) {
            ArrayList movement43 = arrayList;
            String str = (String)entry.getKey();
            movement43.add(str);
         }
      }

      return arrayList;
   }

   public Collection computeEntries() {
      return this.createMovement17(FriendType.CONFIG);
   }
}
