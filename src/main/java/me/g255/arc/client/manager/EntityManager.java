package me.g255.arc.client.manager;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.render.BeginRenderTickEvent;
import me.g255.arc.client.model.combat.CurrentAverageMode;
import me.g255.arc.client.utils.ConcurrentLinkedDeque;
import me.g255.arc.client.utils.CurrentAverageModeSwitchMap;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class EntityManager {
   private final Deque deque = new ConcurrentLinkedDeque();
   private long event103;
   private float event104 = 1.0F;

   public EntityManager() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      this.deque.clear();
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (Mc.client.player != null && Mc.client.world != null) {
         if (channelRead0Event.getPacket() instanceof WorldTimeUpdateS2CPacket) {
            float event341 = 20000.0F / (float)(System.currentTimeMillis() - this.event103);
            Deque event342 = this.deque;
            Float floatValue = event341;
            event342.addFirst(floatValue);
            this.event103 = System.currentTimeMillis();
         }
      }
   }

   public void computeEvent95(float event343) {
      this.event104 = event343;
   }

   @EventListener
   public void onBeginRenderTick(BeginRenderTickEvent beginRenderTickEvent) {
      if (this.event104 != 1.0F) {
         beginRenderTickEvent.cancel();
         beginRenderTickEvent.getEvent65(this.event104);
      }
   }

   public Queue getDeque() {
      return this.deque;
   }

   public float computeEvent96() {
      float event344 = 0.0F;

      try {
         ArrayList arrayList = Lists.newArrayList(this.deque);
         if (!arrayList.isEmpty()) {
            Iterator index56 = arrayList.iterator();

            while (index56.hasNext()) {
               event344 += (Float)index56.next();
            }

            event344 /= Math.max((float)arrayList.size(), 1.0F);
         }
      } catch (NullPointerException nullPointerException) {
      }

      return Math.min(100.0F, event344);
   }

   public float computeIndex10() {
      EntityManager index57 = this;

      try {
         if (!index57.deque.isEmpty()) {
            return Math.min(100.0F, (Float)this.deque.getFirst());
         }
      } catch (NoSuchElementException noSuchElementException) {
      }

      return 20.0F;
   }

   public float computeAmount4() {
      float amount19 = 20.0F;

      try {
         Iterator iterator4 = this.deque.iterator();

         while (iterator4.hasNext()) {
            float amount20 = (Float)iterator4.next();
            if (amount20 < amount19) {
               amount19 = amount20;
            }
         }
      } catch (NullPointerException nullPointerException) {
      }

      return amount19;
   }

   public boolean isIndex3() {
      boolean prevIsIndex;
      if (this.deque.size() >= 20) {
         prevIsIndex = true;
      } else {
         prevIsIndex = false;
      }

      return prevIsIndex;
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public float getIndex3(CurrentAverageMode currentAverageMode) {
      return switch (CurrentAverageModeSwitchMap.prevIndex[currentAverageMode.ordinal()]) {
         case 1 -> this.computeEvent96();
         case 2 -> this.computeIndex10();
         case 3 -> this.computeAmount4();
         case 4 -> 20.0F;
         default -> throw createChat();
      };
   }

   public float createIndex13(CurrentAverageMode currentAverageMode) {
      return 20.0F / this.getIndex3(currentAverageMode);
   }

   private static MatchException createChat() {
      return new MatchException(null, null);
   }
}
