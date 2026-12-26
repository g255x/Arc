package me.g255.arc.client.module.misc;

import net.minecraft.text.Text;
import me.g255.arc.client.event.player.CollectPlayerEntriesEvent;
import me.g255.arc.client.event.player.GetPlayerNameEvent;
import me.g255.arc.client.event.render.RenderEvent2;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ColorHelper;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ExtraTab extends ClientModule {
   Setting size = this.registerSetting(new NumberSetting("Size", "The number of players to show", 80, 200, 1000));
   Setting columns = this.registerSetting(new NumberSetting("Columns", "The number columns to show.", 1, 20, 100));
   Setting targetFriend = this.registerSetting(new BooleanSetting("Self", "Highlights yourself in the tab list.", false));
   Setting friends = this.registerSetting(new BooleanSetting("Friends", "Highlights friends in the tab list.", true));

   public ExtraTab() {
      super("ExtraTab", "Expands the tab list size to allow for more players", ModuleCategory.MOVEMENT25);
   }

   @EventListener
   public void onGetPlayerName(GetPlayerNameEvent getPlayerNameEvent) {
      String[] friend61 = getPlayerNameEvent.getText().getString().split(" ");
      if ((Boolean)this.targetFriend.getValue()) {
         int friend62 = friend61.length;

         for (int index156 = 0; index156 < friend62; index156++) {
            String str = friend61[index156];
            String friend63 = this.createEvent59(str);
            String friend64 = client.getGameProfile().getName();
            if (friend63.equals(friend64)) {
               getPlayerNameEvent.cancel();
               getPlayerNameEvent.setText(Text.of("§s" + getPlayerNameEvent.getText().getString()));
               return;
            }
         }
      }

      if ((Boolean)this.friends.getValue() && ColorHelper.createFriend4().isSetting49()) {
         int friend65 = friend61.length;

         for (int index157 = 0; index157 < friend65; index157++) {
            String friend66 = friend61[index157];
            String friend67 = this.createEvent59(friend66);
            if (Managers.friendManager.isColor20(friend67)) {
               getPlayerNameEvent.cancel();
               getPlayerNameEvent.setText(Text.of("§g" + getPlayerNameEvent.getText().getString()));
               break;
            }
         }
      }
   }

   @EventListener
   public void onCollectPlayerEntries(CollectPlayerEntriesEvent collectPlayerEntriesEvent) {
      collectPlayerEntriesEvent.cancel();
      collectPlayerEntriesEvent.getEvent4((Integer)this.size.getValue());
   }

   @EventListener
   public void onRenderEvent2(RenderEvent2 renderEvent2) {
      renderEvent2.cancel();
      renderEvent2.getEvent57((Integer)this.columns.getValue());
   }

   private String createEvent59(String str) {
      StringBuilder stringBuilder = new StringBuilder();
      char[] event975 = str.toCharArray();
      int event976 = event975.length;

      label23:
      for (int index158 = 0; index158 < event976; index158++) {
         char event977 = event975[index158];
         if (event977 == 167) {
            while (++index158 < event976) {
               if (event975[index158] != 167) {
                  continue label23;
               }
            }
            break;
         } else {
            stringBuilder.append(event977);
         }
      }

      return stringBuilder.toString();
   }
}
