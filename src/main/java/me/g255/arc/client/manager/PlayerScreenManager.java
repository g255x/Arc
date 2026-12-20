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
import me.g255.arc.client.utils.UnidentifiedHelper17;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class PlayerScreenManager {
   private final Set set = new HashSet();
   public static boolean a;

   public PlayerScreenManager() {
      EventBusImpl.INSTANCE.rD(this);
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      for (Object obj : new ArrayList(this.set)) {
         UnidentifiedHelper17 unidentifiedHelper17 = (UnidentifiedHelper17)obj;

         try {
            if (unidentifiedHelper17.agt() != -1 && unidentifiedHelper17.c) {
               unidentifiedHelper17.agy();
               if (unidentifiedHelper17.d) {
                  unidentifiedHelper17.agq();
               }
            }
         } catch (Throwable throwable) {
            Bootstrap.Ob("Bind release failed: " + unidentifiedHelper17.getText() + " -> " + throwable);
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
            for (Object obj : new ArrayList(this.set)) {
               UnidentifiedHelper17 unidentifiedHelper17 = (UnidentifiedHelper17)obj;

               try {
                  if (unidentifiedHelper17.agt() < 1000 && onKeyEvent.KC() != -1 && onKeyEvent.KC() == unidentifiedHelper17.agt()) {
                     if (onKeyEvent.KD() == 1 && screenFree) {
                        unidentifiedHelper17.agx();
                        unidentifiedHelper17.agq();
                     } else if (onKeyEvent.KD() == 0 && unidentifiedHelper17.c) {
                        unidentifiedHelper17.agy();
                        if (unidentifiedHelper17.d) {
                           unidentifiedHelper17.agq();
                        }
                     }
                  }
               } catch (Throwable throwable) {
                  Bootstrap.Ob("Keybind dispatch failed: " + unidentifiedHelper17.getText() + " -> " + throwable);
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
            for (Object obj : new ArrayList(this.set)) {
               UnidentifiedHelper17 unidentifiedHelper17 = (UnidentifiedHelper17)obj;

               try {
                  if (unidentifiedHelper17.agt() >= 1000 && mouseButtonEvent.WC() != -1 && mouseButtonEvent.WC() + 1000 == unidentifiedHelper17.agt()) {
                     if (mouseButtonEvent.WD() == 1 && screenFree) {
                        unidentifiedHelper17.agx();
                        unidentifiedHelper17.agq();
                     } else if (mouseButtonEvent.WD() == 0 && unidentifiedHelper17.c) {
                        unidentifiedHelper17.agy();
                        if (unidentifiedHelper17.d) {
                           unidentifiedHelper17.agq();
                        }
                     }
                  }
               } catch (Throwable throwable) {
                  Bootstrap.Ob("Mouse bind dispatch failed: " + unidentifiedHelper17.getText() + " -> " + throwable);
               }
            }
         }
      }
   }

   public void akp(UnidentifiedHelper17 unidentifiedHelper17, int n) {
      final UnidentifiedHelper17 unidentifiedHelper172 = unidentifiedHelper17;
      UnidentifiedHelper17 unidentifiedHelper173 = this.akt(new Predicate() {
         @Override
         public boolean test(Object unidentifiedHelper17) {
            return PlayerScreenManager.akv(unidentifiedHelper172, (UnidentifiedHelper17)unidentifiedHelper17);
         }
      });
      if (unidentifiedHelper173 != null) {
         unidentifiedHelper173.agu(n);
      }
   }

   public void akq(UnidentifiedHelper17... value) {
      int n = value.length;

      for (int n2 = 0; n2 < n; n2++) {
         UnidentifiedHelper17 unidentifiedHelper17 = value[n2];
         this.akr(unidentifiedHelper17);
      }
   }

   public void akr(UnidentifiedHelper17 unidentifiedHelper17) {
      this.set.add(unidentifiedHelper17);
   }

   public void aks(UnidentifiedHelper17 unidentifiedHelper17) {
      this.set.remove(unidentifiedHelper17);
   }

   public UnidentifiedHelper17 akt(Predicate predicate) {
      return (UnidentifiedHelper17)this.set.stream().filter(predicate).findFirst().orElse(null);
   }

   public Collection getSet() {
      return this.set;
   }

   static boolean akv(UnidentifiedHelper17 unidentifiedHelper17, UnidentifiedHelper17 unidentifiedHelper172) {
      String temp = unidentifiedHelper172.Kn();
      String str = unidentifiedHelper17.Kn();
      return temp.equals(str);
   }
}
