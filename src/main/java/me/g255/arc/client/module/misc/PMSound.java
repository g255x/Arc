package me.g255.arc.client.module.misc;

import net.minecraft.sound.SoundEvent;
import me.g255.arc.client.event.network.AddMessageEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.model.world.PMSoundTwitterIosMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class PMSound extends ClientModule {
   private static PMSound INSTANCE;
   Setting sounds;

   public PMSound() {
      super("PMSound", "Plays a sound for private messages", ModuleCategory.MOVEMENT25);
      PMSoundTwitterIosMode pmSoundTwitterIosMode = PMSoundTwitterIosMode.TWITTER;
      EnumSetting enumSetting = new EnumSetting("Sounds", "The sound to play for PM", pmSoundTwitterIosMode, PMSoundTwitterIosMode.values());
      this.sounds = this.registerSetting(enumSetting);
      INSTANCE = this;
   }

   public static PMSound createSetting83() {
      return INSTANCE;
   }

   @EventListener
   public void createSetting84(AddMessageEvent addMessageEvent) {
      String str = addMessageEvent.getText().getString();
      if (!str.startsWith("<") && (str.contains("whispers:") || str.contains("says:"))) {
         SoundManager event1025 = Managers.soundManager;
         int event1026 = ((PMSoundTwitterIosMode)this.sounds.getValue()).ordinal();
         SoundManager soundManager2 = event1025;
         SoundManager soundManager3;
         SoundEvent soundEvent;
         switch (event1026) {
            case 0:
               event1025 = soundManager2;
               soundEvent = SoundManager.event119;
               soundManager3 = event1025;
               break;
            case 1:
               event1025 = soundManager2;
               soundEvent = SoundManager.event120;
               soundManager3 = event1025;
               break;
            case 2:
               event1025 = soundManager2;
               soundEvent = SoundManager.event121;
               soundManager3 = event1025;
               break;
            case 3:
               event1025 = soundManager2;
               soundEvent = SoundManager.event122;
               soundManager3 = event1025;
               break;
            default:
               throw createEvent3();
         }

         soundManager3.createEvent63(soundEvent);
      }
   }

   public PMSoundTwitterIosMode createEvent51() {
      return (PMSoundTwitterIosMode)this.sounds.getValue();
   }

   private static MatchException createEvent3() {
      return new MatchException(null, null);
   }
}
