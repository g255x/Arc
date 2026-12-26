package me.g255.arc.client.manager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Predicate;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.MouseButtonEvent;
import me.g255.arc.client.event.OnKeyEvent;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class PlayerScreenManager {
   private final Set set = new HashSet();
   public static boolean isEvent158;

   public PlayerScreenManager() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      for (Object event373 : new ArrayList(this.set)) {
         KeybindAction unidentifiedHelper17 = (KeybindAction)event373;

         try {
            if (unidentifiedHelper17.createValue35() != -1 && unidentifiedHelper17.currentIsConfig) {
               unidentifiedHelper17.createConfig9();
               if (unidentifiedHelper17.lastIsConfig) {
                  unidentifiedHelper17.computeValue6();
               }
            }
         } catch (Throwable throwable) {
            Bootstrap.logError("Bind release failed: " + unidentifiedHelper17.getText() + " -> " + throwable);
         }
      }
   }

   /**
    * 按键分发。
    *
    * <p>这里必须遍历快照：模块 toggle 的时候会往这个集合里增删绑定
    * （Offhand / AutoPotion / MainHand / Blink / Teleport / Ping2 / PlayerModule 等都会
    * 在运行期调 akr / aks），直接迭代 HashSet 会抛 ConcurrentModificationException，
    * 循环中断后同键的其它绑定就不会执行——表现为"两个模块绑同一个键只有一个生效"。
    */
   @EventListener
   public void onOnKey(OnKeyEvent onKeyEvent) {
      if (Mc.client.player != null && Mc.client.world != null) {
         if (!this.set.isEmpty()) {
            // 关键：屏幕上是否有界面要在分发前一次性取好。
            // 某些模块（UI / 背包整理 / Binds 之类）切换时会打开界面，
            // 如果每个绑定都实时判断 currentScreen，那么 UI 先执行后，
            // 同一按键上排在后面的绑定就会被全部跳过（只看到第一个模块的通知）。
            boolean screenFree = Mc.client.currentScreen == null;
            for (Object event374 : new ArrayList(this.set)) {
               KeybindAction unidentifiedHelper17 = (KeybindAction)event374;

               try {
                  if (unidentifiedHelper17.createValue35() < 1000 && onKeyEvent.getEvent18() != -1 && onKeyEvent.getEvent18() == unidentifiedHelper17.createValue35()) {
                     if (onKeyEvent.getEvent19() == 1 && screenFree) {
                        unidentifiedHelper17.createConfig8();
                        unidentifiedHelper17.computeValue6();
                     } else if (onKeyEvent.getEvent19() == 0 && unidentifiedHelper17.currentIsConfig) {
                        unidentifiedHelper17.createConfig9();
                        if (unidentifiedHelper17.lastIsConfig) {
                           unidentifiedHelper17.computeValue6();
                        }
                     }
                  }
               } catch (Throwable throwable) {
                  Bootstrap.logError("Keybind dispatch failed: " + unidentifiedHelper17.getText() + " -> " + throwable);
               }
            }
         }
      }
   }

   @EventListener
   public void onMouseButton(MouseButtonEvent mouseButtonEvent) {
      if (Mc.client.player != null && Mc.client.world != null) {
         if (!this.set.isEmpty()) {
            boolean screenFree = Mc.client.currentScreen == null;
            for (Object event375 : new ArrayList(this.set)) {
               KeybindAction unidentifiedHelper17 = (KeybindAction)event375;

               try {
                  if (unidentifiedHelper17.createValue35() >= 1000 && mouseButtonEvent.getEvent29() != -1 && mouseButtonEvent.getEvent29() + 1000 == unidentifiedHelper17.createValue35()) {
                     if (mouseButtonEvent.getEvent30() == 1 && screenFree) {
                        unidentifiedHelper17.createConfig8();
                        unidentifiedHelper17.computeValue6();
                     } else if (mouseButtonEvent.getEvent30() == 0 && unidentifiedHelper17.currentIsConfig) {
                        unidentifiedHelper17.createConfig9();
                        if (unidentifiedHelper17.lastIsConfig) {
                           unidentifiedHelper17.computeValue6();
                        }
                     }
                  }
               } catch (Throwable throwable) {
                  Bootstrap.logError("Mouse bind dispatch failed: " + unidentifiedHelper17.getText() + " -> " + throwable);
               }
            }
         }
      }
   }

   public void createWidget10(KeybindAction unidentifiedHelper17, int widget130) {
      final KeybindAction unidentifiedHelper172 = unidentifiedHelper17;
      KeybindAction unidentifiedHelper173 = this.findMovement(new Predicate() {
         @Override
         public boolean test(Object unidentifiedHelper17) {
            return PlayerScreenManager.isFlag34(unidentifiedHelper172, (KeybindAction)unidentifiedHelper17);
         }
      });
      if (unidentifiedHelper173 != null) {
         unidentifiedHelper173.createValue36(widget130);
      }
   }

   public void setWidget4(KeybindAction... value) {
      int widget131 = value.length;

      for (int index61 = 0; index61 < widget131; index61++) {
         KeybindAction unidentifiedHelper17 = value[index61];
         this.setMovement(unidentifiedHelper17);
      }
   }

   public void setMovement(KeybindAction unidentifiedHelper17) {
      this.set.add(unidentifiedHelper17);
   }

   public void setMovement2(KeybindAction unidentifiedHelper17) {
      this.set.remove(unidentifiedHelper17);
   }

   public KeybindAction findMovement(Predicate predicate) {
      return (KeybindAction)this.set.stream().filter(predicate).findFirst().orElse(null);
   }

   public Collection getSet() {
      return this.set;
   }

   static boolean isFlag34(KeybindAction unidentifiedHelper17, KeybindAction unidentifiedHelper172) {
      String prevText = unidentifiedHelper172.getConfigKey();
      String str = unidentifiedHelper17.getConfigKey();
      return prevText.equals(str);
   }
}
