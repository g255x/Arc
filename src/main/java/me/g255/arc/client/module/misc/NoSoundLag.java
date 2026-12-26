package me.g255.arc.client.module.misc;

import java.util.Set;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class NoSoundLag extends ClientModule {
   private static final Set module57;

   public NoSoundLag() {
      super("NoSoundLag", "Prevents sound effects from lagging the game", ModuleCategory.MOVEMENT25);
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      label20: {
         Packet module302 = channelRead0Event.getPacket();
         if (module302 instanceof PlaySoundFromEntityS2CPacket) {
            Set event983 = module57;
            Object event984 = ((PlaySoundFromEntityS2CPacket)module302).getSound().value();
            if (event983.contains(event984)) {
               break label20;
            }
         }

         module302 = channelRead0Event.getPacket();
         if (!(module302 instanceof PlaySoundS2CPacket)) {
            return;
         }

         Set set = module57;
         Object event985 = ((PlaySoundS2CPacket)module302).getSound().value();
         if (!set.contains(event985)) {
            return;
         }
      }

      channelRead0Event.cancel();
   }

   static {
      Object event986 = SoundEvents.ITEM_ARMOR_EQUIP_GENERIC.value();
      Object event987 = SoundEvents.ITEM_ARMOR_EQUIP_ELYTRA.value();
      Object event988 = SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE.value();
      Object event989 = SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND.value();
      Object event990 = SoundEvents.ITEM_ARMOR_EQUIP_IRON.value();
      Object event991 = SoundEvents.ITEM_ARMOR_EQUIP_GOLD.value();
      Object event992 = SoundEvents.ITEM_ARMOR_EQUIP_CHAIN.value();
      Object event993 = SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value();
      module57 = Set.of(
         (SoundEvent)event986, (SoundEvent)event987, (SoundEvent)event988, (SoundEvent)event989, (SoundEvent)event990, (SoundEvent)event991, (SoundEvent)event992, (SoundEvent)event993
      );
   }
}
