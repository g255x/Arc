package me.g255.arc.client.manager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import me.g255.arc.client.Mc;

public class SoundManager {
   public static final SoundEvent event118 = getEvent59("gui_click");
   public static final SoundEvent event119 = getEvent59("twitter");
   public static final SoundEvent event120 = getEvent59("ios");
   public static final SoundEvent event121 = getEvent59("discord");
   public static final SoundEvent event122 = getEvent59("steam");
   public static final SoundEvent event123 = getEvent59("add_entity");
   public static final SoundEvent event124 = getEvent59("enable");
   public static final SoundEvent event125 = getEvent59("disable");

   private static SoundEvent getEvent59(String str) {
      Identifier id = Identifier.of("arc", str);
      Registry event388 = Registries.SOUND_EVENT;
      SoundEvent soundEvent = SoundEvent.of(id);
      return (SoundEvent)Registry.register(event388, id, soundEvent);
   }

   public void createEvent63(SoundEvent soundEvent) {
      this.createEvent64(soundEvent);
   }

   public void createEvent64(SoundEvent soundEvent) {
      if (Mc.client.player != null) {
         MinecraftClient event389 = Mc.client;
         final SoundEvent soundEvent2 = soundEvent;
         Runnable runnable = new Runnable() {
            @Override
            public void run() {
               SoundManager.createEvent65(soundEvent2);
            }
         };
         event389.executeSync(runnable);
      }
   }

   static void createEvent65(SoundEvent soundEvent) {
      Mc.client.player.playSound(soundEvent, 2.0F, 1.0F);
   }
}
