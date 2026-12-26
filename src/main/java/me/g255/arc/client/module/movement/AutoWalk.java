package me.g255.arc.client.module.movement;

import net.minecraft.client.option.KeyBinding;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.model.movement.KeyBindingResetAccess;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.movement.BaritoneUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoWalk extends ClientModule {
   private static AutoWalk INSTANCE;
   Setting module69 = this.registerSetting(new BooleanSetting("Lock", "Stops movement when sneaking or jumping", false));

   public AutoWalk() {
      super("AutoWalk", "Automatically moves forward", ModuleCategory.MOVEMENT);
      INSTANCE = this;
   }

   public static AutoWalk createModule20() {
      return INSTANCE;
   }

   @Override
   public void enable() {
      if (client.options != null) {
         ((KeyBindingResetAccess)client.options.forwardKey).setKey();
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (Bootstrap.isMouse() && BaritoneUtils.isMovement7()) {
            return;
         }

         KeyBinding keyBinding;
         boolean isSetting163;
         label26: {
            KeyBinding keyBinding2;
            label25: {
               KeyBinding setting529 = client.options.forwardKey;
               isSetting163 = client.options.sneakKey.isPressed();
               keyBinding = setting529;
               if (!isSetting163) {
                  setting529 = keyBinding;
                  Setting setting530 = this.module69;
                  keyBinding2 = setting529;
                  if (!(Boolean)setting530.getValue()) {
                     break label25;
                  }

                  setting529 = keyBinding2;
                  isSetting163 = client.options.jumpKey.isPressed();
                  keyBinding = setting529;
                  if (!isSetting163) {
                     setting529 = keyBinding2;
                     isSetting163 = client.player.isOnGround();
                     keyBinding = setting529;
                     if (isSetting163) {
                        break label25;
                     }
                  }
               }

               setting529 = keyBinding;
               isSetting163 = false;
               keyBinding = setting529;
               break label26;
            }

            KeyBinding keyBinding3 = keyBinding2;
            isSetting163 = true;
            keyBinding = keyBinding3;
         }

         KeyBinding keyBinding4 = keyBinding;
         boolean targetIsKey = isSetting163;
         keyBinding4.setPressed(targetIsKey);
      }
   }
}
