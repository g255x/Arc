package me.g255.arc.client.model.world;

public enum PMSoundTwitterIosMode {
   TWITTER,
   targetWORLD,
   DISCORD,
   STEAM;

   private static final PMSoundTwitterIosMode[] targetWorld = createWorld4();

   private static PMSoundTwitterIosMode[] createWorld4() {
      return new PMSoundTwitterIosMode[]{TWITTER, targetWORLD, DISCORD, STEAM};
   }
}
