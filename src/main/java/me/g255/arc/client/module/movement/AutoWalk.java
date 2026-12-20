package me.g255.arc.client.module.movement;

import net.minecraft.client.option.KeyBinding;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.model.movement.UnidentifiedInterface14;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.movement.UnidentifiedUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoWalk extends ClientModule {
   private static AutoWalk INSTANCE;
   Setting lock = this.registerSetting(new BooleanSetting("Lock", "Stops movement when sneaking or jumping", false));

   public AutoWalk() {
      super("AutoWalk", "Automatically moves forward", ModuleCategory.MOVEMENT);
      INSTANCE = this;
   }

   public static AutoWalk eV() {
      return INSTANCE;
   }

   @Override
   public void awe() {
      if (client.options != null) {
         ((UnidentifiedInterface14)client.options.forwardKey).WK();
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.PRE) {
         if (Bootstrap.NV() && UnidentifiedUtils.eP()) {
            return;
         }

         KeyBinding keyBinding;
         boolean flag;
         label26: {
            KeyBinding keyBinding2;
            label25: {
               KeyBinding temp = client.options.forwardKey;
               flag = client.options.sneakKey.isPressed();
               keyBinding = temp;
               if (!flag) {
                  temp = keyBinding;
                  Setting setting2 = this.lock;
                  keyBinding2 = temp;
                  if (!(Boolean)setting2.atx()) {
                     break label25;
                  }

                  temp = keyBinding2;
                  flag = client.options.jumpKey.isPressed();
                  keyBinding = temp;
                  if (!flag) {
                     temp = keyBinding2;
                     flag = client.player.isOnGround();
                     keyBinding = temp;
                     if (flag) {
                        break label25;
                     }
                  }
               }

               temp = keyBinding;
               flag = false;
               keyBinding = temp;
               break label26;
            }

            KeyBinding keyBinding3 = keyBinding2;
            flag = true;
            keyBinding = keyBinding3;
         }

         KeyBinding keyBinding4 = keyBinding;
         boolean flag2 = flag;
         keyBinding4.setPressed(flag2);
      }
   }
}
